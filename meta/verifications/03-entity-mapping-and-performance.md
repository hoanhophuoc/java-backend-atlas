---
chapter: 03.entity-mapping-and-performance
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Entity Mapping and Performance

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Hibernate recommends statically lazy associations with dynamic fetching per query; JPA eager defaults for one-to-one/many-to-one are honored. | Hibernate ORM 7.4 User Guide, Fetching | yes |
| 2 | `@BatchSize` and `hibernate.default_batch_fetch_size` enable batch fetching; without them lazy access produces N+1 queries. | Hibernate ORM 7.4 User Guide | yes |
| 3 | `hibernate.jdbc.batch_size` enables JDBC batching; `order_inserts`/`order_updates` group DML at CPU cost; identity generation disables insert batching. | Hibernate ORM 7.4 User Guide, Batching | yes (numeric batch-size claim removed) |
| 4 | `@EntityGraph`, `JOIN FETCH`, and DTO projections control fetch plans; constructor expressions return records. | Spring Data JPA 4.2 Query Methods; Hibernate User Guide | yes (advice qualified as workload-dependent) |
| 5 | Lab query counts: 4 statements for lazy N+1 over 3 authors + 6 books; 1 for join fetch/entity graph; 2 with default batch fetch size 10. | `FetchPerformanceTest`, `BatchFetchTest` local run | yes |

## Code and gates

- [x] `FetchPerformanceTest`: 5 tests pass with Hibernate statistics assertions.
- [x] `BatchFetchTest`: 1 test passes with `hibernate.default_batch_fetch_size=10`.
- [x] `./gradlew --no-daemon test build` — 24 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

- Verifier flagged unsupported blanket "10–50" batch-size guidance and absolute projection advice; chapter and packets now recommend workload-specific tuning and measurement.
- Verifier noted `@Version` is version-based optimistic locking only when mapped; wording kept precise in chapter 03 and mapping in chapter 01/04.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
