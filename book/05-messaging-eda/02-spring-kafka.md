---
id: 05.spring-kafka
title: Spring Kafka Producers and Consumers
part: 05-messaging-eda
chapter: 2
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-kafka: "4.2.1"
  kafka-clients: "4.4.0"
  gradle: "9.9.4"
sources:
  - id: boot-42-kafka
    type: official
    locator: "Spring Boot 4.2 Reference: Apache Kafka Support"
    url: "https://docs.spring.io/spring-boot/4.2/reference/messaging/kafka.html"
  - id: spring-kafka-42-whats-new
    type: official
    locator: "Spring Kafka 4.2: What's New"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/whats-new.html"
  - id: spring-kafka-42-sending
    type: official
    locator: "Spring Kafka 4.2: Sending Messages"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/sending-messages.html"
  - id: spring-kafka-42-headers
    type: official
    locator: "Spring Kafka 4.2: Message Headers"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/headers.html"
  - id: spring-kafka-42-listener
    type: official
    locator: "Spring Kafka 4.2: @KafkaListener"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/receiving-messages/listener-annotation.html"
  - id: spring-kafka-42-container
    type: official
    locator: "Spring Kafka 4.2: Listener Container Properties"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/container-props.html"
  - id: spring-kafka-42-serde
    type: official
    locator: "Spring Kafka 4.2: Serialization and Deserialization"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/serdes.html"
  - id: spring-kafka-42-errors
    type: official
    locator: "Spring Kafka 4.2: Handling Exceptions"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html"
  - id: spring-kafka-42-retrytopic
    type: official
    locator: "Spring Kafka 4.2: Non-Blocking Retries"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/retrytopic.html"
  - id: spring-kafka-42-transactions
    type: official
    locator: "Spring Kafka 4.2: Transactions"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html"
  - id: spring-kafka-42-testing
    type: official
    locator: "Spring Kafka 4.2: Testing"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/testing.html"
  - id: spring-kafka-42-micrometer
    type: official
    locator: "Spring Kafka 4.2: Monitoring"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/micrometer.html"
  - id: packet-05-spring-kafka
    type: internal
    locator: "sources/excerpts/05-spring-kafka.md"
prerequisites:
  - 05.kafka-4-fundamentals
  - 02.auto-configuration-and-starters
related:
  - 05.event-driven-patterns
tags:
  - spring-kafka
  - kafka
---

# Spring Kafka Producers and Consumers

> **TL;DR.** Spring Kafka wraps producers in `KafkaTemplate` and consumers in listener containers driven by `@KafkaListener`. Explicit JSON serdes, manual acknowledgments for side effects, a configured `DefaultErrorHandler`, and a dead-letter topic turn happy-path listeners into production-safe ones. Non-blocking retry topics add throughput at the cost of ordering, and Kafka transactions do not cover database commits.

## 1. Why it matters / mental model

Spring Kafka removes repetitive client setup but leaves the reliability decisions to configuration: when offsets commit, what happens when a listener throws, how JSON maps to types, and how many records a container handles concurrently. A listener that catches and ignores exceptions loses records; a listener that retries forever blocks its partition.

Mental model:

```text
KafkaTemplate -> ProducerFactory -> Kafka producer
@KafkaListener -> listener container -> ConsumerFactory -> poll loop
                              |-> MessageConverter / serdes
                              |-> CommonErrorHandler -> retry -> recoverer (DLT)
```

## 2. How it works (deep dive)

