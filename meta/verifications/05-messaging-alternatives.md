---
chapter: 05.messaging-alternatives
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: RabbitMQ, SQS, and Broker Trade-offs

## Claims checked

Fresh-context independent source checks were run against official documentation (Kafka 4.4 docs/Javadocs, Spring Boot 4.2 and Spring Kafka/Spring AMQP 4.2 docs/APIs, AWS SQS docs, RabbitMQ 4.4 docs, CloudEvents/Schema Registry/Microservices.io references) for the claims below. The verifier had no workspace file access, so chapter claims and code API assumptions were supplied as an explicit claim list; corrections were applied to the chapter text after the findings and the repository gates were re-run.

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Spring Boot 4.2 starters: `spring-boot-starter-amqp` generic AMQP 1.0/Qpid ProtonJ2, `spring-boot-starter-amqp-rabbitmq` RabbitMQ AMQP 1.0, `spring-boot-starter-rabbitmq` RabbitMQ AMQP 0.9.1 (`RabbitTemplate`, `@RabbitListener`, `spring.rabbitmq.*`); module/package move confirmed. | Spring Boot 4.2 AMQP reference / 4.2 release notes | yes |
| 2 | RabbitMQ 4.4.2 is current; `rabbitmq:4.4.2-management` exists; unversioned official docs at `/docs/{page}` cover exchanges, confirms, nack, prefetch, queues, quorum queues, DLX. | RabbitMQ release info / docs / Docker image | yes — version-prefixed URLs corrected to canonical unversioned paths |
| 3 | RabbitMQ routing/durability: exchange types, bindings, durable queues + persistent messages, quorum queues, ack/nack/requeue, prefetch 0 unlimited, publisher confirms, TTL/DLX causes. From 4.3 `basic.nack` does not increment quorum delivery count. | RabbitMQ docs (exchanges, queues, quorum-queues, confirms, nack, consumer-prefetch, dlx) | yes — 4.3 nack nuance added |
| 4 | Spring AMQP 4.2.1: `RabbitTemplate`, `@RabbitListener`, ack modes AUTO/MANUAL/NONE, `defaultRequeueRejected`, `ConditionalRejectingErrorHandler`, Jackson 3 `JacksonJsonMessageConverter`, trusted packages via `getJavaTypeMapper().addTrustedPackages`. | Spring AMQP 4.2 reference / API | yes |
| 5 | SQS: standard at-least-once/best-effort ordering; FIFO per `MessageGroupId` with dedupe; visibility timeout redelivery; long polling; default 4-day retention (1 min–14 days); batch 10; ReceiveMessage up to 10; redrive `maxReceiveCount`; IAM and SSE-SQS/SSE-KMS. | AWS SQS Developer Guide | yes |
| 6 | AWS SDK for Java v2 `software.amazon.awssdk:sqs`; `SqsClient` builder/requests; `messages()` is a list, `getFirst()` needs non-empty guard; version 2.61.7 exists. | AWS SDK v2 docs / Maven Central / GitHub release | yes — empty-list guard note added |
| 7 | RabbitMQ Java client `basicPublish("", queue, ...)`, `basicGet`, `basicNack` overloads and default exchange routing. | RabbitMQ Java client Channel API / docs | yes |
| 8 | Testcontainers RabbitMQ module; ElasticMQ 1.6.11 is a third-party SQS-compatible emulator (port 9324), not full AWS parity. | Testcontainers / ElasticMQ | yes |
| 9 | Lab verifies topic exchange routing + Jackson round-trip, nack to DLX/DLQ, SQS visibility redelivery, and redrive maxReceiveCount=2. | `MessagingAlternativesTest` local run on RabbitMQ 4.4.2 + ElasticMQ 1.6.11 | yes |

## Code and gates

- [x] Lab: `code/java-messaging-eda` — `./gradlew --no-daemon test build` passed (21 tests, 0 failures) on Java 27 / Spring Boot 4.2.1, Kafka 4.4.0, RabbitMQ 4.4.2, ElasticMQ 1.6.11, PostgreSQL 19.0.
- [x] `python3 scripts/verify_kb.py` — 85 chapters, 33 verified / 52 outline, 0 errors.
- [x] `python3 scripts/verify_sources.py` — 27 version rows, 171 official sources valid.
- [x] `python3 -m unittest discover -s tests -v`, `.venv/bin/zensical build`, `git diff --check`.

## Findings

Two corrections applied: RabbitMQ doc URLs changed from `/docs/4.4/...` (404) to canonical `/docs/...`; SDK `getFirst()` guarded for empty results and RabbitMQ 4.3+ quorum `basic.nack` nuance added.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
