---
id: packet.08.testcontainers-integration
chapter: 08.testcontainers-integration
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-framework: "7.1.1", spring-boot: "4.2.1", testcontainers: "2.0.5", postgresql: "19.0" }
status: complete
---

# Research Packet: Testcontainers Integration Tests

## Official excerpts (accessed 2026-12-23)

- Testcontainers for Java: Container runtime requirements — https://java.testcontainers.org/supported_docker_environment/
  - Testcontainers needs a Docker-compatible container runtime on the test machine or CI runner; the runtime must be reachable by the test JVM.
- Testcontainers 2.0.5 PostgreSQLContainer source — https://github.com/testcontainers/testcontainers-java/blob/2.0.5/modules/postgresql/src/main/java/org/testcontainers/postgresql/PostgreSQLContainer.java
  - The PostgreSQL module package is `org.testcontainers.postgresql` and provides `PostgreSQLContainer` for a PostgreSQL server container. The Docker image is `postgres`, and the container exposes the PostgreSQL port.
- Testcontainers for Java: Postgres Module — https://java.testcontainers.org/modules/databases/postgres/
  - Use a JDBC-aware PostgreSQL container to get a mapped port, database name, username, password, and JDBC URL; the official image is PostgreSQL and pinning a tag such as `postgres:19-alpine` is the documented practice. The test module `testcontainers-postgresql` provides the container class.
- Testcontainers for Java: Waiting for containers to start or be ready — https://java.testcontainers.org/features/startup_and_waits/
  - By default Testcontainers waits until the container is running and its first mapped port is available, with a 60-second startup timeout. Wait strategies (`Wait.forHttp`, `Wait.forHealthcheck`, `Wait.forLogMessage`) and `withStartupTimeout` express readiness requirements.
- Testcontainers for Java: Reusable Containers (Experimental) — https://java.testcontainers.org/features/reuse/
  - Reuse is experimental and not recommended for CI. It is opt-in via `TESTCONTAINERS_REUSE_ENABLE=true` or `~/.testcontainers.properties` (`testcontainers.reuse.enable=true`), with `.withReuse(true)` and a manually started container; the same configuration must be used to find the reusable container.
- Spring Boot 4.2 Reference: Testcontainers — https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html
  - Containers can be Spring beans; Spring starts container beans before other beans and stops them after other beans are destroyed. Testcontainers-managed containers (`@Testcontainers`/`@Container`) have no shutdown ordering guarantee relative to application beans.
  - `@ServiceConnection` needs the `spring-boot-testcontainers` module and creates `ConnectionDetails` that override connection-related configuration properties, including for JDBC containers (`JdbcConnectionDetails`).
  - `@DynamicPropertySource` is the explicit alternative for registering dynamic properties.
- Spring Framework 7.1 Reference: Transaction Management — https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/tx.html
  - `@Transactional` test methods roll back by default. `TestTransaction` gives programmatic control (`start`, `end`, `flagForRollback`, `flagForCommit`).
- Spring Boot 4.2 Reference: Testing Spring Boot Applications — https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html
  - `@DataJpaTest` uses an embedded database when one is available and rollback semantics by default; `@AutoConfigureTestDatabase(replace = Replace.NONE)` selects a real database. `@SpringBootTest(webEnvironment = RANDOM_PORT)` starts a real embedded server and HTTP client/server work runs in separate transactions.

## Lab evidence (`code/java-testing/`, 2026-12-23)

- `PostgresTestConfig` is a shared `@TestConfiguration(proxyBeanMethods = false)` with a `@ServiceConnection` `PostgreSQLContainer("postgres:19-alpine")` bean; imported by both `TestcontainersIntegrationTest` and `E2eSmokeTest`.
- `TestcontainersIntegrationTest` (5 tests): real PostgreSQL metadata (`PostgreSQL`, `jdbc:postgresql://`), unique ISBN constraint raises `DataIntegrityViolationException`, repository save/query/order, `TransactionTemplate` rollback removes the row, and `BookService.create` persists then rejects a duplicate ISBN.
- Docker server 29.10.2 was available; the test run started `postgres:19-alpine` and passed with the shared context cache.
