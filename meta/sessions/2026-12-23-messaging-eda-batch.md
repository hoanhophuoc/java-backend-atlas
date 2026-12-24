# Session 2026-12-23 — Messaging & EDA batch (Volume 05)

## Objective

Convert all 5 Volume 05 Messaging & Event-Driven Architecture chapters to
latest-only `verified` with official-source packets, a Java 27 / Spring Boot 4.2.1
lab, independent verifier, verification records, bookkeeping, and a local commit.

## Completed

- Lab `code/java-messaging-eda/` (Java 27, Spring Boot 4.2.1):
  - Kafka 4.4.0 (KRaft via Testcontainers `apache/kafka:4.4.0`), Kafka Streams
    4.4.0, Spring Kafka 4.2.1, Spring AMQP 4.2.1, RabbitMQ 4.4.2
    (`rabbitmq:4.4.2-management`), AWS SDK SQS 2.61.7, ElasticMQ 1.6.11,
    PostgreSQL 19.0 (`postgres:19.0-alpine`).
  - 21 tests across `KafkaFundamentalsTest` (4), `SpringKafkaTest` (4),
    `KafkaStreamsTest` (3), `KafkaStreamsIntegrationTest` (1),
    `EventDrivenPatternsTest` (5), `MessagingAlternativesTest` (4).
  - `./gradlew --no-daemon test build` passed (21 tests, 0 failures) after the
    RabbitMQ image switch to 4.4.2.
- Packets: `sources/excerpts/05-kafka-4-fundamentals.md`, `05-spring-kafka.md`,
  `05-kafka-streams.md`, `05-event-driven-patterns.md`,
  `05-messaging-alternatives.md`.
- Chapters verified (2026-12-23): `book/05-messaging-eda/01`–`05`.
- Verification records: `meta/verifications/05-*.md`.
- Versions registry extended to 27 rows: added `kafka` 4.4.0, `kafka-streams`
  4.4.0, `spring-amqp` 4.2.1, `rabbitmq` 4.4.2, `aws-sdk-sqs` 2.61.7.
- Independent verification findings applied:
  - RabbitMQ official docs URLs are unversioned (`/docs/{page}`), not `/docs/4.4/...`.
  - `auto.offset.reset` also applies when a committed offset no longer exists.
  - Kafka Streams `groupBy` repartitioning timing and ksqlDB pull-query
    materialization wording qualified; KIP-1191 DLQ destination/auto-create wording.
  - RabbitMQ 4.3+ `basic.nack` does not increment quorum delivery counts; added.
  - SQS `messages().getFirst()` empty-list guard note added.
- Bookkeeping: `book/index.md` (33 verified / 52 outline),
  `book/05-messaging-eda/README.md`, `book/05-messaging-eda/index.md`,
  `meta/coverage-matrix.md`, `meta/STATE.md`, `meta/sessions/NEXT-SESSION.md`.

## Gates observed

- `python3 scripts/verify_kb.py`: 85 chapters, 33 verified / 52 outline, 0 errors.
- `python3 scripts/verify_sources.py`: 27 version rows, 171 official sources valid.
- `python3 -m unittest discover -s tests -v`: 70 tests OK.
- `.venv/bin/zensical build`: OK.
- `cd code/java-messaging-eda && ./gradlew --no-daemon test build`: 21 tests, 0 failures.
- `git diff --check`: OK.

## Notes

- Boot 4.2 starter naming: use `spring-boot-starter-rabbitmq` for RabbitMQ
  AMQP 0.9.1 (`RabbitTemplate`, `@RabbitListener`, `spring.rabbitmq.*`);
  `spring-boot-starter-amqp` is generic AMQP 1.0.
- Next batch: remaining 52 outlines, starting with Volume 06 API Design.
