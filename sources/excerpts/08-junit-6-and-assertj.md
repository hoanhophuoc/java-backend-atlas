---
id: packet.08.junit-6-and-assertj
chapter: 08.junit-6-and-assertj
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1", junit: "6.1.3", assertj: "3.27.7", mockito: "5.24.0" }
status: complete
---

# Research Packet: JUnit 6 and AssertJ

## Official excerpts (accessed 2026-12-23)

- JUnit 6.1.3 Release Notes — https://docs.junit.org/6.1.3/release-notes.html
  - JUnit 6.1.3 is the current patch release of the JUnit 6 line; JUnit 6 requires Java 17+ and comprises the JUnit Platform, Jupiter, and Vintage engines.
- JUnit 6.1.3 User Guide — https://docs.junit.org/6.1.3/user-guide/index.html
  - Tests run on the JUnit Platform; Jupiter provides lifecycle annotations (`@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll`), display names, tags, and test instance lifecycle configuration.
- JUnit 6.1.3 User Guide: Parameterized Classes and Tests — https://docs.junit.org/6.1.3/writing-tests/parameterized-classes-and-tests.html
  - `@ParameterizedTest` runs the same test for each supplied argument set. Sources include `@ValueSource`, `@CsvSource`, `@MethodSource`, `@EnumSource`, and argument aggregators; `@ParameterizedClass` applies parameterization at class level.
- JUnit 6.1.3 User Guide: Dynamic Tests — https://docs.junit.org/6.1.3/writing-tests/dynamic-tests.html
  - `@TestFactory` returns a stream/collection of `DynamicNode` values (`DynamicTest`, `DynamicContainer`). Dynamic tests are generated at runtime and do not get per-test lifecycle callbacks.
- JUnit 6.1.3 User Guide: Assertions — https://docs.junit.org/6.1.3/writing-tests/assertions.html
  - JUnit Jupiter provides grouped assertions with `assertAll` and timeouts with `assertTimeout` and `assertTimeoutPreemptively`. Preemptive timeouts execute the test in a separate thread, which can affect thread-local state.
- JUnit 6.1.3 User Guide: Built-in Extensions — https://docs.junit.org/6.1.3/writing-tests/built-in-extensions.html
  - `@TempDir` provides and cleans temporary directories; cleanup modes include `ALWAYS`, `NEVER`, and `ON_SUCCESS`, with default cleanup `ALWAYS`. `@SetSystemProperty`/`@RestoreSystemProperties` manage system properties for tests.
- JUnit 6.1.3 User Guide: Extensions — https://docs.junit.org/6.1.3/extensions/overview.html
  - Extensions add lifecycle callbacks, parameter resolution, and conditional execution. Register them with `@ExtendWith`, `@RegisterExtension`, or automatic registration via `ServiceLoader`.
- JUnit 6.1.3 User Guide: Lifecycle Callbacks — https://docs.junit.org/6.1.3/extensions/test-lifecycle-callbacks.html
  - Extensions can implement `BeforeAllCallback`, `BeforeEachCallback`, `BeforeTestExecutionCallback`, `AfterTestExecutionCallback`, `AfterEachCallback`, and `AfterAllCallback` to hook into test execution.
- JUnit 6.1.3 User Guide: Parallel Execution — https://docs.junit.org/6.1.3/writing-tests/parallel-execution.html
  - Parallel execution is opt-in with `junit.jupiter.execution.parallel.enabled=true`. The default execution mode is `SAME_THREAD`; `@Execution(CONCURRENT)` opts a test or class into concurrency. `@ResourceLock` and `@Isolated` protect shared resources.
- AssertJ Core Documentation — https://assertj.github.io/doc/
  - `assertThat` starts fluent assertions; `extracting`, `tuple`, and `assertThatThrownBy`/`catchThrowable` cover collections, exceptions, and field extraction. `SoftAssertions.assertSoftly` (or `assertAll`) collects all assertion failures before reporting.
  - Assertions include collection/string/optional/exception assertions, recursive field-by-field comparison, assumptions (`assumeThat`), and custom assertion classes.
- Mockito Framework Site — https://site.mockito.org/
  - Mockito creates test doubles with `mock()`, `@Mock`, and Spring's `@MockitoBean`; stubbing uses `when`/`given`, verification uses `verify`, and `ArgumentCaptor` captures arguments. BDDMockito provides given/willReturn wording.
  - Mockito guidance says not to mock types you do not own, not to mock value objects, and not to mock everything; test doubles belong at external boundaries and collaborations that are expensive or non-deterministic.
- Spring Boot 4.2 Reference: Test Scope Dependencies — https://docs.spring.io/spring-boot/4.2/reference/testing/test-scope-dependencies.html
  - `spring-boot-starter-test` provides JUnit, Spring Test and Spring Boot Test, AssertJ, Hamcrest, Mockito, JSONassert, JsonPath, and Awaitility.
- Spring Boot 4.2.1 BOM — https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom
  - Managed versions: JUnit Jupiter 6.1.3, AssertJ 3.27.7, Mockito 5.24.0.

## Lab evidence (`code/java-testing/`, 2026-12-23)

- `JUnit6AssertJTest` (22 executed test cases): `@CsvSource` and `@ValueSource` ISBN validation, `@MethodSource` page boundaries, `@TestFactory` dynamic normalization tests, `@Nested` `assertSoftly`, AssertJ `extracting`/`tuple`, `assertThatThrownBy` plus JUnit `assertAll`, `@TempDir`, custom `@ExtendWith` `ParameterResolver`, Mockito mock/stub/verify/`ArgumentCaptor`, and duplicate-ISBN stub behavior.
- `TestingApplication` exposes a `Clock` bean; service tests use `Clock.fixed(Instant.parse("2026-12-23T10:15:30Z"), ZoneOffset.UTC)` for deterministic timestamps.
