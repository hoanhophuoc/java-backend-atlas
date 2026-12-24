---
id: 05.kafka-streams
title: Kafka Streams and ksqlDB
part: 05-messaging-eda
chapter: 3
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-kafka: "4.2.1"
  kafka-streams: "4.4.0"
  kafka-clients: "4.4.0"
  gradle: "9.9.4"
sources:
  - id: kafka-44-streams-dsl
    type: official
    locator: "Apache Kafka 4.4 Streams DSL"
    url: "https://kafka.apache.org/44/streams/developer-guide/dsl-api/"
  - id: kafka-44-streams-processing
    type: official
    locator: "Apache Kafka 4.4 Streams Processor API and State Stores"
    url: "https://kafka.apache.org/44/streams/developer-guide/processor-api"
  - id: kafka-44-streams-running
    type: official
    locator: "Apache Kafka 4.4 Running Streams Applications"
    url: "https://kafka.apache.org/44/streams/developer-guide/running-app/"
  - id: kafka-44-streams-config
    type: official
    locator: "Apache Kafka 4.4 Streams Configuration"
    url: "https://kafka.apache.org/44/configuration/kafka-streams-configs"
  - id: kafka-44-streams-testing
    type: official
    locator: "Apache Kafka 4.4 Streams Testing"
    url: "https://kafka.apache.org/44/streams/developer-guide/testing/"
  - id: kafka-44-timewindows
    type: official
    locator: "Apache Kafka 4.4 TimeWindows Javadoc"
    url: "https://kafka.apache.org/44/javadoc/org/apache/kafka/streams/kstream/TimeWindows.html"
  - id: ksqldb-streams
    type: official
    locator: "ksqlDB: Streams"
    url: "https://docs.ksqldb.io/en/latest/concepts/streams/"
  - id: ksqldb-tables
    type: official
    locator: "ksqlDB: Tables"
    url: "https://docs.ksqldb.io/en/latest/concepts/tables/"
  - id: ksqldb-push
    type: official
    locator: "ksqlDB: Push Queries"
    url: "https://docs.ksqldb.io/en/latest/developer-guide/ksqldb-reference/select-push-query/"
  - id: ksqldb-pull
    type: official
    locator: "ksqlDB: Pull Queries"
    url: "https://docs.ksqldb.io/en/latest/developer-guide/ksqldb-reference/select-pull-query/"
  - id: boot-42-kafka
    type: official
    locator: "Spring Boot 4.2 Reference: Apache Kafka Support"
    url: "https://docs.spring.io/spring-boot/4.2/reference/messaging/kafka.html"
  - id: packet-05-kafka-streams
    type: internal
    locator: "sources/excerpts/05-kafka-streams.md"
prerequisites:
  - 05.kafka-4-fundamentals
  - 05.spring-kafka
related:
  - 05.event-driven-patterns
tags:
  - kafka
  - streams
---

# Kafka Streams and ksqlDB

> **TL;DR.** Kafka Streams is a JVM library that builds a topology over Kafka topics. `KStream` is an event stream; `KTable` is a changelog/current-value view; `GlobalKTable` is replicated to every instance. Joins match by key and normally require co-partitioned inputs. State stores use changelogs and optional standby replicas; `TopologyTestDriver` tests topologies deterministically. ksqlDB exposes streams/tables and push/pull queries over the same concepts as a separate SQL layer.

## 1. Why it matters / mental model

Stream processing turns unbounded event logs into continuous results: enrichments, running counts, session/window aggregates, and materialized views. The core model:

```text
KStream (events) --filter/map/selectKey--> KStream
KStream --groupByKey--> KTable counts/aggregates (state store + changelog)
KStream --join(KTable by key)--> enriched KStream
windowedBy(TimeWindows) --> windowed KTable counts
```

