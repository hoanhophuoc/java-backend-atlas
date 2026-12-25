---
chapter: 08.junit-6-and-assertj
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: JUnit 6 and AssertJ

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | JUnit 6.1.3 requires Java 17+; `@ParameterizedTest` supports `@ValueSource`, `@CsvSource`, `@MethodSource`, `@EnumSource`; `@ParameterizedClass` exists. | JUnit 6.1.3 overview and Parameterized Classes/Tests docs | yes |
| 2 | `@TestFactory` returns `DynamicNode`/`DynamicTest`/`DynamicContainer`; dynamic tests have no per-dynamic-test lifecycle callbacks. | JUnit 6.1.3 Dynamic Tests | yes |
| 3 | `@TempDir` default cleanup is `ALWAYS` (modes `NEVER`/`ON_SUCCESS`); `assertTimeoutPreemptively` runs on a separate thread and affects thread-local state; parallel execution is opt-in via `junit.jupiter.execution.parallel.enabled=true`, default `SAME_THREAD`, with `@Execution(CONCURRENT)`, `@ResourceLock`, `@Isolated`; extensions register via `@ExtendWith`, `@RegisterExtension`, `ServiceLoader`. | JUnit 6.1.3 Assertions, Built-in Extensions, Parallel Execution, Registering Extensions | yes |
| 4 | AssertJ Core 3.27.7 provides `assertThat`, `extracting`, `tuple`, `assertThatThrownBy`, `SoftAssertions.assertSoftly`/`assertAll`, assumptions, recursive comparison, custom assertions. | AssertJ Core documentation | yes |
| 5 | Mockito 5.24.0 (managed by Boot 4.2.1) provides `mock()`, `@Mock`, `when`/`given`, `verify`, `ArgumentCaptor`, BDDMockito; guidance says do not mock types you do not own, value objects, or everything. | Mockito site; Boot 4.2.1 BOM | yes |
| 6 | Boot 4.2.1 BOM manages JUnit Jupiter 6.1.3, AssertJ 3.27.7, Mockito 5.24.0; `spring-boot-starter-test` provides the test libraries. | Boot 4.2.1 BOM POM; Test Scope Dependencies | yes |
| 7 | Lab `JUnit6AssertJTest` executes 22 cases covering CSV/value/method sources, `@TestFactory`, nested soft assertions, extracting/tuple, exception assertions, `@TempDir`, custom resolver extension, and Mockito capture; full lab passes 58 tests. | Local `code/java-testing/` test run | yes |

## Code and gates

- [x] Lab tests pass on Java 27 / Spring Boot 4.2.1 (`code/java-testing/`).
- [x] `./gradlew --no-daemon test build` in `code/java-testing` — 58 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier checked the claim list against public official sources and found no blocking errors. Noted caveat: Mockito's latest release is 5.25.0 (Nov 2026), while Spring Boot 4.2.1 manages 5.24.0; chapters state the BOM-managed version explicitly. `@ParameterizedClass`, dynamic-test lifecycle behavior, and preemptive timeout caveats were confirmed.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
