---
id: 08.testcontainers-integration
title: Testcontainers Integration Tests
part: 08-testing
chapter: 3
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  testcontainers: "2.0.5"
  postgresql: "19.0"
sources:
  - id: testcontainers-java-docker-environment
    type: official
    locator: "Testcontainers for Java: Container runtime requirements"
    url: "https://java.testcontainers.org/supported_docker_environment/"
  - id: testcontainers-java-postgres-module-docs
    type: official
    locator: "Testcontainers for Java: Postgres Module"
    url: "https://java.testcontainers.org/modules/databases/postgres/"
  - id: testcontainers-2-0-5-postgresql-container-source
    type: official
    locator: "Testcontainers 2.0.5 PostgreSQLContainer source"
    url: "https://github.com/testcontainers/testcontainers-java/blob/2.0.5/modules/postgresql/src/main/java/org/testcontainers/postgresql/PostgreSQLContainer.java"
  - id: testcontainers-java-startup-and-waits
    type: official
    locator: "Testcontainers for Java: Waiting for containers to start or be ready"
    url: "https://java.testcontainers.org/features/startup_and_waits/"
  - id: testcontainers-java-reuse
    type: official
    locator: "Testcontainers for Java: Reusable Containers (Experimental)"
    url: "https://java.testcontainers.org/features/reuse/"
  - id: spring-boot-4-2-testcontainers
    type: official
    locator: "Spring Boot 4.2 Reference: Testcontainers"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html"
  - id: spring-framework-7-1-test-transactions
    type: official
    locator: "Spring Framework 7.1 Reference: Transaction Management"
    url: "https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/tx.html"
  - id: spring-boot-4-2-testing-spring-boot-applications
    type: official
    locator: "Spring Boot 4.2 Reference: Testing Spring Boot Applications"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html"
  - id: packet-08-testcontainers-integration
    type: internal
    locator: "sources/excerpts/08-testcontainers-integration.md"
prerequisites:
  - 08.junit-6-and-assertj
related:
  - 08.spring-boot-test-slices
  - 08.contract-and-e2e-testing
tags:
  - testing
  - testcontainers
  - postgresql
---

# Testcontainers Integration Tests

> **TL;DR.** Testcontainers 2.0.5 starts real dependencies in Docker-compatible containers for tests. Declare containers as Spring beans with `@ServiceConnection` so Spring starts them before dependent beans and stops them after; use wait strategies and pinned image tags, clean data explicitly, and use PostgreSQL for constraints, SQL, dialect, and transaction behavior that H2 cannot prove.

## 1. Why it matters / mental model

