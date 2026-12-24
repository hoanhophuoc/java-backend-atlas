---
id: packet.06.problem-detail-rfc9457
chapter: 06.problem-detail-rfc9457
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_framework: "7.1.1", spring_boot: "4.2.1" }
status: complete
---

# Research Packet: Error Handling with ProblemDetail and RFC 9457

## Official excerpts (accessed 2026-12-23)

- RFC 9457 — https://www.rfc-editor.org/rfc/rfc9457.html
  - Media type `application/problem+json`; standard members: `type` (URI identifying the problem type), `title`, `status` (HTTP status code), `detail` (human-readable explanation specific to this occurrence), `instance` (URI identifying this occurrence). Extension members use unique names and must not conflict with standard members.
- Spring Framework 7.1 Error Responses — https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html
  - `ProblemDetail` is the representation for an RFC 9457 problem detail; `ErrorResponse` is the contract for HTTP error details including status, headers, and body; `ResponseEntityExceptionHandler` handles Spring MVC exceptions and `ErrorResponseException`.
  - The `status` property of `ProblemDetail` determines the HTTP status. Jackson JSON and XML codecs use `application/problem+json` / `application/problem+xml` as producible media types for `ProblemDetail`.
  - "As of version 7.1, the ProblemDetail instance field is no longer set to the path."
  - In Spring Boot, `spring.mvc.problemdetails.enabled` auto-configures a `ResponseEntityExceptionHandler` for built-in exceptions; to take over a specific built-in exception, declare another `@ControllerAdvice` ordered ahead of Boot's handler whose order is 0.
  - Message codes: `problemDetail.type.[fully qualified exception class name]`, `problemDetail.title.[...]`, `problemDetail.detail.[...]`.
- Spring Framework 7.1 Release Notes — https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes
  - Opt-in `WebMvcConfigurer.configureProblemDetails(ProblemDetailsConfigurer configurer)` with `configurer.renderUnhandledExceptions(true)` renders exceptions not handled by any `@ExceptionHandler` as `application/problem+json`.
  - With this enabled, `ErrorResponse` exceptions, `ResponseStatusException`, and `@ResponseStatus` exceptions keep their status and detail; Framework exceptions get the same status/detail as `ResponseEntityExceptionHandler`; any other exception results in a generic 500 response. The exception message is never exposed.
- Spring Boot 4.2 Servlet Web Applications — https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html
  - Spring Boot can produce RFC 9457 Problem Details via `spring.mvc.problemdetails.enabled=true`.
- Spring Boot 4.2 Application Properties — https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html
  - `spring.mvc.problemdetails.enabled` default is `false`.
- Spring Framework 7.1.1 ProblemDetail Javadoc — https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/http/ProblemDetail.html
  - `setProperty` adds extension properties rendered as top-level JSON members when Jackson JSON is present.
- Spring Boot 4.2 Build Systems — https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html
  - `spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test`, `spring-boot-starter-validation`, and `spring-boot-starter-validation-test` are current starters.

## Lab evidence (`code/java-api-design/`, 2026-12-23)

- `ApiExceptionHandler` maps `BookNotFoundException` (404), `BookConflictException` (409), `PreconditionFailedException` (412), `InvalidQueryException` (400), `MethodArgumentNotValidException` (400 with `errors[]`), and `HandlerMethodValidationException` (400 with parameter errors). It is ordered `Ordered.HIGHEST_PRECEDENCE`, ahead of Boot's order-0 handler.
- `WebConfig` calls `configureProblemDetails(configurer -> renderUnhandledExceptions(true))`; `application.properties` sets `spring.mvc.problemdetails.enabled=true`.
- `ProblemDetailTest` (5 tests): custom 404 has `application/problem+json`, type/title/status/detail, and no `instance`; duplicate ISBN -> 409; malformed JSON -> 400 Boot problem body; text/plain POST -> 415 and JSON Accept on text endpoint -> 406; unhandled `IllegalStateException("secret internal detail")` -> generic 500 problem without the internal message.
- `ValidationBoundaryTest` / `RestApiDesignTest` also assert validation problem extensions and precondition failure problem bodies.

## Open questions

- None blocking. i18n message resolution is documented from the reference; the lab uses explicit English messages.
