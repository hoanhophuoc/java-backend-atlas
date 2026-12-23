---
id: 04.postgresql-indexing-and-explain
title: Indexing and EXPLAIN Analysis
part: 04-data-stores
chapter: 2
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
- sql
- performance
---

# Indexing and EXPLAIN Analysis

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** missing or wrong indexes and misread query plans cause most database latency incidents; adding indexes blindly makes writes slower.
- **Mental model:** planner estimates cost from statistics, access paths, joins, and indexes; `EXPLAIN (ANALYZE, BUFFERS)` shows actual work and where rows/time go.
- **Learning outcomes:** read plans; choose index types/columns/order; use EXPLAIN ANALYZE safely; design composite/covering/partial indexes; diagnose bad stats/bloat/joins.
- **Prerequisites / artifact:** chapter 01; lab with a realistic dataset, slow queries, before/after indexes, and plan captures.

## 2. How it works (deep dive)

- Planner/executor pipeline, cost estimates, selectivity, cardinality, statistics (`pg_statistic`, `ANALYZE`), autovacuum statistics interaction.
- Index types: B-tree, GIN, GiST, BRIN, hash; operator classes, collations, NULLs, multi-column indexes, column order rules.
- Specialized indexes: partial (`WHERE`), expression/functional, covering (`INCLUDE`), unique/exclusion; index-only scans and visibility map.
- Query plans: seq scan vs index scan/bitmap scan, join methods (nested loop, hash, merge), sort/hash, parallel plans, buffers, actual rows vs estimates.
- Reading `EXPLAIN (ANALYZE, BUFFERS)` without harming production: `EXPLAIN` first, `ANALYZE` caution on writes/locks, transaction rollback pattern.
- Index bloat/maintenance, concurrent index creation, unused/duplicate indexes, write amplification, HOT updates.
- Workflow: capture slow query → EXPLAIN → fix stats/query/index → verify with buffers/timing; monitoring `pg_stat_statements`.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / postgresql=19.0)

- **Version-pinned setup:** PostgreSQL 19 Testcontainers or local container; pgbench/seed data generator; `psql` capture of JSON/plain plans; Java/Spring queries via JDBC/JPA.
- **Guided labs:** seed 100k+ rows; diagnose a sequential scan; add composite/partial index; optimize a join; compare buffers/timing before/after.
- **Best practices:** index for real predicates/orders; keep indexes minimal; verify with actual data; use `pg_stat_statements`; avoid functions on indexed columns unless matching expression index.
- **Code module (planned):** `code/java-postgresql-indexing/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- PostgreSQL 19.0 planner, EXPLAIN options, index types, and monitoring views.
- PostgreSQL JDBC 42.7.15 prepared statements and bind-parameter plan behavior.

## 5. Alternatives and trade-offs

- **B-tree vs GIN/GiST/BRIN:** B-tree for ordered/equality, GIN for inverted/JSONB/arrays, GiST for ranges/geometric/trigram, BRIN for huge naturally ordered tables.
- **Single vs composite index:** composite supports multiple predicates/order but column order matters; extra indexes slow writes.
- **Partial/expression index vs schema change:** targeted indexes are flexible but require query/index matching.
- **ORM vs raw SQL for complex plans:** ORM convenience vs explicit join/hints/CTEs; choose by query complexity.
- **When not to add an index:** small tables, low selectivity, write-heavy tables, or queries returning most rows.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Equality/range on high-selectivity column | B-tree index (composite order matches query) | Index every column |
| JSONB/array containment | GIN with correct operator class | B-tree on whole JSON |
| Frequently filtered subset | Partial index + matching WHERE | Full index when subset is tiny |
| Case-insensitive search | Expression index + matching expression | `lower(col)` without expression index |
| Slow query investigation | `EXPLAIN (ANALYZE, BUFFERS)` read-only check | Blind `ANALYZE` on heavy write query |

## 7. Production checklist

- [ ] Slow-query monitoring (`pg_stat_statements`, logs) enabled with sampling/rotation.
- [ ] Indexes reviewed for usage, duplicates, and write overhead.
- [ ] Stats autovacuum settings appropriate; plans rechecked after data growth.
- [ ] Index creation uses concurrent option for production tables when required.
- [ ] Query changes accompanied by before/after plan and timing evidence.

## 8. Pitfalls

1. **Judging by cost number alone** — estimates can be wrong; compare actual rows/buffers and data distribution.
2. **Index column order wrong** — composite index may be unused if leading columns don't match predicates/order.
3. **Function on indexed column** — `WHERE lower(name)=...` ignores a plain index; create matching expression index or rewrite.
4. **Too many indexes** — write amplification, bloat, maintenance; remove unused indexes.
5. **Running ANALYZE on writes in production** — can lock/execute expensive work; be careful with timing/transaction.
6. **Ignoring prepared statements** — bind parameters and generic plans affect actual plan choice; inspect real plans.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** seeded PostgreSQL schema, slow queries, plan captures, composite/partial/expression index fixes, and before/after assertions on plan/index usage.
- **Evidence required at verification:** Gradle/psql output, plan text, and deterministic functional tests.

## 10. Self-check

1. What is the difference between `EXPLAIN` and `EXPLAIN ANALYZE`?
2. How does index column order affect a composite index?
3. When would you use GIN, GiST, or BRIN instead of B-tree?
4. How do statistics and data distribution affect plan choice?

## 11. Sources

- **Target official sources:** PostgreSQL 19 docs for indexes, EXPLAIN, planner statistics, `pg_stat_statements`; release notes.
- **Volume books:** PostgreSQL 14 Internals; SQL Performance Explained; Just Use Postgres (2026).
- **Packet plan:** create `sources/excerpts/04-postgresql-indexing-and-explain.md` with excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
