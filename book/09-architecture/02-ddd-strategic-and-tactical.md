---
id: 09.ddd-strategic-and-tactical
title: "DDD: Strategic and Tactical Patterns"
part: 09-architecture
chapter: 2
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-modulith: "2.2.0"
  spring-data-jpa: "4.2.1"
sources:
  - id: spring-modulith-2-2-fundamentals
    type: official
    locator: "Spring Modulith 2.2 Reference: Fundamentals"
    url: "https://docs.spring.io/spring-modulith/reference/fundamentals.html"
  - id: spring-modulith-2-2-events
    type: official
    locator: "Spring Modulith 2.2 Reference: Working with Application Events"
    url: "https://docs.spring.io/spring-modulith/reference/events.html"
  - id: spring-framework-7-1-context-events
    type: official
    locator: "Spring Framework 7.1 Reference: The IoC Container — Events"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html"
  - id: spring-framework-7-1-transaction-event-listener
    type: official
    locator: "Spring Framework 7.1 Reference: Transaction-bound Events"
    url: "https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html"
  - id: spring-data-jpa-4-2-entity-persistence
    type: official
    locator: "Spring Data JPA 4.2 Reference: Persisting Entities"
    url: "https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html"
  - id: packet-09-ddd-strategic-and-tactical
    type: internal
    locator: "sources/excerpts/09-ddd-strategic-and-tactical.md"
prerequisites:
  - 09.modular-monolith-and-spring-modulith
related:
  - 03.transactions-and-locking
  - 09.hexagonal-and-clean-architecture
  - 05.event-driven-patterns
tags:
  - architecture
  - ddd
  - domain-modeling
---

# DDD: Strategic and Tactical Patterns

> **TL;DR.** Strategic DDD divides a large domain into bounded contexts with explicit language and integration contracts; tactical DDD keeps each context's model expressive with value objects, aggregates that guard invariants, domain events, repository ports, and application services. In Spring, map rich domain objects to JPA entities in the infrastructure layer and publish cross-module events through the module API, using Spring Modulith's transactional event handling for integration.

## 1. Why it matters / mental model

Most long-term cost in backend systems comes from business logic scattered across controllers, services, and SQL queries. Different teams use the same word for different things ("order" as a purchase, a shipment, or a line item), and one change touches unrelated features because data and rules are shared. DDD addresses both problems: strategic design chooses boundaries and shared language; tactical design puts rules and state transitions inside a model that protects invariants.

Strategic DDD asks: what are the subdomains, which bounded context owns each model, and how do contexts integrate? Tactical DDD asks: inside one bounded context, what are the entities, value objects, aggregate roots, domain events, repositories, and application services? Spring Modulith gives these boundaries a home: a module's public API and events are its contract, and its internal packages hold implementation [Spring Modulith Fundamentals](https://docs.spring.io/spring-modulith/reference/fundamentals.html).

Mental model:

```text
Strategic DDD
  subdomain -> bounded context -> ubiquitous language -> context map
  integration: shared kernel (costly), customer/supplier, conformist,
               anticorruption layer, open host service, published language

Tactical DDD inside one bounded context
  aggregate root  -> guards invariants, emits domain events
  value object    -> immutable, validated, no identity
  repository port -> collection-like persistence boundary for aggregates
  application svc -> orchestration + transaction boundary
  domain event    -> fact that other modules/contexts react to
```

Learning outcomes:

- identify bounded contexts and choose integration patterns deliberately;
- build aggregates with invariants, identity, and domain events;
- model validated immutable value objects;
- separate the domain model from JPA entities with an adapter;
- publish and consume domain events with Spring and Spring Modulith;
- test domain behavior with fast unit tests and persistence mapping with integration tests.

## 2. How it works (deep dive)

