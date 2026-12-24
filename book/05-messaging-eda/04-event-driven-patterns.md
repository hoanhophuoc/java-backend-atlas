---
id: 05.event-driven-patterns
title: Outbox, Saga, Idempotency, and Delivery Semantics
part: 05-messaging-eda
chapter: 4
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-kafka: "4.2.1"
  kafka-clients: "4.4.0"
  postgresql: "19.0"
  gradle: "9.9.4"
sources:
  - id: kafka-44-design-semantics
    type: official
    locator: "Apache Kafka 4.4 Design: Message Delivery Semantics"
    url: "https://kafka.apache.org/44/design/design"
  - id: kafka-44-producer-configs
    type: official
    locator: "Apache Kafka 4.4 Producer Configs"
    url: "https://kafka.apache.org/44/configuration/producer-configs"
  - id: kafka-44-consumer-configs
    type: official
    locator: "Apache Kafka 4.4 Consumer Configs"
    url: "https://kafka.apache.org/44/configuration/consumer-configs"
  - id: spring-kafka-42-transactions
    type: official
    locator: "Spring Kafka 4.2: Transactions"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html"
  - id: spring-kafka-42-tips
    type: official
    locator: "Spring Kafka 4.2: Transaction Tips"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/tips.html"
  - id: spring-kafka-42-errors
    type: official
    locator: "Spring Kafka 4.2: Handling Exceptions"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html"
  - id: spring-kafka-42-retrytopic
    type: official
    locator: "Spring Kafka 4.2: Non-Blocking Retries"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/retrytopic.html"
  - id: debezium-outbox-router
    type: official
    locator: "Debezium Documentation: Outbox Event Router"
    url: "https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html"
  - id: microservices-outbox
    type: reference
    locator: "Microservices.io: Transactional Outbox Pattern"
    url: "https://microservices.io/patterns/data/transactional-outbox.html"
  - id: microservices-idempotent-consumer
    type: reference
    locator: "Microservices.io: Idempotent Consumer Pattern"
    url: "https://microservices.io/patterns/communication-style/idempotent-consumer.html"
  - id: microservices-saga
    type: reference
    locator: "Microservices.io: Saga Pattern"
    url: "https://microservices.io/patterns/data/saga.html"
  - id: cloudevents-spec
    type: official
    locator: "CloudEvents v1.0.2 Core Specification"
    url: "https://github.com/cloudevents/spec/blob/v1.0.2/cloudevents/spec.md"
  - id: confluent-schema-evolution
    type: official
    locator: "Confluent Schema Registry: Schema Evolution"
    url: "https://docs.confluent.io/platform/current/schema-registry/fundamentals/schema-evolution.html"
  - id: packet-05-event-driven-patterns
    type: internal
    locator: "sources/excerpts/05-event-driven-patterns.md"
prerequisites:
  - 05.kafka-4-fundamentals
  - 05.spring-kafka
related:
  - 04.postgresql-mvcc-and-vacuum
tags:
  - eda
  - patterns
---

# Outbox, Saga, Idempotency, and Delivery Semantics

> **TL;DR.** At-least-once delivery is the practical default; duplicates and ordering gaps are normal. Solve dual writes with a transactional outbox (business row + event row in one DB transaction), publish from a relay, and make consumers idempotent with an inbox keyed by a unique event ID. Use Kafka transactions for Kafka-to-Kafka atomicity with `read_committed` consumers, and sagas with idempotent compensations for multi-step business workflows. Never assume Kafka transactions commit a database or HTTP call.

## 1. Why it matters / mental model

An event-driven workflow spans failure boundaries: the database commits, then the process crashes before publishing; the broker delivers twice; a consumer retries after a partial side effect; two services update in different orders. Without explicit delivery and consistency rules, the system drifts.

Mental model:

```text
Business transaction:
  UPDATE business table + INSERT outbox event   (one DB commit)
Relay:
  SELECT unpublished outbox rows -> publish to Kafka -> mark published
Consumer:
  INSERT inbox(event_id) ON CONFLICT DO NOTHING -> apply side effect -> commit
Saga:
  local step 1 -> local step 2 -> failure -> idempotent compensations
```

