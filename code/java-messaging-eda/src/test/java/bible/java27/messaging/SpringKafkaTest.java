package bible.java27.messaging;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.type.TypeReference;

@SpringBootTest(
        classes = {MessagingApplication.class, SpringKafkaTest.LabConfig.class},
        properties = {
            "spring.kafka.consumer.auto-offset-reset=earliest",
            "spring.kafka.consumer.enable-auto-commit=false",
            "spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer",
            "spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer",
            "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
            "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer"
        })
class SpringKafkaTest {
    static final String JSON_TOPIC = "spring-json-orders";
    static final String MANUAL_TOPIC = "spring-manual-ack";
    static final String DLQ_TOPIC = "spring-orders-dlq";
    static final String DLT_TOPIC = "spring-orders-dlt";
    static final String MANUAL_GROUP = "manual-ack-group";

    @DynamicPropertySource
    static void kafka(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", Containers::kafkaBootstrap);
    }

    @Autowired JsonOrderListener jsonListener;
    @Autowired ManualAckListener manualAckListener;
    @Autowired DlqListener dlqListener;
    @Autowired KafkaTemplate<String, String> stringKafkaTemplate;

    @Test
    void jsonListenerConsumesJackson3Record() throws Exception {
        OrderEvent event = new OrderEvent("evt-" + UUID.randomUUID(), "order-1", "sku-1", 2);
        KafkaTemplate<String, OrderEvent> template = jsonTemplate();
        template.send(JSON_TOPIC, event.orderId(), event).get(10, SECONDS);
        Awaitility.await().atMost(Duration.ofSeconds(20))
                .untilAsserted(() -> assertTrue(jsonListener.received.contains(event)));
        assertEquals(event, jsonListener.received.getFirst());
    }

