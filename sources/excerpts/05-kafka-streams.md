---
id: packet.05.kafka-streams
chapter: 05.kafka-streams
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", spring_kafka: "4.2.1", kafka_streams: "4.4.0" }
status: complete
---

# Research Packet: Kafka Streams and ksqlDB

## Official excerpts (accessed 2026-12-23)

- Kafka 4.4 Streams DSL — https://kafka.apache.org/44/streams/developer-guide/dsl-api/
  - `KStream` models an event stream; `KTable` models a changelog/current-value view; `GlobalKTable` is replicated across application instances. Stateless operations (`map`, `filter`, etc.) need no state store; aggregations and joins are stateful and use state stores.
  - Stream-table/stream-stream joins require co-partitioned inputs except GlobalKTable joins and KTable foreign-key joins. Windowed operations use window definitions; event-time handling and grace are defined by the specific window API.
- Kafka 4.4 Streams architecture/state stores — https://kafka.apache.org/44/streams/developer-guide/processor-api and https://kafka.apache.org/44/streams/developer-guide/running-app/
  - Fault-tolerant state stores are backed by compacted changelog topics; standby replicas maintain state copies to speed failover. `num.standby.replicas` defaults to 0.
- Kafka 4.4 Streams configuration — https://kafka.apache.org/44/streams/developer-guide/config-streams and https://kafka.apache.org/44/configuration/kafka-streams-configs
  - Required settings: `application.id` and `bootstrap.servers`. `processing.guarantee` defaults to `at_least_once`; `exactly_once_v2` enables Kafka Streams exactly-once processing. Recommended resiliency settings include `acks=all`, `min.insync.replicas=2`, replication factor 3, and standby replicas 1 in multi-broker deployments.
- Kafka 4.4 Streams Testing — https://kafka.apache.org/44/streams/developer-guide/testing/
  - `TopologyTestDriver` runs topologies without a real Kafka broker, pipes test input, checks output topics, and queries embedded state stores. Javadoc: https://kafka.apache.org/44/javadoc/org/apache/kafka/streams/TopologyTestDriver.html
- Kafka 4.4 Streams DSL window API — https://kafka.apache.org/44/javadoc/org/apache/kafka/streams/kstream/TimeWindows.html
  - `TimeWindows.ofSizeWithNoGrace(Duration)` defines fixed-size tumbling windows without grace period.
- ksqlDB streams — https://docs.ksqldb.io/en/latest/concepts/streams/
  - ksqlDB streams are immutable, append-only collections; new rows are appended.
- ksqlDB tables — https://docs.ksqldb.io/en/latest/concepts/tables/
  - ksqlDB tables are mutable current-value views keyed by row identity; new rows update current state.
- ksqlDB push queries — https://docs.ksqldb.io/en/latest/developer-guide/ksqldb-reference/select-push-query/
  - Push queries continuously emit updates as new events arrive.
- ksqlDB pull queries — https://docs.ksqldb.io/en/latest/developer-guide/ksqldb-reference/select-pull-query/
  - Pull queries return a current value and terminate.
- Spring Boot 4.2 Kafka support — https://docs.spring.io/spring-boot/4.2/reference/messaging/kafka.html
  - Spring Boot auto-configures Spring Kafka; the lab uses Spring Kafka's Jackson 3 serdes and Kafka Streams 4.4.0 directly for topology processing.

## Lab evidence (`code/java-messaging-eda/`, 2026-12-23)

- Main code: `OrderStreamsTopology.build()` builds a `Topology` with filtered `KStream`, `KTable` product lookup, `KStream`-`KTable` join keyed by product key, `groupByKey().count()` with named state store `order-counts-store`, and `windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMinutes(1)))` with `orders-per-minute-store`.
- `KafkaStreamsTest` (3 tests, `TopologyTestDriver`):
  - invalid quantity (0) is filtered, valid order joins product record to produce total price 200;
  - `order-counts-store` holds 2 for `order-1` and 1 for `order-2`;
  - event-time records at 0 ms, 30 s, and 61 s produce window counts `order-1@0=2` and `order-1@60000=1`.
- `KafkaStreamsIntegrationTest` (1 test): starts a real `KafkaStreams` 4.4.0 instance against Kafka 4.4.0, produces a product and a sku-keyed order, and consumes `EnrichedOrder` total 75 from `enriched-orders`.

## Open questions

- None blocking. ksqlDB is documented from official concept pages; no ksqlDB server is started in the lab, and compatibility with a specific Kafka 4.4.0 deployment must be checked before adoption.
