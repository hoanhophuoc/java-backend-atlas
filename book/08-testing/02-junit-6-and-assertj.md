---
id: 08.junit-6-and-assertj
title: JUnit 6 and AssertJ
part: 08-testing
chapter: 2
level: junior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  junit: "6.1.3"
  assertj: "3.27.7"
  mockito: "5.24.0"
sources:
  - id: junit-6-1-3-release-notes
    type: official
    locator: "JUnit 6.1.3 Release Notes"
    url: "https://docs.junit.org/6.1.3/release-notes.html"
  - id: junit-6-1-3-user-guide
    type: official
    locator: "JUnit 6.1.3 User Guide"
    url: "https://docs.junit.org/6.1.3/user-guide/index.html"
  - id: junit-6-1-3-parameterized
    type: official
    locator: "JUnit 6.1.3: Parameterized Classes and Tests"
    url: "https://docs.junit.org/6.1.3/writing-tests/parameterized-classes-and-tests.html"
  - id: junit-6-1-3-dynamic-tests
    type: official
    locator: "JUnit 6.1.3: Dynamic Tests"
    url: "https://docs.junit.org/6.1.3/writing-tests/dynamic-tests.html"
  - id: junit-6-1-3-assertions
    type: official
    locator: "JUnit 6.1.3: Assertions"
    url: "https://docs.junit.org/6.1.3/writing-tests/assertions.html"
  - id: junit-6-1-3-built-in-extensions
    type: official
    locator: "JUnit 6.1.3: Built-in Extensions"
    url: "https://docs.junit.org/6.1.3/writing-tests/built-in-extensions.html"
  - id: junit-6-1-3-extensions
    type: official
    locator: "JUnit 6.1.3: Extensions"
    url: "https://docs.junit.org/6.1.3/extensions/overview.html"
  - id: junit-6-1-3-lifecycle-callbacks
    type: official
    locator: "JUnit 6.1.3: Test Lifecycle Callbacks"
    url: "https://docs.junit.org/6.1.3/extensions/test-lifecycle-callbacks.html"
  - id: junit-6-1-3-registering-extensions
    type: official
    locator: "JUnit 6.1.3: Registering Extensions"
    url: "https://docs.junit.org/6.1.3/extensions/registering-extensions.html"
  - id: junit-6-1-3-parallel-execution
    type: official
    locator: "JUnit 6.1.3: Parallel Execution"
    url: "https://docs.junit.org/6.1.3/writing-tests/parallel-execution.html"
  - id: assertj-core-docs
    type: official
    locator: "AssertJ Core Documentation"
    url: "https://assertj.github.io/doc/"
  - id: mockito-docs
    type: official
    locator: "Mockito Framework Site"
    url: "https://site.mockito.org/"
  - id: spring-boot-4-2-test-scope-dependencies
    type: official
    locator: "Spring Boot 4.2 Reference: Test Scope Dependencies"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/test-scope-dependencies.html"
  - id: spring-boot-421-bom
    type: official
    locator: "Spring Boot 4.2.1 BOM"
    url: "https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom"
  - id: packet-08-junit-6-and-assertj
    type: internal
    locator: "sources/excerpts/08-junit-6-and-assertj.md"
prerequisites:
  - 08.testing-strategy
related:
  - 08.spring-boot-test-slices
tags:
  - testing
  - junit
  - assertj
  - mockito
---

# JUnit 6 and AssertJ

> **TL;DR.** JUnit 6.1.3 runs tests on the JUnit Platform with the Jupiter engine: lifecycle annotations, parameterized and dynamic tests, built-in extensions such as `@TempDir`, and opt-in parallel execution. AssertJ 3.27.7 provides readable fluent assertions, extracting, soft assertions, and exception assertions. Mockito 5.24.0 isolates external boundaries; do not mock value objects, types you do not own, or everything.

## 1. Why it matters / mental model

