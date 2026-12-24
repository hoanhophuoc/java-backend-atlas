---
chapter: 04.postgresql-indexing-and-explain
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Indexing and EXPLAIN Analysis

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | `EXPLAIN` shows planner estimates; `EXPLAIN ANALYZE` executes with actual rows/time; `BUFFERS` reports buffer counts and is enabled implicitly by `ANALYZE`. | PostgreSQL 19 Using EXPLAIN | yes |
| 2 | `EXPLAIN ANALYZE UPDATE` inside `BEGIN`/`ROLLBACK` avoids persisting table changes. | PostgreSQL 19 Using EXPLAIN | yes (qualified: transactional table changes only) |
| 3 | `CREATE INDEX` supports expressions, partial `WHERE`, `INCLUDE`, and `CONCURRENTLY`. | PostgreSQL 19 CREATE INDEX | yes |
| 4 | JSONB GIN supports `@>` containment and JSONPath; `jsonb_path_ops` supports `@>`, `@?`, `@@` but not key-existence operators. | PostgreSQL 19 JSON Types | yes |
| 5 | `ANALYZE` collects planner statistics in `pg_statistic`. | PostgreSQL 19 ANALYZE | yes |
| 6 | Lab shows Seq Scan → index plans for composite, partial, expression, and GIN indexes. | `PostgresIndexingTest` local run | yes |

## Code and gates

- [x] `PostgresIndexingTest`: 4 tests pass on 100,000 seeded rows with `EXPLAIN (FORMAT JSON)` assertions.
- [x] `./gradlew --no-daemon test build` — 21 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

- Verifier recommended clarifying that `ROLLBACK` undoes transactional table changes, not external side effects; chapter updated.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
