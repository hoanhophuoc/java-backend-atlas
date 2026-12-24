# Messaging & Event-Driven Architecture — Volume README

Books: Kafka: The Definitive Guide 2e, Mastering Kafka Streams & ksqlDB, Enterprise Integration Patterns. Kafka 4 KRaft-only: official docs.

Site overview: [`index.md`](index.md)

## Chapters

| # | Chapter | ID | Level | Status |
|---:|---|---|---|---|
| 1 | [Kafka 4 Fundamentals and KRaft](01-kafka-4-fundamentals.md) | `05.kafka-4-fundamentals` | middle | verified |
| 2 | [Spring Kafka Producers and Consumers](02-spring-kafka.md) | `05.spring-kafka` | middle | verified |
| 3 | [Kafka Streams and ksqlDB](03-kafka-streams.md) | `05.kafka-streams` | senior | verified |
| 4 | [Outbox, Saga, Idempotency, and Delivery Semantics](04-event-driven-patterns.md) | `05.event-driven-patterns` | senior | verified |
| 5 | [RabbitMQ, SQS, and Broker Trade-offs](05-messaging-alternatives.md) | `05.messaging-alternatives` | senior | verified |

Lab: [`code/java-messaging-eda/`](../../code/java-messaging-eda/) — Java 27 / Spring Boot 4.2.1, Kafka 4.4.0, Kafka Streams 4.4.0, RabbitMQ 4.4.2, AWS SDK SQS 2.61.7, PostgreSQL 19.0, 21 tests across all 5 chapters.

Authoring workflow: `meta/authoring-protocol.md`. Live status: `meta/STATE.md`.
