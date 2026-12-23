---
id: 03.transactions-and-locking
title: Transactions, Isolation Levels, and Locking
part: 03-persistence
chapter: 3
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
  hibernate-orm: 7.4.18.Final
sources: []
prerequisites: []
related: []
tags:
- transactions
- jpa
---

# Transactions, Isolation Levels, and Locking

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** incorrect isolation or locking creates silent data corruption, lost updates, deadlocks, and production incidents under concurrency.
- **Mental model:** transaction = atomic unit of work with visibility rules (isolation) and conflict rules (locking/MVCC); Spring `@Transactional` is a proxy boundary around a connection/EntityManager.
- **Learning outcomes:** configure propagation/rollback; choose isolation levels; use optimistic/pessimistic locking; reproduce and fix anomalies/deadlocks; test concurrency.
- **Prerequisites / artifact:** chapters 01–02, SQL transactions/MVCC basics; lab with concurrent updates, retries, and deadlock diagnosis.

## 2. How it works (deep dive)

- ACID properties in practice; Spring `PlatformTransactionManager`, `TransactionTemplate`, proxy-based `@Transactional` and self-invocation caveat.
- Propagation (`REQUIRED`, `REQUIRES_NEW`, `NESTED`, `SUPPORTS`, etc.), rollback rules (`RollbackFor`), read-only, timeout, transaction synchronization.
- Isolation levels and anomalies: dirty read, non-repeatable read, phantom read, lost update, write skew; DB-specific behavior in PostgreSQL.
- Optimistic locking (`@Version`, `OptimisticLockException`, retry/backoff) vs pessimistic locking (`PESSIMISTIC_READ/WRITE`, `SELECT ... FOR UPDATE`).
- Deadlocks: lock ordering, retry boundaries, transaction size, index locks; detecting with DB logs/metrics.
- Transaction boundaries around external calls (HTTP, messaging), outbox/long transaction risks, read replicas and stale reads.
- Testing concurrency with deterministic latches/executors and real PostgreSQL.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / hibernate-orm 7.4.18.Final)

- **Version-pinned setup:** Boot 4.2.1, Hibernate 7.4.18.Final, PostgreSQL/Testcontainers; Java 27 concurrency utilities (`CountDownLatch`, virtual threads) for concurrency tests.
- **Guided labs:** demonstrate lost update with and without `@Version`; implement retry on optimistic conflict; force and diagnose a deadlock with two transactions; test `REQUIRES_NEW` rollback behavior.
- **Best practices:** keep transactions short; never hold transactions across remote calls; retry only idempotent/optimistic paths; set DB constraints too.
- **Code module (planned):** `code/java-transactions-locking/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Framework 7.1.1 transaction management, propagation, isolation, and locking APIs.
- Hibernate ORM 7.4.18.Final lock modes and PostgreSQL 19.0 timeout and error behavior.
- Java 27 concurrency utilities for contention tests.

## 5. Alternatives and trade-offs

- **Optimistic vs pessimistic locking:** optimistic scales for low contention but needs retries; pessimistic blocks/conflicts earlier but risks contention/deadlocks.
- **Higher isolation vs application locking:** DB isolation simplifies some anomalies but costs throughput; explicit locks/versions target specific conflicts.
- **Transaction per request vs long transaction:** short transactions reduce locks; long transactions can hide external calls and bloat MVCC.
- **`@Transactional` magic vs explicit `TransactionTemplate`:** annotation is concise; template is clearer for dynamic/programmatic boundaries.
- **When not to retry:** non-idempotent side effects or repeated serialization failures need compensation/outbox, not blind retries.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Concurrent edit of same row | `@Version` + retry or pessimistic lock | Last-write-wins silently |
| Financial/stock invariant | Short transaction + DB constraint/lock | Optimistic-only without retry |
| External HTTP call in workflow | Outbox/after-commit event | Holding DB transaction during call |
| Read-only report | Read-only transaction / replica | Unnecessary locks |
| Deadlock under load | Consistent lock order + bounded retry | Unbounded automatic retry |

## 7. Production checklist

- [ ] Transaction boundaries are explicit; no remote I/O inside transactions.
- [ ] Isolation level and lock strategy are documented per critical invariant.
- [ ] DB constraints back up application checks.
- [ ] Deadlock/lock-timeout metrics and alerting exist; retries are bounded/idempotent.
- [ ] Concurrency tests cover race conditions and rollback cases.

## 8. Pitfalls

1. **Self-invocation bypasses `@Transactional`** — calling a proxied method from inside the same bean skips the interceptor; use another bean/TransactionTemplate.
2. **Checked exceptions no rollback** — default rollback is for unchecked exceptions; configure `rollbackFor` carefully.
3. **Long transactions holding locks during HTTP calls** — causes timeouts, pool exhaustion, bloat; use outbox/events.
4. **Blind retry of optimistic locks** — without idempotency/side-effect safety, retries duplicate work.
5. **Assuming one isolation level fits all** — verify anomalies under real concurrency and DB dialect.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** concurrent update race, optimistic retry, pessimistic lock, propagation/rollback tests against PostgreSQL Testcontainers.
- **Evidence required at verification:** deterministic test output, observed conflict/deadlock behavior, and rollback assertions.

## 10. Self-check

1. How does Spring proxy-based `@Transactional` work, and when is it bypassed?
2. Which anomalies do `READ COMMITTED`, `REPEATABLE READ`, and `SERIALIZABLE` prevent?
3. When do you choose optimistic versus pessimistic locking?
4. Why are external calls inside a transaction dangerous?

## 11. Sources

- **Target official sources:** Spring Framework 7.1.1 transaction docs, Spring Data JPA transaction docs, Hibernate 7 locking docs, PostgreSQL 19 transaction/isolation docs.
- **Volume books:** High-Performance Java Persistence; Java Persistence with Spring Data and Hibernate; PostgreSQL 14 Internals.
- **Packet plan:** create `sources/excerpts/03-transactions-and-locking.md` with excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
