---
id: 04.postgresql-mvcc-and-vacuum
title: Transactions, MVCC, and Vacuum
part: 04-data-stores
chapter: 3
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  postgresql: "19.0"
  java: "27"
  spring-boot: "4.2.1"
  gradle: "9.9.4"
sources:
  - id: postgresql-19-routine-vacuuming
    type: official
    locator: "PostgreSQL 19 Documentation: Routine Vacuuming"
    url: "https://www.postgresql.org/docs/19/routine-vacuuming.html"
  - id: postgresql-19-vacuum
    type: official
    locator: "PostgreSQL 19 Documentation: VACUUM"
    url: "https://www.postgresql.org/docs/19/sql-vacuum.html"
  - id: postgresql-19-mvcc
    type: official
    locator: "PostgreSQL 19 Documentation: Concurrency Control"
    url: "https://www.postgresql.org/docs/19/mvcc.html"
  - id: postgresql-19-release-notes
    type: official
    locator: "PostgreSQL 19.0 Release Notes (parallel autovacuum, prioritization)"
    url: "https://www.postgresql.org/docs/release/19.0"
  - id: packet-04-postgresql-mvcc-and-vacuum
    type: internal
    locator: "sources/excerpts/04-postgresql-mvcc-and-vacuum.md"
prerequisites:
  - 04.postgresql-19-essentials
  - 04.postgresql-indexing-and-explain
related:
  - 03.transactions-and-locking
tags:
  - postgresql
  - transactions
---

# Transactions, MVCC, and Vacuum

> **TL;DR.** PostgreSQL uses multi-version concurrency control: updates and deletes leave old row versions for snapshots to read. Correctness depends on the isolation level and retry policy; health depends on vacuum. Standard `VACUUM` removes dead tuples and makes space reusable without returning it to the OS; long transactions and snapshots hold back cleanup. Keep transactions short, tune autovacuum, monitor dead tuples and wraparound, and retry serialization failures (`SQLSTATE 40001`) for the whole transaction.

## 1. Why it matters / mental model

