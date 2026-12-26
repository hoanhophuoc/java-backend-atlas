---
id: packet.10.consistency-models-and-consensus
chapter: 10.consistency-models-and-consensus
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1", spring-data-jpa: "4.2.1", postgresql: "19.0" }
status: complete
---

# Research Packet: Consistency Models and Consensus

## Official excerpts (accessed 2026-12-23)

- Jepsen: Consistency Models — https://jepsen.io/consistency
  - A consistency model is a safety property that declares what a system can do; formally it defines the set of histories a system can legally execute.
  - Serializability guarantees that every legal history is equivalent to a totally ordered execution; consistency models can be defined in terms of allowed phenomena and dependencies such as write-read dependencies.
- The Raft Consensus Algorithm — https://raft.github.io/
  - Raft is a consensus algorithm designed to be understandable; it provides leader election, log replication, and safety, with the paper and implementations linked from the site.
- etcd Documentation — https://etcd.io/docs/
  - The etcd documentation covers cluster setup, leader election, leases, locks, watches, and etcd API guarantees.
- PostgreSQL 19: Transaction Isolation — https://www.postgresql.org/docs/19/transaction-iso.html
  - The SQL standard defines four isolation levels; Serializable is the strictest and guarantees that concurrent Serializable transactions produce the same effect as some serial execution.
  - Read Committed is PostgreSQL's default; each statement sees a snapshot taken at the start of that statement. Repeatable Read sees a snapshot taken at the first non-transaction-control statement and may abort with a serialization failure when a concurrent transaction conflicts.
  - Applications using Repeatable Read or Serializable must be prepared to retry transactions after serialization failures. PostgreSQL implements true serializability with predicate locking (serializable snapshot isolation); such locks do not block writers, and conflicting transactions abort instead of waiting.
- PostgreSQL 19: INSERT — https://www.postgresql.org/docs/19/sql-insert.html
  - `INSERT ... ON CONFLICT [conflict_target] DO NOTHING | DO UPDATE SET ...` handles uniqueness conflicts in one statement; `RETURNING` returns rows produced by the insert or update.
- Spring Data JPA: Locking — https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html
  - Query methods can declare lock metadata with `@Lock(LockModeType.READ)`; Spring Data JPA applies the lock mode to the generated query. Locking can also be declared for CRUD methods by redeclaring them in the repository interface.
- Microservices.io: Pattern: Saga — https://microservices.io/patterns/data/saga.html
  - A saga is a sequence of local transactions; each local transaction updates one service and publishes an event or message, and when a business step fails, compensating transactions undo prior completed steps.
- Microservices.io: Pattern: Transactional Outbox — https://microservices.io/patterns/data/transactional-outbox.html
  - The service writes business state and an outbox event in the same database transaction; a relay/CDC process publishes the event later. The relay may publish and fail before recording success, so duplicates remain possible.
- Microservices.io: Pattern: Idempotent Consumer — https://microservices.io/patterns/communication-style/idempotent-consumer.html
  - A consumer records processed message IDs and discards duplicates; repeated processing must have the same effect as one processing.

## Books (in-scope locators)

- *Designing Data-Intensive Applications* 2e: replication, quorums, linearizability, two-phase commit, consensus, and logical clocks.
- *Understanding Distributed Systems* 2e: consistency models, replication protocols, consensus, and transactions across services.
- *Microservices Patterns*: sagas, transactional outbox, and event-driven consistency.

## Lab evidence (`code/java-distributed-systems/`, 2026-12-23)

- `consistency.QuorumTest` (2 tests): majority quorum of five nodes is three; read and write quorums intersect when their sum exceeds the node count; failure tolerance and validation.
- `consistency.SagaTest` (3 tests): successful steps run in order; a failed step compensates completed steps in reverse order; a failed compensation does not stop later compensations and is attached as a suppressed failure.
- `consistency.ConsistencyIntegrationTest` (5 tests, PostgreSQL 19.0 via Testcontainers): two concurrent transactions read the same `@Version` account row and one fails with `OptimisticLockingFailureException`; order and outbox row commit together; the relay publishes once and marks `publishedAt`; a failed publish remains pending for retry; an invalid order writes neither row.
- `PostgreSQL 19.0` is provided by the `postgres:19.0-alpine` Testcontainers image; Spring Boot 4.2.1 uses Spring Data JPA 4.2.1 and Hibernate ORM for the entities.
