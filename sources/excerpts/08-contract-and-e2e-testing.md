---
id: packet.08.contract-and-e2e-testing
chapter: 08.contract-and-e2e-testing
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-framework: "7.1.1", spring-boot: "4.2.1", junit: "6.1.3", testcontainers: "2.0.5" }
status: complete
---

# Research Packet: Contract, E2E, and Performance Testing

## Official excerpts (accessed 2026-12-23)

- Pact Docs — https://docs.pact.io/
  - Pact is a consumer-driven contract testing tool: consumer tests generate contract files (pacts) that describe expected requests and responses; provider verification replays those interactions against the real provider and records pass/fail results.
- Pact Docs: How Pact Works — https://docs.pact.io/getting_started/how_pact_works
  - Each consumer interaction is written as an HTTP request/response expectation or a message; pacts are published to a Pact Broker for provider verification, version tracking, and deployment gates.
- Pact JVM: Consumer Testing with JUnit 5 — https://docs.pact.io/implementation_guides/jvm/consumer/junit5
  - Consumer tests use the Pact JVM DSL to define interactions and generate pacts; JUnit 5 support is provided by `au.com.dius.pact.consumer:junit5` (latest Maven metadata 4.7.7 verified 2026-12-23).
  - Message/pact contracts describe asynchronous message payloads as well as HTTP interactions.
- Pact JVM: Provider Verification with JUnit 5 — https://docs.pact.io/implementation_guides/jvm/provider/junit5
  - Provider verification is a JUnit 5 `@TestTemplate` backed by `PactVerificationInvocationContextProvider`; a `@Provider` class points to the provider, pacts come from a folder (`@PactFolder`) or broker, and each interaction is verified with `context.verifyInteraction()`.
  - Provider states (`@State`) set up data for an interaction; publishing verification results uses `pact.verifier.publishResults=true` and provider version properties on the test JVM.
- Pact Broker: can-i-deploy — https://docs.pact.io/pact_broker/can_i_deploy
  - `can-i-deploy` checks the compatibility matrix for an application version against the environment and is used as a deployment gate; `record-deployment` records that a version is deployed in an environment.
- OpenJDK JMH — https://github.com/openjdk/jmh
  - JMH is the Java Microbenchmark Harness. The recommended setup is a standalone project (for example Maven) that requires annotation or bytecode processing; `jmh-core` alone is not enough and JMH is not used like a typical testing library such as JUnit.
  - Benchmark classes use `@Benchmark`, `@Warmup`, `@Measurement`, `@Fork`, and `@State`; JMH forks benchmark trials by default, running each trial in a fresh JVM process to reduce JIT/OS noise.
  - JMH exposes `@Setup`/`@TearDown`, `@BenchmarkMode`, `@OutputTimeUnit`, and `Blackhole` to consume results.
- WireMock Documentation — https://wiremock.org/docs/
  - WireMock is an HTTP mock server with request matching, response templating, configurable delays and fault injection, record/playback, JUnit Jupiter integration, standalone mode, Docker/Testcontainers, and Spring Boot integration. It is useful for stubbing third-party services. Authoring guidance: a mock server does not verify a real provider, so pair stubs with Pact/provider or schema contract checks.
- NetworkNT JSON Schema Validator 3.0.9 — https://github.com/networknt/json-schema-validator
  - The validator implements JSON Schema validation; `SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)` creates a registry for draft 2020-12 schemas, and `schema.validate(instance)` returns a list of validation errors. The lab pins 3.0.9 and uses Jackson 3 `JsonNode`/`JsonMapper`.
- Spring Boot 4.2 Reference: Testing Spring Boot Applications — https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html
  - `@SpringBootTest(webEnvironment = RANDOM_PORT)` with `@AutoConfigureRestTestClient` starts a real server and autowires a `RestTestClient` that resolves relative links and verifies responses.
  - Web-environment tests run HTTP client and server in separate transactions; a transaction initiated on the server does not roll back with the test transaction, so the smoke suite cleans up with an explicit repository delete.

## Books (in-scope locators)

- *Building Microservices* 2e: service boundaries need explicit, independently deployable contracts; integration tests should be few and fast, with consumer/provider contract checks catching interface drift earlier.
- *Effective Software Testing*: tests should assert externally observable behavior and keep slow, environment-heavy checks in a separate budget from fast PR checks.

## Lab evidence (`code/java-testing/`, 2026-12-23)

- Contract artifact pair: `src/test/resources/contracts/catalog-book-response.schema.json` (draft 2020-12, required isbn/title/pages, `additionalProperties: false`, ISBN regex, 1–5000 page range) and `catalog-book-interaction.json` (consumer `book-api`, provider `catalog-service`, GET `/internal/catalog/9780134685991`, 200 body).
- `ContractTest` (5 tests): interaction metadata; consumer expectation validates against schema; `CatalogController` provider response matches schema and interaction body; schema rejects missing required fields, invalid types/ranges, and unknown fields; additive provider field fails until contract changes.
- `E2eSmokeTest` (3 tests): create -> read -> list -> duplicate 409 -> missing 404; validation failure returns safe problem detail and records zero rows; catalog provider endpoint shape and 404.
- `PerformanceSmokeTest` (2 tests): 100,000 bulk ISBN validations and 100,000 normalizations stay under generous 5-second smoke budgets after warmup; these are smoke guards, not JMH measurements.
- Whole lab passes 58 tests with `./gradlew --no-daemon test build` on Java 27 / Spring Boot 4.2.1 / Testcontainers 2.0.5 (PostgreSQL 19 container).
