---
id: 02.spring-boot-testing-overview
title: Spring Boot Testing Slices
part: 02-spring-boot-4-2
chapter: 6
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "25"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  junit: "6.1.3"
  testcontainers: "2.0.5"
sources:
  - id: spring-boot-4-2-testing-index
    type: official
    locator: "Testing; general-purpose and focused -test modules; starter-test; JUnit 4 vintage engine"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/index.html"
  - id: spring-boot-4-2-test-modules
    type: official
    locator: "Test Modules table: data-jpa-test, jdbc-test, restclient-test, webflux-test, webmvc-test"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html"
  - id: spring-boot-4-2-test-scope-dependencies
    type: official
    locator: "Test Scope Dependencies: JUnit, Spring Test & Spring Boot Test, AssertJ, Hamcrest, Mockito, JSONassert, JsonPath, Awaitility"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/test-scope-dependencies.html"
  - id: spring-boot-4-2-testing-spring-boot-applications
    type: official
    locator: "Detecting Test Configuration; webEnvironment modes; MockMvc/RestTestClient; Mocking and Spying Beans; Auto-configured Tests; JSON/MVC/Data JPA/REST client slices; slicing"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html"
  - id: spring-boot-4-2-testcontainers
    type: official
    locator: "Using Spring Beans; Using the JUnit Extension; Lifecycle of Managed Containers; Service Connections; Dynamic Properties"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html"
  - id: spring-boot-4-2-test-auto-configuration-slices
    type: official
    locator: "Test Slices appendix"
    url: "https://docs.spring.io/spring-boot/4.2/appendix/test-auto-configuration/slices.html"
  - id: spring-boot-4-2-1-webmvctest-javadoc
    type: official
    locator: "WebMvcTest annotation and package"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/webmvc/test/autoconfigure/WebMvcTest.html"
  - id: spring-boot-4-2-1-datajpatest-javadoc
    type: official
    locator: "DataJpaTest annotation and package"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/data/jpa/test/autoconfigure/DataJpaTest.html"
  - id: spring-boot-4-2-1-json-test-javadoc
    type: official
    locator: "JsonTest annotation and package"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/autoconfigure/json/JsonTest.html"
  - id: spring-boot-4-2-1-restclienttest-javadoc
    type: official
    locator: "RestClientTest annotation and package"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/restclient/test/autoconfigure/RestClientTest.html"
  - id: spring-boot-4-2-1-serviceconnection-javadoc
    type: official
    locator: "ServiceConnection; FIELD/METHOD/ANNOTATION_TYPE targets; value/name/type"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/testcontainers/service/connection/ServiceConnection.html"
  - id: spring-framework-7-1-test-context-caching
    type: official
    locator: "Context Caching; cache key; test suites and forked processes"
    url: "https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/ctx-management/caching.html"
  - id: spring-framework-7-1-test-dirtiescontext
    type: official
    locator: "@DirtiesContext; class and method modes; cache eviction"
    url: "https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-dirtiescontext.html"
  - id: spring-framework-7-1-test-bean-overriding
    type: official
    locator: "Bean Overriding in Tests; @MockitoBean/@MockitoSpyBean; BeanOverrideStrategy; AOP proxies"
    url: "https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html"
  - id: spring-framework-7-1-test-transactions
    type: official
    locator: "Test-managed Transactions; Enabling and Disabling Transactions"
    url: "https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/tx.html"
  - id: spring-boot-4-0-migration-guide
    type: official
    locator: "Test Code; Starters; MockMvc/@SpringBootTest; TestRestTemplate; @MockBean/@SpyBean removal; @PropertyMapping"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide"
  - id: spring-boot-4-2-release-notes
    type: official
    locator: "RestTestClient/TestRestTemplate deprecation; managed versions"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes"
  - id: spring-boot-4-2-1-dependencies-pom
    type: official
    locator: "Dependency management properties: spring-framework.version, junit-jupiter.version, testcontainers.version, jackson-bom.version
      (BOOT-BOM)"
    url: "https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom"
  - id: junit-6-upgrading-guide
    type: official
    locator: "Upgrading to JUnit 6.0; baselines; versioning; removed modules; JSpecify"
    url: "https://github.com/junit-team/junit-framework/wiki/Upgrading-to-JUnit-6.0"
  - id: junit-6-1-3-release-notes
    type: official
    locator: "JUnit 6.1.3 release notes; 6.1.0 highlights"
    url: "https://docs.junit.org/6.1.3/release-notes.html"
  - id: testcontainers-2-0-0-release-notes
    type: official
    locator: "Testcontainers 2.0.0 main changes: JUnit 4 removal, testcontainers-* modules, package relocation"
    url: "https://github.com/testcontainers/testcontainers-java/releases/tag/2.0.0"
  - id: testcontainers-java-junit-5-docs
    type: official
    locator: "Jupiter/JUnit 5 extension; static vs instance @Container lifecycle; sequential caveat"
    url: "https://java.testcontainers.org/test_framework_integration/junit_5/"
  - id: testcontainers-java-postgres-module-docs
    type: official
    locator: "PostgreSQLContainer; testcontainers-postgresql dependency; driver hint"
    url: "https://java.testcontainers.org/modules/databases/postgres/"
  - id: testcontainers-java-startup-and-waits
    type: official
    locator: "Wait strategies vs startup strategies; default 60s port wait; withStartupTimeout; waitingFor"
    url: "https://java.testcontainers.org/features/startup_and_waits"
  - id: testcontainers-java-reuse
    type: official
    locator: "Reusable Containers (Experimental); opt-in; withReuse; CI caveat"
    url: "https://java.testcontainers.org/features/reuse/"
  - id: testcontainers-java-docker-environment
    type: official
    locator: "Docker environment discovery; Podman rootless Ryuk disable"
    url: "https://java.testcontainers.org/supported_docker_environment/"
  - id: testcontainers-java-configuration
    type: official
    locator: "Customizing Ryuk resource reaper; Disabling Ryuk"
    url: "https://java.testcontainers.org/features/configuration"
  - id: 1e6da264347e
    type: book
    locator: "Pro Spring Boot 4 (4th ed., 2026), Ch. 10 PDF pp. 282-295"
  - id: cb5f0f7eb327
    type: book
    locator: "Learning Spring Boot 4 (4th ed., 2026), Ch. 5 PDF pp. 187-206"
  - id: cd2a7b721de5
    type: book
    locator: "Testing Spring Boot Applications Demystified (2023), PDF pp. 53-82"
  - id: 7989556559b4
    type: book
    locator: "Cloud Native Spring in Action (2023), Ch. 3 PDF pp. 133-135; Ch. 8 PDF pp. 322-325"
  - id: research-packet-02-spring-boot-testing-overview
    type: internal
    locator: "sources/excerpts/02-spring-boot-testing-overview.md"
prerequisites:
  - 02.ioc-container-and-beans
  - 02.auto-configuration-and-starters
  - 02.web-mvc-and-rest
  - 02.configuration-and-profiles
related:
  - 08.junit-6-and-assertj
  - 08.spring-boot-test-slices
  - 02.migration-spring-boot-3-to-4
  - 07.cryptography-and-secrets
tags:
  - spring-boot
  - testing
---

# Spring Boot Testing Slices

> **TL;DR** — Spring Boot tests differ mainly in how much of the application context
> they load. A test slice loads one layer and a narrow set of auto-configurations;
> `@SpringBootTest` loads the whole application; Testcontainers adds real
> infrastructure when an embedded database cannot reproduce production behavior.
> In Spring Boot 4.2.1, slice annotations follow new module and package names, the
> web slice uses `@MockitoBean` instead of the removed `@MockBean`, and
> `@JsonTest` remains a deliberate exception in the older test-autoconfigure package.
> Choose the smallest context that can catch the risk, keep the context cache key
> stable, and use Spring-managed Testcontainers beans when a cached context depends on
> a container. All lab code is in `code/java-spring-boot-test-slices/` (21 tests).

## 1. Why it matters / mental model

A test suite is an engineering control system. It should fail loudly when behavior
breaks, run quickly enough that developers use it on every change, and point to the
right layer when it fails. Spring Boot makes it easy to start an entire application
in a test, which is both a gift and a trap. A suite full of `@SpringBootTest` classes
can load dozens of contexts, start servers and databases, and take minutes before the
first assertion runs. A suite full of mocked controllers can pass while the JSON
shape, validation, status code, or database query is broken. Slice tests exist to
place each risk in the cheapest context that still exercises the real machinery
involved.

The central mental model is a **risk ladder**, not a rigid pyramid:

```text
fast / narrow context                                                slow / broad context
──────────────────────────────────────────────────────────────────────────────────────
plain unit test  →  JSON or web slice  →  data slice  →  full @SpringBootTest  →  real server + container
no Spring          MockMvc, JsonTest      @DataJpaTest    full wiring + config     RANDOM_PORT + PostgreSQL
value objects      routing, validation,   SQL, mapping,   service→repo→HTTP        driver, dialect,
and algorithms     serialization, errors  rollback        cross-layer wiring       constraints, real I/O
   │                    │                      │                   │                       │
   └─ fast feedback     └─ API contract         └─ persistence     └─ integration          └─ high-fidelity
      no container         no database             no HTTP layer      risk                   infrastructure
```

Each rung loads a different **ApplicationContext shape** and answers a different
question. A web slice answers: "Does this controller map the request, validate the
body, convert the response, and map failures to the right HTTP contract?" A data
slice answers: "Do these entities, repository queries, and transactions behave as
the schema expects?" A full context answers: "Do all the parts wire together with
production-like configuration?" A Testcontainers test answers: "Does this work
against the real database engine, driver, and constraints rather than an in-memory
substitute?" The ladder is not a rule that every feature needs every rung. It is a
selection tool: pick the lowest-cost rung that observes the behavior you are
changing.

