---
id: 09.modular-monolith-and-spring-modulith
title: Modular Monolith and Spring Modulith
part: 09-architecture
chapter: 1
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  spring-modulith: "2.2.0"
  archunit: "1.5.1"
sources:
  - id: spring-modulith-docs
    type: official
    locator: "Spring Modulith Reference Documentation"
    url: "https://docs.spring.io/spring-modulith/reference/index.html"
  - id: spring-modulith-2-2-fundamentals
    type: official
    locator: "Spring Modulith 2.2 Reference: Fundamentals"
    url: "https://docs.spring.io/spring-modulith/reference/fundamentals.html"
  - id: spring-modulith-2-2-verification
    type: official
    locator: "Spring Modulith 2.2 Reference: Verifying Application Module Structure"
    url: "https://docs.spring.io/spring-modulith/reference/verification.html"
  - id: spring-modulith-2-2-events
    type: official
    locator: "Spring Modulith 2.2 Reference: Working with Application Events"
    url: "https://docs.spring.io/spring-modulith/reference/events.html"
  - id: spring-modulith-2-2-testing
    type: official
    locator: "Spring Modulith 2.2 Reference: Integration Testing Application Modules"
    url: "https://docs.spring.io/spring-modulith/reference/testing.html"
  - id: spring-modulith-2-2-documentation
    type: official
    locator: "Spring Modulith 2.2 Reference: Documenting Application Modules"
    url: "https://docs.spring.io/spring-modulith/reference/documentation.html"
  - id: spring-modulith-2-2-production-ready
    type: official
    locator: "Spring Modulith 2.2 Reference: Production-ready Features"
    url: "https://docs.spring.io/spring-modulith/reference/production-ready.html"
  - id: spring-modulith-2-2-bom-metadata
    type: official
    locator: "Spring Modulith BOM Maven metadata"
    url: "https://repo1.maven.org/maven2/org/springframework/modulith/spring-modulith-bom/maven-metadata.xml"
  - id: archunit-userguide
    type: official
    locator: "ArchUnit User Guide"
    url: "https://www.archunit.org/userguide/html/000_Index.html"
  - id: packet-09-modular-monolith-and-spring-modulith
    type: internal
    locator: "sources/excerpts/09-modular-monolith-and-spring-modulith.md"
prerequisites:
  - 02.spring-7-1-boot-4-2-overview
related:
  - 09.hexagonal-and-clean-architecture
  - 09.microservices-boundaries
  - 08.testing-strategy
tags:
  - architecture
  - modulith
  - modular-monolith
---

# Modular Monolith and Spring Modulith

> **TL;DR.** A modular monolith is one deployable Spring Boot application with enforced module boundaries: each business module exposes a small public API in its base package and hides implementation in `internal` sub-packages. Spring Modulith 2.2.0 verifies cycles and illegal internal access in tests, records transactional cross-module events in a publication registry, and generates module documentation from the same model.

## 1. Why it matters / mental model

A codebase can become hard to change without ever becoming microservices. The common failure is a layered monolith where controllers call repositories from every feature: every table becomes shared state and every feature change touches every package. A modular monolith keeps one deployment, one local transaction boundary, and one build, while making business boundaries explicit and testable.

