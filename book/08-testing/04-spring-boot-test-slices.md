---
id: 08.spring-boot-test-slices
title: Spring Boot Test Slices and Mocking
part: 08-testing
chapter: 4
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  junit: "6.1.3"
sources:
  - id: spring-boot-4-2-testing-index
    type: official
    locator: "Spring Boot 4.2 Reference: Testing"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/index.html"
  - id: spring-boot-4-2-test-modules
    type: official
    locator: "Spring Boot 4.2 Reference: Test Modules"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html"
  - id: spring-boot-4-2-testing-spring-boot-applications
    type: official
    locator: "Spring Boot 4.2 Reference: Testing Spring Boot Applications"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html"
  - id: spring-boot-4-2-test-auto-configuration-slices
    type: official
    locator: "Spring Boot 4.2 Appendix: Test Slices"
    url: "https://docs.spring.io/spring-boot/4.2/appendix/test-auto-configuration/slices.html"
  - id: spring-boot-4-2-test-scope-dependencies
    type: official
    locator: "Spring Boot 4.2 Reference: Test Scope Dependencies"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/test-scope-dependencies.html"
  - id: spring-framework-7-1-test-context-caching
    type: official
    locator: "Spring Framework 7.1 Reference: Context Caching"
    url: "https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/ctx-management/caching.html"
  - id: spring-framework-7-1-test-bean-overriding
    type: official
    locator: "Spring Framework 7.1 Reference: Bean Overriding in Tests"
    url: "https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html"
  - id: spring-framework-7-1-test-dirtiescontext
    type: official
    locator: "Spring Framework 7.1 Reference: @DirtiesContext"
    url: "https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-dirtiescontext.html"
  - id: packet-08-spring-boot-test-slices
    type: internal
    locator: "sources/excerpts/08-spring-boot-test-slices.md"
prerequisites:
  - 08.testcontainers-integration
related:
  - 08.contract-and-e2e-testing
tags:
  - testing
  - spring-boot
  - slices
---

# Spring Boot Test Slices and Mocking

> **TL;DR.** Boot 4.2.1 test slices load only the auto-configuration and components for one layer: `@WebMvcTest` for MVC, `@DataJpaTest` for JPA, `@JsonTest` for JSON, and `@RestClientTest` for REST clients. Use `@MockitoBean` to replace collaborators at the slice edge, keep configurations uniform so Spring's context cache is reused, and keep a full `@SpringBootTest` + Testcontainers test for real wiring.

## 1. Why it matters / mental model

Starting the entire application for every controller, repository, or JSON test makes the suite slow and couples failures to unrelated beans. A slice loads only what the layer needs; a controller slice gives fast validation/error-mapping feedback, a JPA slice tests queries and mapping, and a JSON slice tests serialization. The trade-off is that mocked collaborators and filtered auto-configuration can hide wiring bugs, so slices complement rather than replace a full integration test.

Boot 4.2 splits focused slices into feature `-test` modules such as `spring-boot-webmvc-test`, `spring-boot-data-jpa-test`, and `spring-boot-restclient-test`, while `spring-boot-test-autoconfigure` supplies auto-configured test support such as `@JsonTest` [Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/index.html), [Test Modules](https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html).

Mental model:

```text
@WebMvcTest        controllers, @ControllerAdvice, MVC config, MockMvc
                   collaborators replaced with @MockitoBean
@DataJpaTest       entities, repositories, TestEntityManager, SQL logging, rollback
@JsonTest          JSON mapper, JacksonTester / JsonPath assertions
@RestClientTest    REST client under test + MockRestServiceServer
@SpringBootTest    full context (optionally real server) + Testcontainers for wiring

Spring TestContext cache key:
  locations + classes + profiles + property sources + context customizers (bean overrides)
  default max 32 contexts, LRU eviction
```

Learning outcomes:

- choose the narrowest slice that proves a boundary's behavior;
- know which components and auto-configurations each slice loads;
- replace collaborators with `@MockitoBean`/`@MockitoSpyBean` and use `TestEntityManager`, `JacksonTester`, and `MockRestServiceServer`;
- keep slice configurations uniform and diagnose context-cache misses;
- decide when a slice is insufficient and a full integration test is required.

## 2. How it works (deep dive)

**Test bootstrap and context caching.** `@…Test` annotations search upward for `@SpringBootApplication`/`@SpringBootConfiguration`. Spring caches contexts by configuration, including classes, locations, active profiles, property sources, context customizers, and bean overrides; the default maximum is 32 contexts, evicted in LRU order [Context Caching](https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/ctx-management/caching.html). Each distinct `@MockitoBean` set, profile, or property source creates a new cache key. `@DirtiesContext` marks a context dirty and removes it from the cache; use it only when state genuinely cannot be reset otherwise [@DirtiesContext](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-dirtiescontext.html). Context caching is per JVM; forked test JVMs do not share cached contexts.

