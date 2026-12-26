---
id: 10.consistency-models-and-consensus
title: Consistency Models and Consensus
part: 10-distributed-systems
chapter: 2
level: staff
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-data-jpa: "4.2.1"
  postgresql: "19.0"
sources:
  - id: jepsen-consistency
    type: official
    locator: "Jepsen: Consistency Models"
    url: "https://jepsen.io/consistency"
  - id: raft-consensus
    type: official
    locator: "The Raft Consensus Algorithm"
    url: "https://raft.github.io/"
  - id: etcd-documentation
    type: official
    locator: "etcd Documentation"
    url: "https://etcd.io/docs/"
  - id: postgresql-19-transaction-isolation
    type: official
    locator: "PostgreSQL 19: Transaction Isolation"
    url: "https://www.postgresql.org/docs/19/transaction-iso.html"
  - id: postgresql-19-sql-insert
    type: official
    locator: "PostgreSQL 19: INSERT"
    url: "https://www.postgresql.org/docs/19/sql-insert.html"
  - id: spring-data-jpa-locking
    type: official
    locator: "Spring Data JPA: Locking"
    url: "https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html"
  - id: microservices-io-saga
    type: official
    locator: "microservices.io: Pattern: Saga"
    url: "https://microservices.io/patterns/data/saga.html"
  - id: microservices-io-transactional-outbox
    type: official
    locator: "microservices.io: Pattern: Transactional Outbox"
    url: "https://microservices.io/patterns/data/transactional-outbox.html"
  - id: microservices-io-idempotent-consumer
    type: official
    locator: "microservices.io: Pattern: Idempotent Consumer"
    url: "https://microservices.io/patterns/communication-style/idempotent-consumer.html"
  - id: packet-10-consistency-models-and-consensus
    type: internal
    locator: "sources/excerpts/10-consistency-models-and-consensus.md"
prerequisites:
  - 10.failure-modes-and-partial-failure
related:
  - 10.idempotency-and-delivery-guarantees
  - 04.postgresql-19-essentials
tags:
  - distributed-systems
  - consistency
  - consensus
  - quorum
  - postgresql
  - outbox
---

# Consistency Models and Consensus

