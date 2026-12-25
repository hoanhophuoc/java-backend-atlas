---
id: 08.contract-and-e2e-testing
title: Contract, E2E, and Performance Testing
part: 08-testing
chapter: 5
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  junit: "6.1.3"
  testcontainers: "2.0.5"
sources:
  - id: pact-docs
    type: official
    locator: "Pact Documentation"
    url: "https://docs.pact.io/"
  - id: pact-how-pact-works
    type: official
    locator: "Pact Docs: How Pact Works"
    url: "https://docs.pact.io/getting_started/how_pact_works"
  - id: pact-jvm-consumer-junit5
    type: official
    locator: "Pact JVM: Consumer Testing with JUnit 5"
    url: "https://docs.pact.io/implementation_guides/jvm/consumer/junit5"
  - id: pact-jvm-provider-junit5
    type: official
    locator: "Pact JVM: Provider Verification with JUnit 5"
    url: "https://docs.pact.io/implementation_guides/jvm/provider/junit5"
  - id: pact-can-i-deploy
    type: official
    locator: "Pact Broker: can-i-deploy"
    url: "https://docs.pact.io/pact_broker/can_i_deploy"
  - id: json-schema-2020-12
    type: official
    locator: "JSON Schema Draft 2020-12"
    url: "https://json-schema.org/draft/2020-12/"
  - id: networknt-json-schema-validator
    type: official
    locator: "NetworkNT JSON Schema Validator"
    url: "https://github.com/networknt/json-schema-validator"
  - id: jmh-docs
    type: official
    locator: "OpenJDK JMH"
    url: "https://github.com/openjdk/jmh"
  - id: wiremock-docs
    type: official
    locator: "WireMock Documentation"
    url: "https://wiremock.org/docs/"
  - id: spring-boot-4-2-testing-spring-boot-applications
    type: official
    locator: "Spring Boot 4.2 Reference: Testing Spring Boot Applications"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html"
  - id: spring-framework-7-1-1-resttestclient-bodyspec-javadoc
    type: official
    locator: "Spring Framework 7.1.1 API: RestTestClient.BodySpec"
    url: "https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/test/web/servlet/client/RestTestClient.BodySpec.html"
  - id: packet-08-contract-and-e2e-testing
    type: internal
    locator: "sources/excerpts/08-contract-and-e2e-testing.md"
prerequisites:
  - 08.spring-boot-test-slices
related:
  - 08.testcontainers-integration
tags:
  - testing
  - contract
  - e2e
  - performance
---

# Contract, E2E, and Performance Testing

> **TL;DR.** Contract tests catch interface drift between services quickly: consumer-driven pacts verified by providers, or JSON Schema checks against recorded interactions. E2E smoke tests prove a small number of critical journeys through the real HTTP server and database. Performance needs two separate tools: coarse smoke budgets in normal CI and JMH benchmarks in a dedicated project for real measurements.

## 1. Why it matters / mental model

Unit and integration tests prove behavior inside one deployable unit. They do not prove that an upstream service still returns the expected JSON, that a consumer and provider agree on a field, or that an order can still be created through HTTP. Contract testing verifies the interface at service boundaries without running both services together. E2E smoke testing verifies a few critical journeys end to end after composition. Performance testing answers a different question: does throughput or latency change under realistic load?

