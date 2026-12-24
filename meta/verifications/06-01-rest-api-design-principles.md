---
chapter: 06.01-rest-api-design-principles
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: REST API Design Principles

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | RFC 9110 safe methods are GET/HEAD/OPTIONS/TRACE; idempotent methods are GET/HEAD/PUT/DELETE/OPTIONS; POST is neither. | RFC 9110 HTTP Semantics | yes |
| 2 | 201 should include Location; 204 for no-content writes; 304 for matching If-None-Match; 412 for failed If-Match preconditions; 409 for current-state conflicts. | RFC 9110 HTTP Semantics | yes (Location wording qualified as SHOULD) |
| 3 | Problem errors use RFC 9457 application/problem+json with type/title/status/detail/instance and extensions. | RFC 9457 | yes (members are optional with defined semantics) |
| 4 | OpenAPI 3.2.1 is the current published OpenAPI baseline (10 Sep 2026). | OpenAPI 3.2.1 specification | yes |
| 5 | Spring Framework 7.1 ProblemDetail status sets HTTP status; Boot 4.2 MVC test slices use @AutoConfigureMockMvc/@MockitoBean. | Spring Framework 7.1 Error Responses; Boot 4.2 Testing | yes |
| 6 | Lab verifies 201/Location, idempotency key replay, ETag/304/If-Match/412, 204/404 delete, bounded pagination. | RestApiDesignTest and ProblemDetailTest local run | yes |

## Code and gates

- [x] Lab tests for this chapter pass on Java 27 / Spring Boot 4.2.1 (`code/java-api-design/`).
- [x] `./gradlew --no-daemon test build` in `code/java-api-design` — 28 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

No blocking findings. RFC wording corrected: 201 Location is SHOULD, 412 covers failed If-Match preconditions; 429 removed because it is not cited from RFC 9110 in the packet. The independent verifier could not read local workspace files; claim lists and official URLs were supplied and checked against public official sources, and lab behavior was checked by the local test run.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
