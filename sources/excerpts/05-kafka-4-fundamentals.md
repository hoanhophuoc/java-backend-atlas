---
id: packet.05.kafka-4-fundamentals
chapter: 05.kafka-4-fundamentals
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", kafka_clients: "4.4.0", kafka: "4.4.0" }
status: complete
---

# Research Packet: Kafka 4 Fundamentals and KRaft

## Official excerpts (accessed 2026-12-23)

- Apache Kafka 4.4 Upgrade Guide — https://kafka.apache.org/44/getting-started/upgrade/
  - Kafka 4.4 supports KRaft mode only; ZooKeeper mode is removed. Broker upgrades require KRaft metadata and software versions at least 3.3.x.
- Kafka 4.4 KRaft operations — https://kafka.apache.org/44/operations/kraft/
  - Processes use broker, controller, or combined broker+controller roles; a KRaft quorum stores cluster metadata.
- Kafka 4.4 producer configuration — https://kafka.apache.org/44/configuration/producer-configs
  - `acks=all` waits for the current in-sync replicas (ISR). `min.insync.replicas` sets the minimum ISR size for `acks=all` writes. `delivery.timeout.ms` bounds total time to report success/failure; retries should generally be left unset and controlled via delivery timeout.
  - `enable.idempotence` prevents duplicate records from producer retries; with it, conflicting settings can disable or reject idempotence. `transactional.id` enables transactions and implies idempotence; idempotence applies within one producer session.
- Kafka 4.4 KafkaProducer API — https://kafka.apache.org/44/javadoc/org/apache/kafka/clients/producer/KafkaProducer.html
  - Since Kafka 3.0 idempotence defaults to true; with idempotence enabled `acks` defaults to `all` and `retries` defaults to `Integer.MAX_VALUE`. Application-level re-sends are not de-duplicated.
- Kafka 4.4 consumer configuration — https://kafka.apache.org/44/configuration/consumer-configs
  - `enable.auto.commit`, `auto.offset.reset`, `session.timeout.ms`, `heartbeat.interval.ms`, and `max.poll.interval.ms` control group liveness and commit behavior. `isolation.level=read_uncommitted` is the default; `read_committed` hides aborted transactional records and reads up to the last stable offset (LSO).
  - The newer consumer rebalance protocol is enabled with `group.protocol=consumer`; some classic settings such as `session.timeout.ms` and `heartbeat.interval.ms` do not apply to that protocol.
- Kafka 4.4 consumer rebalance protocol — https://kafka.apache.org/44/operations/consumer-rebalance-protocol
  - `group.protocol=consumer` selects the newer protocol; verify server/client support before enabling it.
- Kafka 4.4 topic configs — https://kafka.apache.org/44/configuration/topic-configs
  - `cleanup.policy=delete` removes segments by retention limits; `compact` keeps the latest value per key; both can be combined. Topic configs override broker defaults per topic.
- Kafka 4.4 design — https://kafka.apache.org/44/design/design
  - Records are ordered within a partition, not across all topic partitions. Message delivery semantics are at-most-once (may lose, never redeliver), at-least-once (never lose, may redeliver), and exactly-once (processed once and only once) under a stated failure model.
- Kafka 4.4 release announcement — https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement
  - 4.4.0 contains 25 KIPs and 963 commits since 4.3.0. KIP-1191 adds dead-letter queues for share groups; records rejected or released beyond the delivery limit become eligible when `share.version` is upgraded to 2 and the DLQ topic/dynamic configs are set.
- Kafka 4.4 basic operations — https://kafka.apache.org/44/operations/basic-kafka-operations/
  - Topic creation/config and consumer-group inspection expose current offset, log-end offset, and lag; Admin API supports topic/partition administration.
- Spring Boot 4.2 Kafka support — https://docs.spring.io/spring-boot/4.2/reference/messaging/kafka.html
  - Boot auto-configures Kafka infrastructure and binds `spring.kafka.*`; Spring Kafka 4.2 requires `kafka-clients` 4.4.0.

## Lab evidence (`code/java-messaging-eda/`, 2026-12-23)

- `KafkaFundamentalsTest` against `apache/kafka:4.4.0` (KRaft container via Testcontainers 2.0.5):
  - 30 keyed records on a 3-partition topic: each key maps to one partition, per-key order is preserved, records spread across partitions, and headers survive;
  - a consumer group commits offsets, a second consumer in the same group resumes at the committed offset (reads only the two new records), and AdminClient reports committed offset 5;
  - `ProducerConfig` defaults report `enable.idempotence=true`, `acks=-1` (the parsed form of `acks=all`), and `retries=Integer.MAX_VALUE`;
  - topic configs created with `cleanup.policy=compact,delete` and `retention.ms=60000` are returned by AdminClient.

## Open questions

- None blocking. Multi-broker ISR/failover, Kafka CLI commands, share groups, and quota/security operation are covered from official docs in prose; the lab uses a single KRaft broker.