Kafka defines at-most-once (may lose, never redeliver), at-least-once (never lose, may redeliver), and exactly-once (processed once and only once) relative to a stated failure model [Kafka design](https://kafka.apache.org/44/design/design). The broker cannot know whether an external database or HTTP side effect succeeded, so end-to-end correctness is a system property built from idempotency, transactions, and outbox/inbox patterns.

## 2. How it works (deep dive)

**Kafka delivery building blocks.** The idempotent producer (`enable.idempotence`, default true) prevents duplicates from producer retries within a producer session; `transactional.id` enables a transactional producer and implies idempotence [Producer configs](https://kafka.apache.org/44/configuration/producer-configs). A transactional producer can write records to multiple partitions/topics atomically. Consumers with `isolation.level=read_committed` hide aborted transactional records and read up to the last stable offset (LSO); `read_uncommitted` is the default [Consumer configs](https://kafka.apache.org/44/configuration/consumer-configs). Kafka documents a stronger exactly-once option when processing results and offsets are stored atomically in the same external system [KafkaConsumer Javadoc](https://kafka.apache.org/44/javadoc/org/apache/kafka/clients/consumer/KafkaConsumer.html). Kafka transactions do not atomically commit an arbitrary database or HTTP API.

**Dual-write problem and transactional outbox.** Writing to a database and publishing to Kafka as two separate operations can lose one side on crash or yield an event for a rolled-back transaction. Transactional outbox writes the business state and the event row in one database transaction; a relay/CDC process publishes the outbox later [Debezium Outbox Event Router](https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html), [Microservices.io outbox](https://microservices.io/patterns/data/transactional-outbox.html). The relay may publish and crash before marking the row published, so **duplicates remain possible**; consumers must still be idempotent. A polling relay uses `SELECT ... FOR UPDATE SKIP LOCKED` to claim batches, publishes, and marks rows in the same DB transaction (or uses CDC for lower latency).

**Idempotent consumer / inbox.** An idempotent consumer records processed event IDs and discards repeats; repeated processing must have the same effect as one processing [Microservices.io idempotent consumer](https://microservices.io/patterns/communication-style/idempotent-consumer.html). Implement the dedupe with a database unique key (`event_id` primary key or unique constraint) and insert inside the same transaction as the side effect. A check-then-insert in application code has a race under concurrent duplicate delivery; `INSERT ... ON CONFLICT DO NOTHING` or a unique constraint lets the database arbitrate. Keep an expiry/retention policy for inbox rows.

**Event identity and envelopes.** Give every event a stable ID and type. CloudEvents requires `source` and `id`; uniqueness is per `(source, id)` pair and a resend may reuse the same ID so consumers can deduplicate [CloudEvents](https://github.com/cloudevents/spec/blob/v1.0.2/cloudevents/spec.md). Include an event version/schema version and document compatibility; Schema Registry supports BACKWARD (default, non-transitive), FORWARD, FULL, and transitive compatibility checks, which is a registry feature rather than an Apache Kafka built-in [Schema Evolution](https://docs.confluent.io/platform/current/schema-registry/fundamentals/schema-evolution.html).

**Retries and dead letters.** Classify failures: transient (timeout, lock conflict, downstream unavailable) can retry with backoff; permanent (invalid payload, business rule violation) should go directly to a DLT. `DefaultErrorHandler` with `FixedBackOff` retries in place and can publish to a DLT via `DeadLetterPublishingRecoverer`; non-retryable exceptions skip retries [Spring Kafka errors](https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html). `@RetryableTopic` creates non-blocking retry topics and a DLT, but loses ordering for that topic and is not supported with batch listeners or container transactions [Spring Kafka retry topics](https://docs.spring.io/spring-kafka/reference/4.2/retrytopic.html). DLTs need monitoring, retention, and a replay procedure.

**Sagas and compensation.** A saga is a sequence of local transactions; when a business step fails, compensating transactions undo prior completed steps [Microservices.io saga](https://microservices.io/patterns/data/saga.html). Orchestration centralizes the workflow in a coordinator; choreography lets services react to each other's events. Every step and compensation must be idempotent because retries/duplicates are expected. Persist saga state so a crash can resume; add timeouts and alerts for stuck workflows. Keep short single-service work in one ACID transaction rather than inventing a saga.

**Ordering.** Kafka orders per partition. Partition by the entity key (`orderId`, `customerId`) for per-entity order, and version events or compare timestamps/sequence numbers for out-of-order updates. Retries/retry topics and concurrent consumers can reorder work; do not assume global ordering across keys.

**Spring Kafka transactions.** `KafkaTransactionManager` coordinates Kafka template/listener work when template and manager share the same `ProducerFactory`; listener exceptions roll back by default and `AfterRollbackProcessor` controls redelivery [Spring Kafka transactions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html). When chaining DB and Kafka transactions, Spring notes the DB commit happens first; if the Kafka commit then fails, the record can be redelivered and the DB update should be idempotent [Transaction tips](https://docs.spring.io/spring-kafka/reference/4.2/tips.html). Prefer the outbox + idempotent consumer for database-backed services.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Kafka 4.2.1 / PostgreSQL 19.0)

Transactional outbox write (from `OutboxService`):

```java
try (Connection connection = dataSource.getConnection()) {
    connection.setAutoCommit(false);
    try {
        try (PreparedStatement order = connection.prepareStatement(
                "INSERT INTO orders(order_id, amount, status) VALUES (?, ?, 'PLACED')")) {
            order.setString(1, event.orderId());
            order.setInt(2, amount);
            order.executeUpdate();
        }
        try (PreparedStatement outbox = connection.prepareStatement(
                "INSERT INTO outbox(event_id, topic, payload) VALUES (?, 'outbox-orders', ?)")) {
            outbox.setString(1, event.eventId());
            outbox.setString(2, eventPayload(event));
            outbox.executeUpdate();
        }
        connection.commit();
    } catch (SQLException e) {
        connection.rollback();
        throw e;
    }
}
```

Polling relay (from `OutboxService.publishPending`): claim unpublished rows with `FOR UPDATE SKIP LOCKED`, send to Kafka, mark published, commit. If publishing fails before commit, the row stays unpublished and is retried later; consumers deduplicate.

Idempotent inbox (from `InboxService`):

```java
try (Connection connection = dataSource.getConnection();
     PreparedStatement insert = connection.prepareStatement(
             "INSERT INTO inbox(event_id) VALUES (?) ON CONFLICT (event_id) DO NOTHING")) {
    insert.setString(1, eventId);
    return insert.executeUpdate() == 1;
}
```

Saga compensation (from `SagaOrchestrator`) runs local DB steps in one transaction and releases reserved inventory when payment exceeds the limit:

```java
boolean reserved = reserve(connection, orderId);
if (amount <= paymentLimit) {
    state(connection, orderId, "COMPLETED");
    connection.commit();
    return new SagaResult(orderId, "COMPLETED", reserved, false);
}
boolean released = release(connection, orderId);
state(connection, orderId, "COMPENSATED");
connection.commit();
return new SagaResult(orderId, "COMPENSATED", reserved, released);
```

Kafka transactional producer settings in the lab:

```java
producerProps.put(ProducerConfig.TRANSACTIONAL_ID_CONFIG, "tx-" + UUID.randomUUID());
// consumer
consumerProps.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");
```

## 4. Latest capabilities in the pinned version (current APIs only)

- Kafka 4.4 idempotent/transactional producers, `transactional.id`, and LSO/`read_committed` behavior [Producer configs](https://kafka.apache.org/44/configuration/producer-configs), [Consumer configs](https://kafka.apache.org/44/configuration/consumer-configs).
- Kafka 4.4 external-offset atomic storage guidance for stronger exactly-once guarantees [KafkaConsumer Javadoc](https://kafka.apache.org/44/javadoc/org/apache/kafka/clients/consumer/KafkaConsumer.html).
- Spring Kafka 4.2.1 `KafkaTransactionManager`, `AfterRollbackProcessor`, `DefaultErrorHandler`, and `@RetryableTopic` [Transactions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html), [Retry topics](https://docs.spring.io/spring-kafka/reference/4.2/retrytopic.html).
- Spring Boot 4.2.1 + PostgreSQL 19.0 + Testcontainers 2.0.5 for deterministic DB+bus failure tests.
- CloudEvents 1.0.2 `source`/`id` identity for deduplicable events [CloudEvents](https://github.com/cloudevents/spec/blob/v1.0.2/cloudevents/spec.md).

## 5. Alternatives and trade-offs

- **Outbox vs CDC:** an app-managed outbox is easy to test and uses the existing DB transaction; CDC via Debezium reduces polling latency but adds connector operations and schema coupling.
- **Choreography vs orchestration:** choreography decouples services but makes flows hard to observe; orchestration centralizes state and compensation but adds a coordinator.
- **Kafka transactions vs outbox/idempotency:** Kafka transactions coordinate Kafka records/offsets; cross-system DB+Kafka consistency needs outbox/inbox or atomic offsets in the external system.
- **Blocking retry vs retry topic:** blocking retry preserves order and is simple; retry topics preserve throughput but lose topic ordering.
- **DLQ vs infinite retry:** DLQ isolates poison messages and enables replay; infinite retry stalls partitions and hides failures.
- **When not to use a saga:** short single-service transactions should stay local ACID; avoid distributed workflows without a clear service/data boundary.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| DB change must emit event | Transactional outbox (+ polling or CDC relay) | Separate DB commit and Kafka publish |
| Duplicate delivery possible | Unique inbox key + idempotent side effect | Check-then-insert without DB constraint |
| Long multi-service workflow | Saga with persisted state and idempotent compensation | Distributed DB transaction or non-idempotent retries |
| Poison message | Retry backoff + DLT + replay runbook | Infinite in-place retry |
| Kafka-only multi-record atomicity | Transactional producer + `read_committed` consumer | Expecting transactions to cover DB/HTTP |
| Per-entity ordering | Partition by entity key + event version | Assuming global order or ignoring retries |

## 7. Production checklist

- [ ] Outbox/inbox tables are indexed, cleaned/archived, and monitored for backlog.
- [ ] Relay is idempotent and handles publish-then-crash duplicates; consumers deduplicate by event ID.
- [ ] Retry/DLT policy, retention, alerting, and replay tooling exist.
- [ ] Saga state, timeouts, idempotent steps/compensations, and stuck-workflow alerts exist.
- [ ] Event envelope includes ID, source, type, and schema version; compatibility policy is documented.
- [ ] Failure-path tests cover duplicate delivery, aborted transaction, relay crash, and compensation replay.

## 8. Pitfalls

1. **Dual write without outbox/CDC:** one side commits and the other fails; data diverges.
2. **Check-then-insert dedupe race:** concurrent duplicates both pass; rely on a unique constraint/atomic insert.
3. **Assuming Kafka EOS covers external systems:** Kafka transactions do not commit DB/HTTP side effects; use inbox/idempotency.
4. **Non-idempotent saga steps:** retries double-charge or double-release; make every step and compensation idempotent.
5. **Ignoring ordering after retries:** retry topics and partitions can reorder updates; key by entity and version events.
6. **DLQ without replay/monitoring:** poison records accumulate invisibly; alert and document replay.

## 9. Verified example

`code/java-messaging-eda/` runs PostgreSQL 19.0 and Kafka 4.4.0 via Testcontainers on Java 27 / Spring Boot 4.2.1.

- `EventDrivenPatternsTest` (5 tests):
  - `transactionalOutboxCommitsOrderAndEventAtomically`: order + outbox commit together; a duplicate outbox event ID rolls back the order insert.
  - `outboxPublisherPublishesAndMarksRows`: `publishPending` publishes one row to Kafka, marks it published, and a second poll publishes zero rows; the consumed payload contains the order ID.
  - `inboxUniqueKeyMakesConcurrentConsumersIdempotent`: 8 virtual-thread tasks contend on `insert ... on conflict do nothing`; exactly one claims the event.
  - `failedSagaStepRunsIdempotentCompensation`: failed payment moves inventory `RESERVED -> RELEASED` and state to `COMPENSATED`; replay is idempotent; approved payment ends `COMPLETED`.
  - `transactionalProducerHidesAbortedRecordsFromReadCommittedConsumer`: aborting writes to two topics hides them from a `read_committed` consumer; a committed transaction exposes both.

Run:

```bash
cd code/java-messaging-eda
./gradlew --no-daemon test build
```

The module passes 21 tests.

## 10. Self-check

1. Why is a database commit plus Kafka publish a dual-write hazard, and how does outbox fix it?
2. What makes an inbox idempotent under concurrent duplicate delivery?
3. When do you choose saga orchestration over choreography?
4. What does `read_committed` hide, and what does Kafka EOS not cover?
5. Why must retry/DLT handling preserve or explicitly abandon ordering?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Kafka 4.4 Design](https://kafka.apache.org/44/design/design) | official | Delivery semantics definitions | 2026-12-23 |
| 2 | [Producer Configs](https://kafka.apache.org/44/configuration/producer-configs) and [Consumer Configs](https://kafka.apache.org/44/configuration/consumer-configs) | official | Idempotence, transactions, `read_committed`, LSO | 2026-12-23 |
| 3 | [Spring Kafka Transactions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html) and [Tips](https://docs.spring.io/spring-kafka/reference/4.2/tips.html) | official | Transaction manager, rollback, DB/Kafka ordering | 2026-12-23 |
| 4 | [Handling Exceptions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html) and [Retry Topics](https://docs.spring.io/spring-kafka/reference/4.2/retrytopic.html) | official | Backoff, DLT, retry-topic constraints | 2026-12-23 |
| 5 | [Debezium Outbox Event Router](https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html) | official | Transactional outbox and CDC relay | 2026-12-23 |
| 6 | [Microservices.io Outbox](https://microservices.io/patterns/data/transactional-outbox.html), [Idempotent Consumer](https://microservices.io/patterns/communication-style/idempotent-consumer.html), [Saga](https://microservices.io/patterns/data/saga.html) | reference | Outbox duplicate caveat, inbox, saga compensation | 2026-12-23 |
| 7 | [CloudEvents 1.0.2](https://github.com/cloudevents/spec/blob/v1.0.2/cloudevents/spec.md) and [Schema Evolution](https://docs.confluent.io/platform/current/schema-registry/fundamentals/schema-evolution.html) | official | Event identity and compatibility | 2026-12-23 |
| 8 | `sources/excerpts/05-event-driven-patterns.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
