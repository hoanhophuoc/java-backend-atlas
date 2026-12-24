---
chapter: 03.hibernate-7-query-and-schema-validation
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Hibernate 7 Query and Schema Validation

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Boot defers JPA DDL execution/validation until the application context starts; `ddl-auto=validate` and `create-drop` configure schema handling. | Spring Boot 4.2 SQL reference | yes |
| 2 | `@Query` supports JPQL constructor expressions and interface projections; complex native pagination needs JSqlParser or a count query. | Spring Data JPA 4.2 Query Methods | yes (pagination wording clarified) |
| 3 | Persistence context flushes queued changes; schema validation compares mappings with database metadata; statistics expose prepared-statement/entity-load counts. | Hibernate ORM 7.4 User Guide | yes |
| 4 | Lab startup with `ddl-auto=validate` succeeds when `schema-validation.sql` matches tables/columns/sequences, and fails with `SchemaManagementException: Schema validation: missing sequence [author_seq]` when sequences are omitted. | `SchemaValidationTest` and local lab startup run | yes (observed locally) |
| 5 | Lab query/projection tests match `RepositoryQueriesTest` and `PersistenceContextTest`. | `code/java-jpa-hibernate` local run | yes |

## Code and gates

- [x] `SchemaValidationTest` passes with the matching schema; the initial run without sequences failed startup as described and was fixed by adding `author_seq`/`book_seq` to the fixture.
- [x] `RepositoryQueriesTest` (7 tests) and `PersistenceContextTest` (4 tests) pass.
- [x] `./gradlew --no-daemon test build` — 24 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

- Verifier could not confirm the exact missing-sequence error from web docs alone; the lab's startup failure on 2026-12-23 directly observed `SchemaManagementException: Schema validation: missing sequence [author_seq]`, which is recorded as local evidence.
- Verifier asked to narrow the native pagination statement; chapter and packet updated.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
