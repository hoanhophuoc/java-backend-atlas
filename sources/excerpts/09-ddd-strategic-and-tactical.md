---
id: packet.09.ddd-strategic-and-tactical
chapter: 09.ddd-strategic-and-tactical
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1", spring-modulith: "2.2.0", spring-data-jpa: "4.2.1" }
status: complete
---

# Research Packet: DDD — Strategic and Tactical Patterns

## Official excerpts (accessed 2026-12-23)

- Spring Modulith 2.2 Reference: Fundamentals — https://docs.spring.io/spring-modulith/reference/fundamentals.html
  - Modules expose Spring beans and application events as their API and hide internal implementation types; module boundaries make bounded contexts and ownership explicit in code.
  - Named interfaces and allowed dependencies express which parts of a module are public API and which module dependencies are allowed.
- Spring Modulith 2.2 Reference: Working with Application Events — https://docs.spring.io/spring-modulith/reference/events.html
  - A domain event is published via `ApplicationEventPublisher.publishEvent(...)` after state transitions on the aggregate; event listeners decouple the publishing module from consuming modules.
  - `@ApplicationModuleListener` provides after-commit, asynchronous, new-transaction event handling with the publication registry for recovery.
- Spring Framework 7.1 Reference: The IoC Container — Events — https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html
  - `ApplicationEventPublisher.publishEvent(...)` publishes application events; `ApplicationListener` or `@EventListener` methods consume them.
  - `@EventListener` methods can declare event types, and Spring's event infrastructure supports generics and asynchronous execution when enabled.
- Spring Framework 7.1 Reference: Transaction-bound Events — https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html
  - `@TransactionalEventListener` binds listener execution to a transaction phase (`BEFORE_COMMIT`, `AFTER_COMMIT`, `AFTER_ROLLBACK`, `AFTER_COMPLETION`); `fallbackExecution = true` runs the listener when no transaction is active.
  - `@TransactionalEventListener` is used by Spring Modulith's `@ApplicationModuleListener` together with transaction and async defaults.
- Spring Data JPA 4.2 Reference: Persisting Entities — https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html
  - `CrudRepository.save(...)` persists a new entity through `EntityManager.persist(...)` or merges an existing entity through `EntityManager.merge(...)`.
  - Repositories are the persistence boundary for an aggregate; mapping between a rich domain model and JPA entities is an application/infrastructure concern.
- Spring Boot 4.2.1 BOM (Maven Central) — https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom
  - Manages Spring Framework 7.1.1, Spring Data JPA 4.2.1, and Hibernate ORM 7.4.18.Final for the lab.

## Books (in-scope locators)

- *Implementing Domain-Driven Design* (Vernon): bounded contexts, context maps, aggregates, value objects, domain events, repositories, and application services.
- *Domain-Driven Design* (Evans): ubiquitous language, strategic design, context mapping patterns, and tactical building blocks.
- *Learning Domain-Driven Design* (Khononov): subdomains, bounded contexts, context integration, and architecture coupling.
- *Software Architecture: The Hard Parts*: decomposition and data ownership trade-offs around bounded contexts.

## Lab evidence (`code/java-architecture/`, 2026-12-23)

- `lending` module implements DDD tactical patterns: value objects `BookId`, `MemberId`, `LoanPeriod`; aggregate `Loan` with `borrow`, `renew`, `returnBook`, overdue rule, `pullDomainEvents()`; events `BookBorrowed` and `BookReturned`; repository port `LoanRepository`; application service `LoanService` (`@Service`, `@Transactional`); JPA adapter `JpaLoanRepository` with `LoanEntity` and `LoanEntityRepository`.
- `LoanTest` (6 tests): borrow due date/events and pull clearing; renew within 30-day maximum and rejection beyond; returned-loan guard for renew/return; return-date invariant; overdue rule; value-object validation.
- `LoanPersistenceTest` (2 tests): JPA adapter round-trip of borrow/return state without replaying domain events on restore.
- `order` module publishes `OrderPlaced` inside its transaction; `inventory` reacts through `@ApplicationModuleListener`, demonstrating cross-module eventual consistency.
- Whole lab: `./gradlew --no-daemon test build` passes 41 tests on Java 27 / Spring Boot 4.2.1 / Spring Modulith 2.2.0.
