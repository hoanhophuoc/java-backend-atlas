---
id: 04.postgresql-mvcc-and-vacuum
title: Transactions, MVCC, and Vacuum
part: 04-data-stores
chapter: 3
level: senior
status: outline
verified_at: null
versions:
  postgresql: '19.0'
sources: []
prerequisites: []
related: []
tags:
- postgresql
- transactions
---

# Transactions, MVCC, and Vacuum

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** PostgreSQL MVCC leaves old row versions behind; vacuum, bloat, long transactions, and wraparound are core production health concerns.
- **Mental model:** each row version has transaction visibility metadata; snapshots determine what a transaction sees; VACUUM reclaims dead versions and freezes old XIDs.
- **Learning outcomes:** explain tuple visibility; read snapshot/isolation behavior; diagnose bloat and long transactions; tune autovacuum; monitor wraparound/freezing.
- **Prerequisites / artifact:** chapters 01–02 and transaction basics; lab with concurrent updates, bloat observation, vacuum behavior.

## 2. How it works (deep dive)

- Row format and hidden columns (`xmin`, `xmax`, `ctid`, `xvac`/freeze info), tuple visibility with snapshots, command IDs, hint bits.
- MVCC lifecycle: INSERT/UPDATE/DELETE versions, HOT updates, page fills, index entries to dead tuples.
- Snapshots and isolation levels: READ COMMITTED per statement, REPEATABLE READ/SERIALIZABLE snapshots; serialization failures and retries.
- Dead tuple accumulation and bloat: update/delete patterns, long-running transactions, replication slots, prepared transactions; measuring table/index bloat.
- VACUUM (lazy), VACUUM FULL, CLUSTER, autovacuum workers/thresholds/cost limits; freeze map and anti-wraparound vacuum; monitoring `pg_stat_user_tables`, `pg_stat_activity`.
- Transaction ID wraparound risks and monitoring; `idle_in_transaction_session_timeout`, `statement_timeout`.
- Replication/VACUUM interaction (replica snapshots, slots), and vacuum impact on performance.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / postgresql=19.0)

- **Version-pinned setup:** PostgreSQL 19 container, `pg_stat_*` views, `pgstattuple` or query-based bloat checks; Spring Boot update workload for generating dead tuples.
- **Guided labs:** hold an open transaction while updating rows; observe vacuum blocked/dead tuples; force bloat with repeated updates and inspect `pg_stat_user_tables`; test retry on serialization failure.
- **Best practices:** keep transactions short; avoid idle-in-transaction; tune autovacuum for workloads; monitor wraparound; batch deletes/updates.
- **Code module (planned):** `code/java-postgresql-mvcc-vacuum/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- PostgreSQL 19.0 MVCC, VACUUM, autovacuum, statistics, and monitoring views.
- Spring Framework 7.1.1 transaction/timeout defaults and driver behavior for long transactions.

## 5. Alternatives and trade-offs

- **Lazy VACUUM vs VACUUM FULL:** lazy is online/incremental; full rewrites table/locks; prefer fixing cause over regular full vacuums.
- **Aggressive autovacuum vs write overhead:** more vacuuming controls bloat but consumes I/O/CPU; tune per table.
- **Short transactions vs batching:** shorter transactions reduce bloat/locks; batching may need commit boundaries.
- **Higher isolation vs application retries:** SERIALIZABLE prevents anomalies but causes serialization failures; retry/transaction design required.
- **When to accept bloat:** small tables or rebuild windows may tolerate bloat; monitor before emergency rewrites.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Table has high update/delete churn | Per-table autovacuum tuning + monitoring | Ignoring bloat until disk full |
| Long-running report | Statement/timeout and separate replica if safe | Holding transaction open for hours on primary |
| Serialization failure | Bounded retry of whole transaction | Partial retry inside broken transaction |
| Heavy bloat emergency | Maintenance window/`VACUUM FULL` or online rewrite | Running full vacuum routinely in peak hours |
| Replica lag/replication slot | Monitor slot lag; fix consumer | Letting WAL pile up |

## 7. Production checklist

- [ ] Autovacuum enabled/monitored; per-table thresholds reviewed for churn.
- [ ] Long/idle transactions alerted; timeouts configured.
- [ ] Bloat and wraparound metrics monitored with runbook.
- [ ] Maintenance windows planned for rewrites/index rebuilds.
- [ ] Replication slots and replicas monitored for retention.

## 8. Pitfalls

1. **Idle in transaction blocks vacuum** — old snapshot keeps dead tuples alive; kill/limit such sessions.
2. **Ignoring autovacuum until wraparound alerts** — emergency vacuum is expensive; tune proactively.
3. **Assuming MVCC means no locks** — writes/DDL still lock rows/tables; analyze lock conflicts.
4. **Frequent VACUUM FULL** — rewrites tables and locks; fix update patterns/autovacuum instead.
5. **Replication slot leak** — WAL disk fills; monitor slot lag.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** transaction snapshot visibility demonstration, bloat observation queries, vacuum behavior with open transaction, and retry pattern for serialization errors.
- **Evidence required at verification:** captured `pg_stat` output, deterministic integration tests, and exact PostgreSQL 19 citations.

## 10. Self-check

1. How do xmin/xmax and snapshots decide tuple visibility?
2. What causes table bloat, and how does autovacuum respond?
3. Why does a long transaction block cleanup?
4. What is transaction ID wraparound, and how do you monitor it?

## 11. Sources

- **Target official sources:** PostgreSQL 19 docs on MVCC, routine vacuuming, autovacuum, wraparound, monitoring stats; release notes.
- **Volume books:** PostgreSQL 14 Internals; Just Use Postgres (2026).
- **Packet plan:** create `sources/excerpts/04-postgresql-mvcc-and-vacuum.md` with excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
