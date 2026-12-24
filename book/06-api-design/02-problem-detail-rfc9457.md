---
id: 06.problem-detail-rfc9457
title: Error Handling with ProblemDetail and RFC 9457
part: 06-api-design
chapter: 2
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
sources:
  - id: rfc9457
    type: official
    locator: "RFC 9457: Problem Details for HTTP APIs"
    url: "https://www.rfc-editor.org/rfc/rfc9457.html"
  - id: spring-framework-error-responses
    type: official
    locator: "Spring Framework 7.1: Error Responses"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html"
  - id: spring-framework-71-release-notes
    type: official
    locator: "Spring Framework 7.1 Release Notes"
    url: "https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes"
  - id: spring-framework-problemdetail-javadoc
    type: official
    locator: "Spring Framework 7.1.1 Javadoc: ProblemDetail"
    url: "https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/http/ProblemDetail.html"
  - id: boot-42-servlet
    type: official
    locator: "Spring Boot 4.2 Reference: Servlet Web Applications"
    url: "https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html"
  - id: boot-42-application-properties
    type: official
    locator: "Spring Boot 4.2 Application Properties"
    url: "https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html"
  - id: boot-42-build-systems
    type: official
    locator: "Spring Boot 4.2 Reference: Build Systems"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html"
  - id: packet-06-problem-detail-rfc9457
    type: internal
    locator: "sources/excerpts/06-problem-detail-rfc9457.md"
prerequisites:
  - 02.web-mvc-and-rest
  - 06.rest-api-design-principles
related:
  - 06.validation-at-the-boundary
tags:
  - api
  - errors
---

# Error Handling with ProblemDetail and RFC 9457

> **TL;DR.** RFC 9457 defines `application/problem+json` with `type`, `title`, `status`, `detail`, and `instance`, plus extension members. Spring Framework 7.1 renders `ProblemDetail`/`ErrorResponse` from `@ExceptionHandler` methods and lets the `status` property set the HTTP status. Boot's `spring.mvc.problemdetails.enabled` is `false` by default; the lab enables it, orders a custom advice ahead of Boot's order-0 handler, maps validation/method validation errors, and enables opt-in generic 500 rendering without exposing exception messages.

## 1. Why it matters / mental model

Inconsistent error bodies force every client to write custom parsing. RFC 9457 gives one machine-readable shape across 4xx/5xx responses, gateway errors, and validations [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457.html). Spring MVC integrates that shape directly into exception handling: a handler method returns `ProblemDetail`, and Spring sets the response status and `application/problem+json` media type [Spring Framework Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html).

Mental model:

```text
request -> DispatcherServlet -> handler throws
  -> top-ordered @RestControllerAdvice (domain + validation handlers)
  -> Boot problem-details handler (order 0, built-in MVC exceptions) [property=true]
  -> ProblemDetailsConfigurer renderUnhandledExceptions(true) (generic 500) [Framework 7.1]
  -> ProblemDetail(status, type, title, detail, extensions) -> application/problem+json
```

## 2. How it works (deep dive)

**RFC 9457 members.** The media type is `application/problem+json`. Standard members are `type` (a URI identifying the problem type), `title`, `status` (the HTTP status code), `detail` (human-readable explanation for this occurrence), and `instance` (a URI identifying this specific occurrence). Extension members are allowed as long as their names do not conflict with standard members [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457.html). Use stable `type` URIs that resolve to documentation; keep `detail` specific and safe.

**Spring types.** `ProblemDetail` is the container for standard and extension members; `ErrorResponse` is the contract exposing status, headers, and an RFC 9457 body, implemented by Spring MVC exceptions; `ResponseEntityExceptionHandler` handles Spring MVC exceptions and `ErrorResponseException` [Spring Framework Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html). Return `ProblemDetail`/`ErrorResponse` from `@ExceptionHandler` or `@RequestMapping` methods. The `status` property determines the HTTP status, and Problem responses use the `application/problem+json` media type for JSON clients (other configured media types, such as XML, are possible). `ProblemDetail.setProperty(...)` adds extension members rendered as top-level JSON keys [ProblemDetail Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/http/ProblemDetail.html).

**`instance` in Spring Framework 7.1.** The `instance` field is no longer set automatically to the request path; Framework 7.1 release notes state applications can set it directly on `ProblemDetail` or configure an `ErrorResponse.Interceptor` [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes). Do not rely on `instance` containing the path; test its presence explicitly if clients expect it.

**Boot integration and handler order.** `spring.mvc.problemdetails.enabled` defaults to `false` [Boot Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html). Setting it to `true` auto-configures Boot's `ProblemDetailsExceptionHandler` (order `0`) that handles built-in exceptions with Problem Details; Boot backs off when the application declares its own `ResponseEntityExceptionHandler`. To override a specific built-in exception, declare a separate `@ControllerAdvice` (not a subclass of `ResponseEntityExceptionHandler`) and order it ahead of `0`, for example with `Ordered.HIGHEST_PRECEDENCE` [Spring Framework Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html). Leave malformed JSON, unsupported media type, and other built-in MVC failures to Boot's handler unless you need custom detail.

