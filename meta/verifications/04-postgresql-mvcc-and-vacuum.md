---
chapter: 04.postgresql-mvcc-and-vacuum
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Transactions, MVCC, and Vacuum

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Standard `VACUUM` removes dead tuples and marks space reusable but does not normally return space to OS; `VACUUM FULL`/`CLUSTER`/`REPACK` rewrite tables; autovacuum never issues `VACUUM FULL`. | PostgreSQL 19 Routine Vacuuming | yes |
| 2 | Vacuum threshold is `min(vacuum_max_threshold, vacuum_base_threshold + vacuum_scale_factor * reltuples)`. | PostgreSQL 19 Routine Vacuuming | yes |
| 3 | Exceeding `autovacuum_freeze_max_age` forces wraparound-prevention vacuum; `vacuum_freeze_table_age` controls aggressive scans. | PostgreSQL 19 Routine Vacuuming | yes (corrected after verifier finding) |
| 4 | Wraparound risk can eventually stop normal transactions; long snapshots block dead tuple cleanup; serialization failures use SQLSTATE `40001`. | PostgreSQL 19 Routine Vacuuming, Concurrency Control | yes |
| 5 | Lab verifies READ COMMITTED/REPEATABLE READ behavior, vacuum blocked by open snapshot, and serializable retry. | `PostgresMvccTest` local run | yes |

## Code and gates

- [x] `PostgresMvccTest`: 3 tests pass against PostgreSQL 19.0 via Testcontainers.
- [x] `./gradlew --no-daemon test build` — 21 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

- Verifier corrected the freeze-age wording: `autovacuum_freeze_max_age` triggers wraparound-prevention vacuum; `vacuum_freeze_table_age` controls aggressive scan. Chapter and packet updated.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
