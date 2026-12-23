---
chapter: 02.spring-boot-testing-overview
verifier: researcher-web (fresh-context web-source verifier) + local code/build/book-locator check
date: 2026-12-23
result: pass
---

# Verification: Spring Boot Testing Slices

A fresh-context `researcher-web` subagent independently checked 14 enumerated claim
groups from the draft against live official Spring Boot 4.2/4.2.1 reference pages and
Javadoc, Spring Framework 7.1 testing documentation/Javadoc, JUnit 6 upgrade guide
and release notes, Testcontainers 2.0 release notes and runtime/wait/reuse docs, and
the Spring Boot 4.0 migration guide and 4.2 release notes. The subagent had no local
file access; claim groups and evidence were supplied inline.

The verifier initially returned **fail for publication as written** because its web
environment served 4.2.0-M2 preview pages, could not confirm a published 4.2.1 BOM,
and flagged one API nuance plus several attribution/scope issues. The author resolved
the evidence gap by fetching the official Maven Central
`spring-boot-dependencies-4.2.1.pom` (properties verified: Spring Framework 7.1.1,
JUnit Jupiter 6.1.3, Testcontainers 2.0.5, Jackson 3.1.9, H2 2.5.252, PostgreSQL JDBC
42.7.15), cross-checking the quoted 4.2.1 Javadoc pages already in the packet, and
confirming the same versions in the local Gradle resolution. All actionable findings
were fixed in the chapter and packet; the final result is **pass**.

Because the agent could not read local files, the author separately checked local
evidence: book citations against the local extracted texts at the cited locators;
normalized snippet-to-file parity for all eight code-file blocks against
`code/java-spring-boot-test-slices/` (plus the one bash block); the Gradle test
report (21 tests, 0 skipped, 0 failures, 0 errors); and chapter length (12,974 total
words, about 9,850 prose words excluding code, tables, blockquotes, and
frontmatter/sources, within the 6,000–10,000 prose target).

## Claims checked