**`@SpringBootTest` and HTTP clients.** `@SpringBootTest` defaults to `MOCK` web environment; `webEnvironment = RANDOM_PORT` starts a real embedded server on a random port. `@AutoConfigureMockMvc` provides `MockMvc`/`MockMvcTester`; `@AutoConfigureRestTestClient` autowires a `RestTestClient` that resolves relative links to the running server and provides a response verification API [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html). Use `MockMvc`/`MockMvcTester` for fast MVC behavior without a server, and `RestTestClient` with `RANDOM_PORT` when real server serialization, filters, or network behavior matters.

**`@WebMvcTest`.** From `spring-boot-webmvc-test`, it auto-configures Spring MVC and limits scanned beans to `@Controller`, `@ControllerAdvice`, `@JacksonComponent`, converters, filters, interceptors, `WebMvcConfigurer`, `WebMvcRegistrations`, and argument resolvers; regular `@Component` and `@ConfigurationProperties` beans are not scanned unless enabled explicitly. It auto-configures `MockMvc` and often uses `@MockitoBean` for required services. Multiple slice annotations in one test class are not supported; pick one slice and add needed `@AutoConfigure…` annotations [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html).

**`@DataJpaTest`.** From `spring-boot-data-jpa-test`, it scans `@Entity` classes, configures Spring Data JPA repositories, uses an embedded database when available, enables SQL logging by default, and rolls back each test by default. `TestEntityManager` is available for JPA setup/flush; `@AutoConfigureTestDatabase(replace = Replace.NONE)` uses a real database. For PostgreSQL-specific behavior, pair it with a Testcontainers DataSource or use a full integration test [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html).

**`@JsonTest`.** From `spring-boot-test-autoconfigure`, it auto-configures the available JSON mapper (Jackson `JsonMapper`, `@JacksonComponent` beans and `JacksonModule`s; Gson; Jsonb) and provides `JacksonTester`/`BasicJsonTester`, which integrate with AssertJ/JSONAssert/JsonPath for readable JSON assertions [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html).

**`@RestClientTest`.** From `spring-boot-restclient-test`, it auto-configures JSON support, a `RestClient.Builder`, and `MockRestServiceServer`; specify the client bean(s) with `value` or `components`. When the client uses `RestClient.Builder`, use the full URI in `MockRestServiceServer` expectations [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html).

**Mocking collaborators.** `@MockitoBean` replaces a bean with a Mockito mock, `@MockitoSpyBean` wraps a real bean in a spy, and `@TestBean` supplies a test instance; all are part of the context cache key [Bean Overriding](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html). Mock only the slice's outside collaborators (for example `BookService` in `@WebMvcTest`), never the bean under test. Reset stubs between tests; Spring resets `@MockitoBean` mocks after each test method.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / JUnit 6.1.3)

Slice starters in `code/java-testing/build.gradle.kts`:

```kotlin
testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
testImplementation("org.springframework.boot:spring-boot-starter-jackson-test")
testImplementation("org.springframework.boot:spring-boot-starter-restclient-test")
```

Controller slice with a mocked service and ProblemDetail assertions:

```java
@WebMvcTest(controllers = BookController.class)
class BookControllerSliceTest {

    @Autowired MockMvc mvc;
    @MockitoBean BookService service;

    @Test
    void createValidBookReturns201AndLocation() throws Exception {
        given(service.create(any(CreateBookRequest.class))).willReturn(response(7L, "Effective Java"));

        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Effective Java","author":"Joshua Bloch","isbn":"9780134685991","pages":416}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/books/7")))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void unsupportedContentTypeReturns415ProblemDetail() throws Exception {
        mvc.perform(post("/api/books")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("title=Effective Java"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
```

Data JPA slice with `TestEntityManager` and rollback verification:

```java
@DataJpaTest
class BookRepositorySliceTest {

    @Autowired BookRepository repository;
    @Autowired TestEntityManager entityManager;

    @Test
    void uniqueIsbnConstraintIsEnforcedOnFlush() {
        repository.saveAndFlush(new Book("First", "Author", "9780134685991", 100, NOW));
        assertThatThrownBy(() -> repository.saveAndFlush(
                new Book("Second", "Author", "9780134685991", 120, NOW)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rollbackLeavesNoRow() {
        repository.saveAndFlush(new Book("Rollback Probe", "Probe", "9999999999999", 10, NOW));
        TestTransaction.end();
        assertThat(repository.findByIsbn("9999999999999")).isEmpty();
    }
}
```

JSON slice with `JacksonTester`:

```java
@JsonTest
class BookJsonSliceTest {

    @Autowired JacksonTester<BookResponse> bookJson;
    @Autowired JacksonTester<CreateBookRequest> requestJson;

    @Test
    void serializesBookResponseWithExpectedFields() throws Exception {
        BookResponse book = new BookResponse(42L, "Effective Java", "Joshua Bloch",
                "9780134685991", 416, Instant.parse("2026-12-23T10:15:30Z"));

        assertThat(bookJson.write(book))
                .hasJsonPathNumberValue("@.id", 42)
                .hasJsonPathStringValue("@.title", "Effective Java");
    }
}
```

REST client slice with `MockRestServiceServer`:

```java
@RestClientTest(CatalogClient.class)
class CatalogClientSliceTest {

    @Autowired CatalogClient client;
    @Autowired MockRestServiceServer server;

    @Test
    void fetchesCatalogBook() {
        server.expect(requestTo("http://localhost:8081/internal/catalog/9780134685991"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"isbn":"9780134685991","title":"Effective Java","pages":416}
                        """, MediaType.APPLICATION_JSON));

        CatalogBook book = client.fetch("9780134685991");
        assertThat(book).isEqualTo(new CatalogBook("9780134685991", "Effective Java", 416));
        server.verify();
    }
}
```

