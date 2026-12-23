---
id: 05.event-driven-patterns
title: Outbox, Saga, Idempotency, and Delivery Semantics
part: 05-messaging-eda
chapter: 4
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
  spring-kafka: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- eda
- patterns
---

# Outbox, Saga, Idempotency, and Delivery Semantics

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** async messaging solves coupling and scaling but introduces dual-write, duplicate delivery, ordering, compensation, and eventual-consistency problems.
- **Mental model:** every event-driven workflow needs an ownership boundary, transactional publication strategy (outbox/CDC), idempotent consumers, retry/DLQ policy, and saga/compensation design.
- **Learning outcomes:** implement outbox/inbox; design idempotent consumers; choose saga orchestration vs choreography; handle retries/DLQ/ordering/schema evolution.
- **Prerequisites / artifact:** chapters 01–02, transactions; lab with DB transaction + outbox, idempotent consumer, retry/DLQ, and saga compensation.

## 2. How it works (deep dive)

- Integration styles: sync vs async, event notification vs event-carried state transfer vs event sourcing; coupling and contract implications.
- Dual-write problem: DB commit + broker publish inconsistency; transactional outbox, CDC/Debezium, polling publisher, inbox table, reconciliation.
- Delivery semantics: at-most/at-least/exactly-once; why end-to-end exactly-once is a system property; idempotency keys/dedupe store/TTL/concurrency races.
- Sagas: orchestration vs choreography, local transactions, compensation, timeouts, deadlocks, observability, idempotent steps.
- Retry/DLQ: retryable vs non-retryable errors, backoff/jitter, poison messages, DLQ replay/operations, ordering impact.
- Ordering/partitioning: key choice, per-entity ordering, concurrency, out-of-order events and version/timestamp handling.
- Schema evolution: event envelope/versioning, backward/forward compatibility, consumer-driven contracts, data retention/privacy.
- Testing event flows: Testcontainers, Awaitility, deterministic outbox/consumer tests, failure injection.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / spring-kafka=4.2.1 / kafka-clients=4.4.0)

- **Version-pinned setup:** Boot 4.2.1, Spring Kafka 4.2.1, Kafka 4 KRaft Testcontainers, PostgreSQL Testcontainers, Java 27; scheduled outbox publisher option.
- **Guided labs:** create order + outbox in one DB transaction; publish and consume idempotently; inject duplicate/downstream failure; implement retry/DLQ; run saga with compensation.
- **Best practices:** publish after commit via outbox/CDC; idempotency unique constraint; monitor lag/DLQ; envelope events with IDs/versions; test failures not just happy path.
- **Code module (planned):** `code/java-event-driven-patterns/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Outbox, saga, idempotent consumers, and delivery semantics with Spring Kafka 4.2.1 and Kafka 4.4.0.
- Testcontainers 2.0.5 and JUnit 6.1.3 verification techniques.

## 5. Alternatives and trade-offs

- **Outbox vs CDC:** outbox is app-controlled/simple to test; CDC is less code but adds connector/ops and schema coupling.
- **Choreography vs orchestration saga:** choreography decouples but is hard to observe/debug; orchestration centralizes flow but adds coordinator service.
- **Exactly-once vs idempotent at-least-once:** EOS is simpler only inside Kafka; idempotent consumers work across HTTP/DB/brokers.
- **DLQ vs retry topic vs blocking retry:** DLQ isolates poison messages; retry topics preserve throughput; blocking retry is simple but stalls partition.
- **When not to use sagas:** short single-service transactions should stay local ACID; avoid distributed complexity without clear boundary.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| DB change must emit event | Transactional outbox (+ polling/CDC) | Publish before/after commit separately |
| Duplicate messages possible | Idempotency key + unique constraint/dedupe | Assuming broker delivers once |
| Long multi-service workflow | Saga with explicit steps/compensation | Distributed DB transaction |
| Poison message | Retry backoff + DLQ + replay runbook | Infinite in-place retry |
| Cross-service ordering | Partition by entity key + versioning | Assuming global order |

## 7. Production checklist

- [ ] Outbox/inbox tables indexed, cleaned up/archived, and monitored for lag/backlog.
- [ ] Consumers idempotent under concurrent duplicate delivery.
- [ ] Retry/DLQ policy, replay tooling, and metrics exist.
- [ ] Saga timeouts/compensation and stuck-workflow alerts exist.
- [ ] Event schema/version and retention/privacy rules documented.

## 8. Pitfalls

1. **Dual write without outbox/CDC** — one side commits, the other fails; data divergence.
2. **Dedupe race** — check-then-insert without unique constraint allows duplicates; enforce atomic uniqueness.
3. **Saga without idempotent steps** — retries double-charge/double-update; every step needs idempotency.
4. **Ordering assumptions across keys/partitions** — out-of-order updates overwrite newer state; use versions/keys.
5. **DLQ without replay/monitoring** — poison messages silently accumulate; alert and document replay.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** order transaction + outbox row → publisher → idempotent consumer; duplicate injection; consumer failure retry/DLQ; saga compensation test with Testcontainers Postgres/Kafka.
- **Evidence required at verification:** Gradle test output, deterministic outbox/idempotency assertions, DLQ/retry evidence.

## 10. Self-check

1. Why is dual write unsafe, and how does outbox fix it?
2. What makes a consumer idempotent under concurrency?
3. When do you choose saga orchestration over choreography?
4. How do DLQs and retry topics affect ordering and operations?

## 11. Sources

- **Target official sources:** Apache Kafka 4 docs (delivery/transactions), Spring Kafka 4.2.1 reference, Spring Boot 4.2.1 docs, Microservices Patterns/Enterprise Integration Patterns concepts, Debezium docs if CDC covered.
- **Volume books:** Microservices Patterns; Enterprise Integration Patterns; Kafka: The Definitive Guide 2e.
- **Packet plan:** create `sources/excerpts/05-event-driven-patterns.md` with excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