**Generic 500 rendering.** Framework 7.1 adds opt-in `WebMvcConfigurer.configureProblemDetails(ProblemDetailsConfigurer configurer)` with `configurer.renderUnhandledExceptions(true)` [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes). With it enabled, exceptions with no matching `@ExceptionHandler` become `application/problem+json`; `ErrorResponse`/`ResponseStatusException`/`@ResponseStatus` keep their status and detail, Framework exceptions get the standard status/detail, and any other exception becomes a generic 500 response that never exposes the exception message.

**Mapping matrix.** Decide each failure's type, status, and extensions:

| Failure | Status | Handling |
|---|---|---|
| Body validation (`@Valid @RequestBody`) | 400 | `MethodArgumentNotValidException` -> `errors[]` |
| Parameter/method validation | 400 | `HandlerMethodValidationException` -> `errors[]` |
| Malformed JSON / media type | 400 / 415 | Boot problem-details handler |
| Missing resource | 404 | Domain exception -> custom `ProblemDetail` |
| Domain conflict (duplicate unique key) | 409 | Domain exception -> custom `ProblemDetail` |
| Precondition header mismatch | 412 | Domain exception -> custom `ProblemDetail` |
| Unhandled server exception | 500 | `renderUnhandledExceptions(true)` -> generic problem |

**Extensions and i18n.** Put machine-readable details in extension members, such as `errors: [{field, message}]`, and keep rejected values out unless they are safe and useful. Spring's default message-code strategy uses `problemDetail.type.[fully qualified exception class name]`, `problemDetail.title.[fully qualified exception class name]`, and `problemDetail.[fully qualified exception class name][suffix]` for detail resolution with `MessageSource` [Spring Framework Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html). Avoid echoing secrets, SQL, stack traces, or internal hostnames in `detail` or extensions; log those server-side with a correlation id.

**Content negotiation.** Problem responses use `application/problem+json`; clients should tolerate unknown extension members and new problem `type` values. Assert content type in tests because a handler returning a `Map` or `ResponseEntity` with an explicit JSON content type loses the standard problem media type.

**Testing.** With MockMvc, assert status, `Content-Type`, standard fields, extensions, header presence, and absence of sensitive data. In Boot 4.2, use `@AutoConfigureMockMvc` with `@SpringBootTest` or `@WebMvcTest` for the MVC slice [Boot Servlet](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1)

Enable Boot Problem Details and opt-in generic 500 rendering:

