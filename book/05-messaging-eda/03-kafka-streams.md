---
id: 05.kafka-streams
title: Kafka Streams and ksqlDB
part: 05-messaging-eda
chapter: 3
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  kafka-clients: 4.4.0
sources: []
prerequisites: []
related: []
tags:
- kafka
- streams
---

# Kafka Streams and ksqlDB

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** stream processing lets services react continuously to events, but stateful joins, windows, and exactly-once processing are easy to get subtly wrong.
- **Mental model:** Kafka Streams builds a topology of processors over partitioned streams/tables with local state stores backed by changelogs; ksqlDB exposes SQL over the same stream/table concepts.
- **Learning outcomes:** design topologies; choose KStream/KTable/GlobalKTable; handle state/windows/joins; run and scale stream apps; test topologies; use ksqlDB appropriately.
- **Prerequisites / artifact:** chapter 01–02 Kafka/Spring Kafka; lab with a Java Kafka Streams topology, stateful aggregation, and topology tests.

## 2. How it works (deep dive)

- Kafka Streams architecture: `StreamsBuilder`, topology, `KStream`/`KTable`/`GlobalKTable`, source/sink/processor nodes, partition/task model, co-partitioning.
- Stateless operations: map/filter/flatMap/peek/branch, key/value transformations, serdes/JSON typing.
- Stateful operations: `groupBy`/`count`/`aggregate`/`reduce`, windows (tumbling/hopping/sliding/session), grace/retention, deduplication.
- Joins: stream-stream, stream-table, table-table, global table; window/co-partition requirements and repartitioning.
- State stores: RocksDB/in-memory, changelog topics, standby replicas, fault tolerance, interactive queries, state store sizing.
- Delivery semantics: at-least/exactly-once, transactions, processing guarantees, restart/rebalance behavior.
- ksqlDB: streams/tables, persistent/transient queries, push/pull queries, materialized views, joins/aggregations, limitations/ops.
- Topology testing: `TopologyTestDriver`, test input/output/state, integration with Kafka; observability (metrics, lag, state store errors).

## 3. Modern usage (java 27 / spring-boot 4.2.1 / spring-kafka=4.2.1 / kafka-clients=4.4.0)

- **Version-pinned setup:** Kafka Streams client aligned with Kafka 4.x/clients 4.4, Boot 4.2.1/Spring Kafka 4.2.1; Java 27; Testcontainers Kafka for integration tests.
- **Guided labs:** topology filter/map; keyed aggregation/window; stream-table join; state store query; topology test + Testcontainers end-to-end test; ksqlDB query (if image available).
- **Best practices:** co-partition inputs; bound state/windows; handle late events; monitor lag/state stores; choose exactly-once only where needed; test with deterministic timestamps.
- **Code module (planned):** `code/java-kafka-streams/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Kafka Streams 4.4.0 DSL, state stores, windowing, exactly-once processing, and ksqlDB features.
- Spring Kafka 4.2.1 stream support and Spring Boot 4.2.1 configuration.

## 5. Alternatives and trade-offs

- **Kafka Streams vs external stream engine (Flink/Spark):** Streams embeds in JVM app and uses Kafka state/changelogs; Flink/Spark offer broader event-time/state features but add cluster ops.
- **KStream vs KTable:** stream is event history; table is changelog state; model aggregates accordingly.
- **Kafka Streams vs ksqlDB:** Streams gives full Java control; ksqlDB is faster for SQL users but adds another service/skill.
- **Exactly-once vs at-least-once:** EOS simplifies correctness for Kafka-to-Kafka but costs latency/transactions; side effects outside Kafka need idempotency.
- **When not to use stream processing:** simple request/response triggers or small data may be simpler with listeners + DB.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Per-key running aggregation | KTable/state store + keyed partition | Global state without need |
| Event-time windows | Windowed aggregate + grace/late handling | Wall-clock windows ignoring event time |
| Enrich stream with small reference data | GlobalKTable | Large replicated global state |
| SQL-first streaming | ksqlDB persistent query | Complex custom processor logic |
| Side effects outside Kafka | Idempotent sink/outbox | Assuming Kafka transactions cover external systems |

## 7. Production checklist

- [ ] Input topics co-partitioned; repartition cost understood.
- [ ] State store size, changelog retention, and standby replicas planned.
- [ ] Late-event/window/grace policy explicit.
- [ ] Consumer lag, processing errors, state restore, and rebalance metrics alerted.
- [ ] Topology/unit and integration tests cover ordering, windows, and restarts.

## 8. Pitfalls

1. **Non-co-partitioned joins** — join silently repartitions or fails assumptions; verify keys/partitions.
2. **Unbounded state/windows** — state store/disk grows forever; set retention/grace/TTL.
3. **Ignoring late events** — late records dropped or double-counted; define event-time/grace policy.
4. **GlobalKTable too large** — replicated everywhere; use stream-table join instead.
5. **Assuming exactly-once covers DB/HTTP sinks** — external side effects still need idempotency.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** Kafka Streams topology with keyed aggregation/window and stream-table join; `TopologyTestDriver` deterministic tests plus Testcontainers integration test.
- **Evidence required at verification:** Gradle test output, topology test results, and observed Kafka records/state.

## 10. Self-check

1. What is the difference between KStream, KTable, and GlobalKTable?
2. Why must join inputs be co-partitioned?
3. How do event time, windows, and grace handle late events?
4. When would you choose ksqlDB over a Java Streams app?

## 11. Sources

- **Target official sources:** Apache Kafka 4 Streams docs/developer guide, Kafka Streams testing docs, ksqlDB docs, Spring Kafka Streams support docs.
- **Volume books:** Kafka: The Definitive Guide 2e; Mastering Kafka Streams & ksqlDB.
- **Packet plan:** create `sources/excerpts/05-kafka-streams.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