| # | Claim group | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Boot 4.2 testing support: `spring-boot-test` core, `spring-boot-test-autoconfigure` auto-configuration, focused `-test` modules; `spring-boot-starter-test` provides JUnit Jupiter, AssertJ, Hamcrest, Mockito, JSONassert, JsonPath, Awaitility; JUnit 4 vintage engine with `hamcrest-core` excluded | Boot 4.2: Testing; Test Scope Dependencies | yes | Confirmed live |
| 2 | Test modules and package conventions: `spring-boot-<technology>-test`, `org.springframework.boot.<technology>.test`, `spring-boot-starter-<technology>-test`; migration guide states all test starter POMs bring `spring-boot-starter-test` transitively; `@JsonTest` remains in `spring-boot-test-autoconfigure` / `org.springframework.boot.test.autoconfigure.json` | Boot 4.2: Test Modules; Boot 4.0 Migration Guide; 4.2.1 `JsonTest` Javadoc | yes, attribution fixed | Chapter now attributes the starter-test transitive claim to the migration guide; packet JSONTest package quote is 4.2.1 Javadoc |
| 3 | Slice semantics: `@WebMvcTest` scanned types (non-exhaustive, 4.2.1 Javadoc adds `ErrorAttributes`, message converters, security types), auto-configured MockMvc/MockMvcTester, package; `@DataJpaTest` entities/repositories, embedded DB, `showSql`, rollback, `TestEntityManager`, `@AutoConfigureTestDatabase`; `@RestClientTest` MockRestServiceServer/RestClient.Builder/full URI; `@JsonTest` mapper helpers; `@JdbcTest` | Boot 4.2: Testing Spring Boot Applications; Test Slices appendix; 4.2.1 slice Javadocs | yes, wording fixed | Verifier confirmed packages, rollback, imports, and helper package; author fixed the scan list to be explicitly non-exhaustive. `showSql` default and REST client full-URI rule remain backed by quoted Boot 4.2 reference text in the packet. |
| 4 | `@SpringBootTest` configuration search, warning against area-specific config, explicit `@ComponentScan` disabling slicing filters; webEnvironment modes `MOCK`/`RANDOM_PORT`/`DEFINED_PORT`/`NONE`; separate client/server threads and transactions in real-server modes | Boot 4.2: Testing Spring Boot Applications | yes | Confirmed live |
| 5 | TestContext cache key inputs (including `@DynamicPropertySource`, bean overrides, `@ActiveProfiles`, `@TestPropertySource`), static cache and forked-process caveat; `@DirtiesContext` closes/evicts and rebuilds, class/method modes | Spring Framework 7.1: Context Caching; `@DirtiesContext` | yes | Confirmed live |
| 6 | `@MockitoBean`/`@MockitoSpyBean` package, Boot 4 removal of `@MockBean`/`@SpyBean`, test-class field/constructor-parameter use (not `@Configuration`, per migration guide), strategies `REPLACE`/`REPLACE_OR_CREATE`/`WRAP`, AOP proxy caveat for spies, `spring.factories` registration | Spring Framework 7.1: Bean Overriding in Tests; Boot 4.0 Migration Guide | yes | Confirmed live; migration guide quote covers the `@Configuration` restriction |
| 7 | Boot 4 web testing changes: `@AutoConfigureMockMvc`; `@AutoConfigureTestRestTemplate` and `spring-boot-resttestclient` + `spring-boot-restclient` dependencies; `RestTestClient` relative-link resolution and `@AutoConfigureRestTestClient`; 4.2 `TestRestTemplate` deprecation; `BodySpec` typed methods and `jsonPath` on `BodyContentSpec` | Boot 4.0 Migration Guide; Boot 4.2 Release Notes; Spring Framework 7.1 `RestTestClient` Javadoc | yes, API clarification fixed | Verifier flagged any `BodySpec.jsonPath` implication; chapter now states JSONPath lives on `BodyContentSpec` returned by no-arg `expectBody()`. Existing migration-guide quotes in packet support the `@SpringBootTest`/TestRestTemplate changes. |
| 8 | Testcontainers 2.0.0: JUnit 4 removed, `testcontainers-*` modules, package relocation; `PostgreSQLContainer` non-generic at `org.testcontainers.postgresql`; `testcontainers-postgresql:2.0.5`; Boot 4.2.1 BOM versions | Testcontainers 2.0.0 release notes; Postgres module docs; Maven Central 4.2.1 BOM; Gradle resolution | yes, version evidence added | Verifier could not confirm 4.2.1 BOM in its environment; author verified POM properties live and added POM as chapter source 18 |
| 9 | Boot Testcontainers lifecycle/services: Spring-managed container bean starts before/stopped after other beans; Boot recommendation for cached contexts; JUnit-managed containers lack shutdown-order guarantee; `@ServiceConnection` mechanism, `ContainerConnectionDetailsFactory`, `JdbcDatabaseContainer`, precedence over properties, `name` for generic `@Bean` methods, `@DynamicPropertySource` alternative | Boot 4.2: Testcontainers; 4.2.1 `ServiceConnection` Javadoc | yes | Confirmed live; Javadoc targets/quotes in packet |
| 10 | Wait/startup strategies, 60s default first-mapped-port wait, `withStartupTimeout`/`waitingFor`; reusable containers experimental, opt-in not classpath properties, manual start/stop, CI caveat; Ryuk cleanup/disable/JVM shutdown; Docker env discovery and rootless Podman Ryuk disable | Testcontainers for Java: startup/waits, reuse, configuration, runtime requirements | yes | Confirmed live; minor detail (`DOCKER_*` variable list) remains supported by packet quote |
| 11 | JUnit 6: Java 17 baseline, single version number for Platform/Jupiter/Vintage, JSpecify, removed modules per upgrade guide (`junit-platform-jfr`, `junit-platform-runner`, `junit-platform-suite-commons`), mostly drop-in rationale; 6.1.3 Platform GraalVM fix; 6.1.0 highlights | JUnit 6 upgrade guide; 6.1.3 release notes; 6.0/6.1 release notes | yes, attribution fixed | Chapter now attributes the removed-modules list to the upgrade guide; 6.1.3 fix confirmed |
| 12 | Boot 4.0 migration: `@PropertyMapping` move and `Skip`, classic starters, Jackson 3 package moves except annotations, paired starters (validation, jackson, data-jpa, webmvc, restclient) | Boot 4.0 Migration Guide and Release Notes | yes | Confirmed live |
| 13 | Boot 4.2 docs specifics: Test Slices appendix URL and `@DataJpaTest` imports; multiple slice annotations unsupported; `@AutoConfigure…` on `@SpringBootTest`; `@ImportAutoConfiguration` and `META-INF/spring/...imports`; `@Import` misuse warning | Boot 4.2: Test Slices appendix; Testing Spring Boot Applications | yes | Confirmed live |
| 14 | Conflict checks on book-derived claims: no `BodySpec.jsonPath`; no claim that `@Nested`/constructor injection are new in JUnit 6; no old generic `PostgreSQLContainer<?>` usage for 2.x | Spring Framework 7.1 Javadoc; JUnit release notes; Testcontainers 2.0 release notes | yes | Chapter and lab align with current APIs; book-era caveats stated in packet |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml` (Java 25, Spring Framework 7.1.1, Spring Boot 4.2.1, JUnit 6.1.3, Testcontainers 2.0.5).
- [x] Official Maven Central `spring-boot-dependencies-4.2.1.pom` fetched 2026-12-23: `spring-framework.version=7.1.1`, `junit-jupiter.version=6.1.3`, `testcontainers.version=2.0.5`, `jackson-bom.version=3.1.9`, `h2.version=2.5.252`, `postgresql.version=42.7.15`.
- [x] Gradle build resolves the same versions on the Java 25 toolchain / Gradle 9.9.4 wrapper.
- [x] `@JsonTest` legacy package, `@WebMvcTest`/`@DataJpaTest`/`@RestClientTest` moved packages, and `@ServiceConnection` targets checked against 4.2.1 Javadoc.
- [x] Caveat recorded: verifier's live view served 4.2.0-M2 preview pages; those were not treated as evidence against the pinned 4.2.1 BOM/Javadoc.

## Code checks

- [x] Eight code-file blocks in the chapter match `code/java-spring-boot-test-slices/` files (full files line-for-line; excerpts in order, ignoring relative indentation); the bash block matches the documented test command.
- [x] Module contains `BookApiApplication`, book domain/service/controller/advice/repository/records, `CatalogClient`, main/test `application.properties`, `build.gradle.kts`, `settings.gradle.kts`, Gradle 9.9.4 wrapper, and six test classes.
- [x] Test output captured: `(cd code/java-spring-boot-test-slices && ./gradlew clean test --console=plain)` -> `BUILD SUCCESSFUL` in 24s on 2026-12-23; 21 tests, 0 skipped, 0 failures, 0 errors.
- [x] Per-class results from `build/test-results/test/TEST-*.xml`: `BookControllerTest` 8 (1.654s), `BookRepositoryTest` 4 (0.685s), `BookJsonTest` 3 (0.383s), `CatalogClientTest` 2 (0.283s), `BookApiIntegrationTest` 2 (6.540s), `PostgresIntegrationTest` 2 (11.541s).
- [x] PostgreSQL 19 container (`postgres:19-alpine`) ran through a Spring-managed `@ServiceConnection` bean; Ryuk image `testcontainers/ryuk:0.14.0`; test asserts product name `PostgreSQL` and `jdbc:postgresql://` URL.
- [x] Deterministic assertions only; remote dependencies are mocked (MockRestServiceServer) or containerized locally; no real network service and no OS environment mutation.
- [x] Lab limits documented in §9: H2 fidelity, Docker requirement/cached image, test-only `ddl-auto=create-drop`, mocked downstream, security out of scope, and 406 response body limitation.

