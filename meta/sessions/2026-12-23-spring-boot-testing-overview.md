# Session 2026-12-23 — Chapter 06 Spring Boot Testing Slices

## Done

- Authored and independently verified
  `book/02-spring-boot-4-2/06-spring-boot-testing-overview.md`
  (`02.spring-boot-testing-overview`, middle, Java 27 / Spring Framework 7.1.1 /
  Spring Boot 4.2.1 / JUnit Jupiter 6.1.3 / Testcontainers 2.0.5):
  - Research packet `sources/excerpts/02-spring-boot-testing-overview.md` built from
    live Spring Boot 4.2 Testing, Test Modules, Test Scope Dependencies, Testing
    Spring Boot Applications, Testcontainers, and Test Slices appendix pages; Boot
    4.2.1 slice and `@ServiceConnection` Javadoc; Spring Framework 7.1 context caching,
    `@DirtiesContext`, bean overriding, and transaction docs; Boot 4.0 migration guide;
    Boot 4.2 release notes; Maven Central `spring-boot-dependencies-4.2.1.pom`; JUnit 6
    upgrade guide and 6.1.3 release notes; Testcontainers 2.0.0 release notes and
    runtime/wait/reuse docs; plus four in-scope books with verified local quotes and
    Boot 3-era caveats (Pro Spring Boot 4, Learning Spring Boot 4, Testing Spring Boot
    Applications Demystified, Cloud Native Spring in Action).
  - Coverage: test risk ladder, testing support modules/starters, `@SpringBootTest`
    configuration discovery/web environments/transactions, context caching and
    `@DirtiesContext`, bean overriding (`@MockitoBean`/`@MockitoSpyBean`/strategies),
    slicing internals (`@TypeExcludeFilter`, `@AutoConfigure…`, imports files, custom
    slices), `@WebMvcTest`/MockMvc/MockMvcTester, `@DataJpaTest`/`TestEntityManager`,
    `@JsonTest`/Jackson 3, `@RestClientTest`/`MockRestServiceServer`, other slices,
    Testcontainers 2.x lifecycle/`@ServiceConnection`/waits/reuse/Ryuk/CI, Boot 4.0
    migration changes, JUnit 6 changes, Boot 4.2 deprecations, alternatives,
    decision guide, production checklist, pitfalls, verified lab, self-check/practice,
    annotated sources, changelog.
  - Added 24 official sources to `sources/registry/official-sources.yaml` (145 -> 169
    tier-1 entries): 23 Boot 4.2/4.2.1, Spring Framework 7.1, JUnit 6, and
    Testcontainers sources plus the Maven Central 4.2.1 dependencies POM.
- Built verified example `code/java-spring-boot-test-slices/`:
  - Gradle 9.9.4 wrapper, Java 27 toolchain, Boot 4.2.1 BOM; main `webmvc`,
    `validation`, `data-jpa`, `jackson`, `restclient`, runtime PostgreSQL; test
    `webmvc-test`, `data-jpa-test`, `jackson-test`, `validation-test`,
    `restclient-test`, `spring-boot-testcontainers`, `testcontainers-postgresql`,
    `testcontainers-junit-jupiter`, testRuntimeOnly H2 and JUnit launcher.
  - Main: `BookApiApplication`, `Book`, `BookRepository`, `BookService`,
    `BookController`, `ApiExceptionHandler`, request/response records, exceptions,
    `CatalogClient`; main/test `application.properties`.
  - Tests: `BookControllerTest` (8), `BookRepositoryTest` (4), `BookJsonTest` (3),
    `CatalogClientTest` (2), `BookApiIntegrationTest` (2), `PostgresIntegrationTest`
    (2); total 21 tests, 0 skipped, 0 failures, 0 errors.
  - Lab findings: Spring-managed `@Bean @ServiceConnection PostgreSQLContainer`
    (`postgres:19-alpine`) avoids cached-context shutdown warnings seen with a
    JUnit-managed static container field; unstubbed mock returning null prevented the
    406 content-negotiation case until the service stub returned a non-null
    `BookResponse`; `PostgreSQLContainer` is non-generic in Testcontainers 2.0.5;
    typed `RestTestClient.BodySpec` has typed assertions while `jsonPath` lives on
    `BodyContentSpec`.
- Independent fresh-context `researcher-web` verifier checked 14 claim groups against
  live official sources. It initially returned fail because its environment served
  4.2.0-M2 preview pages, could not confirm the 4.2.1 BOM, and flagged API/scope
  details. Resolved with the official Maven Central 4.2.1 POM (Framework 7.1.1, JUnit
  6.1.3, Testcontainers 2.0.5, Jackson 3.1.9, H2 2.5.252, PostgreSQL JDBC 42.7.15),
  quoted 4.2.1 Javadoc, and local Gradle resolution. Fixes applied:
  1. Clarified `RestTestClient.BodySpec` vs `BodyContentSpec` JSONPath location in
     §2.5, record, and packet.
  2. Made `@WebMvcTest` scanned-type list explicitly non-exhaustive with 4.2.1
     Javadoc citation.
  3. Attributed starter-test transitive and JUnit 6 removed-module lists to the
     migration/upgrade guides.
  4. Added Maven Central `spring-boot-dependencies-4.2.1.pom` as source 18 in the
     chapter (32 sources total: 27 official, 4 books, 1 packet) and scoped managed
     version wording to the lab's 4.2.1 BOM.
  5. Corrected packet book quote spelling (“autoconfiguration principle”) after
     local extracted-text check.
  Recorded in `meta/verifications/06-spring-boot-testing-overview.md`; chapter set to
  `status: verified`, `verified_at: "2026-12-23"`.
