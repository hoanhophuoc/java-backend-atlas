---
chapter: 03.spring-data-jpa-repositories
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Spring Data JPA Repositories

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Boot scans repositories from auto-configuration packages; `@EnableJpaRepositories` customizes locations; `@Query` supports JPQL/named parameters. | Spring Boot 4.2 SQL reference | yes |
| 2 | Query creation keywords (`IgnoreCase`, `Containing`, `OrderBy`, etc.) match the documented table. | Spring Data JPA 4.2 Query Methods | yes |
| 3 | `@NativeQuery`, `@Modifying`, `@EntityGraph(attributePaths)`, and keyset scrolling are current APIs. | Spring Data JPA 4.2 Query Methods | yes |
| 4 | Simple native pagination can be rewritten; complex queries need JSqlParser or explicit `countQuery`. | Spring Data JPA 4.2 Query Methods | yes (clarified after verifier finding) |
| 5 | `save` persists new entities and merges others; default new detection checks non-primitive version then identifier. | Spring Data JPA 4.2 Persisting Entities | yes |
| 6 | Lab tests match repository behavior (derived query, join fetch, `@EntityGraph`, DTO, interface projection, `Page`, `Specification`). | `code/java-jpa-hibernate` local run | yes |

## Code and gates

- [x] `RepositoryQueriesTest`: 7 tests pass; `FetchPerformanceTest` verifies DTO projection uses 1 statement and 0 entity loads.
- [x] `./gradlew --no-daemon test build` — 24 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

- Verifier asked to clarify native pagination: not every native query needs a manual count query; only complex queries need JSqlParser or an explicit `countQuery`. Chapter and packet wording updated.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
