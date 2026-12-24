---
chapter: 06.02-problem-detail-rfc9457
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Error Handling with ProblemDetail and RFC 9457

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | RFC 9457 defines application/problem+json with type/title/status/detail/instance and extension members. | RFC 9457 | yes |
| 2 | ProblemDetail.status determines HTTP status; Problem responses use application/problem+json for JSON clients; extensions via setProperty render as top-level JSON keys. | Spring Framework 7.1 Error Responses; ProblemDetail Javadoc | yes |
| 3 | Boot property spring.mvc.problemdetails.enabled defaults false; when true Boot auto-configures order-0 ProblemDetailsExceptionHandler. | Boot 4.2 Application Properties; Spring Framework 7.1 Error Responses; Boot WebMvcAutoConfiguration | yes |
| 4 | Custom advice ordered ahead of 0 overrides a built-in MVC exception; Boot backs off when the app declares its own ResponseEntityExceptionHandler. | Spring Framework 7.1 Error Responses; Boot WebMvcAutoConfiguration | yes |
| 5 | Framework 7.1 no longer auto-populates ProblemDetail.instance with the request path; use explicit value or ErrorResponse.Interceptor. | Spring Framework 7.1 Release Notes | yes |
| 6 | configureProblemDetails(ProblemDetailsConfigurer) with renderUnhandledExceptions(true) renders generic 500 without exposing the exception message. | Spring Framework 7.1 Release Notes | yes |
| 7 | Message codes are problemDetail.type.[FQCN], problemDetail.title.[FQCN], and problemDetail.[FQCN][suffix] for detail. | Spring Framework 7.1 Error Responses | yes |
| 8 | Lab verifies 404/409 ProblemDetail without instance, Boot-handled malformed JSON 400, 415, 406, and generic 500 without internal message. | ProblemDetailTest local run | yes |

## Code and gates

- [x] Lab tests for this chapter pass on Java 27 / Spring Boot 4.2.1 (`code/java-api-design/`).
- [x] `./gradlew --no-daemon test build` in `code/java-api-design` — 28 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

No blocking findings. Corrected Boot handler type to ProblemDetailsExceptionHandler, detail message code to problemDetail.[FQCN][suffix], and noted media type can be non-JSON when configured. The independent verifier could not read local workspace files; claim lists and official URLs were supplied and checked against public official sources, and lab behavior was checked by the local test run.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
