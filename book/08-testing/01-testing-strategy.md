---
id: 08.testing-strategy
title: Testing Strategy and the Test Pyramid
part: 08-testing
chapter: 1
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  junit: "6.1.3"
  testcontainers: "2.0.5"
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
  - id: junit-6-1-3-user-guide
    type: official
    locator: "JUnit 6.1.3 User Guide"
    url: "https://docs.junit.org/6.1.3/user-guide/index.html"
  - id: testcontainers-java-docker-environment
    type: official
    locator: "Testcontainers for Java: Container runtime requirements"
    url: "https://java.testcontainers.org/supported_docker_environment/"
  - id: testcontainers-java-startup-and-waits
    type: official
    locator: "Testcontainers for Java: Waiting for containers to start or be ready"
    url: "https://java.testcontainers.org/features/startup_and_waits/"
  - id: spring-framework-7-1-test-context-caching
    type: official
    locator: "Spring Framework 7.1 Reference: Context Caching"
    url: "https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/ctx-management/caching.html"
  - id: packet-08-testing-strategy
    type: internal
    locator: "sources/excerpts/08-testing-strategy.md"
prerequisites:
  - 02.spring-boot-testing-overview
related:
  - 08.junit-6-and-assertj
  - 08.spring-boot-test-slices
tags:
  - testing
  - strategy
---

# Testing Strategy and the Test Pyramid

> **TL;DR.** A test strategy is a risk portfolio, not a coverage percentage. Put fast unit tests on domain rules, slice tests on one boundary, real-infrastructure tests on SQL/constraints/transactions, contract checks on service interfaces, a tiny E2E smoke suite on critical journeys, and performance smoke or benchmarks in a separate budget. Every risk has an owner, a test level, a CI stage, and a deterministic design.

## 1. Why it matters / mental model

Tests buy confidence at a cost. A suite with only mocked unit tests is fast but can miss SQL constraints, JSON shape changes, and HTTP wiring. A suite with only full-stack E2E tests is realistic but slow, flaky, and expensive to diagnose. The strategy chooses the cheapest level that still detects each important failure.

