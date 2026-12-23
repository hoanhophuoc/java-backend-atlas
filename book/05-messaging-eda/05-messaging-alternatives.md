---
id: 05.messaging-alternatives
title: RabbitMQ, SQS, and Broker Trade-offs
part: 05-messaging-eda
chapter: 5
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- messaging
- architecture
---

# RabbitMQ, SQS, and Broker Trade-offs

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** choosing the broker is a long-lived operational decision; queues, routing, ordering, and cloud-managed services change failure and cost behavior.
- **Mental model:** RabbitMQ routes messages through exchanges/bindings to queues; SQS is a managed distributed queue with visibility timeouts; Kafka is a partitioned replayable log; pick by delivery/routing/throughput/ops needs.
- **Learning outcomes:** explain AMQP/RabbitMQ and SQS semantics; compare brokers; configure Spring AMQP/SQS clients; design retries/DLQ/idempotency; choose with a trade-off matrix.
- **Prerequisites / artifact:** messaging basics, chapter 01 Kafka; lab with RabbitMQ and SQS (or LocalStack) plus a decision record.

## 2. How it works (deep dive)

- AMQP/RabbitMQ: exchanges (direct/topic/fanout/headers), bindings, queues, routing keys, acks/nacks, prefetch/QoS, durable messages, TTL/DLX, quorum queues, clustering/federation basics.
- SQS: standard vs FIFO queues, visibility timeout, message retention, long polling, batch send/receive, DLQ/redrive, deduplication/message groups (FIFO), IAM/encryption, at-least-once semantics.
- Delivery semantics across brokers: ack timing, redelivery, ordering, duplicate handling, poison messages, DLQ/retry topology.
- Spring clients: Spring AMQP (`RabbitTemplate`, `@RabbitListener`, listener container, converters, error handling), Spring Cloud AWS/SQS client behavior, Jackson 3 message conversion, connection/retry configs.
- Operations: broker HA/quorum, disk/memory alarms, flow control, connection/channel churn, monitoring queue depth/unacked, SQS metrics/visibility errors.
- Architecture patterns: work queue, pub/sub, request/reply, routing, priority/delay, outbox into broker, schema/versioning, idempotency.
- Local testing: Testcontainers RabbitMQ, LocalStack or SQS emulator; deterministic ack/redelivery tests.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Java 27; Spring AMQP with RabbitMQ Testcontainers; AWS SDK v2 SQS client or LocalStack (verify pinned versions during research).
- **Guided labs:** RabbitMQ topic exchange routing + manual ack/requeue/DLX; SQS visibility timeout/redelivery/DLQ; poison message idempotency test; broker comparison exercise.
- **Best practices:** idempotent consumers; DLQ + replay; prefetch/batch tuning; encryption/IAM least privilege; monitor queue depth/age; avoid unbounded retries.
- **Code module (planned):** `code/java-messaging-alternatives/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- RabbitMQ, Amazon SQS, and Kafka 4.4.0 trade-offs for current Spring Boot 4.2.1 integrations.
- Spring AMQP and Spring Cloud AWS versions resolved by the Boot 4.2.1 BOM.

## 5. Alternatives and trade-offs

- **RabbitMQ vs Kafka:** Rabbit flexible routing/per-message queues; Kafka replayable high-throughput log and stream ecosystem.
- **SQS vs RabbitMQ:** SQS is managed/no-ops with limited routing; RabbitMQ is self-managed/rich routing but needs operations.
- **Standard vs FIFO SQS:** FIFO adds ordering/dedupe but lower throughput/cost; standard scales simpler.
- **Managed cloud queue vs self-hosted:** cloud reduces ops but adds vendor lock-in/data transfer/IAM complexity.
- **When not to use a broker:** simple in-process async or a database outbox/queue may suffice at small scale.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Complex routing/delay/priority | RabbitMQ exchanges/DLX/TTL | Kafka for per-message routing |
| Cloud-native simple work queue | SQS + DLQ | Self-hosting Rabbit without ops team |
| Replay/stream processing/high throughput | Kafka | SQS/Rabbit for long replay |
| Strict ordering per group | FIFO SQS / Rabbit single consumer / Kafka key | Standard SQS global ordering |
| Poison message handling | DLQ + idempotent replay | Infinite immediate requeue storm |

## 7. Production checklist

- [ ] Delivery semantics/ack/idempotency documented per queue/topic.
- [ ] DLQ/redrive and retention configured; queue depth/age alerted.
- [ ] Prefetch/concurrency/visibility timeout tuned and tested.
- [ ] Encryption/IAM/network isolation enabled; secrets externalized.
- [ ] Broker HA/backup/upgrade and capacity plan reviewed.

## 8. Pitfalls

1. **Infinite requeue loop** — poison message spins CPU; use DLQ and non-retryable classification.
2. **Visibility timeout shorter than processing** — message redelivered while still processing; align timeout/heartbeat/idempotency.
3. **Ack after side effect missing** — crash loses message; ack after successful idempotent commit.
4. **Ignoring prefetch/unacked limits** — consumer memory/throughput collapse; tune QoS and monitor.
5. **Assuming exactly-once from queue** — SQS/Rabbit typically at-least-once; design idempotency.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** RabbitMQ Testcontainers routing/DLX/ack test, SQS LocalStack visibility/DLQ test, idempotency duplicate test, and broker decision matrix.
- **Evidence required at verification:** Gradle test output, observed redelivery/DLQ behavior, and pinned client docs.

## 10. Self-check

1. How do exchanges, bindings, and queues route messages in RabbitMQ?
2. How does SQS visibility timeout cause redelivery?
3. Which broker would you choose for replayable streaming vs complex routing?
4. How do you prevent a poison message from looping forever?

## 11. Sources

- **Target official sources:** RabbitMQ docs, AWS SQS docs, Spring AMQP reference, Spring Boot 4.2.1 messaging docs, AWS SDK v2 docs.
- **Volume books:** Enterprise Integration Patterns; Kafka: The Definitive Guide 2e; Cloud Native Spring in Action.
- **Packet plan:** create `sources/excerpts/05-messaging-alternatives.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
