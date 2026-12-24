package bible.java27.messaging;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsConfig;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import tools.jackson.core.type.TypeReference;

class KafkaStreamsIntegrationTest {
    @Test
    void streamsTopologyProcessesRealKafkaRecords(@TempDir Path stateDir) throws Exception {
        String bootstrap = Containers.kafkaBootstrap();
        Containers.createTopics(bootstrap, 1,
                OrderStreamsTopology.ORDERS, OrderStreamsTopology.PRODUCTS,
                OrderStreamsTopology.ENRICHED_ORDERS, OrderStreamsTopology.ORDER_COUNTS,
                OrderStreamsTopology.WINDOW_COUNTS);

        Properties streamsProps = new Properties();
        streamsProps.put(StreamsConfig.APPLICATION_ID_CONFIG, "streams-lab-" + UUID.randomUUID());
        streamsProps.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        streamsProps.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.StringSerde.class.getName());
        streamsProps.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.StringSerde.class.getName());
        streamsProps.put(StreamsConfig.STATE_DIR_CONFIG, stateDir.toString());
        streamsProps.put(StreamsConfig.COMMIT_INTERVAL_MS_CONFIG, 100);
        KafkaStreams streams = new KafkaStreams(OrderStreamsTopology.build(), streamsProps);
        streams.start();

        try {
            JacksonJsonSerializer<ProductRef> productSerializer =
                    new JacksonJsonSerializer<>(new TypeReference<ProductRef>() {});
            productSerializer.setAddTypeInfo(false);
            JacksonJsonSerializer<OrderEvent> orderSerializer =
                    new JacksonJsonSerializer<>(new TypeReference<OrderEvent>() {});
            orderSerializer.setAddTypeInfo(false);

            Properties productProps = new Properties();
            productProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
            productProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
            productProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JacksonJsonSerializer.class.getName());
            try (KafkaProducer<String, ProductRef> prod =
                         new KafkaProducer<>(productProps, new StringSerializer(), productSerializer)) {
                prod.send(new ProducerRecord<>(OrderStreamsTopology.PRODUCTS, "sku-1",
                        new ProductRef("Mouse", 25))).get(10, SECONDS);
            }

            Properties orderProps = new Properties();
            orderProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
            orderProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
            orderProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JacksonJsonSerializer.class.getName());
            try (KafkaProducer<String, OrderEvent> prod =
                         new KafkaProducer<>(orderProps, new StringSerializer(), orderSerializer)) {
                prod.send(new ProducerRecord<>(OrderStreamsTopology.ORDERS, "sku-1",
                        new OrderEvent("e1", "order-1", "sku-1", 3))).get(10, SECONDS);
            }

            Properties consumerProps = new Properties();
            consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
            consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "enriched-reader-" + UUID.randomUUID());
            consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
            consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JacksonJsonDeserializer.class.getName());
            consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
            List<EnrichedOrder> received = new ArrayList<>();
            try (KafkaConsumer<String, EnrichedOrder> consumer = new KafkaConsumer<>(
                    consumerProps, new StringDeserializer(), new JacksonJsonDeserializer<>(EnrichedOrder.class, false))) {
                consumer.subscribe(List.of(OrderStreamsTopology.ENRICHED_ORDERS));
                Awaitility.await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> {
                    ConsumerRecords<String, EnrichedOrder> records = consumer.poll(Duration.ofMillis(250));
                    for (ConsumerRecord<String, EnrichedOrder> record : records) {
                        received.add(record.value());
                    }
                    assertTrue(received.contains(new EnrichedOrder("e1", "order-1", "sku-1", "Mouse", 75)));
                });
            }
        } finally {
            streams.close(Duration.ofSeconds(10));
        }
    }
}