Spring Boot's test support is organized around that idea. Test support comes from
two general-purpose modules, `spring-boot-test` for core items and
`spring-boot-test-autoconfigure` for test auto-configuration, plus focused `-test`
modules for individual technologies
([Spring Boot 4.2: Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/index.html)).
Most projects use `spring-boot-starter-test`, which brings JUnit Jupiter, AssertJ,
Hamcrest, Mockito, JSONassert, JsonPath, and Awaitility
([Spring Boot 4.2: Test Scope Dependencies](https://docs.spring.io/spring-boot/4.2/reference/testing/test-scope-dependencies.html)).
In Boot 4.2, each technology also has a companion test starter; the migration guide
states that all test starter POMs bring `spring-boot-starter-test` transitively
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
The practical consequence is that dependency choice is part of test design: adding a
web test starter is the difference between a test that loads MVC infrastructure and
one that only has assertions on the classpath.

The lifecycle model matters just as much as the annotation model:

1. **Bootstrap** discovers the primary configuration class, unless the test declares
   its own configuration.
2. **Context loading** creates the context shape demanded by the test annotation.
   Slices restrict component scanning and import a narrow set of auto-configurations;
   `@SpringBootTest` loads the application configuration.
3. **Caching** keeps the context alive across tests that share the same configuration
   key. Reusing a context is usually the biggest speed win in a Spring test suite.
4. **Test execution** runs against the context. A slice test usually invokes a
   controller through MockMvc or a repository through a transaction; a full-context
   test may start a server or container.
5. **Teardown** rolls back test-managed transactions, closes contexts evicted by
   `@DirtiesContext`, and stops Testcontainers containers. The order of teardown
   between cached contexts and containers is a real reliability concern, not a
   cosmetic log message.

The cost of a test is dominated by what it starts, not by the number of assertions.
That is why the rest of this chapter moves from bootstrap and caching, through the
slice internals, to the lab that exercises every rung of the ladder.

### Learning outcomes

After this chapter you can:

- Explain how `@SpringBootTest` and slice annotations bootstrap, cache, and tear down
  Spring Boot test contexts on Java 25 / Spring Boot 4.2.1.
- Choose between a unit test, `@WebMvcTest`, `@DataJpaTest`, `@JsonTest`,
  `@RestClientTest`, `@SpringBootTest`, and a Testcontainers integration test based
  on the risk being tested.
- Write deterministic MockMvc tests for JSON responses, 201 `Location`, validation
  ProblemDetail 400, 404/409 ProblemDetail, 406, and 415 responses using
  `@MockitoBean` in Boot 4.2.
- Test JPA repositories with `@DataJpaTest`, verify rollback behavior, and explain
  when H2 is insufficient compared with PostgreSQL.
- Test JSON mapping with `@JsonTest` and `JacksonTester`, and REST clients with
  `@RestClientTest` and `MockRestServiceServer`.
- Bind a real PostgreSQL container to Spring Boot with `@ServiceConnection`, choose
  between Spring-managed containers and the Testcontainers JUnit extension, and avoid
  lifecycle and context-cache traps.
- Update Boot 3 / JUnit 5 / Testcontainers 1.x habits for Boot 4.2, JUnit 6.1.3,
  and Testcontainers 2.0.5.
- Diagnose slow, flaky, or false-positive tests by inspecting context cache keys,
  container logs, SQL logging, and test reports.

### Prerequisites and artifact

Read the IoC container chapter for bean scopes and dependency injection, the
auto-configuration chapter for conditional bean loading, the Spring MVC chapter for
controllers, validation, `ProblemDetail`, and content negotiation, and the
configuration chapter for property sources, profiles, and test overrides. Basic
JUnit 6 knowledge (annotations, assertions, lifecycle methods) is assumed; the
testing volume covers JUnit and AssertJ in depth.

The worked artifact is `code/java-spring-boot-test-slices/`, a small book API with a
JPA entity, repository, service, controller, exception handler, and REST client. Its
test suite contains 21 deterministic tests across six classes:

| Test class | Mechanism | Risk covered |
|---|---|---|
| `BookControllerTest` | `@WebMvcTest` + `MockMvc` + `@MockitoBean` | routing, JSON binding, validation, ProblemDetail, status codes, headers |
| `BookRepositoryTest` | `@DataJpaTest` + `TestEntityManager` | entity mapping, derived query, ordering, transaction rollback |
| `BookJsonTest` | `@JsonTest` + `JacksonTester` | JSON serialization/deserialization with Jackson 3 |
| `CatalogClientTest` | `@RestClientTest` + `MockRestServiceServer` | outgoing REST client request and error propagation |
| `BookApiIntegrationTest` | `@SpringBootTest` + `@AutoConfigureMockMvc` | full-context wiring, service + repository + HTTP stack |
| `PostgresIntegrationTest` | `@SpringBootTest(RANDOM_PORT)` + `RestTestClient` + `@ServiceConnection` | real server + PostgreSQL container + connection details |

Run it from the repository root:

```bash
(cd code/java-spring-boot-test-slices && ./gradlew clean test --console=plain)
```

The remainder of the chapter explains each mechanism and points back to the exact
files that implement it.

## 2. How it works (deep dive)

### 2.1 Bootstrap, configuration discovery, and the context cache

Every Spring Boot test starts with a bootstrap step. `@SpringBootTest` and the
`@…Test` slice annotations are meta-annotated so the Spring TestContext framework
knows which context bootstrapper and extensions to use. The testing book shows
`@SpringBootTest` using `@BootstrapWith(SpringBootTestContextBootstrapper.class)`
and `@ExtendWith(SpringExtension.class)`, while a slice such as `@WebMvcTest` uses
`WebMvcTestContextBootstrapper` plus the same `SpringExtension`
(Book: Testing Spring Boot Applications Demystified, 2023, PDF p. 54). A plain Boot
test therefore does not need `@ExtendWith(SpringExtension.class)`; add it manually
only for a custom slice or plain Spring test.

When no explicit configuration is supplied, Boot searches upward from the test's
package for a class annotated with `@SpringBootApplication` or
`@SpringBootConfiguration`
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
This convention keeps tests close to production configuration, but it also means
that anything placed on the main application class is loaded by every slice. The
reference warns against adding area-specific configuration to the main application
class and recommends moving it to a separate `@Configuration` class; otherwise a
slice test may inadvertently enable features outside its slice because
`@SpringBootApplication`'s component-scan exclude filters are the mechanism that
makes slicing work, and an explicit `@ComponentScan` disables those filters
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
A useful rule: keep the main class boring, and let configuration classes carry the
area-specific concerns.

For `@SpringBootTest`, the `webEnvironment` attribute selects how much web
infrastructure to start
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)):

| `webEnvironment` | What loads | When to use |
|---|---|---|
| `MOCK` (default) | a web `ApplicationContext` with a mock servlet environment; no embedded server; falls back to a non-web context if web classes are absent | full-context wiring tests through `MockMvc`, `MockMvcTester`, or `RestTestClient` with a mock transport |
| `RANDOM_PORT` | `WebServerApplicationContext` with a real embedded server on a random port | client-server tests that need real HTTP, filters, serialization, and a separate server thread |
| `DEFINED_PORT` | real embedded server on the configured port or 8080 | only when a fixed port is required; avoid it in parallel or shared CI environments |
| `NONE` | `ApplicationContext` without any web environment | non-web integration tests that should not pay for web infrastructure |

With a real servlet environment (`RANDOM_PORT` or `DEFINED_PORT`), client and
server run in separate threads, so a transaction started on the server does not
roll back at the end of the test method
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
Clean up explicitly, use a fresh database/container, or avoid depending on
rollback; the lab's `RANDOM_PORT` PostgreSQL test calls `repository.deleteAll()`
before each test.

Tests can declare test-only beans with `@TestConfiguration`: a nested class adds to
the primary configuration, while a top-level class is imported explicitly. Use it
for a fixed clock, a test collaborator, or a Testcontainers container bean, not for
production beans that happen to be convenient in tests.

The single most important performance concept is the **context cache**. Once the
TestContext framework loads an `ApplicationContext`, it caches and reuses it for
subsequent tests that declare the same unique configuration within the same test
suite; the unique combination of configuration parameters becomes the cache key
([Spring Framework 7.1: Context Caching](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/ctx-management/caching.html)).
The key includes:

- `locations` and `classes` from `@ContextConfiguration`;
- `contextInitializerClasses`;
- `contextCustomizers` from `ContextCustomizerFactory`, which includes
  `@DynamicPropertySource` methods, bean overrides such as `@MockitoBean` and
  `@MockitoSpyBean`, and various Spring Boot testing features;
- the `contextLoader` and any parent context;
- active profiles from `@ActiveProfiles`;
- property source descriptors and properties from `@TestPropertySource`;
- `resourceBasePath` from `@WebAppConfiguration`.

That list explains most "why did my test start another context?" mysteries.
Changing `@MockitoBean` fields, `@TestPropertySource`, `@ActiveProfiles`, or
`@DynamicPropertySource` changes the cache key; different keys mean more startup
time and memory. The cache is static, so it only helps within one process or test
suite; build tools that fork a JVM per test class lose the benefit
([Spring Framework 7.1: Context Caching](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/ctx-management/caching.html)).
Boot caches contexts between tests that share the same configuration, so the
expensive load happens only once
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
Keep that cache effective by standardizing test properties, profiles, and mock sets,
and avoid unique `properties` on every method. The lab gives all H2 slice/full tests
the same test resources and accepts distinct contexts only where the slice requires
them.

When a test corrupts shared singleton state, `@DirtiesContext` marks the context
dirty; the framework removes it from the cache and closes it, and later tests with
the same configuration rebuild it
([Spring Framework 7.1: @DirtiesContext](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-dirtiescontext.html)).
It supports class and method modes (`AFTER_CLASS` is the default class mode). Treat
it as a correctness tool, not a performance tool: a method-level dirty marker
typically hides shared-state coupling and forces a full rebuild. Reset state directly
(delete rows, restore bean properties, use a fresh transaction) before using it.

Use test `properties` or `@TestPropertySource` for a small, stable set of values,
and `@DynamicPropertySource` for runtime-discovered values such as a container port.
Both participate in the context cache key, so keep them deterministic and consistent
across tests that should share a context.

### 2.2 What a slice actually does

A slice is not a mock of Spring; it is a real Spring context with a deliberately
restricted set of components and auto-configurations. Boot's reference describes
the common pattern: each slice provides a `@…Test` annotation that loads the
`ApplicationContext` plus one or more `@AutoConfigure…` annotations that customize
auto-configuration settings; the slice restricts component scanning to appropriate
components and imports a very restricted set of auto-configuration classes
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
The appendix lists the auto-configurations imported by each slice
([Spring Boot 4.2: Test Slices](https://docs.spring.io/spring-boot/4.2/appendix/test-auto-configuration/slices.html)).
For example, `@DataJpaTest` imports JPA repository and Hibernate auto-configurations
rather than the web stack, while `@WebMvcTest` imports MVC infrastructure rather than
the persistence stack.

The component-scan restriction uses type-exclude filters: Pro Spring Boot 4 notes
that slices are powered by `@TypeExcludeFilter`, which prevents regular component
scanning from loading the entire application logic
(Book: Pro Spring Boot 4, 2026, Ch. 10 PDF p. 283). That is why a `@Service` is
absent from a web slice and a repository is absent from a JSON slice. Import a real
collaborator explicitly or provide a test bean; for extra auto-configuration, use
`@AutoConfigure…`, `@ImportAutoConfiguration`, or a
`META-INF/spring/<slice annotation FQCN>.imports` entry. Do not use regular `@Import`
for auto-configuration classes; Boot handles them differently
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).

Multiple slice annotations on one class are unsupported. Pick one slice and add
another slice's `@AutoConfigure…` by hand for a deliberate hybrid, or use full
`@SpringBootTest` when cross-layer wiring is the risk; name a hybrid as a hybrid.
Testing Spring Boot Applications Demystified shows the manual ingredients for a
custom slice: `@ExtendWith(SpringExtension.class)`, `@Import` for the component under
test, and `@ImportAutoConfiguration`
(Book: Testing Spring Boot Applications Demystified, 2023, PDF p. 55). Keep composed
slice annotations in test-support code, never production code.

### 2.3 The web slice: `@WebMvcTest`, MockMvc, and `@MockitoBean`

`@WebMvcTest` is the workhorse slice for controllers. In Boot 4.2 it comes from
`spring-boot-webmvc-test`, with the package
`org.springframework.boot.webmvc.test.autoconfigure`
([Spring Boot 4.2.1 API: WebMvcTest](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/webmvc/test/autoconfigure/WebMvcTest.html)).
It auto-configures Spring MVC infrastructure and limits scanned beans to a set that
includes `@Controller`, `@ControllerAdvice`, `@JacksonComponent`, deprecated
`@JsonComponent`, `Converter`, `GenericConverter`, `Filter`, `HandlerInterceptor`,
`WebMvcConfigurer`, `WebMvcRegistrations`, and `HandlerMethodArgumentResolver`;
the 4.2.1 Javadoc lists additional infrastructure types such as `ErrorAttributes`,
message converters, and security types. Regular `@Component` and
`@ConfigurationProperties` beans are not scanned unless you import them or enable
their properties explicitly
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html),
[Spring Boot 4.2.1 API: WebMvcTest](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/webmvc/test/autoconfigure/WebMvcTest.html)).
It also auto-configures `MockMvc`, and if AssertJ is on the classpath it configures
`MockMvcTester` as well. For a focused test, pass the controller class:
`@WebMvcTest(controllers = BookController.class)`.

MockMvc exercises the dispatcher, handler mapping, argument resolution,
validation, message conversion, and exception advice without opening a network port.
That makes it ideal for HTTP contract tests: status, `Content-Type`, headers, JSON
body, and error shape. Testing Spring Boot Applications Demystified contrasts Boot
auto-configuration with hand-crafted `MockMvcBuilders` for plain Spring or
fine-tuned filters (Book: Testing Spring Boot Applications Demystified, 2023, PDF
pp. 65-66). The auto-configured slice is the default for a Boot application.