**Strategic design: subdomains and bounded contexts.** A subdomain is a problem area; a bounded context is a boundary within which a particular model and ubiquitous language are consistent. The same business term can mean different things in different contexts, so each context defines its own model and does not silently share entities. A context map records relationships and integration direction: partnership, shared kernel, customer/supplier, conformist, anticorruption layer (ACL), open host service, and published language. Prefer explicit contracts (events or versioned APIs) between contexts; use an ACL when an external model would otherwise leak into yours.

**Ubiquitous language.** Name classes, methods, events, and tests with domain terms that domain experts recognize. In the lab, `Loan.borrow(...)`, `Loan.renew(...)`, `Loan.returnBook(...)`, `BookBorrowed`, and `BookReturned` express library lending directly. Code that says `setStatus(3)` hides the rule; code that says `renew(newDueOn)` exposes the invariant.

**Entities and value objects.** Entities have identity that continues across state changes; value objects are immutable and defined by their values. Validation belongs in value-object constructors and aggregate methods: an ISBN must have 13 digits, a member ID must be positive, a loan period must not exceed 30 days. Value objects remove primitive obsession and make invalid states unrepresentable.

**Aggregates and invariants.** An aggregate is a consistency boundary: one aggregate root controls all changes inside the boundary, and one transaction changes one aggregate instance. Keep references between aggregates by ID, not direct object graphs. In the lab, `Loan` is the aggregate root; `LoanPeriod` is an immutable value object; `Loan.borrow`, `Loan.renew`, and `Loan.returnBook` enforce rules (cannot renew a returned loan, cannot return before borrow date, due date is borrow date plus 14 days, maximum renew window is 30 days). `pullDomainEvents()` returns and clears pending events so the application layer can publish them exactly once.

**Domain events.** A domain event records a fact that happened in the domain, such as `BookBorrowed` or `BookReturned`. Spring's `ApplicationEventPublisher.publishEvent(...)` publishes it; consumers use `ApplicationListener` or `@EventListener` methods [Spring Framework Events](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html). For cross-module integration, Spring Modulith recommends publishing events after aggregate state transitions and consuming them through transactional listeners [Spring Modulith Events](https://docs.spring.io/spring-modulith/reference/events.html). `@TransactionalEventListener` binds execution to a transaction phase (`BEFORE_COMMIT`, `AFTER_COMMIT`, `AFTER_ROLLBACK`, `AFTER_COMPLETION`) and `fallbackExecution = true` runs without an active transaction [Transaction-bound Events](https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html); `@ApplicationModuleListener` adds asynchronous, after-commit, new-transaction defaults and the publication registry [Spring Modulith Events](https://docs.spring.io/spring-modulith/reference/events.html).

**Repositories and application services.** A repository is a collection-like port for retrieving and storing aggregates. Keep the domain model free of JPA annotations when it is valuable: `LoanRepository` is the port in the `lending` base package; `JpaLoanRepository` in `lending.internal` maps `Loan` to `LoanEntity` and delegates to `LoanEntityRepository`. Spring Data JPA's `CrudRepository.save(...)` persists a new entity through `EntityManager.persist(...)` or merges an existing entity through `EntityManager.merge(...)` [Spring Data JPA Persisting Entities](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html). `LoanService` is the application service and transaction boundary: `@Service` and `@Transactional`, it loads the aggregate, invokes domain behavior, saves it, and publishes events.

**Mapping to Spring.** The application service translates domain results to public read models (for example `OrderView`), and the module's public package exposes interfaces/records rather than entities. This keeps the API stable when persistence changes and lets the module be extracted later. For simple CRUD modules such as `catalog`, using the JPA entity directly inside the module is acceptable as long as the entity stays in `internal` and the public API exposes records/interfaces.

**Testing DDD code.** Test aggregates and value objects without Spring: fast tests for invariants, state transitions, and emitted events. Test repository adapters with the real persistence stack (or a slice) to catch mapping errors, and test event integration with `Scenario` to handle asynchronous/transactional behavior. In the lab, `LoanTest` is a plain JUnit test; `LoanPersistenceTest` boots the application context and round-trips borrow/return through JPA.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Data JPA 4.2.1 / Spring Modulith 2.2.0)

