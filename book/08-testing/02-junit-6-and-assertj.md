---
id: 08.junit-6-and-assertj
title: JUnit 6 and AssertJ
part: 08-testing
chapter: 2
level: junior
status: outline
verified_at: null
versions:
  java: '25'
  junit: 6.1.3
sources: []
prerequisites: []
related: []
tags:
- testing
- junit
---

# JUnit 6 and AssertJ

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** test code is production code for confidence; weak assertions, lifecycle mistakes, and poor parameterization make suites slow and misleading.
- **Mental model:** JUnit Platform runs engines/tests with lifecycle/extensions; AssertJ expresses rich assertions; Mockito isolates collaborators when appropriate.
- **Learning outcomes:** write expressive JUnit 6 tests; use parameterized/dynamic/conditional/nested features; build/extend tests; write clear AssertJ assertions; test exceptions and mocks.
- **Prerequisites / artifact:** Java 25, testing strategy basics; lab with a JUnit 6/AssertJ test suite covering rich assertions, parameterized cases, extensions, and mocks.

## 2. How it works (deep dive)

- JUnit Platform/engine/launcher architecture; Jupiter engine, test discovery, lifecycle (`@BeforeEach`/`@AfterEach`/`@BeforeAll`/`@AfterAll`), per-method instances, nested tests, display names/tags.
- Assertions: JUnit assertions vs AssertJ fluent API, chaining, extracting, soft assertions, exception assertions, recursive/comparison, custom assertion descriptions.
- Parameterized tests: sources (`@ValueSource`, `@CsvSource`, `@MethodSource`, `@EnumSource`, arguments providers), conversions, aggregators, naming; dynamic tests/`@TestFactory`; repeated tests.
- Conditions/execution: `@EnabledOnOs`/`@EnabledIf`, assumptions, timeouts, parallel execution config, test ordering cautions.
- Extensions: lifecycle callbacks, parameter resolution, `@ExtendWith`, custom extension, Spring/JUnit integration, @TempDir/temp resources.
- Mockito essentials: `@Mock`/`@MockitoBean` distinction, stubbing, argument matchers/captors, verify/verifyNoInteractions, strict stubs, fakes vs mocks; avoid mocking value objects.
- Test quality: naming, arrange-act-assert, assertions per behavior, property/edge cases, coverage vs mutation, test data builders.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / junit=6.1.3)

- **Version-pinned setup:** JUnit Jupiter 6.1.3, AssertJ, Mockito managed by Boot 4.2.1, Java 25; Gradle `useJUnitPlatform()` with modules/launcher.
- **Guided labs:** parameterized validation cases, soft assertions on ProblemDetail, custom extension/temp dir, Mockito capture/verify, parallel execution test with isolated state.
- **Best practices:** behavior names; parameterize data variations; use AssertJ for readability; isolate shared state; use mocks at boundaries; avoid testing private methods.
- **Code module (planned):** `code/java-junit6-assertj/` — not written.

## 4. What changed, deprecated, or removed

- JUnit 6 baseline/package/module changes and removed/deprecated Jupiter APIs; Java baseline.
- Boot 4.2.1 Managed AssertJ/Mockito/JUnit versions; Mockito inline/ByteBuddy notes if relevant.
- Deprecated `@MockBean` guidance belongs to Boot tests, not plain JUnit; keep boundaries clear.

## 5. Alternatives and trade-offs

- **JUnit assertions vs AssertJ:** JUnit is zero-dependency/basic; AssertJ gives rich fluent/soft assertions; choose AssertJ for readability.
- **Mockito mock vs fake/stub:** mocks verify interactions and can overfit; fakes/stubs give realistic behavior; use mocks at external boundaries.
- **Parameterized vs separate tests:** parameterized reduces duplication for data tables; separate tests clarify distinct behaviors.
- **Parallel tests vs isolation:** parallel speeds CI but exposes shared state; isolate/cleanup first.
- **When to avoid mocking:** value objects/DTOs/domain logic; use real objects and assert results.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Many data cases for one behavior | `@ParameterizedTest` | Copy-pasted test methods |
| Rich object assertions | AssertJ `assertThat`/extracting/soft | Long manual if/else asserts |
| Exception behavior | AssertJ/JUnit exception assert + message check | Catching exception and asserting true |
| External dependency at boundary | Mockito mock/stub + verify | Mocking domain/value objects |
| Shared temp files | `@TempDir` | Hard-coded cleanup paths |

## 7. Production checklist

- [ ] Test names describe behavior and expected outcome.
- [ ] Assertions are specific; no assertion-free tests.
- [ ] Tests are isolated and parallel-safe where enabled.
- [ ] Mocks verify boundary contracts without over-specifying internals.
- [ ] JUnit reports/CI expose slow/flaky tests clearly.

## 8. Pitfalls

1. **Assertion-free or weak tests** — execute code without proving behavior; assert outcomes/state/errors.
2. **Mocking everything** — interacts only with mocks; keep value/domain objects real.
3. **Shared mutable static state** — order-dependent/parallel failures; reset/isolate.
4. **Over-specific Mockito verification** — breaks on harmless interaction changes; verify meaningful effects.
5. **Wrong exception assertion** — swallowing exceptions or not checking type/message; use library assertions.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** JUnit 6/AssertJ test suite with parameterized data, soft assertions, custom extension/temp dir, exception tests, Mockito boundary tests, parallel-safe config.
- **Evidence required at verification:** Gradle test output, test count, and deterministic assertions.

## 10. Self-check

1. How does JUnit 6 test lifecycle and extension model work?
2. When do you use parameterized or dynamic tests?
3. What is the difference between JUnit and AssertJ assertions?
4. When is Mockito useful, and when does it reduce test value?

## 11. Sources

- **Target official sources:** JUnit 6 user guide/release notes, AssertJ docs, Mockito docs, Gradle JUnit Platform docs, Spring Boot 4.2 testing docs.
- **Volume books:** Unit Testing (Khorikov); Effective Software Testing; Testing Spring Boot Applications Demystified.
- **Packet plan:** create `sources/excerpts/08-junit-6-and-assertj.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
