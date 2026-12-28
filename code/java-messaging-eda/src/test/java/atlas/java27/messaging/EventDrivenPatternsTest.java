package atlas.java27.messaging;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

class EventDrivenPatternsTest {
    private static final String BOOTSTRAP = Containers.kafkaBootstrap();
    private static DataSource dataSource;

    @BeforeAll
    static void schema() throws Exception {
        dataSource = new DriverManagerDataSource(
                Containers.POSTGRES.getJdbcUrl(),
                Containers.POSTGRES.getUsername(),
                Containers.POSTGRES.getPassword());
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS orders("
                    + "order_id text primary key, amount int not null, status text not null)");
            statement.execute("CREATE TABLE IF NOT EXISTS outbox("
                    + "id bigserial primary key, event_id text unique not null, topic text not null, "
                    + "payload text not null, published boolean not null default false, published_at timestamptz)");
            statement.execute("CREATE TABLE IF NOT EXISTS inbox("
                    + "event_id text primary key, processed_at timestamptz not null default now())");
            statement.execute("CREATE TABLE IF NOT EXISTS saga_inventory("
                    + "order_id text primary key, status text not null)");
            statement.execute("CREATE TABLE IF NOT EXISTS saga_state("
                    + "order_id text primary key, state text not null)");
        }
    }

    @BeforeEach
    void clean() throws Exception {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("TRUNCATE orders, outbox, inbox, saga_inventory, saga_state");
        }
    }

    private static int count(String sql, Object... params) throws Exception {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static String scalar(String sql, String param) throws Exception {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, param);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getString(1);
            }
        }
    }

    @Test
    void transactionalOutboxCommitsOrderAndEventAtomically() throws Exception {
        OutboxService outbox = new OutboxService(dataSource);
        String eventId = "evt-" + UUID.randomUUID();
        String orderId = "order-" + UUID.randomUUID();
        outbox.recordOrderAndOutbox(new OrderEvent(eventId, orderId, "sku-1", 1), 100);

        assertEquals(1, count("SELECT count(*) FROM orders WHERE order_id = ?", orderId));
        assertEquals(1, count("SELECT count(*) FROM outbox WHERE event_id = ?", eventId));

        String rolledBackOrder = "order-rollback-" + UUID.randomUUID();
        assertThrows(SQLException.class, () -> outbox.recordOrderAndOutbox(
                new OrderEvent(eventId, rolledBackOrder, "sku-1", 1), 100));
        assertEquals(0, count("SELECT count(*) FROM orders WHERE order_id = ?", rolledBackOrder),
                "order insert must roll back when the outbox insert fails");
        assertEquals(1, count("SELECT count(*) FROM outbox WHERE event_id = ?", eventId));
    }

    @Test
    void outboxPublisherPublishesAndMarksRows() throws Exception {
        OutboxService outbox = new OutboxService(dataSource);
        String eventId = "evt-" + UUID.randomUUID();
        String orderId = "order-" + UUID.randomUUID();
        String topic = "outbox-orders-" + UUID.randomUUID();
        Containers.createTopics(BOOTSTRAP, 1, topic);
        outbox.recordOrderAndOutbox(new OrderEvent(eventId, orderId, "sku-1", 2), 200);

        Properties producerProps = new Properties();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP);
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(producerProps)) {
            assertEquals(1, outbox.publishPending(producer, topic, 10));
            assertEquals(0, outbox.publishPending(producer, topic, 10), "published rows must not be re-sent");
        }
        assertEquals(1, count("SELECT count(*) FROM outbox WHERE event_id = ? AND published = true", eventId));

        Properties consumerProps = new Properties();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP);
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "outbox-reader-" + UUID.randomUUID());
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProps)) {
            TopicPartition partition = new TopicPartition(topic, 0);
            consumer.assign(List.of(partition));
            consumer.seekToBeginning(List.of(partition));
            List<String> values = new ArrayList<>();
            long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
            while (values.isEmpty() && System.nanoTime() < deadline) {
                for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(250))) {
                    values.add(record.value());
                }
            }
            assertEquals(1, values.size());
            assertTrue(values.getFirst().contains(orderId));
        }
    }

    @Test
    void inboxUniqueKeyMakesConcurrentConsumersIdempotent() throws Exception {
        InboxService inbox = new InboxService(dataSource);
        String eventId = "evt-" + UUID.randomUUID();
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 8; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    return inbox.markProcessed(eventId);
                }));
            }
            start.countDown();
            int accepted = 0;
            for (Future<Boolean> result : results) {
                if (result.get(10, SECONDS)) {
                    accepted++;
                }
            }
            assertEquals(1, accepted, "only one concurrent delivery may claim the event");
        }
        assertEquals(1, count("SELECT count(*) FROM inbox WHERE event_id = ?", eventId));
    }

    @Test
    void failedSagaStepRunsIdempotentCompensation() throws Exception {
        SagaOrchestrator saga = new SagaOrchestrator(dataSource);
        String orderId = "order-" + UUID.randomUUID();
        SagaOrchestrator.SagaResult compensated = saga.runOrder(orderId, 150, 100);
        assertEquals("COMPENSATED", compensated.state());
        assertTrue(compensated.reserved());
        assertTrue(compensated.released());
        assertEquals("RELEASED", scalar(
                "SELECT status FROM saga_inventory WHERE order_id = ?", orderId));
        assertEquals("COMPENSATED", scalar(
                "SELECT state FROM saga_state WHERE order_id = ?", orderId));

        SagaOrchestrator.SagaResult retried = saga.runOrder(orderId, 150, 100);
        assertEquals("COMPENSATED", retried.state());
        assertTrue(!retried.reserved() && !retried.released(), "compensation must be idempotent");

        String okOrder = "order-ok-" + UUID.randomUUID();
        SagaOrchestrator.SagaResult completed = saga.runOrder(okOrder, 50, 100);
        assertEquals("COMPLETED", completed.state());
        assertEquals("RESERVED", scalar("SELECT status FROM saga_inventory WHERE order_id = ?", okOrder));
        assertEquals("COMPLETED", scalar("SELECT state FROM saga_state WHERE order_id = ?", okOrder));
    }

    @Test
    void transactionalProducerHidesAbortedRecordsFromReadCommittedConsumer() throws Exception {
        String topicA = "tx-a-" + UUID.randomUUID();
        String topicB = "tx-b-" + UUID.randomUUID();
        Containers.createTopics(BOOTSTRAP, 1, topicA, topicB);

        Properties producerProps = new Properties();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP);
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        producerProps.put(ProducerConfig.TRANSACTIONAL_ID_CONFIG, "tx-" + UUID.randomUUID());

        Properties consumerProps = new Properties();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP);
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "tx-reader-" + UUID.randomUUID());
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(producerProps);
             KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProps)) {
            producer.initTransactions();
            List<TopicPartition> partitions = List.of(
                    new TopicPartition(topicA, 0), new TopicPartition(topicB, 0));
            consumer.assign(partitions);
            consumer.seekToBeginning(partitions);

            producer.beginTransaction();
            producer.send(new ProducerRecord<>(topicA, "aborted-a")).get(10, SECONDS);
            producer.send(new ProducerRecord<>(topicB, "aborted-b")).get(10, SECONDS);
            producer.abortTransaction();

            List<String> visible = new ArrayList<>();
            long abortDeadline = System.nanoTime() + Duration.ofSeconds(2).toNanos();
            while (System.nanoTime() < abortDeadline) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(100));
                records.forEach(record -> visible.add(record.value()));
            }
            assertTrue(visible.isEmpty(), "aborted transactional records must stay hidden");

            producer.beginTransaction();
            producer.send(new ProducerRecord<>(topicA, "committed-a")).get(10, SECONDS);
            producer.send(new ProducerRecord<>(topicB, "committed-b")).get(10, SECONDS);
            producer.commitTransaction();

            long commitDeadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
            while (visible.size() < 2 && System.nanoTime() < commitDeadline) {
                for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(200))) {
                    visible.add(record.value());
                }
            }
            assertEquals(Set.of("committed-a", "committed-b"), new HashSet<>(visible));
        }
    }
}
