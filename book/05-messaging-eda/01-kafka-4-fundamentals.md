---
id: 05.kafka-4-fundamentals
title: Kafka 4 Fundamentals and KRaft
part: 05-messaging-eda
chapter: 1
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  kafka: "4.4.0"
  kafka-clients: "4.4.0"
  gradle: "9.9.4"
sources:
  - id: kafka-44-upgrade
    type: official
    locator: "Apache Kafka 4.4 Upgrade Guide"
    url: "https://kafka.apache.org/44/getting-started/upgrade/"
  - id: kafka-44-kraft
    type: official
    locator: "Apache Kafka 4.4 KRaft Operations"
    url: "https://kafka.apache.org/44/operations/kraft/"
  - id: kafka-44-producer-configs
    type: official
    locator: "Apache Kafka 4.4 Producer Configs"
    url: "https://kafka.apache.org/44/configuration/producer-configs"
  - id: kafka-44-producer-javadoc
    type: official
    locator: "Apache Kafka 4.4 KafkaProducer Javadoc"
    url: "https://kafka.apache.org/44/javadoc/org/apache/kafka/clients/producer/KafkaProducer.html"
  - id: kafka-44-consumer-configs
    type: official
    locator: "Apache Kafka 4.4 Consumer Configs"
    url: "https://kafka.apache.org/44/configuration/consumer-configs"
  - id: kafka-44-rebalance-protocol
    type: official
    locator: "Apache Kafka 4.4 Consumer Rebalance Protocol"
    url: "https://kafka.apache.org/44/operations/consumer-rebalance-protocol"
  - id: kafka-44-topic-configs
    type: official
    locator: "Apache Kafka 4.4 Topic Configs"
    url: "https://kafka.apache.org/44/configuration/topic-configs"
  - id: kafka-44-design
    type: official
    locator: "Apache Kafka 4.4 Design"
    url: "https://kafka.apache.org/44/design/design"
  - id: kafka-44-release
    type: official
    locator: "Apache Kafka 4.4.0 Release Announcement"
    url: "https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement"
  - id: kafka-44-basic-ops
    type: official
    locator: "Apache Kafka 4.4 Basic Operations"
    url: "https://kafka.apache.org/44/operations/basic-kafka-operations/"
  - id: packet-05-kafka-4-fundamentals
    type: internal
    locator: "sources/excerpts/05-kafka-4-fundamentals.md"
prerequisites:
  - 01.java-27-overview
related:
  - 05.spring-kafka
tags:
  - kafka
  - messaging
---

# Kafka 4 Fundamentals and KRaft

> **TL;DR.** Kafka is a partitioned, replicated append-only log. Records are ordered only within a partition, so keys decide ordering. Produce with idempotence and `acks=all`, size ISR rules with `min.insync.replicas`, and commit consumer offsets only after processing. Kafka 4.4 runs KRaft only; brokers and controllers share the metadata quorum.

## 1. Why it matters / mental model

Kafka separates storage from consumption: producers append records to topic partitions, brokers replicate partitions, and consumer groups read at their own offsets. Understanding three boundaries prevents most production incidents:

1. **Partition boundary** — ordering and per-key locality.
2. **Replication boundary** — how many replicas must acknowledge a write before it is durable.
3. **Offset boundary** — what a consumer has durably processed.