Spring Boot 4.2 organizes test support into general modules (`spring-boot-test` for core items, `spring-boot-test-autoconfigure` for auto-configured test support) and focused `-test` modules such as `spring-boot-webmvc-test`, `spring-boot-data-jpa-test`, and `spring-boot-restclient-test` [Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/index.html), [Test Modules](https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html). JUnit 6.1.3 requires Java 17 or newer and runs on the JUnit Platform with Jupiter as the main engine [JUnit User Guide](https://docs.junit.org/6.1.3/user-guide/index.html). Testcontainers 2.0.5 adds real dependencies that need a Docker-compatible runtime [Container runtime](https://java.testcontainers.org/supported_docker_environment/).

Mental model:

```text
Risk -> cheapest test level that detects it -> CI stage -> runtime budget
  domain rule / validation      unit          pull request     seconds
  controller/JSON/repository    slice         pull request     seconds
  PostgreSQL constraints/tx     integration   pull request     under a minute
  service interface drift       contract      pull request     seconds
  critical user journey         E2E smoke     pre-merge/deploy  under a minute
  regression/latency trend      perf smoke    nightly          minutes
```

Learning outcomes:

- classify a risk and choose the narrowest test level that detects it;
- design deterministic test data with fixed clocks, builders, and explicit cleanup;
- decide when a test double is honest and when real infrastructure is required;
- track flakiness, suite time, and risk coverage instead of a single line-coverage number;
- place each check in pull-request, pre-merge, post-deploy, or nightly CI stages.

## 2. How it works (deep dive)

**Test levels and feedback speed.** Unit tests exercise pure logic and service behavior without Spring. Slice tests start only the part of the context needed for a boundary (MVC, JPA, JSON, REST client). Integration tests exercise real dependencies such as PostgreSQL in a container. Contract tests compare consumer expectations with provider behavior without deploying both services. E2E smoke tests drive the real HTTP server through a critical journey. Performance tests measure or guard latency and throughput. Spring's test framework caches application contexts between tests when configuration matches, so similar tests avoid repeated startup cost [Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html). The cache key includes profiles, property sources, and context customizers, and the default cache holds 32 contexts with LRU eviction [Context Caching](https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/ctx-management/caching.html).

**Test doubles.** A dummy is passed but unused; a stub returns canned answers; a spy records calls while delegating; a mock verifies interactions; a fake has working behavior. Use doubles at external boundaries and non-deterministic collaborators (remote APIs, clocks, message brokers), not on value objects or the class under test. Over-mocking moves assertions from real behavior to mock configuration, so a controller test that mocks service, mapper, validator, and repository can pass while the real wiring fails.

**Test design.** Arrange-Act-Assert or Given-When-Then keeps one behavior per test. Name tests by observable behavior ("createDuplicateIsbnReturns409"), not by method name. Assert on outputs, state, or errors; avoid asserting private fields or call sequences that refactoring can change without changing behavior. Cover equivalence classes and boundaries: valid ISBN checksum, malformed length, page minimum/maximum, duplicate key, missing record.

**Deterministic data.** Inject `Clock` and use `Clock.fixed(Instant.parse(...), ZoneOffset.UTC)` instead of calling `Instant.now()` inside production code. Use builders or factory methods for valid fixtures, and vary only the field relevant to each test. Keep IDs and random values controlled. Clean up shared databases before each test or use transaction rollback; rollback only covers work in the test transaction, so HTTP server threads and async workers need explicit cleanup.

**Flakiness.** Common root causes are shared mutable state, test order dependence, wall-clock or timezone assumptions, tiny timeouts, port conflicts, container startup races, and external network calls. Detect flaky tests from repeated CI history, quarantine only with an owner and expiry date, and fix the cause instead of adding retries. For containers, prefer explicit readiness strategies over sleeps [Startup and waits](https://java.testcontainers.org/features/startup_and_waits/).

**Coverage and CI budgets.** Line coverage shows execution, not assertion strength. Track risk coverage: does each high-impact risk have a test at an appropriate level? Add mutation testing or contract checks to critical modules when line coverage is already high but confidence is low. Budget pull-request tests in seconds, integration tests in under a minute, and nightly performance runs separately. Parallelize tests only after isolation is real; JUnit 6 parallel execution is opt-in and requires explicit resource locks for shared state [JUnit User Guide](https://docs.junit.org/6.1.3/user-guide/index.html).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / JUnit 6.1.3 / Testcontainers 2.0.5)

The lab module `code/java-testing/` applies the strategy to one Book API. Its artifact `testing/test-strategy.md` is the executable plan:

| Level | Purpose | Runtime budget | CI stage |
|---|---|---|---|
| Unit | Fast domain rules and service logic with fixed clock/data | seconds | pull request |
| Slice | Controller, JSON, repository, and REST client boundaries | seconds | pull request |
| Integration | Real PostgreSQL behavior, constraints, transaction boundaries | a minute | pull request |
| Contract | Consumer expectation verified against provider schema | seconds | pull request |
| E2E smoke | Critical create -> read -> list -> error journey | a minute | pre-merge and post-deploy |
| Performance | Coarse regression smoke checks; JMH for real measurements | minutes | nightly |

The risk matrix maps each risk to a test class and owner, for example:

| ID | Risk | Level | Verification | CI stage |
|---|---|---|---|---|
| R-01 | Invalid ISBN or page rules reach storage | Unit | `JUnit6AssertJTest` | pull request |
| R-02 | Validation problem shape regresses | Slice | `BookControllerSliceTest` | pull request |
| R-03 | PostgreSQL constraint or transaction behavior differs | Integration | `TestcontainersIntegrationTest` | pull request |
| R-05 | Catalog response contract drifts | Contract | `ContractTest` | pull request |
| R-06 | HTTP wiring or serialization fails end to end | E2E smoke | `E2eSmokeTest` | pre-merge |

Gradle runs the portfolio with the JUnit Platform:

```kotlin
tasks.test {
    useJUnitPlatform()
}
```

The suite uses the Spring Boot 4.2.1 BOM, which manages JUnit Jupiter 6.1.3, AssertJ 3.27.7, Mockito 5.24.0, and Testcontainers 2.0.5. `TestingApplication` exposes a `Clock` bean so unit and service tests can fix time deterministically. `TestingStrategyTest` reads the strategy artifact and fails if a risk row loses an owner, a CI stage, or a referenced test class that is missing, keeping the document synchronized with the suite.

Flaky-test runbook used by the lab:

1. Record the failing test class, seed, time, and CI job link.
2. Reproduce with the same command and keep logs/artifacts.
3. Fix shared state, clock, port, container wait, or timing root cause.
4. Quarantine only with an owner and expiry date; never ignore silently.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / module | What it provides |
|---|---|---|
| JUnit 6.1.3 | `junit-jupiter`, JUnit Platform | Java 17+ runtime, parameterized/dynamic tests, extensions, opt-in parallel execution [User Guide](https://docs.junit.org/6.1.3/user-guide/index.html) |
| Boot 4.2.1 test modules | `spring-boot-*-test` starters/modules | Focused slices for MVC, Data JPA, REST clients, JSON, WebFlux, JDBC [Test Modules](https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html) |
| Spring Test context cache | `TestContext` framework | Reuses contexts by configuration key, default max 32 contexts [Context Caching](https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/ctx-management/caching.html) |
| Testcontainers 2.0.5 | `testcontainers-postgresql`, `spring-boot-testcontainers` | Real Postgres in tests with `@ServiceConnection` and wait strategies [Startup and waits](https://java.testcontainers.org/features/startup_and_waits/) |
| Starter test libraries | `spring-boot-starter-test` | JUnit, Spring Test, AssertJ, Hamcrest, Mockito, JSONassert, JsonPath, Awaitility [Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/index.html) |
| Repository-as-code strategy | `TestingStrategyTest` | Keeps risk matrix, CI stages, and referenced test classes valid in CI |

## 5. Alternatives and trade-offs

- **Many unit tests vs fewer integration tests:** unit tests are fast and pinpoint logic failures; integration tests catch SQL dialect, constraints, transactions, and serialization. Balance by risk: domain rules stay unit-tested, data and HTTP boundaries get slice/integration coverage.
- **Mock-heavy vs real-infrastructure tests:** mocks are fast and deterministic but can only prove mock configuration. Real containers cost startup time and Docker availability but verify the actual database and driver.
- **Line coverage target vs risk-based coverage:** a percentage target is easy to game with assertion-free tests. Risk coverage and targeted mutation/contract checks show whether important failures are detected.
- **E2E vs contract tests:** E2E verifies deployment wiring and a full journey but is slow and couples many services. Contract tests catch interface drift earlier and faster; keep only critical journeys in E2E.
- **Test pyramid vs testing trophy:** the trophy emphasizes integration tests over many shallow unit tests for applications. The principle is the same: choose levels by risk and feedback value, not a fixed ratio.
- **When to skip a test:** trivial getters, framework configuration already verified by a slice, or behavior covered more cheaply at another level. Do not duplicate the same assertion at three levels.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Pure domain rule or validation | Fast unit test with fixed data | Starting a Spring context |
| Controller validation, problem detail, headers | `@WebMvcTest` slice | Full E2E for every error case |
| Real SQL, constraints, transactions | Integration test with PostgreSQL Testcontainers | H2-only test for PostgreSQL-specific behavior |
| Repository query mapping | `@DataJpaTest` slice | Duplicating every query in E2E |
| Cross-service HTTP/message interface | Contract test + schema check | Brittle full-stack E2E for every change |
| Critical user journey | Small E2E smoke set | Huge E2E suite on every commit |
| Latency or throughput regression | JMH benchmark in a dedicated project | Timing assertion on a shared CI runner |

## 7. Production checklist

- [ ] Test strategy maps each high-impact risk to a test level, owner, and CI stage.
- [ ] Deterministic clocks, fixtures, and cleanup are used; tests do not depend on order.
- [ ] External dependencies are mocked only at real boundaries; critical SQL/HTTP paths use real infrastructure.
- [ ] Flaky tests are tracked from CI history, quarantined with owner/expiry, and fixed at the root cause.
- [ ] Coverage is reviewed by risk and assertion quality, not only total percentage.
- [ ] CI runtime budgets exist per level; slow or container tests are separated from fast pull-request checks.

## 8. Pitfalls

1. **Testing implementation details:** private-method calls and exact internal call sequences break on safe refactors; assert observable behavior.
2. **Over-mocking:** mocking every collaborator proves only that mocks were configured; keep at least one real path through each boundary.
3. **Shared state and ordering:** tests pass alone and fail together; reset database rows, temporary files, system properties, and static state explicitly.
4. **Coverage worship:** high line coverage with weak assertions misses boundary and error bugs; add mutation/contract checks on critical paths.
5. **Ignoring flaky tests:** retries hide races and erode trust; quarantine narrowly and fix the cause.
6. **Wrong level for the risk:** H2 for PostgreSQL constraints or full E2E for a validation rule creates slow feedback and false confidence.

## 9. Verified example

Path: `code/java-testing/` — run `./gradlew --no-daemon test build`.

- `testing/test-strategy.md` defines levels, budgets, CI stages, risk matrix `R-01`–`R-06`, and the flaky-test runbook.
- `TestingStrategyTest` (5 tests): verifies strategy sections and CI stages, complete risk rows and existing referenced test classes, fixed-clock deterministic data, ISBN/page boundary rules, and runbook rules.
- The lab passes 58 tests across unit, slice, integration, contract, E2E smoke, and performance smoke classes on Java 27, Spring Boot 4.2.1, JUnit 6.1.3, AssertJ 3.27.7, Mockito 5.24.0, Testcontainers 2.0.5, and PostgreSQL 19.

## 10. Self-check

1. What confidence does each test level provide, and what does it cost?
2. When does a mock hide a real integration failure?
3. How do you make time, data, and cleanup deterministic across tests?
4. Which risks in your system lack a test at the right level?
5. How should flaky tests be detected, quarantined, and fixed?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot 4.2 Reference: Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/index.html) | official | Test modules and starter libraries | 2026-12-23 |
| 2 | [Spring Boot 4.2 Reference: Test Modules](https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html) | official | Focused slice modules | 2026-12-23 |
| 3 | [Spring Boot 4.2 Reference: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) | official | Context caching and test slices | 2026-12-23 |
| 4 | [JUnit 6.1.3 User Guide](https://docs.junit.org/6.1.3/user-guide/index.html) | official | Platform, Jupiter, opt-in parallel execution | 2026-12-23 |
| 5 | [Testcontainers: Container runtime requirements](https://java.testcontainers.org/supported_docker_environment/) | official | Docker-compatible prerequisite | 2026-12-23 |
| 6 | [Testcontainers: Waiting for containers](https://java.testcontainers.org/features/startup_and_waits/) | official | Readiness and startup waits | 2026-12-23 |
| 7 | [Spring Framework 7.1: Context Caching](https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/ctx-management/caching.html) | official | Cache key and default max size | 2026-12-23 |
| 8 | `sources/excerpts/08-testing-strategy.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-testing/`), and verification record.
