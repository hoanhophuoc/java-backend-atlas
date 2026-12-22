---
id: 03.hibernate-6-to-7-migration
title: Migrating from Hibernate 6 to 7
part: 03-persistence
chapter: 5
level: senior
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
  hibernate-orm: 7.4.18.Final
sources: []
prerequisites: []
related: []
tags:
- hibernate
- migration
---

# Migrating from Hibernate 6 to 7

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** Hibernate 7 is a major jump under Spring Boot 4; removed APIs, Jakarta baseline, and query/type changes can break both build and SQL behavior.
- **Mental model:** migrate in layers — dependencies/Jakarta → mappings/types → queries/Session API → configuration/dialects → tests/performance.
- **Learning outcomes:** inventory Hibernate 6 usage; replace removed APIs; fix query/mapping/config changes; validate SQL/perf; roll back safely.
- **Prerequisites / artifact:** chapters 01–04, Hibernate basics; produce migration checklist and a migrated sample repository test suite.

## 2. How it works (deep dive)

- Hibernate 6 → 7 baseline changes: Java/Jakarta EE levels, module/artifact changes, Spring Boot 4 BOM alignment.
- Removed/deprecated APIs and configuration properties; migration of `Session`/`EntityManager` usage, criteria APIs, type contributors, naming strategies.
- Type system and mapping changes: basic types, JSON/array mappings, enum/temporal handling, generated IDs, converters, embeddables.
- Query changes: HQL/JPQL behavior, native query result mapping, pagination, fetch semantics, temporary-table/function changes.
- Dialect/DDL changes, validation/schema generation, statistics/logging changes.
- Interaction with Hibernate Validator 9.x / Jakarta Validation, Spring Data JPA 4.2, and Java 25.
- Migration testing: schema validation, SQL baseline, query-count/plan diff, concurrency/transaction regression tests.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / hibernate-orm 7.4.18.Final)

- **Version-pinned setup:** Boot 4.2.1 BOM manages Hibernate ORM 7.4.18.Final; Java 25 toolchain; PostgreSQL/Testcontainers; before/after branch or test fixture.
- **Guided labs:** compile a Hibernate 6-style mapping/query sample against Hibernate 7; replace removed APIs; compare SQL and test results before/after.
- **Best practices:** upgrade dependencies first; enable schema validation in tests; use golden SQL/query-count assertions; migrate one bounded context at a time.
- **Code module (planned):** `code/java-hibernate-6-to-7-migration/` — not written.

## 4. What changed, deprecated, or removed

- Hibernate 7 removed/deprecated classes, methods, properties, and dialects; official migration guide items.
- Jakarta/Java baseline and dependency coordinate changes.
- Query/mapping/behavior changes that alter generated SQL or results; Validator/Spring Data compatibility notes.

## 5. Alternatives and trade-offs

- **Upgrade Hibernate with Boot 4 vs pin older Hibernate:** upgrading keeps support but may require API fixes; pinning delays migration and risks incompatibility.
- **Big-bang vs module-by-module migration:** big-bang is quick for small apps; module-by-module isolates SQL/mapping regressions.
- **HQL vs native SQL after migration:** HQL reduces dialect coupling; native SQL may need explicit type/result fixes.
- **When to pause migration:** if a critical extension/third-party library lacks Hibernate 7 support, isolate it or defer with a plan.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Removed API in custom code | Replace with documented Hibernate 7 API | Copying old workaround blindly |
| Mapping/type failure | Explicit converter/type configuration + test | Assuming implicit old behavior |
| SQL regression | Compare plans/query counts; add index/query fix | Ignoring slower SQL after upgrade |
| Schema validation failure | Fix mapping/migration; run against real DB | Disabling validation permanently |
| Large multi-module app | Module-by-module upgrade with shared BOM | One huge unreviewed upgrade PR |

## 7. Production checklist

- [ ] Dependency graph and extensions compatible with Hibernate 7/Spring Boot 4.
- [ ] Schema validation and critical query tests pass on the target database.
- [ ] SQL/performance baseline compared before/after for hot paths.
- [ ] Transaction/locking/mapping regressions tested.
- [ ] Rollback checkpoint and migration notes recorded.

## 8. Pitfalls

1. **Compiling but changing SQL semantics** — behavior can shift without compile errors; use integration tests and query plans.
2. **Skipping real-DB tests** — H2 masks dialect/type issues; test on PostgreSQL.
3. **Copying Hibernate 6 workarounds** — old dialect/type hacks may be removed or harmful in 7.
4. **Ignoring Validator/Spring Data alignment** — mixed versions can cause runtime linkage errors.
5. **No performance baseline** — N+1 or plan regressions go unnoticed.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** before/after mapping/query sample, removed-API replacements, schema validation, and SQL/query-count diff tests.
- **Evidence required at verification:** Gradle build/test output, migration diff, and observed query/plan evidence.

## 10. Self-check

1. Which layers of a Hibernate upgrade can break independently?
2. How do you verify mapping and schema changes before production?
3. What SQL/performance evidence should a migration include?
4. When should you isolate an incompatible Hibernate extension?

## 11. Sources

- **Target official sources:** Hibernate ORM 7 migration guide/release notes, Hibernate Validator 9 docs, Spring Boot 4.2 release notes/migration guide, Spring Data JPA 4.2 docs.
- **Volume books:** High-Performance Java Persistence; Java Persistence with Spring Data and Hibernate.
- **Packet plan:** create `sources/excerpts/03-hibernate-6-to-7-migration.md` with exact migration excerpts and locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