Mocks and in-memory databases hide exactly the failures that hurt in production: PostgreSQL type and constraint behavior, generated SQL, transaction boundaries, driver serialization, and connection-pool shutdown. Testcontainers runs the real service next to the test JVM, so the same JDBC driver, Hibernate dialect, and database engine are exercised. It requires a Docker-compatible runtime on the developer machine and CI runner [Container runtime requirements](https://java.testcontainers.org/supported_docker_environment/).

Spring Boot 4.2 integrates containers as beans and offers `@ServiceConnection` to turn container details into connection details that override connection properties [Spring Boot Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html). Testcontainers 2.0.5 provides `org.testcontainers.postgresql.PostgreSQLContainer` and the `testcontainers-postgresql` module [PostgreSQLContainer source](https://github.com/testcontainers/testcontainers-java/blob/2.0.5/modules/postgresql/src/main/java/org/testcontainers/postgresql/PostgreSQLContainer.java).

Mental model:

```text
Test JVM
  Spring ApplicationContext (cached by configuration)
    |- PostgreSQLContainer bean (@ServiceConnection) --started before JDBC beans
    |    Docker runtime -> postgres:19-alpine -> mapped port
    |- DataSource / JPA / repositories --connected via JdbcConnectionDetails
    `- BookService / controllers
  test method -> cleanup -> assertions
  context close -> container bean stopped after dependent beans are destroyed
```

Learning outcomes:

- decide when real PostgreSQL in a container is worth the cost over H2 or mocks;
- wire a container to Spring Boot with `@ServiceConnection` or `@DynamicPropertySource`;
- control startup readiness with wait strategies and startup timeouts;
- isolate test data across methods, contexts, and parallel runs;
- manage container lifecycle, caching, reuse, Docker/CI requirements, and failure logs.

## 2. How it works (deep dive)

**Container lifecycle and Spring ownership.** You can declare a container as a `@Bean` in a test configuration or use `@Testcontainers`/`@Container`. With Spring-managed container beans, Spring creates and starts containers before all other beans and stops them after all other beans are destroyed, so clients and repositories shut down while the container is still reachable. Testcontainers-managed containers have no shutdown ordering guarantee relative to application beans; a cached context could otherwise keep beans that point at a stopped container [Spring Boot Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html). Keep container configuration stable so the Spring test context cache can be reused.

**Service connections vs dynamic properties.** `@ServiceConnection` requires the `spring-boot-testcontainers` module. It creates a `ConnectionDetails` bean (for example `JdbcConnectionDetails` for JDBC containers) consumed by auto-configuration and takes precedence over connection-related properties [Spring Boot Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html). `@DynamicPropertySource` is the explicit alternative: a static method registers properties such as `spring.datasource.url` from container accessor methods. Prefer `@ServiceConnection` when a factory exists; use `@DynamicPropertySource` for a custom property or container mapping.

**Startup and readiness.** By default Testcontainers waits for the container to run and the first mapped port to open, up to a 60-second startup timeout [Startup and waits](https://java.testcontainers.org/features/startup_and_waits/). For services that open a port before they are ready, add `Wait.forHttp`, `Wait.forHealthcheck`, or `Wait.forLogMessage` and an explicit `withStartupTimeout`. PostgreSQL containers are ready when the database accepts connections; the PostgreSQL module's log-based readiness wait is suitable. Pin image tags deliberately (`postgres:19-alpine`) and record the version in the test plan; avoid floating tags that can change mid-week.

**PostgreSQL module details.** The `PostgreSQLContainer` class exposes `getJdbcUrl()`, `getUsername()`, `getPassword()`, and `getDatabaseName()`, plus mapped ports. With `@ServiceConnection`, Spring Boot wires these automatically to the DataSource; you do not need to copy URLs into `application.properties` [Postgres Module](https://java.testcontainers.org/modules/databases/postgres/). The lab runs PostgreSQL 19.0 in a pinned `postgres:19-alpine` container.

**Isolation and cleanup.** A shared container is fast but keeps data between tests. Choose explicit cleanup:
- `repository.deleteAll()` in `@BeforeEach` for simple CRUD tests;
- transaction rollback for service/repository tests that run inside the test transaction;
- `TransactionTemplate` with `setRollbackOnly()` to test rollback semantics explicitly;
- unique schemas/databases or unique keys when tests run in parallel.

Spring's `@Transactional` test rolls back by default, and `TestTransaction` gives programmatic control [Transaction Management](https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/tx.html). With `@SpringBootTest(webEnvironment = RANDOM_PORT)`, HTTP client and server run on separate threads, so a server-side transaction does not roll back with the test transaction; clean up through the repository or a dedicated reset endpoint [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html).

**Reuse.** Testcontainers reuse is experimental and not recommended for CI. It requires opt-in through `TESTCONTAINERS_REUSE_ENABLE=true` or `~/.testcontainers.properties` with `testcontainers.reuse.enable=true`, `.withReuse(true)`, and a manually started container; the same configuration must be used to find the reusable container [Reusable Containers](https://java.testcontainers.org/features/reuse/). In CI, start containers fresh and rely on context caching and shared container beans for speed.

**Docker and CI.** The test environment needs a reachable Docker-compatible daemon, permission to pull pinned images (or pre-pull them in CI), and enough memory/ports. Capture container logs on failure, and keep container tests separate from fast unit tests so a Docker outage does not block pure logic feedback. In the lab, Docker server 29.10.2 was available and the PostgreSQL image started without a registry pull.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Testcontainers 2.0.5 / PostgreSQL 19)

Dependencies in `code/java-testing/build.gradle.kts`:

```kotlin
testImplementation("org.springframework.boot:spring-boot-testcontainers")
testImplementation("org.testcontainers:testcontainers-postgresql")
testImplementation("org.testcontainers:testcontainers-junit-jupiter")
runtimeOnly("org.postgresql:postgresql")
```

Shared container configuration as a `@TestConfiguration` (not component-scanned) so test classes can import it and share one cached context:

```java
@TestConfiguration(proxyBeanMethods = false)
public class PostgresTestConfig {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:19-alpine");
    }
}
```

Integration test wiring with explicit cleanup:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(PostgresTestConfig.class)
class TestcontainersIntegrationTest {

    @Autowired DataSource dataSource;
    @Autowired BookRepository repository;
    @Autowired PlatformTransactionManager transactionManager;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    @Test
    void connectsToRealPostgresContainer() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
            assertThat(connection.getMetaData().getURL()).startsWith("jdbc:postgresql://");
        }
    }
}
```

Testing a real database constraint and a rollback boundary:

```java
@Test
void databaseEnforcesUniqueIsbnConstraint() {
    repository.saveAndFlush(new Book("First", "Author", "9780134685991", 100, NOW));

    assertThatThrownBy(() -> repository.saveAndFlush(
            new Book("Second", "Author", "9780134685991", 120, NOW)))
            .isInstanceOf(DataIntegrityViolationException.class);
}

@Test
void transactionRollbackLeavesNoRow() {
    TransactionTemplate template = new TransactionTemplate(transactionManager);
    template.executeWithoutResult(status -> {
        repository.save(new Book("Rolled Back", "Author", "9999999999999", 10, NOW));
        status.setRollbackOnly();
    });
    assertThat(repository.findByIsbn("9999999999999")).isEmpty();
}
```

For explicit containers, the JUnit extension pattern is `@Testcontainers` on the class with a static `@Container`; the lab uses a Spring bean instead so lifecycle ordering and context caching are managed together with the application context.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / module | What it provides |
|---|---|---|
| Testcontainers 2.0.5 | `org.testcontainers:testcontainers:2.0.5` | Container lifecycle with a Docker-compatible runtime [Container runtime](https://java.testcontainers.org/supported_docker_environment/) |
| PostgreSQL module | `org.testcontainers.postgresql.PostgreSQLContainer` | PostgreSQL container with JDBC URL, credentials, database name [PostgreSQLContainer](https://github.com/testcontainers/testcontainers-java/blob/2.0.5/modules/postgresql/src/main/java/org/testcontainers/postgresql/PostgreSQLContainer.java) |
| Spring Boot service connection | `@ServiceConnection` + `spring-boot-testcontainers` | Derives `JdbcConnectionDetails` and overrides connection properties [Spring Boot Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html) |
| Container bean lifecycle | Spring `@Bean` container | Container starts before dependent beans, stops after they are destroyed [Spring Boot Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html) |
| Wait strategies | `Wait.forHttp`, `Wait.forHealthcheck`, `Wait.forLogMessage`, `withStartupTimeout` | Explicit readiness rules and timeout [Startup and waits](https://java.testcontainers.org/features/startup_and_waits/) |
| Reuse (experimental) | `TESTCONTAINERS_REUSE_ENABLE`, `.withReuse(true)` | Opt-in container reuse; not recommended for CI [Reusable Containers](https://java.testcontainers.org/features/reuse/) |
| Transaction control | `@Transactional`, `TestTransaction`, `TransactionTemplate` | Rollback/commit control and explicit rollback tests [Transaction Management](https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/tx.html) |

## 5. Alternatives and trade-offs

- **Testcontainers vs H2/in-memory:** H2 is fast, needs no Docker, and is useful for `@DataJpaTest` repository mapping; it does not prove PostgreSQL-specific SQL, types, constraints, or migration behavior. Use PostgreSQL Testcontainers for data-layer risks that depend on the real engine.
- **Shared bean container vs `@Testcontainers` extension:** the Spring bean gives lifecycle ordering and context caching; the JUnit extension is simple for standalone containers not consumed by other Spring beans. For Boot integration tests, prefer the bean pattern.
- **`@ServiceConnection` vs `@DynamicPropertySource`:** service connections remove property boilerplate and override connection properties; dynamic properties are explicit and work for any property. Use `@ServiceConnection` when a factory supports the container.
- **Cleanup vs transaction rollback:** rollback is fast and isolates repository tests, but HTTP tests and async work commit on other threads. Use explicit cleanup for server tests and unique schemas for parallel isolation.
- **Container reuse vs fresh startup in CI:** reuse speeds local iteration but is experimental and can leak state; CI should start fresh containers and cache the Spring context.
- **Testcontainers vs cloud dev services/embedded:** cloud dev services can reduce local Docker setup but add network/cost; embedded engines lack database fidelity. Choose based on fidelity, offline ability, and CI cost.
- **When not to use Testcontainers:** pure domain/unit tests, controller slices with mocked services, and simple JSON serialization tests; containers add startup cost without proving the risk under test.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| PostgreSQL-specific SQL, constraints, migrations | PostgreSQL Testcontainers with pinned image | H2-only test for engine behavior |
| Boot app needs a real DB | Container `@Bean` + `@ServiceConnection` | Copying container URLs into static properties |
| Slice test with Spring Data repositories | `@DataJpaTest` slice | Starting a full server for query mapping |
| HTTP/service test needing real DB | `@SpringBootTest(RANDOM_PORT)` + container bean + cleanup | Relying on test transaction rollback for server threads |
| Slow or flaky startup | Wait strategy + startup timeout + logs | `Thread.sleep` after container start |
| CI runner without Docker | Managed database service with documented parity | Skipping the integration test silently |
| Pure domain rule or validation | Unit test | Starting any container |

## 7. Production checklist

- [ ] Container images use explicit version tags and are refreshed deliberately.
- [ ] Tests use a shared Spring bean container with `@ServiceConnection` when Boot consumes it.
- [ ] Readiness waits/timeouts suit the service; startup failures capture logs.
- [ ] Test data cleanup is explicit and safe for repeated, ordered, and parallel runs.
- [ ] Schema migrations run against the real database in integration tests.
- [ ] CI documents the Docker-compatible runtime, image cache, and test runtime budget.

## 8. Pitfalls

1. **H2 hiding production SQL:** dialect and constraint differences slip through; use PostgreSQL Testcontainers where engine behavior matters.
2. **Shared container data leakage:** tests depend on rows left by earlier tests; clear data in `@BeforeEach` or isolate schemas.
3. **Assuming rollback covers HTTP work:** server threads use separate transactions; clean up explicitly after `RANDOM_PORT` tests.
4. **No readiness wait or timeout:** containers fail intermittently on slow machines; use wait strategies and meaningful startup timeouts.
5. **Unpinned `latest` image:** behavior changes without a code change; pin tags and review upgrades.
6. **Lifecycle mismatch:** a Testcontainers-managed container can stop before cached application beans finish cleanup; prefer Spring-managed container beans.

## 9. Verified example

Path: `code/java-testing/` — run `./gradlew --no-daemon test build`.

- `PostgresTestConfig` defines the shared `@ServiceConnection` `PostgreSQLContainer("postgres:19-alpine")` bean.
- `TestcontainersIntegrationTest` (5 tests): metadata reports PostgreSQL and a `jdbc:postgresql://` URL; unique ISBN raises `DataIntegrityViolationException`; repository save/query/order works; `TransactionTemplate` rollback removes the row; `BookService.create` persists and rejects duplicates.
- `E2eSmokeTest` imports the same configuration, so the context and container are cached across both classes.
- The full lab passes 58 tests on Java 27, Spring Boot 4.2.1, Testcontainers 2.0.5, and PostgreSQL 19.0.

## 10. Self-check

1. What does Testcontainers prove that H2 and mocks cannot?
2. How does `@ServiceConnection` wire a container to Spring Boot, and when is `@DynamicPropertySource` better?
3. Why does transaction rollback fail for HTTP server work in `RANDOM_PORT` tests?
4. How do you share one container without leaking state between tests?
5. What lifecycle ordering does a Spring-managed container bean guarantee?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Testcontainers: Container runtime requirements](https://java.testcontainers.org/supported_docker_environment/) | official | Docker-compatible prerequisite | 2026-12-23 |
| 2 | [Testcontainers: Postgres Module](https://java.testcontainers.org/modules/databases/postgres/) | official | PostgreSQL container API and image usage | 2026-12-23 |
| 3 | [Testcontainers 2.0.5 PostgreSQLContainer source](https://github.com/testcontainers/testcontainers-java/blob/2.0.5/modules/postgresql/src/main/java/org/testcontainers/postgresql/PostgreSQLContainer.java) | official | Package and class in 2.0.5 | 2026-12-23 |
| 4 | [Testcontainers: Waiting for containers](https://java.testcontainers.org/features/startup_and_waits/) | official | Default wait, startup timeout, wait strategies | 2026-12-23 |
| 5 | [Testcontainers: Reusable Containers](https://java.testcontainers.org/features/reuse/) | official | Experimental reuse opt-in and CI caveat | 2026-12-23 |
| 6 | [Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html) | official | Bean lifecycle, `@ServiceConnection`, `@DynamicPropertySource` | 2026-12-23 |
| 7 | [Spring Framework 7.1: Transaction Management](https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/tx.html) | official | Rollback default and `TestTransaction` | 2026-12-23 |
| 8 | [Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) | official | `RANDOM_PORT` transactions and slice behavior | 2026-12-23 |
| 9 | `sources/excerpts/08-testcontainers-integration.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-testing/`), and verification record.
