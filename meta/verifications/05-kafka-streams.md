---
chapter: 05.kafka-streams
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Kafka Streams and ksqlDB

## Claims checked

Fresh-context independent source checks were run against official documentation (Kafka 4.4 docs/Javadocs, Spring Boot 4.2 and Spring Kafka/Spring AMQP 4.2 docs/APIs, AWS SQS docs, RabbitMQ 4.4 docs, CloudEvents/Schema Registry/Microservices.io references) for the claims below. The verifier had no workspace file access, so chapter claims and code API assumptions were supplied as an explicit claim list; corrections were applied to the chapter text after the findings and the repository gates were re-run.

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | `KStream`, `KTable`, `GlobalKTable`; ordinary joins require co-partitioned inputs except GlobalKTable/foreign-key; GlobalKTable replicated on every instance. | Kafka 4.4 Streams DSL | yes |
| 2 | `groupBy` with a new key marks the stream for repartitioning; used when downstream needs regrouped data; `groupByKey` uses the existing key. | Kafka 4.4 Streams DSL | yes — wording qualified |
| 3 | Changelog topics restore state stores; standby replicas; `processing.guarantee` includes `at_least_once` and `exactly_once_v2`; `application.id` required. | Kafka 4.4 Streams Configs / Running Apps | yes |
| 4 | `TimeWindows.ofSizeWithNoGrace(Duration)` tumbling windows; windowed keys are `Windowed<K>`; event-time late records follow window/grace policy. | Kafka 4.4 TimeWindows / Windowed Javadocs | yes |
| 5 | `TopologyTestDriver` deterministic tests with input/output topics and state-store queries; real Kafka tests cover runtime behavior. | Kafka 4.4 Streams Testing | yes |
| 6 | ksqlDB streams immutable append-only; tables mutable per-key views; push continuous; pull returns current result and terminates, typically on materialized tables/views. | ksqlDB Streams/Tables/Push/Pull docs | yes — pull wording qualified |
| 7 | Lab verifies filter + KTable join enrichment, key counts state store, 1-minute event-time windows, and real KafkaStreams output. | `KafkaStreamsTest` / `KafkaStreamsIntegrationTest` local run | yes |

## Code and gates

- [x] Lab: `code/java-messaging-eda` — `./gradlew --no-daemon test build` passed (21 tests, 0 failures) on Java 27 / Spring Boot 4.2.1, Kafka 4.4.0, RabbitMQ 4.4.2, ElasticMQ 1.6.11, PostgreSQL 19.0.
- [x] `python3 scripts/verify_kb.py` — 85 chapters, 33 verified / 52 outline, 0 errors.
- [x] `python3 scripts/verify_sources.py` — 27 version rows, 171 official sources valid.
- [x] `python3 -m unittest discover -s tests -v`, `.venv/bin/zensical build`, `git diff --check`.

## Findings

Wording qualified for `groupBy` repartitioning timing and ksqlDB pull-query materialization support.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
