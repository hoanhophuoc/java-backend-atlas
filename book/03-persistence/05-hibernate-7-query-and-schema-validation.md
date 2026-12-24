---
id: 03.hibernate-7-query-and-schema-validation
title: Hibernate 7 Query and Schema Validation
part: 03-persistence
chapter: 5
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-data-jpa: "4.2.1"
  hibernate-orm: "7.4.18.Final"
  gradle: "9.9.4"
sources:
  - id: boot-sql
    type: official
    locator: "Spring Boot 4.2 Reference: SQL Databases — Creating and Dropping JPA Databases"
    url: "https://docs.spring.io/spring-boot/4.2/reference/data/sql.html"
  - id: spring-data-jpa-query-methods
    type: official
    locator: "Spring Data JPA 4.2 Reference: JPA Query Methods, projections, pagination"
    url: "https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html"
  - id: hibernate-ug-7.4
    type: official
    locator: "Hibernate ORM 7.4 User Guide: Query, schema validation, statistics"
    url: "https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html"
  - id: packet-03-hibernate-7-query-and-schema-validation
    type: internal
    locator: "sources/excerpts/03-hibernate-7-query-and-schema-validation.md"
prerequisites:
  - 03.jpa-hibernate-7-basics
  - 03.spring-data-jpa-repositories
related:
  - 03.entity-mapping-and-performance
tags:
  - hibernate
  - jpa
  - queries
  - schema-validation
---

# Hibernate 7 Query and Schema Validation

> **TL;DR.** Queries and mappings fail at runtime unless they are tested against a schema. Let migrations own production DDL and run Hibernate with `spring.jpa.hibernate.ddl-auto=validate`; validate the same mappings against a disposable schema in tests. Write JPQL/Criteria/native queries with explicit projections, know where auto-flush occurs, and prove query shapes with SQL/statistics assertions. Boot defers DDL validation until the application context starts, so a mismatch fails startup rather than the first request.

## 1. Why it matters / mental model

Four artifacts must agree: entity mappings, database schema, queries, and DTOs. A query can compile as a string and still fail at startup or runtime because a property name is wrong, a native alias is missing, or a column type drifted. The mental model:

```text
entity mappings -> expected schema
migrations       -> actual schema  --> startup validate compares them
JPQL/Criteria/native query -> flush decision -> SQL -> JDBC -> projection/entity
```

Boot defers JPA DDL execution or validation until the `ApplicationContext` has started by default [Spring Boot SQL docs](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html). That makes schema errors early and deterministic in deployment. Production schema changes belong to versioned migrations; `validate` checks that the running mappings match the database without issuing DDL.

## 2. How it works (deep dive)

**Query surfaces.** Spring Data JPA 4.2 offers derived queries, JPQL `@Query`, Criteria/Specifications, native SQL (`@NativeQuery` or `@Query(nativeQuery = true)`), and custom repository fragments [Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html). Use JPQL for portable entity queries, Criteria for dynamic filters, and native SQL when a database-specific feature or plan matters.

**Execution pipeline.** Hibernate parses/translates a query, binds parameters, decides whether a flush is required, prepares JDBC statements, executes, and maps results. With the default flush mode, pending changes that affect queried tables are flushed before the query runs, so a query can trigger SQL writes earlier than commit. In tests, call `flush()`/`clear()` when you need a deterministic boundary.

**Projections.** Entity results load managed state and enable dirty checking. Constructor expressions (`select new ...`) return records/classes and avoid entity management; interface projections execute tuple queries and map getters [Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html). Read-only APIs should return DTOs; writes should load entities.

**Pagination and fetching.** `Pageable`/`Page` run a content query and a count query. Simple native queries can have pagination rewritten; complex ones need JSqlParser on the classpath or an explicit count query [Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html). Collection `JOIN FETCH` plus offset pagination multiplies rows; use two-step ID pagination, batch fetch, or a DTO query.

**Schema validation.** `spring.jpa.hibernate.ddl-auto=validate` compares mapped tables, columns, types, and sequences with database metadata at startup. A mismatch — for example, a missing sequence or a column type difference — aborts startup with `SchemaManagementException` [Hibernate User Guide](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html). Use `create-drop` only for disposable test schemas and `validate` for controlled environments.

**Observability.** Hibernate statistics count prepared statements and entity loads; SQL logging shows statements. Enable statistics in tests/diagnosis and assert query counts deterministically [Hibernate User Guide](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Hibernate ORM 7.4.18.Final)

Configuration for a controlled profile:

```properties
spring.jpa.open-in-view=false
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.properties.hibernate.jdbc.batch_size=25
```

Test-only schema validation setup from `SchemaValidationTest`:

```java
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:schema-validation.sql"
})
class SchemaValidationTest {
    @Autowired
    private BookRepository books;

    @Test
    void startsWhenSchemaMatchesEntityMapping() {
        assertThat(books.count()).isZero();
    }
}
```

The SQL fixture creates `author`, `book`, and both sequences (`author_seq`, `book_seq`) matching the entity mappings. If the sequence is omitted, Hibernate fails startup with `SchemaManagementException: Schema validation: missing sequence [author_seq]`.

Query examples in `BookRepository`:

```java
@Query("select new bible.java27.persistence.BookSummary(b.id, b.title, b.author.name) "
        + "from Book b where b.author.id = :authorId order by b.title")
List<BookSummary> findSummariesByAuthorId(@Param("authorId") Long authorId);

@EntityGraph(attributePaths = "author")
List<Book> findGraphByAuthorIdOrderByTitleAsc(Long authorId);

@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select b from Book b where b.id = :id")
Optional<Book> findByIdForUpdate(@Param("id") Long id);
```