> **TL;DR.** A consistency model is a safety property: it defines which histories a system may legally produce [Jepsen: Consistency Models](https://jepsen.io/consistency). Replication buys availability and scale, but the application must choose what it requires: read-your-writes, snapshot isolation, serializable transactions, or eventual convergence. Quorums make reads and writes intersect when `R + W > N`; consensus algorithms such as Raft order replicated logs through leader election and log replication [Raft](https://raft.github.io/). Across services, local transactions plus sagas, transactional outbox, and idempotent consumers replace a distributed transaction. The lab verifies quorum math, saga compensation order, PostgreSQL 19 optimistic locking, and atomic order-plus-outbox commits with a retrying relay.

## 1. Why it matters / mental model

Consistency is a product and correctness decision, not a database setting to copy from a benchmark. A system that shows a user their own write must route or wait for replication; a system that transfers money must avoid lost updates; a system that publishes an order event must not commit the order without the event. Jepsen defines a consistency model as a safety property that declares what a system can do; formally it is the set of histories a system may legally execute [Jepsen: Consistency Models](https://jepsen.io/consistency).

Mental model:

```text
single database transaction        distributed workflow
  BEGIN                              local transaction A commits
    update account + outbox          outbox row written in same transaction
  COMMIT                             relay publishes event
                                   consumer inbox deduplicates message
  atomic, local                    each step atomic; whole saga not atomic

quorum replication (N=5):
  write W=3, read R=3  -> R + W = 6 > 5 -> at least one node is in both sets
  W=2, R=3             -> 5 > 5 is false -> a read may miss the write
```

Learning outcomes:

- define safety and liveness in terms of histories and consistency models;
- compute majority, read, and write quorums and check intersection;
- choose transaction isolation in PostgreSQL 19 and handle serialization failures;
- detect lost updates with JPA `@Version` optimistic locking and `@Lock` queries;
- compare two-phase commit with sagas that compensate completed local transactions;
- implement transactional outbox and idempotent consumer boundaries;
- explain leader election and log replication in consensus systems such as Raft.

## 2. How it works (deep dive)

**Consistency as a safety property.** A consistency model specifies which histories are legal; serializability requires every legal history to be equivalent to a totally ordered execution [Jepsen: Consistency Models](https://jepsen.io/consistency). Weaker models allow more histories, which can improve availability and latency at the cost of application-visible anomalies. The practical question is not "which model is best" but "which anomalies can this feature tolerate?" An account balance transfer cannot tolerate lost updates; a product recommendation list can often serve slightly stale data.

**Quorums.** With `N` replicas, a majority quorum is `floor(N/2) + 1`. When `R + W > N`, every read quorum intersects every write quorum, so a read that contacts enough replicas can observe the latest acknowledged write if the system resolves conflicts by version or log position. Majority quorums also tolerate `floor((N-1)/2)` failures. Quorum intersection is necessary but not sufficient for a specific consistency guarantee: conflict resolution, session guarantees, and failure handling still matter.

**Replication and consensus.** Consensus lets a cluster agree on an ordered log despite crashes and message loss. Raft is a consensus algorithm with leader election, log replication, and safety properties; the Raft site links the paper and implementations [Raft Consensus Algorithm](https://raft.github.io/). A leader accepts entries, replicates them to followers, and commits after a quorum stores them; leader election replaces a failed leader. etcd documents cluster operation, leader election, leases, locks, watches, and API guarantees for a distributed key-value store [etcd Documentation](https://etcd.io/docs/). In application design, consensus is usually consumed through systems such as etcd, ZooKeeper, or a database's replication layer rather than implemented in business code.

**PostgreSQL 19 isolation.** The SQL standard defines four isolation levels; Serializable is the strictest and guarantees that concurrent Serializable transactions have the same effect as some serial execution [PostgreSQL 19: Transaction Isolation](https://www.postgresql.org/docs/19/transaction-iso.html). PostgreSQL's Read Committed level sees a snapshot at the start of each statement. Repeatable Read sees a snapshot taken at the first non-transaction-control statement and may abort with a serialization failure when a concurrent transaction conflicts. Applications using Repeatable Read or Serializable must be prepared to retry transactions after serialization failures. PostgreSQL implements true serializability with predicate locking (serializable snapshot isolation); such locks do not block writers, and conflicting transactions abort instead of waiting.

**Optimistic locking.** In a single database, a `@Version` column detects concurrent modification: two transactions that read version `0` both attempt to update `WHERE id = ? AND version = 0`; one succeeds and increments the version, the other affects zero rows and fails with an optimistic locking exception. Spring Data JPA applies query lock metadata declared with `@Lock(LockModeType.READ)` and supports declaring locking for CRUD methods by redeclaring them in the repository [Spring Data JPA: Locking](https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html). Optimistic locking is a good fit when conflicts are rare and callers can retry; pessimistic locking is a better fit when retrying is expensive and contention is localized.

**PostgreSQL upserts and idempotent writes.** `INSERT ... ON CONFLICT DO NOTHING` or `DO UPDATE SET ...` handles uniqueness conflicts in one statement; `RETURNING` returns the inserted or updated row [PostgreSQL 19: INSERT](https://www.postgresql.org/docs/19/sql-insert.html). This supports deduplication tables, inbox tables, and counters that are safe under concurrent writers.

**Sagas across services.** A distributed transaction across services is usually replaced by a saga: a sequence of local transactions, each updating one service and publishing an event or message; when a business step fails, compensating transactions undo prior completed steps [microservices.io: Saga](https://microservices.io/patterns/data/saga.html). Compensations must be idempotent because a coordinator can retry them. A saga trades atomicity for availability and requires explicit business states such as `PENDING`, `COMPLETED`, and `COMPENSATED`.

**Transactional outbox and idempotent consumer.** A service writes business state and an outbox event in the same local database transaction; a relay or CDC process publishes the event later [microservices.io: Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html). The relay may publish and fail before recording success, so duplicates remain possible. Consumers handle this with an idempotent consumer: record processed message IDs and discard duplicates so repeated delivery has the same effect as one delivery [microservices.io: Idempotent Consumer](https://microservices.io/patterns/communication-style/idempotent-consumer.html). Together these patterns give at-least-once delivery with effectively-once business effects.

**Two-phase commit versus saga/outbox.** Two-phase commit coordinates participants to commit or abort atomically, but requires participating resource managers and locks resources across the prepare phase. Sagas and outbox avoid a global lock by committing local transactions and making progress observable; the cost is intermediate states, compensations, and duplicate delivery handling. Use sagas when business steps span services and can be compensated; use a single database transaction when all data lives in one database.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / PostgreSQL 19.0)

The lab's consistency package combines pure logic with PostgreSQL integration:

```text
bible.distributed.consistency
  Quorum.java                  majority, read/write quorum, intersection
  SagaCoordinator.java         forward steps and reverse compensations
  AccountEntity / AccountRepository      @Version optimistic locking
  OrderEntity / OrderRepository          local business row
  OrderPlacementService.java             order + outbox in one transaction
  OutboxEventEntity / OutboxEventRepository
  OutboxRelay.java             one transaction per unpublished row
```

Quorum arithmetic is explicit and testable:

```java
public record Quorum(int nodes) {
    public int majority() {
        return nodes / 2 + 1;
    }

    public boolean readWriteIntersect(int readQuorum, int writeQuorum) {
        return readQuorum + writeQuorum > nodes;
    }

    public boolean toleratesFailures(int failures) {
        return failures >= 0 && nodes - failures >= majority();
    }
}
```

The saga coordinator runs steps in order and compensates completed steps in reverse order when a step throws:

```java
for (SagaStep step : steps) {
    step.action().run();
    executedNames.add(step.name());
    executedSteps.add(step);
}
// on failure:
for (int i = executedSteps.size() - 1; i >= 0; i--) {
    SagaStep step = executedSteps.get(i);
    try {
        step.compensation().run();
        compensated.add(step.name());
    } catch (RuntimeException compensationFailure) {
        failure.addSuppressed(compensationFailure);
    }
}
```

The order placement service uses one `@Transactional` method for the order row and the outbox event:

```java
@Transactional
public OrderEntity place(String isbn, int quantity) {
    if (quantity <= 0) {
        throw new IllegalArgumentException("quantity must be positive");
    }
    OrderEntity order = orders.saveAndFlush(new OrderEntity(isbn, quantity));
    String payload = "order:" + order.getId() + ":" + isbn + ":" + quantity;
    outbox.save(new OutboxEventEntity(
            String.valueOf(order.getId()), "OrderPlaced", payload, clock.instant()));
    return order;
}
```

The relay processes unpublished rows one at a time, each in its own transaction, and marks `publishedAt` only after the publisher returns:

```java
for (OutboxEventEntity candidate : pending) {
    try {
        Boolean rowPublished = transactions.execute(status -> {
            OutboxEventEntity event = outbox.findById(candidate.getId()).orElseThrow();
            publisher.publish(event);
            event.markPublished(clock.instant());
            outbox.save(event);
            return true;
        });
        if (Boolean.TRUE.equals(rowPublished)) {
            published++;
        }
    } catch (RuntimeException ex) {
        failed++;
    }
}
```

Account rows use `@Version` so concurrent updates cannot silently overwrite each other:

```java
@Entity
@Table(name = "accounts")
public class AccountEntity {
    @Id
    private Long id;

    @Version
    private long version;

    private String owner;
    private long balance;
    // debit/credit methods enforce invariants
}
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / pattern | What it provides |
|---|---|---|
| Serializable transactions | PostgreSQL 19 `SERIALIZABLE` isolation | Same effect as some serial execution; retry on serialization failure [PostgreSQL 19: Transaction Isolation](https://www.postgresql.org/docs/19/transaction-iso.html) |
| Row conflict detection | JPA `@Version` + optimistic locking | Fails one concurrent writer instead of losing an update |
| Query locking | Spring Data JPA `@Lock(LockModeType.READ)` | Lock mode metadata on repository queries [Spring Data JPA: Locking](https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html) |
| Atomic upsert | PostgreSQL `INSERT ... ON CONFLICT DO NOTHING/DO UPDATE ... RETURNING` | One-statement conflict handling [PostgreSQL 19: INSERT](https://www.postgresql.org/docs/19/sql-insert.html) |
| Local transaction boundary | Spring `@Transactional` + `saveAndFlush` | Order and outbox commit or roll back together |
| Retrying relay | `TransactionTemplate` per outbox row | Failed publish leaves only that row pending |
| Consensus systems | Raft leader election and log replication | Ordered replicated state through a quorum [Raft](https://raft.github.io/) |

## 5. Alternatives and trade-offs

- **Strong consistency vs eventual consistency:** strong consistency simplifies application reasoning and prevents stale reads, but latency and availability suffer under partitions. Eventual consistency keeps traffic flowing but requires conflict resolution, idempotency, and user-visible reconciliation.
- **Two-phase commit vs saga:** two-phase commit gives atomic visibility across resource managers at the cost of locks and coordinator availability. A saga commits local steps and compensates failures; it is more available but exposes intermediate states and requires idempotent compensations [microservices.io: Saga](https://microservices.io/patterns/data/saga.html).
- **Optimistic vs pessimistic locking:** optimistic locking avoids blocking and scales for low-contention reads, but conflicts surface as exceptions and must be retried. Pessimistic locking avoids retries but holds locks and reduces throughput under contention.
- **Read Committed vs Serializable:** Read Committed is the default and avoids serialization retries for many workloads; Serializable prevents write skew and other anomalies but requires retry handling and can abort more transactions [PostgreSQL 19: Transaction Isolation](https://www.postgresql.org/docs/19/transaction-iso.html).
- **Outbox polling vs CDC:** polling a table is simple and works with any database, at the cost of polling latency and query load. Change data capture streams the database log with lower latency, but adds a connector and operational surface. Both can publish duplicates, so consumers still need an inbox [microservices.io: Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html).
- **Database-managed idempotency vs application dedupe:** a unique constraint on a deduplication table is simple and robust under concurrency; an application-side check before insert races unless backed by a constraint or lock. Use the database constraint as the arbiter.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| All data in one service/database | Single local transaction | Splitting into a saga for no reason |
| Read must see own writes | Route to primary or track a version/token | Reading a random replica immediately |
| Concurrent balance update | `@Version` optimistic lock or explicit row lock | Read-modify-write without concurrency control |
| Write skew or multi-row invariant | Serializable transaction + retry | Assuming Read Committed prevents skew |
| Multi-service business workflow | Saga with idempotent compensations | Global two-phase commit across HTTP services |
| Publish event after DB change | Transactional outbox + relay | Publishing before commit |
| Duplicate message delivery | Idempotent consumer/inbox table | Assuming exactly-once delivery |
| Unique insert race | Unique constraint + `ON CONFLICT` or catch violation | Check-then-insert without constraint |

## 7. Production checklist

- [ ] Each feature states its required consistency model and tolerated anomalies.
- [ ] Replication and quorum settings match the required read/write guarantees.
- [ ] Serializable transactions have a retry policy for serialization failures.
- [ ] Optimistic-lock conflicts are caught and mapped to a retry or conflict response.
- [ ] Every outbox row commits in the same transaction as its business change.
- [ ] Relay publishing is idempotent and leaves failed rows pending for retry.
- [ ] Consumers deduplicate with a unique inbox key and handle concurrent duplicates.
- [ ] Saga steps have idempotent compensations and observable states.
- [ ] Consensus-backed systems have quorum health monitoring and backup/restore drills.
- [ ] Tests inject concurrent readers/writers and publish failures, not only happy paths.

## 8. Pitfalls

1. **Check-then-act across replicas:** reading from a replica and writing to the primary without a version token can overwrite newer data. Route reads or use version checks.
2. **Ignoring serialization failures:** Serializable and Repeatable Read can abort transactions; code must retry them instead of returning a 500 [PostgreSQL 19: Transaction Isolation](https://www.postgresql.org/docs/19/transaction-iso.html).
3. **Lost updates without `@Version`:** two transactions read the same row and both save; the last writer wins silently.
4. **Publishing before commit:** an event can escape while the database transaction rolls back; write the outbox row in the same transaction [microservices.io: Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html).
5. **Assuming the relay publishes once:** a relay can publish and crash before marking the row; consumers must deduplicate [microservices.io: Idempotent Consumer](https://microservices.io/patterns/communication-style/idempotent-consumer.html).
6. **Non-idempotent compensations:** retrying a refund or cancellation twice can double-apply; compensation actions need their own idempotency keys.
7. **Quorum math without conflict resolution:** `R + W > N` guarantees intersection, but concurrent writes still need version ordering or a consensus log.
8. **Using consensus for non-critical data:** consensus adds latency and operational cost; use it for leader election and metadata, not every product row.

## 9. Verified example

Path: `code/java-distributed-systems/` — run `./gradlew --no-daemon test build`.

- `QuorumTest` (2 tests): five nodes give majority three; `readWriteIntersect(3, 3)` is true and `readWriteIntersect(2, 3)` is false; two failures are tolerated, three are not; zero nodes are rejected.
- `SagaTest` (3 tests): successful steps execute in order; failure compensates completed steps in reverse order; a failed compensation does not stop the remaining compensations and is attached as a suppressed failure.
- `ConsistencyIntegrationTest` (5 tests, PostgreSQL 19.0 via Testcontainers): two concurrent transactions read the same account row and exactly one fails with `OptimisticLockingFailureException`, leaving version 1 and the winner's owner; order and outbox commit in one transaction; relay publishes once and marks `publishedAt`; a failing publisher leaves the row pending and a retry delivers it; invalid quantity writes neither order nor outbox row.
- The lab follows the packet's book locators for DDIA 2e, *Understanding Distributed Systems* 2e, and *Microservices Patterns*.

## 10. Self-check

1. What does a consistency model define, and what does serializability require?
2. Why must `R + W > N` hold for intersecting quorums? What else is needed for a read to observe the latest write?
3. What is the difference between Read Committed and Repeatable Read in PostgreSQL?
4. How does `@Version` detect a lost update?
5. Why is an outbox row written in the same transaction as the business change?
6. How does a saga compensate a failed step, and why must compensations be idempotent?
7. What do leader election and log replication provide in Raft?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Jepsen: Consistency Models](https://jepsen.io/consistency) | official | Safety property, histories, serializability | 2026-12-23 |
| 2 | [The Raft Consensus Algorithm](https://raft.github.io/) | official | Leader election, log replication, safety | 2026-12-23 |
| 3 | [etcd Documentation](https://etcd.io/docs/) | official | Cluster operations, leases, locks, API guarantees | 2026-12-23 |
| 4 | [PostgreSQL 19: Transaction Isolation](https://www.postgresql.org/docs/19/transaction-iso.html) | official | Read Committed, Repeatable Read, Serializable, retries | 2026-12-23 |
| 5 | [PostgreSQL 19: INSERT](https://www.postgresql.org/docs/19/sql-insert.html) | official | `ON CONFLICT` and `RETURNING` | 2026-12-23 |
| 6 | [Spring Data JPA: Locking](https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html) | official | `@Lock(LockModeType.READ)` | 2026-12-23 |
| 7 | [microservices.io: Pattern: Saga](https://microservices.io/patterns/data/saga.html) | official | Local transactions and compensating transactions | 2026-12-23 |
| 8 | [microservices.io: Pattern: Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html) | official | Atomic state + event write and relay duplicates | 2026-12-23 |
| 9 | [microservices.io: Pattern: Idempotent Consumer](https://microservices.io/patterns/communication-style/idempotent-consumer.html) | official | Message ID deduplication | 2026-12-23 |
| 10 | `sources/excerpts/10-consistency-models-and-consensus.md` | internal | Packet excerpts, book locators, lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-distributed-systems/`), and verification record.
