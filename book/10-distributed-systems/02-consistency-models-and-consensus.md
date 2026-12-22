---
id: 10.consistency-models-and-consensus
title: Consistency Models and Consensus
part: 10-distributed-systems
chapter: 2
level: staff
status: outline
verified_at: null
versions:
  java: '25'
sources: []
prerequisites: []
related: []
tags:
- distributed-systems
- consistency
---

# Consistency Models and Consensus

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** distributed state must reconcile replicas/partitions without a global clock; wrong consistency assumptions cause lost updates, stale reads, and split brain.
- **Mental model:** consistency models are contracts between system and clients (linearizable → sequential/causal → read-your-writes/session → eventual); replication/quorums/consensus implement them with trade-offs.
- **Learning outcomes:** explain consistency models and CAP/PACELC; design replication/quorum reads/writes; understand consensus/leader election/leases; choose consistency per use case.
- **Prerequisites / artifact:** failure modes chapter 01, DB transactions; lab with stale-read/lost-update/conflict scenarios and quorum model.

## 2. How it works (deep dive)

- Consistency spectrum: linearizability, sequential, causal, read-your-writes, monotonic reads, eventual; session guarantees; examples in APIs.
- Replication: single-leader, multi-leader, leaderless; sync vs async replication; replication lag, failover, split brain; conflict resolution (LWW, version vectors, CRDTs).
- Quorums: N/R/W math, read-repair/hinted handoff, quorum consistency trade-offs, sloppy quorums.
- Transactions across partitions: 2PC/3PC limits, sagas/compensation, outbox/inbox, idempotency; distributed transactions anti-patterns.
- Consensus/coordination: Raft/Paxos/ZAB basics, leader election, logs/state machines, leases/fencing tokens, etcd/ZooKeeper/Kafka KRaft examples.
- Clock/time: logical clocks/Lamport/vector clocks, hybrid clocks, TTL/expiry pitfalls; monotonic vs wall time.
- Database specifics: PostgreSQL isolation levels/MVCC/streaming replication/failover, Kafka ISR/acks/min.insync.replicas, Redis replication/consistency caveats.
- Testing/observability: Jepsen-style fault testing, deterministic simulation, lag/conflict metrics, read-your-writes tests.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** PostgreSQL 19 transactions/replication, Kafka 4 ISR/acks, Spring Data JPA/transactions; Java 25; Testcontainers for DB/Kafka; consensus examples conceptual (etcd/Raft docs).
- **Guided labs:** demonstrate lost update/optimistic locking; stale read after async replica; outbox/saga flow; Kafka acks/ISR trade-off; model quorum R+W>N.
- **Best practices:** pick consistency per read/write; version/optimistic locks; idempotent handlers; outbox/idempotency; monitor replication lag; test stale reads/conflicts.
- **Code module (planned):** `code/java-consistency/` — not written.

## 4. What changed, deprecated, or removed

- PostgreSQL 19/streaming replication/failover changes, Kafka 4 KRaft/ISR changes, Hibernate 7 transaction/optimistic locking details; verify docs.
- Spring Framework 7.1 transaction/retry changes; deprecated vendor consistency flags.
- Update consensus/replication examples for pinned versions.

## 5. Alternatives and trade-offs

- **Strong vs eventual consistency:** strong simplifies correctness but costs latency/availability; eventual scales but requires conflict/read-your-writes design.
- **Optimistic vs pessimistic locking:** optimistic scales for low contention but retries conflicts; pessimistic blocks/limits contention but risks deadlocks/timeouts.
- **2PC vs saga:** 2PC gives atomic commit but couples/fails badly; saga is resilient/decoupled but eventual and compensating.
- **Single-leader vs multi-leader/leaderless:** single-leader simpler consistency; multi-leader writes local but conflicts; leaderless highly available but quorum/conflict complexity.
- **When to use consensus:** metadata/leader election/configuration; not per-request data through Raft.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Read-after-write UI | Sticky session/read-your-writes or sync read | Blindly reading async replica |
| Concurrent edits | Version/optimistic lock + conflict response | Last-write-wins silently |
| Cross-service workflow | Saga + idempotency + outbox | 2PC/XA across services |
| Leader/election/config | Consensus service (etcd/ZooKeeper/KRaft) | Hand-rolled leases without fencing |
| High-throughput writes | Partitioned log/quorum tuned by use case | Global strong consistency everywhere |

## 7. Production checklist

- [ ] Consistency guarantees documented per API/use case.
- [ ] Concurrency control (locks/versions) and conflict responses tested.
- [ ] Outbox/inbox/idempotency and saga compensation verified.
- [ ] Replication lag/failover/ISR monitored; split-brain safeguards/fencing present.
- [ ] Fault/stale-read tests and data reconciliation jobs in place.

## 8. Pitfalls

1. **Assuming synchronous replication everywhere** — lag/stale reads/data loss on failover; make guarantees explicit.
2. **Lost updates** — read-modify-write without version/lock; use optimistic locking/atomic updates.
3. **No fencing tokens** — old leader keeps writing after lease loss; use fencing/epochs.
4. **2PC/saga confusion** — trying atomic multi-service transactions; use saga/outbox and compensation.
5. **Clocks for ordering/expiry** — skew breaks TTL/order; use monotonic/logical clocks.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** optimistic lock/lost-update test; stale replica/read-your-writes demo; outbox + saga compensation test; Kafka ISR/acks scenario; consistency decision matrix.
- **Evidence required at verification:** Gradle test output, DB/Kafka scenario logs, and official references.

## 10. Self-check

1. How do linearizability, causal consistency, and eventual consistency differ?
2. What does R + W > N guarantee, and what does it not guarantee?
3. Why is consensus used for metadata rather than bulk data?
4. How do you implement read-your-writes for a user-visible update?

## 11. Sources

- **Target official sources:** Designing Data-Intensive Applications (book); PostgreSQL 19 concurrency/replication docs; Kafka 4 design/docs; Raft/etcd/RocketMQ docs as relevant; Spring transactions docs.
- **Volume books:** Designing Data-Intensive Applications; Database Internals; Kafka: The Definitive Guide 2e; Site Reliability Engineering.
- **Packet plan:** create `sources/excerpts/10-consistency-models-and-consensus.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