```properties
spring.mvc.problemdetails.enabled=true
```

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureProblemDetails(ProblemDetailsConfigurer configurer) {
        configurer.renderUnhandledExceptions(true);
    }
}
```

A top-ordered advice maps domain exceptions and validation errors while leaving built-in MVC errors to Boot:

```java
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    @ExceptionHandler(BookNotFoundException.class)
    ProblemDetail handleNotFound(BookNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Book not found", "book-not-found", ex.getMessage());
    }

    @ExceptionHandler(BookConflictException.class)
    ProblemDetail handleConflict(BookConflictException ex) {
        return problem(HttpStatus.CONFLICT, "Book conflict", "book-conflict", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleBodyValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Validation failed", "validation-failed",
                "One or more request fields are invalid");
        List<Map<String, String>> errors = new ArrayList<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.add(Map.of("field", error.getField(), "message", safeMessage(error)));
        }
        for (ObjectError error : ex.getBindingResult().getGlobalErrors()) {
            errors.add(Map.of("field", error.getObjectName(), "message", safeMessage(error)));
        }
        problem.setProperty("errors", errors);
        return problem;
    }

    private static ProblemDetail problem(HttpStatus status, String title, String type, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create("https://example.com/problems/" + type));
        return problem;
    }
}
```

Map `HandlerMethodValidationException` as well (chapter 03); otherwise method-parameter validation failures bypass custom `errors[]` shaping. Keep `instance` unset unless you intentionally configure an `ErrorResponse.Interceptor` or set it locally.

## 4. Latest capabilities in the pinned version (current APIs only)

- RFC 9457 `ProblemDetail`/`ErrorResponse` rendering in Spring Framework 7.1.1 [Spring Framework Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html).
- `ProblemDetail.instance` no longer auto-populated in Framework 7.1; use explicit value or `ErrorResponse.Interceptor` [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes).
- Opt-in `ProblemDetailsConfigurer.renderUnhandledExceptions(true)` for generic 500 Problem Details without exposing exception messages [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes).
- Boot 4.2.1 `spring.mvc.problemdetails.enabled` (default `false`) and order-0 auto-configured `ProblemDetailsExceptionHandler` [Boot Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html).
- Current starters: `spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test`, `spring-boot-starter-validation` [Boot Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html).

## 5. Alternatives and trade-offs

- **ProblemDetail vs custom envelope:** ProblemDetail is standard and integrated with HTTP media types; custom envelopes may fit existing clients but lose standard tooling and semantics.
- **One central advice vs several:** one advice is simple to reason about; split advices only for domain/library boundaries and assign explicit order.
- **Override built-in MVC errors vs let Boot handle them:** overriding gives custom fields/detail but must map exceptions carefully; leaving defaults gives consistent standard behavior with less code.
- **`detail` specificity vs safety:** helpful detail improves debugging; never include internal exception messages—use stable safe text plus a correlation id.
- **Extension fields vs plain text:** extensions enable machine handling but are part of the contract; document and version them.
- **When not to use ProblemDetail:** `204`/`304` and successful responses have no body; non-JSON endpoints may need their own error format.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Domain not found/conflict/precondition | Custom exception + ProblemDetail 404/409/412 | Generic 500 |
| Validation failure | 400 ProblemDetail + `errors[]` | Raw exception stack trace |
| Built-in MVC errors | `spring.mvc.problemdetails.enabled=true` | Assuming default is true |
| Override one Boot-handled error | Custom advice ordered ahead of 0 | Extending Boot's handler just to change one case |
| Unknown exception | Generic 500 + server-side log/correlation id | Leaking `ex.getMessage()` |
| Client parsing | Tolerate unknown members/types | Assuming exact error set forever |

## 7. Production checklist

- [ ] Error catalog documents `type`, status, title, and extension fields.
- [ ] Validation errors map safely; rejected secret values are never echoed.
- [ ] Unexpected exceptions return generic 500 and are logged with correlation id/stack trace.
- [ ] Advice ordering is tested against Boot's order-0 handler.
- [ ] `instance` behavior matches client expectations (explicit or absent).
- [ ] Client tests tolerate new/unknown problem types and extension fields.

## 8. Pitfalls

1. **Forgetting to enable `spring.mvc.problemdetails.enabled=true`:** Boot's built-in MVC errors do not use Problem Details; enable it and test malformed JSON/415 paths.
2. **Advice order conflict:** Boot's order-0 handler takes built-in exceptions first; mark custom advice with higher precedence.
3. **Exposing exception messages:** SQL, hostnames, and secrets leak into `detail`; use safe messages and server-side logs.
4. **Assuming `instance` contains the request path:** Framework 7.1 no longer sets it automatically; set it explicitly if required.
5. **Wrong content type:** returning a `Map` with explicit `application/json` loses `application/problem+json`; return `ProblemDetail` and assert the media type.
6. **Handling only body validation:** method-parameter validation raises `HandlerMethodValidationException`; map both exceptions.

## 9. Verified example

`code/java-api-design/` runs Spring Boot 4.2.1 with `spring.mvc.problemdetails.enabled=true` and `renderUnhandledExceptions(true)`.

- `ProblemDetailTest` (5 tests):
  - `customNotFoundUsesProblemDetailWithoutInstance`: 404, `application/problem+json`, type `https://example.com/problems/book-not-found`, title `Book not found`, status 404, detail, and no `instance`.
  - `duplicateIsbnMapsToConflictProblemDetail`: duplicate seeded ISBN returns 409 with type `.../book-conflict`.
  - `malformedJsonUsesBootProblemDetailsHandler`: malformed JSON returns 400 `application/problem+json` with title `Bad Request` from Boot's handler.
  - `unsupportedMediaTypeAndNotAcceptableReturnStandardStatuses`: text/plain POST -> 415; JSON Accept on text/plain citation -> 406.
  - `unhandledExceptionRendersGeneric500WithoutInternalMessage`: `/api/system/boom` returns generic 500 problem; body does not contain `"secret internal detail"`.
- `ValidationBoundaryTest` verifies body and method validation errors include `errors[].field`/`message`; `RestApiDesignTest` verifies 412 precondition failure.

Run:

```bash
cd code/java-api-design
./gradlew --no-daemon test build
```

The module passes 28 tests.

## 10. Self-check

1. What are the standard RFC 9457 members and media type?
2. How does `ProblemDetail.status` influence the HTTP response?
3. How does Boot's order-0 handler interact with a custom `@RestControllerAdvice`?
4. What changed for `instance` in Spring Framework 7.1?
5. How does `renderUnhandledExceptions(true)` handle unknown exceptions and their messages?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457.html) | official | Media type, standard and extension members | 2026-12-23 |
| 2 | [Spring Framework 7.1 Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html) | official | ProblemDetail/ErrorResponse, status mapping, Boot property, advice order, message codes | 2026-12-23 |
| 3 | [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes) | official | `instance` change, `renderUnhandledExceptions(true)` behavior | 2026-12-23 |
| 4 | [ProblemDetail 7.1.1 Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/http/ProblemDetail.html) | official | `setProperty` extension rendering | 2026-12-23 |
| 5 | [Boot 4.2 Servlet](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html) and [Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html) | official | Problem Details enablement and default | 2026-12-23 |
| 6 | [Boot 4.2 Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html) | official | Current starter names | 2026-12-23 |
| 7 | `sources/excerpts/06-problem-detail-rfc9457.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
