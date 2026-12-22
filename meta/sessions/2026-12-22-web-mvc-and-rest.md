# Session 2026-12-22 — Chapter 04 Spring MVC and REST Controllers

## Done

- Authored and independently verified `book/02-spring-boot-4-2/04-web-mvc-and-rest.md`
  (`02.web-mvc-and-rest`, middle, Java 25 / Spring Framework 7.1.1 / Spring Boot
  4.2.1):
  - Research packet `sources/excerpts/04-web-mvc-and-rest.md` built from live Spring
    Framework 7.1 MVC reference pages, Framework 7.0/7.1/7.1.1 release notes, Boot
    4.2 servlet/validation/testing/build-systems/application-properties pages, Boot
    4.0 migration guide, Boot 4.2 release notes, 7.1.1 `ProblemDetail` Javadoc, and
    four in-scope books (`Pro Spring Boot 4`, `Learning Spring Boot 4`, `Spring Start
    Here`, `Cloud Native Spring in Action`). Book locators are explicit PDF pages;
    era caveats recorded (RFC 7807 vs RFC 9457; `javax.validation` vs
    `jakarta.validation`).
  - Coverage: `DispatcherServlet` mental model, `@RestController`/`@RequestMapping`
    and shortcuts, `consumes`/`produces`, method argument binding, Jackson 3 message
    conversion, `ResponseEntity` and status choices, Bean Validation
    (`MethodArgumentNotValidException` vs `HandlerMethodValidationException`),
    `@RestControllerAdvice` and RFC 9457 `ProblemDetail`, Boot
    `spring.mvc.problemdetails.enabled` (default `false`), handler ordering,
    Framework 7.1 `ProblemDetailsConfigurer.renderUnhandledExceptions`, API
    versioning (`@RequestMapping(version=...)`, `spring.mvc.apiversion.*`,
    deprecation headers), Boot 4 starter/test changes, Jackson 3 migration,
    `RestTemplate` deprecation, path-matching changes, HTTP QUERY, binding-depth
    limit, alternatives, decision guide, production checklist, pitfalls, verified
    example, self-check, sources, changelog.
  - Added 15 official sources to `sources/registry/official-sources.yaml`
    (122 -> 137 tier-1 entries), including a new 7.1.1 `ProblemDetail` Javadoc entry,
    and corrected the existing `spring-framework-error-responses` URL to
    `https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html`.
- Built verified example `code/java-web-mvc-and-rest/`:
  - Gradle 9.9.4 wrapper (Kotlin DSL), Java 25 toolchain, Boot 4.2.1 BOM,
    `spring-boot-starter-webmvc`, `spring-boot-starter-validation`,
    `spring-boot-starter-webmvc-test`; Boot 4.2.1 resolves Framework 7.1.1.
  - `BookController` (`@RestController`, `@RequestMapping("/api/books")`, list with
    optional `@RequestParam author`, get, plain-text citation via `produces`,
    create with `@Valid @RequestBody` + 201 `Location` via
    `ServletUriComponentsBuilder`, delete with 204); `CreateBookRequest` Jakarta
    validation record; `BookService` + `InMemoryBookService`; `BookNotFoundException`;
    `ApiExceptionHandler` (`@RestControllerAdvice` + `@Order(HIGHEST_PRECEDENCE)`
    rendering 404 and validation 400 `ProblemDetail`); `application.properties` with
    `spring.mvc.problemdetails.enabled=true`.
  - Tests: `BookControllerTest` (12 tests, `@WebMvcTest` + `@MockitoBean` + MockMvc)
    and `InMemoryBookServiceTest` (1 test); JUnit XML reports 13 tests, 0 failures,
    0 errors, 0 skipped.
  - `(cd code/java-web-mvc-and-rest && ./gradlew clean build --console=plain)` ->
    BUILD SUCCESSFUL on the Java 25 toolchain / Gradle 9.9.4.
- Independent fresh-context `researcher-web` subagent verified 20 enumerated claim
  groups against live official Spring sources: PASS, no invented API or substantive
  mismatch. Minor findings fixed:
  1. Documented the conflicting 7.1.1 `ProblemDetail` Javadoc (`instance` path
     initialization) versus 7.1 reference/release notes; added Javadoc source and
     test asserting no `instance` in the advice response.
  2. Distinguished `NotAcceptableApiVersionException` (mapping mismatch) from
     `InvalidApiVersionException`/`MissingApiVersionException` (validation).
  3. Replaced a packet placeholder with exact Boot 4.2 validation starter quotes.
  4. Accepted length as a minor editorial note (7,475 words including code, tables,
     and 28 source rows; verifier classed as non-blocking).
  Recorded in `meta/verifications/04-web-mvc-and-rest.md`; chapter set to
  `status: verified`, `verified_at: "2026-12-22"`.
- Local verification: book key phrases re-checked at every cited PDF page in local
  extracts; chapter code snippets matched source files exactly; Boot 4.2 application
  properties checked live.
- Bookkeeping: updated `meta/coverage-matrix.md` row 4, volume 02 `README.md`,
  `book/index.md`, root `README.md`, `meta/STATE.md`, `meta/sessions/NEXT-SESSION.md`.
- qmd embed background run from earlier in the day finished (exit 0): 4,719 chunks
  from 67 documents embedded; 37 chunks failed after retries because the LLM session
  expired, leaving 4 documents pending; `npx qmd status` shows 73,227 vectors,
  610.5 MB, 235 indexed files. Noted in `meta/STATE.md`.

## Verification

- Fresh-context verifier: `researcher-web` subagent, PASS; two minor technical
  findings fixed; version/Javadoc caveats recorded.
- Build: `code/java-web-mvc-and-rest` -> BUILD SUCCESSFUL, 13 tests,
  0 failures/errors/skipped.
- Gates: `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`
  (22 version rows, 137 official sources), `python3 -m unittest discover -s tests`
  (70 tests OK), `.venv/bin/zensical build` (no issues), `git diff --check`.

## Files

- `book/02-spring-boot-4-2/04-web-mvc-and-rest.md`
- `sources/excerpts/04-web-mvc-and-rest.md`
- `sources/registry/official-sources.yaml`
- `code/java-web-mvc-and-rest/`
- `meta/verifications/04-web-mvc-and-rest.md`
- `meta/coverage-matrix.md`, `meta/STATE.md`, `meta/sessions/NEXT-SESSION.md`
- `book/index.md`, `book/02-spring-boot-4-2/README.md`, `README.md`
