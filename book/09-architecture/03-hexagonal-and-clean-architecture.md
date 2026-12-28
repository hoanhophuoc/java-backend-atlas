---
id: 09.hexagonal-and-clean-architecture
title: Hexagonal and Clean Architecture
part: 09-architecture
chapter: 3
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  archunit: "1.5.1"
sources:
  - id: alistair-cockburn-hexagonal
    type: official
    locator: "Alistair Cockburn: Hexagonal Architecture (Ports and Adapters)"
    url: "https://alistair.cockburn.us/hexagonal-architecture/"
  - id: clean-architecture-blog
    type: official
    locator: "The Clean Architecture"
    url: "https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html"
  - id: archunit-userguide
    type: official
    locator: "ArchUnit User Guide"
    url: "https://www.archunit.org/userguide/html/000_Index.html"
  - id: archunit-maven-metadata
    type: official
    locator: "ArchUnit Maven metadata"
    url: "https://repo1.maven.org/maven2/com/tngtech/archunit/archunit/maven-metadata.xml"
  - id: packet-09-hexagonal-and-clean-architecture
    type: internal
    locator: "sources/excerpts/09-hexagonal-and-clean-architecture.md"
prerequisites:
  - 09.modular-monolith-and-spring-modulith
related:
  - 09.ddd-strategic-and-tactical
  - 09.architecture-tradeoffs-and-adrs
tags:
  - architecture
  - hexagonal
  - clean-architecture
  - archunit
---

# Hexagonal and Clean Architecture

> **TL;DR.** Hexagonal (ports and adapters) and Clean Architecture protect business rules by inverting dependencies: the domain and use cases define ports they need, and HTTP/persistence/messaging adapters implement those ports on the outside. The dependency rule points inward; ArchUnit 1.5.1 tests enforce it in CI. In the lab, a framework-free `NotificationRequest`/`NotificationReceipt` domain, `SendNotificationUseCase`, `NotificationSender` port, memory outbound adapter, and web inbound adapter are verified by unit, MockMvc, and architecture tests.

## 1. Why it matters / mental model

Frameworks, HTTP payloads, and database schemas change faster than business rules. If a controller or JPA entity is the center of the design, every framework detail leaks into the domain: business validation needs a web request, use cases depend on Spring annotations, and tests need a full application context. Ports and adapters invert that dependency so the core can be tested directly and technology can be replaced at the edge.

Alistair Cockburn's hexagonal architecture describes an application that talks to the outside only through ports and adapters, making it possible to drive the application from user interfaces, tests, or other systems and connect it to different devices or stores [Cockburn](https://alistair.cockburn.us/hexagonal-architecture/). Clean Architecture states the same core idea as a dependency rule: source-code dependencies point inward, and inner circles (entities and use cases) know nothing about outer circles (interfaces, adapters, frameworks, and drivers) [Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html).

Mental model:

```text
        inbound adapter                    application core                 outbound adapter
  HTTP controller / CLI / test  --->  use case + domain  --->  repository / email / broker
        (web, messaging)              defines ports       implements ports
                                    ^ dependency points inward
  port = interface owned by the core
  adapter = technology-specific implementation at the edge
  DTO <-> domain mapping happens at the adapter/use-case boundary
```

Learning outcomes:

- lay out domain, application, and adapter packages with dependencies pointing inward;
- define inbound and outbound ports owned by the application core;
- implement use cases with constructor-injected ports and no framework leakage;
- map web/persistence DTOs to domain objects at the boundary;
- test the core with fakes and adapters with slice/standalone tests;
- enforce the dependency rule with ArchUnit tests.

## 2. How it works (deep dive)

**The dependency rule.** Inner layers must not import outer layers. In Java terms, `domain` depends only on `java.*` and itself; `application` depends on `domain`, `application`, and Java; adapters may depend on `application`, `domain`, and their technology libraries. The application layer declares interfaces (ports) that it needs; implementations live in outbound adapters. Inbound adapters call use cases and map transport models to domain/application inputs.

**Ports and use cases.** A port is an interface owned by the inside. An outbound port represents something the application needs from the outside (send a notification, store a record, publish an event). An inbound port represents a way to drive the application (a use case or a service interface). A use case orchestrates domain objects and ports, validates inputs at the application boundary, and returns a domain/application result. It does not know whether the caller is HTTP, a message listener, or a test.

**Adapters and mapping.** An inbound web adapter translates HTTP requests into use-case inputs (validates transport shape, maps JSON to a command, handles HTTP status codes and error responses). An outbound adapter translates port calls into technology calls (SMTP, HTTP client, JPA repository, message broker) and maps persistence/external models back to domain objects. Keep DTOs and entities at the edge; do not pass web request classes or JPA entities through the core.

