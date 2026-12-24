---
id: 03.transactions-and-locking
title: Transactions, Isolation Levels, and Locking
part: 03-persistence
chapter: 3
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-framework: "7.1.1"
  hibernate-orm: "7.4.18.Final"
  gradle: "9.9.4"
sources:
  - id: spring-framework-tx
    type: official
    locator: "Spring Framework 7.1 Reference: Using @Transactional"
    url: "https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html"
  - id: spring-framework-tx-rollback
    type: official
    locator: "Spring Framework 7.1 Reference: Rolling Back a Declarative Transaction"
    url: "https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html"
  - id: spring-framework-tx-propagation
    type: official
    locator: "Spring Framework 7.1 Reference: Transaction Propagation"
    url: "https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html"
  - id: hibernate-ug-7.4
    type: official
    locator: "Hibernate ORM 7.4 User Guide: Locking"
    url: "https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html"
  - id: packet-03-transactions-and-locking
    type: internal
    locator: "sources/excerpts/03-transactions-and-locking.md"
prerequisites:
  - 03.jpa-hibernate-7-basics
  - 03.spring-data-jpa-repositories
related:
  - 03.entity-mapping-and-performance
tags:
  - transactions
  - jpa
---

# Transactions, Isolation Levels, and Locking

> **TL;DR.** A Spring transaction is a proxy-managed unit of work around a JDBC connection and `EntityManager`. Keep it short, put boundaries on service methods, and choose the conflict strategy to match the invariant: `@Version` optimistic locking for low-contention edits that can retry, pessimistic locking for short critical sections that must serialize, and database constraints for invariants that must never break. Checked exceptions do not roll back by default; self-invocation bypasses the proxy.

## 1. Why it matters / mental model

Concurrency bugs rarely show up in single-threaded tests. Lost updates, stale reads, and deadlocks appear under production load when two transactions touch the same rows. Model a transaction as:

```text
service call -> proxy begins transaction -> EntityManager / connection bound to thread
             -> reads + writes + locks -> flush -> commit or rollback
```

Spring Framework 7.1's `@Transactional` works by default in proxy mode: only external calls through the proxy are intercepted, so self-invocation inside the same bean does not start a transaction [Using @Transactional](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html). The proxy also explains why `@Transactional` must sit on public methods of Spring beans, not private helpers.

## 2. How it works (deep dive)

`@Transactional` defaults include propagation `REQUIRED`, isolation `DEFAULT`, read-write mode, and no timeout (`-1`). `REQUIRED` joins an existing transaction or starts a new physical transaction. When a method participates in an outer transaction, it joins the outer scope's isolation, timeout, and read-only characteristics; configure `validateExistingTransaction` if mismatched settings must be rejected [Transaction Propagation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html). `REQUIRES_NEW` suspends the outer transaction and starts an independent one; use it only when the inner work must commit or roll back separately (for example, audit records).

Rollback rules: unchecked exceptions (`RuntimeException`) and `Error` roll back by default. Checked exceptions do not roll back unless you configure `rollbackFor` [Rolling Back](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html). Prefer domain exceptions that extend `RuntimeException` when failure must roll back; use `noRollbackFor` explicitly if a checked failure is expected to commit other work.

Isolation levels describe visibility between concurrent transactions:

| Level | Typical protection | Still possible |
|---|---|---|
| `READ_UNCOMMITTED` | Minimal | Dirty reads, non-repeatable reads, phantoms |
| `READ_COMMITTED` | No dirty reads | Non-repeatable reads, phantoms |
| `REPEATABLE_READ` | Stable repeated reads | Phantoms depending on database implementation |
| `SERIALIZABLE` | Strongest SQL isolation | Serialization failures that require retry |

Isolation semantics depend on the database engine and its MVCC implementation; verify the behavior on the production database rather than assuming a level prevents every anomaly.

Locking strategies:

