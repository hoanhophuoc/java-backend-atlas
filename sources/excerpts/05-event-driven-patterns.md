---
id: packet.05.event-driven-patterns
chapter: 05.event-driven-patterns
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", spring_kafka: "4.2.1", kafka_clients: "4.4.0", postgresql: "19.0" }
status: complete
---

# Research Packet: Outbox, Saga, Idempotency, and Delivery Semantics

## Official excerpts (accessed 2026-12-23)

- Apache Kafka 4.4 Design: Message Delivery Semantics — https://kafka.apache.org/44/design/design
  - Defines at-most-once (may be lost, never redelivered), at-least-once (never lost, may be redelivered), and exactly-once (processed once and only once) under a stated failure model. Guarantees depend on producer/consumer behavior.
- Kafka 4.4 Producer Configs / KafkaProducer API — https://kafka.apache.org/44/configuration/producer-configs and https://kafka.apache.org/44/javadoc/org/apache/kafka/clients/producer/KafkaProducer.html
  - The idempotent producer prevents duplicates from producer retries within a single producer session; `transactional.id` enables transactions and implies idempotence. Transactional producers can write to multiple Kafka topics/partitions atomically.
- Kafka 4.4 Consumer Configs / KafkaConsumer API — https://kafka.apache.org/44/configuration/consumer-configs and https://kafka.apache.org/44/javadoc/org/apache/kafka/clients/consumer/KafkaConsumer.html
  - `isolation.level=read_committed` hides aborted transactional records and reads up to the last stable offset (LSO); `read_uncommitted` is default. Kafka documents storing processing results and offsets atomically in the same external system as a stronger exactly-once option; Kafka transactions alone do not atomically commit arbitrary external side effects.
- Spring Kafka 4.2 Transactions — https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html
  - `KafkaTransactionManager` works with Spring transactions when template and transaction manager share the same `ProducerFactory`; a listener exception rolls back by default and `AfterRollbackProcessor` controls redelivery/recovery.
- Spring Kafka 4.2 Transaction Tips — https://docs.spring.io/spring-kafka/reference/4.2/tips.html
  - When chaining database and Kafka transactions, the database commit occurs first; if Kafka commit fails, the record can be redelivered, so the DB update should be idempotent.
- Spring Kafka 4.2 Handling Exceptions / Non-Blocking Retries — https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html and https://docs.spring.io/spring-kafka/reference/4.2/retrytopic.html
  - `DefaultErrorHandler` with a recoverer/backoff supports blocking retries and DLT publishing; `@RetryableTopic` creates non-blocking retry topics and a DLT, but loses ordering for that topic and is not supported with batch listeners or container transactions.
- Debezium Outbox Event Router — https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html
  - Transactional outbox writes business state and the event in one database transaction; a relay/CDC process publishes later, avoiding inconsistency between service state and emitted events.
- Microservices.io: Transactional Outbox — https://microservices.io/patterns/data/transactional-outbox.html
  - The relay may publish and fail before recording success, so duplicates remain possible and consumers still need deduplication.
- Microservices.io: Idempotent Consumer — https://microservices.io/patterns/communication-style/idempotent-consumer.html
  - A consumer records processed message IDs and discards repeats; repeated processing must have the same effect as one processing.
- Microservices.io: Saga — https://microservices.io/patterns/data/saga.html
  - A saga is a sequence of local transactions; when a business step fails, compensating transactions undo prior completed steps.
- CloudEvents v1.0.2 Core Specification — https://github.com/cloudevents/spec/blob/v1.0.2/cloudevents/spec.md
  - CloudEvents requires `source` and `id` attributes; the producer uniqueness scope is the `(source, id)` pair and a resend may reuse the same ID for consumer deduplication.
- Confluent Schema Evolution — https://docs.confluent.io/platform/current/schema-registry/fundamentals/schema-evolution.html
  - Schema Registry compatibility checks support BACKWARD (default, non-transitive), FORWARD, FULL, and transitive modes; this is a Schema Registry feature, not an Apache Kafka built-in guarantee.
- Spring Kafka 4.2 Testing — https://docs.spring.io/spring-kafka/reference/4.2/testing.html
  - Embedded Kafka testing for Kafka 4.x uses `EmbeddedKafkaKraftBroker`; the lab uses Testcontainers Kafka 4.4.0 and PostgreSQL 19.0 for deterministic integration tests.

## Lab evidence (`code/java-messaging-eda/`, 2026-12-23)

- `EventDrivenPatternsTest` against PostgreSQL 19.0 and Kafka 4.4.0 (5 tests):
  - `transactionalOutboxCommitsOrderAndEventAtomically`: order and outbox inserted in one DB transaction; a duplicate outbox event ID rolls back the order insert;
  - `outboxPublisherPublishesAndMarksRows`: `OutboxService.publishPending` reads unpublished rows with `FOR UPDATE SKIP LOCKED`, publishes to Kafka, marks `published=true`, and a second poll publishes 0 rows;
  - `inboxUniqueKeyMakesConcurrentConsumersIdempotent`: 8 virtual-thread tasks call `INSERT ... ON CONFLICT DO NOTHING`; exactly 1 claims the event;
  - `failedSagaStepRunsIdempotentCompensation`: failed payment moves inventory `RESERVED -> RELEASED` and saga state to `COMPENSATED`; replay is idempotent; approved payment ends `COMPLETED`;
  - `transactionalProducerHidesAbortedRecordsFromReadCommittedConsumer`: aborting writes to two topics hides both records from a `read_committed` consumer; a committed transaction exposes both.

## Open questions

- None blocking. CDC/Debezium relay deployment, schema compatibility service, and multi-service saga orchestration are described from sources; lab uses a polling publisher, single Postgres, and an in-process saga orchestrator with local DB steps.