- Local verification: all key book quotes found in local extracted texts; eight
  code-file blocks match module files; bash command matches; chapter 12,974 total
  words / ~9,850 prose words (within 6,000–10,000 target). Updated the frozen test
  clock fixture in `tests/test_verify_kb.py` from 2026-12-22 to 2026-12-23 so the
  real-KB test accepts the new verification date while still rejecting future dates.
- Bookkeeping: `meta/coverage-matrix.md` row 6, `meta/STATE.md`, `book/index.md`,
  `book/02-spring-boot-4-2/README.md`, `README.md`, this session log, and
  `meta/sessions/NEXT-SESSION.md`.

## Verification

- Fresh-context verifier: `researcher-web` subagent, 14 claim groups; initial fail
  resolved with 4.2.1 BOM/Javadoc evidence; pass after fixes.
- Build: `(cd code/java-spring-boot-test-slices && ./gradlew clean test --console=plain)`
  -> BUILD SUCCESSFUL in 24s; 21 tests, 0 skipped, 0 failures, 0 errors; PostgreSQL
  container path exercised.
- Gates: `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`
  (22 version rows, 169 official sources), `python3 -m unittest discover -s tests`,
  `.venv/bin/zensical build`, `(cd code/java-spring-boot-test-slices && ./gradlew clean
  build --console=plain)`, `git diff --check`.

## Files

- `book/02-spring-boot-4-2/06-spring-boot-testing-overview.md`
- `sources/excerpts/02-spring-boot-testing-overview.md`
- `sources/registry/official-sources.yaml`
- `code/java-spring-boot-test-slices/`
- `meta/verifications/06-spring-boot-testing-overview.md`
- `tests/test_verify_kb.py` (TODAY fixture)
- `meta/coverage-matrix.md`, `meta/STATE.md`,
  `meta/sessions/2026-12-23-spring-boot-testing-overview.md`,
  `meta/sessions/NEXT-SESSION.md`
- `book/index.md`, `book/02-spring-boot-4-2/README.md`, `README.md`

## Revision — Java 27 and latest-only refresh (2026-12-23)

- Owner asked to use the newest language/framework/library/tools (Java 27) and to
  omit legacy, deprecated, removed, and weakness commentary; focus on current tool
  knowledge.
- Verified latest GA from primary sources: Java 27 (latest GA, Boot 4.2 compatible
  through Java 27), Spring Boot 4.2.1, Spring Framework 7.1.1, JUnit Jupiter 6.1.3,
  Testcontainers 2.0.5, Gradle 9.9.4, Jackson 3.1.9 (BOM-managed), H2 2.5.252,
  PostgreSQL JDBC 42.7.15. Java 27 remains the current LTS line; Java 27 is non-LTS.
- Refreshed chapter 06:
  - frontmatter `java: "27"`; section 3 heading and build snippet use Java 27;
  - section 4 replaced with "Latest capabilities in Spring Boot 4.2.1" API map;
  - removed Boot 4.0 migration/upgrade/2.0.0/2023-book citations and historical
    comparisons; chapter now cites 30 sources (27 official, 2 books from 2026,
    1 internal packet); prose ~9,056 words (12,088 total);
  - removed weakness/limit framing: H2 vs PostgreSQL reframed as current decision
    guidance, lab limitations replaced with production extensions, removed old
    snippet warnings and deprecated API notes;
  - lab `code/java-spring-boot-test-slices/build.gradle.kts` toolchain 25 -> 27;
    `./gradlew clean test --rerun-tasks --no-build-cache --console=plain` ->
    BUILD SUCCESSFUL in 12s, 21 tests, 0 failures/errors/skipped; updated §9
    timings to that run.
- Added 2 official verification sources to registry (169 -> 171): Spring Framework
  7.1.1 `RestTestClient.BodySpec` Javadoc and Testcontainers 2.0.5
  `PostgreSQLContainer` source.
- Fresh-context `researcher-web` verifier checked 16 revision claim groups; outcome
  PASS WITH FIX (1 blocking, 6 minor). Fixes applied: PostgreSQL 2.0.5 readiness
  wait corrected to log-message wait (two matches, 60s) with source; reuse status
  stated as experimental/not for CI/containers stay running; `PostgreSQLContainer`
  self-typed parent wording; JSON mapper wording (no "first"); bean-override
  wording matched to cited reference; added RestTestClient Javadoc citation;
  timings refreshed. Record appended to
  `meta/verifications/06-spring-boot-testing-overview.md`; chapter stays
  `verified`, `verified_at: 2026-12-23`.
- Updated authoring rules for latest-only focus: `meta/style-guide.md`,
  `meta/authoring-protocol.md`, `meta/templates/chapter.md`. Remaining 12 verified
  chapters, 73 outlines, and code modules still use Java 27 and old section-4
  headings; migration to Java 27/latest-only is pending in scoped verified batches.
- Updated `meta/coverage-matrix.md`, `meta/STATE.md`, `meta/sessions/NEXT-SESSION.md`,
  packet, and this log.
