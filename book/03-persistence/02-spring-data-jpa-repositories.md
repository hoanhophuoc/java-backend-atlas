---
id: 03.spring-data-jpa-repositories
title: Spring Data JPA Repositories
part: 03-persistence
chapter: 2
level: middle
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
    locator: "Spring Boot 4.2 Reference: SQL Databases — Spring Data JPA Repositories"
    url: "https://docs.spring.io/spring-boot/4.2/reference/data/sql.html"
  - id: spring-data-jpa-query-methods
    type: official
    locator: "Spring Data JPA 4.2 Reference: JPA Query Methods"
    url: "https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html"
  - id: spring-data-jpa-entity-persistence
    type: official
    locator: "Spring Data JPA 4.2 Reference: Persisting Entities"
    url: "https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html"
  - id: packet-03-spring-data-jpa-repositories
    type: internal
    locator: "sources/excerpts/03-spring-data-jpa-repositories.md"
prerequisites:
  - 03.jpa-hibernate-7-basics
related:
  - 03.transactions-and-locking
  - 03.entity-mapping-and-performance
tags:
  - spring-data-jpa
---

# Spring Data JPA Repositories

> **TL;DR.** Spring Data JPA turns repository interfaces into implementations that execute JPQL, derived queries, or native SQL through an `EntityManager`. On Spring Boot 4.2.1 with Spring Data JPA 4.2.1, use `JpaRepository` for aggregate persistence, explicit `@Query`/`Specification` for complex reads, DTO or interface projections at read boundaries, bounded `Page`/`Slice` results with deterministic sorting, and service-level transactions for multi-step work.

## 1. Why it matters / mental model

A repository is a persistence adapter, not a domain service. Each method maps to a query execution path and a transaction boundary. The mental model is:

```text
repository method -> query lookup (derived | @Query | named/native)
                  -> EntityManager -> JDBC -> SQL -> result mapping (entity | DTO | interface | Page)
```

Boot scans auto-configuration packages for repository interfaces; `@EnableJpaRepositories` changes the scanned locations [Spring Boot SQL docs](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html). Keeping repository methods small and intention-revealing makes query plans, fetch behavior, and transaction ownership visible.

## 2. How it works (deep dive)

`CrudRepository` provides basic CRUD; `JpaRepository` adds JPA-specific list/delete/flush operations; `JpaSpecificationExecutor` adds Criteria-based `Specification` queries. Choose the smallest interface that exposes the operations a service needs.

Query methods come from three main sources:

- **Derived queries** parse method names using keywords such as `And`, `Or`, `IgnoreCase`, `Containing`, `OrderBy`, `In`, `True`, and `False` [Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html). Keep names short; switch to `@Query` when a join or projection makes the name unreadable.
- **`@Query` methods** declare JPQL or native SQL (`@NativeQuery`) with named `@Param` bindings, constructor expressions, or interface projections. `@Modifying` marks update/delete queries; flush/clear behavior must be deliberate.
- **Specifications** compose Criteria predicates for dynamic filters while keeping type safety.

`save` calls `EntityManager.persist` for a new entity and `merge` otherwise; default new detection checks a non-primitive version property first, then the identifier [Persisting Entities](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html). Repository methods run in a default transaction supplied by Spring Data JPA, but multi-repository or multi-step writes should be owned by a service so all work shares one transaction.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Data JPA 4.2.1)

The lab repository combines several current styles (`code/java-jpa-hibernate/src/main/java/atlas/java27/persistence/BookRepository.java`):

```java
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    List<Book> findByAuthorNameContainingIgnoreCaseOrderByTitleAsc(String namePart);

    List<BookTitle> findTitlesByAuthorIdOrderByTitleAsc(Long authorId);

    Page<Book> findByAuthorNameContainingIgnoreCase(String namePart, Pageable pageable);

    @Query("select b from Book b join fetch b.author where b.author.id = :authorId order by b.title")
    List<Book> findWithAuthorByAuthorId(@Param("authorId") Long authorId);

    @EntityGraph(attributePaths = "author")
    List<Book> findGraphByAuthorIdOrderByTitleAsc(Long authorId);

    @Query("select new atlas.java27.persistence.BookSummary(b.id, b.title, b.author.name) "
            + "from Book b where b.author.id = :authorId order by b.title")
    List<BookSummary> findSummariesByAuthorId(@Param("authorId") Long authorId);
}
```

Read models use a record DTO or an interface projection:

```java
public record BookSummary(Long id, String title, String authorName) {}
public interface BookTitle {
    String getTitle();
    String getIsbn();
}
```

Paginate list endpoints with bounded page size and deterministic sorting:

```java
Page<Book> page = books.findByAuthorNameContainingIgnoreCase(
        "joshua bloch", PageRequest.of(0, 2, Sort.by("title").ascending()));
```

