---
chapter: 04.sql-vs-nosql-decision-guide
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: SQL vs NoSQL Decision Guide

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | PostgreSQL JSONB supports flexible fields with containment/GIN indexes inside relational constraints/transactions. | PostgreSQL 19 JSON Types | yes |
| 2 | MongoDB flexible documents fit access-pattern modeling with validation and transactions. | MongoDB Data Modeling, Transactions | yes |
| 3 | Redis cache-aside is TTL-bounded in front of a primary database; eviction policies manage cache capacity and Redis is not the default durable source of truth. | Redis cache-aside, Eviction | yes |
| 4 | Spring Boot 4.2 configures JDBC DataSource/HikariCP and Redis starter; polyglot persistence needs explicit sync and one source of truth. | Spring Boot SQL docs; packet | yes |
| 5 | Shared lab exercises PostgreSQL 19, Redis 8.12.2, and MongoDB 9.0.9 with 21 passing tests. | `code/java-data-stores` local run | yes |

## Code and gates

- [x] All three store test suites pass in `code/java-data-stores` (21 tests).
- [x] `./gradlew --no-daemon test build` — 21 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

No blocking findings; chapter relies on official store docs and the shared lab for comparative evidence. Search/analytics/graph stores are described as alternatives without a lab in this volume.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
