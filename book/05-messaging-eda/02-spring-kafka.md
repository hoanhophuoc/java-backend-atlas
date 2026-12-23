---
id: 05.spring-kafka
title: Spring Kafka Producers and Consumers
part: 05-messaging-eda
chapter: 2
level: middle
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
  spring-kafka: 4.2.1
  kafka-clients: 4.4.0
sources: []
prerequisites: []
related: []
tags:
- spring-kafka
- kafka
---

# Spring Kafka Producers and Consumers

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** Spring Kafka hides boilerplate but error handling, acknowledgments, retries, and listener container concurrency decide whether messages are lost or processed safely.
- **Mental model:** `KafkaTemplate` producer + listener container/`@KafkaListener` consumer with converter, error handler, and offset/ack management; serialization and retry policy cross the whole chain.
- **Learning outcomes:** configure producers/consumers; bind listeners; handle retries/DLQ; manage acks/transactions; test with Testcontainers; monitor listeners.
- **Prerequisites / artifact:** chapter 01 Kafka fundamentals, Spring Boot basics; lab with producer/listener, retry/DLQ, error handling, and integration tests.

## 2. How it works (deep dive)

- Auto-configuration: `KafkaProperties`, producer/consumer factories, `KafkaTemplate`, listener container factory, Boot property binding.
- Producing: `send`/`sendDefault`, callbacks/futures, headers, keys, partitions, serializers, transaction usage, idempotence, batching/compression.
- Consuming: `@KafkaListener` binding, topics/partitions/pattern, concurrency, manual vs record/batch ack modes, `Acknowledgment`, `ConsumerSeekAware`, container lifecycle.
- Conversion: `JsonSerializer`/`JsonDeserializer` (Jackson 3 in Boot 4.2.1), type mappings/trusted packages (security), string/byte/header converters, error handling for poison messages.
- Error handling: `CommonErrorHandler`, `DefaultErrorHandler`, fixed/backoff retry, `DeadLetterPublishingRecoverer`, non-retryable exceptions, retry topics vs DLQ, idempotent consumers.
- Transactions/outbox: Kafka transactions vs DB transaction/outbox pattern; exactly-once caveats.
- Testing/observability: `@EmbeddedKafka` vs Testcontainers, `@SpringBootTest` listener tests, Awaitility, Micrometer/Kafka client metrics, consumer lag.
- Concurrency: partition assignment vs concurrency, ordering per partition, rebalance behavior and graceful shutdown.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / spring-kafka=4.2.1 / kafka-clients=4.4.0)

- **Version-pinned setup:** Boot 4.2.1 BOM, Spring Kafka 4.2.1, Kafka clients 4.4.0, Kafka 4 KRaft Testcontainers, Java 27 toolchain.
- **Guided labs:** produce JSON event and consume with `@KafkaListener`; poison message → retry → DLQ; manual ack after service call; batch listener/concurrency test; transaction/outbox stub.
- **Best practices:** explicit error handler/DLQ; idempotent listener; manual ack for side effects; JSON type constraints; test against real Kafka; monitor lag/retries.
- **Code module (planned):** `code/java-spring-kafka/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Kafka 4.2.1 producers, consumers, listeners, containers, error handlers, and retry topics.
- Kafka clients 4.4.0 and Jackson 3.1.9 converter behavior under Spring Boot 4.2.1.

## 5. Alternatives and trade-offs

- **`@KafkaListener` vs manual consumer poll loop:** annotation gives container lifecycle/DI; manual loop gives exact control but more boilerplate.
- **DefaultErrorHandler retries vs retry topic:** in-place retry blocks partition; retry topic preserves ordering/throughput but adds topics/ops.
- **Record vs batch listener:** record is simpler/ordered; batch improves throughput but complicates ack/error handling.
- **Kafka transactions vs outbox/idempotency:** EOS helps Kafka-to-Kafka; DB+Kafka needs outbox/idempotency or transactions carefully.
- **When not to use Spring Kafka abstraction:** custom low-level consumer/producer requirements may need direct client.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Standard event listener | `@KafkaListener` + explicit error handler | Swallowing exceptions silently |
| Side-effect processing | Manual ack after success + idempotency | Ack before DB commit |
| Poison message | Backoff retry + DLQ/retry topic | Infinite retry blocking partition |
| High throughput batch | Batch listener with bounded size | Unbounded batch/timeout risks |
| DB + Kafka consistency | Outbox + idempotent consumer | Assuming Kafka transaction covers DB |

## 7. Production checklist

- [ ] Error handler/DLQ/retry policy explicit and monitored.
- [ ] Ack mode matches processing side effects; idempotency enforced.
- [ ] JSON deserialization type/package trust restricted; headers validated.
- [ ] Consumer lag, retries, DLQ size, and listener errors alerted.
- [ ] Graceful shutdown/container concurrency tuned; integration tests use real Kafka.

## 8. Pitfalls

1. **Swallowing listener exceptions** — offset commits and message is lost; use error handler and monitoring.
2. **Auto ack before side effect** — crash loses work; manual ack after idempotent commit.
3. **Poison message blocking partition** — endless retries stall all keys; DLQ/non-retryable classification.
4. **Unsafe JSON deserialization** — trusted packages/wildcard types can instantiate dangerous classes; restrict types.
5. **Assuming `@KafkaListener` transactions cover DB writes** — use outbox/idempotency for cross-system consistency.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** Testcontainers Kafka test producing/consuming JSON, retry→DLQ test, manual ack after service call, idempotency duplicate test, and lag/consumer-group assertion.
- **Evidence required at verification:** Gradle test output, captured logs/metrics, deterministic listener assertions.

## 10. Self-check

1. What does a Spring Kafka listener container manage for you?
2. How do retries and DLQs interact with partition ordering?
3. When must a listener use manual acknowledgments?
4. How do you test Kafka listeners reliably?

## 11. Sources

- **Target official sources:** Spring Kafka 4.2.1 reference, Spring Boot 4.2.1 Kafka docs/properties, Apache Kafka 4 client docs, Jackson 3 converter docs.
- **Volume books:** Kafka: The Definitive Guide 2e; Enterprise Integration Patterns; Learning Spring Boot 4.2.1.
- **Packet plan:** create `sources/excerpts/05-spring-kafka.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