    @Test
    void manualAckCommitsOffsetAfterListenerReturns() throws Exception {
        OrderEvent event = new OrderEvent("evt-" + UUID.randomUUID(), "order-2", "sku-2", 1);
        KafkaTemplate<String, OrderEvent> template = jsonTemplate();
        template.send(MANUAL_TOPIC, event.orderId(), event).get(10, SECONDS);
        Awaitility.await().atMost(Duration.ofSeconds(20))
                .untilAsserted(() -> assertTrue(manualAckListener.received.contains(event)));
        try (AdminClient admin = AdminClient.create(Map.of("bootstrap.servers", Containers.kafkaBootstrap()))) {
            Awaitility.await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                    assertEquals(1L, committedOffset(admin, MANUAL_GROUP, MANUAL_TOPIC)));
        }
    }

    @Test
    void retryableFailureRetriesThenDeadLetters() throws Exception {
        String payload = "retry-" + UUID.randomUUID();
        stringKafkaTemplate.send(DLQ_TOPIC, payload).get(10, SECONDS);
        Awaitility.await().atMost(Duration.ofSeconds(25))
                .untilAsserted(() -> assertEquals(3, dlqListener.attempts(payload)));
        assertTrue(awaitDltValue(payload), "exhausted retryable record must be published to DLT");
    }

    @Test
    void nonRetryableFailureSkipsRetryAndDeadLetters() throws Exception {
        String payload = "fatal-" + UUID.randomUUID();
        stringKafkaTemplate.send(DLQ_TOPIC, payload).get(10, SECONDS);
        assertTrue(awaitDltValue(payload), "non-retryable record must be published to DLT");
        assertEquals(1, dlqListener.attempts(payload));
    }

    private KafkaTemplate<String, OrderEvent> jsonTemplate() {
        JacksonJsonSerializer<OrderEvent> serializer =
                new JacksonJsonSerializer<>(new TypeReference<OrderEvent>() {});
        serializer.setAddTypeInfo(false);
        Map<String, Object> config = Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, Containers.kafkaBootstrap());
        DefaultKafkaProducerFactory<String, OrderEvent> factory =
                new DefaultKafkaProducerFactory<>(config, new StringSerializer(), serializer);
        return new KafkaTemplate<>(factory);
    }

    private static long committedOffset(AdminClient admin, String group, String topic) throws Exception {
        return admin.listConsumerGroupOffsets(group).partitionsToOffsetAndMetadata().get(10, SECONDS)
                .get(new TopicPartition(topic, 0)).offset();
    }

    private static boolean awaitDltValue(String payload) {
        List<String> values = new ArrayList<>();
        java.util.Properties props = new java.util.Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, Containers.kafkaBootstrap());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "dlt-reader-" + UUID.randomUUID());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            TopicPartition partition = new TopicPartition(DLT_TOPIC, 0);
            consumer.assign(List.of(partition));
            consumer.seekToBeginning(List.of(partition));
            Awaitility.await().atMost(Duration.ofSeconds(25)).untilAsserted(() -> {
                for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(250))) {
                    if (record.value() != null) {
                        values.add(record.value());
                    }
                }
                assertTrue(values.contains(payload));
            });
        }
        return true;
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class LabConfig {
        @Bean NewTopic jsonOrdersTopic() { return new NewTopic(JSON_TOPIC, 1, (short) 1); }
        @Bean NewTopic manualAckTopic() { return new NewTopic(MANUAL_TOPIC, 1, (short) 1); }
        @Bean NewTopic dlqOrdersTopic() { return new NewTopic(DLQ_TOPIC, 1, (short) 1); }
        @Bean NewTopic dltTopic() { return new NewTopic(DLT_TOPIC, 1, (short) 1); }

        @Bean JsonOrderListener jsonOrderListener() { return new JsonOrderListener(); }
        @Bean ManualAckListener manualAckListener() { return new ManualAckListener(); }
        @Bean DlqListener dlqListener() { return new DlqListener(); }

        @Bean
        ConcurrentKafkaListenerContainerFactory<String, OrderEvent> jsonListenerFactory() {
            Map<String, Object> config = Map.of(
                    ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, Containers.kafkaBootstrap(),
                    ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                    ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
            JacksonJsonDeserializer<OrderEvent> deserializer = new JacksonJsonDeserializer<>(OrderEvent.class, false);
            DefaultKafkaConsumerFactory<String, OrderEvent> consumers =
                    new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
            ConcurrentKafkaListenerContainerFactory<String, OrderEvent> factory =
                    new ConcurrentKafkaListenerContainerFactory<>();
            factory.setConsumerFactory(consumers);
            factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
            return factory;
        }

        @Bean
        ConcurrentKafkaListenerContainerFactory<String, String> dlqListenerFactory(
                KafkaTemplate<String, String> template) {
            Map<String, Object> config = Map.of(
                    ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, Containers.kafkaBootstrap(),
                    ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                    ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
            DefaultKafkaConsumerFactory<String, String> consumers =
                    new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), new StringDeserializer());
            ConcurrentKafkaListenerContainerFactory<String, String> factory =
                    new ConcurrentKafkaListenerContainerFactory<>();
            factory.setConsumerFactory(consumers);
            DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                    template, (record, exception) -> new TopicPartition(DLT_TOPIC, 0));
            DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(0L, 2L));
            handler.addNotRetryableExceptions(IllegalArgumentException.class);
            factory.setCommonErrorHandler(handler);
            return factory;
        }

        @Bean
        KafkaTemplate<String, String> stringKafkaTemplate() {
            Map<String, Object> config = Map.of(
                    ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, Containers.kafkaBootstrap());
            DefaultKafkaProducerFactory<String, String> producers =
                    new DefaultKafkaProducerFactory<>(config, new StringSerializer(), new StringSerializer());
            return new KafkaTemplate<>(producers);
        }
    }

    static class JsonOrderListener {
        final List<OrderEvent> received = new java.util.concurrent.CopyOnWriteArrayList<>();

        @KafkaListener(id = "json-listener", topics = JSON_TOPIC, groupId = "json-listener-group",
                containerFactory = "jsonListenerFactory")
        void onOrder(OrderEvent event, Acknowledgment acknowledgment) {
            received.add(event);
            acknowledgment.acknowledge();
        }
    }

    static class ManualAckListener {
        final List<OrderEvent> received = new java.util.concurrent.CopyOnWriteArrayList<>();

        @KafkaListener(id = "manual-ack-listener", topics = MANUAL_TOPIC, groupId = MANUAL_GROUP,
                containerFactory = "jsonListenerFactory")
        void onOrder(OrderEvent event, Acknowledgment acknowledgment) {
            received.add(event);
            acknowledgment.acknowledge();
        }
    }

    static class DlqListener {
        final Map<String, AtomicInteger> attempts = new ConcurrentHashMap<>();

        @KafkaListener(id = "dlq-listener", topics = DLQ_TOPIC, groupId = "dlq-listener-group",
                containerFactory = "dlqListenerFactory")
        void onMessage(String payload) {
            attempts.computeIfAbsent(payload, ignored -> new AtomicInteger()).incrementAndGet();
            if (payload.startsWith("retry")) {
                throw new IllegalStateException("transient failure for " + payload);
            }
            if (payload.startsWith("fatal")) {
                throw new IllegalArgumentException("non-retryable failure for " + payload);
            }
        }

        int attempts(String payload) {
            AtomicInteger count = attempts.get(payload);
            return count == null ? 0 : count.get();
        }
    }
}