Pact is a consumer-driven contract tool: consumer tests generate pacts describing expected interactions, and provider verification replays them against the real provider [Pact Docs](https://docs.pact.io/), [How Pact Works](https://docs.pact.io/getting_started/how_pact_works). A JSON Schema contract validates the response shape and constraints directly. WireMock is an HTTP mock server for stubbing third-party or unavailable dependencies [WireMock Docs](https://wiremock.org/docs/), while JMH is the Java Microbenchmark Harness with controlled warmup and forked trials [OpenJDK JMH](https://github.com/openjdk/jmh).

Mental model:

```text
Consumer test --generates--> pact / schema expectation
                                  |
                         Pact Broker / checked-in schema
                                  |
Provider verification --replays--> real provider -> pass/fail -> can-i-deploy gate

Critical journey -> E2E smoke (real HTTP server + PostgreSQL container)
Risk of regression -> performance smoke (coarse, generous budget)
Real measurement -> JMH project (warmup + measurement + fork, dedicated runner)
```

Learning outcomes:

- design consumer-driven contracts and provider verification with Pact;
- validate JSON responses and interactions against a draft 2020-12 schema;
- use `can-i-deploy` and deployment recording as a release gate;
- choose a small, deterministic E2E smoke journey and clean data safely;
- distinguish a performance smoke budget from a JMH benchmark and avoid flaky timing assertions.

## 2. How it works (deep dive)

**Consumer-driven contracts with Pact.** In a consumer test, the Pact DSL defines an interaction: request method/path/headers and expected response status/headers/body. The consumer test runs against a mock provider backed by that interaction and writes a pact file. Pacts are published to a Pact Broker for provider verification, version tracking, and deployment gates [How Pact Works](https://docs.pact.io/getting_started/how_pact_works), [Consumer Testing](https://docs.pact.io/implementation_guides/jvm/consumer/junit5). Message/pact contracts describe asynchronous message payloads as well as HTTP interactions.

**Provider verification.** Provider verification is a JUnit test template. A provider test class is annotated `@Provider` and extended with `PactVerificationInvocationContextProvider`; `@TestTemplate` methods call `context.verifyInteraction()` for each pact interaction. Pacts come from `@PactFolder` or a broker; `@State` methods set up provider data for a named state. Publishing results to the broker uses `pact.verifier.publishResults=true` and provider version properties on the test JVM [Provider Verification](https://docs.pact.io/implementation_guides/jvm/provider/junit5). The JUnit support artifact is `au.com.dius.pact.consumer:junit5` (latest Maven metadata 4.7.7 at verification time).

**Broker gates.** `can-i-deploy` checks the compatibility matrix between an application version and an environment, and `record-deployment` records that a version is deployed. Put `can-i-deploy` in the deployment pipeline for consumer and provider versions, and verify provider changes before deploying [can-i-deploy](https://docs.pact.io/pact_broker/can_i_deploy).

**Schema contracts.** JSON Schema draft 2020-12 describes required fields, types, ranges, patterns, and `additionalProperties` [JSON Schema 2020-12](https://json-schema.org/draft/2020-12/). NetworkNT JSON Schema Validator 3.0.9 creates a registry with `SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)`, loads a schema, and returns a list of validation errors from `schema.validate(instance)` [NetworkNT](https://github.com/networknt/json-schema-validator). A checked-in interaction file pairs the consumer expectation with the schema; the contract test validates both the recorded consumer expectation and the actual provider output. `additionalProperties: false` makes additive provider fields fail until the contract is deliberately updated.

**E2E smoke.** Pick a handful of critical journeys: create a resource, read it, list/filter it, hit the important error paths. Start the application with `@SpringBootTest(webEnvironment = RANDOM_PORT)` and `@AutoConfigureRestTestClient`; use `RestTestClient` to send requests and verify status, headers, and bodies [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html), [RestTestClient.BodySpec](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/test/web/servlet/client/RestTestClient.BodySpec.html). Because HTTP client/server work runs in separate threads and transactions, clean the database in `@BeforeEach` instead of relying on rollback. Keep E2E tiny; detailed cases belong in slices and integration tests.

**Diagnosability and artifacts.** On E2E failure, capture server logs, status codes, response bodies, correlation IDs, and database state. Use deterministic fixtures and idempotent setup so reruns explain the failure. Avoid arbitrary sleeps; use synchronous assertions on the real response. For browser E2E, capture screenshots/traces, but API-level smoke is usually faster and less brittle for backend volumes.

**WireMock and third-party stubs.** WireMock matches requests and returns configured responses, supports response templating, configurable delays and fault injection, record/playback, JUnit Jupiter integration, standalone/Docker/Testcontainers, and Spring Boot integration [WireMock Docs](https://wiremock.org/docs/). Use it to stub third-party or unstable services in tests. A mock server reflects your stubbing assumptions rather than a real provider, so keep provider/Pact or schema contract verification as the compatibility check.

**Performance testing.** JMH is the Java Microbenchmark Harness: benchmark classes use `@Benchmark`, `@Warmup`, `@Measurement`, `@Fork`, and `@State`, with annotation or bytecode processing required in a standalone project; `jmh-core` alone is not enough and JMH is not used like JUnit [OpenJDK JMH](https://github.com/openjdk/jmh). JMH forks trials by default, so each trial runs in a fresh JVM process to reduce JIT and OS noise. In normal CI, use coarse smoke budgets with generous thresholds to catch large regressions; do not assert tight latency numbers on shared runners. Gradle projects can use the `me.champeau.jmh` plugin in a dedicated benchmark module; Maven projects use the JMH archetype/annotation processor.

**CI placement.** Run consumer tests/schema checks on pull requests, provider verification when a pact or provider changes, `can-i-deploy` before deployment, E2E smoke pre-merge and post-deploy, and JMH benchmarks nightly or on performance-sensitive changes. A failure in a contract or smoke test should block the pipeline instead of being ignored as flaky.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / JUnit 6.1.3 / Testcontainers 2.0.5)

Checked-in schema and interaction used by `code/java-testing/`:

```json
{
  "$schema": "https://json-schema.org/draft/2020-12/schema",
  "$id": "https://bible.example.test/contracts/catalog-book-response.schema.json",
  "title": "CatalogBookResponse",
  "type": "object",
  "required": ["isbn", "title", "pages"],
  "additionalProperties": false,
  "properties": {
    "isbn": {"type": "string", "pattern": "^[0-9]{13}$"},
    "title": {"type": "string", "minLength": 1, "maxLength": 200},
    "pages": {"type": "integer", "minimum": 1, "maximum": 5000}
  }
}
```

```json
{
  "contract": "book-api -> catalog-service",
  "consumer": "book-api",
  "provider": "catalog-service",
  "interaction": "fetch a known catalog book",
  "request": {
    "method": "GET",
    "path": "/internal/catalog/9780134685991",
    "headers": {"Accept": "application/json"}
  },
  "response": {
    "status": 200,
    "body": {"isbn": "9780134685991", "title": "Effective Java", "pages": 416}
  }
}
```

Contract validation with NetworkNT 3.0.9 and Jackson 3:

```java
private static final JsonMapper JSON = JsonMapper.builder().build();
private static final SchemaRegistry REGISTRY =
        SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);

@Test
void providerResponseSatisfiesConsumerContractAndSchema() throws Exception {
    JsonNode contract = load("/contracts/catalog-book-interaction.json");
    String isbn = contract.at("/response/body/isbn").asString();
    CatalogBook response = new CatalogController().get(isbn);
    JsonNode responseJson = JSON.readTree(JSON.writeValueAsString(response));

    assertThat(REGISTRY.getSchema(JSON.writeValueAsString(load(
            "/contracts/catalog-book-response.schema.json"))).validate(responseJson)).isEmpty();
    assertThat(responseJson).isEqualTo(contract.at("/response/body"));
}
```

Consumer-driven Pact tests use `au.com.dius.pact.consumer:junit5` on the consumer side and a provider `@TestTemplate`:

```java
@Provider("catalog-service")
@PactFolder("pacts")
class CatalogProviderPactTest {

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifyPact(PactVerificationContext context) {
        context.verifyInteraction();
    }
}
```

The provider sets up state methods with `@State("known catalog book")` and publishes results with `pact.verifier.publishResults=true` plus provider version properties when running in CI [Provider Verification](https://docs.pact.io/implementation_guides/jvm/provider/junit5). `can-i-deploy` checks the broker compatibility matrix before deployment [can-i-deploy](https://docs.pact.io/pact_broker/can_i_deploy).

E2E smoke through the real HTTP server and shared PostgreSQL container:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(PostgresTestConfig.class)
class E2eSmokeTest {

    @Autowired RestTestClient client;
    @Autowired BookRepository repository;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    @Test
    void criticalJourneyCreatesReadsListsAndRejectsDuplicateAndMissing() {
        client.post().uri("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"title":"Effective Java","author":"Joshua Bloch","isbn":"9780134685991","pages":416}
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists(HttpHeaders.LOCATION);

        client.get().uri("/api/books?author={author}", "Joshua Bloch")
                .exchange()
                .expectStatus().isOk()
                .expectBody(BookResponse[].class)
                .value(books -> assertThat(books).hasSize(1));
    }
}
```

Performance smoke with a generous budget (not a benchmark):

```java
@Test
void isbnValidationBulkSmokeStaysWithinGenerousBudget() {
    int checksum = runValidation("9780134685991", 5_000);
    assertThat(checksum).isEqualTo(5_000);

    long start = System.nanoTime();
    int valid = runValidation("9780134685991", 100_000);
    Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

    assertThat(valid).isEqualTo(100_000);
    assertThat(elapsed).isLessThan(Duration.ofSeconds(5));
}
```

Real performance measurement belongs in a JMH module, for example a Maven or Gradle project with the JMH annotation processor and a benchmark such as:

```java
@Benchmark
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3)
@Measurement(iterations = 5)
@Fork(1)
public int validateIsbn(Blackhole blackhole) {
    int valid = IsbnValidator.isValid("9780134685991") ? 1 : 0;
    blackhole.consume(valid);
    return valid;
}
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / module | What it provides |
|---|---|---|
| Spring Boot 4.2 `RestTestClient` | `@SpringBootTest(RANDOM_PORT)` + `@AutoConfigureRestTestClient` | Real-server HTTP smoke tests with relative links [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) |
| Testcontainers 2.0.5 | `spring-boot-testcontainers`, `PostgreSQLContainer` | Real PostgreSQL for E2E smoke with shared cached context |
| JSON Schema draft 2020-12 | NetworkNT 3.0.9 `SchemaRegistry` | Schema validation with structured `Error` list [NetworkNT](https://github.com/networknt/json-schema-validator) |
| Pact JVM consumer/provider | `au.com.dius.pact.consumer:junit5`, `PactVerificationInvocationContextProvider` | Consumer pacts, provider verification, broker publishing [Pact Provider](https://docs.pact.io/implementation_guides/jvm/provider/junit5) |
| Pact Broker gates | `can-i-deploy`, `record-deployment` | Version compatibility and deployment environment tracking [can-i-deploy](https://docs.pact.io/pact_broker/can_i_deploy) |
| WireMock | HTTP mock server with JUnit Jupiter support | Request matching, fault/latency injection, record/playback [WireMock](https://wiremock.org/docs/) |
| JMH | `@Benchmark`, `@Warmup`, `@Measurement`, `@Fork`, `@State` | Controlled JVM benchmark harness with annotation processing [JMH](https://github.com/openjdk/jmh) |
| Deterministic `Clock` | Boot bean + `Clock.fixed` | Reproducible timestamps in contract/E2E fixtures |

## 5. Alternatives and trade-offs

- **Consumer-driven contracts vs JSON Schema:** Pact verifies actual consumer interactions and supports broker version gates; JSON Schema validates shape/constraints and is simple to check in one repository. Use Pact across independently deployed services with a broker; use schema checks for documented public payloads or simple internal interfaces. Combining both is reasonable.
- **Contract tests vs E2E:** contracts are fast, precise, and pinpoint interface drift; E2E verifies real deployment composition and critical journeys. Contract tests cannot prove database or network configuration; E2E cannot cover every field cheaply. Use contracts for breadth and a tiny E2E suite for critical paths.
- **Pact broker vs checked-in pact files:** a broker enables versioning, provider verification history, and `can-i-deploy`; checked-in files are simpler for a single repository but lack environment and version lifecycle. For a single lab or monorepo, schema + interaction files are enough; for multiple deployables, use a broker.
- **API E2E vs browser E2E:** API smoke is faster, less brittle, and directly verifies backend contracts; browser tests add UI/browser coverage at higher maintenance cost. Add browser tests only when frontend behavior is the risk.
- **WireMock vs real provider:** WireMock stubs dependencies for fast tests and fault injection; it can drift from the provider. Pair stubs with provider verification/contract tests.
- **Performance smoke vs JMH:** smoke tests guard coarse regressions in normal CI with generous thresholds; JMH produces statistically meaningful measurements in a dedicated environment. Do not turn a shared CI runner into a benchmark.
- **When to skip E2E:** non-critical CRUD, rare admin paths, and behavior covered by slices/contracts; monitor those paths in production instead.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Two deployables share an HTTP/message API | Pact consumer tests + provider verification + `can-i-deploy` | Full-stack E2E for every field |
| Public JSON payload shape | JSON Schema draft 2020-12 validation in CI | Manual doc review only |
| Third-party/unstable dependency | WireMock stub/contract test | Live calls in CI |
| Critical create/read/error journey | Small API E2E smoke with real server + DB | Huge E2E suite on every PR |
| Additive field in provider response | Deliberate schema/contract update | Silent breaking change |
| Latency/throughput question | JMH benchmark in a dedicated project | Timing assertion on shared CI |
| Large regression guard in normal CI | Coarse performance smoke with generous budget | Tight microsecond thresholds |
| Deployment gate | Contract compatibility + smoke check | Deploying on unit tests alone |

## 7. Production checklist

- [ ] Every service boundary has an owner, consumer contract/schema, and CI verification.
- [ ] Provider verification runs against pacts; `can-i-deploy` gates deployment.
- [ ] E2E smoke covers a small critical journey set and cleans data explicitly.
- [ ] E2E failures preserve logs, response bodies, correlation IDs, and database state.
- [ ] Test data and auth are isolated; no production data or secrets in tests.
- [ ] Performance smoke budgets are generous; JMH benchmarks run in a controlled environment.
- [ ] Flaky contract/E2E tests have an owner and are fixed at the root cause.

## 8. Pitfalls

1. **Provider not verified:** consumer pact tests pass locally while the provider lacks the field or changes status; run provider verification in CI and gate deployment.
2. **Huge brittle E2E suite:** slow, coupled, and hard to diagnose; keep only critical journeys and push detail to slices/contracts.
3. **Shared test data/accounts:** tests interfere when run together or in parallel; create or delete data per test.
4. **Assuming transaction rollback in E2E:** HTTP server threads commit independently; clean rows in `@BeforeEach` or use a reset step.
5. **No failure artifacts:** logs/bodies/traces absent makes E2E failures expensive; capture them on failure.
6. **Ignoring message contracts:** async payloads drift if only HTTP is checked; add message/pact contracts for queues/topics.
7. **Flaky performance assertions:** timing thresholds on shared runners fail from noise; use coarse smoke budgets and JMH for real measurement.
8. **Treating WireMock as provider verification:** stubs reflect the test author's assumptions; verify the real provider contract separately.

## 9. Verified example

Path: `code/java-testing/` — run `./gradlew --no-daemon test build`.

- `ContractTest` (5 tests): interaction metadata; consumer expectation validates against the draft 2020-12 schema; `CatalogController` provider output matches schema and interaction body; schema rejects missing required fields, invalid types/ranges, and unknown fields; additive field fails until contract changes.
- `E2eSmokeTest` (3 tests): create -> read -> list -> duplicate 409 -> missing 404; validation failure returns safe problem detail and records zero rows; catalog provider endpoint shape and 404.
- `PerformanceSmokeTest` (2 tests): 100,000 ISBN validations and 100,000 normalizations stay under generous 5-second smoke budgets after warmup; JMH is documented for real measurements.
- The full lab passes 58 tests with the shared PostgreSQL 19 container and `RestTestClient`.

## 10. Self-check

1. How does consumer-driven contract testing prevent integration breakage, and how does provider verification run?
2. How do JSON Schema contracts complement Pact, and when is each enough?
3. How does `can-i-deploy` fit into CI and deployment?
4. Which journeys belong in an E2E smoke suite, and how do you isolate their data?
5. How do performance smoke budgets differ from JMH benchmarks?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Pact Documentation](https://docs.pact.io/) | official | Contract testing model | 2026-12-23 |
| 2 | [Pact Docs: How Pact Works](https://docs.pact.io/getting_started/how_pact_works) | official | Consumer pacts, broker, provider verification | 2026-12-23 |
| 3 | [Pact JVM: Consumer Testing](https://docs.pact.io/implementation_guides/jvm/consumer/junit5) | official | Consumer DSL, JUnit support, message contracts | 2026-12-23 |
| 4 | [Pact JVM: Provider Verification](https://docs.pact.io/implementation_guides/jvm/provider/junit5) | official | `@Provider`, `@TestTemplate`, `@PactFolder`, provider states, publishing | 2026-12-23 |
| 5 | [Pact Broker: can-i-deploy](https://docs.pact.io/pact_broker/can_i_deploy) | official | Compatibility gate and deployment recording | 2026-12-23 |
| 6 | [JSON Schema Draft 2020-12](https://json-schema.org/draft/2020-12/) | official | Schema dialect and keywords | 2026-12-23 |
| 7 | [NetworkNT JSON Schema Validator](https://github.com/networknt/json-schema-validator) | official | `SchemaRegistry`, `Schema.validate`, error list | 2026-12-23 |
| 8 | [OpenJDK JMH](https://github.com/openjdk/jmh) | official | Java Microbenchmark Harness, annotations, standalone project, forking | 2026-12-23 |
| 9 | [WireMock Documentation](https://wiremock.org/docs/) | official | HTTP mocking, response templating, delays/fault injection | 2026-12-23 |
| 10 | [Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) | official | `RANDOM_PORT`, `RestTestClient`, separate HTTP transactions | 2026-12-23 |
| 11 | [Spring Framework 7.1.1: RestTestClient.BodySpec](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/test/web/servlet/client/RestTestClient.BodySpec.html) | official | Response body verification API | 2026-12-23 |
| 12 | `sources/excerpts/08-contract-and-e2e-testing.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-testing/`), and verification record.
