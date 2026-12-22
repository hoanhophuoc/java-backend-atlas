---
id: 06.problem-detail-rfc9457
title: Error Handling with ProblemDetail and RFC 9457
part: 06-api-design
chapter: 2
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- api
- errors
---

# Error Handling with ProblemDetail and RFC 9457

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** inconsistent error bodies break clients and observability; RFC 9457 gives a standard machine-readable error shape for HTTP APIs.
- **Mental model:** HTTP status + `application/problem+json` body with standard fields (`type`, `title`, `status`, `detail`, `instance`) and extension members; exceptions/advice map domain/framework failures to it.
- **Learning outcomes:** design stable problem types; map validation/security/domain exceptions; integrate Boot Property/advice ordering; localize messages; test client handling.
- **Prerequisites / artifact:** chapter 04 MVC/REST, chapter 01 REST principles; lab with custom ProblemDetail advice, validation errors, and MockMvc tests.

## 2. How it works (deep dive)

- RFC 9457 fields/media type: `application/problem+json`, `type` URI, `title`, `status`, `detail`, `instance`, extension fields; difference from older RFC 7807 naming.
- Spring APIs: `ProblemDetail`, `ErrorResponse`, `ResponseEntityExceptionHandler`, `ErrorResponseException`, status-driven HTTP status, Jackson/XML codecs.
- Boot integration: `spring.mvc.problemdetails.enabled` default, auto-configured handler order 0, overriding specific exceptions with custom advice ordering.
- Mapping matrix: validation (`MethodArgumentNotValidException`), binding/body errors, media type errors (406/415), missing resource, domain conflicts, auth errors (401/403), unexpected 500.
- Extension design: field errors array, error codes, trace/correlation IDs, i18n via `MessageSource` codes; avoiding leaking stack traces/internal messages.
- Framework 7.1 changes: `instance` no longer auto-populated (and conflicting Javadoc caveat), opt-in `ProblemDetailsConfigurer.renderUnhandledExceptions(true)` and generic 500 behavior.
- Handling `ProblemDetail.instance` via explicit URI/interceptor; content negotiation and error body serialization.
- Testing error contracts with MockMvc and client-side tolerant parsing.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring Framework 7.1.1, `spring-boot-starter-validation`, MockMvc, Java 25; property enabled for built-in MVC exceptions.
- **Guided labs:** custom 404/409 ProblemDetail advice; validation errors with `errors[]`; malformed JSON via Boot handler; verify 406/415; assert `instance` behavior and ordered override.
- **Best practices:** stable `type` URIs; never expose internals; include validation field details; log correlation ID separately; document error catalog; test every 4xx/5xx path.
- **Code module (planned):** `code/java-problem-detail/` — not written.

## 4. What changed, deprecated, or removed

- Framework 7.1 `ProblemDetail.instance` automatic-path behavior removed; opt-in unhandled exception rendering; MVC handler/media-type changes.
- Boot 4.2 property/default changes and Boot auto-configuration handler order.
- Naming shift from RFC 7807 references to RFC 9457; update docs/book comparisons.

## 5. Alternatives and trade-offs

- **ProblemDetail vs custom error envelope:** ProblemDetail is standard/HTTP-integrated; custom envelopes may suit existing clients but lose standard semantics.
- **One advice vs multiple advices:** one central advice is simpler; multiple ordered advices isolate library/domain handlers but ordering matters.
- **Exposing `detail` vs generic message:** helpful details improve UX/debugging but can leak internals; use safe messages + correlation ID.
- **Extension fields vs plain text:** extensions enable client handling but become contract; version/document them.
- **When not to return ProblemDetail:** 204/304 and success responses; errors on non-JSON endpoints may need format-specific bodies.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Domain not found/conflict | Custom exception + ProblemDetail 404/409 | Generic 500 |
| Validation failure | 400 ProblemDetail + field errors | Raw exception stack trace |
| Built-in MVC errors | `spring.mvc.problemdetails.enabled=true` | Assuming default true |
| Override one Boot-handled error | Custom advice ordered ahead of order 0 | Extending Boot's handler blindly |
| Unknown exception | Generic 500, log detail internally | Leaking exception message |

## 7. Production checklist

- [ ] Error catalog (`type`, status, title, extension fields) documented and tested.
- [ ] Validation errors map field/message safely; sensitive inputs not echoed.
- [ ] Unexpected exceptions return generic 500; logs carry correlation ID/stack trace.
- [ ] Advice ordering verified; Boot property matches intended error strategy.
- [ ] Client behavior tested for unknown/new error types and missing fields.

## 8. Pitfalls

1. **Forgetting `spring.mvc.problemdetails.enabled=true`** — built-in errors lack problem bodies; enable/test.
2. **Advice order conflict** — Boot's order 0 handler handles exception first; order custom advice explicitly.
3. **Exposing exception messages** — leaks SQL/hosts/secrets; use safe domain detail, log internal details.
4. **Assuming `instance` contains path in 7.1** — it does not auto-populate; set explicitly if needed.
5. **Overwriting problem content type** — returning `Map`/ResponseEntity with wrong media type; return ProblemDetail and assert content type.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** MockMvc tests for validation, malformed JSON, 404 domain, 409 conflict, 415/406, custom extensions/i18n, and `instance` assertion.
- **Evidence required at verification:** Gradle test output, response JSON/content-type assertions, and official RFC/Spring citations.

## 10. Self-check

1. What are the standard RFC 9457 fields and media type?
2. How does `ProblemDetail.status` determine the HTTP status?
3. How does Boot's auto-configured handler interact with a custom advice?
4. What changed about `instance` and unhandled exceptions in Framework 7.1?

## 11. Sources

- **Target official sources:** RFC 9457, Spring Framework 7.1 Error Responses reference, `ProblemDetail`/`ErrorResponse` Javadoc, Boot 4.2 servlet/application properties/testing docs, 7.1 release notes.
- **Volume books:** API Design Patterns; Designing Web APIs; Pro Spring Boot 4.
- **Packet plan:** create `sources/excerpts/06-problem-detail-rfc9457.md` with RFC/Spring excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