## Local book checks

- [x] Pro Spring Boot 4 (4th ed., 2026), PDF pp. 282-295: key quotes found in the local extracted text — `@TypeExcludeFilter`/component-scanning restriction, starter requirement for `@WebMvcTest`, `@JsonTest` core starter note, `@MockitoBean`/RestTestClient discussion, Testcontainers 2.0 integration.
- [x] Learning Spring Boot 4 (4th ed., 2026), PDF pp. 187-206: `@WebMvcTest`, `@DataJpaTest`, `@ServiceConnection`, and static-container lifecycle quotes found.
- [x] Testing Spring Boot Applications Demystified (2023), PDF pp. 53-82: `SpringBootTestContextBootstrapper`, custom slice/`MockMvcBuilders`, `@WebMvcTest` auto-configuration quote, `@DataJpaTest` sliced-context quote found. Fixed packet quote spelling to match the source: “autoconfiguration principle”.
- [x] Cloud Native Spring in Action (2023), PDF pp. 133-135 and 322-325: slice tests, `MockMvc` utility quote, `@WebFluxTest`/`@MockBean` example, `@DataR2dbcTest`/Testcontainers example found; Boot 3-era caveat recorded.
- [x] Book-era differences documented: older books use `@MockBean`/`@SpyBean`, old Testcontainers packages/generic types, PostgreSQL 12/17 images, and (Pro Spring Boot 4 p. 285 caveat) a restclient starter naming mismatch; chapter follows official Boot 4.2 sources for imports/starters.

