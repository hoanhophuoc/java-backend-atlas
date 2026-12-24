---
id: packet.03.hibernate-7-query-and-schema-validation
chapter: 03.hibernate-7-query-and-schema-validation
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", hibernate_orm: "7.4.18.Final", spring_data_jpa: "4.2.1" }
status: complete
---

# Research Packet: Hibernate 7 Query and Schema Validation

## Official excerpts (accessed 2026-12-23)

- Spring Boot 4.2 reference, SQL Databases — https://docs.spring.io/spring-boot/4.2/reference/data/sql.html
  - JPA DDL execution or validation is deferred until the `ApplicationContext` has started by default.
  - `spring.jpa.hibernate.ddl-auto=create-drop` or `validate` configures schema handling; Hibernate native properties go under `spring.jpa.properties.*`.
  - `spring.jpa.open-in-view` defaults to enabled for web applications; set it to `false` to avoid lazy loading in views.
- Spring Data JPA 4.2 reference, JPA Query Methods — https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
  - `@Query` supports JPQL, constructor expressions returning DTOs, named parameters, and native queries via `@NativeQuery`.
  - Interface projections run tuple queries while DTO projections use constructor expressions; Spring Data rewrites projections and derives count queries.
  - Native pagination needs a count query or JSqlParser for complex queries.
- Hibernate ORM 7.4 User Guide — https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html
  - The persistence context is a write-behind cache; flush translates queued state changes to SQL.
  - Schema validation compares entity mappings with database metadata; a missing sequence or column fails startup.
  - Statistics and SQL logging expose query counts and bind tracing for diagnosis.

## Lab evidence (2026-12-23)

- `SchemaValidationTest`: H2 schema created from `schema-validation.sql`, Hibernate starts with `ddl-auto=validate`; startup succeeds when tables and sequences match.
- `PersistenceContextTest`: flush/clear makes dirty-checked changes visible; bean validation rejects a blank title before insert.
- `RepositoryQueriesTest`: JPQL constructor expression, interface projection, derived query, pagination, and Criteria query all pass on H2.

## Open questions

- None blocking. PostgreSQL EXPLAIN and Testcontainers are recorded as recommended production verification, not executed in this embedded lab.
