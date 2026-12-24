# 2026-12-23 — Volume 03 Persistence batch (5 chapters)

Owner request: continue converting the remaining outlines to verified chapters, starting
with all of Volume 03 Persistence: official-source packets, latest-only chapters, a
Java 27 / Spring Boot 4.2.1 lab with tests, an independent verifier, verification
records, bookkeeping, and a local commit.

## Done this batch

- Authored and verified all five Volume 03 chapters on 2026-12-23 (status `verified`,
  `verified_at: 2026-12-23`):
  - `03.jpa-hibernate-7-basics` — entity mapping, sequence IDs, `@Version`, dirty
    checking, cascades/orphan removal, bean validation, Boot JPA properties.
  - `03.spring-data-jpa-repositories` — `JpaRepository`, derived/`@Query` methods,
    DTO and interface projections, `Page`/sort, `Specification`, service transactions.
  - `03.transactions-and-locking` — proxy/self-invocation, rollback rules, propagation,
    isolation table, `@Version` optimistic locking, `PESSIMISTIC_WRITE`, retry advice.
  - `03.entity-mapping-and-performance` — N+1 detection, `JOIN FETCH`, `@EntityGraph`,
    batch fetching, JDBC batching, DTO read models, pagination pitfalls.
  - `03.hibernate-7-query-and-schema-validation` — JPQL/Criteria/native queries,
    constructor/interface projections, auto-flush, `ddl-auto=validate` startup checks,
    Hibernate statistics.
- Added packets `sources/excerpts/03-*.md` and verification records
  `meta/verifications/03-*.md`.
- Created lab `code/java-jpa-hibernate/` (Gradle 9.9.4 wrapper, Java 27 toolchain,
  Spring Boot 4.2.1, Spring Data JPA 4.2.1, Hibernate ORM 7.4.18.Final, H2 runtime,
  `spring-boot-starter-data-jpa-test`). 24 tests pass across:
  `PersistenceContextTest` (4), `RepositoryQueriesTest` (7),
  `TransactionAndLockingTest` (6), `FetchPerformanceTest` (5), `BatchFetchTest` (1),
  `SchemaValidationTest` (1).
- Fresh-context independent verifier (`researcher-web`) checked the claims against
  official Spring Boot/Data/Framework and Hibernate 7.4 docs. Findings applied:
  qualified `@Version`/pessimistic-lock wording, removed an unsupported numeric
  batch-size range, clarified native pagination count/JSqlParser behavior, and noted
  the Hibernate 7.4 compatibility-matrix caveat (module runs on pinned Temurin 27).
  Missing-sequence schema validation failure was observed directly in the lab startup
  run and recorded as local evidence.
- Updated bookkeeping: `book/03-persistence/README.md`, `book/03-persistence/index.md`,
  `meta/coverage-matrix.md`, `book/index.md`, `meta/STATE.md`,
  `meta/sessions/NEXT-SESSION.md`.

## Counts

- 85 chapters: 22 verified / 63 outline.
- 14 labs, 163 tests on Temurin 27.0.1.1 / Gradle 9.9.4 (new lab contributes 24).

## Remaining

63 outline chapters remain to author in batches. Next candidate: Volume 04 Data Stores
or another volume; each needs packet, current official/book sources, runnable lab if
technical, independent verifier, verification record, bookkeeping, local commit.