Test code is the executable specification of confidence. A test that asserts too little, shares mutable state, or depends on the wall clock fails to protect behavior and slows review. JUnit 6.1.3 requires Java 17 or newer and runs on the JUnit Platform with Jupiter as the main test engine [JUnit User Guide](https://docs.junit.org/6.1.3/user-guide/index.html), [Release Notes](https://docs.junit.org/6.1.3/release-notes.html). Spring Boot's test starter provides JUnit, Spring Test, AssertJ, Hamcrest, Mockito, JSONassert, JsonPath, and Awaitility [Test Scope Dependencies](https://docs.spring.io/spring-boot/4.2/reference/testing/test-scope-dependencies.html).

Mental model:

```text
JUnit Platform -> discovers tests -> Jupiter engine executes them
  test class instance (default per method)
    @BeforeEach -> test method -> @AfterEach
    extensions wrap callbacks (BeforeAll/BeforeEach/BeforeTestExecution/After...)
    parameterized source -> argument set -> same test body
    @TestFactory -> dynamic tests (no per-dynamic-test lifecycle callbacks)
Assertions: value/state/error -> AssertJ fluent or JUnit assertions
Mocks: external boundary only -> stub -> invoke -> verify/capture
```

A test should name behavior, build deterministic inputs, execute one behavior, and assert an observable result with a message that helps diagnosis. JUnit and AssertJ both assert; AssertJ's fluent API and `SoftAssertions` make complex object checks easier to read, while JUnit assertions are always available.

## 2. How it works (deep dive)

**Lifecycle and nesting.** Jupiter runs `@BeforeAll`/`@AfterAll` once per test class and `@BeforeEach`/`@AfterEach` around each test method. By default each test method gets a fresh test instance. `@Nested` groups tests that share context and can access the outer instance; `@DisplayName` documents intent, and tags filter suites in CI [JUnit User Guide](https://docs.junit.org/6.1.3/user-guide/index.html).

**Parameterized tests.** `@ParameterizedTest` executes the same method for each argument set. Sources include `@ValueSource`, `@CsvSource`, `@MethodSource`, `@EnumSource`, arguments providers, and aggregators; `@ParameterizedClass` applies parameterization at class level [Parameterized Tests](https://docs.junit.org/6.1.3/writing-tests/parameterized-classes-and-tests.html). Give each case a clear name (`{index}: {0} is valid={1}`) so CI shows the failing input directly. Use parameterized tests for tables of equivalent inputs and boundaries; use separate tests when the scenario or expected behavior differs.

**Dynamic tests.** `@TestFactory` returns a stream or collection of `DynamicNode` (`DynamicTest`, `DynamicContainer`) generated at runtime [Dynamic Tests](https://docs.junit.org/6.1.3/writing-tests/dynamic-tests.html). They are useful when cases depend on external data or generated combinations. Dynamic tests do not receive per-test lifecycle callbacks, so they must be self-contained and clean up inside each dynamic test.

**Assertions.** JUnit Jupiter offers basic assertions, `assertAll` for grouped checks, and `assertTimeout`/`assertTimeoutPreemptively`. Preemptive timeouts run the test on a separate thread and can affect thread-local state [Assertions](https://docs.junit.org/6.1.3/writing-tests/assertions.html). AssertJ adds fluent collection/string/optional assertions, `extracting` and `tuple` for field projections, `assertThatThrownBy`/`catchThrowable`, assumptions (`assumeThat`), recursive comparison, custom assertions, and `SoftAssertions.assertSoftly` which collects all failures before reporting [AssertJ Docs](https://assertj.github.io/doc/). Prefer soft assertions when one test checks several independent fields of one response; prefer failing fast for preconditions.

**Extensions and temporary resources.** Extensions implement callbacks such as `BeforeAllCallback`, `BeforeEachCallback`, `BeforeTestExecutionCallback`, `AfterTestExecutionCallback`, `AfterEachCallback`, and `AfterAllCallback`, and can resolve parameters through `ParameterResolver` [Extensions](https://docs.junit.org/6.1.3/extensions/overview.html), [Lifecycle Callbacks](https://docs.junit.org/6.1.3/extensions/test-lifecycle-callbacks.html). Register with `@ExtendWith`, `@RegisterExtension`, or `ServiceLoader` [Registering Extensions](https://docs.junit.org/6.1.3/extensions/registering-extensions.html). `@TempDir` creates a temporary directory and cleans it by default (`ALWAYS`); cleanup modes include `NEVER` and `ON_SUCCESS` [Built-in Extensions](https://docs.junit.org/6.1.3/writing-tests/built-in-extensions.html).

**Parallel execution.** Parallel execution is opt-in with `junit.jupiter.execution.parallel.enabled=true`. The default execution mode is `SAME_THREAD`; `@Execution(CONCURRENT)` opts a test or class into parallel execution. `@ResourceLock` protects shared resources, and `@Isolated` keeps a test alone in its phase [Parallel Execution](https://docs.junit.org/6.1.3/writing-tests/parallel-execution.html). Enable it only after tests are deterministic and clean up state.

**Mockito at boundaries.** Mockito creates doubles with `mock()` or `@Mock` (and Spring's `@MockitoBean` for context beans), stubs with `when`/`given`, verifies with `verify`, and captures arguments with `ArgumentCaptor`; BDDMockito provides `given(...).willReturn(...)` wording [Mockito](https://site.mockito.org/). Keep domain objects, DTOs, and value objects real. Do not mock types you do not own; wrap third-party clients behind your own interface and mock that boundary. Verify meaningful effects (saved state, returned value, emitted event), not every internal call.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / JUnit 6.1.3 / AssertJ 3.27.7 / Mockito 5.24.0)

The Boot 4.2.1 BOM manages JUnit Jupiter 6.1.3, AssertJ 3.27.7, and Mockito 5.24.0 [Boot BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom). Gradle activates JUnit Platform testing:

```kotlin
dependencies {
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
```

Parameterized validation cases with readable names:

```java
@ParameterizedTest(name = "{index}: {0} is valid={1}")
@CsvSource({
        "9780134685991, true",
        "9780132350884, true",
        "9780134685990, false",
        "1234567890123, false"
})
void parameterizedCsvSourceChecksIsbnValidity(String isbn, boolean expected) {
    assertThat(IsbnValidator.isValid(isbn)).isEqualTo(expected);
}

@ParameterizedTest
@MethodSource("pageBoundaries")
void methodSourceChecksPageBoundaries(int pages, boolean expected) {
    assertThat(BookInputRules.isValidPages(pages)).isEqualTo(expected);
}
```

Dynamic tests keep each generated case visible:

```java
@TestFactory
Stream<DynamicTest> dynamicTestsForNormalization() {
    return Stream.of("  Effective Java  ", "Clean Code", "  ")
            .map(raw -> dynamicTest("normalize [" + raw + "]",
                    () -> assertThat(BookInputRules.normalizeTitle(raw))
                            .doesNotStartWith(" ")
                            .doesNotEndWith(" ")));
}
```

AssertJ projections and soft assertions:

```java
assertThat(books)
        .extracting(BookResponse::title, BookResponse::author)
        .containsExactly(
                tuple("Clean Code", "Robert C. Martin"),
                tuple("Effective Java", "Joshua Bloch"));

assertSoftly(softly -> {
    softly.assertThat(response.title()).isEqualTo("Effective Java");
    softly.assertThat(response.pages()).isGreaterThan(400);
    softly.assertThat(response.isbn()).hasSize(13);
});
```

Exception assertions and `@TempDir`:

```java
assertThatThrownBy(() -> service.get(99L))
        .isInstanceOf(BookNotFoundException.class)
        .hasMessage("Book 99 was not found");

@Test
void tempDirIsIsolatedPerTest(@TempDir Path tempDir) throws IOException {
    Path file = tempDir.resolve("report.txt");
    Files.writeString(file, "passing");
    assertThat(file).exists().hasContent("passing");
}
```

A custom `@ExtendWith` resolver supplies a fixture parameter:

```java
@ExtendWith(IsbnFixtureResolver.class)
void customExtensionResolvesIsbnFixture(IsbnFixture fixture) {
    assertThat(IsbnValidator.isValid(fixture.value())).isTrue();
}

static class IsbnFixtureResolver implements ParameterResolver {
    @Override
    public boolean supportsParameter(ParameterContext pc, ExtensionContext ec) {
        return pc.getParameter().getType() == IsbnFixture.class;
    }

    @Override
    public Object resolveParameter(ParameterContext pc, ExtensionContext ec) {
        return new IsbnFixture("9780134685991");
    }
}
```

Mockito fills a fixed-clock service boundary and captures the saved entity:

```java
BookRepository repository = mock(BookRepository.class);
Clock fixed = Clock.fixed(Instant.parse("2026-12-23T10:15:30Z"), ZoneOffset.UTC);
given(repository.existsByIsbn("9780134685991")).willReturn(false);
given(repository.save(any(Book.class))).willReturn(saved);
BookService service = new BookService(repository, fixed);

BookResponse created = service.create(
        new CreateBookRequest("  Effective Java ", " Joshua Bloch ", "9780134685991", 416));

ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
verify(repository).save(captor.capture());
assertThat(captor.getValue().getTitle()).isEqualTo("Effective Java");
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / module | What it provides |
|---|---|---|
| JUnit 6.1.3 runtime | `junit-jupiter:6.1.3` | Java 17+ runtime, Jupiter engine on JUnit Platform [Release Notes](https://docs.junit.org/6.1.3/release-notes.html) |
| Parameterized classes/tests | `@ParameterizedTest`, `@ParameterizedClass` | CSV, value, method, enum sources and aggregators [Parameterized Tests](https://docs.junit.org/6.1.3/writing-tests/parameterized-classes-and-tests.html) |
| Dynamic tests | `@TestFactory` returning `DynamicNode` | Runtime-generated tests; no per-dynamic-test lifecycle callbacks [Dynamic Tests](https://docs.junit.org/6.1.3/writing-tests/dynamic-tests.html) |
| Extensions | `@ExtendWith`, `@RegisterExtension`, `ServiceLoader` | Lifecycle callbacks and parameter resolution [Extensions](https://docs.junit.org/6.1.3/extensions/overview.html) |
| Built-in temp resources | `@TempDir` | Automatic temp directory creation/cleanup, configurable cleanup mode [Built-in Extensions](https://docs.junit.org/6.1.3/writing-tests/built-in-extensions.html) |
| Parallel execution | `junit.jupiter.execution.parallel.enabled=true` | Opt-in concurrency, `@Execution`, `@ResourceLock`, `@Isolated` [Parallel Execution](https://docs.junit.org/6.1.3/writing-tests/parallel-execution.html) |
| AssertJ 3.27.7 | `assertj-core` managed by Boot 4.2.1 | Fluent assertions, `extracting`, soft assertions, exception assertions [AssertJ Docs](https://assertj.github.io/doc/) |
| Mockito 5.24.0 | `mockito-core` managed by Boot 4.2.1 | Mocks, stubs, `ArgumentCaptor`, BDDMockito [Mockito](https://site.mockito.org/) |

## 5. Alternatives and trade-offs

- **JUnit assertions vs AssertJ:** JUnit assertions are always present and sufficient for simple checks; AssertJ gives fluent chains, collection/field projections, and soft assertions. Use AssertJ for readable object and collection checks; do not mix both randomly in one test.
- **Parameterized vs separate tests:** parameterized tests remove duplication for data tables and show each failing input; separate tests are clearer when setup or expected side effects differ. Split when the test body needs conditionals.
- **Dynamic vs parameterized tests:** dynamic tests generate cases at runtime and are visible individually; parameterized tests are simpler, fully supported by lifecycle callbacks, and better for static tables. Prefer parameterized unless cases are discovered dynamically.
- **AssertJ soft vs fail-fast assertions:** soft assertions report all field mismatches in one run; fail-fast stops at the first broken precondition. Use soft for response-shape checks and fail-fast for setup invariants.
- **Mockito mock vs fake/stub:** mocks verify interactions and are quick for external boundaries; fakes implement realistic behavior and catch protocol mistakes. Use mocks for outbound ports and value-object-free collaborations, fakes when behavior matters.
- **Parallel execution vs deterministic isolation:** parallel execution reduces wall time but exposes shared static state, fixed ports, and database collisions. Isolate first, then opt in with resource locks.
- **When to avoid mocking:** value objects, DTOs, collections, mappers, domain rules, and the class under test. Use real objects and assert results.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Many equivalent inputs with the same assertion | `@ParameterizedTest` with CSV/method source | Copy-pasted test methods |
| Cases discovered or generated at runtime | `@TestFactory` | Lifecycle-dependent dynamic tests |
| Several independent fields in one response | `assertSoftly` | Assertion-free checks or one giant condition |
| Collection or object field checks | AssertJ `extracting`/`tuple` | Manual loops with `if` |
| Exception behavior | `assertThatThrownBy` with type and message | `try/catch` plus `assertTrue(true)` |
| Temporary files | `@TempDir` | Hard-coded paths and manual cleanup |
| Cross-cutting fixture or parameter | `ParameterResolver` extension | Duplicated setup in every test |
| External collaborator at an outbound port | Mockito stub/mock + verify/capture | Mocking domain/value objects |

## 7. Production checklist

- [ ] Test names describe behavior and expected outcome.
- [ ] Assertions are specific and check observable results, state, or errors.
- [ ] Tests are isolated, deterministic, and safe under parallel execution where enabled.
- [ ] Parameterized cases cover boundaries and invalid inputs, with readable case names.
- [ ] Mocks stay at external boundaries and verify meaningful effects.
- [ ] Temporary files and system properties are cleaned automatically.

## 8. Pitfalls

1. **Assertion-free or weak tests:** executing code without proving behavior; assert outputs, state, or errors.
2. **Mocking everything:** mocking value objects, mappers, or the class under test proves only mock setup; keep domain objects real.
3. **Shared mutable static state:** order-dependent and parallel failures; reset state or isolate it per test.
4. **Over-specific Mockito verification:** asserting every internal call breaks on safe refactors; verify meaningful interactions and captured values.
5. **Wrong exception assertion:** swallowing exceptions or asserting only "some exception"; check type and relevant message/field.
6. **Misusing `assertTimeoutPreemptively`:** it runs on another thread and can lose thread-local state; use it deliberately for interruptible blocking calls.
7. **Assuming dynamic tests get `@BeforeEach`:** dynamic tests have no per-dynamic-test lifecycle callbacks; keep each test self-contained.

## 9. Verified example

Path: `code/java-testing/` — run `./gradlew --no-daemon test build`.

- `JUnit6AssertJTest` executes 22 test cases including parameterized CSV/value/method sources, `@TestFactory`, `@Nested` soft assertions, extracting/tuple, exception assertion plus `assertAll`, `@TempDir`, custom `@ExtendWith` resolver, and Mockito mock/stub/verify/capture.
- `TestingApplication` exposes the `Clock` bean used with `Clock.fixed(Instant.parse("2026-12-23T10:15:30Z"), ZoneOffset.UTC)`.
- The full lab passes 58 tests on Java 27, Spring Boot 4.2.1, JUnit 6.1.3, AssertJ 3.27.7, and Mockito 5.24.0.

## 10. Self-check

1. How does the JUnit Platform/Jupiter lifecycle run setup, tests, and extension callbacks?
2. When should you use parameterized tests, dynamic tests, or separate methods?
3. What is the difference between JUnit assertions and AssertJ assertions, and when do soft assertions help?
4. When is Mockito useful, and which types should stay real?
5. What must be true before enabling parallel test execution?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [JUnit 6.1.3 User Guide](https://docs.junit.org/6.1.3/user-guide/index.html) | official | Platform, Jupiter lifecycle, nested tests | 2026-12-23 |
| 2 | [JUnit 6.1.3 Release Notes](https://docs.junit.org/6.1.3/release-notes.html) | official | 6.1.3 and Java 17+ requirement | 2026-12-23 |
| 3 | [JUnit 6.1.3: Parameterized Classes and Tests](https://docs.junit.org/6.1.3/writing-tests/parameterized-classes-and-tests.html) | official | Parameterized sources and naming | 2026-12-23 |
| 4 | [JUnit 6.1.3: Dynamic Tests](https://docs.junit.org/6.1.3/writing-tests/dynamic-tests.html) | official | `@TestFactory`, `DynamicNode`, lifecycle caveat | 2026-12-23 |
| 5 | [JUnit 6.1.3: Assertions](https://docs.junit.org/6.1.3/writing-tests/assertions.html) | official | `assertAll`, timeout variants | 2026-12-23 |
| 6 | [JUnit 6.1.3: Built-in Extensions](https://docs.junit.org/6.1.3/writing-tests/built-in-extensions.html) | official | `@TempDir`, cleanup modes | 2026-12-23 |
| 7 | [JUnit 6.1.3: Extensions](https://docs.junit.org/6.1.3/extensions/overview.html) | official | Extension model and registration | 2026-12-23 |
| 8 | [JUnit 6.1.3: Lifecycle Callbacks](https://docs.junit.org/6.1.3/extensions/test-lifecycle-callbacks.html) | official | Extension callback interfaces | 2026-12-23 |
| 9 | [JUnit 6.1.3: Registering Extensions](https://docs.junit.org/6.1.3/extensions/registering-extensions.html) | official | `@ExtendWith`, `@RegisterExtension`, `ServiceLoader` | 2026-12-23 |
| 10 | [JUnit 6.1.3: Parallel Execution](https://docs.junit.org/6.1.3/writing-tests/parallel-execution.html) | official | Opt-in config, `@Execution`, `@ResourceLock`, `@Isolated` | 2026-12-23 |
| 11 | [AssertJ Core Documentation](https://assertj.github.io/doc/) | official | Fluent, extracting, soft, exception assertions | 2026-12-23 |
| 12 | [Mockito Framework Site](https://site.mockito.org/) | official | Mocks, stubs, verify, captor, mocking guidance | 2026-12-23 |
| 13 | [Spring Boot 4.2: Test Scope Dependencies](https://docs.spring.io/spring-boot/4.2/reference/testing/test-scope-dependencies.html) | official | Starter-provided test libraries | 2026-12-23 |
| 14 | [Spring Boot 4.2.1 BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom) | official | Managed JUnit/AssertJ/Mockito versions | 2026-12-23 |
| 15 | `sources/excerpts/08-junit-6-and-assertj.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-testing/`), and verification record.