**Domain purity.** The domain package contains business types: records, value objects, policies, and domain events. Keep it free of Spring, Jakarta Persistence, Jackson, and other framework imports. Framework annotations can be useful in application adapters, but domain validation should run in plain Java so unit tests are fast and the model stays portable.

**Configuration wiring.** Spring can wire the hexagon in a `@Configuration` class: create the outbound adapter as a bean, pass it into the use case, and expose the use case or controller. This keeps dependency injection at the composition root and the core classes free of `@Service`/`@Component` when strict purity is desired. A pragmatic variant annotates use cases with `@Service`; the important part is that dependencies still point inward and domain classes stay framework-free.

**Testing strategy.** Unit-test use cases with fake or recording outbound ports: no Spring context, fast, deterministic. Test inbound adapters with standalone MockMvc or a `@WebMvcTest` slice, injecting a real use case with a fake port or a stub. Test outbound adapters with slice/integration tests. Add architecture tests with ArchUnit (`@AnalyzeClasses`, `@ArchTest`, `classes().that()...should().onlyDependOnClassesThat()...`) or `onionArchitecture()`/`layeredArchitecture()` rules [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html). ArchUnit 1.5.1 is the current `archunit-junit5` release [ArchUnit Maven metadata](https://repo1.maven.org/maven2/com/tngtech/archunit/archunit/maven-metadata.xml).

**Hexagonal vs layered vs clean.** Layered architecture organizes code by technical layer (controller → service → repository) and allows dependencies between adjacent layers. Hexagonal architecture places the application core at the center and treats every external interaction as a port/adapter pair. Clean Architecture names concentric layers (entities, use cases, interface adapters, frameworks) and emphasizes the dependency rule. In practice, all three converge on the same testable principle: business rules do not depend on delivery or persistence technology.

**Boundaries and mapping cost.** Strict separation adds interfaces and mapping code. That cost pays off when the domain has real rules, multiple delivery channels, or a long lifecycle. For a small CRUD module, keep the structure light; the rule of thumb is to protect the parts that change for business reasons and let simple infrastructure stay thin.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / ArchUnit 1.5.1)

The lab's `hexagonal` module separates the core from adapters:

```text
atlas.architecture.hexagonal
  domain/
    NotificationRequest.java   (record, validates recipient and message)
    NotificationReceipt.java   (record: id, recipient, status)
  application/
    NotificationSender.java    (outbound port)
    SendNotificationUseCase.java
  adapter/in/web/
    NotificationController.java
    NotificationExceptionHandler.java
    SendNotificationRequest.java
  adapter/out/memory/
    RecordingNotificationSender.java
  config/
    HexagonalConfig.java
```

The domain is plain Java and validates its invariants at construction:

```java
// domain/NotificationRequest.java
public record NotificationRequest(String recipient, String message) {
    public NotificationRequest {
        if (recipient == null || !recipient.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Recipient must be a valid email address");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message must not be blank");
        }
    }
}
```

The outbound port is owned by the application layer; the use case depends only on domain and the port:

```java
// application/NotificationSender.java
public interface NotificationSender {
    String send(NotificationRequest request);
}

// application/SendNotificationUseCase.java
public class SendNotificationUseCase {
    private final NotificationSender sender;

    public SendNotificationUseCase(NotificationSender sender) {
        this.sender = sender;
    }

    public NotificationReceipt send(NotificationRequest request) {
        String id = sender.send(request);
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
        return new NotificationReceipt(id, request.recipient(), "SENT");
    }
}
```

The inbound web adapter maps HTTP to the use case and maps domain validation failures to RFC 9457 `ProblemDetail` responses:

```java
// adapter/in/web/NotificationController.java
@RestController
@RequestMapping("/api/notifications")
class NotificationController {
    private final SendNotificationUseCase useCase;

    NotificationController(SendNotificationUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    ResponseEntity<NotificationReceipt> send(@RequestBody SendNotificationRequest request) {
        NotificationReceipt receipt = useCase.send(
                new NotificationRequest(request.recipient(), request.message()));
        return ResponseEntity.accepted().body(receipt);
    }
}

@RestControllerAdvice
class NotificationExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleIllegalArgument(IllegalArgumentException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Invalid notification request");
        problem.setDetail(exception.getMessage());
        return problem;
    }
}
```

The outbound memory adapter implements the port and records sent messages for tests:

```java
// adapter/out/memory/RecordingNotificationSender.java
public class RecordingNotificationSender implements NotificationSender {
    private final List<NotificationRequest> sent = new ArrayList<>();

    @Override
    public String send(NotificationRequest request) {
        sent.add(request);
        return "notification-" + sent.size();
    }

    public List<NotificationRequest> sent() {
        return List.copyOf(sent);
    }
}
```

`HexagonalConfig` wires the adapter, use case, and controller at the composition root:

```java
@Configuration
class HexagonalConfig {
    @Bean
    NotificationSender notificationSender() {
        return new RecordingNotificationSender();
    }

    @Bean
    SendNotificationUseCase sendNotificationUseCase(NotificationSender sender) {
        return new SendNotificationUseCase(sender);
    }

    @Bean
    NotificationController notificationController(SendNotificationUseCase useCase) {
        return new NotificationController(useCase);
    }
}
```

ArchUnit verifies the dependency direction:

```java
@AnalyzeClasses(packages = "atlas.architecture.hexagonal",
        importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domainIsFrameworkFree = classes()
            .that().resideInAPackage("..hexagonal.domain..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("..hexagonal.domain..", "java..");

    @ArchTest
    static final ArchRule applicationDependsOnlyOnDomainAndJava = classes()
            .that().resideInAPackage("..hexagonal.application..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("..hexagonal.application..", "..hexagonal.domain..", "java..");
}
```

