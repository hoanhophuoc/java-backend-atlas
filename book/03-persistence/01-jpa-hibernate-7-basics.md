---
id: 03.jpa-hibernate-7-basics
title: JPA and Hibernate 7 Fundamentals
part: 03-persistence
chapter: 1
level: middle
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
  hibernate-orm: 7.4.18.Final
sources: []
prerequisites: []
related: []
tags:
- jpa
- hibernate
---

# JPA and Hibernate 7 Fundamentals

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** JPA/Hibernate mistakes cause most backend performance and correctness bugs (lazy loading, lost updates, entity identity, transaction boundaries).
- **Mental model:** entity manager/persistence context is a unit-of-work cache; SQL is flushed at transaction boundaries; entities are managed objects, not plain data holders.
- **Learning outcomes:** explain persistence-context lifecycle; map entities and IDs; write JPQL; control flush/dirty checking; test repositories; avoid common ORM traps.
- **Prerequisites / artifact:** Java records/classes, SQL basics, Spring Boot basics; lab with an entity model, repository, and persistence tests.

## 2. How it works (deep dive)

- JPA vs Hibernate vs Spring Data: specification, implementation, and integration layers; what each controls.
- `EntityManagerFactory`/`SessionFactory`, `EntityManager`/Session, persistence context, first-level cache, identity map, dirty checking, flush modes.
- Entity lifecycle (transient, managed, detached, removed), `persist`/`merge`/`remove`/`find`, cascade and orphan removal.
- Mapping basics: `@Entity`, `@Id`, identity/sequence/table strategies, `@Column`, `@Enumerated`, temporal types, embedded objects, inheritance strategies.
- JPQL vs Criteria vs native SQL; query lifecycle; when SQL is generated; pagination basics.
- `equals`/`hashCode`, entity vs DTO boundaries, Lombok/proxy pitfalls, and transaction boundaries around persistence.
- Boot auto-configuration for DataSource/JPA, schema generation (dev vs production migrations), SQL logging/statistics, and Hibernate ORM 7.4.18.Final capabilities.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / hibernate-orm 7.4.18.Final)

- **Version-pinned setup:** Boot 4.2.1 BOM, Java 27 toolchain, Spring Data JPA/PostgreSQL (or H2 only for fast unit checks), Hibernate ORM 7.4.18.Final, Testcontainers PostgreSQL for real SQL tests.
- **Guided labs:** map a Book/Author model with sequence IDs and constraints; observe dirty checking/flush in a service; write JPQL and native queries; prove rollback and identity behavior.
- **Best practices:** keep persistence context small; use DTO projections at boundaries; don't rely on `toString()` on lazy associations; use migrations in production.
- **Code module (planned):** `code/java-jpa-hibernate/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Hibernate ORM 7.4.18.Final mapping, persistence-context, JPQL, and schema-validation APIs.
- Spring Boot 4.2.1 DataSource/JPA auto-configuration and current property defaults.
- Java 27 record and DTO interaction with entities and embeddables.

## 5. Alternatives and trade-offs

- **JPA/Hibernate vs JdbcClient/JDBC:** ORM speeds CRUD and mapping; raw SQL gives explicit control/performance; choose per use case.
- **Entity mapping vs DTO mapping:** entities ease persistence but leak lazy state; DTOs/projections give explicit boundaries.
- **JPQL vs native SQL:** JPQL is portable; native SQL exposes DB features but couples dialect.
- **Schema generation vs migrations:** generation is convenient for demos; Flyway/Liquibase-style migrations are needed for production changes.
- **When not to use ORM:** bulk ETL, complex reporting, and performance-critical SQL may be clearer with JDBC/SQL.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| CRUD with relationships | Entities + repositories + JPQL | Exposing entities directly in API |
| Read-heavy list/report | DTO projection or native query | Loading full graphs for a few columns |
| Bulk update/ETL | JDBC/batch SQL or bulk JPQL | Iterating entities one by one |
| Production schema change | Versioned migrations | `ddl-auto=update` in production |
| Entity identity | Stable business/ surrogate ID | Mutable natural keys in relationships |

## 7. Production checklist

- [ ] Schema changes are migration-controlled; `ddl-auto` is safe for the environment.
- [ ] Persistence context is scoped to one unit of work; no detached-entity surprises.
- [ ] SQL logging/statistics enabled only for diagnosis; sensitive values masked.
- [ ] Queries have indexes and bounded result sets.
- [ ] Entity equality/DTO mapping reviewed; lazy associations never serialized accidentally.

## 8. Pitfalls

1. **LazyInitializationException** — accessing lazy relations after the session closes; fetch explicitly or map in the transaction.
2. **`merge` vs `persist` confusion** — detached objects can trigger unexpected select/update behavior; understand state.
3. **`equals`/`hashCode` on mutable fields or lazy proxies** — breaks sets/caches; base on stable ID carefully.
4. **`ddl-auto=update` in production** — unmanaged schema drift; use migrations.
5. **N+1 in innocent loops** — resolving associations per row; use fetch plans/projections (deep dive in chapter 04).

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** entity mapping, repository, JPQL queries, persistence-context/flush test, rollback test, and DTO projection test.
- **Evidence required at verification:** Gradle build/test output, generated SQL evidence, and Testcontainers/DB setup notes.

## 10. Self-check

1. What is the persistence context, and when does Hibernate flush?
2. How do transient, managed, detached, and removed states differ?
3. When would you choose a DTO projection over an entity?
4. Why is `ddl-auto=update` risky in production?

## 11. Sources

- **Target official sources:** Jakarta Persistence spec, Hibernate ORM 7.4.18.Final docs and release notes, Spring Data JPA 4.2.1 reference, Spring Boot 4.2.1 data access docs.
- **Volume books:** High-Performance Java Persistence; Java Persistence with Spring Data and Hibernate; Pro Spring Boot 4.2.1.
- **Packet plan:** create `sources/excerpts/03-jpa-hibernate-7-basics.md` with official excerpts and book PDF locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