Collaborators outside the slice are replaced with Spring Framework's bean-override
annotations. `@MockitoBean` defines a Mockito mock for a bean inside the
`ApplicationContext`, and `@MockitoSpyBean` defines a spy
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
Import them from
`org.springframework.test.context.bean.override.mockito.MockitoBean` and
`...MockitoSpyBean`. Bean overriding works by searching for annotations on test
classes, non-static fields, and test constructor parameters that are meta-annotated
with `@BeanOverride`, then applying a `BeanOverrideStrategy`: `REPLACE` replaces a
bean and fails if it does not exist, `REPLACE_OR_CREATE` replaces it if present or
creates it otherwise, and `WRAP` retrieves the original bean and wraps it
([Spring Framework 7.1: Bean Overriding in Tests](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html)).
A `@MockitoSpyBean` uses the wrapping model, and the framework notes that AOP
proxies still wrap the spy target, which matters when transaction, caching, or retry
proxies are involved. Prefer a plain `@MockitoBean` when you want a fake
collaborator, and use a spy only when you need the real behavior with a few methods
overridden.

In the lab, `BookControllerTest` mocks `BookService` and tests eight cases: 200
JSON, list delegation, 201 with `Location`, 400 validation `ProblemDetail`, 404
`ProblemDetail`, 409 duplicate ISBN `ProblemDetail`, 406, and 415 `ProblemDetail`.
The validation test asserts that the service is never called, proving
controller/validation behavior rather than service behavior; an `ArgumentCaptor` in
the create test proves that the deserialized request reached the service.

Two practical lessons came out of running this lab:

- **Content negotiation needs a real body.** The 406 test initially returned 200
  because the unstubbed mock service returned `null`; with no body to convert,
  Spring MVC had nothing to negotiate and returned an empty 200. Once the test stubs
  a non-null `BookResponse`, `Accept: application/xml` fails with 406. An assertion
  that only checks a status code without controlling the return value can test the
  wrong path.
- **ProblemDetail needs a real handler and a media type.** The lab's
  `ApiExceptionHandler` extends `ResponseEntityExceptionHandler`, overrides
  `handleMethodArgumentNotValid` to build a 400 `ProblemDetail` with a list of field
  errors, and adds `@ExceptionHandler` methods for 404 and 409. Tests assert both
  the `status` field and `application/problem+json` content type. The 415 case
  exercises the framework's own `HttpMediaTypeNotSupportedException` handling, which
  still returns a `ProblemDetail`; the 406 case asserts the status because the
  client explicitly refuses JSON.

`MockMvcTester` is the AssertJ-native wrapper around MockMvc; Boot auto-configures it
when AssertJ is present, and the reference uses `assertThat(mvc.get()...)`
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
It is a style choice, not a different layer. The lab uses classic `MockMvc` for its
familiar `jsonPath` matchers; AssertJ-only teams can migrate without changing slice
semantics. MockMvc does not open a real TCP connection, so the lab also has a
`RANDOM_PORT` test.

### 2.4 The data slice: `@DataJpaTest`, rollback, and real databases

`@DataJpaTest` comes from `spring-boot-data-jpa-test` and package
`org.springframework.boot.data.jpa.test.autoconfigure`
([Spring Boot 4.2.1 API: DataJpaTest](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/data/jpa/test/autoconfigure/DataJpaTest.html)).
It scans `@Entity` classes and configures Spring Data JPA repositories; if an
embedded database is available on the classpath, it configures one too. SQL logging
is enabled by default via `spring.jpa.show-sql=true` (disable with `showSql = false`),
and regular `@Component` or `@ConfigurationProperties` beans are not scanned unless
included
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).

The default transaction behavior is the feature teams rely on most. Data JPA tests
are transactional and roll back at the end of each test by default, so data saved
in one test does not leak into the next
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
Spring Framework explains the mechanism: the `TransactionalTestExecutionListener`
runs test methods inside a test-managed transaction that is automatically rolled
back by default, and `@Transactional` is not supported on test lifecycle methods
such as `@BeforeAll` or `@BeforeEach`
([Spring Framework 7.1: Transaction Management](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/tx.html)).
If you need to opt out, annotate the test or class with
`@Transactional(propagation = Propagation.NOT_SUPPORTED)`; Spring treats
`NOT_SUPPORTED` and `NEVER` as non-transactional for test-managed transactions
([Spring Framework 7.1: Transaction Management](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/tx.html)).
Avoid changing transaction propagation casually: rollback is what makes repository
tests repeatable, and disabling it means you must clean the schema yourself.

`TestEntityManager` is the test-oriented `EntityManager` wrapper injected by the
slice. It exposes convenient `persist`, `flush`, and `clear` operations; the slice
can also inject a `JdbcTemplate` if a test needs raw SQL
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
Call `flush()` and `clear()` when you want to prove that a query reads from the
database rather than Hibernate's first-level cache. That distinction matters:
without a flush/clear, a repository test can pass while the generated SQL is wrong,
because Hibernate returns the already-managed entity from the persistence context.

H2 or another embedded database is a good default for entity mapping and derived
queries, but it is not a PostgreSQL substitute. Testing Spring Boot Applications
Demystified explains the risk bluntly: an in-memory database may not support
production-specific features used by Flyway migrations, and maintaining a second
set of DDL scripts for H2 adds maintenance cost
(Book: Testing Spring Boot Applications Demystified, 2023, PDF p. 78). The same
concern applies to PostgreSQL types such as `JSONB`, locking behavior, constraint
semantics, and driver-specific SQL. When a query or migration depends on those
features, run the test against PostgreSQL. You can disable the embedded database
replacement with `@AutoConfigureTestDatabase(replace = Replace.NONE)` or point the
slice at a Testcontainers database through `@ServiceConnection`
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).

The lab's `BookRepositoryTest` runs against embedded H2 supplied only on the test
runtime classpath. Its four tests cover ordered rollback verification,
case-insensitive author lookup sorted by title, and a `TestEntityManager` persist /
flush / clear round trip. The ordered pair makes rollback executable:

```java
// code/java-spring-boot-test-slices/src/test/java/bible/testing/book/BookRepositoryTest.java (excerpt)
@Test
@Order(1)
void savesBookInsideTestMethodTransaction() {
    repository.saveAndFlush(new Book("Rollback Probe", "Probe Author", "9999999999999", 10));

    assertThat(repository.findByIsbn("9999999999999")).isPresent();
}

@Test
@Order(2)
void rollsBackPreviousTestMethodTransaction() {
    assertThat(repository.findByIsbn("9999999999999")).isEmpty();
}
```

`@TestMethodOrder(MethodOrderer.OrderAnnotation.class)` makes the order explicit
and reproducible. Without it, a second test that assumed the probe row was absent
would be order-dependent and could fail on a different JUnit run order. The test
resource file sets `spring.jpa.hibernate.ddl-auto=create-drop` for the lab so that
the schema exists for both H2 and the PostgreSQL container; that is a lab choice,
not a production recommendation. Production applications should manage schema
changes with Flyway or Liquibase so the test schema and production schema come from
the same migration history.

### 2.5 Other slices: JSON, REST client, JDBC, and reactive web

`@JsonTest` is the exception that proves the rule about Boot 4 package moves. The
4.2 reference says `@JsonTest` comes from the `spring-boot-test-autoconfigure`
module and auto-configures the supported JSON mapper: Jackson `JsonMapper` (plus
`@JacksonComponent` and `JacksonModule` beans), deprecated Jackson 2 `ObjectMapper`,
Gson, or Jsonb; `@AutoConfigureJsonTesters` customizes the testers, and
`JacksonTester`, `GsonTester`, `JsonbTester`, and `BasicJsonTester` are
auto-injectable helper fields
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
The 4.2.1 Javadoc and the documentation snippet confirm the package remains
`org.springframework.boot.test.autoconfigure.json.JsonTest`
([Spring Boot 4.2.1 API: JsonTest](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/autoconfigure/json/JsonTest.html)).
Pro Spring Boot 4 notes that this slice is included in the core
`spring-boot-starter-test` utility set
(Book: Pro Spring Boot 4, 2026, Ch. 10 PDF p. 285). Cloud Native Spring in Action
shows the same slice with `JacksonTester<Book>` and JsonPath-based assertions
(Book: Cloud Native Spring in Action, 2023, Ch. 3 PDF p. 135).

The lab's `BookJsonTest` verifies both directions with Jackson 3: serializing a
`BookResponse` with `hasJsonPathStringValue`/`hasJsonPathNumberValue`, deserializing
a `CreateBookRequest`, and round-tripping a `BookResponse`. It autowires two
`JacksonTester` fields with different target types and imports
`org.springframework.boot.test.json.JacksonTester`. No web server, database, or
service starts. Use `@JsonTest` for field names, number/null formats, and record
binding; use `@WebMvcTest` when HTTP binding, validation, and status handling are
also at risk.

`@RestClientTest` tests outgoing REST clients. It comes from
`spring-boot-restclient-test`, package
`org.springframework.boot.restclient.test.autoconfigure`, and by default
auto-configures Jackson, GSON, and Jsonb support, a `RestClient.Builder`, and a
`MockRestServiceServer`; the beans under test must be listed with the annotation's
`value` or `components` attribute, and regular `@Component` and
`@ConfigurationProperties` beans are not scanned
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html),
[Spring Boot 4.2.1 API: RestClientTest](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/restclient/test/autoconfigure/RestClientTest.html)).
When the bean under test uses a `RestClient.Builder`, the reference warns that the
full URI must be used in `MockRestServiceServer` expectations
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
The lab's `CatalogClient` builds a `RestClient` from an injected builder and a
default base URL of `http://localhost:8081`; `CatalogClientTest` expects the full
URL `http://localhost:8081/catalog/...`, asserts the GET method and `Accept`
header, returns JSON, and verifies the mock server. A second test returns 404 and
asserts that `RestClientResponseException` carries status 404. Remember that this
slice tests the client's request/response logic, not the remote service; contract
tests and a real integration test cover the boundary between services.

Several other slices follow the same pattern. `@JdbcTest` from
`spring-boot-jdbc-test` is for tests that need a `DataSource` and `JdbcTemplate`
without Spring Data JDBC; by default it configures an embedded database and a
`JdbcTemplate`, and it does not scan regular `@Component` beans
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
`@WebFluxTest` from `spring-boot-webflux-test` and `@WebClientTest` from
`spring-boot-webclient-test` cover reactive web and reactive client slices, while
`@WebServiceClientTest` and `@WebServiceServerTest` cover Spring Web Services
([Spring Boot 4.2: Test Modules](https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html)).
Cloud Native Spring in Action shows both a `@JsonTest` slice and a reactive
`@WebFluxTest` slice with a mocked service (the book's 2023 example uses the older
`@MockBean`; use `@MockitoBean` in Boot 4.2)
(Book: Cloud Native Spring in Action, 2023, Ch. 3 PDF p. 135; Ch. 8 PDF p. 324).
For a non-reactive Spring MVC application, do not add WebFlux test starters just
because the slice name exists; choose the slice that matches the stack under test.

Finally, a full `@SpringBootTest` can still use slice-like testing tools without
becoming a slice. In Boot 4, `@SpringBootTest` no longer provides MockMvc support
automatically; add `@AutoConfigureMockMvc` when you want MockMvc over the full
context
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
For a real random port, add `@AutoConfigureRestTestClient` and inject
`RestTestClient`; the reference says the configured client resolves relative links
to the running server and provides a dedicated response-assertion API
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
Boot 4.2 deprecates `TestRestTemplate` in favor of `RestTestClient`, which can use
a mock transport or a live server depending on the test type
([Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)).
The lab uses `@SpringBootTest` + `@AutoConfigureMockMvc` for the H2 full-context
test and `@SpringBootTest(RANDOM_PORT)` + `@AutoConfigureRestTestClient` for the
PostgreSQL test. In the lab's Spring Framework 7.1.1 API, the typed
`RestTestClient.BodySpec` returned by `expectBody(Class)` has `isEqualTo`, `value`,
`consumeWith`, and `returnResult` operations; JSONPath assertions live on the
`BodyContentSpec` returned by the no-argument `expectBody()`. The lab asserts a typed
`BookResponse` equality on `BodySpec`, which is clearer and stricter than string
matching; do not assume `BodySpec` itself exposes `jsonPath` because a blog or book
example shows JSONPath assertions elsewhere on the client API.

