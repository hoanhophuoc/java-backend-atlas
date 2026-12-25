---
id: packet.08.testing-strategy
chapter: 08.testing-strategy
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-framework: "7.1.1", spring-boot: "4.2.1", junit: "6.1.3", testcontainers: "2.0.5" }
status: complete
---

# Research Packet: Testing Strategy and the Test Pyramid

## Official excerpts (accessed 2026-12-23)

- Spring Boot 4.2 Reference: Testing — https://docs.spring.io/spring-boot/4.2/reference/testing/index.html
  - Test support is split between the general-purpose `spring-boot-test` module (core test items) and `spring-boot-test-autoconfigure` (auto-configuration for tests), plus focused `-test` modules for features such as Web MVC, Data JPA, REST clients, and WebFlux.
  - `spring-boot-starter-test` imports the general test modules and JUnit Jupiter, AssertJ, Hamcrest, Mockito, JSONassert, JsonPath, and Awaitility.
- Spring Boot 4.2 Reference: Test Modules — https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html
  - Focused `-test` modules provide one slice each: `spring-boot-webmvc-test` (`@WebMvcTest`), `spring-boot-data-jpa-test` (`@DataJpaTest`), `spring-boot-restclient-test` (`@RestClientTest`), `spring-boot-webflux-test` (`@WebFluxTest`), `spring-boot-jdbc-test` (`@JdbcTest`), and others.
- Spring Boot 4.2 Reference: Testing Spring Boot Applications — https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html
  - Spring's TestContext Framework caches application contexts between tests when they share the same configuration, so the expensive context load happens once.
  - Auto-configured slices load only the components and auto-configuration relevant to that layer; the narrowest slice that proves the behavior is the normal choice.
- JUnit 6.1.3 User Guide — https://docs.junit.org/6.1.3/user-guide/index.html
  - JUnit 6 requires Java 17 or newer at runtime. The Platform discovers and launches tests; Jupiter is the test engine for the current programming model.
  - Suites are organized into test classes and methods; nested classes group behaviors, and tags filter tests in CI.
- Testcontainers for Java: Container runtime requirements — https://java.testcontainers.org/supported_docker_environment/
  - Testcontainers requires a supported container runtime (Docker-compatible). The runtime must be available where the integration tests execute.
- Testcontainers for Java: Waiting for containers to start or be ready — https://java.testcontainers.org/features/startup_and_waits/
  - Testcontainers waits for the first mapped port by default, up to a 60-second startup timeout; explicit wait strategies (HTTP, health check, log message) can express readiness more precisely.
- Spring Framework 7.1 Reference: Context Caching — https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/ctx-management/caching.html
  - The context cache key includes locations, active profiles, property sources, context customizers, and other configuration; the default maximum cache size is 32 contexts, evicted in least-recently-used order.

## Books (in-scope locators)

- *Unit Testing: Principles, Practices, and Patterns* (Khorikov): test value depends on protection against regressions, resistance to refactoring, fast feedback, and maintainability; prefer observable behavior and low-level tests for domain logic.
- *Testing Spring Boot Applications Demystified*: choose test slices and real infrastructure according to risk; keep test data isolated and contexts cacheable.

## Lab evidence (`code/java-testing/`, 2026-12-23)

- Strategy artifact: `testing/test-strategy.md` defines six levels (unit, slice, integration, contract, E2E smoke, performance), runtime budgets, CI stages (pull request, pre-merge, post-deploy, nightly), risk rows `R-01`–`R-06` with owners and verification test classes, and a flaky-test runbook.
- `TestingStrategyTest` (5 tests): strategy sections/levels/CI stages present; risk rows complete and referenced test classes exist; fixed clock plus input normalization produce deterministic data; ISBN/page boundary rules; flaky runbook includes root-cause checks and quarantine rules.
- Whole lab: `./gradlew --no-daemon test build` passes 58 tests across 11 test classes/runners (counting the nested soft-assertion class separately).
