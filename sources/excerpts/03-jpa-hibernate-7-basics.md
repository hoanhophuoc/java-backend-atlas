---
id: packet.03.jpa-hibernate-7-basics
chapter: 03.jpa-hibernate-7-basics
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", spring_data_jpa: "4.2.1", hibernate_orm: "7.4.18.Final" }
status: complete
---

# Research Packet: JPA and Hibernate 7 Fundamentals

## Official excerpts (accessed 2026-12-23)

- Spring Boot 4.2 reference, SQL Databases — https://docs.spring.io/spring-boot/4.2/reference/data/sql.html
  - `spring-boot-starter-data-jpa` pulls in Hibernate, Spring Data JPA, and Spring ORM.
  - With Spring Boot, `persistence.xml` is not necessary; entity scanning uses auto-configuration packages or `@EntityScan`.
  - JPA databases are automatically created only for embedded databases by default; set `spring.jpa.hibernate.ddl-auto` explicitly for other databases.
  - Native Hibernate properties go under `spring.jpa.properties.*` (prefix stripped before passing to the EntityManager).
  - `spring.jpa.open-in-view` defaults to enabled for web apps and should be set to `false` when lazy loading in views is unwanted.
- Hibernate ORM 7.4 User Guide — https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html
  - The persistence context acts as a transactional write-behind cache: changes are queued in memory and synchronized with the database at flush time as `INSERT`, `UPDATE`, or `DELETE`.
  - Hibernate recommends static lazy associations and dynamic fetching for eagerness; Jakarta Persistence defaults one-to-one and many-to-one to eager, which Hibernate honors.
  - JDBC batching uses a positive `hibernate.jdbc.batch_size`; identity generators disable insert batching at the JDBC level.
- Spring Data JPA 4.2 reference, Persisting Entities — https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html
  - `CrudRepository.save` persists a new entity or merges a non-new entity.
  - Default new-entity detection inspects a non-primitive version property first, then the identifier property.

## Lab evidence (2026-12-23)

- `code/java-jpa-hibernate/` — Java 27 toolchain, Spring Boot 4.2.1, Gradle 9.9.4; 24 tests pass.
- `PersistenceContextTest`: sequence IDs, `@Version`, dirty-checking flush, orphan removal, bean-validation rejection.

## Open questions

- None blocking. PostgreSQL/Testcontainers integration behavior is covered in later chapters; this packet records the embedded-H2 lab evidence and official SQL/JPA contracts.