**Auto-configuration.** Spring Boot 4.2 binds `spring.kafka.*` properties and auto-configures producer/consumer factories, `KafkaTemplate`, a listener container factory (`kafkaListenerContainerFactory`), and `KafkaAdmin` [Boot 4.2 Kafka](https://docs.spring.io/spring-boot/4.2/reference/messaging/kafka.html). Spring Kafka 4.2 requires `kafka-clients` 4.4.0 [What's new](https://docs.spring.io/spring-kafka/reference/4.2/whats-new.html).

**Producing.** `KafkaTemplate` wraps a producer and exposes `send(topic, data)`, `send(topic, key, data)`, partition/key overloads, and `send(ProducerRecord)`/`send(Message<?>)`, returning `CompletableFuture<SendResult<...>>` [Sending Messages](https://docs.spring.io/spring-kafka/reference/4.2/kafka/sending-messages.html). Set keys for ordering and use headers for trace/event metadata; Spring `MessageHeaders` map to Kafka record headers with string keys and `byte[]` values [Headers](https://docs.spring.io/spring-kafka/reference/4.2/kafka/headers.html). Await the future or attach a callback when the caller must observe broker acknowledgment.

**Consuming.** `@KafkaListener` binds a method to topics/partitions and uses a listener container factory; the default bean name is `kafkaListenerContainerFactory`. `ConcurrentKafkaListenerContainerFactory` sets container concurrency; effective parallelism is bounded by assigned partitions [Listener annotation](https://docs.spring.io/spring-kafka/reference/4.2/kafka/receiving-messages/listener-annotation.html). Containers manage poll loop, rebalance callbacks, conversion, and offsets.

**Acknowledgment modes.** Ack mode controls offset commits [Container properties](https://docs.spring.io/spring-kafka/reference/4.2/kafka/container-props.html):

- `BATCH` (default): commit after records from a poll are processed.
- `RECORD`: commit after each record.
- `MANUAL`: commit after `Acknowledgment.acknowledge()`, with batch-style commit timing.
- `MANUAL_IMMEDIATE`: commit immediately when `acknowledge()` runs on the consumer thread.

Use `MANUAL_IMMEDIATE` or `RECORD` when the listener performs a side effect that must be idempotent and complete before offsets advance. `AcknowledgingMessageListener` receives the record and an `Acknowledgment`; batch variants also exist [Message listeners](https://docs.spring.io/spring-kafka/reference/4.2/kafka/receiving-messages/message-listeners.html).

**JSON conversion.** Spring Kafka 4.2 provides Jackson 3 serializers and deserializers: `JacksonJsonSerializer`, `JacksonJsonDeserializer`, and `JacksonJsonSerde` [Serdes](https://docs.spring.io/spring-kafka/reference/4.2/kafka/serdes.html). JSON type-info headers can carry Java class names; new code should use fixed target types (`new JacksonJsonDeserializer<>(OrderEvent.class, false)`) or tightly restricted type mappings instead of deserializing arbitrary headers. `JacksonJsonSerializer` with `setAddTypeInfo(false)` writes plain JSON without class metadata.

**Error handling.** `DefaultErrorHandler` combines a `BackOff` with a `ConsumerRecordRecoverer` [Handling exceptions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html). `FixedBackOff(0L, 2L)` makes one initial delivery plus two retries (three total) before recovery. `DeadLetterPublishingRecoverer` publishes the failed record to another topic, such as a dead-letter topic (DLT). Fatal exceptions added with `addNotRetryableExceptions(...)` skip retries and go straight to recovery. Blocking retries pause the partition, preserving order but delaying subsequent records.

**Non-blocking retry topics.** `@RetryableTopic`/`RetryTopicConfiguration` create retry topics and a DLT so failed records do not block the original partition. Retry-topic processing loses Kafka's ordering guarantees for that topic; non-blocking retries are not supported with batch listeners and cannot be combined with container transactions [Non-blocking retries](https://docs.spring.io/spring-kafka/reference/4.2/retrytopic.html).

**Transactions.** Spring Kafka supports `KafkaTransactionManager`, transactional listener containers, and local `KafkaTemplate` transactions [Transactions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html). The template and transaction manager must share the same `ProducerFactory`. Listener exceptions roll back by default and `AfterRollbackProcessor` controls redelivery/recovery. When chaining database and Kafka transactions, Spring documents that the database commit occurs first; if Kafka commit fails, the record can be redelivered and the database update must be idempotent [Transaction tips](https://docs.spring.io/spring-kafka/reference/4.2/tips.html). Use an outbox (chapter 04) for cross-system consistency.

**Testing and monitoring.** For Kafka 4.x, Spring Kafka embedded testing uses `EmbeddedKafkaKraftBroker` [Testing](https://docs.spring.io/spring-kafka/reference/4.2/testing.html); Boot provides `spring-boot-starter-kafka-test`. The lab tests against a real Kafka 4.4.0 container with Testcontainers and `@SpringBootTest`. With Micrometer on the classpath and a single `MeterRegistry`, listener/template timers include `spring.kafka.listener` and `spring.kafka.template` [Monitoring](https://docs.spring.io/spring-kafka/reference/4.2/kafka/micrometer.html).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Kafka 4.2.1)

Properties:

```properties
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.enable-auto-commit=false
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer
```

A typed JSON listener with manual acknowledgment:

```java
record OrderEvent(String eventId, String orderId, String sku, int quantity) {}

static class JsonOrderListener {
    final List<OrderEvent> received = new CopyOnWriteArrayList<>();

    @KafkaListener(id = "json-listener", topics = "spring-json-orders",
            groupId = "json-listener-group", containerFactory = "jsonListenerFactory")
    void onOrder(OrderEvent event, Acknowledgment acknowledgment) {
        received.add(event);
        acknowledgment.acknowledge();
    }
}
```

The lab configures its consumer factory with fixed-type Jackson 3 deserialization and manual immediate acknowledgment:

```java
JacksonJsonDeserializer<OrderEvent> deserializer =
        new JacksonJsonDeserializer<>(OrderEvent.class, false);
DefaultKafkaConsumerFactory<String, OrderEvent> consumers =
        new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
ConcurrentKafkaListenerContainerFactory<String, OrderEvent> factory =
        new ConcurrentKafkaListenerContainerFactory<>();
factory.setConsumerFactory(consumers);
factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
```

A blocking retry plus DLT error handler:

```java
DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
        template, (record, exception) -> new TopicPartition("spring-orders-dlt", 0));
DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(0L, 2L));
handler.addNotRetryableExceptions(IllegalArgumentException.class);
factory.setCommonErrorHandler(handler);
```

The producer side uses `KafkaTemplate<String, OrderEvent>` with `JacksonJsonSerializer` (`setAddTypeInfo(false)`) and awaits `send(...).get(10, TimeUnit.SECONDS)`. Mirror the lab's explicit config rather than relying on deprecated Boot property-builder methods.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Boot 4.2.1 Kafka auto-configuration via `spring.kafka.*` and `spring-boot-starter-kafka` [Boot Kafka](https://docs.spring.io/spring-boot/4.2/reference/messaging/kafka.html).
- Spring Kafka 4.2.1 with `kafka-clients` 4.4.0 [What's new](https://docs.spring.io/spring-kafka/reference/4.2/whats-new.html).
- Jackson 3 `JacksonJsonSerializer`, `JacksonJsonDeserializer`, `JacksonJsonSerde` [Serdes](https://docs.spring.io/spring-kafka/reference/4.2/kafka/serdes.html).
- `DefaultErrorHandler` with `FixedBackOff`, `DeadLetterPublishingRecoverer`, and non-retryable exception classification [Handling exceptions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html).
- `@RetryableTopic` non-blocking retries with retry topics and DLT [Retry topics](https://docs.spring.io/spring-kafka/reference/4.2/retrytopic.html).
- `MANUAL_IMMEDIATE` acknowledgment mode and Micrometer listener/template timers [Container properties](https://docs.spring.io/spring-kafka/reference/4.2/kafka/container-props.html), [Monitoring](https://docs.spring.io/spring-kafka/reference/4.2/kafka/micrometer.html).

## 5. Alternatives and trade-offs

- **`@KafkaListener` vs raw `KafkaConsumer`:** annotation gives container lifecycle, conversion, and error handling; raw client gives exact poll-loop control with more code.
- **Blocking retry vs retry topic:** blocking retry preserves partition order but stalls the partition; retry topics preserve throughput but lose topic ordering and add topics/operational work.
- **Record vs batch listener:** record listeners are simpler and preserve per-record ack; batch listeners improve throughput but complicate ack/error handling and are incompatible with non-blocking retries.
- **Declaration retries vs Kafka transactions:** declarative `DefaultErrorHandler` retries handle poison records; Kafka transactions coordinate Kafka writes/offsets, not database commits.
- **JSON with fixed type vs type headers:** fixed target types are safer and predictable; type headers add polymorphism with trusted-package risk.
- **When not to use Spring Kafka:** custom low-level consumer/producer behavior or non-Kafka protocols may need a direct client.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Standard event listener | `@KafkaListener` + explicit error handler + DLT | Swallowing exceptions |
| Side-effecting listener | Manual ack after idempotent DB commit | Ack/auto-commit before side effect |
| Poison message | Backoff retry + DLT or retry topic | Infinite in-place retry |
| High throughput batch | Batch listener with bounded size | Batch listener + retry topics |
| JSON payload | Fixed target type or restricted type mappings | Trusting arbitrary type headers |
| Cross-system write | Outbox + idempotent consumer | Assuming Kafka transaction includes DB |

## 7. Production checklist

- [ ] Error handler, retry budget, DLT/retry topics, and replay process are defined.
- [ ] Ack mode matches side effects; consumers are idempotent.
- [ ] JSON deserialization uses fixed types or restricted trusted packages.
- [ ] Consumer concurrency does not exceed usable partition parallelism.
- [ ] Lag, listener errors, retry counts, and DLT size are monitored.
- [ ] Integration tests use Kafka 4.4 KRaft (Testcontainers or embedded KRaft).

## 8. Pitfalls

1. **Swallowing listener exceptions:** the container commits offsets and the message is lost; let failures reach the error handler.
2. **Auto-ack before side effect:** a crash after offset commit loses the work; use manual ack and idempotency.
3. **Poison message blocking a partition:** infinite blocking retries stall all keys on the partition; classify non-retryable errors and recover to DLT.
4. **Unsafe JSON type headers:** deserializing arbitrary class names from headers is a security risk; restrict types.
5. **Retry topics with batch listeners or transactions:** unsupported combinations fail or misbehave; check documented constraints.
6. **Expecting Kafka transactions to cover DB writes:** use outbox/inbox or atomic external offset storage.

## 9. Verified example

`code/java-messaging-eda/` runs Spring Boot 4.2.1, Spring Kafka 4.2.1, Jackson 3, and Kafka 4.4.0 via Testcontainers.

- `SpringKafkaTest` (4 tests):
  - `jsonListenerConsumesJackson3Record`: `KafkaTemplate<String, OrderEvent>` with `JacksonJsonSerializer` and `@KafkaListener` with `JacksonJsonDeserializer(OrderEvent.class, false)` consumes the JSON record.
  - `manualAckCommitsOffsetAfterListenerReturns`: `MANUAL_IMMEDIATE` + `Acknowledgment.acknowledge()` commits offset 1 for `manual-ack-group`.
  - `retryableFailureRetriesThenDeadLetters`: `DefaultErrorHandler` with `FixedBackOff(0L, 2L)` attempts 3 deliveries, then `DeadLetterPublishingRecoverer` publishes to `spring-orders-dlt`.
  - `nonRetryableFailureSkipsRetryAndDeadLetters`: `IllegalArgumentException` is non-retryable and reaches `spring-orders-dlt` after 1 attempt.

Run:

```bash
cd code/java-messaging-eda
./gradlew --no-daemon test build
```

The module passes 21 tests.

## 10. Self-check

1. What does a listener container manage, and what does ack mode change?
2. When should a listener use `MANUAL_IMMEDIATE` acknowledgment?
3. How many attempts happen with `FixedBackOff(0L, 2L)`?
4. What are the ordering and compatibility costs of retry topics?
5. Why is a fixed Jackson 3 target type safer than arbitrary type headers?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot 4.2: Kafka Support](https://docs.spring.io/spring-boot/4.2/reference/messaging/kafka.html) | official | Auto-configuration, `spring.kafka.*`, test starter | 2026-12-23 |
| 2 | [Spring Kafka 4.2: What's New](https://docs.spring.io/spring-kafka/reference/4.2/whats-new.html) | official | Spring Kafka 4.2.1 / kafka-clients 4.4.0 | 2026-12-23 |
| 3 | [Sending Messages](https://docs.spring.io/spring-kafka/reference/4.2/kafka/sending-messages.html) and [Headers](https://docs.spring.io/spring-kafka/reference/4.2/kafka/headers.html) | official | `KafkaTemplate`, futures, headers | 2026-12-23 |
| 4 | [@KafkaListener](https://docs.spring.io/spring-kafka/reference/4.2/kafka/receiving-messages/listener-annotation.html), [Container Properties](https://docs.spring.io/spring-kafka/reference/4.2/kafka/container-props.html) | official | Container factory, concurrency, ack modes | 2026-12-23 |
| 5 | [Serdes](https://docs.spring.io/spring-kafka/reference/4.2/kafka/serdes.html) | official | Jackson 3 serializers/deserializers, type info | 2026-12-23 |
| 6 | [Handling Exceptions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html) and [Retry Topics](https://docs.spring.io/spring-kafka/reference/4.2/retrytopic.html) | official | `DefaultErrorHandler`, DLT, retry topics | 2026-12-23 |
| 7 | [Transactions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html), [Testing](https://docs.spring.io/spring-kafka/reference/4.2/testing.html), [Monitoring](https://docs.spring.io/spring-kafka/reference/4.2/kafka/micrometer.html) | official | Transactions, embedded KRaft, Micrometer | 2026-12-23 |
| 8 | `sources/excerpts/05-spring-kafka.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
