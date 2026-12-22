---
id: 03.spring-data-jpa-repositories
title: Spring Data JPA Repositories
part: 03-persistence
chapter: 2
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
  spring-data-jpa: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- spring-data-jpa
---

# Spring Data JPA Repositories

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** Spring Data JPA removes repository boilerplate, but derived queries, fetch behavior, and transaction boundaries remain easy to misuse at scale.
- **Mental model:** repository interface → query derivation/execution → EntityManager → SQL; repositories are persistence adapters, not domain services.
- **Learning outcomes:** choose repository abstractions; write derived/annotated queries; paginate/filter safely; use projections; test with `@DataJpaTest`; recognize N+1 and transaction traps.
- **Prerequisites / artifact:** chapter 01 JPA basics, Spring Data JPA; lab with repository queries, projections, pagination, and tests.

## 2. How it works (deep dive)

- Repository hierarchy (`CrudRepository`, `PagingAndSortingRepository`, `JpaRepository`, `JpaSpecificationExecutor`) and when to use each.
- Derived query methods: naming grammar, parameter binding, sorting, `Optional`/`Stream`, ignoring case, `@Param`; limits and pitfalls of complex derivations.
- `@Query`: JPQL and native SQL, named parameters, SpEL, modifying queries, `@Modifying`, clear/flush, projection returns.
- Pagination/sorting: `Pageable`, `Page`, `Slice`, `Sort`, count queries, `PageableExecutionUtils`, bounded page sizes.
- Projections: interface/class/DTO/record projections, constructor expressions, dynamic projections, entity graph interaction.
- Custom repository fragments, `save`/`saveAll` semantics, auditing (`@CreatedDate`, `@LastModifiedDate`), optimistic locking interaction.
- Query execution internals: method metadata parsing, query lookup strategy, lazy initialization exceptions, transaction defaults at repository methods.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / spring-data-jpa=4.2.1)

- **Version-pinned setup:** Boot 4.2.1 BOM, Spring Data JPA 4.2.1, Java 25 toolchain, PostgreSQL/Testcontainers for integration tests, `@DataJpaTest` for slice tests.
- **Guided labs:** implement derived queries, paginated search, JPQL/native projection, custom fragment, and auditing; inspect SQL generated.
- **Best practices:** keep repository methods intention-revealing; prefer DTO projections for read models; bound page sizes; put multi-repository transactions in services.
- **Code module (planned):** `code/java-spring-data-jpa/` — not written.

## 4. What changed, deprecated, or removed

- Spring Data JPA 4.x API/default changes, Java/Spring Framework 7 baseline, removed/deprecated methods and query features.
- Changes to pagination types, projections, auditing, or repository fragments in the pinned line; verify against official migration notes.
- Hibernate 7 query behavior differences that affect generated SQL or JPQL.

## 5. Alternatives and trade-offs

- **Spring Data JPA vs JdbcClient/jOOQ:** repositories speed CRUD; SQL builders give explicit query control for complex reads.
- **Derived queries vs `@Query`:** derivation is concise for simple conditions; `@Query` is clearer for joins/projections.
- **Entity return vs DTO projection:** entities support writes/relations; projections reduce data and avoid lazy leaks.
- **Offset pagination vs keyset pagination:** offset is simple but slow on deep pages; keyset is stable/fast but less flexible.
- **When not to add a repository per entity:** small read-only queries may belong in a query service/DAO, not a generic repository.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Simple CRUD | `JpaRepository` + derived methods | Hand-written DAO boilerplate |
| Complex join/projection | `@Query` JPQL/record projection | Loading full entity graphs |
| Dynamic filters | Specifications or explicit query service | Unbounded derived method combinations |
| Large result list | Bounded `Page`/`Slice` + stable sort | Returning all rows |
| Multi-step write | Service-level transaction | `@Transactional` assumptions across repository calls |

## 7. Production checklist

- [ ] Every list endpoint is paginated/bounded and has deterministic ordering.
- [ ] Query count/SQL logs reviewed for N+1 on hot paths.
- [ ] Projections/DTOs used at API boundary; entities not serialized directly.
- [ ] Repositories tested against the real database dialect for critical queries.
- [ ] Auditing and locking behavior verified under concurrent updates.

## 8. Pitfalls

1. **Over-complex derived method names** — hard to read and refactor; switch to `@Query`/Specification.
2. **`Page` with expensive joins/count queries** — count query can dominate; use optimized count/projection.
3. **Lazy loading in controller** — works in some tests, fails after serialization/session close; fetch inside transaction.
4. **Repository method transactions not composing** — calling repository methods separately creates multiple transactions; orchestrate in service.
5. **Unbounded `findAll()`** — memory/latency risk; always bound and sort.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** search endpoint with pagination, projection, custom query, auditing, and `@DataJpaTest`/Testcontainers tests.
- **Evidence required at verification:** Gradle build/test output, SQL count/explain evidence, and deterministic pagination tests.

## 10. Self-check

1. When do you choose `JpaRepository` versus `CrudRepository`?
2. How does Spring Data derive a query from a method name, and when is that risky?
3. What is the difference between `Page` and `Slice`?
4. Why should transactions span multiple repository calls in a service?

## 11. Sources

- **Target official sources:** Spring Data JPA 4.2 reference, Spring Boot 4.2 data access/testing docs, Hibernate 7 query docs.
- **Volume books:** High-Performance Java Persistence; Java Persistence with Spring Data and Hibernate; Learning Spring Boot 4.
- **Packet plan:** create `sources/excerpts/03-spring-data-jpa-repositories.md` with excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
