---
id: 03.entity-mapping-and-performance
title: "Entity Mapping and Performance: N+1, Fetching, Batching"
part: 03-persistence
chapter: 4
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
  - id: hibernate-ug-7.4
    type: official
    locator: "Hibernate ORM 7.4 User Guide: Fetching, Batch fetching, Batching"
    url: "https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html"
  - id: boot-sql
    type: official
    locator: "Spring Boot 4.2 Reference: SQL Databases — JPA properties"
    url: "https://docs.spring.io/spring-boot/4.2/reference/data/sql.html"
  - id: spring-data-jpa-query-methods
    type: official
    locator: "Spring Data JPA 4.2 Reference: @EntityGraph and query methods"
    url: "https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html"
  - id: packet-03-entity-mapping-and-performance
    type: internal
    locator: "sources/excerpts/03-entity-mapping-and-performance.md"
prerequisites:
  - 03.jpa-hibernate-7-basics
  - 03.spring-data-jpa-repositories
related:
  - 03.transactions-and-locking
  - 03.hibernate-7-query-and-schema-validation
tags:
  - jpa
  - performance
---

# Entity Mapping and Performance: N+1, Fetching, Batching

> **TL;DR.** Every navigation across an entity association becomes an SQL decision. Map associations `LAZY`, then fetch explicitly per use case: `JOIN FETCH` or `@EntityGraph` for small object graphs, batch fetching for many parents, DTO projections for read APIs, and JDBC batching for bulk writes. Prove changes with Hibernate statistics or query-count tests instead of guessing.

## 1. Why it matters / mental model

An ORM makes loading data look like Java method calls, which hides query count and row count. A loop that calls `author.getBooks()` for 100 authors can produce 1 + 100 queries even though every object is "just a getter". The mental model:

```text
mapping defaults -> lazy proxies/collections
use case -> explicit fetch plan -> SQL count + rows -> mapped graph or DTO
```

Hibernate recommends statically marking associations lazy and choosing dynamic fetching per query [Hibernate Fetching](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html). The Jakarta Persistence defaults for one-to-one and many-to-one are eager, and Hibernate honors them, so declare `fetch = FetchType.LAZY` on `@ManyToOne`/`@OneToOne` when choosing lazy access. Measure query counts and rows; optimizing before measuring adds complexity without evidence.

## 2. How it works (deep dive)

**N+1:** one query loads parent rows, then each lazy collection or proxy access runs another query. Detection: Hibernate statistics (`getPrepareStatementCount()`), SQL logs, APM query counts, or a test assertion.

**Fetching options:**

- **`JOIN FETCH`** loads parent and association in one SQL statement. It is ideal for one collection or one to-one association. Joining multiple `List` associations in one query multiplies rows; avoid that.
- **`@EntityGraph`** applies a fetch/load graph declaratively to a repository method, including ad-hoc `attributePaths` [Spring Data JPA Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html).
- **Batch fetching** uses `@BatchSize` or `hibernate.default_batch_fetch_size` so Hibernate initializes several proxies/collections with `IN` queries [Hibernate Fetching](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html). It reduces N+1 to N/batch + 1 but does not remove all extra queries.
- **DTO/record projections** select only needed columns and skip managed entity graphs. For read-only use cases where no dirty checking is needed, constructor expressions often avoid entity management and extra columns; confirm with query-count and plan measurements [Hibernate Fetching](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html).

**Pagination with joins:** do not combine offset pagination on an entity query with a collection `JOIN FETCH`; row multiplication distorts page limits and may force in-memory pagination. Use a two-step approach (page IDs first, then fetch graphs by IDs) or a DTO query.

**Write batching:** Hibernate batches statements when `hibernate.jdbc.batch_size` is positive; tune the value for the workload and benchmark `hibernate.order_inserts` / `order_updates`, which improve grouping at a CPU cost. Identity ID generation disables JDBC insert batching for inserts, while sequence IDs allow it [Hibernate Batching](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html). For large imports, flush and clear in chunks so the persistence context does not grow without bound.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Hibernate ORM 7.4.18.Final)

Map collections lazily and keep ownership on one side:

```java
@OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true,
        fetch = FetchType.LAZY)
private List<Book> books = new ArrayList<>();

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "author_id", nullable = false)
private Author author;
```

Fetch per use case:

```java
@Query("select distinct a from Author a left join fetch a.books where a.id = :id")
Optional<Author> findWithBooks(@Param("id") Long id);

@EntityGraph(attributePaths = "books")
@Query("select a from Author a where a.id = :id")
Optional<Author> findWithBooksGraph(@Param("id") Long id);

@Query("select new atlas.java27.persistence.BookSummary(b.id, b.title, b.author.name) "
        + "from Book b where b.author.id = :authorId order by b.title")
List<BookSummary> findSummariesByAuthorId(@Param("authorId") Long authorId);
```

Configuration in `application.properties`:

```properties
spring.jpa.open-in-view=false
spring.jpa.properties.hibernate.jdbc.batch_size=25
spring.jpa.properties.hibernate.order_inserts=true
spring.jpa.properties.hibernate.order_updates=true
```

`spring.jpa.open-in-view=false` ensures lazy loading is not silently enabled during web rendering [Spring Boot SQL docs](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html). Enable `hibernate.generate_statistics=true` only in tests or diagnosis, then assert query counts on representative data.

## 4. Latest capabilities in the pinned version (current APIs only)

