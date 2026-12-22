---
id: 02.spring-boot-testing-overview
title: Spring Boot Testing Slices
part: 02-spring-boot-4-2
chapter: 6
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
  junit: 6.1.3
  testcontainers: 2.0.5
sources: []
prerequisites: []
related: []
tags:
- spring-boot
- testing
---

# Spring Boot Testing Slices

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** slow, flaky, or over-mocked tests make teams stop testing; test slices give fast web/data tests while full context tests cover integration risks.
- **Mental model:** test pyramid inside Spring Boot — unit → slice → full context → external infrastructure (Testcontainers) → end-to-end/contract tests; each slice loads a deliberate subset of beans.
- **Learning outcomes:** choose the right slice; mock only collaborators; control context caching and properties; test web, JPA, JSON, and clients deterministically.
- **Prerequisites / artifact:** chapters 02–04, JUnit 6 basics; build a multi-slice test suite for the book API.

## 2. How it works (deep dive)

- Boot test bootstrap: `@SpringBootTest`, web environment modes, context cache key, `@TestConfiguration`, `@ActiveProfiles`, property sources, `@DirtiesContext`.
- MVC slice: `@WebMvcTest` from `spring-boot-webmvc-test`, scanned components, auto-configured `MockMvc`, `@MockitoBean`/`@MockitoSpyBean`, JSON assertions, ProblemDetail tests.
- Data slice: `@DataJpaTest`, embedded vs real DB, transactions/rollback, repository queries, SQL visibility, schema initialization.
- Other slices: `@JsonTest`, `@RestClientTest`, `@JdbcTest`, `@WebFluxTest`; what each loads and excludes.
- External services: Testcontainers lifecycle, `@ServiceConnection`, wait strategies, reuse, cleanup, CI Docker requirements.
- Anti-patterns: giant `@SpringBootTest` for everything, mocking domain types, shared mutable test data, hidden sleeps, context-cache pollution.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / junit 6.1.3 / testcontainers 2.0.5)

- **Version-pinned setup:** Boot 4.2.1 starters including `spring-boot-starter-webmvc-test`; JUnit 6; Testcontainers 2.0.5; MockMvc + RestTestClient where appropriate.
- **Guided labs:** write one `@WebMvcTest` for validation/404/406; write one `@DataJpaTest` for repository queries and rollback; add a Testcontainers integration test for PostgreSQL.
- **Best practices:** one slice per concern; assert status/body/headers; use builders; keep tests deterministic; verify context cache behavior.
- **Code module (planned):** `code/java-spring-boot-test-slices/` — not written.

## 4. What changed, deprecated, or removed

- Boot 4 test modules/starters (`spring-boot-<tech>-test`, `-test` companions) and package moves such as `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`.
- Removal of `@MockBean`/`@SpyBean` in favor of `@MockitoBean`/`@MockitoSpyBean`.
- `@SpringBootTest` no longer auto-provides MockMvc; add `@AutoConfigureMockMvc`.
- JUnit 6 baseline and Testcontainers 2.x changes; check migration notes during research.

## 5. Alternatives and trade-offs

- **Unit test vs slice:** unit is fastest but misses wiring/serialization; slice balances speed and coverage.
- **Slice vs full `@SpringBootTest`:** slices are fast and focused; full context catches cross-layer wiring and configuration but is slower.
- **Mock vs Testcontainers:** mocks avoid infrastructure but hide SQL/driver behavior; real DB catches dialect/constraint issues.
- **AssertJ/MockMvc vs RestTestClient:** MockMvc tests the servlet layer without a server; RestTestClient exercises client-server behavior; pick by risk.
- **When not to write a slice test:** pure functions/value objects belong in unit tests; end-to-end flows belong in integration/E2E tests.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Controller routing/JSON/error mapping | `@WebMvcTest` + `MockMvc` + `@MockitoBean` | Full context for every controller test |
| Repository query/mapping | `@DataJpaTest` (+ Testcontainers for dialect) | Mocking repositories in persistence tests |
| JSON serialization only | `@JsonTest` | Starting full web context |
| Cross-layer wiring/config | `@SpringBootTest` | Using it as default unit test |
| External infra behavior | Testcontainers module + `@ServiceConnection` | H2 as a PostgreSQL substitute |

## 7. Production checklist

- [ ] Each test has one clear reason and deterministic data.
- [ ] Context cache is not broken by per-test `@DirtiesContext` or changing property sets unnecessarily.
- [ ] Test names describe behavior and failure condition.
- [ ] Integration tests have timeouts and clean up containers/resources.
- [ ] CI runs unit/slice tests fast and integration tests with Docker available.

## 8. Pitfalls

1. **Over-mocking** — mocking everything proves wiring, not behavior; keep real serialization/validation where risk exists.
2. **H2 hiding PostgreSQL differences** — SQL dialect, constraints, and locking differ; use Testcontainers for critical queries.
3. **Slow context churn** — unique properties/`@MockitoBean` sets create new contexts; group tests carefully.
4. **Asserting only status codes** — body, headers, content type, and side effects matter for API contracts.
5. **Flaky tests with sleeps** — use Awaitility/timeouts and deterministic synchronization.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** book API test suite with MVC slice tests, JPA slice tests, JSON test, and one Testcontainers integration test.
- **Evidence required at verification:** Gradle build/test output, test count, no external network dependency, deterministic assertions.

## 10. Self-check

1. What does each Boot test slice load, and what does it skip?
2. Why did `@WebMvcTest` move package in Boot 4, and how do you mock a service?
3. How do you test ProblemDetail validation and media-type errors with MockMvc?
4. When do you choose Testcontainers instead of an embedded database?

## 11. Sources

- **Target official sources:** Spring Boot 4.2 testing reference, Boot 4.0 migration guide, JUnit 6 docs, Testcontainers 2.x docs, Spring Framework testing reference.
- **Volume books:** Learning Spring Boot 4; Pro Spring Boot 4; Testing Spring Boot Applications Demystified; Effective Software Testing.
- **Packet plan:** create `sources/excerpts/02-spring-boot-testing-overview.md` with live excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
