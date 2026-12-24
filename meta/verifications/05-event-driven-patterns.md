---
chapter: 05.event-driven-patterns
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Outbox, Saga, Idempotency, and Delivery Semantics

## Claims checked

Fresh-context independent source checks were run against official documentation (Kafka 4.4 docs/Javadocs, Spring Boot 4.2 and Spring Kafka/Spring AMQP 4.2 docs/APIs, AWS SQS docs, RabbitMQ 4.4 docs, CloudEvents/Schema Registry/Microservices.io references) for the claims below. The verifier had no workspace file access, so chapter claims and code API assumptions were supplied as an explicit claim list; corrections were applied to the chapter text after the findings and the repository gates were re-run.

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | At-most-once, at-least-once, exactly-once definitions relative to a failure model; transactions can cover Kafka writes/offsets but not external DB/HTTP side effects. | Kafka 4.4 Design / Consumer Configs / KafkaConsumer Javadoc | yes |
| 2 | Transactional outbox stores business row + event row in one DB txn; publish-then-crash can duplicate; `FOR UPDATE SKIP LOCKED` claims batches. | Debezium Outbox Router / PostgreSQL SELECT / Microservices.io outbox | yes |
| 3 | Idempotent consumer: check-then-insert races; DB unique constraint/`INSERT ... ON CONFLICT DO NOTHING` arbitrates concurrent duplicates. | PostgreSQL INSERT / Microservices.io idempotent consumer | yes |
| 4 | Event identity: CloudEvents requires `source` and `id`; uniqueness per `(source,id)`; resend may reuse same ID. | CloudEvents v1.0.2 spec | yes |
| 5 | Schema compatibility: `BACKWARD` default non-transitive; `FORWARD`, `FULL`, and transitive variants. | Confluent Schema Registry evolution docs | yes |
| 6 | Saga is local transactions + compensations; orchestration vs choreography; idempotent steps/compensations; persisted state. | Microservices.io saga / AWS prescriptive guidance | yes |
| 7 | `read_committed` hides aborted records and reads to LSO; `read_uncommitted` default; `DefaultErrorHandler`/DLT and retry-topic constraints. | Kafka 4.4 Consumer Configs / Spring Kafka 4.2 Retry Topics | yes |
| 8 | Lab verifies atomic outbox commit/rollback, publisher mark, 8-thread inbox race, idempotent saga compensation, and aborted/committed transactional producer visibility. | `EventDrivenPatternsTest` local run | yes |

## Code and gates

- [x] Lab: `code/java-messaging-eda` — `./gradlew --no-daemon test build` passed (21 tests, 0 failures) on Java 27 / Spring Boot 4.2.1, Kafka 4.4.0, RabbitMQ 4.4.2, ElasticMQ 1.6.11, PostgreSQL 19.0.
- [x] `python3 scripts/verify_kb.py` — 85 chapters, 33 verified / 52 outline, 0 errors.
- [x] `python3 scripts/verify_sources.py` — 27 version rows, 171 official sources valid.
- [x] `python3 -m unittest discover -s tests -v`, `.venv/bin/zensical build`, `git diff --check`.

## Findings

No blocking findings after corrections.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