Dynamic filters use a `Specification<Book>` that joins `author` and combines criteria predicates. Put write orchestration such as `renameBook` in `BookstoreService` with `@Transactional`; read-only list queries use `@Transactional(readOnly = true)`.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Data JPA 4.2.1 query derivation, `@Query`, `@NativeQuery`, `@Modifying`, `@EntityGraph`, and `JpaSpecificationExecutor`.
- `Page`, `Slice`, `Pageable`, `Sort`, `Limit`, and keyset scrolling (`KeysetScrollPosition`) support for large result sets [Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html).
- Record DTO constructor expressions and interface projections as first-class read models.
- Spring Boot 4.2.1 repository auto-configuration and `spring.data.jpa.repositories.bootstrap-mode` options.

## 5. Alternatives and trade-offs

- **Derived query vs `@Query`:** derivation is concise for simple predicates; `@Query` is clearer for joins, fetch plans, and DTO expressions.
- **Spring Data JPA vs JdbcClient/jOOQ:** repositories reduce CRUD code; SQL builders fit complex reporting or bulk operations.
- **`Page` vs `Slice`:** `Page` runs a count query for total elements; `Slice` skips the count and is lighter for infinite scroll.
- **Offset vs keyset pagination:** offset is simple but slows on deep pages; keyset is stable and faster when the sort key is indexed and unique enough.
- **Entity vs projection:** entities support writes and dirty checking; projections reduce payload and avoid lazy-loading leaks.

## 6. Decision guide

| Situation | Prefer | Avoid |
|---|---|---|
| Simple CRUD on one aggregate | `JpaRepository` + short derived methods | Generic DAO wrappers |
| Read model for API | Record DTO constructor expression or interface projection | Returning managed entities |
| Dynamic multi-filter search | `Specification` or explicit query service | Ever-longer derived method names |
| Large list | Bounded `Page`/`Slice` with stable `Sort` | Unbounded `findAll()` |
| Multi-step write | Service `@Transactional` method | Relying on separate repository transactions |
| Bulk read-only export | Slice/keyset or JDBC query | Loading full graphs into memory |

## 7. Production checklist

- [ ] Every list endpoint is bounded and has deterministic sorting.
- [ ] Complex queries are readable and tested; derived methods stay short.
- [ ] Hot-path SQL/query counts are reviewed for N+1 and unnecessary count queries.
- [ ] API responses use DTOs or interface projections, not entities.
- [ ] Service methods own multi-repository transactions.
- [ ] Critical queries are tested against the production database dialect for dialect-specific behavior.

## 8. Pitfalls

1. **Over-complex derived names:** `findByAuthorNameContainingIgnoreCaseAndPublishedOnAfterOrderByTitleAsc` is hard to review; move to `@Query` or a `Specification`.
2. **Unbounded `findAll()`:** returns the whole table; always bound results and sort deterministically.
3. **Lazy loading in controllers:** open-in-view masks the problem in development; disable it and map DTOs inside the service transaction.
4. **Expensive `Page` counts:** a large join with a count query can dominate latency; use `Slice`, optimized count queries, or keyset paging.
5. **Projection mismatch:** interface projection getters must match selected aliases/properties; constructor expressions must match a constructor exactly, or bootstrap/execution fails.
6. **`save` on detached graphs:** merge can trigger unexpected selects and cascade updates; keep writes in a transaction and mutate managed entities.

## 9. Verified example

`code/java-jpa-hibernate/` (Java 27, Spring Boot 4.2.1, Spring Data JPA 4.2.1, Gradle 9.9.4) contains:

- `BookRepository` and `AuthorRepository`: derived queries, `@Query` join fetch, `@EntityGraph`, DTO constructor expression, interface projection, `Page`, `Specification`, and `@Lock`.
- `BookSummary` record and `BookTitle` interface as read models.
- `BookstoreService` with `@Transactional` writes and a `@Transactional(readOnly = true)` DTO query.
- `RepositoryQueriesTest`: seven tests covering derived query, join fetch, entity graph, DTO, interface projection, pagination, and Criteria `Specification`.
- `FetchPerformanceTest` and `BatchFetchTest`: Hibernate statistics prove a DTO projection returns in one statement with zero entity loads, and lazy collections versus join fetch/entity graph query counts.

Run:

```bash
cd code/java-jpa-hibernate
./gradlew --no-daemon test build
```

The module passes 24 tests total.

## 10. Self-check

1. When do you choose `CrudRepository`, `JpaRepository`, or `JpaSpecificationExecutor`?
2. How do DTO constructor expressions differ from interface projections?
3. Why should list endpoints use `Page`/`Slice` with a stable sort?
4. Why do multi-step writes belong in a service transaction?
5. How does `save` decide between `persist` and `merge`?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot 4.2 Reference: SQL Databases](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html) | official | Repository scanning, starter setup, bootstrap modes | 2026-12-23 |
| 2 | [Spring Data JPA 4.2: JPA Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) | official | Keywords, `@Query`, `@NativeQuery`, `@EntityGraph`, pagination/scrolling | 2026-12-23 |
| 3 | [Spring Data JPA 4.2: Persisting Entities](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html) | official | `save`, new-entity detection | 2026-12-23 |
| 4 | `sources/excerpts/03-spring-data-jpa-repositories.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1.
- 2026-12-23: authored and verified with packet, runnable lab, and verification record.