## Findings

1. [blocking, resolved with evidence] Verifier could not confirm a published Boot 4.2.1 BOM and returned FAIL on version claims (Testcontainers 2.0.5, JUnit 6.1.3, Jackson 3.1.9). Author fetched the official Maven Central `spring-boot-dependencies-4.2.1.pom` and verified all six managed versions, added it as source 18 in the chapter and packet, and scoped the chapter wording to the lab's 4.2.1 BOM. Local Gradle resolution matches.
2. [blocking, fixed] Verifier flagged any implication that `RestTestClient.BodySpec` has `jsonPath`. Chapter §2.5 now states typed `BodySpec` (from `expectBody(Class)`) has typed assertions, while JSONPath assertions are on `BodyContentSpec` returned by no-arg `expectBody()`. Packet lab note aligns.
3. [blocking, fixed by attribution] JUnit 6 removed-module list and starter-test transitive claim were attributed to official migration/upgrade guides, matching the quoted source wording. The verifier's partial excerpts did not include `junit-platform-suite-commons` or the starter-test sentence; both are in the live pages quoted in the packet.
4. [blocking, fixed by citation] Boot 4.0 claims about `@SpringBootTest` no longer providing MockMvc/TestRestTemplate and the required `spring-boot-resttestclient` + `spring-boot-restclient` dependencies are supported by verbatim migration-guide excerpts in the packet; chapter cites that guide.
5. [minor, fixed] `@WebMvcTest` scan list is now explicitly non-exhaustive and cites the 4.2.1 Javadoc for additional infrastructure types (`ErrorAttributes`, message converters, security types).
6. [minor, fixed] Packet quote spelling corrected from “auto-configuration principle” to the book's “autoconfiguration principle”.
7. [minor, resolved] Verifier could not confirm a few slice defaults (`showSql`, `RestClient.Builder` full-URI rule, `BasicJsonTester`/mapper helpers, `@ServiceConnection` targets) from its fetched excerpts. Author kept them because the packet contains verbatim 4.2 reference/Javadoc quotes; no unsupported claim was found in the chapter.
8. [minor, no change] `@MockBean`/`@SpyBean` not allowed on `@Configuration` classes is backed by the quoted Boot 4.0 migration-guide sentence in the packet.

## Verdict

