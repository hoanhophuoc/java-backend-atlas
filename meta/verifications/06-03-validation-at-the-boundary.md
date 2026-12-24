---
chapter: 06.03-validation-at-the-boundary
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Validation at the Boundary

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | @Valid @RequestBody command object validation raises MethodArgumentNotValidException. | Spring Framework 7.1 Validation | yes |
| 2 | Constraints on method parameters/return values use MVC method validation and raise HandlerMethodValidationException; both exceptions should be handled; @Valid does not enable method validation. | Spring Framework 7.1 Validation | yes |
| 3 | Class-level @Validated on MVC controllers activates AOP method validation and should be removed to use built-in MVC validation. | Spring Framework 7.1 Validation | yes |
| 4 | Hibernate Validator 9.1.6.Final is managed by Boot 4.2.1 behind spring-boot-starter-validation; MessageSource resolves {parameters}. | Boot 4.2.1 BOM; Boot 4.2 Validation | yes (lab runs on Java 27; Hibernate compatibility table lists Java 27 for 9.2) |
| 5 | Framework 7.1 default web data-binding nesting depth is 5; 7.1.1 returns 400 for over-depth paths starting with a target property. | Spring Framework 7.1 Release Notes | yes |
| 6 | Lab verifies field/nested errors, class-level ISBN checksum mapped to isbn field, method parameter limit error, and safe error messages. | ValidationBoundaryTest local run | yes |

## Code and gates

- [x] Lab tests for this chapter pass on Java 27 / Spring Boot 4.2.1 (`code/java-api-design/`).
- [x] `./gradlew --no-daemon test build` in `code/java-api-design` — 28 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

No blocking findings. Added compatibility-table caveat for Hibernate Validator 9.1 vs Java 27; kept validation groups discussion as design guidance only. The independent verifier could not read local workspace files; claim lists and official URLs were supplied and checked against public official sources, and lab behavior was checked by the local test run.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