The lab uses ArchUnit 1.5.1 via `com.tngtech.archunit:archunit-junit5:1.5.1` [ArchUnit metadata](https://repo1.maven.org/maven2/com/tngtech/archunit/archunit/maven-metadata.xml).

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / pattern | What it provides |
|---|---|---|
| Dependency inversion | Ports = interfaces owned by the core | Framework-independent business rules [Cockburn](https://alistair.cockburn.us/hexagonal-architecture/) |
| Clean dependency rule | Inner layers own interfaces, outer layer implements | Source dependencies point inward [Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html) |
| Inbound adapters | Spring MVC `@RestController` + validation/advice | HTTP transport mapping and status codes |
| Outbound adapters | Implementations of application ports | Memory, JPA, HTTP, messaging, or email adapters |
| Composition root | `@Configuration` beans | Wires adapters and use cases outside the core |
| Unit tests | Plain JUnit + fake/recording ports | Fast deterministic use-case tests |
| Adapter tests | Standalone MockMvc | Controller/JSON/error mapping without full server |
| Architecture tests | ArchUnit 1.5.1 `@AnalyzeClasses`, `@ArchTest`, `onionArchitecture()` | Executable dependency rules [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html) |

## 5. Alternatives and trade-offs

- **Full hexagon vs pragmatic layered structure:** a full hexagon gives framework independence and easy adapter swaps, but adds ports, DTOs, and mapping. A simple CRUD module can use a thin service/repository layering; apply the hexagon where business rules and multiple delivery/persistence channels justify it.
- **Framework-free domain vs annotated domain:** framework-free domain classes are easy to unit-test and ArchUnit-verifiable; annotated entities/services reduce boilerplate but couple the core to Spring/JPA. Keep domain free when you want portability; allow annotations in application/adapters.
- **Constructor wiring vs Spring annotations in use cases:** explicit constructor wiring keeps use cases usable without a container (as in the lab's `SendNotificationUseCase`); `@Service` is convenient for larger Spring applications. Either way, the dependency rule should remain enforceable by ArchUnit.
- **Handwritten DTO mapping vs mapping libraries:** explicit mapping is transparent and compiles without reflection; mapping generators reduce boilerplate but add build steps and hidden behavior. Start explicit; add a mapper only when mapping volume justifies it.
- **ArchUnit vs Spring Modulith verification:** ArchUnit is a general architecture test toolkit; Spring Modulith verifies module API/internal boundaries and events. Combine them: Modulith checks module arrangement, ArchUnit checks inner-layer/package rules [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html).
- **Strict ArchUnit rules vs frozen violations:** strict rules keep the architecture clean but can block a large migration; `FreezingArchRule` records known violations while preventing new ones [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html). Prefer fixing small violations and freeze only a bounded, tracked backlog.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Domain with invariants and multiple channels | Ports and adapters around the use cases | Business rules in controllers/entities |
| Framework/technology at the edge | Adapter implementing an application port | Importing Spring/JPA in `domain` |
| HTTP/JSON mapping | Inbound web adapter + DTO + exception advice | Returning JPA entities directly |
| Persistence mapping | Outbound repository adapter + domain mapping | Repository interface depending on web DTOs |
| Core unit test | Fake/recording outbound port + plain JUnit | Booting Spring for pure domain rules |
| Controller test | Standalone MockMvc with real use case | Full server/E2E for every validation case |
| Architecture rule enforcement | ArchUnit rules in CI | Relying on package names alone |
| Small CRUD feature | Light service + repository layering | Over-engineering ports for every getter |

## 7. Production checklist

- [ ] Domain types depend only on Java/domain packages; no framework imports.
- [ ] Application use cases depend on domain and ports, not concrete adapters.
- [ ] Ports are defined by the core; adapters implement them at the edge.
- [ ] Inbound adapters validate transport shape, map DTOs, and return appropriate HTTP semantics.
- [ ] Outbound adapters map technology models to domain objects and handle technology errors.
- [ ] Composition root wires adapters and use cases explicitly.
- [ ] Core use cases have unit tests with fakes; adapters have slice/integration tests.
- [ ] ArchUnit tests enforce the dependency rule in CI.
- [ ] Mapping boundaries prevent JPA entities and web DTOs from crossing the core.
- [ ] Architecture tests run fast and fail the build on new violations.

## 8. Pitfalls

1. **Dependency rule reversed:** the domain imports a framework or repository interface from an adapter, so business rules depend on infrastructure. Move ports to the inner layer and adapters outside.
2. **Leaky DTOs:** passing `NotificationController.SendNotificationRequest` or a JPA entity through the use case couples the core to transport/persistence. Map at the adapter boundary.
3. **Anemic use cases:** use cases that only forward calls without orchestrating or validating add interfaces without value. Keep ports for real external boundaries; avoid a port for every internal method.
4. **Architecture tests that do not run:** ArchUnit test classes without `@AnalyzeClasses`/`@ArchTest` or excluded from the test task give false confidence. Verify the rules appear in test reports.
5. **Domain importing Jackson/Spring for convenience:** annotations like `@JsonProperty` or `@Component` in domain types break purity and make the domain harder to reuse. Keep serialization and wiring in adapters/configuration.
6. **Mocking the core in controller tests:** if the web test mocks the use case, it cannot catch mapping/validation bugs. Use the real use case with a fake outbound port as in the lab.
7. **Ignoring adapter error translation:** domain exceptions must become the right HTTP/problem responses or messaging errors at the edge; otherwise internal messages leak or status codes are wrong.

## 9. Verified example

Path: `code/java-architecture/` — run `./gradlew --no-daemon test build`.

- `hexagonal` module: framework-free domain (`NotificationRequest`, `NotificationReceipt`), outbound port `NotificationSender`, use case `SendNotificationUseCase`, memory adapter `RecordingNotificationSender`, inbound adapter `NotificationController` + `NotificationExceptionHandler` + `SendNotificationRequest`, and `HexagonalConfig`.
- `SendNotificationUseCaseTest` (3 tests): sends through the port and returns a receipt; generates an ID when the adapter returns blank; rejects invalid recipient/message.
- `NotificationControllerTest` (2 tests): standalone MockMvc asserts 202 with JSON receipt, captures the sent message, and returns 400 `ProblemDetail` for an invalid recipient with no sender invocation.
- `HexagonalArchitectureTest` (6 ArchUnit rules): domain only depends on itself and Java; application only on domain/application/Java; web/outbound adapters depend inward; domain is free of Spring/JPA/Jackson; no reverse dependency from outbound to inbound adapter.
- The full lab passes 41 tests on Java 27, Spring Boot 4.2.1, and ArchUnit 1.5.1.

## 10. Self-check

1. What is a port, and which layer owns it?
2. How does the dependency rule change the direction of source-code dependencies?
3. Where do DTO/web/persistence mappings belong, and why?
4. How do you test a use case without Spring, and a controller without a full server?
5. Which ArchUnit rule would catch a domain class importing `org.springframework`?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Alistair Cockburn: Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/) | official | Ports and adapters model | 2026-12-23 |
| 2 | [The Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html) | official | Dependency rule and concentric layers | 2026-12-23 |
| 3 | [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html) | official | ArchUnit rules, onion/layered architecture | 2026-12-23 |
| 4 | [ArchUnit Maven metadata](https://repo1.maven.org/maven2/com/tngtech/archunit/archunit/maven-metadata.xml) | official | ArchUnit 1.5.1 version | 2026-12-23 |
| 5 | `sources/excerpts/09-hexagonal-and-clean-architecture.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-architecture/`), and verification record.
