---
id: packet.03.transactions-and-locking
chapter: 03.transactions-and-locking
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", hibernate_orm: "7.4.18.Final", spring_framework: "7.1.1" }
status: complete
---

# Research Packet: Transactions, Isolation Levels, and Locking

## Official excerpts (accessed 2026-12-23)

- Spring Framework 7.1 reference, Using `@Transactional` — https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html
  - In proxy mode (default), only external calls through the proxy are intercepted; self-invocation does not start a transaction even when the called method has `@Transactional`.
- Spring Framework 7.1 reference, Rolling Back a Declarative Transaction — https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html
  - Checked exceptions thrown from a transactional method do not roll back by default; configure rollback rules with `rollbackFor` / `noRollbackFor`.
- Spring Framework 7.1 reference, Transaction Propagation — https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html
  - `PROPAGATION_REQUIRED` participates in an existing transaction or starts a new one; a participating transaction joins outer scope characteristics, including isolation, timeout, and read-only flag.
- Hibernate ORM 7.4 User Guide, Locking — https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html
  - Optimistic locking checks that no other transaction modified the data before commit; pessimistic locking locks data after read until the application finishes.
  - `@Version` is the default optimistic lock type; `PESSIMISTIC_WRITE` locks the entity with an explicit lock such as `SELECT ... FOR UPDATE`.
  - Hibernate always uses the database locking mechanism, never in-memory locking.

## Lab evidence (2026-12-23)

- `TransactionAndLockingTest` (Spring Boot context, H2): dirty-checking commit, unchecked rollback, checked-exception commit by default, stale-version optimistic failure, pessimistic-write update, read-only DTO transaction.
- `BookstoreService` uses `@Transactional`, `@Transactional(readOnly = true)`, and `@Lock(LockModeType.PESSIMISTIC_WRITE)` in `BookRepository`.

## Open questions

- None blocking. PostgreSQL-specific isolation/deadlock behavior is described with official semantics; the lab uses H2 for portable JPA behavior.
