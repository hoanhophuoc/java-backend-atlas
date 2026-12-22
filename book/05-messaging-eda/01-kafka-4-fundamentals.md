---
id: 05.kafka-4-fundamentals
title: Kafka 4 Fundamentals and KRaft
part: 05-messaging-eda
chapter: 1
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  kafka-clients: 4.4.0
sources: []
prerequisites: []
related: []
tags:
- kafka
- messaging
---

# Kafka 4 Fundamentals and KRaft

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** Kafka is an append-only distributed log; misunderstanding partitions, offsets, replication, and consumer groups causes data loss, duplicates, and rebalance storms.
- **Mental model:** producer appends records to partitioned replicated log; consumers track offsets per group; brokers/controllers coordinate metadata and replication via KRaft.
- **Learning outcomes:** explain topics/partitions/offsets; configure durability/ordering; run consumer groups; reason about rebalances/retention; operate Kafka 4 KRaft basics.
- **Prerequisites / artifact:** Java/concurrency, distributed-systems basics; lab with a 3-broker/1-broker KRaft cluster, CLI producer/consumer, and Java client.

## 2. How it works (deep dive)

- Log anatomy: partitions, segments, indexes, retention/compaction, tombstones, key-based partitioning, ordering guarantee per partition.
- Cluster architecture: brokers, KRaft controllers/metadata quorum, replication, leader/follower, ISR, high watermark, min.insync.replicas, acks.
- Producers: batching, compression, retries/idempotent producer, delivery timeout, max in-flight, partitioner, headers, serialization.
- Consumers: poll loop, group coordinator, offset commit (auto vs manual), rebalance protocols, session/heartbeat timeout, max.poll.interval, static membership, cooperative rebalance.
- Delivery semantics: at-most/at-least/exactly-once, idempotent producer, transactions/read_committed, duplicate handling.
- Kafka 4 changes: KRaft-only/ZooKeeper removal, protocol/version changes, client compatibility (verify exact Kafka 4 release notes).
- Operations/labs: CLI (`kafka-topics`, `kafka-console-producer/consumer`, `kafka-consumer-groups`), logs, metrics, topic configs, rebalance diagnosis.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / kafka-clients=4.4.0)

- **Version-pinned setup:** Kafka 4.x KRaft via Testcontainers/Docker, `kafka-clients` 4.4.0 or Boot-managed client, Java 25; no ZooKeeper.
- **Guided labs:** create partitioned topic; produce keyed records and observe partition/order; run two consumer groups; simulate consumer failure/rebalance; inspect retention/compaction.
- **Best practices:** key for ordering; size partitions deliberately; manual commits for side effects; monitor lag/ISR/rebalances; set idempotence/acks/min.insync.replicas.
- **Code module (planned):** `code/java-kafka-fundamentals/` — not written.

## 4. What changed, deprecated, or removed

- Kafka 4 KRaft-only changes, ZooKeeper removal, removed/deprecated broker/client configs/APIs.
- Protocol/version compatibility between brokers and clients; Spring Kafka/Boot managed client versions.
- Verify exact 4.4.0 client and Kafka 4 broker release notes before drafting.

## 5. Alternatives and trade-offs

- **Kafka vs RabbitMQ/SQS:** Kafka gives replayable ordered logs/high throughput; queues give per-message routing/simpler work queues.
- **More partitions vs ordering/ops:** more partitions scale consumers but increase metadata/rebalance cost and reduce cross-key ordering options.
- **acks=all vs leader-only:** durability higher at latency/availability cost; choose with replication/min.insync.replicas.
- **Compaction vs retention time:** compaction keeps latest key state; time retention keeps event history; combine carefully.
- **When not to use Kafka:** small request/reply work queues or simple scheduled jobs may be simpler with SQS/RabbitMQ/DB queue.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Event log/replay/stream processing | Kafka with keyed partitions | Kafka as low-latency RPC |
| Per-key ordering | Same key + partition ordering | Relying on global ordering |
| Critical durability | acks=all + min.insync.replicas + idempotent producer | acks=1 in production |
| Consumer side effects | Manual offset commit after processing | Auto-commit before side effect |
| Many small jobs | Queue service or simpler broker | Over-partitioned Kafka cluster |

## 7. Production checklist

- [ ] Replication factor/ISR/min.insync.replicas match durability needs.
- [ ] Partition count/key strategy documented; hot partitions monitored.
- [ ] Consumer lag, rebalance rate, under-replicated partitions alerted.
- [ ] Retention/compaction and disk capacity planned.
- [ ] Security (SASL/TLS/ACLs) and client quotas configured.

## 8. Pitfalls

1. **Assuming global ordering** — Kafka only orders within a partition; key choice determines order.
2. **Auto-commit before processing** — consumer crash loses messages; commit after side effect/idempotent handling.
3. **Too many partitions / rebalance storms** — slow restarts and unstable groups; tune session/heartbeat/poll intervals and partition count.
4. **`acks=1` with replication** — leader failure can lose acknowledged records; use `acks=all` and ISR settings.
5. **Ignoring consumer lag/disk** — retention deletes unconsumed data; monitor lag and capacity.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** Testcontainers Kafka 4 KRaft topic/produce/consume test, key ordering assertion, consumer group rebalance/lag check, and idempotent producer config.
- **Evidence required at verification:** Gradle test output, Kafka CLI/log evidence, deterministic ordering assertions.

## 10. Self-check

1. How do partitions, keys, and offsets determine ordering?
2. What do ISR, `acks`, and `min.insync.replicas` protect against?
3. When should a consumer commit offsets manually?
4. What changed in Kafka 4 KRaft mode?

## 11. Sources

- **Target official sources:** Apache Kafka 4 documentation/release notes (KRaft, producer/consumer configs, replication, design), Kafka clients 4.4 docs.
- **Volume books:** Kafka: The Definitive Guide 2e; Enterprise Integration Patterns.
- **Packet plan:** create `sources/excerpts/05-kafka-4-fundamentals.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
