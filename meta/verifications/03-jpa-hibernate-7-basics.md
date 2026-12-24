---
chapter: 03.jpa-hibernate-7-basics
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: JPA and Hibernate 7 Fundamentals

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | `spring-boot-starter-data-jpa` provides Hibernate, Spring Data JPA, and Spring ORM; Boot scans entities without `persistence.xml` and supports `@EntityScan`. | Spring Boot 4.2 SQL reference | yes |
| 2 | JPA creates databases by default only for embedded databases; `ddl-auto` and `spring.jpa.properties.*` configure JPA/Hibernate. | Spring Boot 4.2 SQL reference | yes |
| 3 | `spring.jpa.open-in-view` defaults to enabled for web apps and can be disabled. | Spring Boot 4.2 SQL reference | yes |
| 4 | Persistence context is a write-behind cache flushed as INSERT/UPDATE/DELETE; `@Version` and sequence IDs behave as described. | Hibernate ORM 7.4 User Guide | yes |
| 5 | `save` persists new entities and merges others; default detection checks non-primitive version then identifier. | Spring Data JPA 4.2 Persisting Entities | yes |
| 6 | Lab claims (24 tests, sequence IDs, dirty checking, version increment, orphan removal, bean validation) match the executed Gradle build. | `code/java-jpa-hibernate` local run | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-jpa-hibernate` — 24 tests, 0 failures on Temurin 27 / Gradle 9.9.4.
- [x] `PersistenceContextTest` exercises sequence IDs, `@Version`, dirty checking, orphan removal, and `ConstraintViolationException`.
- [x] Repository gates run after bookkeeping update.

## Findings

- Verifier noted the official Hibernate 7.4 compatibility matrix lists Java 17–26 while this repository pins Java 27 and the module compiles and runs tests on Temurin 27; no chapter wording claims an official Hibernate support statement.
- Packet batch-size wording was narrowed to avoid an unsupported blanket numeric range.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