Kafka Streams embeds in the application JVM. Each task owns partitions and local state stores; changelog topics make state fault-tolerant, and standby replicas keep warm copies for faster failover [Streams architecture](https://kafka.apache.org/44/streams/developer-guide/running-app/).

## 2. How it works (deep dive)

**Streams vs tables.** The DSL models `KStream` as an append-only sequence of events and `KTable` as a changelog keyed by record key where later records replace earlier values [Streams DSL](https://kafka.apache.org/44/streams/developer-guide/dsl-api/). `GlobalKTable` holds a full copy of a topic on every application instance and therefore does not need co-partitioning for joins, at the cost of replicated memory/storage. Choose a stream for actions and a table for current state (e.g., product reference data).

**Stateless and stateful operations.** `filter`, `map`, `flatMap`, `selectKey`, and similar operations need no state. Aggregations (`groupByKey`, `count`, `aggregate`, `reduce`), joins, and windowing are stateful and use state stores [Streams DSL](https://kafka.apache.org/44/streams/developer-guide/dsl-api/). `groupByKey` uses the existing key; `groupBy` with a new key marks the stream for repartitioning, and a repartition topic is used when a downstream operation needs the data regrouped so records with the same key land on one task.

**Joins and co-partitioning.** Stream-table and stream-stream joins look up or match records by key. Inputs must be co-partitioned (same partition count and partitioner semantics for the join key) except for GlobalKTable joins and KTable foreign-key joins [Streams DSL](https://kafka.apache.org/44/streams/developer-guide/dsl-api/). A silent join miss often means the stream key is not the table key: if orders carry a `sku` field and products are keyed by `sku`, select the order key to `sku` (which may add a repartition) before joining.

**Windows and event time.** Windowed aggregations group by event timestamp, not wall-clock processing time. `TimeWindows.ofSizeWithNoGrace(Duration)` defines fixed tumbling windows with no grace period [TimeWindows Javadoc](https://kafka.apache.org/44/javadoc/org/apache/kafka/streams/kstream/TimeWindows.html). Late records after the window/grace policy are not included as normal updates; choose windows, retention, and grace based on tolerated lateness. Window store output keys are `Windowed<K>`; materializing them as strings (as the lab does) makes topic inspection simple.

**State stores and fault tolerance.** Stores can be in-memory or persistent (RocksDB). Fault-tolerant stores are backed by compacted changelog topics; restore rebuilds state after restart, and `num.standby.replicas` keeps standby copies [Processor API / state stores](https://kafka.apache.org/44/streams/developer-guide/processor-api), [Streams config](https://kafka.apache.org/44/configuration/kafka-streams-configs). Plan disk size, changelog retention, and restore time; a fast join does not justify unbounded state.

**Processing guarantees.** Required settings are `application.id` and `bootstrap.servers`. `processing.guarantee` defaults to `at_least_once`; `exactly_once_v2` turns on Kafka Streams exactly-once processing [Streams config](https://kafka.apache.org/44/configuration/kafka-streams-configs). Recommended multi-broker resiliency settings include `acks=all`, `min.insync.replicas=2`, replication factor 3, and standby replicas 1. Exactly-once covers Kafka inputs/outputs and state changelogs, not arbitrary external HTTP/database side effects.

**Testing.** `TopologyTestDriver` runs a topology without a broker, pipes input topics with chosen timestamps, checks output topics, and queries embedded state stores [Testing](https://kafka.apache.org/44/streams/developer-guide/testing/). Use it for deterministic window/join tests and add a Testcontainers Kafka test for serialization, broker config, and real `KafkaStreams` runtime behavior.

**ksqlDB.** ksqlDB models streams as immutable append-only collections and tables as mutable current-value views keyed by row identity [ksqlDB streams](https://docs.ksqldb.io/en/latest/concepts/streams/), [tables](https://docs.ksqldb.io/en/latest/concepts/tables/). Push queries continuously stream updates; pull queries return a current result and terminate, typically against materialized tables/views (support depends on how the stream or table was created) [Push queries](https://docs.ksqldb.io/en/latest/developer-guide/ksqldb-reference/select-push-query/), [Pull queries](https://docs.ksqldb.io/en/latest/developer-guide/ksqldb-reference/select-pull-query/). ksqlDB is a separate SQL service; confirm its deployment compatibility with your Kafka cluster version before adding it.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Kafka Streams 4.4.0)

The lab's `OrderStreamsTopology` builds the full topology:

```java
public static Topology build() {
    Serde<OrderEvent> orderSerde = jsonSerde(
            new JacksonJsonSerializer<>(new TypeReference<OrderEvent>() {}),
            new JacksonJsonDeserializer<>(OrderEvent.class, false));
    Serde<ProductRef> productSerde = jsonSerde(
            new JacksonJsonSerializer<>(new TypeReference<ProductRef>() {}),
            new JacksonJsonDeserializer<>(ProductRef.class, false));
    Serde<EnrichedOrder> enrichedSerde = jsonSerde(
            new JacksonJsonSerializer<>(new TypeReference<EnrichedOrder>() {}),
            new JacksonJsonDeserializer<>(EnrichedOrder.class, false));

    StreamsBuilder builder = new StreamsBuilder();
    KStream<String, OrderEvent> orders = builder.stream(ORDERS, Consumed.with(Serdes.String(), orderSerde));
    KTable<String, ProductRef> products = builder.table(PRODUCTS, Consumed.with(Serdes.String(), productSerde));
    KStream<String, OrderEvent> validOrders = orders.filter((key, order) -> order != null && order.quantity() > 0);

    KStream<String, EnrichedOrder> enriched = validOrders.join(
            products,
            (order, product) -> new EnrichedOrder(
                    order.eventId(), order.orderId(), order.sku(), product.name(),
                    order.quantity() * product.unitPrice()),
            Joined.with(Serdes.String(), orderSerde, productSerde));
    enriched.to(ENRICHED_ORDERS, Produced.with(Serdes.String(), enrichedSerde));

    KTable<String, Long> counts = validOrders
            .groupByKey(Grouped.with(Serdes.String(), orderSerde))
            .count(Materialized.as(COUNT_STORE));
    counts.toStream().mapValues(String::valueOf).to(ORDER_COUNTS, Produced.with(Serdes.String(), Serdes.String()));

    KTable<Windowed<String>, Long> windowed = validOrders
            .groupByKey(Grouped.with(Serdes.String(), orderSerde))
            .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMinutes(1)))
            .count(Materialized.as(WINDOW_STORE));
    windowed.toStream((windowKey, count) -> windowKey.key() + "@" + windowKey.window().start())
            .mapValues(String::valueOf)
            .to(WINDOW_COUNTS, Produced.with(Serdes.String(), Serdes.String()));

    return builder.build();
}
```

Run a real topology against Kafka 4.4.0:

```java
Properties props = new Properties();
props.put(StreamsConfig.APPLICATION_ID_CONFIG, "streams-lab-" + UUID.randomUUID());
props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
props.put(StreamsConfig.STATE_DIR_CONFIG, stateDir.toString());
KafkaStreams streams = new KafkaStreams(OrderStreamsTopology.build(), props);
streams.start();
try {
    // produce product and sku-keyed orders; consume enriched-orders
} finally {
    streams.close(Duration.ofSeconds(10));
}
```

Set `processing.guarantee=exactly_once_v2` only when Kafka-to-Kafka atomicity is required and the cost is measured; external sinks still need idempotency.

## 4. Latest capabilities in the pinned version (current APIs only)

- Kafka Streams 4.4.0 DSL, `KStream`/`KTable`/`GlobalKTable`, state stores, and windowing [Streams DSL](https://kafka.apache.org/44/streams/developer-guide/dsl-api/).
- `processing.guarantee=exactly_once_v2` [Streams config](https://kafka.apache.org/44/configuration/kafka-streams-configs).
- `TopologyTestDriver` deterministic testing with input/output topics and state-store queries [Streams testing](https://kafka.apache.org/44/streams/developer-guide/testing/).
- `TimeWindows.ofSizeWithNoGrace(Duration)` tumbling windows [TimeWindows Javadoc](https://kafka.apache.org/44/javadoc/org/apache/kafka/streams/kstream/TimeWindows.html).
- ksqlDB streams/tables and push/pull query concepts from current ksqlDB docs [ksqlDB](https://docs.ksqldb.io/en/latest/concepts/streams/).

## 5. Alternatives and trade-offs

- **Kafka Streams vs Flink/Spark:** Streams embeds in the JVM and uses Kafka state/changelogs; external engines offer broader state/event-time features with separate cluster operations.
- **KStream vs KTable:** stream models every event; table models latest per-key state. Choose by whether history or current value is the contract.
- **Kafka Streams vs ksqlDB:** Streams gives full Java control and testability; ksqlDB offers SQL-first queries but adds a separate service and skill set.
- **GlobalKTable vs stream-table join:** GlobalKTable avoids co-partitioning but replicates all reference data everywhere; stream-table join is cheaper for large tables.
- **Exactly-once vs at-least-once:** EOS simplifies Kafka-to-Kafka correctness with transaction overhead; external side effects still need idempotency.
- **When not to use Streams:** simple request-triggered work or low-volume transforms may be simpler in a listener + database.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Running per-key count/aggregate | `groupByKey` + `count`/`aggregate` with named store | Unbounded state without retention |
| Enrich stream with small reference data | `KTable` join by matching key | Joining on non-key fields without repartition |
| Small reference data needed on every instance | `GlobalKTable` | Global replication of large tables |
| Event-time windows | `windowedBy(...)` with explicit event timestamps | Wall-clock windows for event analytics |
| SQL-first streaming | ksqlDB persisted queries | Complex custom Java processing |
| External HTTP/DB sink | Idempotent sink/outbox | Assuming Streams EOS covers external systems |

## 7. Production checklist

- [ ] Join inputs are co-partitioned on the join key; repartition cost is understood.
- [ ] State store size, changelog retention, restore time, and standby replicas are planned.
- [ ] Window size, grace, and late-event policy are explicit.
- [ ] Lag, processing errors, restore/rebalance metrics, and state-store disk are alerted.
- [ ] `application.id` is unique per environment/application; state directory has durable capacity.
- [ ] Topology tests cover joins, windows, filtering, and serialization; integration test covers a real broker.

## 8. Pitfalls

1. **Join key mismatch:** stream key must match table key; selecting a different key can require repartitioning.
2. **Non-co-partitioned inputs:** partition count/keying mismatch causes failed or unsafe joins.
3. **Unbounded state/windows:** always-growing aggregates exhaust disk; define retention/TTL and bounded windows.
4. **Ignoring late events:** event-time records after window close do not contribute normally; define grace/lateness policy.
5. **GlobalKTable too large:** replicates to every instance; use a keyed stream-table join for large reference data.
6. **Assuming EOS covers external systems:** Kafka transactions do not commit database/HTTP side effects; use idempotency/outbox.

## 9. Verified example

`code/java-messaging-eda/` runs Kafka Streams 4.4.0 on Java 27 / Spring Boot 4.2.1 / Gradle 9.9.4.

- `KafkaStreamsTest` (3 tests, `TopologyTestDriver`):
  - `filtersInvalidOrdersAndJoinsProductTable`: an order keyed by `sku-1` joins product `Keyboard`/100 for quantity 2 and emits total 200; a zero-quantity order is dropped.
  - `countsOrdersPerKeyInStateStore`: state store `order-counts-store` holds 2 for `order-1` and 1 for `order-2`.
  - `windowsOrdersByEventTimeWithOneMinuteTumblingWindows`: events at 0 ms, 30 s, and 61 s yield `order-1@0=2` and `order-1@60000=1`.
- `KafkaStreamsIntegrationTest` (1 test): starts a real `KafkaStreams` instance against Kafka 4.4.0 via Testcontainers, produces product and order records, and consumes `EnrichedOrder` with total 75 from `enriched-orders`.

Run:

```bash
cd code/java-messaging-eda
./gradlew --no-daemon test build
```

The module passes 21 tests.

## 10. Self-check

1. What is the difference between `KStream`, `KTable`, and `GlobalKTable`?
2. Why must most joins be co-partitioned, and how does the join key affect matching?
3. How do event time, windows, and grace change late-record handling?
4. What do changelog topics and standby replicas provide?
5. When would you choose ksqlDB over a Java Kafka Streams application?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Kafka 4.4 Streams DSL](https://kafka.apache.org/44/streams/developer-guide/dsl-api/) | official | KStream/KTable/GlobalKTable, joins, co-partitioning, stateful ops | 2026-12-23 |
| 2 | [Processor API / State Stores](https://kafka.apache.org/44/streams/developer-guide/processor-api) and [Running Apps](https://kafka.apache.org/44/streams/developer-guide/running-app/) | official | Changelogs, standby replicas, fault tolerance | 2026-12-23 |
| 3 | [Streams Configs](https://kafka.apache.org/44/configuration/kafka-streams-configs) | official | Required settings, `processing.guarantee`, resiliency | 2026-12-23 |
| 4 | [Streams Testing](https://kafka.apache.org/44/streams/developer-guide/testing/) and [TimeWindows](https://kafka.apache.org/44/javadoc/org/apache/kafka/streams/kstream/TimeWindows.html) | official | `TopologyTestDriver`, time windows | 2026-12-23 |
| 5 | [ksqlDB Streams](https://docs.ksqldb.io/en/latest/concepts/streams/), [Tables](https://docs.ksqldb.io/en/latest/concepts/tables/), [Push](https://docs.ksqldb.io/en/latest/developer-guide/ksqldb-reference/select-push-query/), [Pull](https://docs.ksqldb.io/en/latest/developer-guide/ksqldb-reference/select-pull-query/) | official | ksqlDB concepts and queries | 2026-12-23 |
| 6 | `sources/excerpts/05-kafka-streams.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