- Hibernate ORM 7.4.18.Final `@BatchSize`, `hibernate.default_batch_fetch_size`, `JOIN FETCH`, and collection fetch behavior.
- Hibernate statistics counters (`getPrepareStatementCount`, entity load/fetch counts) for deterministic query-count tests.
- Spring Data JPA 4.2.1 `@EntityGraph`, record constructor projections, and interface projections.
- Spring Boot 4.2.1 `spring.jpa.properties.*` pass-through for Hibernate settings.
- Java 27 records as compact read models; chunked writes with bounded persistence-context size.

## 5. Alternatives and trade-offs

- **`JOIN FETCH` vs `@EntityGraph` vs batch fetch:** `JOIN FETCH` is explicit and works in JPQL; `@EntityGraph` is declarative on repository methods; batch fetch avoids row multiplication for many parents but still runs several queries.
- **Entity graph vs DTO projection:** entities are needed for writes and dirty checking; DTOs minimize columns and are safer at API boundaries.
- **Offset vs keyset pagination:** offset supports random page jumps but scans/skips rows; keyset uses an indexed `(sortKey, id)` predicate and is stable for sequential pages.
- **ORM batch vs JDBC batch:** ORM batch keeps mapping/validation; JDBC batch is faster for bulk imports where ORM identity overhead is unnecessary.
- **When not to optimize:** do not replace every query with hand-tuned fetch graphs before measuring query counts, rows, and plans.

## 6. Decision guide

| Situation | Prefer | Avoid |
|---|---|---|
| One entity with one small collection | `JOIN FETCH` or `@EntityGraph` | Lazy access in a loop |
| Several parents with child collections | Batch fetch (`@BatchSize` or default batch size) | N+1 lazy loading |
| Read-only API list | DTO/record projection with bounded pagination | Loading full entity graphs |
| Deep pagination | Keyset pagination on indexed unique sort key | Large `OFFSET` scans |
| Bulk insert/import | Sequence IDs + JDBC batch + flush/clear chunks | `saveAll` of a huge graph |
| Need to prove a regression | Hibernate statistics query-count test | Eyeballing SQL logs only |

## 7. Production checklist

- [ ] Associations are lazy by default; fetch plans are explicit per query.
- [ ] Hot paths have query-count tests or measurements and bounded result sets.
- [ ] `spring.jpa.open-in-view=false` is enabled and API boundaries use DTOs.
- [ ] Batch writes use chunking, reasonable `hibernate.jdbc.batch_size`, and sequence IDs where insert batching matters.
- [ ] Keyset indexes match pagination sort order; plans are checked on the production engine.
- [ ] SQL logging and statistics are off or sampled in production with sensitive values masked.

## 8. Pitfalls

1. **Lazy access still queries:** `LAZY` prevents eager loading; it does not prevent N+1 when code navigates each association.
2. **Multiple collection fetches:** joining two `List` associations multiplies rows; use batch fetching or separate queries.
3. **Eager everywhere:** `FetchType.EAGER` loads unnecessary graphs on every query and can trigger unexpected joins.
4. **Identity IDs with batch inserts:** Hibernate disables JDBC insert batching for identity generators; use sequences when bulk inserts matter [Hibernate Batching](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html).
5. **Unbounded persistence context:** importing thousands of entities in one transaction grows memory and flush cost; flush and clear periodically.
6. **Open-in-view masking:** lazy loading in views hides N+1 and fails when the view transaction is disabled; fetch inside the service.

## 9. Verified example

`code/java-jpa-hibernate/` uses Hibernate statistics to assert query counts on Java 27 / Spring Boot 4.2.1 / Hibernate ORM 7.4.18.Final:

- `FetchPerformanceTest`:
  - 3 authors, 2 books each; lazy `author.getBooks()` after `findAllByOrderByNameAsc()` produces **4** prepared statements (1 authors + 3 collections).
  - `findWithBooks` (`left join fetch`) loads author and books in **1** statement.
  - `findWithBooksGraph` (`@EntityGraph(attributePaths = "books")`) loads them in **1** statement.
  - `findSummariesByAuthorId` record DTO projection loads **0** entities and runs **1** statement.
  - `findGraphByAuthorIdOrderByTitleAsc` with `@EntityGraph(attributePaths = "author")` loads books and author in **1** statement.
- `BatchFetchTest`: with `hibernate.default_batch_fetch_size=10`, the same 3 authors and collections load in **2** statements.
- `application.properties` enables JDBC batching (`batch_size=25`, ordered inserts and updates) and disables open-in-view.

Run:

```bash
cd code/java-jpa-hibernate
./gradlew --no-daemon test build
```

The module passes 24 tests. The assertions use embedded H2; add Testcontainers PostgreSQL tests for plan and pagination behavior on the production dialect.

## 10. Self-check

1. How do you detect an N+1 query in a Spring Data JPA test?
2. When does `JOIN FETCH` duplicate rows, and how do you avoid it with pagination?
3. How does batch fetching differ from a join fetch?
4. Why do sequence IDs help insert batching while identity IDs do not?
5. Why should `spring.jpa.open-in-view` be disabled in a backend API?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Hibernate ORM 7.4 User Guide](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html) | official | Fetching strategies, batch fetching, JDBC batching, sequence/identity note | 2026-12-23 |
| 2 | [Spring Boot 4.2 Reference: SQL Databases](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html) | official | `spring.jpa.properties.*`, open-in-view | 2026-12-23 |
| 3 | [Spring Data JPA 4.2: JPA Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) | official | `@EntityGraph`, constructor expressions | 2026-12-23 |
| 4 | `sources/excerpts/03-entity-mapping-and-performance.md` | internal | Packet excerpts and measured query counts | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1.
- 2026-12-23: authored and verified with packet, runnable lab, and verification record.
