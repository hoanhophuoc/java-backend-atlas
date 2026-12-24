---
id: packet.04.postgresql-mvcc-and-vacuum
chapter: 04.postgresql-mvcc-and-vacuum
created: 2026-12-23
updated: 2026-12-23
versions: { postgresql: "19.0", java: "27", spring_boot: "4.2.1" }
status: complete
---

# Research Packet: Transactions, MVCC, and Vacuum

## Official excerpts (accessed 2026-12-23)

- PostgreSQL 19 docs, Routine Vacuuming — https://www.postgresql.org/docs/19/routine-vacuuming.html
  - Standard `VACUUM` removes dead row versions and marks space for reuse; it does not return space to the OS except trailing pages.
  - `VACUUM FULL`, `CLUSTER`, and `REPACK` rewrite the table; autovacuum never issues `VACUUM FULL`.
  - Autovacuum checks tables with many inserted/updated/deleted tuples; vacuum threshold formula uses base threshold + scale factor * reltuples, capped by max threshold.
  - Old transaction IDs must be frozen; exceeding `autovacuum_freeze_max_age` forces a wraparound-prevention vacuum, and `vacuum_freeze_table_age` controls when vacuum performs an aggressive scan.
  - PostgreSQL 19 adds parallel autovacuum of table indexes and autovacuum prioritization scoring.
- PostgreSQL 19 docs, VACUUM — https://www.postgresql.org/docs/19/sql-vacuum.html
  - Plain `VACUUM` reclaims dead tuple storage; `VACUUM ANALYZE` combines vacuum and analyze.
- PostgreSQL 19 docs, Concurrency Control — https://www.postgresql.org/docs/19/mvcc.html
  - Chapter covers transaction isolation and multi-version concurrency control.

## Lab evidence (`code/java-data-stores/`, 2026-12-23)

- `PostgresMvccTest`:
  - READ COMMITTED observer sees a concurrent committed update; REPEATABLE READ observer keeps its snapshot until commit.
  - With autovacuum disabled on a churn table, `VACUUM` cannot remove 100 dead tuples while an older snapshot transaction is open; after the blocker commits, `VACUUM` removes them (`n_dead_tup = 0`).
  - Two SERIALIZABLE transactions updating one row produce SQLState `40001` conflicts; bounded retry leaves final balance `2`.

## Open questions

- None blocking.
