package atlas.java27.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.Config;
import org.apache.kafka.clients.admin.ConfigEntry;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;

class KafkaFundamentalsTest {
    private static final String BOOTSTRAP = Containers.kafkaBootstrap();

    private static Properties stringProducerProps() {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        return props;
    }

    private static Properties stringConsumerProps(String groupId) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        return props;
    }

    private static List<ConsumerRecord<String, String>> pollAtLeast(
            KafkaConsumer<String, String> consumer, int count) {
        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
        while (records.size() < count && System.nanoTime() < deadline) {
            ConsumerRecords<String, String> batch = consumer.poll(Duration.ofMillis(250));
            batch.forEach(records::add);
        }
        return records;
    }

    @Test
    void keyedRecordsKeepPerKeyOrderWithinPartitions() throws Exception {
        String topic = "fundamentals-keyed-" + UUID.randomUUID();
        Containers.createTopics(BOOTSTRAP, 3, topic);

        Map<String, Integer> partitionByKey = new HashMap<>();
        Map<String, List<String>> sentByKey = new LinkedHashMap<>();
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(stringProducerProps())) {
            for (int i = 0; i < 30; i++) {
                String key = "order-" + (i % 5);
                String value = "event-" + i;
                RecordMetadata metadata = producer.send(new ProducerRecord<>(
                                topic, null, key, value, List.of(new RecordHeader("trace-id", ("trace-" + i).getBytes()))))
                        .get(10, TimeUnit.SECONDS);
                Integer previous = partitionByKey.putIfAbsent(key, metadata.partition());
                if (previous != null) {
                    assertEquals(previous, metadata.partition(), "same key must map to same partition");
                }
                sentByKey.computeIfAbsent(key, ignored -> new ArrayList<>()).add(value);
            }
        }

        Map<String, List<String>> receivedByKey = new HashMap<>();
        Map<String, String> traceHeaders = new HashMap<>();
        List<TopicPartition> partitions = List.of(
                new TopicPartition(topic, 0), new TopicPartition(topic, 1), new TopicPartition(topic, 2));
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(stringConsumerProps("keyed-" + UUID.randomUUID()))) {
            consumer.assign(partitions);
            consumer.seekToBeginning(partitions);
            for (ConsumerRecord<String, String> record : pollAtLeast(consumer, 30)) {
                receivedByKey.computeIfAbsent(record.key(), ignored -> new ArrayList<>()).add(record.value());
                traceHeaders.put(record.value(), new String(record.headers().lastHeader("trace-id").value()));
            }
        }

        assertEquals(30, traceHeaders.size(), "all records and headers must be consumed");
        assertEquals(SetOf.allKeys(sentByKey), receivedByKey.keySet());
        for (Map.Entry<String, List<String>> entry : sentByKey.entrySet()) {
            assertEquals(entry.getValue(), receivedByKey.get(entry.getKey()), "per-key order must be preserved");
        }
        assertTrue(partitionByKey.values().stream().distinct().count() > 1, "keys should spread across partitions");
    }

    @Test
    void consumerGroupResumesFromCommittedOffsets() throws Exception {
        String topic = "fundamentals-offsets-" + UUID.randomUUID();
        String group = "offset-group-" + UUID.randomUUID();
        Containers.createTopics(BOOTSTRAP, 1, topic);

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(stringProducerProps())) {
            for (int i = 1; i <= 3; i++) {
                producer.send(new ProducerRecord<>(topic, "m" + i)).get(10, TimeUnit.SECONDS);
            }
        }

        try (KafkaConsumer<String, String> first = new KafkaConsumer<>(stringConsumerProps(group))) {
            first.subscribe(List.of(topic));
            List<ConsumerRecord<String, String>> records = pollAtLeast(first, 3);
            assertEquals(List.of("m1", "m2", "m3"), records.stream().map(ConsumerRecord::value).toList());
            first.commitSync();
        }

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(stringProducerProps())) {
            producer.send(new ProducerRecord<>(topic, "m4")).get(10, TimeUnit.SECONDS);
            producer.send(new ProducerRecord<>(topic, "m5")).get(10, TimeUnit.SECONDS);
        }

        try (KafkaConsumer<String, String> second = new KafkaConsumer<>(stringConsumerProps(group))) {
            second.subscribe(List.of(topic));
            List<ConsumerRecord<String, String>> records = pollAtLeast(second, 2);
            assertEquals(List.of("m4", "m5"), records.stream().map(ConsumerRecord::value).toList());
            second.commitSync();
        }

        try (AdminClient admin = AdminClient.create(Map.of("bootstrap.servers", BOOTSTRAP))) {
            Map<TopicPartition, OffsetAndMetadata> committed =
                    admin.listConsumerGroupOffsets(group).partitionsToOffsetAndMetadata().get(10, TimeUnit.SECONDS);
            assertEquals(5L, committed.get(new TopicPartition(topic, 0)).offset());
        }
    }

    @Test
    void producerDefaultsEnableIdempotenceAndAllAcks() {
        ProducerConfig config = new ProducerConfig(Map.of(
                "bootstrap.servers", "localhost:9092",
                "key.serializer", StringSerializer.class.getName(),
                "value.serializer", StringSerializer.class.getName()));
        assertTrue(config.getBoolean(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG));
        assertEquals("-1", config.getString(ProducerConfig.ACKS_CONFIG), "acks=all is parsed as -1");
        assertEquals(Integer.MAX_VALUE, config.getInt(ProducerConfig.RETRIES_CONFIG));
    }

    @Test
    void topicConfigsSupportRetentionAndCompaction() throws Exception {
        String topic = "fundamentals-config-" + UUID.randomUUID();
        try (AdminClient admin = AdminClient.create(Map.of("bootstrap.servers", BOOTSTRAP))) {
            admin.createTopics(List.of(new NewTopic(topic, 1, (short) 1).configs(Map.of(
                    "cleanup.policy", "compact,delete",
                    "retention.ms", "60000")))).all().get(15, TimeUnit.SECONDS);
            Config config = admin.describeConfigs(List.of(new ConfigResource(ConfigResource.Type.TOPIC, topic)))
                    .all().get(10, TimeUnit.SECONDS).values().iterator().next();
            Map<String, String> values = new HashMap<>();
            for (ConfigEntry entry : config.entries()) {
                values.put(entry.name(), entry.value());
            }
            assertEquals("compact,delete", values.get("cleanup.policy"));
            assertEquals("60000", values.get("retention.ms"));
        }
    }

    private static final class SetOf {
        static java.util.Set<String> allKeys(Map<String, ?> map) {
            return map.keySet();
        }
    }
}