Kafka 4.4 supports KRaft mode only; ZooKeeper mode is removed [Kafka 4.4 upgrade](https://kafka.apache.org/44/getting-started/upgrade/). Cluster metadata lives in a KRaft quorum, with processes configured as brokers, controllers, or combined broker+controller roles [KRaft operations](https://kafka.apache.org/44/operations/kraft/). This removes a second coordination system and makes controller metadata part of the Kafka protocol.

## 2. How it works (deep dive)

**Topics, partitions, offsets.** A topic is split into partitions. Each record gets a monotonically increasing offset within its partition. Keys are hashed to a partition unless a partition is chosen explicitly; records with the same key go to the same partition and preserve append order. There is no global ordering across partitions [Kafka design](https://kafka.apache.org/44/design/design). If key ordering matters, keep the key stable and do not change partition count casually because the key-to-partition mapping can change.

**Replication and durability.** Each partition has one leader and followers. In-sync replicas (ISR) are replicas caught up with the leader. With `acks=all`, the leader waits for acknowledgments from the current ISR; `min.insync.replicas` sets the minimum ISR size for `acks=all` writes [Producer configs](https://kafka.apache.org/44/configuration/producer-configs). A common durable configuration is replication factor 3, `min.insync.replicas=2`, and producer `acks=all`: writes still succeed when one replica is unavailable, and fail rather than risk losing acknowledged data when fewer than two replicas are in sync.

**Producer reliability.** Kafka 4.4 enables idempotence by default (`enable.idempotence=true`); with idempotence, `acks` defaults to `all` (parsed as `-1` by the config parser) and `retries` defaults to `Integer.MAX_VALUE` [KafkaProducer Javadoc](https://kafka.apache.org/44/javadoc/org/apache/kafka/clients/producer/KafkaProducer.html). Idempotence removes duplicates caused by producer retries within one producer session, not duplicates caused by application-level resends. Control total send time with `delivery.timeout.ms`; `max.in.flight.requests.per.connection` and ordering guarantees interact with retries, so leave the idempotence defaults in place [Producer configs](https://kafka.apache.org/44/configuration/producer-configs). Set `transactional.id` only when writing multiple records/partitions atomically.

**Consumer groups and commits.** Consumers in one group split partitions among members. A consumer polls records with `poll`, processes them, and commits offsets. `enable.auto.commit=false` plus explicit `commitSync()`/`commitAsync()` lets the application commit after its side effect; auto-commit can commit offsets before processing finishes [Consumer configs](https://kafka.apache.org/44/configuration/consumer-configs). `auto.offset.reset` applies when a group has no committed offset, or when its committed offset no longer exists (for example, the data was deleted). `max.poll.interval.ms` bounds time between polls; exceeding it makes the consumer leave the group, while `session.timeout.ms` controls liveness detection for classic group members. With `group.protocol=consumer`, the newer consumer rebalance protocol is enabled and some classic settings such as `session.timeout.ms` and `heartbeat.interval.ms` do not apply [Rebalance protocol](https://kafka.apache.org/44/operations/consumer-rebalance-protocol).

**Retention and compaction.** Topic configs control log lifecycle [Topic configs](https://kafka.apache.org/44/configuration/topic-configs). `cleanup.policy=delete` removes old segments by time/size retention. `cleanup.policy=compact` retains the latest value per key and removes older versions; combine `compact,delete` when a topic is both a state snapshot and a bounded log. Tombstones (null values) delete keys during compaction.

**Kafka 4.4 capabilities.** The 4.4.0 release contains 25 KIPs and 963 commits since 4.3.0 [Kafka 4.4 release](https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement). KIP-1191 adds dead-letter queues for share groups: records rejected or released beyond the delivery limit become eligible when `share.version` is upgraded to 2 and the DLQ destination and dynamic configs are set (including an auto-create setting for the DLQ topic). Share groups are a separate consume-and-ack API; classic consumer groups remain the model for the producer/consumer work in this chapter.

**Operations.** The Admin API creates topics, changes configs, lists offsets, and describes consumer-group lag. `kafka-topics`, `kafka-configs`, and `kafka-consumer-groups` expose the same concepts from the CLI; lag is log-end offset minus committed offset [Basic operations](https://kafka.apache.org/44/operations/basic-kafka-operations/).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / kafka-clients 4.4.0)

Create a multi-partition topic and produce keyed records with idempotent defaults:

```java
Properties props = new Properties();
props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
    RecordMetadata metadata = producer.send(new ProducerRecord<>(
            "orders", null, "order-1", "created",
            List.of(new RecordHeader("trace-id", "trace-1".getBytes())))).get();
    // same key -> same partition
}
```

In Kafka 4.4, `producer.send(...).get(10, TimeUnit.SECONDS)` returns the `RecordMetadata` directly (the lab uses this current API). Read with an explicit group and manual commit:

```java
Properties props = new Properties();
props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");

try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
    consumer.subscribe(List.of("orders"));
    ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(1));
    // process records, then commit
    consumer.commitSync();
}
```

Spring Boot 4.2.1 auto-configures Kafka infrastructure from `spring.kafka.*`; Spring Kafka 4.2 requires `kafka-clients` 4.4.0 [Spring Boot Kafka support](https://docs.spring.io/spring-boot/4.2/reference/messaging/kafka.html). The lab pins `org.apache.kafka:kafka-clients:4.4.0` and runs the `apache/kafka:4.4.0` broker in KRaft mode through Testcontainers 2.0.5:

```properties
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=catalog-service
spring.kafka.consumer.auto-offset-reset=earliest
```

## 4. Latest capabilities in the pinned version (current APIs only)

- Kafka 4.4.0 KRaft-only brokers/controllers and metadata quorum [Upgrade guide](https://kafka.apache.org/44/getting-started/upgrade/), [KRaft operations](https://kafka.apache.org/44/operations/kraft/).
- Idempotent producer defaults (`enable.idempotence=true`, `acks=all`, unbounded retries) and `delivery.timeout.ms` [Producer configs](https://kafka.apache.org/44/configuration/producer-configs).
- Consumer-group protocol option `group.protocol=consumer` [Consumer configs](https://kafka.apache.org/44/configuration/consumer-configs).
- Share-group dead-letter queues (KIP-1191) with `share.version` 2 and dynamic DLQ configs [Kafka 4.4 release](https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement).
- Topic policies `delete`, `compact`, and combined `compact,delete` [Topic configs](https://kafka.apache.org/44/configuration/topic-configs).

## 5. Alternatives and trade-offs

- **Kafka vs RabbitMQ/SQS:** Kafka keeps a replayable ordered log per partition; queues optimize per-message routing or managed work distribution. See chapter 05.
- **More partitions:** increases parallelism but adds metadata, rebalance, and file-handle cost; per-key ordering survives only if keys stay on one partition.
- **`acks=all` vs leader-only acknowledgment:** `acks=all` with `min.insync.replicas` tolerates broker loss without losing acknowledged data; it can reject writes when ISR is too small.
- **Auto-commit vs manual commit:** auto-commit is simple and can lose work on crash; manual commit after processing is the default choice for side effects.
- **Retention vs compaction:** `delete` bounds history by time/size; `compact` keeps latest per-key state; combining them fits changelog-style topics with a retention backstop.
- **KRaft quorum size:** a single broker/controller is for local development; production clusters use an odd quorum and separate or combined roles sized for availability.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Replayable event log or stream processing | Kafka with keyed partitions | Kafka as synchronous RPC |
| Per-entity ordering | Stable key and same partition | Depending on global order across partitions |
| Durable writes across broker loss | `acks=all`, `min.insync.replicas >= 2`, replication factor 3 | `acks=1` for critical writes |
| Side-effecting consumer | `enable.auto.commit=false` + commit after success | Auto-commit before processing |
| Latest per-key state | `cleanup.policy=compact` (+ delete retention if needed) | Compaction for full event history |
| Local/dev broker | Single KRaft broker via Testcontainers | Treating single broker as HA |

## 7. Production checklist

- [ ] Replication factor, `min.insync.replicas`, and producer `acks` match durability needs.
- [ ] Partition count and key strategy are documented; hot partitions are monitored.
- [ ] Consumer lag, rebalance rate, ISR, and under-replicated partitions are alerted.
- [ ] Retention/compaction and disk capacity are planned; tombstone policy is explicit.
- [ ] Security (TLS/SASL/ACLs), quotas, and client timeouts are configured.
- [ ] Consumer poll interval and processing time per batch are measured.

## 8. Pitfalls

1. **Assuming global ordering:** Kafka orders per partition; choose a key that matches the required ordering boundary.
2. **Committing too early:** auto-commit can mark records processed before the side effect completes; commit after success and make handlers idempotent.
3. **Application-level resends:** idempotent producers deduplicate retries, not your own duplicate `send` calls.
4. **Too many partitions:** slows metadata/rebalances and increases resource usage; scale from measured throughput.
5. **Ignoring consumer lag and disk:** retention can delete unconsumed records; monitor lag and storage.
6. **Changing key partitioners casually:** changing partition count or partitioner can break per-key ordering across old and new records.

## 9. Verified example

`code/java-messaging-eda/` runs Kafka 4.4.0 in KRaft mode via Testcontainers and exercises `kafka-clients` 4.4.0 on Java 27 / Spring Boot 4.2.1 / Gradle 9.9.4.

- `KafkaFundamentalsTest` (4 tests):
  - `keyedRecordsKeepPerKeyOrderWithinPartitions`: 30 keyed records on a 3-partition topic keep per-key order, spread across partitions, and preserve a `trace-id` header.
  - `consumerGroupResumesFromCommittedOffsets`: first consumer commits 3 records; a second consumer in the same group reads only the 2 new records; AdminClient reports committed offset 5.
  - `producerDefaultsEnableIdempotenceAndAllAcks`: `ProducerConfig` defaults are idempotence true, `acks=-1` (the parsed `all` value), and `retries=Integer.MAX_VALUE`.
  - `topicConfigsSupportRetentionAndCompaction`: AdminClient returns `cleanup.policy=compact,delete` and `retention.ms=60000` for a topic created with both settings.

Run:

```bash
cd code/java-messaging-eda
./gradlew --no-daemon test build
```

The module passes 21 tests.

## 10. Self-check

1. Why is ordering guaranteed per partition but not across a topic?
2. What do `acks=all`, `min.insync.replicas`, and replication factor protect?
3. What does the idempotent producer deduplicate, and what does it not deduplicate?
4. When should a consumer use manual offset commits?
5. What is the difference between `cleanup.policy=delete` and `compact`?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Kafka 4.4 Upgrade Guide](https://kafka.apache.org/44/getting-started/upgrade/) and [KRaft Operations](https://kafka.apache.org/44/operations/kraft/) | official | KRaft-only, roles, metadata quorum | 2026-12-23 |
| 2 | [Producer Configs](https://kafka.apache.org/44/configuration/producer-configs) and [KafkaProducer Javadoc](https://kafka.apache.org/44/javadoc/org/apache/kafka/clients/producer/KafkaProducer.html) | official | ISR, acks, idempotence, delivery timeout, retries | 2026-12-23 |
| 3 | [Consumer Configs](https://kafka.apache.org/44/configuration/consumer-configs) and [Rebalance Protocol](https://kafka.apache.org/44/operations/consumer-rebalance-protocol) | official | groups, commits, poll/session settings, group protocol | 2026-12-23 |
| 4 | [Topic Configs](https://kafka.apache.org/44/configuration/topic-configs) and [Design](https://kafka.apache.org/44/design/design) | official | retention, compaction, per-partition ordering, semantics | 2026-12-23 |
| 5 | [Kafka 4.4.0 Release](https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement) and [Basic Operations](https://kafka.apache.org/44/operations/basic-kafka-operations/) | official | 4.4 features, share-group DLQ, lag/admin | 2026-12-23 |
| 6 | `sources/excerpts/05-kafka-4-fundamentals.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