- **Optimistic locking** uses `@Version` on an entity. Hibernate checks the version during flush/commit and increments it; if the database row carries a different version, the update matches no row and Hibernate raises an optimistic locking failure [Hibernate Locking](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html). The application must reload and retry or return a conflict response.
- **Pessimistic locking** asks the database to lock rows immediately. `LockModeType.PESSIMISTIC_WRITE` requests an explicit write lock — commonly `SELECT ... FOR UPDATE` or the database's equivalent — and holds it until the transaction ends. Hibernate always uses the database's locking mechanism, never in-memory locks [Hibernate Locking](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Framework 7.1.1)

Put write boundaries on service methods and let entities dirty-check inside them:

```java
@Transactional
public void renameBook(Long bookId, String title) {
    Book book = books.findById(bookId).orElseThrow();
    book.rename(title);
}

@Transactional(readOnly = true)
public List<BookSummary> summariesForAuthor(Long authorId) {
    return books.findSummariesByAuthorId(authorId);
}
```

Optimistic conflicts surface as `ObjectOptimisticLockingFailureException`, a subclass of Spring's `OptimisticLockingFailureException`. Catch it at the service boundary and retry a bounded number of times with jitter, or return `409 Conflict` with a fresh ETag. Do not retry non-idempotent external side effects blindly.

