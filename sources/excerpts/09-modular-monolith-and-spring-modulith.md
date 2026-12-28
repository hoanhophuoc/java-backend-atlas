---
id: packet.09.modular-monolith-and-spring-modulith
chapter: 09.modular-monolith-and-spring-modulith
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-framework: "7.1.1", spring-boot: "4.2.1", spring-modulith: "2.2.0", archunit: "1.5.1" }
status: complete
---

# Research Packet: Modular Monolith and Spring Modulith

## Official excerpts (accessed 2026-12-23)

- Spring Modulith 2.2 Reference: Fundamentals — https://docs.spring.io/spring-modulith/reference/fundamentals.html
  - An application module is a unit of functionality with an API exposed to other modules (Spring beans and application events published) and internal implementation components that other modules must not access.
  - Spring Modulith supports package-based simple modules: the module base package is the API, and sub-packages are internal. `@ApplicationModule` can declare allowed dependencies and named interfaces; an open module allows access to internals.
- Spring Modulith 2.2 Reference: Verifying Application Module Structure — https://docs.spring.io/spring-modulith/reference/verification.html
  - `ApplicationModules.of(Application.class).verify()` checks that there are no module cycles, that other modules only access API packages (not internal packages), and optional explicit allowed dependencies.
  - `ApplicationModules.detectViolations(...)` returns `Violations`, which exposes `hasViolations()`, `getMessages()`, and `throwIfPresent()`.
  - `VerificationOptions.defaults().withAdditionalVerifications(...)` adds custom verifications; jMolecules ArchUnit rules are applied automatically when jMolecules is present.
- Spring Modulith 2.2 Reference: Working with Application Events — https://docs.spring.io/spring-modulith/reference/events.html
  - `@ApplicationModuleListener` is a shortcut combining `@Async`, `@TransactionalEventListener`, and `@Transactional(propagation = REQUIRES_NEW)` for the default after-commit, new-transaction, asynchronous listener behavior.
  - The event publication registry persists a publication for transactional event listeners in the publisher transaction and completes it after listener success. `spring-modulith-starter-jpa` provides the JPA-backed registry.
  - `spring.modulith.events.completion-mode` defaults to `UPDATE`; it can be set to `DELETE` to remove completed publications, and 2.2 also supports `ARCHIVE`.
  - `IncompleteEventPublications` exposes resubmission methods; `CompletedEventPublications` exposes completed publications and deletion; 2.2 documents `FAILED`, `RESUBMITTED`, and `ABANDONED` statuses and `FailedEventPublications` resubmission helpers.
  - Event externalization selects events annotated with `@Externalized` and routes them to a broker-specific target; supported broker artifacts exist for Kafka, AMQP, JMS, and Spring Messaging.
- Spring Modulith 2.2 Reference: Integration Testing Application Modules — https://docs.spring.io/spring-modulith/reference/testing.html
  - Place `@ApplicationModuleTest` in a module package or sub-package to bootstrap that module, or use `BootstrapMode.STANDALONE`, `DIRECT_DEPENDENCIES`, or `ALL_DEPENDENCIES` to control module scope.
  - `Scenario` supports `stimulate(...)`, `publish(...)`, `andWaitForStateChange(...)`, `andWaitForEventOfType(...)`, and matching for asynchronous transactional event integration tests.
  - `PublishedEvents` can be injected to assert events published during a test; `spring-modulith-starter-test` provides the test support.
- Spring Modulith 2.2 Reference: Documenting Application Modules — https://docs.spring.io/spring-modulith/reference/documentation.html
  - `Documenter` generates C4/UML component diagrams and Application Module Canvases covering Spring beans, aggregate roots, events published and listened to, and configuration properties.
  - `writeModulesAsPlantUml()`, `writeIndividualModulesAsPlantUml()`, `writeModuleCanvases()`, `writeDocumentation()`, and `writeAggregatingDocument()` generate documentation snippets for Asciidoc.
- Spring Modulith 2.2 Reference: Production-ready Features — https://docs.spring.io/spring-modulith/reference/production-ready.html
  - Spring Modulith exposes architectural information through a Spring Boot actuator endpoint and observes module interaction through metrics and traces.
- Spring Modulith BOM Maven metadata — https://repo1.maven.org/maven2/org/springframework/modulith/spring-modulith-bom/maven-metadata.xml
  - Maven Central metadata lists 2.2.0 as the latest release; Boot 4.2.1 lab resolves Spring Modulith 2.2.0 and Spring Modulith starter JPA/test 2.2.0.

## Books (in-scope locators)

- *Fundamentals of Software Architecture 2e*: architecture characteristics, modularity, coupling/connascence, and trade-off analysis.
- *Software Architecture: The Hard Parts*: decomposition, coupling, data ownership, and ADR-driven trade-offs.
- *Monolith to Microservices*: modular monolith boundaries, extraction seams, and strangler migration patterns.
- *Building Microservices 2e*: service boundaries, independent deployability, and distributed-system costs.

## Lab evidence (`code/java-architecture/`, 2026-12-23)

- Package-based modules: `catalog`, `order`, `inventory`, `lending`, `hexagonal`; public API in each base package, implementation in `internal` sub-packages (and `domain`/`application`/`adapter` for hexagonal).
- `ModularMonolithTest` (5 tests): `ApplicationModules.of(ArchitectureApplication.class).verify()`, expected module names, `inventory` allowed dependency on `order`, listened-to event model, and generated PlantUML/canvas files under `build/modulith-docs`.
- `ModulithViolationTest` (2 tests): fixture in `atlas.archsample` produces `Cycle detected` and `non-exposed type` violations; `verify()` throws `Violations`.
- `ModuleEventsIntegrationTest` (2 tests): `@ApplicationModuleTest` + `Scenario` verifies stock reservation state and `OrderPlaced` arrival.
- `ModuleEventsRegistryTest` (1 test): with completion mode `update`, `OrderPlaced` is persisted as a completed `EventPublication` in the JPA registry.
- `ModuleEventsCleanupTest` (1 test): default lab completion mode `delete` removes completed publications after listener success.
- `ConsumerBoundaryTest` (4 ArchUnit rules): no class outside a module accesses that module's `internal` package.
- Whole lab: `./gradlew --no-daemon test build` passes 41 tests on Java 27 / Spring Boot 4.2.1 / Spring Modulith 2.2.0 / ArchUnit 1.5.1.