The lab's `lending` module models a library loan with value objects and an aggregate:

```java
// lending/LoanPeriod.java — value object
public record LoanPeriod(LocalDate borrowedOn, LocalDate dueOn) {
    public static final int DEFAULT_LOAN_DAYS = 14;
    public static final int MAX_LOAN_DAYS = 30;

    public LoanPeriod {
        if (borrowedOn == null || dueOn == null) {
            throw new IllegalArgumentException("Borrow and due dates are required");
        }
        if (dueOn.isBefore(borrowedOn)) {
            throw new IllegalArgumentException("Due date must not be before borrow date");
        }
        if (dueOn.isAfter(borrowedOn.plusDays(MAX_LOAN_DAYS))) {
            throw new IllegalArgumentException("Loan period must not exceed 30 days");
        }
    }
}

// lending/Loan.java — aggregate root
public class Loan {
    private final Long id;
    private final BookId bookId;
    private final MemberId memberId;
    private LoanPeriod period;
    private LocalDate returnedOn;
    private final List<Object> domainEvents = new ArrayList<>();

    public static Loan borrow(BookId bookId, MemberId memberId, LocalDate borrowedOn) {
        Loan loan = new Loan(null, bookId, memberId,
                new LoanPeriod(borrowedOn, borrowedOn.plusDays(LoanPeriod.DEFAULT_LOAN_DAYS)), null);
        loan.domainEvents.add(new BookBorrowed(bookId, memberId,
                loan.period.borrowedOn(), loan.period.dueOn()));
        return loan;
    }

    public void renew(LocalDate newDueOn) {
        if (returnedOn != null) {
            throw new IllegalStateException("Returned loans cannot be renewed");
        }
        this.period = new LoanPeriod(period.borrowedOn(), newDueOn);
    }

    public void returnBook(LocalDate returnedOn) {
        if (returnedOn == null) {
            throw new IllegalArgumentException("Return date is required");
        }
        if (this.returnedOn != null) {
            throw new IllegalStateException("Loan is already returned");
        }
        if (returnedOn.isBefore(period.borrowedOn())) {
            throw new IllegalArgumentException("Return date must not be before borrow date");
        }
        this.returnedOn = returnedOn;
        domainEvents.add(new BookReturned(bookId, memberId, returnedOn));
    }

    public List<Object> pullDomainEvents() {
        List<Object> pulled = List.copyOf(domainEvents);
        domainEvents.clear();
        return pulled;
    }
}
```

The repository port stays in the module API and the JPA adapter is internal:

```java
// lending/LoanRepository.java — port
public interface LoanRepository {
    Loan save(Loan loan);
    Optional<Loan> findById(Long id);
}

// lending/LoanService.java — application service
@Service
@Transactional
public class LoanService {
    private final LoanRepository loans;
    private final ApplicationEventPublisher events;

    public Loan borrow(String isbn, Long memberId, LocalDate borrowedOn) {
        Loan loan = Loan.borrow(new BookId(isbn), new MemberId(memberId), borrowedOn);
        Loan saved = loans.save(loan);
        publish(saved);
        return saved;
    }

    private void publish(Loan loan) {
        loan.pullDomainEvents().forEach(events::publishEvent);
    }
}
```

