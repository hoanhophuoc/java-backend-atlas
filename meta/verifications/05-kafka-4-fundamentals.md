---
chapter: 05.kafka-4-fundamentals
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Kafka 4 Fundamentals and KRaft

## Claims checked

Fresh-context independent source checks were run against official documentation (Kafka 4.4 docs/Javadocs, Spring Boot 4.2 and Spring Kafka/Spring AMQP 4.2 docs/APIs, AWS SQS docs, RabbitMQ 4.4 docs, CloudEvents/Schema Registry/Microservices.io references) for the claims below. The verifier had no workspace file access, so chapter claims and code API assumptions were supplied as an explicit claim list; corrections were applied to the chapter text after the findings and the repository gates were re-run.

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Kafka 4.4 is KRaft-only; process roles include broker, controller, and combined broker+controller. | Kafka 4.4 Upgrade Guide / KRaft Operations | yes |
| 2 | Producer defaults: `enable.idempotence=true`, `acks=all` (`-1`), `retries=Integer.MAX_VALUE`; `delivery.timeout.ms` bounds delivery; `transactional.id` implies idempotence. | Kafka 4.4 Producer Configs | yes |
| 3 | `group.protocol=consumer` exists and classic is default; consumer-protocol session/heartbeat settings do not apply; `auto.offset.reset` applies with no committed offset or a committed offset that no longer exists; `max.poll.interval.ms` bounds poll gaps. | Kafka 4.4 Consumer Configs / Rebalance Protocol | yes — text corrected after verifier finding |
| 4 | Topic cleanup policies `delete`, `compact`, `compact,delete`; null-value tombstones mark deletion. | Kafka 4.4 Topic Configs / Design | yes |
| 5 | Kafka 4.4.0 release: 25 KIPs, 963 commits, KIP-1191 share-group DLQ on `share.version` 2 with dynamic configs. | Kafka 4.4.0 Release Announcement | yes — wording qualified |
| 6 | `KafkaProducer.send` returns `Future<RecordMetadata>`; timed `get` returns `RecordMetadata`; external offset storage guidance in KafkaConsumer Javadoc. | Kafka 4.4 Producer/Consumer Javadoc | yes |
| 7 | Lab verifies per-key partition ordering, committed-offset resume, idempotence defaults, and `compact,delete` topic configs. | `KafkaFundamentalsTest` local run → `code/java-messaging-eda` | yes |

## Code and gates

- [x] Lab: `code/java-messaging-eda` — `./gradlew --no-daemon test build` passed (21 tests, 0 failures) on Java 27 / Spring Boot 4.2.1, Kafka 4.4.0, RabbitMQ 4.4.2, ElasticMQ 1.6.11, PostgreSQL 19.0.
- [x] `python3 scripts/verify_kb.py` — 85 chapters, 33 verified / 52 outline, 0 errors.
- [x] `python3 scripts/verify_sources.py` — 27 version rows, 171 official sources valid.
- [x] `python3 -m unittest discover -s tests -v`, `.venv/bin/zensical build`, `git diff --check`.

## Findings

One correction applied: `auto.offset.reset` applies with no committed offset OR an offset that no longer exists; KIP-1191 DLQ wording qualified for destination configuration/auto-create.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