For dynamic filters, build a `Specification<Book>` with Criteria predicates rather than concatenating JPQL strings.

## 4. Latest capabilities in the pinned version (current APIs only)

- Hibernate ORM 7.4.18.Final JPQL, Criteria, native query, schema validation, and statistics APIs.
- Spring Data JPA 4.2.1 constructor expressions, interface projections, `Pageable`/`Page`, `@NativeQuery`, and `JpaSpecificationExecutor`.
- Spring Boot 4.2.1 schema lifecycle properties (`spring.jpa.hibernate.ddl-auto`, `spring.jpa.properties.*`, `spring.sql.init.*`).
- Jakarta Validation constraints on entities, checked on persist/update when validation is on the classpath.

## 5. Alternatives and trade-offs

- **JPQL vs Criteria vs native SQL:** JPQL is readable and portable; Criteria is type-safe for dynamic filters; native SQL supports database-specific SQL but couples queries to the dialect and needs explicit mapping/count queries [Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html).
- **Validation vs DDL generation:** validation catches mapping drift without runtime DDL; generation is useful for disposable tests. Production migrations own DDL.
- **Entity vs DTO projection:** entities enable writes; projections reduce columns, avoid entity management, and protect API boundaries.
- **Offset vs keyset pagination:** offset is simple but scans skipped rows on deep pages; keyset uses indexed sort keys and is stable for sequential scrolling.
- **H2 vs PostgreSQL tests:** H2 is fast for portable JPA behavior; PostgreSQL/Testcontainers is needed for dialect types, locking, and query plans.

## 6. Decision guide

| Situation | Prefer | Avoid |
|---|---|---|
| Production schema | Versioned migrations + `ddl-auto=validate` | `ddl-auto=update` |
| Disposable test schema | `create-drop` or test `schema.sql` | Pointing tests at production |
| Read-only API response | DTO/interface projection | Returning managed entities |
| Dynamic search filters | Criteria `Specification` | Concatenated JPQL strings |
| Suspected N+1 or unexpected SQL count | Hibernate statistics + query-count assertion | Blindly adding `EAGER` |
| Startup validation failure | Align migration and mapping, rerun startup test | Disabling validation permanently |
| Complex native pagination | Explicit count query or tested JSqlParser path | Assuming automatic count rewriting |

## 7. Production checklist

- [ ] Production DDL is owned by versioned migrations; Hibernate runs with `validate`.
- [ ] Startup validation runs in CI against a schema created from migrations.
- [ ] Hot queries have query-count and plan evidence; list endpoints are bounded or keyset-based.
- [ ] API responses use DTO projections; entities never escape the transaction.
- [ ] SQL logging/statistics are enabled only for diagnosis; bind values stay masked.
- [ ] Dialect-sensitive queries and pagination are tested on the production database engine.

## 8. Pitfalls

1. **Assuming H2 proves PostgreSQL:** types, JSON, locking, and plans differ; run contract tests on PostgreSQL 19.0 with Testcontainers 2.0.5.
2. **Offset pagination with collection join fetch:** row multiplication distorts pages; page IDs first or use batch fetch/DTO.
3. **Ignoring auto-flush:** a query can flush pending writes; keep transaction boundaries explicit and test version increments.
4. **Native alias mismatch:** result mapping needs matching column aliases; test every native mapping.
5. **Schema drift at deploy:** a mapping change without a migration fails validation at startup; ship migration and mapping together.
6. **Forever `create-drop`:** convenient for tests, never a production schema strategy.

## 9. Verified example

`code/java-jpa-hibernate/` (Java 27, Spring Boot 4.2.1, Hibernate ORM 7.4.18.Final, Spring Data JPA 4.2.1) contains:

- `SchemaValidationTest`: `schema-validation.sql` defines tables and sequences; Hibernate starts with `ddl-auto=validate` and `BookRepository.count()` succeeds. Omitting sequences causes startup failure (`missing sequence [author_seq]`), demonstrating validation.
- `RepositoryQueriesTest`: JPQL constructor expression (`BookSummary`), interface projection (`BookTitle`), derived query, `Page` with sorting, and Criteria `Specification`.
- `PersistenceContextTest`: dirty-checking update via flush/clear, orphan removal, bean validation rejection.
- `FetchPerformanceTest`: Hibernate statistics show 1 statement for join fetch/entity graph/DTO projection vs 4 for lazy N+1.
- `SchemaValidationTest` and the rest of the module run on embedded H2; PostgreSQL-specific SQL plans and Testcontainers are recommended next checks, not run in this lab.

Run:

```bash
cd code/java-jpa-hibernate
./gradlew --no-daemon test build
```

The module passes 24 tests.

## 10. Self-check

1. What does `spring.jpa.hibernate.ddl-auto=validate` compare at startup?
2. When does Hibernate auto-flush before a query, and why can it surprise tests?
3. How do constructor expressions and interface projections differ in what they load?
4. Why can collection join fetch break offset pagination?
5. How do you prove a fetch change removed N+1 queries deterministically?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot 4.2 Reference: SQL Databases](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html) | official | `ddl-auto`, delayed DDL validation, `spring.jpa.properties.*`, open-in-view | 2026-12-23 |
| 2 | [Spring Data JPA 4.2: JPA Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) | official | `@Query`, projections, native queries/count queries, pagination | 2026-12-23 |
| 3 | [Hibernate ORM 7.4 User Guide](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html) | official | Flush model, schema validation, statistics/logging | 2026-12-23 |
| 4 | `sources/excerpts/03-hibernate-7-query-and-schema-validation.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1.
- 2026-12-23: authored and verified with packet, runnable lab, and verification record.