Cross-module integration uses an event and an asynchronous transactional listener. The order module publishes `OrderPlaced` after saving its aggregate; the inventory module reacts in its own transaction [Spring Modulith Events](https://docs.spring.io/spring-modulith/reference/events.html):

```java
events.publishEvent(new OrderPlaced("order-" + saved.getId(), isbn, quantity));

// inventory/internal/OrderPlacedListener.java
@ApplicationModuleListener
void on(OrderPlaced event) {
    StockEntity stock = repository.findByIsbn(event.isbn()).orElseThrow();
    stock.reserve(event.quantity());
    repository.save(stock);
}
```

If an event needs to cross a process boundary, annotate it with `@Externalized` and add a broker-specific artifact; keep internal-only events unannotated so they stay in-process [Spring Modulith Events](https://docs.spring.io/spring-modulith/reference/events.html).

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / artifact | What it provides |
|---|---|---|
| Spring events | `ApplicationEventPublisher`, `@EventListener` | In-process publish/subscribe with typed events [Framework Events](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html) |
| Transaction-bound listeners | `@TransactionalEventListener` | Listener execution bound to transaction phases and optional fallback [Transaction-bound Events](https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html) |
| Module event shortcut | `@ApplicationModuleListener` | Async, after-commit, new transaction, publication-registry integration [Spring Modulith Events](https://docs.spring.io/spring-modulith/reference/events.html) |
| Event publication registry | `spring-modulith-starter-jpa` | Durable event records and resubmission/cleanup APIs [Spring Modulith Events](https://docs.spring.io/spring-modulith/reference/events.html) |
| Spring Data JPA persistence | `CrudRepository.save(...)` | Persist/merge through `EntityManager` [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html) |
| Modulith module API | Base package API + `internal` | Exposes read models/services and hides entities/adapters [Spring Modulith Fundamentals](https://docs.spring.io/spring-modulith/reference/fundamentals.html) |
| Spring Modulith version | 2.2.0 | Current BOM line used by the Java 27 / Boot 4.2.1 lab |

## 5. Alternatives and trade-offs

- **Rich domain model vs anemic CRUD model:** a rich model centralizes invariants and is easier to test, but requires mapping and more classes. An anemic model is quick for simple CRUD but lets invalid states leak. Use rich aggregates for complex rules (`Loan`, `Order`) and simple internal entities for CRUD modules (`Catalog`).
- **Domain model separated from JPA entity vs annotated entity as domain model:** separation keeps domain code framework-free and makes persistence details optional; annotation coupling reduces mapping code and is pragmatic for simple modules. Keep JPA annotations out of domain packages when you want framework independence and ArchUnit enforcement.
- **One aggregate per transaction vs multi-aggregate transaction:** one aggregate keeps boundaries clear and scales; changing multiple aggregates in one transaction couples them and complicates later extraction. Use domain events/eventual consistency for side effects across aggregates.
- **In-process domain events vs direct module call:** events decouple modules and allow multiple consumers, but are asynchronous when using `@ApplicationModuleListener` and require eventual consistency. Direct calls are simpler for read-only queries and immediate responses.
- **Shared kernel vs published language/ACL:** a shared kernel reduces duplication but couples contexts to one model; an ACL translates an external model at the boundary. Use explicit contracts and avoid letting another context's entities become your model.
- **Domain events vs integration events:** domain events describe facts inside a bounded context; integration events are public contracts between contexts/services. Keep public event records small and versionable; map internal events to integration events when externalization is needed.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Complex business invariants and state transitions | Aggregate root with methods and value objects | Setters and validation scattered in controllers |
| Identity across state changes | Entity with stable ID | Value object for a mutable concept with identity |
| Money, ISBN, date range, quantity rules | Immutable value object | Primitive types and duplicated validation |
| Side effect in another module | Domain event + transactional listener with registry | Cross-module repository/entity access |
| Read model for another module | Public record/DTO in module API | Exposing JPA entities |
| Simple CRUD module | Internal JPA entity + public service/record | Over-modeling every table as an aggregate |
| Persistence for rich aggregate | Repository port + internal JPA adapter | JPA annotations leaking into domain API |
| External system integration | ACL/published language or `@Externalized` event | Sharing the external model directly |

## 7. Production checklist

- [ ] Bounded contexts and context-map relationships are documented and owned.
- [ ] Ubiquitous language appears in code, events, APIs, and tests.
- [ ] Aggregate methods enforce invariants and reject invalid transitions.
- [ ] Value objects validate at construction and are immutable.
- [ ] Repositories return/accept aggregates and stay behind module-internal adapters.
- [ ] Domain events are pulled and published once after state changes.
- [ ] Cross-module events use transactional listeners and the publication registry.
- [ ] Application services define transaction boundaries; reads use read-only transactions where appropriate.
- [ ] Domain tests run without Spring; persistence/event integration tests cover the adapters.
- [ ] External contracts are mapped and versioned separately from internal domain events.

## 8. Pitfalls

1. **Anemic domain model:** entities with only getters/setters move rules into services and allow invalid states. Put state transitions and invariants in aggregate methods.
2. **Leaking JPA entities:** exposing entities in module APIs couples callers to tables and lazy-loading behavior. Expose records/interfaces and keep entities in `internal`.
3. **Publishing events before state commits:** publishing inside a transaction without a transactional listener/registry can notify consumers of data that later rolls back or before commit. Use transactional event handling.
4. **Event replay on reload:** restoring an aggregate from persistence must not re-emit creation events. `Loan.restore(...)` starts with no pending events; `pullDomainEvents()` clears them after publication.
5. **Giant aggregates:** loading a huge object graph in one transaction hurts concurrency and later extraction. Reference other aggregates by ID and use eventual consistency.
6. **Shared kernel by accident:** importing another context's entities or tables couples models. Define a contract (API/event/ACL) and keep ownership clear.
7. **Too many domain primitives:** `String isbn`, `long memberId`, `int days` let invalid values travel everywhere. Wrap them in validating value objects.

## 9. Verified example

Path: `code/java-architecture/` — run `./gradlew --no-daemon test build`.

- `lending` module: value objects `BookId`, `MemberId`, `LoanPeriod`; aggregate `Loan` with `borrow`, `renew`, `returnBook`, `isOverdue`, `pullDomainEvents`; events `BookBorrowed` and `BookReturned`; port `LoanRepository`; application service `LoanService`; JPA adapter `JpaLoanRepository` with `LoanEntity`/`LoanEntityRepository`.
- `LoanTest` (6 tests): borrow creates due date plus 14 days and emits `BookBorrowed`; pull clears events; renew enforces the 30-day maximum; returned loans reject renew/return; return before borrow date is rejected; overdue rule; value-object validation.
- `LoanPersistenceTest` (2 tests): borrow/return round-trip through JPA and restore without event replay.
- Cross-module event flow: `order` publishes `OrderPlaced`; `inventory` reserves stock via `@ApplicationModuleListener`, verified by `ModuleEventsIntegrationTest`, `ModuleEventsRegistryTest`, and `ModuleEventsCleanupTest`.
- The full lab passes 41 tests on Java 27, Spring Boot 4.2.1, Spring Data JPA 4.2.1, and Spring Modulith 2.2.0.

## 10. Self-check

1. What is the difference between a subdomain, a bounded context, and a context map?
2. How do value objects and aggregates protect invariants in the lab's `Loan` model?
3. When should an aggregate emit a domain event, and when is it published?
4. Why keep a repository port separate from the JPA adapter?
5. How do `@EventListener`, `@TransactionalEventListener`, and `@ApplicationModuleListener` differ?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Modulith 2.2: Fundamentals](https://docs.spring.io/spring-modulith/reference/fundamentals.html) | official | Module boundaries as bounded-context home | 2026-12-23 |
| 2 | [Spring Modulith 2.2: Working with Application Events](https://docs.spring.io/spring-modulith/reference/events.html) | official | Event publication, listeners, registry, externalization | 2026-12-23 |
| 3 | [Spring Framework 7.1: The IoC Container — Events](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html) | official | `ApplicationEventPublisher` and listeners | 2026-12-23 |
| 4 | [Spring Framework 7.1: Transaction-bound Events](https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html) | official | Transaction phases and fallback execution | 2026-12-23 |
| 5 | [Spring Data JPA 4.2: Persisting Entities](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html) | official | `save`, persist/merge behavior | 2026-12-23 |
| 6 | `sources/excerpts/09-ddd-strategic-and-tactical.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-architecture/`), and verification record.
