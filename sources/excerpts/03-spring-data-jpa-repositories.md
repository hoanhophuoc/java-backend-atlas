---
id: packet.03.spring-data-jpa-repositories
chapter: 03.spring-data-jpa-repositories
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", spring_data_jpa: "4.2.1", hibernate_orm: "7.4.18.Final" }
status: complete
---

# Research Packet: Spring Data JPA Repositories

## Official excerpts (accessed 2026-12-23)

- Spring Boot 4.2 reference, SQL Databases — https://docs.spring.io/spring-boot/4.2/reference/data/sql.html
  - Repositories are interfaces; queries are derived from method names or declared with `@Query`.
  - Auto-configuration scans the auto-configuration packages for repositories; `@EnableJpaRepositories` customizes locations.
- Spring Data JPA 4.2 reference, JPA Query Methods — https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
  - Query creation supports keywords such as `And`, `Or`, `IgnoreCase`, `Containing`, `OrderBy`, `In`, `True`, `False`.
  - `@Query` supports JPQL, named parameters with `@Param`, SpEL expressions, and native queries via `@NativeQuery`.
  - `@Modifying` marks manipulating queries; `@EntityGraph` configures fetch/load graphs, including ad-hoc `attributePaths`.
  - Native queries with pagination need a count query or JSqlParser for complex queries.
  - Scrolling supports offset and keyset-filtering (`KeysetScrollPosition`).
- Spring Data JPA 4.2 reference, Persisting Entities — https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html
  - `save` calls `EntityManager.persist` for new entities and `EntityManager.merge` otherwise.
  - New-entity detection: non-primitive version property null check, then identifier null check; `Persistable` can override.

## Lab evidence (2026-12-23)

- `RepositoryQueriesTest`: derived query with `IgnoreCase` and `OrderBy`; JPQL join fetch; `@EntityGraph`; record DTO constructor expression; interface projection; `Page` with sort; Criteria `Specification`.
- `BookRepository` extends `JpaRepository` and `JpaSpecificationExecutor`; `BookstoreService` owns write and read-only transactions.

## Open questions

- None blocking. Auditing and custom fragments are documented as choices in prose but are not implemented in this lab.
