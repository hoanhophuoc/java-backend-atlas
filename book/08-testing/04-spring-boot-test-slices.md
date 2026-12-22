---
id: 08.spring-boot-test-slices
title: Spring Boot Test Slices and Mocking
part: 08-testing
chapter: 4
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
  junit: 6.1.3
sources: []
prerequisites: []
related: []
tags:
- testing
- spring-boot
---

# Spring Boot Test Slices and Mocking

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** full `@SpringBootTest` for every test is slow; slices test one layer with only needed context, but wrong slice/mocks can miss real wiring.
- **Mental model:** `@ContextConfiguration`/auto-configuration filtered by test slice → minimal Spring context → replace outside-layer collaborators → assert boundary behavior.
- **Learning outcomes:** choose slice per layer; configure `@WebMvcTest`, `@DataJpaTest`, `@JsonTest`, `@RestClientTest`, `@SpringBootTest`; replace Boot 3 test annotations; manage contexts/caching.
- **Prerequisites / artifact:** Boot testing basics, JUnit 6; lab with controller/data/json/rest-client slice tests and one full integration test.

## 2. How it works (deep dive)

- Context caching: `@DirtiesContext`, context key/config differences, why extra configs create many contexts, test context failure reporting.
- `@WebMvcTest`: controllers/advice/converters/security inclusion exclusions, MockMvc setup, mocked services, WebMvcTest + security/filters.
- `@DataJpaTest`: embedded/real DB + transaction rollback, repositories/entities, `TestEntityManager`, `@AutoConfigureTestDatabase`, SQL init/migrations caveat, replace with Testcontainers for fidelity.
- `@JsonTest`, `@RestClientTest`, `@WebFluxTest`, `@JdbcTest`, `@JooqTest`, `@GraphQlTest` (as relevant), `@SpringBootTest` webEnvironment modes.
- Replacing collaborators: Boot 4 `@MockitoBean`/`@MockitoSpyBean`/`@TestBean` vs removed `@MockBean`; `@Import`/nested config; avoiding component scan surprises.
- Testing advice/security/ProblemDetail with slices; preserving validation/MVC config; `@AutoConfigureMockMvc`.
- Debugging slice failures: slice not loading required bean, auto-config filtering, property/source differences, caching misdiagnosis.
- Slice strategy vs full integration: when slice mocks hide wiring/security/config bugs.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / junit=6.1.3)

- **Version-pinned setup:** Boot 4.2.1 test starter/modules, `@MockitoBean`, MockMvc, JUnit 6.1.3, Java 25; Boot 4 split test modules verified in research.
- **Guided labs:** `@WebMvcTest` validation/ProblemDetail/security; `@DataJpaTest` repository/constraint test (and Testcontainers variant); `@JsonTest`/`@RestClientTest`; context caching timing comparison.
- **Best practices:** use narrowest slice that proves behavior; replace `@MockBean`; keep context configs uniform; add full integration test for critical wiring; test error paths.
- **Code module (planned):** `code/java-boot-test-slices/` — not written.

## 4. What changed, deprecated, or removed

- Boot 4.2 removed/deprecated `@MockBean`/`@SpyBean` and test starters; replaced by `@MockitoBean`/`@MockitoSpyBean`/`@TestBean` and modular test starters; verify exact migration.
- Boot test annotation/auto-configuration package changes and slice defaults.
- H2/Testcontainers interactions with `@DataJpaTest` defaults; verify current Boot reference.

## 5. Alternatives and trade-offs

- **Slice test vs full `@SpringBootTest`:** slice is fast/focused but mocks outside layer; full context verifies wiring but slower.
- **`@DataJpaTest` rollback vs commit/cleanup:** rollback is fast/isolated; commit tests needed for async/constraint/transaction propagation behavior.
- **MockMvc vs `TestRestTemplate`/WebTestClient:** MockMvc tests MVC without real server; real server catches container/proxy/serialization issues.
- **Mock collaborators vs Testcontainers:** mocks fast but can lie; Testcontainers catches real integration for DB/Kafka.
- **When to skip slices:** small apps can use full integration tests; avoid slice ceremony without speed benefit.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Controller validation/error/security | `@WebMvcTest` + MockMvc | Starting full DB/context |
| Repository/JPQL/constraints | `@DataJpaTest` + real DB/Testcontainers | Only mocks for SQL |
| JSON contract | `@JsonTest` | Full Spring context |
| External HTTP client serialization | `@RestClientTest` | Real external service calls |
| Critical wiring end-to-end | `@SpringBootTest` + Testcontainers | Slice-only for production wiring |

## 7. Production checklist

- [ ] Slice choice documented per test class; narrowest sufficient slice.
- [ ] `@MockBean` replaced with Boot 4 `@MockitoBean`/`@TestBean` equivalents.
- [ ] Context configurations uniform; context count/cache timing watched.
- [ ] Error/security/validation paths tested in slices.
- [ ] Critical wiring covered by at least one full integration test.

## 8. Pitfalls

1. **`@WebMvcTest` missing security/advice config** — security filters/advice not loaded or mocked incorrectly; import/configure explicitly.
2. **`@DataJpaTest` with H2 only** — misses PostgreSQL behavior; use real DB for risky SQL.
3. **Mocking the class under test** — slice/bean replacement hides real behavior; mock collaborators only.
4. **Many context configurations** — slow suite/context cache misses; reuse configs.
5. **Rollback hiding flush/constraint bugs** — assert flush/constraint behavior or commit in dedicated test.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** WebMvcTest (validation/ProblemDetail/security), DataJpaTest (rollback + real DB), JsonTest/RestClientTest, full SpringBootTest wiring test; context timing evidence.
- **Evidence required at verification:** Gradle test output, context cache/timing observation, and Boot 4 testing citations.

## 10. Self-check

1. Which auto-configurations does each test slice load?
2. How do you replace collaborators in Boot 4 test slices?
3. Why can mocking outside-layer collaborators hide bugs?
4. When do you need `@SpringBootTest` over a slice?

## 11. Sources

- **Target official sources:** Spring Boot 4.2 testing reference (slices, `@MockitoBean`, `@TestBean`, test context), Spring Boot 4 migration/release notes, Spring Framework 7.1 MockMvc docs.
- **Volume books:** Testing Spring Boot Applications Demystified; Pro Spring Boot 4; Effective Software Testing.
- **Packet plan:** create `sources/excerpts/08-spring-boot-test-slices.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
