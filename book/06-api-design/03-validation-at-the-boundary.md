---
id: 06.validation-at-the-boundary
title: Validation at the Boundary
part: 06-api-design
chapter: 3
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
- validation
---

# Validation at the Boundary

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** invalid input at the API boundary causes data corruption, security holes, and confusing errors; validation must be explicit, layered, and tested.
- **Mental model:** transport/schema validation → DTO Bean Validation → business/domain invariants → database constraints; reject early with safe, structured errors.
- **Learning outcomes:** define DTO constraints/groups/custom validators; validate nested/container/cross-field data; map validation exceptions; distinguish DTO vs domain validation; test boundary cases.
- **Prerequisites / artifact:** MVC/REST, ProblemDetail; lab with validation DTOs, custom constraint, group validation, and MockMvc error tests.

## 2. How it works (deep dive)

- Jakarta Bean Validation baseline: constraints (`@NotNull`, `@NotBlank`, `@Size`, `@Min`, `@Max`, `@Pattern`, `@Email`, etc.), default messages, interpolation, resource bundles/i18n.
- Validation triggers in MVC: `@Valid`/`@Validated` on `@RequestBody`/`@ModelAttribute`/`@RequestPart`, nested `@Valid`, container element constraints, method validation with `@Constraint` on parameters/return values.
- Exception model: `MethodArgumentNotValidException`, `HandlerMethodValidationException`, `ConstraintViolationException`, binding errors; local `Errors`/`BindingResult` handling.
- Groups/group sequences, cross-field/class-level constraints, custom `ConstraintValidator`/`Payload`; validation of records and constructors.
- DTO validation vs domain invariants: what belongs at boundary vs service/entity/DB constraint; idempotency/mass-assignment/over-posting risks.
- Error response design: field paths, rejected values safety, multiple errors, stable codes; normalizing errors across MVC/security/domain.
- Performance/security: regex DoS, huge payloads, deep nesting limits (Framework 7.1 data-binding nesting), avoiding sensitive value echo, file upload validation.
- Testing: unit validator tests + `@WebMvcTest` boundary tests + integration constraint tests; property-based/edge-case data.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, `spring-boot-starter-validation`, Spring Framework 7.1, Java 25; records + Jakarta constraints; ProblemDetail advice.
- **Guided labs:** create request DTO with nested/cross-field/custom validation; handle both validation exceptions; test blank/oversized/regex/nested/unknown-field payloads; prove DB constraint backup.
- **Best practices:** validate at boundary + enforce domain/DB; whitelist known fields/configure JSON; stable error codes; bound payload/nesting; localize messages; test invalid inputs.
- **Code module (planned):** `code/java-validation-boundary/` — not written.

## 4. What changed, deprecated, or removed

- Spring Framework 7.1 validation exception behavior (both `MethodArgumentNotValidException` and `HandlerMethodValidationException` handling).
- Bean Validation 3.1/Jakarta baseline, Hibernate Validator 9.x changes, Boot 4 starter names.
- Jackson 3 deserialization/unknown-property/nesting behavior; verify defaults.

## 5. Alternatives and trade-offs

- **DTO Bean Validation vs manual validation:** annotations are declarative/consistent; manual validation gives dynamic rules but scatters logic.
- **DTO vs domain validation:** DTO checks format/boundary; domain checks business invariants; both needed, avoid duplicating complex rules.
- **Fail-fast vs collect-all errors:** fail-fast is simple; collecting field errors improves UX but can leak/detail-cost.
- **Bean Validation vs JSON Schema/OpenAPI validation:** schema validates shape; Bean Validation adds semantic constraints; avoid conflicting definitions.
- **When not to use validation groups:** simple endpoints should use dedicated DTOs instead of overloaded groups.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Request shape/format constraints | Dedicated DTO + Jakarta constraints | Validating entities/controllers directly |
| Cross-field/business invariant | Class-level validator or domain service | Only annotations on one field |
| Multiple error response | ProblemDetail with field errors | Raw validation exception string |
| Custom business rules | Domain/service validation + DB constraint | Overloading DTO groups |
| Unknown/sensitive fields | Whitelist DTO fields + safe error | Echoing rejected secret values |

## 7. Production checklist

- [ ] Every request DTO has explicit constraints and tests for boundary values.
- [ ] Both MVC validation exception types mapped consistently.
- [ ] Error details safe (no secrets/stack traces) and localized.
- [ ] Payload/nesting/rate/size limits set; regexes reviewed for DoS.
- [ ] Domain invariants and DB constraints back boundary validation.

## 8. Pitfalls

1. **Handling only one validation exception** — method/parameter constraints raise different exceptions; handle both.
2. **`@Valid` does not validate method parameters by itself** — nested object vs method validation distinction; add constraints/triggers correctly.
3. **Validating entity directly** — over-posting/mass assignment and persistence coupling; use request DTOs.
4. **Echoing rejected values** — passwords/tokens leak into ProblemDetail; omit or mask.
5. **Unbounded nested collections/regex** — CPU/memory DoS; set limits and safe patterns.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** DTO/nested/cross-field/custom validators; MockMvc tests for both validation exceptions, groups, and safe ProblemDetail; DB constraint test.
- **Evidence required at verification:** Gradle test output, response assertions, and exact Framework/Boot validation citations.

## 10. Self-check

1. When is `MethodArgumentNotValidException` vs `HandlerMethodValidationException` raised?
2. What belongs in DTO validation versus domain validation?
3. How do validation groups and class-level constraints work?
4. How do you prevent validation errors from leaking sensitive data?

## 11. Sources

- **Target official sources:** Spring Framework 7.1 MVC Validation reference, Jakarta Bean Validation 3.1 spec, Hibernate Validator 9 docs, Boot 4.2 validation docs, 7.1 release notes.
- **Volume books:** API Design Patterns; Designing Web APIs; Effective Software Testing.
- **Packet plan:** create `sources/excerpts/06-validation-at-the-boundary.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