Pessimistic write lock on a repository method:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select b from Book b where b.id = :id")
Optional<Book> findByIdForUpdate(@Param("id") Long id);
```

Use it inside a short `@Transactional` method that reads the locked row, checks the invariant, updates it, and commits. For invariants such as stock counts or unique reservations, also add database constraints and keep lock order consistent across services to reduce deadlocks.

Programmatic boundaries use `TransactionTemplate` when the boundary is dynamic or when a method must call its own transactional logic; both `@Transactional` and `TransactionTemplate` still rely on the same `PlatformTransactionManager`. Read-only transactions are a hint for flush mode and driver optimizations, not a security boundary.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Framework 7.1.1 transaction annotations, `TransactionTemplate`, propagation, isolation, read-only and timeout settings.
- Hibernate ORM 7.4.18.Final `@Version` optimistic locking, `LockModeType`, JPQL `@Lock`, and query lock hints.
- Spring Boot 4.2.1 auto-configured `JpaTransactionManager` for the `EntityManagerFactory`.
- Java 27 concurrency primitives (`CountDownLatch`, `Semaphore`, virtual threads) for deterministic contention tests.

## 5. Alternatives and trade-offs

- **Optimistic vs pessimistic:** optimistic avoids blocking and scales for low contention, but conflicts fail at commit and need retries; pessimistic blocks earlier and prevents wasted work, but holds database locks and risks timeouts/deadlocks.
- **Higher isolation vs explicit locks:** higher isolation protects broader invariants but increases serialization failures; explicit locks or version columns target a specific conflict.
- **`@Transactional` vs `TransactionTemplate`:** annotation is concise and declarative; template makes dynamic boundaries and self-calls explicit.
- **Short transaction vs long workflow:** short transactions free connections and locks; long workflows need outbox/after-commit events instead of holding a transaction across remote calls.
- **When not to retry:** non-idempotent side effects, contention-heavy hot rows, or repeated deadlocks need design changes (batching, partitioning, consistent lock order), not more retries.

## 6. Decision guide

| Situation | Prefer | Avoid |
|---|---|---|
| Concurrent edit of the same row | `@Version` + bounded retry or `409` | Silent last-write-wins |
| Short critical invariant update | `PESSIMISTIC_WRITE` in a short transaction | Holding the lock across HTTP calls |
| Audit row that must survive rollback | `REQUIRES_NEW` only for the audit service | Reusing the outer transaction |
| Read-only report/API | `@Transactional(readOnly = true)` | Unnecessary locks and dirty checking |
| Failure should roll back | Unchecked exception or `rollbackFor` | Assuming checked exceptions roll back |
| Method calling its own `@Transactional` helper | Move to another bean or use `TransactionTemplate` | Expecting the proxy to intercept self-calls |

## 7. Production checklist

- [ ] Transaction boundaries live on service methods; no remote I/O inside a transaction.
- [ ] Rollback rules are explicit for checked exceptions.
- [ ] Concurrent-write invariants use `@Version` with bounded retries or pessimistic locks with consistent ordering.
- [ ] Database constraints back up application checks.
- [ ] Lock timeouts, deadlock metrics, and optimistic-conflict rates are monitored.
- [ ] Contention tests use latches/threads and assert final state, not just exception types.

## 8. Pitfalls

1. **Self-invocation:** calling `this.transactionalMethod()` skips the proxy; use a separate bean or `TransactionTemplate` [Using @Transactional](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html).
2. **Checked exceptions commit:** default rollback covers unchecked exceptions only; add `rollbackFor` if checked failures must roll back [Rolling Back](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html).
3. **Long transactions:** holding a transaction during HTTP calls or slow loops exhausts the connection pool and blocks other writers.
4. **Blind retries:** retrying optimistic failures without idempotency can duplicate side effects; cap attempts and add jitter.
5. **Inconsistent lock order:** two transactions locking rows in opposite order can deadlock; sort IDs before locking.
6. **Assuming H2 proves PostgreSQL:** isolation, lock wait behavior, and timeout errors differ by database; test critical paths on the target engine.

## 9. Verified example

`code/java-jpa-hibernate/` (Java 27, Spring Boot 4.2.1, Hibernate ORM 7.4.18.Final, Gradle 9.9.4) contains `TransactionAndLockingTest` as a full `@SpringBootTest` against embedded H2:

- `dirtyCheckingFlushesUpdateOnCommit`: changing a managed `Book` title commits without an explicit `save`, version becomes `1`.
- `uncheckedExceptionRollsBackTransaction`: `BookstoreService.createThenFailUnchecked` throws `IllegalStateException`; the saved author is absent.
- `checkedExceptionCommitsUnlessRollbackRuleIsSet`: `createThenFailChecked` throws `IOException`; default rollback rules commit the flushed author.
- `staleVersionFailsOptimisticLock`: two detached copies loaded at version `0`; the first update succeeds, the second fails with `OptimisticLockingFailureException` and the database keeps the first title.
- `pessimisticWriteLockSerializesUpdateInsideTransaction`: `renameWithPessimisticLock` uses `@Lock(LockModeType.PESSIMISTIC_WRITE)` and updates the row.
- `readOnlyTransactionalServiceReturnsDtoProjection`: read-only service returns a DTO projection.

Run:

```bash
cd code/java-jpa-hibernate
./gradlew --no-daemon test build
```

The module passes 24 tests. The lab uses H2 for portable JPA semantics; add Testcontainers PostgreSQL tests for database-specific isolation, lock wait, and deadlock behavior.

## 10. Self-check

1. Why does self-invocation skip `@Transactional`, and what are the fixes?
2. Which exceptions roll back by default, and how do you change the rule?
3. How does `@Version` detect a lost update, and what should the service do on conflict?
4. When is `PESSIMISTIC_WRITE` preferable to optimistic locking?
5. Why should a transaction never wait on an external HTTP call?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Framework 7.1: Using `@Transactional`](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html) | official | Proxy mode, self-invocation, annotation settings | 2026-12-23 |
| 2 | [Spring Framework 7.1: Rolling Back a Declarative Transaction](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html) | official | Checked exceptions, `rollbackFor`/`noRollbackFor` | 2026-12-23 |
| 3 | [Spring Framework 7.1: Transaction Propagation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html) | official | `REQUIRED` semantics, participating transaction scope | 2026-12-23 |
| 4 | [Hibernate ORM 7.4 User Guide: Locking](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html) | official | Optimistic/pessimistic locking, `Version`, `PESSIMISTIC_WRITE` | 2026-12-23 |
| 5 | `sources/excerpts/03-transactions-and-locking.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1.
- 2026-12-23: authored and verified with packet, runnable lab, and verification record.
