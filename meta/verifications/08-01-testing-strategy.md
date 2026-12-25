---
chapter: 08.testing-strategy
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Testing Strategy and the Test Pyramid

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Spring Boot 4.2 splits test support into `spring-boot-test`, `spring-boot-test-autoconfigure`, and focused `-test` modules (`webmvc-test`, `data-jpa-test`, `restclient-test`, `webflux-test`, `jdbc-test`); `spring-boot-starter-test` provides JUnit, Spring Test/Boot Test, AssertJ, Hamcrest, Mockito, JSONassert, JsonPath, Awaitility. | Spring Boot Testing, Test Modules, Test Scope Dependencies | yes |
| 2 | JUnit 6.1.3 requires Java 17 or newer and runs on the JUnit Platform with Jupiter; nested tests, tags, and opt-in parallel execution are current features. | JUnit 6.1.3 User Guide | yes |
| 3 | Testcontainers requires a Docker-compatible runtime and waits for the first mapped port by default, up to 60 seconds. | Testcontainers runtime and startup/waits docs | yes |
| 4 | Spring TestContext caches contexts by configuration; default max is 32 contexts with LRU eviction. | Spring Framework 7.1 Context Caching | yes |
| 5 | Lab strategy artifact defines six levels, runtime budgets, CI stages, risk matrix R-01–R-06 with owners/verification tests, and flaky-test runbook; `TestingStrategyTest` verifies these and referenced classes exist; lab passes 58 tests. | Local `code/java-testing/` test run | yes |

## Code and gates

- [x] Lab tests pass on Java 27 / Spring Boot 4.2.1 (`code/java-testing/`).
- [x] `./gradlew --no-daemon test build` in `code/java-testing` — 58 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier checked the claim list against public official sources and found no blocking errors. The strategy chapter uses current JUnit 6.1.3, Spring Boot 4.2.1, AssertJ 3.27.7, Mockito 5.24.0, and Testcontainers 2.0.5 versions only.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
