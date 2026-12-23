---
id: 10.idempotency-and-delivery-guarantees
title: Idempotency and Delivery Guarantees
part: 10-distributed-systems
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
- distributed-systems
- messaging
---

# Idempotency and Delivery Guarantees

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** networks retry and crash mid-operation; without idempotency, duplicate requests/messages double-charge, duplicate orders, and corrupt state.
- **Mental model:** at-least-once delivery + idempotent processing = effectively-once effect; each operation has a stable identity/key, dedup state, and atomic side-effect boundary.
- **Learning outcomes:** design idempotency for HTTP and messaging; implement dedup stores/inbox/outbox; handle concurrency/races; test duplicates/failures and clean up keys.
- **Prerequisites / artifact:** HTTP/API design, Kafka/messaging, transactions; lab with idempotent write endpoint and consumer tests under duplicates/crashes.

## 2. How it works (deep dive)

- Delivery semantics: at-most-once, at-least-once, exactly-once terminology; Kafka transactions/consumer offsets limits; why end-to-end exactly-once still needs idempotent sinks.
- Idempotency keys (HTTP/AWS-style): client-generated key, request fingerprint, stored result/status, replay behavior, concurrent duplicate handling, TTL/retention, 409/422 on mismatch.
- Database techniques: unique constraints natural keys, `INSERT ... ON CONFLICT`, idempotent upserts, version/optimistic locking, dedup table + transaction, state machine transitions; transaction outbox/inbox tables.
- Messaging: consumer idempotency by message ID/business key, transaction boundary between side effect and offset/ack (outbox pattern vs Kafka transactions), ordering/partitions, poison/DLQ, replay safety.
- Race conditions: simultaneous duplicates, double-checked inserts, `SELECT FOR UPDATE`/advisory locks/unique violation handling; atomic state transitions.
- Failure windows: crash before/after commit/ack/publish; recovery/reconciliation; idempotent external side effects (payment APIs with their own keys).
- Testing: duplicate requests/messages, concurrent duplicates, crash injection between steps, replay/DLQ, cleanup/retention tests.
- Observability: dedup hits/metrics, key conflicts, replay alerts, audit/reconciliation.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring MVC/ProblemDetail, Spring Data JPA/PostgreSQL 19, Kafka 4/Spring Kafka; Testcontainers; Java 27.
- **Guided labs:** POST endpoint with `Idempotency-Key` + stored response; unique constraint/on-conflict handling concurrent duplicates; Kafka consumer inbox/outbox dedup test; crash/duplicate scenario tests.
- **Best practices:** stable client key + request hash; atomic dedup+side effect; return original result on replay; TTL keys; idempotent consumers per message; test duplicates/concurrency/crashes.
- **Code module (planned):** `code/java-idempotency/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Idempotency keys, deduplication, outbox, and delivery guarantees with Spring Kafka 4.2.1 and PostgreSQL 19.0.
- Exactly-once vs at-least-once trade-offs and tests with Testcontainers 2.0.5.

## 5. Alternatives and trade-offs

- **HTTP idempotency key vs natural unique constraint:** key supports arbitrary requests/responses; unique constraint protects business identity; often combine.
- **Dedup table vs message broker dedup:** app dedup covers side effects/end-to-end; broker dedup (e.g. Kafka idempotent producer) only covers producer retries within session.
- **Outbox vs Kafka transactions:** outbox works across DB/broker with simple commits and replay; Kafka transactions need special consumers and don't cover DB atomically.
- **Dedup forever vs TTL:** retention bounds storage; TTL must exceed max retry/replay window.
- **When not to idempotent-ify:** read-only safe calls (GET) or truly non-repeatable explicit operations; document if unavoidable.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Client may retry POST/payment | Idempotency key + stored response | Creating duplicates per retry |
| Message consumer side effects | Business/message ID + dedup/inbox | Assuming broker exactly-once |
| DB + event publish atomicity | Outbox table + publisher | Publish inside transaction without outbox |
| Concurrent duplicate requests | Unique constraint/atomic state transition | Check-then-insert race |
| Replay/DLQ messages | Idempotent handler + state check | Reapplying effects blindly |

## 7. Production checklist

- [ ] Idempotency keys/message IDs, fingerprint, response replay behavior documented.
- [ ] Dedup state stored atomically with side effect; races handled.
- [ ] TTL/cleanup/retention > max retry/replay window.
- [ ] Outbox/inbox and crash-recovery/reconciliation verified.
- [ ] Duplicate/concurrent/crash tests and dedup metrics/alerts in place.

## 8. Pitfalls

1. **Check-then-act race** — two duplicates both pass check; enforce unique constraint/atomic transition.
2. **Key stored separately from side effect** — crash between them duplicates/loses effect; same transaction/outbox.
3. **Key too short TTL** — late retries duplicate; retain beyond retry/replay window.
4. **Same key different payload** — returning wrong cached result; store request hash and reject mismatch.
5. **Assuming Kafka exactly-once solves everything** — DB/external side effects still need idempotency.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** idempotent POST endpoint (key/hash/stored result), concurrent duplicate test, Kafka consumer inbox/dedup + outbox test, DLQ replay idempotency test.
- **Evidence required at verification:** Gradle test output, DB/broker duplicate-scenario evidence, and official citations.

## 10. Self-check

1. Why does at-least-once delivery require idempotent consumers?
2. What should an idempotency key store, and for how long?
3. How do you avoid check-then-insert races?
4. How do outbox and inbox patterns make side effects reliable?

## 11. Sources

- **Target official sources:** IETF Idempotency-Key draft/RFCs, AWS idempotency guidance, PostgreSQL 19 constraints/on-conflict docs, Spring Kafka/Spring Data JPA docs, Kafka design docs.
- **Volume books:** Designing Data-Intensive Applications; Enterprise Integration Patterns; Kafka: The Definitive Guide 2e; Release It! 2e.
- **Packet plan:** create `sources/excerpts/10-idempotency-and-delivery-guarantees.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
