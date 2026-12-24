---
chapter: 04.postgresql-19-essentials
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: PostgreSQL 19 Essentials and New Features

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | PostgreSQL 19.0 released 2026-11-19; adds REPACK/REPACK CONCURRENTLY, `pg_plan_advice`/`pg_stash_advice`, sequence logical replication, standby `WAIT`, parallel index autovacuum, autovacuum scoring, new stat views. | PostgreSQL 19.0 release notes | yes |
| 2 | JSONB drops whitespace/key order/duplicate keys; supports `@>` containment and GIN indexes. | PostgreSQL 19 JSON Types | yes |
| 3 | UUID type supports native UUIDv4 and UUIDv7 generation. | PostgreSQL 19 UUID Type | yes |
| 4 | JDBC/JPA starters include HikariCP; `spring.datasource.hikari.*` tunes the pool. | Spring Boot 4.2 SQL reference | yes |
| 5 | Lab verifies version 19, pool size 4, `uuidv7()`, JSONB query, timestamptz round-trip, constraints, rollback. | `PostgresEssentialsTest` local run | yes |

## Code and gates

- [x] `PostgresEssentialsTest`: 4 tests pass on `postgres:19.0-alpine` via Testcontainers.
- [x] `./gradlew --no-daemon test build` in `code/java-data-stores` — 21 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

No blocking findings. Release notes verify the listed PostgreSQL 19 features; unwrapped release-note features are cited as current capabilities, not lab-tested behavior.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
