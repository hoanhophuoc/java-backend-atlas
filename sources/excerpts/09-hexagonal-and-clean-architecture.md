---
id: packet.09.hexagonal-and-clean-architecture
chapter: 09.hexagonal-and-clean-architecture
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-framework: "7.1.1", spring-boot: "4.2.1", archunit: "1.5.1" }
status: complete
---

# Research Packet: Hexagonal and Clean Architecture

## Official excerpts (accessed 2026-12-23)

- Alistair Cockburn: Hexagonal Architecture (Ports and Adapters) — https://alistair.cockburn.us/hexagonal-architecture/
  - The application communicates with the outside through ports and adapters; the inside is isolated from external technology so the same use cases can be driven by tests, users, or other systems and connected to different devices or databases.
- The Clean Architecture — https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html
  - The dependency rule says source-code dependencies point inward: inner circles (entities and use cases) know nothing about outer circles (interfaces, adapters, frameworks, and drivers).
  - Interfaces are declared by the inner layer and implemented by outer layers so inner business rules do not depend on frameworks or databases.
- ArchUnit User Guide — https://www.archunit.org/userguide/html/000_Index.html
  - ArchUnit tests architecture rules as JUnit tests using `@AnalyzeClasses` and `@ArchTest`; rules can check layered and onion architecture, package dependencies, cycles, and custom predicates.
  - `onionArchitecture()` defines domain models, domain services, application services, and adapters; `layeredArchitecture()` defines layers and access rules; `slices()` checks dependency cycles.
  - ArchUnit can freeze known violations with `FreezingArchRule` and supports JUnit 5/6 via `archunit-junit5`.
- ArchUnit Maven metadata — https://repo1.maven.org/maven2/com/tngtech/archunit/archunit/maven-metadata.xml
  - Maven Central lists 1.5.1 as the latest release; the lab uses `com.tngtech.archunit:archunit-junit5:1.5.1`.
- Spring Boot 4.2 Reference: Web MVC — https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html
  - `spring-boot-starter-webmvc` provides Spring MVC and embedded server support for the inbound HTTP adapter in the lab.

## Books (in-scope locators)

- *Get Your Hands Dirty on Clean Architecture* (Hombergs): ports and adapters, dependency inversion, mapping between web/persistence models and domain model.
- *Clean Architecture* (Martin): dependency rule, entities/use cases/interface adapters/frameworks, and boundaries.
- *Hexagonal Architecture Explained* (Cockburn, Garrido de Paz): ports, adapters, application boundary, and testing advantages.
- *Implementing Domain-Driven Design*: separating domain model from application services and infrastructure.

## Lab evidence (`code/java-architecture/`, 2026-12-23)

- `hexagonal` module: `domain` (`NotificationRequest`, `NotificationReceipt`) is framework-free; `application` defines outbound port `NotificationSender` and use case `SendNotificationUseCase`; `adapter.out.memory.RecordingNotificationSender` implements the port; `adapter.in.web.NotificationController` + `NotificationExceptionHandler` + `SendNotificationRequest` form the HTTP adapter; `config.HexagonalConfig` wires beans.
- `SendNotificationUseCaseTest` (3 tests): outbound port invocation/receipt, blank-ID fallback, domain request validation.
- `NotificationControllerTest` (2 tests): standalone MockMvc asserts 202 response and 400 ProblemDetail; verifies the fake sender captured the message.
- `HexagonalArchitectureTest` (6 ArchUnit rules): domain depends only on itself and Java; application depends only on domain/application/Java; web adapter and memory adapter depend inward; domain is free of Spring/JPA/Jackson; no reverse dependency from outbound adapter to inbound adapter.
- Whole lab: `./gradlew --no-daemon test build` passes 41 tests on Java 27 / Spring Boot 4.2.1 / ArchUnit 1.5.1.
