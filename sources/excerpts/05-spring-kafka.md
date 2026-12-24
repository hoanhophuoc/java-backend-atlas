---
id: packet.05.spring-kafka
chapter: 05.spring-kafka
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", spring_kafka: "4.2.1", kafka_clients: "4.4.0" }
status: complete
---

# Research Packet: Spring Kafka Producers and Consumers

## Official excerpts (accessed 2026-12-23)

- Spring Boot 4.2 Kafka support — https://docs.spring.io/spring-boot/4.2/reference/messaging/kafka.html
  - Boot auto-configures Kafka support using Spring Kafka; properties use `spring.kafka.*` such as `spring.kafka.bootstrap-servers` and `spring.kafka.consumer.group-id`. Boot test support directs users to `spring-boot-starter-kafka-test`.
- Spring Kafka 4.2 What's new — https://docs.spring.io/spring-kafka/reference/4.2/whats-new.html
  - Spring Kafka 4.2 requires `kafka-clients` 4.4.0.
- Spring Kafka 4.2 Sending Messages — https://docs.spring.io/spring-kafka/reference/4.2/kafka/sending-messages.html
  - `KafkaTemplate` wraps a producer and offers `send(topic, data)`, `send(topic, key, data)`, partition/key overloads, and `send(ProducerRecord)`/`send(Message<?>)`; send methods return `CompletableFuture<SendResult<...>>`.
- Spring Kafka 4.2 Message Headers — https://docs.spring.io/spring-kafka/reference/4.2/kafka/headers.html
  - Spring `MessageHeaders` map to/from Kafka record headers; Kafka headers use string keys and byte[] values.
- Spring Kafka 4.2 Receiving Messages / `@KafkaListener` — https://docs.spring.io/spring-kafka/reference/4.2/kafka/receiving-messages/listener-annotation.html
  - Annotated listeners use a listener container factory; the default bean name is `kafkaListenerContainerFactory`. `ConcurrentKafkaListenerContainerFactory` configures container concurrency.
- Spring Kafka 4.2 Listener Container Properties — https://docs.spring.io/spring-kafka/reference/4.2/kafka/container-props.html
  - Ack mode controls how often offsets are committed; the default is `BATCH`. `RECORD` commits after each record, `BATCH` after a poll's records, `MANUAL` commits after acknowledgment with batch-style timing, and `MANUAL_IMMEDIATE` commits immediately when acknowledged on the consumer thread.
- Spring Kafka 4.2 Message Listeners — https://docs.spring.io/spring-kafka/reference/4.2/kafka/receiving-messages/message-listeners.html
  - `AcknowledgingMessageListener` receives the record and an `Acknowledgment`; batch acknowledgment listener interfaces also exist.
- Spring Kafka 4.2 Serialization / Deserialization — https://docs.spring.io/spring-kafka/reference/4.2/kafka/serdes.html
  - Spring Kafka 4.2 provides Jackson 3 counterparts `JacksonJsonSerializer`, `JacksonJsonDeserializer`, and `JacksonJsonSerde`; the 4.2 change history says Jackson 3 is detected/preferred when available while Jackson 2 classes remain deprecated. JSON serializers/deserializers support type-info headers and explicit type mapping; prefer fixed types or restricted type mapping instead of trusting arbitrary headers.
- Spring Kafka 4.2 Handling Exceptions — https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html
  - `DefaultErrorHandler` supports a recoverer and `BackOff`; a `FixedBackOff(0L, 2L)` example recovers after three total deliveries. The default exhausted-retry recoverer logs failed records; `DeadLetterPublishingRecoverer` publishes to another topic. Some exceptions are treated as fatal, so retries are skipped.
- Spring Kafka 4.2 Non-Blocking Retries — https://docs.spring.io/spring-kafka/reference/4.2/retrytopic.html and https://docs.spring.io/spring-kafka/reference/4.2/retrytopic/how-the-pattern-works.html
  - `@RetryableTopic`/`RetryTopicConfiguration` create retry topics and a DLT. Retry-topic processing loses Kafka's ordering guarantees for that topic; non-blocking retries are not supported with batch listeners and cannot be combined with container transactions.
- Spring Kafka 4.2 Transactions — https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html and https://docs.spring.io/spring-kafka/reference/4.2/tips.html
  - `KafkaTransactionManager` and listener transactions work when template and transaction manager share the same `ProducerFactory`; a listener exception rolls back by default and `AfterRollbackProcessor` controls redelivery/recovery. When chaining database and Kafka transactions, the database commit occurs first; if Kafka commit fails the record can be redelivered, so the DB update should be idempotent.
- Spring Kafka 4.2 Testing — https://docs.spring.io/spring-kafka/reference/4.2/testing.html
  - Spring Kafka provides embedded Kafka testing; for Kafka 4.x the reference uses `EmbeddedKafkaKraftBroker` (KRaft).
- Spring Kafka 4.2 Monitoring — https://docs.spring.io/spring-kafka/reference/4.2/kafka/micrometer.html
  - With Micrometer on the classpath and a single `MeterRegistry`, listener and template timers include `spring.kafka.listener` and `spring.kafka.template`.

## Lab evidence (`code/java-messaging-eda/`, 2026-12-23)

- `SpringKafkaTest` uses `@SpringBootTest` on Spring Boot 4.2.1, Spring Kafka 4.2.1, Jackson 3, and Kafka 4.4.0 via Testcontainers:
  - `jsonListenerConsumesJackson3Record`: a `KafkaTemplate<String, OrderEvent>` using `JacksonJsonSerializer`/`JacksonJsonDeserializer` delivers a record to `@KafkaListener` with `JacksonJsonDeserializer(OrderEvent.class, false)` (fixed type, type headers ignored);
  - `manualAckCommitsOffsetAfterListenerReturns`: `MANUAL_IMMEDIATE` with `Acknowledgment.acknowledge()` commits offset 1 for the listener group;
  - `retryableFailureRetriesThenDeadLetters`: `DefaultErrorHandler` with `FixedBackOff(0L, 2L)` attempts 3 deliveries, then `DeadLetterPublishingRecoverer` sends the record to `spring-orders-dlt`;
  - `nonRetryableFailureSkipsRetryAndDeadLetters`: an `IllegalArgumentException` added to non-retryable exceptions reaches the DLT after 1 attempt.

## Open questions

- None blocking. Retry topics, listener transactions, batch listeners, concurrency tuning, and embedded KRaft testing are described from official docs in prose; lab exercises blocking retry, DLT, JSON conversion, and manual acknowledgments against a real broker.
