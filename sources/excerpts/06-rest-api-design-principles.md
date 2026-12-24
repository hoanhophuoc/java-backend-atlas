---
id: packet.06.rest-api-design-principles
chapter: 06.rest-api-design-principles
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_framework: "7.1.1", spring_boot: "4.2.1" }
status: complete
---

# Research Packet: REST API Design Principles

## Official excerpts (accessed 2026-12-23)

- RFC 9110 HTTP Semantics — https://www.rfc-editor.org/rfc/rfc9110.html
  - Safe methods do not change server state; idempotent methods produce the same effect when applied multiple times. POST is neither safe nor idempotent; PUT and DELETE are idempotent, and GET/HEAD are safe.
  - Status codes are grouped into 1xx informational, 2xx success, 3xx redirection, 4xx client error, and 5xx server error classes. `201 Created` returns a `Location` header identifying the created resource. `204 No Content` indicates success without a body. `409 Conflict` applies when the request conflicts with the current state. `412 Precondition Failed` applies when a precondition header such as `If-Match` does not hold. `304 Not Modified` is returned for conditional GET when the representation has not changed.
  - `ETag` identifies a representation version; `If-Match` makes a write conditional; `If-None-Match` supports conditional GET and cache validation.
- RFC 9457 Problem Details for HTTP APIs — https://www.rfc-editor.org/rfc/rfc9457.html
  - Problem details use the `application/problem+json` media type and standard members `type`, `title`, `status`, `detail`, and `instance`; extension members are allowed and must not conflict with standard members.
- OpenAPI Specification v3.2.1 — https://spec.openapis.org/oas/v3.2.1.html
  - Latest published specification (10 September 2026); defines the OpenAPI document structure for paths, operations, parameters, request bodies, responses, schemas, and security schemes.
- Spring Framework 7.1 Error Responses — https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html
  - Returning `ProblemDetail` or `ErrorResponse` from an `@ExceptionHandler` or `@RequestMapping` method renders an RFC 9457 response; the `status` property of `ProblemDetail` determines the HTTP status.
- Spring Framework 7.1 Release Notes — https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes
  - ProblemDetail `instance` is no longer set automatically; applications can set it locally or configure an `ErrorResponse.Interceptor`.
- Spring Boot 4.2 Web Reference — https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html
  - Spring Boot auto-configures Spring MVC and provides `/error` handling. `spring.mvc.problemdetails.enabled` enables RFC 9457 Problem Details responses for MVC exceptions.
- Spring Boot 4.2 Testing Reference — https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html
  - `@WebMvcTest` is in `spring-boot-webmvc-test` and auto-configures Spring MVC infrastructure and MockMvc; `@MockitoBean` provides collaborators.
- Spring Framework 7.1 Validation Reference — https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html
  - `@Valid`/`@Validated` validate `@RequestBody`, `@ModelAttribute`, and `@RequestPart` command objects; `MethodArgumentNotValidException` is raised for individual parameter validation, and `HandlerMethodValidationException` when method validation applies.

## Lab evidence (`code/java-api-design/`, 2026-12-23)

- `RestApiDesignTest` (4 tests):
  - `POST /api/books` with `X-API-Version: 1.1` returns `201 Created`, `Location`, and JSON body.
  - A retried `POST /api/books` with the same `Idempotency-Key` returns the same `Location` and body.
  - `GET /api/books/{id}` returns an `ETag`; `If-None-Match` returns `304`; `PUT` with a wrong `If-Match` returns `412` ProblemDetail; `PUT` with the current ETag returns `204` and a new ETag; a later GET shows the update.
  - `DELETE` returns `204`, and a second `DELETE` returns `404` ProblemDetail.
- `ProblemDetailTest` (5 tests): custom 404 without `instance`, 409 duplicate ISBN, Boot-handled malformed JSON 400, 415/406 statuses, and unhandled exception generic 500 without internal message.
- `VersioningPaginationTest` (5 tests): version 1.0 response shape and deprecation headers, version 1.1 full response + ETag, missing/unsupported version 400, stable cursor pagination, allowlisted sort/filter.

## Open questions

- None blocking. Caching infrastructure (CDN/proxy) and production auth/rate limiting are design topics covered from official docs in prose; the lab uses in-memory state and no external cache.