### 2.6 Testcontainers: lifecycle, `@ServiceConnection`, and real infrastructure

Testcontainers manages services in Docker containers and integrates with JUnit so a
test class can start a container before the tests run. The Spring Boot reference
frames the value directly: it is especially useful for integration tests that talk
to a real backend service such as MySQL, MongoDB, Cassandra, or PostgreSQL
([Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html)).
For a persistence test, a real database catches dialect differences, constraint
violations, generated SQL, and driver behavior that H2 cannot reproduce.

The module layout changed in Testcontainers 2.x. All modules are prefixed with
`testcontainers-`, and container classes moved to `org.testcontainers.<module>`
packages: for example, `org.testcontainers:mysql` became
`org.testcontainers:testcontainers-mysql`, and `MySQLContainer` moved to
`org.testcontainers.mysql`
([Testcontainers 2.0.0 Release Notes](https://github.com/testcontainers/testcontainers-java/releases/tag/2.0.0)).
PostgreSQL follows the same rule: the module is
`org.testcontainers:testcontainers-postgresql`, the class is
`org.testcontainers.postgresql.PostgreSQLContainer`, and the Testcontainers docs
show the dependency at version 2.0.5
([Testcontainers for Java: Postgres Module](https://java.testcontainers.org/modules/databases/postgres/)).
In the 2.0.5 artifact used by this chapter, `PostgreSQLContainer` is not generic;
write `PostgreSQLContainer`, not `PostgreSQLContainer<?>`. The Postgres module does
not bring a JDBC driver automatically, so the application must declare one
([Testcontainers for Java: Postgres Module](https://java.testcontainers.org/modules/databases/postgres/)).
The lab declares `org.postgresql:postgresql` as a main `runtimeOnly` dependency,
while Testcontainers modules and `spring-boot-testcontainers` stay in test scope.

There are two ways to attach a container to a Boot test, and their lifecycle
difference is important:

1. **JUnit extension (Testcontainers-managed).** Annotate the test with
   `@Testcontainers`, put `@Container` on a static container field, and optionally
   add `@ServiceConnection`. The Testcontainers JUnit extension finds every
   `@Container` field and calls its lifecycle methods. Static fields are shared
   across test methods: they start once before the first test and stop after the
   last; instance fields start and stop for every test method
   ([Testcontainers for Java: Jupiter / JUnit 5](https://java.testcontainers.org/test_framework_integration/junit_5/)).
   The extension is only tested for sequential execution; the documentation says
   parallel test execution is unsupported and may have unintended side effects
   ([Testcontainers for Java: Jupiter / JUnit 5](https://java.testcontainers.org/test_framework_integration/junit_5/)).
2. **Spring-managed bean.** Declare the container as a `@Bean` in a test
   configuration and put `@ServiceConnection` on the bean method. Spring creates
   and starts container beans before all other beans and stops them after the
   destruction of all other beans, so beans that depend on the container are cleaned
   up while it is still available
   ([Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html)).

Boot recommends the second form when application beans rely on the container, and
when the application context may remain cached beyond a test class. The reference
explicitly warns that Testcontainers-managed containers give no guarantee about
shutdown order; a container can stop before the beans that use it are cleaned up,
causing connection errors, and a cached context that outlives a stopped container
can fail in later tests or destruction callbacks
([Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html)).
This is not theoretical. The lab was first written with the classic
`@Testcontainers` + `@Container @ServiceConnection` static field. The functional
tests passed, but the test JVM logged Hikari validation warnings and a 30-second
connection timeout during shutdown because the container stopped before the cached
Spring context closed. Moving the container into a nested `@TestConfiguration` as a
`@Bean @ServiceConnection` removed the warnings and produced a clean shutdown. The
JUnit-extension style is still valid for isolated tests that close their context or
when container fields are the simplest option, as Learning Spring Boot 4 shows in
its `@Testcontainers` + `@DataJpaTest` + `@Container @ServiceConnection` example
(Book: Learning Spring Boot 4, 2026, Ch. 5 PDF pp. 202-203), but choose the
ownership model deliberately.

`@ServiceConnection` is the glue between the container and Boot's connection
details. It can annotate a field, a method, or another annotation, and it marks the
annotated source as a `ContainerConnectionSource`
([Spring Boot 4.2.1 API: ServiceConnection](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/testcontainers/service/connection/ServiceConnection.html)).
During context startup, a `ContainerConnectionDetailsFactory` registered in
`spring.factories` creates a `ConnectionDetails` bean based on the container class
or Docker image name; for a `JdbcDatabaseContainer` such as `PostgreSQLContainer`,
the matching details produce `JdbcConnectionDetails`, which the JDBC auto-configuration
uses instead of connection-related properties
([Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html)).
That is why the lab's test asserts the `DataSource` product name is `PostgreSQL`
and the URL starts with `jdbc:postgresql://`; the connection details override the
H2/embedded-database defaults. Service connections require the
`spring-boot-testcontainers` module as a test dependency
([Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html)).
For a technology-specific container subclass, the factory matches by type; if the
service can only be identified by name (or the container is declared in a `@Bean`
method where the container instance is not available early enough), the Javadoc says
the `@ServiceConnection` bean method must declare `value` or `name`
([Spring Boot 4.2.1 API: ServiceConnection](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/testcontainers/service/connection/ServiceConnection.html)).

`@DynamicPropertySource` is the more verbose, more flexible alternative. It is a
static method that adds values to the Spring `Environment`, for example
`registry.add("spring.neo4j.uri", neo4j::getBoltUrl)`
([Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html)).
Use it when a container exposes a property that does not have a service-connection
factory, or when a test needs to map a custom URL. Prefer `@ServiceConnection` for
standard databases because it removes duplicated property names, centralizes
connection mapping, and takes precedence over connection properties; remember that
`@DynamicPropertySource` values also participate in the context cache key
([Spring Framework 7.1: Context Caching](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/ctx-management/caching.html)).

Ready state is the next lifecycle concern. A container process can be running while
the database inside it is not accepting connections yet. Testcontainers distinguishes
wait strategies (is the container useful for testing?) from startup strategies (has
the container reached the desired running state?), and by default waits up to 60
seconds for the first mapped network port to listen; you can extend the timeout with
`withStartupTimeout()` or use `waitingFor(...)` with HTTP, healthcheck, or other wait
strategies
([Testcontainers for Java: Waiting for containers](https://java.testcontainers.org/features/startup_and_waits)).
PostgreSQL module containers normally provide a database-aware wait, so a hard-coded
`sleep` in test code is both slower and less reliable than relying on the
container/Testcontainers wait and a bounded startup timeout. When a startup timeout
fails, read the container logs in the test report; the lab log shows image pull,
startup duration, and the bound JDBC URL, which is the quickest way to tell a slow
startup from a wrong port or credential.

Cleanup and CI are part of the design. A Testcontainers run needs a reachable Docker
(or compatible) daemon; Testcontainers discovers it through `DOCKER_HOST`,
`DOCKER_TLS_VERIFY`, and `DOCKER_CERT_PATH` environment variables and fallbacks
([Testcontainers for Java: Runtime requirements](https://java.testcontainers.org/supported_docker_environment/)).
Ryuk is the resource-reaper container responsible for removing containers and
automatic cleanup of dead containers at JVM shutdown; environments that disallow a
privileged Ryuk container can set `TESTCONTAINERS_RYUK_DISABLED=true`, after which
cleanup still happens at normal JVM shutdown unless the JVM is killed with `-9`
([Testcontainers for Java: Custom configuration](https://java.testcontainers.org/features/configuration)).
Container reuse is experimental: it keeps containers running for later executions
with the same configuration, requires explicit opt-in (`TESTCONTAINERS_REUSE_ENABLE=true`
or a user `~/.testcontainers.properties` entry) and `withReuse(true)`, and must not
be controlled through classpath properties; the documentation says reusable
containers are not suited for CI and are not fully supported for cleanup/networking
([Testcontainers for Java: Reusable Containers](https://java.testcontainers.org/features/reuse/)).
For CI, start a fresh container per test context, pin the image tag, pre-pull or
cache the image in the runner, and keep integration tests in a job that has Docker
available. The lab's PostgreSQL image `postgres:19-alpine` and Ryuk image were
available locally, so verification did not depend on a registry pull.

The lab's container setup is deliberately small and ownership-safe:

```java
// code/java-spring-boot-test-slices/src/test/java/bible/testing/PostgresIntegrationTest.java (excerpt)
@TestConfiguration(proxyBeanMethods = false)
static class PostgresTestConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:19-alpine");
    }
}
```

It imports that configuration into a `@SpringBootTest` with
`webEnvironment = WebEnvironment.RANDOM_PORT` and `@AutoConfigureRestTestClient`.
One test checks the JDBC metadata through the Spring `DataSource`; the other posts
a book through `RestTestClient` and reads it back over the real server. Both run in
about 11 seconds on the pinned toolchain, including container startup. Section 9
lists the exact commands and evidence.

## 3. Modern usage (Java 25 / Spring Framework 7.1.1 / Spring Boot 4.2.1)

### 3.1 Build setup and production-shaped API code

The lab's build is intentionally explicit about which test starter owns each slice.
The migration guide states that all test starter POMs bring
`spring-boot-starter-test` transitively, so the build does not declare the general
starter separately; it lists the technologies under test instead
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)):

```kotlin
// code/java-spring-boot-test-slices/build.gradle.kts
plugins {
    java
    id("org.springframework.boot") version "4.2.1"
}

group = "bible.springboot"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-jackson")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-jackson-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testImplementation("org.springframework.boot:spring-boot-starter-restclient-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testRuntimeOnly("com.h2database:h2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
```

Four dependency decisions matter. Boot 4 split JSON support into its own starter
pair, so `spring-boot-starter-jackson` is explicit rather than relying on a
transitive coincidence
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
`spring-boot-starter-restclient` is on the main classpath for `CatalogClient`'s
`RestClient.Builder`, while `spring-boot-starter-restclient-test` brings the client
test slice. H2 is `testRuntimeOnly` and the PostgreSQL driver is `runtimeOnly`, so
tests and deployments each get the right database. Testcontainers modules and
`spring-boot-testcontainers` are test-only. Resolved versions from the Boot 4.2.1
BOM: Spring Framework 7.1.1, JUnit Jupiter 6.1.3, Testcontainers 2.0.5, Jackson
3.1.9, H2 2.5.252, and PostgreSQL JDBC 42.7.15.

The production-shaped API is deliberately small so each test has a clear target.
`CreateBookRequest` is a record with Jakarta validation annotations; `Book` is a
JPA entity with an identity id and a unique 13-digit ISBN; `BookRepository`
extends `JpaRepository`; `BookService` applies transaction boundaries and throws
`BookNotFoundException` or `DuplicateIsbnException`; and `BookController` maps the
three routes. `CreateBookRequest` looks like this:

```java
// code/java-spring-boot-test-slices/src/main/java/bible/testing/book/CreateBookRequest.java
package bible.testing.book;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateBookRequest(
        @NotBlank String title,
        @NotBlank String author,
        @NotBlank @Pattern(regexp = "\\d{13}", message = "must contain exactly 13 digits") String isbn,
        @Min(1) @Max(5000) int pages) {
}
```

The controller returns `BookResponse` records, uses a relative-URL builder for the
201 `Location`, and delegates all business decisions to the service:

```java
// code/java-spring-boot-test-slices/src/main/java/bible/testing/book/BookController.java
package bible.testing.book;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public List<BookResponse> list(@RequestParam(required = false) String author) {
        return service.findByAuthor(author);
    }

    @GetMapping("/{id}")
    public BookResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest request) {
        BookResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
```

The exception handler gives the API one consistent error contract. It extends
`ResponseEntityExceptionHandler`, overrides validation handling, and adds
explicit handlers for domain errors:

```java
// code/java-spring-boot-test-slices/src/main/java/bible/testing/book/ApiExceptionHandler.java
package bible.testing.book;

import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BookNotFoundException.class)
    ResponseEntity<ProblemDetail> handleNotFound(BookNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Book not found");
        problem.setProperty("bookId", ex.bookId());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    @ExceptionHandler(DuplicateIsbnException.class)
    ResponseEntity<ProblemDetail> handleDuplicateIsbn(DuplicateIsbnException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Duplicate ISBN");
        problem.setProperty("isbn", ex.isbn());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "One or more request fields are invalid");
        problem.setTitle("Validation failed");
        problem.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", Optional.ofNullable(error.getDefaultMessage()).orElse("invalid")))
                .toList());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }
}
```

The remaining main classes are equally small: `Book` maps the `books` table with an
identity-generated id and unique ISBN; `BookRepository` declares
`findByAuthorIgnoreCaseOrderByTitleAsc`, `findByIsbn`, and `existsByIsbn`;
`BookService` uses `@Transactional(readOnly = true)` for reads and `@Transactional`
for create; `CatalogClient` wraps `RestClient.Builder` and uses the default base URL
`http://localhost:8081`. Main `application.properties` sets only the application
name and `spring.jpa.open-in-view=false`; test
`src/test/resources/application.properties` sets
`spring.jpa.hibernate.ddl-auto=create-drop` and `spring.jpa.show-sql=false`. That
split keeps schema bootstrapping out of the production configuration while letting
both H2 and the PostgreSQL container create the table during tests.

### 3.2 Guided lab: what each test proves

The web slice is where most API contract mistakes are caught cheaply.
`BookControllerTest` is annotated with
`@WebMvcTest(controllers = BookController.class)`, injects `MockMvc`, and replaces
`BookService` with `@MockitoBean`. Two representative tests show the contract style:

```java
// code/java-spring-boot-test-slices/src/test/java/bible/testing/book/BookControllerTest.java (excerpt)
@Test
void createInvalidBookReturns400ProblemDetail() throws Exception {
    mvc.perform(post("/api/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"title":"","author":" ","isbn":"123","pages":0}
                            """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Validation failed"))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").value("One or more request fields are invalid"))
            .andExpect(jsonPath("$.errors[*].field",
                    containsInAnyOrder("title", "author", "isbn", "pages")));

    then(service).shouldHaveNoInteractions();
}

@Test
void unsupportedAcceptHeaderReturns406() throws Exception {
    given(service.get(42L))
            .willReturn(new BookResponse(42L, "Effective Java", "Joshua Bloch", "9780134685991", 416));

    mvc.perform(get("/api/books/42").accept(MediaType.APPLICATION_XML))
            .andExpect(status().isNotAcceptable());
}

@Test
void unsupportedContentTypeReturns415ProblemDetail() throws Exception {
    mvc.perform(post("/api/books")
                    .contentType(MediaType.TEXT_PLAIN)
                    .content("title=Effective Java"))
            .andExpect(status().isUnsupportedMediaType())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(415));
}
```

The full class also checks a 200 JSON response, list delegation, 201 `Location` and
request capture, 404 `ProblemDetail`, and 409 duplicate ISBN. Notice that the slice
test does not need a database, a service implementation, or a server. It still
exercises real Jackson serialization, Jakarta validation, Spring MVC exception
handling, and `ProblemDetail` writing, because those are the MVC infrastructure
components the slice loads.

The data slice tests repository semantics, not Spring Data's own implementation.
`BookRepositoryTest` uses `@DataJpaTest`, injects `BookRepository` and
`TestEntityManager`, and relies on automatic rollback. Its query test saves three
books, flushes, then asserts that `findByAuthorIgnoreCaseOrderByTitleAsc("joshua bloch")`
returns `Alpha` before `Zeta` and ignores the other author. The
`TestEntityManager` test persists a book, flushes, clears the persistence context,
and reads it back through the repository, forcing a database round trip instead of
a first-level-cache hit. The ordered rollback pair shown in section 2.4 turns the
rollback default into an assertion.

The JSON slice tests mapping independently of HTTP and persistence. `BookJsonTest`
uses `@JsonTest` and two `JacksonTester` fields. It verifies serialized property
names and numeric values, parses a `CreateBookRequest` JSON object into the record,
and round-trips a `BookResponse`. This catches accidental renaming, wrong numeric
conversion, and Jackson annotation problems without paying for a web context.

The REST client slice tests outgoing requests without a network. `CatalogClientTest`
is annotated with `@RestClientTest(CatalogClient.class)`, injects
`MockRestServiceServer`, expects `GET http://localhost:8081/catalog/9780134685991`
with `Accept: application/json`, returns a JSON body, asserts the deserialized
`CatalogBook` record, and calls `server.verify()`. The failure-path test responds
with 404 and asserts that the thrown `RestClientResponseException` has status 404.
Because the client uses `RestClient.Builder`, the expectations use the full URI, as
the Boot reference requires
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).

The full-context H2 test closes the gap between separately tested layers.
`BookApiIntegrationTest` uses `@SpringBootTest` with `@AutoConfigureMockMvc`,
clears the repository before each test, posts a valid book through MockMvc, asserts
201 and the `Location` header, reads the row through the real `BookRepository`, and
performs a GET through the full stack. A second test posts invalid data and asserts
the 400 `ProblemDetail` plus an empty repository. It also autowires `CatalogClient`
to prove that the full application context can construct the REST client bean.
This is the test that catches a missing `@Service`, a broken component scan, an
exception-advice bean that is not registered, or a repository qualifier typo.

The PostgreSQL test verifies the production-path infrastructure:

```java
// code/java-spring-boot-test-slices/src/test/java/bible/testing/PostgresIntegrationTest.java (excerpt)
@Test
void serviceConnectionPointsApplicationAtPostgresContainer() throws Exception {
    try (Connection connection = dataSource.getConnection()) {
        assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
        assertThat(connection.getMetaData().getURL()).startsWith("jdbc:postgresql://");
    }
}

@Test
void createsAndReadsBookOverRealServerAndPostgres() {
    client.post().uri("/api/books")
            .contentType(MediaType.APPLICATION_JSON)
            .body(new CreateBookRequest("Effective Java", "Joshua Bloch", "9780134685991", 416))
            .exchange()
            .expectStatus().isCreated()
            .expectHeader().exists(HttpHeaders.LOCATION);

    Book saved = repository.findByIsbn("9780134685991").orElseThrow();
    assertThat(saved.getId()).isNotNull();

    client.get().uri("/api/books/{id}", saved.getId())
            .exchange()
            .expectStatus().isOk()
            .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            .expectBody(BookResponse.class)
            .isEqualTo(new BookResponse(
                    saved.getId(), "Effective Java", "Joshua Bloch", "9780134685991", 416));
}
```

Because `@SpringBootTest(RANDOM_PORT)` serves requests on a separate server thread,
the repository assertion runs outside the server transaction; there is no rollback
to rely on. `@BeforeEach` calls `repository.deleteAll()`, so each test starts from
a known state. The first test proves `@ServiceConnection` overrode the default
embedded database with PostgreSQL; the second proves the real HTTP server,
Jackson serialization, controller, service, repository, Hibernate schema, JDBC
driver, and PostgreSQL container all agree on the same contract.

### 3.3 Debugging, observability, and production considerations

A failing slice test usually points to one of five places, and each has a cheap
diagnostic:

| Symptom | Likely cause | Diagnostic |
|---|---|---|
| `NoSuchBeanDefinitionException` in a slice | collaborator or component outside the slice | list scanned beans in the slice docs; mock with `@MockitoBean`, `@Import` an explicit component, or use a broader test |
| 404/406/415 returns an unexpected status or empty body | wrong controller mapping, missing produce/consume contract, or null return value | inspect `MockMvc` result body and headers; stub a non-null return; check `ApiExceptionHandler` and `ResponseEntityExceptionHandler` |
| Data test sees stale rows or fails in random order | rollback disabled, shared context, or test order dependency | check `@Transactional` and propagation; use `@BeforeEach` cleanup; inspect `@TestMethodOrder`; run the single test with `--tests` |
| Suite slows down and logs many context starts | cache key changed per test (`properties`, `@MockitoBean`, profiles, `@DynamicPropertySource`) | compare cache-key inputs in Spring Framework Context Caching docs; standardize properties and mock sets |
| PostgreSQL test fails at startup or shutdown | container not ready, wrong image/credentials, port binding, or container stopped before cached context closes | read Testcontainers logs in test XML/HTML; increase `withStartupTimeout` if genuinely needed; use a Spring-managed container bean |

Gradle gives several layers of evidence. Run one test class with
`./gradlew test --tests bible.testing.book.BookControllerTest`; add `--info` to see
more lifecycle output; inspect `build/reports/tests/test/index.html` for the HTML
report and `build/test-results/test/TEST-*.xml` for machine-readable counts and
captured stdout/stderr. The lab's PostgreSQL XML report includes container startup
messages, the bound JDBC URL, and Hikari startup lines. When SQL behavior is the
question, enable `spring.jpa.show-sql=true` (the `@DataJpaTest` default) or logging
for Hibernate SQL and bind values; when content negotiation is the question, print
the `MvcResult` response status, headers, and body instead of guessing from a single
status matcher. Avoid `Thread.sleep`; use bounded waits such as Awaitility or a
container wait strategy, and make timeouts short enough that a hung test fails with
a useful message.

Production implications begin with what the tests do not cover. The lab uses
`spring.jpa.hibernate.ddl-auto=create-drop` in test resources so both databases get
a schema quickly; a production application should use Flyway or Liquibase and test
migrations, not rely on Hibernate DDL. H2 is test-only in this module; its presence
on the test runtime classpath must not leak into the production jar. The PostgreSQL
container is a real server with a real driver, but it is still not production:
network latency, connection pool sizing, failover, TLS, and managed-database
configuration need separate verification. Testcontainers tests belong in an
integration job with Docker available, while unit and slice tests should stay fast
and runnable without Docker. Keep image tags pinned, avoid secret values in test
logs, and treat flaky container tests as defects rather than rerunning them until
they pass.

## 4. What changed, deprecated, or removed

Spring Boot 4.0 modularized the runtime and the test infrastructure. The migration
guide states that all Spring Boot test modules are named
`spring-boot-<technology>-test`, their root package is
`org.springframework.boot.<technology>.test`, and all test starter POMs are named
`spring-boot-starter-<technology>-test`; test starters bring
`spring-boot-starter-test` transitively, so projects should list the technologies
under test instead of declaring the general starter everywhere
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
That naming rule explains the new slice imports, but there is one important
exception: `@JsonTest` still lives in `spring-boot-test-autoconfigure` and package
`org.springframework.boot.test.autoconfigure.json` in Boot 4.2
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html),
[Spring Boot 4.2.1 API: JsonTest](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/autoconfigure/json/JsonTest.html)).
Always check the 4.2 Javadoc rather than mechanically rewriting old imports from a
module-name rule.

| Area | Boot 3 / older habit | Boot 4.2.1 target |
|---|---|---|
| Test modules and starters | `spring-boot-starter-test` plus scattered test libraries | focused `spring-boot-starter-<tech>-test` companions; `spring-boot-starter-test` is transitive |
| Web slice | `org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest` | `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` in `spring-boot-webmvc-test` |
| Data JPA slice | `org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest` | `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest` in `spring-boot-data-jpa-test` |
| REST client slice | old test-autoconfigure package | `org.springframework.boot.restclient.test.autoconfigure.RestClientTest` in `spring-boot-restclient-test` |
| JSON slice | `org.springframework.boot.test.autoconfigure.json.JsonTest` | unchanged package and module in 4.2 |
| Mocking beans | `@MockBean`, `@SpyBean` | removed in Boot 4; use `@MockitoBean`, `@MockitoSpyBean` from Spring Framework (`org.springframework.test.context.bean.override.mockito`) |
| `@SpringBootTest` + MockMvc | MockMvc auto-configured by `@SpringBootTest` | add `@AutoConfigureMockMvc` (package `org.springframework.boot.webmvc.test.autoconfigure`) |
| `@SpringBootTest` + REST client | `TestRestTemplate` auto-provided | no automatic client bean; add `@AutoConfigureRestTestClient` and use `RestTestClient` (or `@AutoConfigureTestRestTemplate` for the legacy client) |
| `@ServiceConnection` | same annotation, often in `org.springframework.boot.testcontainers.service.connection` | unchanged package; `spring-boot-testcontainers` test dependency required |
| Property-mapping annotation | `org.springframework.boot.test.autoconfigure.properties.PropertyMapping` | moved to `org.springframework.boot.test.context`; skip attribute uses `PropertyMapping.Skip` |
| JUnit baseline | JUnit 5.x modules with separate versions | JUnit 6.1.3 managed by the Boot BOM; Platform/Jupiter/Vintage share one version; Java 17 baseline |
| Testcontainers | 1.x modules and `org.testcontainers.containers.*` classes | Testcontainers 2.0.5 managed by the Boot BOM; `testcontainers-*` modules; relocated packages such as `org.testcontainers.postgresql.PostgreSQLContainer` |

`@MockBean` and `@SpyBean` removal is the change most likely to break existing
source code. The migration guide says the new annotations are allowed as fields in
test classes but not in `@Configuration` classes; shared mock declarations that
used `@MockBean` in a configuration class need a different design, such as a test
configuration with explicit `@Bean` mocks or per-test `@MockitoBean` fields
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
Spring Framework documents the replacement infrastructure as bean overrides with
`REPLACE`, `REPLACE_OR_CREATE`, and `WRAP` strategies; a `@MockitoSpyBean` uses the
wrapping strategy and still interacts with AOP proxies
([Spring Framework 7.1: Bean Overriding in Tests](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html)).
Pro Spring Boot 4 summarizes the practical rule: `@MockitoSpyBean` requires the
bean to already exist in the context and will not create one for you
(Book: Pro Spring Boot 4, 2026, Ch. 10 PDF p. 293). If a Boot 3 test class uses
`@MockBean` and `@SpyBean`, migrate both imports and verify that spies target real
beans rather than accidentally creating mocks.

Boot 4 also removed the automatic MockMvc/TestRestTemplate/WebClient beans from
`@SpringBootTest`. For MockMvc you add `@AutoConfigureMockMvc`; for a real or mock
transport REST test client you add `@AutoConfigureRestTestClient` and use
`RestTestClient`
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
Boot 4.2 then deprecated `TestRestTemplate` itself and calls `RestTestClient` an
obvious replacement; it can be injected with `@AutoConfigureRestTestClient` and
uses a mock transport or a live server depending on the test type
([Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)).
`@PropertyMapping` moved from the old test-autoconfigure package to
`org.springframework.boot.test.context`, and its `skip` attribute now uses
`PropertyMapping.Skip`; custom test annotations that read `@PropertyMapping` must
update both imports ([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
The migration guide also offers `spring-boot-starter-classic` and
`spring-boot-starter-test-classic` as transitional classpaths for large
migrations; use them as a bridge, not as the final Boot 4 dependency set
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).

JUnit 6 changed the ecosystem baseline without replacing the Jupiter programming
model. JUnit's upgrade guide says JUnit 6.0.0 raises the Java baseline to 17, uses
one version number for Platform, Jupiter, and Vintage, adopts JSpecify nullability
annotations, and its removed-modules list includes `junit-platform-jfr`,
`junit-platform-runner`, and `junit-platform-suite-commons`; the guide recommends
treating 6.0 as a mostly drop-in upgrade because only APIs deprecated for more than
two years were removed
([JUnit 6: Upgrading to JUnit 6.0](https://github.com/junit-team/junit-framework/wiki/Upgrading-to-JUnit-6.0)).
Java 25 is well above that baseline, so the main migration work is removing
obsolete JUnit 5-era version overrides and APIs, not changing test annotations. The
JUnit 6.1.3 release notes record a GraalVM 25 reachability fix in the Platform and
no Jupiter changes since 6.1.0; 6.1.0 added built-in `@DefaultLocale`,
`@DefaultTimeZone`, system-property, and `@TempDir` enhancements
([JUnit 6.1.3 Release Notes](https://docs.junit.org/6.1.3/release-notes.html)).
Boot's test starter still supports JUnit 4 tests through the separate
`junit-vintage-engine` dependency if a legacy suite has not migrated yet
([Spring Boot 4.2: Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/index.html));
new tests should use Jupiter.

Testcontainers 2.x changed artifact names, package names, and minimum platform
support. The 2.0.0 release notes list removal of JUnit 4 support, the
`testcontainers-` module prefix, and relocation of container classes to
`org.testcontainers.<module>`
([Testcontainers 2.0.0 Release Notes](https://github.com/testcontainers/testcontainers-java/releases/tag/2.0.0)).
In the 2.0.5 PostgreSQL artifact the container is
`org.testcontainers.postgresql.PostgreSQLContainer` and is not generic, unlike the
familiar 1.x examples; old snippets such as `PostgreSQLContainer<?>` fail to
compile and `org.testcontainers:postgresql` must become
`org.testcontainers:testcontainers-postgresql`. The lab's Spring Boot 4.2.1 BOM (`spring-boot-dependencies-4.2.1.pom`)
sets `testcontainers.version=2.0.5`, so versionless test dependencies resolve
correctly; the 4.2 release notes list JUnit Jupiter 6.1.3 and Jackson 3.1.9
([Spring Boot 4.2.1 BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom),
[Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)). The
Testcontainers JUnit extension still uses `@Testcontainers` and `@Container`, but
static fields are shared per class, instance fields restart per method, and the
extension is documented only for sequential execution
([Testcontainers for Java: Jupiter / JUnit 5](https://java.testcontainers.org/test_framework_integration/junit_5/)).
Finally, Boot 4 uses Jackson 3 as its preferred JSON library, with package moves
from `com.fasterxml.jackson` to `tools.jackson` except for `jackson-annotations`
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide));
this is why `@JsonTest` documentation now names Jackson `JsonMapper` first and
marks Jackson 2 support deprecated
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).

## 5. Alternatives and trade-offs

**Unit test vs slice.** A plain JUnit test with Mockito is fastest and gives the
most precise failure location for pure functions, validation logic, mapping
methods, and domain rules. It misses Spring wiring, serialization, validation
integration, HTTP status mapping, and persistence. Use unit tests for logic that
has no framework behavior worth trusting; use a slice when the framework behavior
is part of the contract.

**Slice vs full `@SpringBootTest`.** A slice loads less and fails faster, but it can
miss cross-layer wiring: a missing `@Service`, an exception handler that is not
scanned, a `@ConfigurationProperties` binding problem, or a dependency injection
cycle. A full context catches those at the cost of slower startup and broader
blast radius. The lab uses slices for contract details and one full-context H2 test
for wiring; it does not duplicate every slice assertion in the full-context test.

**MockMvc vs `MockMvcTester` vs `RestTestClient` vs `WebTestClient`.** All four
exercise the web layer at different levels:

| Tool | Server | Assertion style | Best for |
|---|---|---|---|
| `MockMvc` | mock servlet environment, no port | Hamcrest `jsonPath`, `status()` | classic MVC slice tests; familiar matchers |
| `MockMvcTester` | mock servlet environment, no port | AssertJ fluent assertions | teams standardizing on AssertJ |
| `RestTestClient` | mock transport or live `RANDOM_PORT` server | `RestClient`-like fluent API; typed body specs, built-in assertions | end-to-end HTTP tests with real server or client-style tests |
| `WebTestClient` | mock MVC or reactive server | reactive `ExchangeResult` API | WebFlux/reactive stacks or Boot tests that use WebTestClient |

Boot documents all four integrations for the mock web environment
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
The lab uses `MockMvc` in the web slice and the full H2 test, and `RestTestClient`
for the real PostgreSQL server. Choosing `RestTestClient` for a real-server test
avoids the half-migrated `TestRestTemplate` API, which Boot 4.2 deprecates
([Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)).
Do not test a real server just to prove a controller mapping; reserve real ports
for behavior that MockMvc cannot reproduce, such as filters, real HTTP
serialization, error dispatch, or a separate server transaction.

**H2 vs Testcontainers.** H2 is fast, needs no Docker, and is useful for entity
mapping and derived queries. It is a poor substitute for PostgreSQL when the risk
is SQL dialect, PostgreSQL types, migrations, locking, constraints, or driver
behavior; Testing Spring Boot Applications Demystified warns that Flyway scripts may
use database-specific features incompatible with an in-memory database
(Book: Testing Spring Boot Applications Demystified, 2023, PDF p. 78). Run the
bulk of persistence tests on H2 and keep a focused Testcontainers test for the
production database contract. Avoid pretending that all database behavior is
covered just because a repository test passed on H2.

**`@ServiceConnection` vs `@DynamicPropertySource` vs JDBC URL.** A service
connection lets Boot's auto-configuration consume container connection details and
takes precedence over connection-related properties; it is the shortest path for
a supported container, such as a `JdbcDatabaseContainer` producing
`JdbcConnectionDetails`
([Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html)).
`@DynamicPropertySource` is more verbose but works for arbitrary properties and
custom mappings; use it when no factory fits or when a test needs explicit property
names. The Testcontainers JDBC URL (`jdbc:tc:...`) can start a container from a
URL, and Testing Spring Boot Applications Demystified shows a short example
(Book: Testing Spring Boot Applications Demystified, 2023, PDF p.82), but it hides
container lifecycle and is less explicit for a team test suite; prefer a declared
container with `@ServiceConnection` unless the JDBC URL is the simplest fit for a
small demo or tool.

**JUnit extension vs Spring-managed container.** `@Testcontainers` with
`@Container` fields is concise and lets Testcontainers own container lifecycle;
static fields share a container across test methods, and instance fields restart it
per method
([Testcontainers for Java: Jupiter / JUnit 5](https://java.testcontainers.org/test_framework_integration/junit_5/)).
A Spring-managed container bean starts before other beans and stops after they are
destroyed, which avoids shutdown-order surprises with cached contexts
([Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html)).
Use the Spring-managed form when the context is cached or application beans depend
on the container; the field form is acceptable for isolated classes, especially
when combined with `disabledWithoutDocker` or a dedicated test profile.

**Context isolation vs `@DirtiesContext`.** Prefer a fresh test method state or a
dedicated test context shape over exhausting the cache. `@DirtiesContext` closes
the context and forces a rebuild, so frequent use turns a fast suite into a slow
one; it is appropriate only when state truly cannot be reset safely
([Spring Framework 7.1: @DirtiesContext](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-dirtiescontext.html)).
If two test classes share a configuration, they should be able to share a clean
context; if they cannot, the solution is usually explicit cleanup or a clear
context-key difference, not a method-level dirty marker on every test.

**Mocking collaborators vs mocking types.** Mock services and remote clients at
slice boundaries; keep entities, request records, response records, and validation
annotations real. Mocking a `Book` entity or a `BookResponse` record in a controller
test proves almost nothing about serialization or validation. The lab mocks only
`BookService` in `BookControllerTest` and lets JSON, validation, `ProblemDetail`,
and controller mapping run for real.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Pure validation, mapping, or domain rule with no Spring behavior | plain JUnit + Mockito unit test | starting a Spring context just to instantiate one class |
| Controller routing, request validation, JSON shape, error mapping, headers | `@WebMvcTest` + `MockMvc`/`MockMvcTester` + `@MockitoBean` | full context for every controller; mocking `BookResponse`/`Book` records |
| Repository query, entity mapping, transaction/rollback behavior | `@DataJpaTest` + `TestEntityManager` (H2 for fast checks) | mocking repositories or calling service directly to assert SQL |
| PostgreSQL-specific SQL, JSONB, constraints, migrations, driver behavior | Testcontainers `PostgreSQLContainer` + `@ServiceConnection` (slice or full context) | assuming H2 proves PostgreSQL behavior |
| JSON serialization/deserialization only | `@JsonTest` + `JacksonTester` | loading MVC or a database just to serialize a record |
| Outgoing REST client request/response logic | `@RestClientTest` + `MockRestServiceServer` | calling a real remote service in a unit/slice test |
| Cross-layer wiring, component scan, configuration binding, full HTTP stack | `@SpringBootTest` (+ `@AutoConfigureMockMvc` or `@AutoConfigureRestTestClient`) | using full context as the default for every class |
| Real HTTP server behavior/filters/serialization | `@SpringBootTest(RANDOM_PORT)` + `RestTestClient` | `DEFINED_PORT` in parallel CI or tests that assume server-side rollback |
| Cached context depends on a container | Spring-managed `@Bean @ServiceConnection` container | JUnit-extension static container whose cache/stop order is unmanaged |
| A test really modified shared singleton state | targeted reset/cleanup; `@DirtiesContext` only if unavoidable | `@DirtiesContext` on every method or class by reflex |
| Reactive web stack | `@WebFluxTest` / reactive slices with the matching starter | adding WebFlux test starters to a Servlet MVC application |
| Testcontainers lifecycle with a Docker-less developer machine | keep unit/slice suite Docker-free; integration job runs Testcontainers | silently skipping the only database test in CI |

## 7. Production checklist

- [ ] Every test has one primary risk and a shape that can observe it: unit for
      logic, slice for one layer's framework behavior, full context for wiring,
      container-backed test for real infrastructure.
- [ ] Dependencies match Boot 4.2 starters: test companions for the technologies
      under test; `spring-boot-starter-test` is not duplicated unnecessarily;
      H2, Testcontainers, and test support never leak into the production jar.
- [ ] Schema creation is owned by Flyway or Liquibase; `ddl-auto=create-drop` is
      confined to test resources or profiles and never enabled in production.
- [ ] Spring context cache hygiene is deliberate: stable property sets, profiles,
      and bean overrides within a test group; no per-method `properties` churn;
      `@DirtiesContext` is an exception with a comment explaining the shared state.
- [ ] Slices use `@MockitoBean` only for collaborators; records, entities, JSON,
      validation, and `ProblemDetail` handling stay real where the test claims to
      verify them.
- [ ] HTTP assertions check status, content type, body/error fields, and headers such
      as `Location`; media-type failures (406/415) are tested where the API supports
      content negotiation.
- [ ] Data tests clean or roll back state deterministically; tests that need a
      specific order use an explicit orderer or, better, isolate their data; real
      server tests clean up because server transactions do not roll back with the
      test method.
- [ ] PostgreSQL or other engine-specific behavior has at least one Testcontainers
      test with a pinned image tag; the integration job has Docker available and
      runs it; local slice tests remain runnable without Docker.
- [ ] Containers that outlive a test method are Spring-managed beans with
      `@ServiceConnection` (or another deliberate lifecycle owner), start before
      dependent beans, stop after them, and shut down cleanly.
- [ ] Readiness uses container wait strategies, bounded timeouts, or Awaitility;
      there are no arbitrary sleeps, and container logs are captured in test reports.
- [ ] Container reuse is not relied on for CI correctness; each job starts clean
      containers, and Ryuk or an equivalent cleanup mechanism is understood by the
      platform team.
- [ ] CI splits fast unit/slice tests from Docker-backed integration tests, reports
      counts and timings, pins Java 25 and Boot 4.2.1, and treats flaky tests as
      defects rather than rerunning until green.
- [ ] Test logs and reports do not expose secrets, credentials, tokens, or full
      connection URLs beyond what is operationally safe.
- [ ] Security tests (authentication, authorization, CSRF) use the matching Boot 4
      test starter and are not assumed to work merely because `@WebMvcTest` loads
      MVC; see the security chapter for the full test strategy.

## 8. Pitfalls

1. **Using `@SpringBootTest` as the default test annotation.** It feels safe, but
   every class loads the full application, and slight differences in properties or
   mocks create many cached contexts. Start with a slice and move up only when the
   risk crosses layers. A controller mapping does not need a database; a repository
   query does not need a servlet container.

2. **Over-mocking or mocking the wrong thing.** Mocking `BookService` in
   `BookControllerTest` is appropriate because the controller contract is under
   test. Mocking `BookResponse` or `Book` would hide the serialization and validation
   behavior you meant to verify. Mocking a repository in a persistence test proves
   only that a mock returns what you told it to return. Mock collaborators at the
   boundary, not the data or framework behavior under test.

3. **Treating H2 as PostgreSQL.** An H2 `@DataJpaTest` catches many mapping and
   repository errors, but not PostgreSQL-specific SQL, `JSONB`, locking, constraint
   timing, or migration features. The 2023 testing book makes the same point about
   Flyway migrations and database-specific features
   (Book: Testing Spring Boot Applications Demystified, 2023, PDF p. 78). Keep fast
   H2 tests and add a focused Testcontainers contract test for production dialect
   risk.

4. **Breaking the context cache without noticing.** A different `properties`
   attribute, `@MockitoBean` set, `@TestPropertySource`, `@DynamicPropertySource`,
   or profile changes the cache key; forking a JVM per class also discards the
   cache. Look for repeated context-start banners in test output, group tests with
   the same context shape, and avoid "just one property" per test method when a
   shared test configuration would do.

5. **Reaching for `@DirtiesContext` reflexively.** It removes the context from the
   cache and closes it, forcing a rebuild for later tests with the same metadata
   ([Spring Framework 7.1: @DirtiesContext](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-dirtiescontext.html)).
   A method-level dirty marker on every test is a performance bug masking shared
   mutable state. Reset state explicitly; reserve dirtying for contexts that truly
   cannot be reused.

6. **Letting container lifecycle fight context lifecycle.** With `@Testcontainers`
   and a static `@Container`, Testcontainers stops the container at the end of the
   class while Spring's TestContext framework can keep the cached context alive
   until JVM shutdown. The lab observed this directly: the field-managed variant
   produced Hikari validation warnings and a 30-second shutdown timeout, while the
   Spring-managed `@Bean @ServiceConnection` container started before and stopped
   after the dependent beans without warnings. Boot's lifecycle section explains
   why Spring-managed containers are preferred for cached contexts
   ([Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html)).

7. **Using sleeps, order dependence, or shared mutable data.** `Thread.sleep` after
   container start is slower than a wait strategy and still flaky on a loaded CI
   runner; Testcontainers' default wait checks the first mapped port and supports
   explicit timeout and wait-strategy configuration
   ([Testcontainers for Java: Waiting for containers](https://java.testcontainers.org/features/startup_and_waits)).
   Ordered test methods can document rollback when the order is explicit, as in the
   lab, but new tests should not assume another test ran first. Clean data before
   each test or isolate per test class.

8. **Asserting only a status code.** A 200 response with the wrong JSON field, a
   400 with no ProblemDetail body, or a 201 without `Location` is still a broken
   API contract. The lab asserts content type, JSON fields, error properties, and
   `Location`; it also discovered that a 406 test can falsely pass with 200 if the
   mocked service returns `null` and no body reaches content negotiation. Stub real
   return values, assert the failure-path body where the client can receive it, and
   verify side effects such as repository state.

9. **Copying Boot 3, JUnit 5, or Testcontainers 1.x snippets.** Old imports such as
   `@MockBean`, `org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest`,
   `PostgreSQLContainer<?>`, and `org.testcontainers:postgresql` do not match Boot
   4.2.1 / Testcontainers 2.0.5. Check the 4.2 Javadoc and migration guide; remember
   `@JsonTest` is the intentional package exception. Upgrade one layer at a time
   and let the compiler and a focused smoke test confirm the imports.

10. **Assuming a passing test suite means production readiness.** Tests do not
    cover network latency, pool exhaustion, failover, TLS, secrets rotation, or
    deployment configuration. Use the lab as a fast feedback layer, add migration
    and security tests appropriate to the system, and keep production observability
    and load checks outside the test JVM.

## 9. Verified example

Path: `code/java-spring-boot-test-slices/`.

- **Stack:** Java 25 toolchain, Gradle 9.9.4 wrapper, Spring Boot 4.2.1, Spring
  Framework 7.1.1, JUnit Jupiter 6.1.3, Testcontainers 2.0.5, Jackson 3.1.9, H2
  2.5.252 (test-only), PostgreSQL JDBC 42.7.15.
- **Build/test command:** `(cd code/java-spring-boot-test-slices && ./gradlew clean
  test --console=plain)` -> `BUILD SUCCESSFUL` in 24s on 2026-12-23; 21 tests, 0
  skipped, 0 failures, 0 errors.
- **Container evidence:** local Docker, image `postgres:19-alpine`, Ryuk image
  `testcontainers/ryuk:0.14.0`, container startup ~7s; no registry pull was needed
  during verification. The PostgreSQL test asserts `DatabaseProductName` is
  `PostgreSQL` and the JDBC URL starts with `jdbc:postgresql://`.

Test inventory from `build/test-results/test/TEST-*.xml`:

| Test class | Mechanism | Tests | Time (s) |
|---|---|---|---|
| `bible.testing.book.BookControllerTest` | `@WebMvcTest` + `MockMvc` + `@MockitoBean` | 8 | 1.654 |
| `bible.testing.book.BookRepositoryTest` | `@DataJpaTest` + `TestEntityManager` | 4 | 0.685 |
| `bible.testing.book.BookJsonTest` | `@JsonTest` + `JacksonTester` | 3 | 0.383 |
| `bible.testing.catalog.CatalogClientTest` | `@RestClientTest` + `MockRestServiceServer` | 2 | 0.283 |
| `bible.testing.BookApiIntegrationTest` | `@SpringBootTest` + `@AutoConfigureMockMvc` | 2 | 6.540 |
| `bible.testing.PostgresIntegrationTest` | `@SpringBootTest(RANDOM_PORT)` + `RestTestClient` + `@ServiceConnection` | 2 | 11.541 |
| **Total** | | **21** | |

What the lab proves with real execution:

1. Boot 4.2 web slice imports and `@MockitoBean` work, and validation, 404/409
   `ProblemDetail`, 201 `Location`, 406, and 415 responses have the asserted shape.
2. `@DataJpaTest` auto-configures entities/repositories with H2 on the test runtime
   classpath, and the default test transaction rollback is observable across two
   ordered tests.
3. `@JsonTest` remains in `org.springframework.boot.test.autoconfigure.json` and
   works with Jackson 3 through `JacksonTester` for two record types.
4. `@RestClientTest` auto-configures `RestClient.Builder` and
   `MockRestServiceServer`; full URIs are required for builder-based clients, and a
   remote 404 propagates as `RestClientResponseException`.
5. `@SpringBootTest` requires `@AutoConfigureMockMvc` for MockMvc in Boot 4; the
   full H2 context wires controller, advice, service, repository, and `CatalogClient`.
6. `@ServiceConnection` on a Spring-managed PostgreSQL container overrides the
   embedded datasource, and `RestTestClient` can drive a real `RANDOM_PORT` server
   against real PostgreSQL with typed body assertions.

Limits of the lab: H2 is not a PostgreSQL fidelity guarantee for the non-container
slices; the PostgreSQL test uses a local cached container image and requires Docker;
`ddl-auto=create-drop` is test-only and must not ship to production; `CatalogClient`
is tested against a mock server, not a real downstream service; security
(authentication/authorization) is out of scope and belongs with the security chapter;
and the 406 test asserts the status without requiring a ProblemDetail body because
the client refuses JSON. These limits are intentional teaching boundaries, not
hidden claims.

## 10. Self-check

1. Draw the risk ladder from unit test to full Testcontainers integration test. What
   question does each rung answer, and what does it cost?
2. What are the two general-purpose Spring Boot test modules, what does
   `spring-boot-starter-test` provide, and how do Boot 4 test starter companions
   change dependency declarations?
3. How does Boot detect test configuration? Why should area-specific configuration
   not live on the `@SpringBootApplication` class, and what happens if you add an
   explicit `@ComponentScan`?
4. Compare `MOCK`, `RANDOM_PORT`, `DEFINED_PORT`, and `NONE` web environments. Why
   can a server-side transaction fail to roll back in `RANDOM_PORT` mode?
5. List the inputs to the Spring TestContext cache key. Give three common test
   changes that create a new context, and explain why forked test JVMs lose caching.
6. What does `@DirtiesContext` do to a context, and why is a method-level dirty
   marker usually a performance bug rather than a fix?
7. What does a Boot test slice load and restrict? How do `@TypeExcludeFilter`,
   `@AutoConfigure…`, `@ImportAutoConfiguration`, and `META-INF/spring/...imports`
   participate, and why are multiple slice annotations unsupported on one class?
8. Which beans does `@WebMvcTest` scan, which does it skip, and what does it
   auto-configure when AssertJ is present? Give the Boot 4.2.1 package of
   `@WebMvcTest`.
9. What replaced `@MockBean` and `@SpyBean`? Where do the replacements live, what
   are the bean-override strategies, and why are they not allowed in `@Configuration`
   classes?
10. How do you test 201 `Location`, 400 validation `ProblemDetail`, 404 domain
    `ProblemDetail`, 406, and 415 with MockMvc? Why must the service stub return a
    non-null value for the 406 case to reach content negotiation?
11. What does `@DataJpaTest` configure by default, how does rollback work, and what
    is `TestEntityManager` for? When do you use
    `@AutoConfigureTestDatabase(replace = Replace.NONE)` or `@ServiceConnection`?
12. Why can H2 pass tests that PostgreSQL fails? Name three PostgreSQL-specific
    behaviors and explain how the lab's Testcontainers test addresses them.
13. Which slice annotation stayed in the old Boot 4 package, and why is that a
    migration trap? How does Jackson 3 change what `@JsonTest` auto-configures?
14. What does `@RestClientTest` auto-configure, which attribute selects the beans
    under test, and why must a builder-based client's mock expectations use the full
    URI?
15. Explain how `@ServiceConnection` creates connection details. What is the
    difference between a Testcontainers-managed container and a Spring-managed
    container bean, and why did the lab move to the Spring-managed form?
16. What are wait strategies vs startup strategies? What does the Testcontainers
    default wait check, why is container reuse not for CI, and what is Ryuk's role?
17. List the Boot 4.0 test migration changes that affect imports, mocking,
    `@SpringBootTest` web support, and `@PropertyMapping`. Which one is most likely
    to break a Boot 3 test class?
18. What changed in JUnit 6 and Testcontainers 2.x that affects a Java 25 / Boot
    4.2.1 project? Why is `PostgreSQLContainer<?>` a compile error in 2.0.5?
19. Name three limits of the lab and explain what production checks or additional
    tests cover them.

### Practice exercises

1. Rewrite one `MockMvc` assertion in `BookControllerTest` with `MockMvcTester` and
   AssertJ, and add a parameterized validation test that checks each invalid field
   separately. Keep the service mock untouched and prove it receives no calls.
2. Add a second PostgreSQL test that is a `@DataJpaTest` with
   `@AutoConfigureTestDatabase(replace = Replace.NONE)` and a Spring-managed
   `@ServiceConnection` container, then verify a PostgreSQL-specific constraint or
   query (for example a native query or a constraint error). Compare what H2 catches
   versus what PostgreSQL catches.
3. Run a context-cache experiment: add two test methods with different `properties`
   or different `@MockitoBean` sets, count context-start log lines, then consolidate
   the shared configuration and measure again. Add `@DirtiesContext` to one class and
   explain the new cost from the logs.
4. Convert `PostgresIntegrationTest` to the `@Testcontainers` + `@Container @ServiceConnection`
   field pattern, run it, and capture shutdown logs. Compare them with the
   Spring-managed bean version, then write a short ADR stating which lifecycle model
   your project will use and why.
5. Extend `CatalogClientTest` with a 5xx/timeout error test and then add a
   `RestTestClient` test against a real `RANDOM_PORT` server whose downstream client
   fails, verifying that the API maps the failure to the expected `ProblemDetail`
   status and body. Keep the mock-server test for fast client feedback.

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot 4.2: Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/index.html) | official | Test support modules; starter; JUnit 4 vintage engine | 2026-12-23 |
| 2 | [Spring Boot 4.2: Test Modules](https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html) | official | Focused `-test` modules and slice annotations | 2026-12-23 |
| 3 | [Spring Boot 4.2: Test Scope Dependencies](https://docs.spring.io/spring-boot/4.2/reference/testing/test-scope-dependencies.html) | official | Libraries provided by `spring-boot-starter-test` | 2026-12-23 |
| 4 | [Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) | official | Config detection; webEnvironment modes; MockMvc/MockMvcTester/RestTestClient; mocking/spying; slices; JSON/MVC/Data JPA/REST client/JDBC tests; slicing | 2026-12-23 |
| 5 | [Spring Boot 4.2: Testcontainers](https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html) | official | Spring beans; JUnit extension; managed-container lifecycle; service connections; dynamic properties | 2026-12-23 |
| 6 | [Spring Boot 4.2: Test Slices appendix](https://docs.spring.io/spring-boot/4.2/appendix/test-auto-configuration/slices.html) | official | Auto-configurations imported by slices | 2026-12-23 |
| 7 | [Spring Boot 4.2.1 API: WebMvcTest](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/webmvc/test/autoconfigure/WebMvcTest.html) | official | Annotation/package reference | 2026-12-23 |
| 8 | [Spring Boot 4.2.1 API: DataJpaTest](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/data/jpa/test/autoconfigure/DataJpaTest.html) | official | Annotation/package reference | 2026-12-23 |
| 9 | [Spring Boot 4.2.1 API: JsonTest](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/autoconfigure/json/JsonTest.html) | official | Annotation/package reference (legacy package retained) | 2026-12-23 |
| 10 | [Spring Boot 4.2.1 API: RestClientTest](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/restclient/test/autoconfigure/RestClientTest.html) | official | Annotation/package reference | 2026-12-23 |
| 11 | [Spring Boot 4.2.1 API: ServiceConnection](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/testcontainers/service/connection/ServiceConnection.html) | official | Targets; `value`/`name`; `@Bean` matching caveat | 2026-12-23 |
| 12 | [Spring Framework 7.1: Context Caching](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/ctx-management/caching.html) | official | Cache key inputs; static cache; forked processes | 2026-12-23 |
| 13 | [Spring Framework 7.1: @DirtiesContext](https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-dirtiescontext.html) | official | Cache eviction; class/method modes; rebuild | 2026-12-23 |
| 14 | [Spring Framework 7.1: Bean Overriding in Tests](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html) | official | `@TestBean`, `@MockitoBean`, `@MockitoSpyBean`; strategies; AOP proxies | 2026-12-23 |
| 15 | [Spring Framework 7.1: Transaction Management](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/tx.html) | official | Test-managed transactions; rollback; `NOT_SUPPORTED`/`NEVER`; preemptive timeout caveat | 2026-12-23 |
| 16 | [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide) | official | Test modules/starters; package moves; MockMvc/TestRestTemplate; `@MockBean`/`@SpyBean` removal; `@PropertyMapping`; Jackson 3 | 2026-12-23 |
| 17 | [Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes) | official | `TestRestTemplate` deprecation; `RestTestClient`; managed versions | 2026-12-23 |
| 18 | [Spring Boot 4.2.1 Dependencies BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom) | official | Dependency management properties: `spring-framework.version`, `junit-jupiter.version`, `testcontainers.version`, `jackson-bom.version`, `h2.version`, `postgresql.version` | 2026-12-23 |
| 19 | [JUnit 6: Upgrading to JUnit 6.0](https://github.com/junit-team/junit-framework/wiki/Upgrading-to-JUnit-6.0) | official | Java 17 baseline; single versioning; removed modules/APIs; JSpecify | 2026-12-23 |
| 20 | [JUnit 6.1.3 Release Notes](https://docs.junit.org/6.1.3/release-notes.html) | official | 6.1.3 Platform fix; 6.1.0 additions | 2026-12-23 |
| 21 | [Testcontainers 2.0.0 Release Notes](https://github.com/testcontainers/testcontainers-java/releases/tag/2.0.0) | official | JUnit 4 removal; `testcontainers-*` modules; package relocation | 2026-12-23 |
| 22 | [Testcontainers for Java: Jupiter / JUnit 5](https://java.testcontainers.org/test_framework_integration/junit_5/) | official | `@Testcontainers`/`@Container`; static vs instance lifecycle; sequential caveat | 2026-12-23 |
| 23 | [Testcontainers for Java: Postgres Module](https://java.testcontainers.org/modules/databases/postgres/) | official | `PostgreSQLContainer`, `testcontainers-postgresql:2.0.5`, driver hint | 2026-12-23 |
| 24 | [Testcontainers for Java: Waiting for containers](https://java.testcontainers.org/features/startup_and_waits) | official | Wait vs startup strategies; 60s mapped-port default; `withStartupTimeout`; `waitingFor` | 2026-12-23 |
| 25 | [Testcontainers for Java: Reusable Containers](https://java.testcontainers.org/features/reuse/) | official | Experimental reuse; opt-in; `withReuse(true)`; CI caveat | 2026-12-23 |
| 26 | [Testcontainers for Java: Runtime requirements](https://java.testcontainers.org/supported_docker_environment/) | official | Docker environment discovery; rootless Podman/Ryuk disable | 2026-12-23 |
| 27 | [Testcontainers for Java: Custom configuration](https://java.testcontainers.org/features/configuration) | official | Ryuk resource reaper; disabling Ryuk; JVM shutdown cleanup | 2026-12-23 |
| 28 | Pro Spring Boot 4, 4th Edition (2026) | book | Ch. 10 "Advanced Testing with Spring Boot", PDF pp. 282-295 (`@TypeExcludeFilter` p. 283; slices pp. 284-286; `@MockitoBean`/RestTestClient pp. 287-293; Testcontainers 2.0 p. 294) | 2026-12-23 |
| 29 | Learning Spring Boot 4, 4th Edition (2026) | book | Ch. 5 "Testing with Spring Boot", PDF pp. 187-206 (`@WebMvcTest`/`@MockitoBean` pp. 187-188; `@DataJpaTest` pp. 195-196; `@Testcontainers`/`@ServiceConnection` pp. 202-205) | 2026-12-23 |
| 30 | Testing Spring Boot Applications Demystified (2023, Leanpub) | book | PDF pp. 53-82 (slice bootstrap pp. 54-55; MockMvc pp. 64-70; `@DataJpaTest`/Testcontainers pp. 75-82; Boot 3-era caveat) | 2026-12-23 |
| 31 | Cloud Native Spring in Action (2023) | book | Ch. 3 PDF pp. 133-135 (`@WebMvcTest`, `@JsonTest`); Ch. 8 PDF pp. 322-325 (`@DataR2dbcTest`/Testcontainers, `@WebFluxTest`, Boot 3-era `@MockBean` caveat) | 2026-12-23 |
| 32 | Research packet `sources/excerpts/02-spring-boot-testing-overview.md` | internal | Full verbatim excerpts, book locators, lab evidence, and caveats | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified
  claims).
- 2026-12-23: research packet authored; draft written; runnable Gradle module
  `code/java-spring-boot-test-slices/` built with 21 passing tests (0 skipped).
- 2026-12-23: independent fresh-context verifier checked 14 claim groups; fixes
  applied for `RestTestClient.BodySpec`/`BodyContentSpec`, non-exhaustive
  `@WebMvcTest` scan list, guide attribution for starter-test/JUnit changes, and
  BOM version scoping (Maven Central `spring-boot-dependencies-4.2.1.pom` added as
  source 18). Marked `verified` with `verified_at: 2026-12-23`; record in
  `meta/verifications/06-spring-boot-testing-overview.md`.
