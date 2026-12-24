---
chapter: 05.spring-kafka
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Spring Kafka Producers and Consumers

## Claims checked

Fresh-context independent source checks were run against official documentation (Kafka 4.4 docs/Javadocs, Spring Boot 4.2 and Spring Kafka/Spring AMQP 4.2 docs/APIs, AWS SQS docs, RabbitMQ 4.4 docs, CloudEvents/Schema Registry/Microservices.io references) for the claims below. The verifier had no workspace file access, so chapter claims and code API assumptions were supplied as an explicit claim list; corrections were applied to the chapter text after the findings and the repository gates were re-run.

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Boot 4.2 `spring.kafka.*` auto-configuration for producer/consumer factories, `KafkaTemplate`, listener container factory, and `KafkaAdmin`; Spring Kafka 4.2 requires `kafka-clients` 4.4.0. | Spring Boot 4.2 Kafka / Spring Kafka 4.2 What's New | yes |
| 2 | `KafkaTemplate.send` overloads return `CompletableFuture<SendResult<...>>`; headers map to Kafka record headers. | Spring Kafka 4.2 Sending Messages / Headers | yes |
| 3 | Ack modes `BATCH` default, `RECORD`, `MANUAL`, `MANUAL_IMMEDIATE`; `MANUAL_IMMEDIATE` commits when `acknowledge()` runs on the consumer thread. | Spring Kafka 4.2 Container Properties / Message Listeners | yes |
| 4 | Jackson 3 classes `JacksonJsonSerializer`, `JacksonJsonDeserializer`, `JacksonJsonSerde`; `JacksonJsonDeserializer(OrderEvent.class, false)` is valid; `JacksonJsonSerializer` uses Jackson 3 `TypeReference`. | Spring Kafka 4.2.x API Javadocs | yes |
| 5 | `DefaultErrorHandler` with `FixedBackOff(0L, 2L)` = initial + 2 retries = 3 attempts; `DeadLetterPublishingRecoverer`; `addNotRetryableExceptions`. | Spring Kafka 4.2 Handling Exceptions / Recoverer API | yes |
| 6 | `@RetryableTopic` non-blocking retries lose ordering and are unsupported with batch listeners and container transactions. | Spring Kafka 4.2 Retry Topics | yes |
| 7 | `KafkaTransactionManager` and template share `ProducerFactory`; rollback default; DB commits before Kafka and Kafka commit failure can redeliver, so DB update must be idempotent. | Spring Kafka 4.2 Transactions / Tips | yes |
| 8 | Spring Kafka 4.x uses `EmbeddedKafkaKraftBroker`; Boot provides `spring-boot-starter-kafka-test`; Micrometer timers `spring.kafka.listener`/`spring.kafka.template` with a single `MeterRegistry`. | Spring Kafka 4.2 Testing / Monitoring / Boot coordinates | yes |
| 9 | Lab verifies JSON listener, manual ack commit, 3-attempt retry to DLT, and non-retryable 1-attempt to DLT. | `SpringKafkaTest` local run → `code/java-messaging-eda` | yes |

## Code and gates

- [x] Lab: `code/java-messaging-eda` — `./gradlew --no-daemon test build` passed (21 tests, 0 failures) on Java 27 / Spring Boot 4.2.1, Kafka 4.4.0, RabbitMQ 4.4.2, ElasticMQ 1.6.11, PostgreSQL 19.0.
- [x] `python3 scripts/verify_kb.py` — 85 chapters, 33 verified / 52 outline, 0 errors.
- [x] `python3 scripts/verify_sources.py` — 27 version rows, 171 official sources valid.
- [x] `python3 -m unittest discover -s tests -v`, `.venv/bin/zensical build`, `git diff --check`.

## Findings

No blocking findings after corrections.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
