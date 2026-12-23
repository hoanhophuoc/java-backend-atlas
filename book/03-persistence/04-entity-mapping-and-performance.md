---
id: 03.entity-mapping-and-performance
title: 'Entity Mapping and Performance: N+1, Fetching, Batching'
part: 03-persistence
chapter: 4
level: senior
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
- performance
---

# Entity Mapping and Performance: N+1, Fetching, Batching

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** N+1 queries, bad fetch plans, and unbounded batches turn a fast demo into a slow, memory-hungry production service.
- **Mental model:** every entity graph traversal is an SQL decision; control fetch strategy, query count, row count, and JDBC batch size explicitly.
- **Learning outcomes:** diagnose N+1 with SQL counts; choose fetch type/join fetch/entity graph/batch fetch; optimize pagination and batching; read Hibernate statistics.
- **Prerequisites / artifact:** chapters 01–02; lab with a graph of entities, query-count assertions, and before/after SQL evidence.

## 2. How it works (deep dive)

- Default fetch types (`LAZY`/`EAGER`) and why mapping defaults are not performance guarantees; lazy proxy mechanics.
- N+1: causes in collections, `@ManyToOne`, `@OneToOne`, serialization, and property access; detection via SQL logs/statistics/query count.
- Fetch solutions: `JOIN FETCH`, `@EntityGraph`, `@BatchSize`, `hibernate.default_batch_fetch_size`, subselect fetch; caveats with pagination and multiple bags.
- DTO/record projections vs entity graphs; read-model queries; avoiding duplicate rows/distinct pitfalls.
- Pagination with joins: in-memory pagination warning (`HHH000104`), two-step ID pagination, keyset pagination.
- Batching writes: JDBC batch size, ordered inserts/updates, `saveAll` semantics, flush/clear chunking, sequence/identity generators impact.
- Mapping decisions: identifiers, inheritance, embeddables, lazy collections, orphan removal, indexes/constraints; Hibernate statistics/metrics.
- PostgreSQL query plan basics as they interact with ORM SQL (index use, sort, joins).

## 3. Modern usage (java 27 / spring-boot 4.2.1 / hibernate-orm 7.4.18.Final)

- **Version-pinned setup:** Boot 4.2.1, Hibernate 7.4.18.Final, PostgreSQL/Testcontainers; Hibernate statistics/SQL logging in test profile.
- **Guided labs:** reproduce N+1 on an author-book-review graph; fix with entity graph/batch fetch; prove query counts; chunked batch insert with timing/row counts.
- **Best practices:** assert query counts in tests; use projections for read APIs; keep collections lazy; paginate before fetching collections; measure before tuning.
- **Code module (planned):** `code/java-entity-performance/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Hibernate ORM 7.4.18.Final fetch plans, batch fetching, statistics, entity graphs, and DTO projections.
- Spring Boot 4.2.1 JPA properties and Java 27 record/DTO boundaries.

## 5. Alternatives and trade-offs

- **JOIN FETCH vs batch fetch vs entity graph:** join fetch reduces round trips but can duplicate rows; batch fetch avoids joins; entity graph is declarative per query.
- **Entity mapping vs DTO projection:** entities simplify writes; projections reduce columns/joins and avoid lazy loading.
- **Offset vs keyset pagination:** offset simple; keyset stable/fast for deep pages.
- **ORM batch vs JDBC batch:** ORM keeps mapping but overhead; JDBC is fastest for bulk.
- **When not to optimize:** do not add fetch complexity before measuring query plans/query counts.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Fetch one entity with small collections | `@EntityGraph` or `JOIN FETCH` | Multiple bag fetch with pagination |
| List endpoint with relations | DTO projection or two-step query | Serializing lazy entities |
| Many child rows for many parents | Batch fetch (`@BatchSize`) | One query per parent |
| Bulk import/update | Chunked JDBC batch | `saveAll` of huge graph |
| Deep page navigation | Keyset pagination | Large OFFSET queries |

## 7. Production checklist

- [ ] Hot queries have query-count and SQL-plan checks.
- [ ] List APIs use bounded pagination and projections.
- [ ] Fetch strategy documented per aggregate/use case.
- [ ] Batch writes chunked; transaction size bounded; memory monitored.
- [ ] Hibernate statistics/SQL logs are off or sampled in production.

## 8. Pitfalls

1. **Assuming `LAZY` prevents all queries** — accessing a lazy relation still triggers SQL; plan fetch per use case.
2. **Fetching two `List` associations with join fetch** — Cartesian product/`MultipleBagFetchException`; use batch fetch or split queries.
3. **`EAGER` everywhere** — loads unnecessary graphs on every query; default to lazy and fetch explicitly.
4. **`saveAll` with open-in-view/serialization** — lazy loads and extra updates; disable open-in-view and map DTOs.
5. **Pagination with join fetch** — Hibernate may paginate in memory; use two-step or keyset.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** entity graph with N+1 reproduction, entity graph/batch fetch fix, projection query, pagination trap, and chunked batch insert timing/row assertions.
- **Evidence required at verification:** query-count assertions, Gradle test output, SQL/plan evidence.

## 10. Self-check

1. How do you detect N+1 in a Spring Data JPA test?
2. When does `JOIN FETCH` cause duplicate rows or pagination problems?
3. How does batch fetching differ from join fetching?
4. Why can `saveAll` still be slow for large imports?

## 11. Sources

- **Target official sources:** Hibernate ORM 7.4.18.Final user guide (fetching, batching, statistics), Spring Data JPA 4.2.1 reference, Spring Boot 4.2.1 JPA docs, PostgreSQL 19 EXPLAIN/index docs.
- **Volume books:** High-Performance Java Persistence; Java Persistence with Spring Data and Hibernate; SQL Performance Explained.
- **Packet plan:** create `sources/excerpts/03-entity-mapping-and-performance.md` with excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
