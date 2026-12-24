---
id: 03.jpa-hibernate-7-basics
title: JPA and Hibernate 7 Fundamentals
part: 03-persistence
chapter: 1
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
    locator: "Spring Boot 4.2 Reference: SQL Databases — JPA and Spring Data JPA"
    url: "https://docs.spring.io/spring-boot/4.2/reference/data/sql.html"
  - id: hibernate-ug-7.4
    type: official
    locator: "Hibernate ORM 7.4 User Guide: persistence context, flushing, fetching"
    url: "https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html"
  - id: spring-data-jpa-entity-persistence
    type: official
    locator: "Spring Data JPA 4.2 Reference: Persisting Entities"
    url: "https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html"
  - id: packet-03-jpa-hibernate-7-basics
    type: internal
    locator: "sources/excerpts/03-jpa-hibernate-7-basics.md"
prerequisites: []
related:
  - 03.spring-data-jpa-repositories
  - 03.hibernate-7-query-and-schema-validation
tags:
  - jpa
  - hibernate
---

# JPA and Hibernate 7 Fundamentals

> **TL;DR.** Jakarta Persistence defines the entity and `EntityManager` contracts; Hibernate ORM 7.4.18.Final implements them, and Spring Data JPA 4.2.1 supplies repositories and transaction integration. On Spring Boot 4.2.1, the persistence context is a per-transaction write-behind cache: load or persist entities, change managed objects, and let flush at commit write SQL. Keep entities inside transaction boundaries and map API responses to DTOs.

## 1. Why it matters / mental model

JPA bugs are usually unit-of-work bugs, not SQL syntax bugs. A managed entity is a live object inside a persistence context; Hibernate tracks changes and flushes queued `INSERT`, `UPDATE`, and `DELETE` statements to the database [Hibernate User Guide](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html). The mental model is:

```text
EntityManager (transaction-scoped) -> persistence context (identity map + write-behind cache)
                                  -> flush -> SQL -> PostgreSQL/H2
```

`spring-boot-starter-data-jpa` brings Hibernate, Spring Data JPA, and Spring ORM; Spring Boot scans entities from the auto-configuration packages and does not require `persistence.xml` [Spring Boot SQL docs](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html). This chapter covers mapping, identity, lifecycle, dirty checking, cascades, validation, and the repository boundary; chapter 02 covers repository query APIs, chapter 03 transactions and locks, chapter 04 fetching and batching, and chapter 05 query/schema validation.

## 2. How it works (deep dive)

An `EntityManagerFactory` owns mappings and builds short-lived `EntityManager` instances (Hibernate `Session`). Inside one transaction, the persistence context holds at most one managed instance per entity type and identifier. `find` returns the managed instance or loads it; repeated lookups return the same object. Entity states are transient (new, not managed), managed (tracked), detached (previously managed, no longer tracked), and removed.

`save` in Spring Data JPA persists a new entity or merges a non-new entity [Persisting Entities](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html). Default new-entity detection checks a non-primitive version property for `null`, then the identifier for `null`; a manual identifier without a version property needs `Persistable` or generated IDs. Use sequence identifiers for insert batching. Hibernate reads `@Version` to detect concurrent updates and increments it during flush.

Cascades propagate `persist`, `merge`, `remove`, and refresh to associations; `orphanRemoval = true` deletes a child removed from its parent collection. Both are appropriate for true aggregate ownership (for example, `Author` owns its `Book` list). Bean Validation annotations such as `@NotBlank` are checked on persist/update when a validator is present, producing `ConstraintViolationException` before invalid SQL is sent.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Hibernate 7.4.18.Final)

Use constructor injection, a Java 27 toolchain, and explicit configuration in `application.properties`:

```properties
spring.jpa.open-in-view=false
spring.jpa.properties.hibernate.jdbc.batch_size=25
spring.jpa.properties.hibernate.order_inserts=true
spring.jpa.properties.hibernate.order_updates=true
```

Mapping in the lab (`code/java-jpa-hibernate/src/main/java/bible/java27/persistence/Book.java`):

```java
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "book_seq")
@SequenceGenerator(name = "book_seq", sequenceName = "book_seq", allocationSize = 25)
private Long id;

@NotBlank
@Column(nullable = false, unique = true)
private String isbn;

@Version
private long version;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "author_id", nullable = false)
private Author author;
```

The `Author` aggregate uses `@OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)` and keeps both sides in sync through `addBook` and `removeBook`. Services own the unit of work:

```java
@Transactional
public Long createAuthorWithBooks(String authorName, List<NewBook> drafts) {
    Author author = new Author(authorName);
    for (NewBook draft : drafts) {
        author.addBook(new Book(draft.title(), draft.isbn(), draft.publishedOn()));
    }
    return authors.save(author).getId();
}
```

## 4. Latest capabilities in the pinned version (current APIs only)

