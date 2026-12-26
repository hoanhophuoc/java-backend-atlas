---
chapter: 10.consistency-models-and-consensus
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Consistency Models and Consensus

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | A consistency model is a safety property defining the set of legal histories; serializability requires every legal history to be equivalent to a totally ordered execution. | Jepsen: Consistency Models | yes |
| 2 | Raft provides leader election, log replication, and safety. | The Raft Consensus Algorithm | yes |
| 3 | etcd documentation covers cluster operations, leader election, leases, locks, watches, and API guarantees. | etcd Documentation | yes |
| 4 | PostgreSQL 19 Read Committed sees a statement-start snapshot; Repeatable Read sees the first-statement snapshot and may abort with a serialization failure; Serializable guarantees equivalence to a serial execution; applications must retry serialization failures; PostgreSQL uses predicate locking/SSI. | PostgreSQL 19: Transaction Isolation | yes |
| 5 | `INSERT ... ON CONFLICT DO NOTHING` / `DO UPDATE SET` and `RETURNING` are supported. | PostgreSQL 19: INSERT | yes |
| 6 | Spring Data JPA supports `@Lock(LockModeType.READ)` on query methods and locking metadata on redeclared CRUD methods. | Spring Data JPA: Locking | yes |
| 7 | A saga is a sequence of local transactions with compensating transactions on failure. | microservices.io: Saga | yes |
| 8 | Transactional outbox writes business state and event in one database transaction; a relay may publish and fail before recording success, so duplicates remain possible. | microservices.io: Transactional Outbox | yes |
| 9 | An idempotent consumer records processed message IDs and discards repeats. | microservices.io: Idempotent Consumer | yes |
| 10 | Lab covers quorum math (2 tests), saga compensation (3 tests), and PostgreSQL optimistic locking/outbox/relay behavior (5 integration tests). | Local `code/java-distributed-systems/` build | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-distributed-systems` — 40 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS. No factual corrections were required. The verifier confirmed the PostgreSQL 19 isolation and predicate-locking statements, the `ON CONFLICT` syntax, the Spring Data JPA locking API, and the Saga/Outbox/Idempotent Consumer pattern descriptions against public official sources.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