Spring Modulith defines an application module as a unit of functionality with a public API (Spring beans and published application events) and internal implementation that other modules must not access [Fundamentals](https://docs.spring.io/spring-modulith/reference/fundamentals.html). In the package-based simple-module model, the base package is the API and sub-packages are internal. A module can optionally declare `allowedDependencies` and named interfaces; an open module exposes its internals deliberately.

Mental model:

```text
one Spring Boot application
  module catalog   -> public API: CatalogService, CatalogBook; internal: entity, repository
  module order     -> public API: OrderService, OrderPlaced; internal: entity, repository
  module inventory -> public API: InventoryService; internal: listener, stock entity
         inventory listens to order.OrderPlaced asynchronously
  verify() in CI   -> no cycles, no cross-module internal access, allowed deps only
  publication log  -> every transactional event listener has a durable completion record
  Documenter       -> C4/UML diagrams + module canvases generated from code
```

Learning outcomes:

- lay out package-based Spring Modulith modules with public APIs and hidden internals;
- enforce module boundaries with `ApplicationModules.of(...).verify()` and explicit dependency tests;
- publish domain events across modules and handle them with transactional listeners and the publication registry;
- test asynchronous module interaction with `@ApplicationModuleTest` and `Scenario`;
- generate PlantUML component diagrams and module canvases from the verified module model;
- decide when a module boundary is ready for service extraction.

## 2. How it works (deep dive)

**Module structure and visibility.** A simple module's base package contains the types other modules may use: service interfaces, read models, and event records. Implementation types live in sub-packages such as `internal`, and Spring Modulith verification rejects any reference to those types from other modules [Verification](https://docs.spring.io/spring-modulith/reference/verification.html). This turns package conventions into a compile-time-and-test-time contract: a caller cannot import `order.internal.OrderEntity`, and a developer gets a failing test instead of an architecture drift report later.

**Verification.** `ApplicationModules.of(ArchitectureApplication.class).verify()` checks three core properties [Verification](https://docs.spring.io/spring-modulith/reference/verification.html):

1. no cycles between application modules;
2. other modules reference only the base package API, not internal sub-packages;
3. when `@ApplicationModule(allowedDependencies = ...)` is present, only those module dependencies are permitted.

`detectViolations()` returns a `Violations` object with `hasViolations()`, `getMessages()`, and `throwIfPresent()` so a test can assert both the failure and the message. `VerificationOptions.defaults().withAdditionalVerifications(...)` adds custom rules, and jMolecules ArchUnit rules integrate automatically when jMolecules is on the classpath. ArchUnit can supplement Modulith verification with general rules such as package dependency cycles, layered architecture, and custom domain rules [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html).

**Cross-module events.** Modules interact through events instead of direct calls. `ApplicationEventPublisher.publishEvent(...)` publishes an event in the publisher's transaction; a consumer annotated with `@ApplicationModuleListener` gets a shortcut for `@Async`, `@TransactionalEventListener`, and `@Transactional(propagation = REQUIRES_NEW)` [Events](https://docs.spring.io/spring-modulith/reference/events.html). The listener therefore runs asynchronously after commit in a new transaction, which decouples module latency and rollback behavior while requiring eventual-consistency thinking.

**Transactional event publication registry.** For transactional event listeners, Spring Modulith persists a publication entry as part of the publisher's transaction and marks it complete after the listener succeeds [Events](https://docs.spring.io/spring-modulith/reference/events.html). `spring-modulith-starter-jpa` supplies the JPA-backed registry. A listener failure leaves an incomplete publication that can be resubmitted through `IncompleteEventPublications`; `CompletedEventPublications` exposes completed entries and cleanup; 2.2 models publication states including `PUBLISHED`, `PROCESSING`, `COMPLETED`, `FAILED`, `RESUBMITTED`, and `ABANDONED`, with `FailedEventPublications` resubmission helpers.

**Completion modes.** `spring.modulith.events.completion-mode` defaults to `UPDATE`; setting it to `DELETE` removes completed publications instead of marking them completed [Events](https://docs.spring.io/spring-modulith/reference/events.html). `UPDATE` keeps an audit trail and supports the standard completion query model; `DELETE` bounds table growth for high-volume deployments; 2.2 also supports an `ARCHIVE` completion mode for moving completed records out of the active table. A production application chooses based on audit/retention requirements and adds a purge policy for old records.

**Event externalization.** In-process events can later reach external systems: annotate selected event types with `@Externalized`, choose a broker routing target, and add a broker-specific artifact (Kafka, AMQP, JMS, or Spring Messaging are supported) [Events](https://docs.spring.io/spring-modulith/reference/events.html). Externalization is selective; not every internal event belongs in a broker topic.

**Documentation as code.** `Documenter` reads the verified module model and generates C4/UML component diagrams and an Application Module Canvas listing Spring beans, aggregate roots, events published and listened to, and configuration properties [Documentation](https://docs.spring.io/spring-modulith/reference/documentation.html). Methods include `writeModulesAsPlantUml()`, `writeIndividualModulesAsPlantUml()`, `writeModuleCanvases()`, `writeDocumentation()`, and `writeAggregatingDocument()`. Generating these in a test keeps diagrams aligned with code and avoids stale hand-maintained architecture slides.

**Module testing.** `@ApplicationModuleTest` bootstraps a module in isolation or with dependencies using `STANDALONE`, `DIRECT_DEPENDENCIES`, or `ALL_DEPENDENCIES` [Testing](https://docs.spring.io/spring-modulith/reference/testing.html). The `Scenario` API solves asynchronous transactional event tests: `stimulate(...)` runs the trigger, and `andWaitForStateChange(...)` or `andWaitForEventOfType(...).toArrive()` waits for the observable effect instead of using sleeps. `PublishedEvents` can also be injected to assert events published during an operation.

**Runtime and production support.** Spring Modulith exposes architectural information through a Spring Boot actuator endpoint and observes module interaction through metrics and traces [Production-ready](https://docs.spring.io/spring-modulith/reference/production-ready.html). This makes the module model usable during operations, not only in tests: an operator can inspect module structure, and dashboards can show which modules interact and how often.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Modulith 2.2.0 / ArchUnit 1.5.1)

The lab module `code/java-architecture/` is a Book Commerce modular monolith with five modules: `catalog`, `order`, `inventory`, `lending`, and `hexagonal`. Maven Central metadata lists Spring Modulith 2.2.0 as the current release [BOM metadata](https://repo1.maven.org/maven2/org/springframework/modulith/spring-modulith-bom/maven-metadata.xml), and the lab runs on Java 27 and the Spring Boot 4.2.1 BOM. Gradle wires the module:

```kotlin
dependencyManagement {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:4.2.1")
        mavenBom("org.springframework.modulith:spring-modulith-bom:2.2.0")
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.modulith:spring-modulith-starter-jpa")
    runtimeOnly("com.h2database:h2")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.modulith:spring-modulith-starter-test")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.5.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
```

A simple module exposes its API in the base package and keeps implementation inside `internal`:

```java
// catalog/CatalogService.java — public API
public interface CatalogService {
    CatalogBook register(CatalogBook book);
    Optional<CatalogBook> findByIsbn(String isbn);
}

// catalog/internal/JpaCatalogService.java — hidden implementation
@Service
class JpaCatalogService implements CatalogService {
    private final CatalogRepository repository;
    // ...
}
```

The order module publishes `OrderPlaced` inside its transaction. The inventory module listens through `@ApplicationModuleListener` and declares that `order` is its only allowed module dependency:

```java
@ApplicationModule(allowedDependencies = "order")
package atlas.architecture.inventory;

@Component
class OrderPlacedListener {
    private final StockRepository repository;

    @ApplicationModuleListener
    void on(OrderPlaced event) {
        StockEntity stock = repository.findByIsbn(event.isbn()).orElseThrow();
        stock.reserve(event.quantity());
        repository.save(stock);
    }
}
```

Application properties configure the registry and disable open-in-view for explicit transaction boundaries:

```properties
spring.application.name=java-architecture
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.open-in-view=false
spring.modulith.events.completion-mode=delete
```

`ArchitectureApplication` is annotated with `@SpringBootApplication` and `@EnableAsync` so the asynchronous module listener uses Spring's task execution. Verification runs as a normal JUnit test:

```java
ApplicationModules modules = ApplicationModules.of(ArchitectureApplication.class);
modules.verify();
assertThat(modules.detectViolations().hasViolations()).isFalse();
```

An illegal-dependency fixture in a separate root package (`atlas.archsample`) demonstrates that verification catches real mistakes: two modules call each other through internal types, and `detectViolations()` reports both a cycle and a `non-exposed type` access. `ConsumerBoundaryTest` adds ArchUnit rules that no class outside a module accesses that module's `internal` package.

Asynchronous integration tests use `@ApplicationModuleTest` with `Scenario`:

```java
@ApplicationModuleTest(
        mode = ApplicationModuleTest.BootstrapMode.DIRECT_DEPENDENCIES,
        extraIncludes = "order")
class ModuleEventsIntegrationTest {
    @Autowired OrderService orders;
    @Autowired InventoryService inventory;

    @Test
    void orderPlacementReservesStockThroughModuleListener(Scenario scenario) {
        String isbn = "9780000000101";
        inventory.receive(isbn, 10);

        scenario.stimulate(() -> orders.place(isbn, 2))
                .andWaitForStateChange(() -> inventory.stockFor(isbn))
                .andVerify(stock -> assertThat(stock).isEqualTo(8));
    }
}
```

Documentation is generated in a test with `Documenter`:

```java
new Documenter(modules, Documenter.Options.defaults()
                .withOutputFolder("build/modulith-docs"))
        .writeModulesAsPlantUml()
        .writeIndividualModulesAsPlantUml()
        .writeModuleCanvases();
```

The test reads the generated files and checks that diagrams/canvases exist and mention the module names and `OrderPlaced`; generated output stays in `build/` and is not committed.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / artifact | What it provides |
|---|---|---|
| Simple application modules | Base package API + internal sub-packages | Public beans/events and hidden implementation [Fundamentals](https://docs.spring.io/spring-modulith/reference/fundamentals.html) |
| Module verification | `ApplicationModules.verify()`, `detectViolations()` | Cycle check, internal access check, `allowedDependencies`, `Violation` messages [Verification](https://docs.spring.io/spring-modulith/reference/verification.html) |
| Explicit dependencies | `@ApplicationModule(allowedDependencies = ...)` | Rejects undeclared module dependencies [Verification](https://docs.spring.io/spring-modulith/reference/verification.html) |
| Event listeners | `@ApplicationModuleListener` | Shortcut for `@Async` + `@TransactionalEventListener` + `@Transactional(REQUIRES_NEW)` [Events](https://docs.spring.io/spring-modulith/reference/events.html) |
| Publication registry | `spring-modulith-starter-jpa`, `EventPublication` | Durable publication entries, `COMPLETED`/`FAILED`/`ABANDONED` states, resubmission APIs [Events](https://docs.spring.io/spring-modulith/reference/events.html) |
| Completion mode | `spring.modulith.events.completion-mode` | `UPDATE` default or `DELETE` completed entries [Events](https://docs.spring.io/spring-modulith/reference/events.html) |
| Event externalization | `@Externalized` + broker artifact | Route selected events to Kafka, AMQP, JMS, or Spring Messaging [Events](https://docs.spring.io/spring-modulith/reference/events.html) |
| Module tests | `@ApplicationModuleTest`, `Scenario`, `PublishedEvents` | Isolated module bootstrap and async event/state assertions [Testing](https://docs.spring.io/spring-modulith/reference/testing.html) |
| Documentation | `Documenter` | PlantUML/C4 diagrams and module canvases [Documentation](https://docs.spring.io/spring-modulith/reference/documentation.html) |
| Operations | Actuator endpoint, metrics, traces | Inspect module architecture and observe module interaction [Production-ready](https://docs.spring.io/spring-modulith/reference/production-ready.html) |

## 5. Alternatives and trade-offs

- **Modular monolith vs microservices:** a modular monolith keeps one deployment, local transactions, and simple operations while enforcing boundaries in code; microservices add independent deployment and scaling at the cost of network calls, contract versioning, distributed data consistency, and platform operations. Start with a modular monolith until an independent team, scaling, compliance, or release driver justifies extraction.
- **Spring Modulith verification vs ArchUnit only:** ArchUnit is a general architecture test toolkit and can express layered, onion, cycle, and custom rules [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html). Spring Modulith understands application modules, events, allowed dependencies, and documentation generation [Verification](https://docs.spring.io/spring-modulith/reference/verification.html). Use Modulith for module semantics and ArchUnit for additional package/layer rules; both run as fast JUnit tests.
- **In-process events vs message broker:** in-process events avoid broker operations and keep a single deployment; a broker adds decoupling and durability across processes but adds delivery semantics, schema evolution, consumer groups, and monitoring. Spring Modulith's publication registry closes the reliability gap for in-process transactional listeners, and `@Externalized` provides a path to a broker when needed [Events](https://docs.spring.io/spring-modulith/reference/events.html).
- **Strict API vs open modules:** strict simple modules prevent accidental coupling but require mapping between public read models and internal entities. Open modules or named interfaces reduce mapping overhead for small modules but expose more types; keep simple modules strict by default and open only deliberately.
- **Completion mode `UPDATE` vs `DELETE`:** `UPDATE` preserves a completion record for audit and queries; `DELETE` keeps the table small. Choose `UPDATE` when completion history is required, otherwise `DELETE` plus monitoring of incomplete publications.
- **Generated documentation vs hand-written diagrams:** generated diagrams stay aligned with code and cost one test; hand-written diagrams can include context that code cannot express but drift unless reviewed. Generate module diagrams and write ADRs/canvases for decisions and external context.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| A product with clear business capabilities and a small-to-medium team | Modular monolith with Spring Modulith verification | Splitting into services before boundaries are stable |
| A feature needs data from another module | Public API call or event from the owning module | Importing another module's entity or repository |
| Cross-module side effect with eventual consistency | Event + `@ApplicationModuleListener` + publication registry | Direct synchronous call chain across many modules |
| A module must depend only on named modules | `@ApplicationModule(allowedDependencies = ...)` | Relying on code review alone |
| Asynchronous listener test | `@ApplicationModuleTest` + `Scenario` state/event waits | `Thread.sleep` or polling loops |
| Module diagrams for docs | `Documenter` in a test | Hand-maintained diagrams that drift |
| Module needs independent scaling/ownership | Extract behind API/event contract; see Volume 09 chapter 5 | Extraction without a data/contract/operations plan |
| Event table growth needs control | `DELETE` completion mode or a purge job for `UPDATE` | Leaving unbounded publication rows |

## 7. Production checklist

- [ ] Every module has a business capability, owner, public API package, and internal implementation package.
- [ ] `ApplicationModules.verify()` runs in CI for every module change.
- [ ] Explicit module dependencies are declared where the dependency direction matters.
- [ ] Cross-module interaction uses public APIs or events; no cross-module entity/repository access.
- [ ] Transactional event listeners use `@ApplicationModuleListener` or explicit transactional event semantics.
- [ ] Event publication completion mode is chosen and monitored; incomplete/failed publications have an operational path.
- [ ] Event externalization uses `@Externalized` only for events intended for external consumers.
- [ ] Asynchronous integration tests wait for observable state/events instead of sleeping.
- [ ] Module diagrams and canvases are generated from code and reviewed for stale decisions.
- [ ] Module boundaries are documented as extraction seams with data ownership and contracts.

## 8. Pitfalls

1. **Modules in name only:** putting everything in the base package or declaring a module open without reason. Keep implementation in `internal` sub-packages and verify with `verify()`.
2. **Bypassing the event boundary:** injecting another module's repository/entity "temporarily" creates hidden coupling and undoes modularity. Use the owner's public API or an event.
3. **Assuming after-commit listeners are synchronous:** `@ApplicationModuleListener` is asynchronous; callers must not expect the side effect to be visible immediately. Make state observable and test with `Scenario` waits.
4. **Losing listener failures:** a plain after-commit listener leaves no record on failure. Use the publication registry and monitor incomplete publications.
5. **Unbounded publication table:** keeping every completed publication forever increases storage and cleanup cost. Choose a completion/purge policy.
6. **Cyclic module dependencies:** mutual calls or mutual event consumption create cycles that verification rejects. Break cycles with an event, a shared explicit contract, or by merging modules.
7. **Stale architecture diagrams:** diagrams updated only during reviews diverge from code. Generate them from the verified module model in a test.

## 9. Verified example

Path: `code/java-architecture/` — run `./gradlew --no-daemon test build`.

- `ModularMonolithTest` (5 tests): verifies the module arrangement, checks the five modules (`catalog`, `inventory`, `lending`, `order`, `hexagonal`), asserts `inventory` allows only `order`, checks the listened-to event model, and generates/asserts PlantUML and canvas files under `build/modulith-docs`.
- `ModulithViolationTest` (2 tests): the `atlas.archsample` fixture produces `Cycle detected` and `non-exposed type` violations; `verify()` throws `Violations`.
- `ConsumerBoundaryTest` (4 ArchUnit rules): no class outside each module accesses that module's `internal` package.
- `ModuleEventsIntegrationTest` (2 tests): `@ApplicationModuleTest` + `Scenario` verifies stock reservation and `OrderPlaced` arrival.
- `ModuleEventsRegistryTest` (1 test): with `completion-mode=update`, `OrderPlaced` is recorded and completed in the JPA publication registry.
- `ModuleEventsCleanupTest` (1 test): with the lab's default `completion-mode=delete`, completed publications are removed after listener success.
- The full lab passes 41 tests on Java 27, Spring Boot 4.2.1, Spring Modulith 2.2.0, and ArchUnit 1.5.1.

## 10. Self-check

1. What is the difference between a module's public API and its internal package in Spring Modulith?
2. Which violations does `ApplicationModules.verify()` detect, and how do you assert them?
3. What transaction and execution semantics does `@ApplicationModuleListener` combine?
4. What problem does the event publication registry solve, and what are the completion modes?
5. How do `@ApplicationModuleTest`, `Scenario`, and `Documenter` support module testing and documentation?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Modulith Reference Documentation](https://docs.spring.io/spring-modulith/reference/index.html) | official | Overview and navigation | 2026-12-23 |
| 2 | [Spring Modulith 2.2: Fundamentals](https://docs.spring.io/spring-modulith/reference/fundamentals.html) | official | Module API, internals, allowed dependencies | 2026-12-23 |
| 3 | [Spring Modulith 2.2: Verifying Application Module Structure](https://docs.spring.io/spring-modulith/reference/verification.html) | official | `verify()`, `detectViolations()`, violation checks | 2026-12-23 |
| 4 | [Spring Modulith 2.2: Working with Application Events](https://docs.spring.io/spring-modulith/reference/events.html) | official | Listeners, publication registry, completion mode, externalization | 2026-12-23 |
| 5 | [Spring Modulith 2.2: Integration Testing Application Modules](https://docs.spring.io/spring-modulith/reference/testing.html) | official | `@ApplicationModuleTest`, `Scenario`, `PublishedEvents` | 2026-12-23 |
| 6 | [Spring Modulith 2.2: Documenting Application Modules](https://docs.spring.io/spring-modulith/reference/documentation.html) | official | `Documenter`, PlantUML/C4, module canvas | 2026-12-23 |
| 7 | [Spring Modulith 2.2: Production-ready Features](https://docs.spring.io/spring-modulith/reference/production-ready.html) | official | Actuator endpoint, metrics, traces | 2026-12-23 |
| 8 | [Spring Modulith BOM Maven metadata](https://repo1.maven.org/maven2/org/springframework/modulith/spring-modulith-bom/maven-metadata.xml) | official | Spring Modulith 2.2.0 version | 2026-12-23 |
| 9 | [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html) | official | Supplementary architecture rules | 2026-12-23 |
| 10 | `sources/excerpts/09-modular-monolith-and-spring-modulith.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-architecture/`), and verification record.