A relational database must let concurrent readers see a stable view while writers change rows. PostgreSQL implements MVCC: `UPDATE`/`DELETE` mark old tuple versions and create new ones; snapshots decide visibility; `VACUUM` removes versions no snapshot can see [Routine Vacuuming](https://www.postgresql.org/docs/19/routine-vacuuming.html). The model:

```text
transaction -> snapshot -> visible tuple versions
VACUUM -> removes dead tuple versions, updates visibility map, freezes old XIDs
autovacuum -> runs VACUUM/ANALYZE based on change thresholds and wraparound age
```

## 2. How it works (deep dive)

**Isolation and snapshots:** `READ COMMITTED` takes a snapshot per statement, so a later statement can see a concurrent commit. `REPEATABLE READ` and `SERIALIZABLE` keep a transaction snapshot; `SERIALIZABLE` also detects serialization anomalies and aborts a transaction with SQLSTATE `40001` [Concurrency Control](https://www.postgresql.org/docs/19/mvcc.html). Retry the entire transaction after `40001`, not just one statement; a failed transaction is aborted until rollback.

**Dead tuples and bloat:** updates and deletes accumulate dead versions. Standard `VACUUM` removes them and marks pages reusable; it normally does not shrink the file or return disk to the OS except for trailing pages. `VACUUM FULL`, `CLUSTER`, and PostgreSQL 19 `REPACK` rewrite tables and can reclaim more space, but cost time and extra disk [Routine Vacuuming](https://www.postgresql.org/docs/19/routine-vacuuming.html). Frequent updates to indexed columns also create index cleanup work.

**What blocks vacuum:** open transactions and snapshots can still need old versions, so `VACUUM` cannot remove tuples visible to them. Long-running transactions, idle-in-transaction sessions, and replication/replica snapshots hold back the cleanup horizon. Keep transactions short; set `idle_in_transaction_session_timeout` and `statement_timeout` appropriately.

**Autovacuum:** autovacuum runs `VACUUM` and `ANALYZE` based on inserted/updated/deleted tuple counts and wraparound age [Routine Vacuuming](https://www.postgresql.org/docs/19/routine-vacuuming.html). Vacuum threshold is `min(vacuum_max_threshold, vacuum_base_threshold + vacuum_scale_factor * reltuples)`. Autovacuum never issues `VACUUM FULL`. PostgreSQL 19 adds parallel index vacuuming (`autovacuum_max_parallel_workers`) and a scoring system to prioritize tables; `pg_stat_autovacuum_scores` exposes scores [PostgreSQL 19 Release Notes](https://www.postgresql.org/docs/release/19.0).

**Wraparound:** transaction IDs are finite; old IDs must be frozen. Exceeding `autovacuum_freeze_max_age` forces a wraparound-prevention vacuum even when autovacuum is disabled; `vacuum_freeze_table_age` controls when vacuum performs an aggressive scan. Ignoring warnings can eventually stop normal transaction processing [Routine Vacuuming](https://www.postgresql.org/docs/19/routine-vacuuming.html).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / PostgreSQL 19.0)

Keep transaction scopes in services and short. For retryable transactions, retry on SQLSTATE `40001` around the whole unit of work:

```java
try (Connection connection = dataSource.getConnection()) {
    connection.setAutoCommit(false);
    connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
    // read, compute, write inside this transaction
    connection.commit();
} catch (SQLException e) {
    if ("40001".equals(e.getSQLState())) {
        // retry the whole transaction in a bounded loop
    } else {
        throw e;
    }
}
```

Do not catch and retry inside an aborted transaction. For queries that only read, use a read-only transaction or a replica when staleness is acceptable. For write-heavy churn tables, tune per-table autovacuum thresholds and batch updates/deletes so one transaction does not create a huge backlog.

Monitoring queries to keep available:

```sql
-- dead tuples and autovacuum activity per table
select relname, n_live_tup, n_dead_tup, last_autovacuum
from pg_stat_user_tables
order by n_dead_tup desc;

-- transaction ID age relative to wraparound
select datname, age(datfrozenxid) as xid_age
from pg_database
order by xid_age desc;
```

## 4. Latest capabilities in the pinned version (current APIs only)

- PostgreSQL 19.0 parallel autovacuum of table indexes with `autovacuum_max_parallel_workers`, autovacuum prioritization scoring, and `pg_stat_autovacuum_scores` [Release Notes](https://www.postgresql.org/docs/release/19.0).
- `REPACK` and `REPACK (CONCURRENTLY)` as table reorganization options alongside `VACUUM FULL` and `CLUSTER` [Release Notes](https://www.postgresql.org/docs/release/19.0).
- `VACUUM` options including `(ANALYZE, VERBOSE, FREEZE, PARALLEL, SKIP_LOCKED, BUFFER_USAGE_LIMIT)` [VACUUM](https://www.postgresql.org/docs/19/sql-vacuum.html).
- PostgreSQL 19 progress views report vacuum initiator/mode and analyze initiator [Release Notes](https://www.postgresql.org/docs/release/19.0).

## 5. Alternatives and trade-offs

- **Standard `VACUUM` vs `VACUUM FULL`/`REPACK`:** standard vacuum is online and incremental; full rewrite/repack returns space but takes time and extra disk. Fix update patterns and autovacuum before relying on routine rewrites.
- **More aggressive autovacuum vs write overhead:** more frequent vacuum limits bloat but consumes I/O/CPU; tune per table.
- **Short transactions vs fewer round trips:** batching reduces round trips; a single huge transaction increases locks, dead tuples, and retry cost. Batch with commit boundaries.
- **Higher isolation vs retries:** `SERIALIZABLE` prevents anomalies but creates serialization failures; design bounded retries for the whole transaction.
- **Replica reads vs primary reads:** replicas offload reporting but introduce lag; keep transaction ID and snapshot impact in mind.

## 6. Decision guide

| Situation | Prefer | Avoid |
|---|---|---|
| High update/delete churn table | Per-table autovacuum tuning + dashboards | Ignoring bloat until disk is full |
| Long reporting query | Timeouts + read replica when safe | Holding a primary transaction open for hours |
| SQLSTATE `40001` | Retry the whole transaction a bounded number of times | Retrying a single statement inside an aborted transaction |
| Heavy bloat emergency | Maintenance window with `VACUUM FULL`, `CLUSTER`, or `REPACK` | Running `VACUUM FULL` routinely in peak hours |
| Idle sessions | Set `idle_in_transaction_session_timeout` | Letting idle transactions block vacuum |
| Replication/replica slots | Monitor lag/retention | Letting WAL/old versions accumulate |

## 7. Production checklist

- [ ] Autovacuum is enabled and monitored; high-churn tables use tuned thresholds.
- [ ] Long-running and idle-in-transaction sessions are alerted and timed out.
- [ ] Dead tuple counts, table size, and transaction ID age are monitored with runbooks.
- [ ] Serialization failures have bounded whole-transaction retries.
- [ ] Maintenance windows are planned for rewrites/index rebuilds.

## 8. Pitfalls

1. **Idle in transaction:** an open transaction holds back vacuum; set a timeout and fix connection leaks.
2. **Retrying inside an aborted transaction:** PostgreSQL rejects statements until rollback; retry the full transaction.
3. **Frequent `VACUUM FULL`:** rewrites tables and takes locks; address churn and autovacuum first.
4. **Ignoring wraparound warnings:** anti-wraparound vacuum is urgent; monitor `age(datfrozenxid)`.
5. **Assuming MVCC removes all locks:** writers still lock rows and DDL takes stronger locks; analyze lock waits.
6. **Large single updates:** one million-row update creates a huge dead-tuple backlog; batch it.

## 9. Verified example

`code/java-data-stores/` uses `postgres:19.0-alpine` via Testcontainers and the PostgreSQL JDBC driver on Java 27 / Spring Boot 4.2.1.

- `PostgresMvccTest` (3 tests):
  - `readCommittedSeesConcurrentCommitWhileRepeatableReadKeepsSnapshot`: with two JDBC connections, READ COMMITTED sees `200` after a concurrent commit; REPEATABLE READ stays on its snapshot `200` after a concurrent update to `300`.
  - `vacuumCannotRemoveDeadTuplesVisibleToAnOpenSnapshotUntilItCloses`: with autovacuum disabled, 100 dead tuples remain after `VACUUM` while a snapshot transaction is open; after that transaction commits, `VACUUM` leaves `0` dead tuples (`pg_stat_user_tables.n_dead_tup`).
  - `serializableConflictIsRetriedToCompletion`: two SERIALIZABLE transactions read one ledger row, conflict with SQLSTATE `40001`, retry, and finish with balance `2`.

Run:

```bash
cd code/java-data-stores
./gradlew --no-daemon test build
```

The module passes 21 tests.

## 10. Self-check

1. How do `READ COMMITTED` and `REPEATABLE READ` snapshots differ?
2. Why can a long transaction prevent `VACUUM` from removing dead tuples?
3. What does standard `VACUUM` reclaim, and what does it not return to the OS?
4. When should you retry SQLSTATE `40001`, and what must be retried?
5. How do you monitor transaction ID wraparound risk?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [PostgreSQL 19: Routine Vacuuming](https://www.postgresql.org/docs/19/routine-vacuuming.html) | official | Dead tuples, VACUUM, autovacuum thresholds, wraparound | 2026-12-23 |
| 2 | [PostgreSQL 19: VACUUM](https://www.postgresql.org/docs/19/sql-vacuum.html) | official | VACUUM options and behavior | 2026-12-23 |
| 3 | [PostgreSQL 19: Concurrency Control](https://www.postgresql.org/docs/19/mvcc.html) | official | MVCC and isolation | 2026-12-23 |
| 4 | [PostgreSQL 19.0 Release Notes](https://www.postgresql.org/docs/release/19.0) | official | Parallel autovacuum, prioritization | 2026-12-23 |
| 5 | `sources/excerpts/04-postgresql-mvcc-and-vacuum.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