Full-context wiring test with `RestTestClient`:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(PostgresTestConfig.class)
class E2eSmokeTest {
    @Autowired RestTestClient client;
    // critical create -> read -> list -> error journey
}
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / module | What it provides |
|---|---|---|
| Boot 4.2 test modules | `spring-boot-webmvc-test`, `spring-boot-data-jpa-test`, `spring-boot-restclient-test`, `spring-boot-test-autoconfigure` | Focused slices with feature-specific imports [Test Modules](https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html) |
| `@WebMvcTest` | `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` | MVC slice with `MockMvc` and `@MockitoBean` [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) |
| `@DataJpaTest` | `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest` | JPA/repository slice with `TestEntityManager` and rollback [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) |
| `@JsonTest` | `org.springframework.boot.test.autoconfigure.json.JsonTest` | JSON mapper slice with `JacksonTester` [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) |
| `@RestClientTest` | `org.springframework.boot.restclient.test.autoconfigure.RestClientTest` | REST client slice with `MockRestServiceServer` [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) |
| Bean overrides | `@MockitoBean`, `@MockitoSpyBean`, `@TestBean` | Context bean replacement, part of cache key [Bean Overriding](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html) |
| Real-server HTTP test | `@SpringBootTest(RANDOM_PORT)` + `@AutoConfigureRestTestClient` | `RestTestClient` relative-link requests and response verification [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) |
| Test slices appendix | `spring-boot-4.2` test slices appendix | Inspect imported auto-configuration per slice [Test Slices](https://docs.spring.io/spring-boot/4.2/appendix/test-auto-configuration/slices.html) |

## 5. Alternatives and trade-offs

- **Slice vs full `@SpringBootTest`:** slices are fast and focused but replace outside-layer beans; full context verifies real wiring, filters, serialization, and database behavior at higher cost. Use both: slices for detailed boundary cases, one full integration test for the critical wiring.
- **`MockMvc` vs `MockMvcTester` vs `RestTestClient`:** `MockMvc` is mature and flexible; `MockMvcTester` adds AssertJ assertions; `RestTestClient` exercises a real server. Use `MockMvcTester`/AssertJ in controller slices and `RestTestClient` for E2E smoke.
- **`@DataJpaTest` with H2 vs real PostgreSQL:** H2 is fast and needs no Docker, but misses PostgreSQL dialect/constraint behavior. Use H2 for simple repository mapping and PostgreSQL Testcontainers when engine behavior matters.
- **`@MockitoBean` vs real collaborator:** mocking a service isolates controller behavior and avoids setup; it does not verify that the real controller-to-service contract matches. Add an integration/E2E test for wiring.
- **Context diversity vs startup cost:** every distinct configuration creates a new cached context. Reuse the same slice style, properties, and override set across tests; use `@DirtiesContext` only when necessary.
- **When to skip a slice:** tiny applications or simple CRUD endpoints may get enough coverage from a full integration test; a slice that costs more maintenance than it saves adds ceremony.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Controller validation, advice, headers, error mapping | `@WebMvcTest` + `MockMvc`/`MockMvcTester` | Starting a full DB/context |
| Repository queries, entity mapping | `@DataJpaTest` slice | Mocking repositories |
| PostgreSQL-specific SQL or constraints | Testcontainers-backed integration test | H2-only evidence for engine behavior |
| JSON field names/formatting | `@JsonTest` + `JacksonTester` | Full Spring context |
| REST client request/response mapping | `@RestClientTest` + `MockRestServiceServer` | Real external service calls |
| Critical wiring, filters, serialization, transactions | `@SpringBootTest(RANDOM_PORT)` + container | Slice-only coverage for production wiring |
| Shared test state | Reset data or use a new context only if unavoidable | `@DirtiesContext` on every class |

## 7. Production checklist

- [ ] Each test class chooses the narrowest slice that proves its boundary.
- [ ] Collaborators are replaced with `@MockitoBean`/`@MockitoSpyBean`; the class under test is real.
- [ ] Tests use the current Boot 4.2 slice annotations and module imports.
- [ ] Context configurations are uniform; context count and startup time are reviewed.
- [ ] Success, validation, not-found, conflict, and content-type error paths are covered.
- [ ] At least one full-context integration/E2E test covers real wiring and database behavior.
- [ ] `@DirtiesContext` is rare and justified; data is reset without discarding contexts.

## 8. Pitfalls

1. **Missing advice/config in `@WebMvcTest`:** `@ControllerAdvice` is scanned, but custom configuration/beans outside the slice need explicit import; test 400/404/409/415 responses to catch gaps.
2. **Using H2 to prove PostgreSQL behavior:** H2 misses dialect and constraint details; use PostgreSQL Testcontainers for engine-specific risks.
3. **Mocking the class under test:** replacing the controller/service with a mock proves nothing about its behavior; mock only outside collaborators.
4. **Many context configurations:** unique profiles/properties/overrides create new contexts and slow the suite; keep configs uniform and read the context cache log when diagnosing startup cost.
5. **Rollback hiding flush/constraint bugs:** rolled-back tests may not flush or observe DB errors; call `saveAndFlush` or assert constraint behavior explicitly.
6. **Combining multiple `@…Test` slices in one class:** unsupported; choose one slice and add required `@AutoConfigure…` annotations.
7. **Too many `@DirtiesContext` uses:** evicts cached contexts and slows every following test; prefer cleanup.

## 9. Verified example

Path: `code/java-testing/` — run `./gradlew --no-daemon test build`.

- `BookControllerSliceTest` (6 tests): `@WebMvcTest(controllers = BookController.class)` with `@MockitoBean BookService`; 200 book JSON, 201 + Location + captured request, 400 ProblemDetail with field errors and no service interaction, 404, 409 duplicate ISBN, and 415.
- `BookRepositorySliceTest` (4 tests): `@DataJpaTest` with H2; save/find/exists, case-insensitive author query ordered by title, unique ISBN violation on flush, and `TestTransaction.end()` rollback.
- `BookJsonSliceTest` (3 tests): `@JsonTest` + `JacksonTester`; response serialization fields, request deserialization, and round-trip.
- `CatalogClientSliceTest` (2 tests): `@RestClientTest(CatalogClient.class)` + `MockRestServiceServer`; full-URI GET success and 404 propagation.
- The shared `@SpringBootTest(RANDOM_PORT)` + `@AutoConfigureRestTestClient` context with Testcontainers covers wiring in `TestcontainersIntegrationTest` and `E2eSmokeTest`; the full lab passes 58 tests.

## 10. Self-check

1. Which components and auto-configurations does each slice load and exclude?
2. How do you replace collaborators in Boot 4.2.1 tests, and how do overrides affect context caching?
3. Why can a slice pass while the real application wiring fails?
4. When do you need `@SpringBootTest` over a slice, and which web environment?
5. What makes a context cache hit, and what invalidates it?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot 4.2: Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/index.html) | official | Test module split and starter libraries | 2026-12-23 |
| 2 | [Spring Boot 4.2: Test Modules](https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html) | official | Feature-specific `-test` modules | 2026-12-23 |
| 3 | [Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) | official | Slice behavior, `MockMvc`, `RestTestClient`, `@MockitoBean` | 2026-12-23 |
| 4 | [Spring Boot 4.2 Appendix: Test Slices](https://docs.spring.io/spring-boot/4.2/appendix/test-auto-configuration/slices.html) | official | Auto-configuration imported per slice | 2026-12-23 |
| 5 | [Spring Boot 4.2: Test Scope Dependencies](https://docs.spring.io/spring-boot/4.2/reference/testing/test-scope-dependencies.html) | official | Starter-provided test libraries | 2026-12-23 |
| 6 | [Spring Framework 7.1: Context Caching](https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/ctx-management/caching.html) | official | Cache key, LRU max 32, per-JVM cache | 2026-12-23 |
| 7 | [Spring Framework 7.1: Bean Overriding in Tests](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html) | official | `@MockitoBean`, `@MockitoSpyBean`, `@TestBean` | 2026-12-23 |
| 8 | [Spring Framework 7.1: @DirtiesContext](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-dirtiescontext.html) | official | Context eviction semantics | 2026-12-23 |
| 9 | `sources/excerpts/08-spring-boot-test-slices.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-testing/`), and verification record.
