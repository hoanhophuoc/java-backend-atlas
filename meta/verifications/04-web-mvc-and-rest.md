---
chapter: 02.web-mvc-and-rest
verifier: researcher-web (fresh-context web-source verifier) + local code/build/book-locator check
date: 2026-12-22
result: pass
---

# Verification: Spring MVC and REST Controllers

A fresh-context `researcher-web` subagent independently checked 20 enumerated claim
groups from the draft against live official Spring Framework 7.1 reference pages,
Spring Framework 7.0/7.1/7.1.1 release notes, Spring Boot 4.2 reference pages
(servlet, validation, testing, build systems, application properties), Boot 4.0
migration guide, Boot 4.2 release notes, and relevant 7.1.1 Javadoc. The subagent
could not read local files, so the claim list and relevant evidence were supplied
inline in the prompt; it verified the technical assertions, API names, defaults, and
version changes against live sources.

Because the agent had no local file access, the author separately checked local
evidence: the chapter's book citations against the local extracted texts at the cited
PDF pages; exact snippet-to-file parity for `BookController.java`,
`CreateBookRequest.java`, `ApiExceptionHandler.java`, and the `BookControllerTest.java`
excerpt; and the Gradle build/test report (13 tests, 0 failures).

## Claims checked

| # | Claim group | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Spring MVC is the Servlet-API framework from `spring-webmvc`; WebFlux is the parallel reactive stack introduced in Framework 5.0 | Framework 7.1: Spring Web MVC | yes | Confirmed verbatim |
| 2 | `DispatcherServlet` front controller delegates request mapping, view resolution, exception handling; Boot bootstraps via Spring configuration and embedded Servlet container | Framework 7.1: DispatcherServlet | yes | Confirmed |
| 3 | `@RestController` = `@Controller` + `@ResponseBody`; interface-proxy caveat since 6.0; class-based proxying or `@Controller` on interface | Framework 7.1: Declaration | yes | Confirmed |
| 4 | `@RequestMapping` attributes; shortcuts; default all methods; multiple annotations warning/first mapping; method-level `consumes`/`produces` override class-level; `!text/plain` negation; HEAD transparent; OPTIONS `Allow`; `@HttpExchange` single concrete endpoint | Framework 7.1: Mapping Requests | yes | Confirmed |
| 5 | Common method arguments; `@RequestBody` via `HttpMessageConverter`; `Errors`/`BindingResult` immediately after validated argument | Framework 7.1: Method Arguments | yes | Confirmed including multipart request params |
| 6 | `@RequestBody` form-data caveat; `@Valid`/`@Validated`; `MethodArgumentNotValidException`/400; method validation `HandlerMethodValidationException` | Framework 7.1: @RequestBody | yes | Confirmed |
| 7 | Return value semantics: `@ResponseBody`, `ResponseEntity`/`HttpEntity`, `ProblemDetail`/`ErrorResponse`, `void` handling | Framework 7.1: Return Values | yes | Confirmed |
| 8 | `HttpMessageConverter` in `spring-web`, defaults in `RequestMappingHandlerAdapter`; `JacksonJsonHttpMessageConverter` uses `JsonMapper`, supports `application/json`, requires `tools.jackson.core:jackson-databind` | Framework 7.1: HTTP Message Conversion | yes | Confirmed |
| 9 | Local vs global advice scope; `@RestControllerAdvice` combines `@ControllerAdvice` + `@ResponseBody`; global exception handler after local; global model/binder before local; selector runtime performance caveat | Framework 7.1: Controller Advice | yes | Confirmed |
| 10 | MVC validation: argument-level vs method-level exceptions; handle both; `@Valid` not a constraint annotation; class-level `@Validated` AOP proxy caveat; Boot classpath auto-enable, type-level `@Validated`, `MessageSource` | Framework 7.1: Validation; Boot 4.2: Validation | yes | Confirmed; chapter keeps Boot general bean-method validation distinct from MVC controller validation |
| 11 | RFC 9457 `ProblemDetail`/`ErrorResponse`/`ResponseEntityExceptionHandler`; status drives HTTP status; problem+json/xml codecs; `instance` no longer auto-set in 7.1; Boot property default `false`; Boot handler order 0; 7.1 `renderUnhandledExceptions(true)` behavior | Framework 7.1: Error Responses; Boot 4.2: Application Properties; Framework 7.1 notes; 7.1.1 ProblemDetail Javadoc | partial -> fixed | Official-source inconsistency found: 7.1 reference/release notes say `instance` is no longer set to path, while 7.1.1 `ProblemDetail` Javadoc (`setInstance`) still says it is initialized to the request path for `@ExceptionHandler` results. Chapter now notes the conflict and follows the reference/release notes (test asserts no `instance`) |
| 12 | API versioning: Framework 7.0 introduction; `"1.2"` fixed, `"1.2+"` baseline, no value lowest priority; resolvers/strategy/parser; deprecation headers RFC 9745/8594; clients/tests; Boot `spring.mvc.apiversion.*` properties and `ApiVersionDeprecationHandler` beans | Framework 7.0/7.1 notes; Framework 7.1: API Versioning; Mapping Requests; Boot 4.2: Application Properties/Servlet | partial -> fixed | Mapping-mismatch scenario raises `NotAcceptableApiVersionException` (400), distinct from `InvalidApiVersionException` and `MissingApiVersionException` during version validation. Chapter now distinguishes all three |
| 13 | Boot 4.0 migration: `webmvc`/`webmvc-test`, deprecated `web`, `validation`/`validation-test`, transitive test starter; `@MockBean`/`@SpyBean` removed -> `@MockitoBean`/`@MockitoSpyBean`; `@SpringBootTest` no MockMvc (add `@AutoConfigureMockMvc`); Jackson 3 `tools.jackson`/annotations exception; renamed annotations/customizers; JSON property move; `JsonMapper`/`XmlMapper` replacement | Boot 4.0 Migration Guide; Boot 4.2: Testing | yes | Confirmed |
| 14 | MVC auto-configuration replaces `@EnableWebMvc` and cannot be used together; `@WebMvcTest` from `spring-boot-webmvc-test`, package `org.springframework.boot.webmvc.test.autoconfigure`; scanned bean types; auto-configured `MockMvc`; paired with `@MockitoBean` | Boot 4.2: Servlet Web Applications; Testing Spring Boot Applications | yes | Confirmed |
| 15 | Framework 7.0/7.1 changes: Jackson 3 default/Jackson 2 deprecated; legacy path options removed; `AntPathMatcher` deprecated; `<mvc:*` XML deprecated; `HandlerMappingIntrospector` removed; JAXB server auto-detection removed; stricter MIME parsing/invalid Accept 406; web binding nesting depth 5 in 7.1.1 vs 100 in 7.1.0; HTTP QUERY RFC 10008; `RestTemplate` formal deprecation 7.1/removal planned 8.0; multipart converter deprecation | Framework 7.0/7.1/7.1.1 notes | yes | Confirmed; chapter states 5 in 7.1.1 and 100 in 7.1.0 |
| 16 | Boot 4.2 release notes: `RestTemplate`/`TestRestTemplate` infrastructure deprecated in favor of `RestClient`/`RestTestClient`; `spring.mvc.pathmatch.matching-strategy` deprecated with no replacement because path matching no longer configurable; property absent from 4.2 appendix | Boot 4.2 Release Notes; Boot 4.2 Application Properties | yes | Confirmed live; chapter says deprecated, not removed |
| 17 | Book citation consistency: Pro Spring Boot 4 pp. 84-85, 90-93 (RFC 7807 wording); Learning Spring Boot 4 pp. 84-86 and 187-188 (Boot 4 `@WebMvcTest` import package); Spring Start Here pp. 252, 259, 265; Cloud Native Spring in Action pp. 112, 122-125 (`javax.validation` caveat) | Local research packet + local extracted book texts | yes | Author re-checked key phrases at every cited page in local extracts; verifier confirmed supplied descriptions are internally consistent |
| 18 | Code API names and behavior: `ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri()`; `ResponseEntity.created/noContent/status`; `ProblemDetail.forStatusAndDetail/setTitle/setType/setProperty`; `@RestControllerAdvice` + `@Order(HIGHEST_PRECEDENCE)`; `@WebMvcTest` + `MockMvc` + `@MockitoBean` + `MediaType.APPLICATION_PROBLEM_JSON`; Boot property handles malformed JSON as 400 ProblemDetail | Framework 7.1 docs/Javadoc; Boot 4.2 docs; local test run | yes | Verifier confirmed APIs exist; module tests exercise the behavior |
| 19 | `@WebMvcTest` slice scans web components, auto-configures `MockMvc`; test starter brings `spring-boot-starter-test` transitively | Boot 4.2: Testing; Boot 4.0 Migration Guide | yes | Confirmed |
| 20 | Length: 7,475 words (including code, tables, sources) vs style guide typical 1,500-4,000 and split >~5,000 | `meta/style-guide.md` | yes (minor) | Verifier classed as minor editorial concern, not blocking; chapter covers MVC + REST + validation + ProblemDetail + API versioning and includes full tested code excerpts/tables/sources; split candidate noted for later |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml` (Java 27, Spring Framework 7.1.1, Spring Boot 4.2.1); Boot 4.2.1 BOM resolves Spring Framework 7.1.1 (verified by the module build).
- [x] Deprecated/removed/changed list matches official Framework 7.0/7.1/7.1.1 release notes, Boot 4.0 migration guide, and Boot 4.2 release notes.
- [x] Boot 4.2 Application Properties checked live: `spring.mvc.problemdetails.enabled` description "Whether RFC 9457 Problem Details support should be enabled." default `false`; `spring.mvc.apiversion.*` keys present; `spring.mvc.pathmatch.matching-strategy` absent from the 4.2 appendix and deprecated in the 4.2 release notes.
- [x] Caveat recorded: `/reference/7.1/` and `/4.2/` pages show in-development banners and some older Javadoc links on 2026-12-22; chapter cites the pinned reference URLs and 7.1.1 Javadoc URL without treating banners as version facts.
- [x] Conflicting Javadoc caveat recorded for `ProblemDetail.instance` (7.1.1 Javadoc vs 7.1 reference/release notes).

## Code checks

- [x] Snippets match `code/java-web-mvc-and-rest/` exactly for `BookController.java`, `CreateBookRequest.java`, `ApiExceptionHandler.java`, `build.gradle.kts` dependencies, `application.properties`, and the `BookControllerTest.java` excerpt.
- [x] Module files include `BookApiApplication`, `Book`, `BookService`, `InMemoryBookService`, `BookNotFoundException`, `BookController`, `ApiExceptionHandler`, request DTO, properties, and two test classes.
- [x] Build/test output captured: `(cd code/java-web-mvc-and-rest && ./gradlew clean build --console=plain)` -> BUILD SUCCESSFUL; JUnit XML reports 13 tests (12 `BookControllerTest` + 1 `InMemoryBookServiceTest`), 0 failures, 0 errors, 0 skipped, on the Java 27 toolchain / Gradle 9.9.4.
- [x] Deterministic assertions only; Mockito mocks the service in the web slice; no timing/network dependencies.
- [x] Tests cover JSON GET/list/filter, 201 + absolute `Location`, 204, 400 validation ProblemDetail, 400 malformed-JSON ProblemDetail from Boot, 404 ProblemDetail without `instance`, 406 `Accept` negotiation, 415 unsupported media type, and in-memory service behavior.

## Findings

1. [minor, fixed] C11 `ProblemDetail.instance`: 7.1.1 Javadoc conflicts with the 7.1 reference and release notes. Added a caveat in §2.6, pitfall 8, packet, source table, and the verification test asserts no `instance`; added the Javadoc to the source registry/table.
2. [minor, fixed] C12 API versioning exceptions: distinguished `NotAcceptableApiVersionException` (request version cannot match a versioned mapping) from `InvalidApiVersionException` (unsupported version during validation) and `MissingApiVersionException` (required version absent); all 400 responses. Reworded §2.7 and added packet note.
3. [minor, fixed] Packet had a verification placeholder for the Boot 4.2 validation starter description; replaced with the exact live Boot 4.2 Build Systems quote for `spring-boot-starter-validation` and `spring-boot-starter-validation-test`.
4. [minor, accepted] Chapter is 7,475 words including code blocks, tables, and the 28-row source table, above the style guide's ~5,000-word split guidance. Verifier classed this as editorial and non-blocking; topic spans MVC + REST + validation + ProblemDetail + API versioning. Future split candidate: error handling/versioning into the existing API Design chapters.

## Verdict

pass — no blocking findings. The fresh-context verifier found no invented API or substantive version/default mismatch across the 20 claim groups; the two technical clarifications (`ProblemDetail.instance` Javadoc conflict and API-versioning exception distinction) were fixed in the chapter and packet. Local book locators were re-checked at every cited PDF page, code snippets match the files, and the Java 27 / Boot 4.2.1 module builds with 13 passing tests. Chapter marked `verified` with `verified_at: 2026-12-22`.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only migration to Java 27 and Spring Boot 4.2.1 / Framework
  7.1.1, current APIs only.
- **Sources checked (2026-12-23):** Spring Framework 7.1.1 and Spring Boot 4.2.1
  reference docs/Javadoc/release notes plus official JEP facts for Java 27. Independent
  web verifier confirmed the pinned baseline; verifier fixes were applied (JEP 533
  `Joiner` defaults; Boot Set/Map binding claim limited to indexed property
  harmonization in chapter 05).
- **Code:** `./gradlew test build` passes on Temurin 27.0.1.1; 13 tests.
- **Result:** pass; chapter and packet updated in place for re-verification.