- Hibernate ORM 7.4.18.Final persistence-context dirty checking, sequence ID generation, `@Version` optimistic locking, and bean-validation integration.
- Spring Boot 4.2.1 auto-configuration of `DataSource`, `EntityManagerFactory`, transaction manager, and Spring Data JPA repositories [SQL docs](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html).
- Spring Data JPA 4.2.1 default new-entity detection and repository method transactions.
- Java 27 records for DTO projections that cross service boundaries without exposing managed entities.

## 5. Alternatives and trade-offs

- **JPA/Hibernate vs `JdbcClient`:** ORM manages state, identity, and associations; explicit SQL gives precise control for reports and bulk work.
- **Entities vs DTO projections:** entities are for writes and graph rules; DTOs reduce payload and prevent lazy-loading leaks.
- **Sequence vs identity IDs:** sequence IDs support JDBC insert batching; identity IDs simplify mapping but disable insert batching in Hibernate [User Guide](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html).
- **Schema validation vs generation:** `validate` checks mappings against an existing schema; generation is convenient only for disposable test databases. Production DDL belongs to versioned migrations.
- **When not to use ORM:** large ETL or set-based updates are clearer with SQL/JDBC.

## 6. Decision guide

| Situation | Prefer | Avoid |
|---|---|---|
| Create or update an aggregate | Managed entity inside `@Transactional` service | Detached entity mutations outside a transaction |
| Read API response | DTO/record projection | Returning managed entities to controllers |
| New entity with generated ID | Sequence ID plus `@Version` | Manual ID without `Persistable` |
| Remove a child owned by parent | `orphanRemoval = true` on parent collection | Deleting children ad hoc while parent still references them |
| Schema in production | Migrations plus `ddl-auto=validate` | `ddl-auto=update` |
| Need clear SQL in a read path | Query service with explicit query/JDBC | Loading a full graph then filtering in Java |

## 7. Production checklist

- [ ] `spring.jpa.open-in-view=false` is set unless a measured use case requires it.
- [ ] Transaction boundaries are in services, not controllers or entity getters.
- [ ] Entities have generated IDs, constraints, and `@Version` where concurrent writes are possible.
- [ ] API boundaries use DTOs; lazy associations never leave a transaction.
- [ ] Production DDL is migration-owned and Hibernate runs with `validate`.
- [ ] SQL logging and statistics are off or sampled in production with sensitive values masked.

## 8. Pitfalls

1. **LazyInitializationException:** accessing a lazy association after the persistence context closes. Fetch inside the transaction or use a DTO projection.
2. **`merge` surprise:** saving a detached instance with a non-null ID may select first and then update; manage state explicitly.
3. **Mutable `equals`/`hashCode`:** do not base equality on generated IDs before persistence or on mutable fields; prefer stable identity semantics in sets.
4. **Cascade overreach:** `CascadeType.ALL` on every association can delete unrelated data. Apply it only to true aggregate ownership.
5. **Ignoring validation:** database constraints alone produce ugly SQL errors; add bean validation and database constraints together.
6. **`ddl-auto=update` in production:** drift has no migration history and is unsafe under concurrent startup.

## 9. Verified example

`code/java-jpa-hibernate/` runs on Java 27 with Spring Boot 4.2.1 and Gradle 9.9.4.

- `PersistenceContextTest` proves sequence ID allocation, initial version `0`, dirty-checking update with version `1`, orphan removal, and `ConstraintViolationException` for a blank title.
- `Author` and `Book` show aggregate mapping, lazy `@ManyToOne`, sequence generators, constraints, and `@Version`.
- `BookstoreService` creates aggregates and updates managed entities inside `@Transactional`.
- `application.properties` disables open-in-view and configures JDBC batching settings.

Build and test:

```bash
cd code/java-jpa-hibernate
./gradlew --no-daemon test build
```

The module runs 24 tests across persistence-context, repository-query, transaction/locking, fetch-performance, batch-fetch, and schema-validation test classes.

## 10. Self-check

1. What is stored in the persistence context, and when does Hibernate flush it?
2. How does Spring Data JPA decide between `persist` and `merge`?
3. Why is a sequence generator with `allocationSize` preferable to identity when insert batching matters?
4. When is `orphanRemoval = true` appropriate?
5. Why should controllers receive DTOs instead of managed entities?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot 4.2 Reference: SQL Databases](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html) | official | Starter dependencies, entity scanning, `ddl-auto`, `spring.jpa.*`, open-in-view | 2026-12-23 |
| 2 | [Hibernate ORM 7.4 User Guide](https://docs.jboss.org/hibernate/orm/7.4/userguide/html_single/Hibernate_User_Guide.html) | official | Write-behind persistence context, flush, fetch defaults, batching | 2026-12-23 |
| 3 | [Spring Data JPA 4.2: Persisting Entities](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html) | official | `save`, new-entity detection | 2026-12-23 |
| 4 | `sources/excerpts/03-jpa-hibernate-7-basics.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1.
- 2026-12-23: authored and verified with packet, runnable lab, and verification record.
