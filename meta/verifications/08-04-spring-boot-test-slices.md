---
chapter: 08.spring-boot-test-slices
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Spring Boot Test Slices and Mocking

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Boot 4.2 focused test modules: `spring-boot-webmvc-test` (`@WebMvcTest`), `spring-boot-data-jpa-test` (`@DataJpaTest`), `spring-boot-restclient-test` (`@RestClientTest`), `spring-boot-webflux-test` (`@WebFluxTest`), `spring-boot-jdbc-test` (`@JdbcTest`); `@JsonTest` and `JacksonTester` live in `spring-boot-test-autoconfigure`. | Spring Boot Test Modules; Testing Spring Boot Applications | yes |
| 2 | `@SpringBootTest` defaults to `MOCK`; `RANDOM_PORT` starts a real server; `@AutoConfigureRestTestClient` autowires `RestTestClient`; `@AutoConfigureMockMvc` provides `MockMvc`/`MockMvcTester`. | Spring Boot Testing Spring Boot Applications | yes |
| 3 | `@WebMvcTest` scans controllers, advice, `@JacksonComponent`, converters, filters, interceptors, `WebMvcConfigurer`, argument resolvers and not regular `@Component`/`@ConfigurationProperties`; `@DataJpaTest` uses embedded DB when present, rolls back by default, provides `TestEntityManager`; `@RestClientTest` adds `MockRestServiceServer`; multiple slice annotations in one class are unsupported. | Spring Boot Testing Spring Boot Applications | yes |
| 4 | `@MockitoBean`/`@MockitoSpyBean` override beans and are part of context customizers; `@TestBean` exists; context cache key includes configuration, profiles, property sources, context customizers; default max 32 contexts LRU; cache is per JVM; `@DirtiesContext` evicts contexts. | Spring Framework 7.1 Context Caching; Bean Overriding in Tests; @DirtiesContext | yes |
| 5 | Lab slice tests: `BookControllerSliceTest` (6), `BookRepositorySliceTest` (4), `BookJsonSliceTest` (3), `CatalogClientSliceTest` (2); full lab passes 58 tests including shared full-context integration/E2E tests. | Local `code/java-testing/` test run | yes |

## Code and gates

- [x] Lab tests pass on Java 27 / Spring Boot 4.2.1 (`code/java-testing/`).
- [x] `./gradlew --no-daemon test build` in `code/java-testing` — 58 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier checked the claim list against public official sources and found no blocking errors. Nuance confirmed: `TestEntityManager` ships in the `spring-boot-jpa-test` module (`org.springframework.boot.jpa.test.autoconfigure`), which matches the chapter's import and "available for JPA tests" wording. Slice module names, scan filters, bean override annotations, and cache-key behavior were confirmed.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