pass — all blocking and actionable findings resolved. The fresh-context verifier confirmed the core technical claims, API names, package moves, defaults, and lifecycle behavior; the chapter, packet, and sources were updated for the `RestTestClient` body-spec distinction, non-exhaustive slice scan list, source attribution, packet quote typo, and verified 4.2.1 BOM versions. The module builds with 21 passing tests (0 skipped), snippets match files, and cited book quotes match local extracts. Chapter marked `verified` with `verified_at: 2026-12-23`.

## Revision verification: Java 27 and latest-only refresh (2026-12-23)

After the first verification, the owner requested latest-version-only coverage: target
Java 27 (Boot 4.2's upper supported bound), keep current APIs, and omit legacy,
deprecated, removed, and historical weakness commentary. The chapter was rewritten
accordingly (section 4 became "Latest capabilities in Spring Boot 4.2.1"; historical
Boot 4.0 migration, JUnit upgrade, Testcontainers 2.0.0, and 2023-book references
were removed from chapter citations; Java 27 toolchain in the lab).

A fresh-context `researcher-web` verifier independently checked 16 revision claim
groups against live official Spring Boot 4.2/4.2.1, Spring Framework 7.1,
JUnit 6.1.3, Testcontainers 2.x, and Maven Central 4.2.1 BOM sources. Result:
**PASS WITH FIX** (1 blocking, 6 minor). All fixes were applied:

1. [blocking, fixed] PostgreSQL 2.0.5 readiness wait: replaced the inaccurate
   "database-aware wait" statement with the actual 2.0.5 behavior — a log-message
   wait for `database system is ready to accept connections` (two matches, 60-second
   timeout) and an override of `waitUntilContainerStarted()` that runs that wait
   strategy — verified from the 2.0.5 `PostgreSQLContainer` source. Added the
   source as chapter source 23.
2. [minor, fixed] Reusable Containers status: stated that reuse is documented as
   experimental, opt-in, keeps containers running after tests, and is not suited
   for CI; CI guidance uses fresh containers.
3. [minor, fixed] `PostgreSQLContainer` wording: noted it extends
   `JdbcDatabaseContainer<PostgreSQLContainer>` with no wildcard, so declare it
   simply as `PostgreSQLContainer`.
4. [minor, fixed] `@JsonTest` mapper wording: removed "first"/precedence phrasing;
   says it auto-configures the available supported JSON mapper (Jackson 3
   `JsonMapper` with `@JacksonComponent`/`JacksonModule`, Gson, or Jsonb).
5. [minor, fixed] Bean-override wording now matches the cited Spring Framework 7.1
   reference (test class or non-static field); removed the constructor-parameter
   mention whose evidence was in a different Javadoc.
6. [minor, fixed] Added Spring Framework 7.1.1 `RestTestClient.BodySpec` Javadoc as
   source 16 for the typed assertion type names and `BodyContentSpec` JSONPath
   distinction.
7. [minor, resolved] Version-rendering nits: the 4.2 reference pages show stable
   4.2.0 wording/selector while the lab uses the 4.2.1 BOM; chapter cites the BOM POM
   for concrete 4.2.1 managed versions. Verifier could not read local files for the
   latest-only citation audit; the author checked that the chapter now cites only
   current official docs/Javadoc, two 2026 books (`Pro Spring Boot 4`, `Learning
   Spring Boot 4`), and the research packet (no migration/upgrade/2.0.0/2023-book
   citations remain).

Local revision checks: chapter prose about 9,056 words (12,088 total words, within
the 6,000–10,000 prose target); 30 chapter sources (27 official, 2 books, 1 internal
packet); official source registry 171 entries; `(cd code/java-spring-boot-test-slices
&& ./gradlew clean test --rerun-tasks --no-build-cache --console=plain)` ->
BUILD SUCCESSFUL in 12s on the Java 27 toolchain, 21 tests, 0 failures, 0 errors,
0 skipped. Updated timings in §9 from that run. Style guide, authoring protocol,
and chapter template now encode the latest-only rule; remaining chapters/outlines
still target Java 25 and need a separate verified migration. The chapter remains
`status: verified`, `verified_at: 2026-12-23`.
