---
id: 06.validation-at-the-boundary
title: Validation at the Boundary
part: 06-api-design
chapter: 3
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  hibernate-validator: "9.1.6.Final"
sources:
  - id: spring-framework-validation
    type: official
    locator: "Spring Framework 7.1: Validation"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html"
  - id: spring-framework-method-arguments
    type: official
    locator: "Spring Framework 7.1: Method Arguments"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html"
  - id: spring-framework-71-release-notes
    type: official
    locator: "Spring Framework 7.1 Release Notes"
    url: "https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes"
  - id: boot-42-validation
    type: official
    locator: "Spring Boot 4.2 Reference: Validation"
    url: "https://docs.spring.io/spring-boot/4.2/reference/io/validation.html"
  - id: boot-42-build-systems
    type: official
    locator: "Spring Boot 4.2 Reference: Build Systems"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html"
  - id: boot-421-bom
    type: official
    locator: "Spring Boot 4.2.1 BOM (Hibernate Validator 9.1.6.Final)"
    url: "https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom"
  - id: packet-06-validation-at-the-boundary
    type: internal
    locator: "sources/excerpts/06-validation-at-the-boundary.md"
prerequisites:
  - 06.rest-api-design-principles
  - 06.problem-detail-rfc9457
related:
  - 06.versioning-pagination-filtering
tags:
  - api
  - validation
---

# Validation at the Boundary

> **TL;DR.** Validate at layers: HTTP shape/body binding, DTO Bean Validation, business invariants in the domain, and database constraints as the final guard. Spring MVC distinguishes `MethodArgumentNotValidException` for `@Valid @RequestBody` validation from `HandlerMethodValidationException` when constraints are on method parameters. Map both to safe ProblemDetail `errors[]`, never echo rejected sensitive values, and test invalid payloads.

## 1. Why it matters / mental model

Boundary validation turns malformed or hostile requests into fast, predictable 400 responses before business logic or storage runs. It is not a substitute for domain invariants or database constraints: a service can be called by another service, retries can race, and bugs happen. Think in layers:

```text
HTTP syntax/media type -> JSON binding -> DTO Bean Validation -> domain service invariant -> DB constraint
                              |                  |                        |                     |
                       Boot/MVC errors    MethodArgumentNotValid   domain exception     409/constraint
```

Prefer dedicated request DTOs over validating persistence entities. DTOs prevent mass assignment/over-posting, let create and update shapes differ, and keep persistence details out of the API contract.

## 2. How it works (deep dive)

**Bean Validation on command objects.** Spring MVC applies Java Bean Validation to `@ModelAttribute`, `@RequestBody`, and `@RequestPart` parameters annotated with `@jakarta.validation.Valid` or `@Validated` when the parameter is a command object (not a `Map`/`Collection` container), has no `Errors`/`BindingResult` immediately after it, and does not otherwise require method validation [Spring Framework Validation](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html). `@Valid` enables nested constraint validation; it is not itself a constraint.

**Constraints on records.** Jakarta constraints (`@NotBlank`, `@Size`, `@Min`, `@Max`, `@Pattern`, `@NotNull`, etc.) apply to record components like fields. Nested objects need `@Valid` on the component so their constraints run. Hibernate Validator 9.1.6.Final is managed by Boot 4.2.1 and is the default implementation behind `spring-boot-starter-validation` (the lab runs it on Java 27; check Hibernate Validator's compatibility table when selecting a version independently of the Boot BOM) [Boot BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom), [Boot Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html).

**Exception split.** Validation of an individual command object raises `MethodArgumentNotValidException` [Spring Framework Validation](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html). When `@Constraint` annotations are declared directly on method parameters or on the method for a return value, Spring MVC applies method validation and raises `HandlerMethodValidationException`; this supersedes individual parameter validation for that method. Spring documents that applications should handle both exceptions because either can occur depending on the method signature [Spring Framework Validation](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html). `@Valid` does not enable method validation by itself.

**Avoid class-level `@Validated` on MVC controllers.** Placing `@Validated` on a controller class activates AOP-based method validation, while Spring MVC has built-in method validation for controller parameters; Spring documents that built-in support is used by removing class-level `@Validated` from the controller [Spring Framework Validation](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html). Type-level `@Validated` remains appropriate for non-controller service beans whose methods have inline constraints [Boot Validation](https://docs.spring.io/spring-boot/4.2/reference/io/validation.html).

**Cross-field and class-level constraints.** For rules spanning multiple components (e.g., an ISBN checksum over `isbn`, or a date range over two fields), declare a custom annotation and `ConstraintValidator` on the record type. Use `ConstraintValidatorContext.disableDefaultConstraintViolation()` and build a property-node violation so the error maps to the specific field in `errors[]`. For input-specific rules, keep property constraints for format/range and class-level constraints for relations; avoid overloading a single DTO with many validation groups when separate create/update DTOs are clearer.

**Mapping to ProblemDetail.** In the advice, collect field errors and global errors into a stable `errors[]` array of `{field, message}`; for `HandlerMethodValidationException`, iterate `getParameterValidationResults()` and each result's `getResolvableErrors()` to get the parameter name and message. Put safe messages only; do not include `rejectedValue`, raw stack traces, SQL, or secrets. Return `application/problem+json` with a stable `type` URI (chapter 02). `Boot`'s `MessageSource` resolves `{parameters}` in constraint messages when localization is used [Boot Validation](https://docs.spring.io/spring-boot/4.2/reference/io/validation.html).

**Domain and storage layers.** DTO rules cover format, required fields, ranges, lengths, and patterns. Business rules may need loaded state (e.g., duplicate ISBN, insufficient stock, state transition) and belong in the service/domain; unique and foreign-key constraints in the database remain the final guard against races and bugs. A duplicate unique key should become `409 Conflict`, not a 500.

**Limits and hostile input.** Bound request sizes, collection sizes, pagination limits, and nested depth; avoid catastrophic backtracking regexes; reject unknown or dangerous type conversions early. Framework 7.1 lowers the default web data-binding nesting depth to 5, and as of 7.1.1 requests exceeding the limit that begin with a target property produce `400 Bad Request` [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes). Use dedicated DTOs and explicit allowlists instead of binding directly to entities or maps.

**Local handling vs global advice.** For a controller that needs local error shaping, declare `Errors`/`BindingResult` immediately after the validated argument [Method Arguments](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html). Global advice is usually better for consistent API errors; pick one approach per API.

**Testing.** Test validator units directly and test the HTTP boundary with MockMvc for: blank/missing fields, length overflow, pattern mismatch, nested failures, class-level custom constraints, malformed JSON, method-parameter failures, and that sensitive values are absent from responses. Also assert the service was not called when validation fails.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1)

Record DTO with field, nested, and class-level constraints:

```java
@ValidIsbn
public record CreateBookRequest(
        @NotBlank(message = "title must not be blank")
        @Size(max = 120, message = "title must be at most 120 characters")
        String title,

        @NotBlank(message = "author must not be blank")
        String author,

        @Min(value = 1900, message = "year must be >= 1900")
        @Max(value = 2100, message = "year must be <= 2100")
        int year,

        @NotBlank(message = "isbn must not be blank")
        @Pattern(regexp = "\\d{13}", message = "isbn must be 13 digits")
        String isbn,

        @NotBlank(message = "genre must not be blank")
        String genre,

        @NotNull(message = "publisher must not be null")
        @Valid
        PublisherRequest publisher) {
}
```

Class-level validator that reports the violation on the `isbn` field:

```java
public class IsbnChecksumValidator implements ConstraintValidator<ValidIsbn, CreateBookRequest> {

    @Override
    public boolean isValid(CreateBookRequest request, ConstraintValidatorContext context) {
        if (request == null || request.isbn() == null || !request.isbn().matches("\\d{13}")) {
            return true;
        }
        String digits = request.isbn();
        int total = 0;
        for (int i = 0; i < 12; i++) {
            int digit = digits.charAt(i) - '0';
            total += (i % 2 == 0) ? digit : digit * 3;
        }
        int checkDigit = (10 - (total % 10)) % 10;
        if (checkDigit == digits.charAt(12) - '0') {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("isbn")
                .addConstraintViolation();
        return false;
    }
}
```

Controller triggers and method-parameter constraints:

```java
@PostMapping(version = "1.1", consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest request,
        @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) { ... }

@GetMapping(version = "1.1")
BookPageResponse list(
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) int limit,
        @RequestParam(required = false) String cursor,
        @RequestParam(required = false) String genre,
        @RequestParam(required = false) String sort) { ... }
```

Map both validation exceptions in the advice; for `HandlerMethodValidationException`, collect `getParameterValidationResults()` and `getResolvableErrors()` into `errors[]` (see `code/java-api-design/src/main/java/atlas/apidesign/ApiExceptionHandler.java`).

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Framework 7.1.1 built-in MVC method validation with `HandlerMethodValidationException` for direct parameter/return constraints, alongside `MethodArgumentNotValidException` for command objects [Spring Framework Validation](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html).
- Framework 7.1.1 web data-binding nesting depth default 5 and 400 response for over-depth property paths [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes).
- Boot 4.2.1 manages Hibernate Validator 9.1.6.Final and provides `spring-boot-starter-validation` [Boot BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom).
- Boot 4.2 `MessageSource` resolution of `{parameters}` in constraint messages [Boot Validation](https://docs.spring.io/spring-boot/4.2/reference/io/validation.html).

## 5. Alternatives and trade-offs

- **Declarative Bean Validation vs manual checks:** annotations are reusable, declarative, and produce consistent errors; manual code is flexible for dynamic rules but scatters validation across controllers.
- **DTO validation vs domain validation:** DTO checks format/required/range; domain checks invariants that require state; both are necessary, avoid duplicating complex rules.
- **Collect all errors vs fail fast:** collecting field errors gives better client UX but costs more work and can expose more detail; keep messages safe and bounded.
- **Dedicated DTOs vs validation groups:** separate create/update DTOs are clearer and avoid group/sequence complexity; groups fit rare shared objects with different views.
- **Local `Errors` handling vs global advice:** local handling is explicit but duplicates error shaping; global advice keeps one response contract.
- **Bean Validation vs JSON Schema/OpenAPI validation:** JSON Schema validates document shape at contract level; Bean Validation adds semantic constraints at runtime; keep them aligned.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Request shape/format constraints | Dedicated DTO + Jakarta constraints | Validating persistence entities |
| Nested object fields | `@Valid` on the nested component | Assuming nested constraints run automatically |
| Cross-field rule | Class-level custom constraint with property node | Duplicating checks in every controller |
| Method parameter constraints | `@Constraint` on parameter + `HandlerMethodValidationException` mapping | Class-level `@Validated` on controller |
| Multiple validation failures | Safe `errors[]` in ProblemDetail | Echoing rejected secret values |
| Business invariant / uniqueness | Domain service + DB unique constraint -> 409 | Validation annotations alone |

## 7. Production checklist

- [ ] Every request DTO has explicit constraints and boundary tests (blank, max, min, invalid pattern, null publisher).
- [ ] Both `MethodArgumentNotValidException` and `HandlerMethodValidationException` are mapped consistently.
- [ ] Error details are safe, bounded, and localized when required.
- [ ] Request size, nesting, page size, and regex patterns are reviewed for abuse/DoS.
- [ ] Domain invariants and database constraints back boundary validation.
- [ ] Tests assert the service is not invoked on invalid input and sensitive values are absent.

## 8. Pitfalls

1. **Handling only one validation exception:** method-parameter constraints raise `HandlerMethodValidationException`; map both.
2. **Expecting `@Valid` to validate method parameters:** it only enables nested validation; constraints must be on the parameters or use bean validation annotations on command objects.
3. **Validating entities directly:** over-posting/mass assignment and schema coupling; use request DTOs.
4. **Echoing rejected values:** passwords/tokens/secret inputs leak into error bodies; return field names and safe messages only.
5. **Adding class-level `@Validated` to controllers:** switches to AOP method validation and bypasses MVC's built-in handling; avoid it on controllers.
6. **Unbounded nested collections or regexes:** CPU/memory DoS; cap sizes and use linear-time patterns.

## 9. Verified example

`code/java-api-design/` uses Spring Boot 4.2.1, `spring-boot-starter-validation`, Hibernate Validator 9.1.6.Final, and Java 27.

- `ValidationBoundaryTest` (4 tests):
  - `blankAndOversizedFieldsProduceValidationProblemDetail`: 121-char title, blank author, `isbn: "123"`, and blank nested `publisher.name` produce 400 `application/problem+json` with fields `title`, `author`, `isbn`, `publisher.name`; body does not contain `"123"`.
  - `classLevelIsbnChecksumValidatorReportsFieldError`: invalid ISBN-13 checksum produces `errors[0].field == "isbn"` with the checksum message.
  - `methodParameterValidationUsesHandlerMethodValidationExceptionMapping`: `GET /api/books?limit=999` produces 400 with `errors[0].field == "limit"`.
  - `invalidSortAndCursorAreRejectedByServiceValidation`: `sort=isbn;drop` and invalid cursor produce `https://example.com/problems/invalid-query`.
- `ProblemDetailTest` verifies malformed JSON 400, 415, and 406 behavior; `RestApiDesignTest` uses the same DTO for valid creates.

Run:

```bash
cd code/java-api-design
./gradlew --no-daemon test build
```

The module passes 28 tests.

## 10. Self-check

1. When does Spring MVC raise `MethodArgumentNotValidException` versus `HandlerMethodValidationException`?
2. Why should DTO validation and domain/database validation both exist?
3. How does a class-level `ConstraintValidator` report a field-level violation?
4. Why should controllers avoid class-level `@Validated` when using Spring MVC method validation?
5. How do you prevent validation errors from leaking sensitive input?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Framework 7.1 Validation](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html) | official | `@Valid`/`@Validated`, exception split, method validation, controller `@Validated` caveat | 2026-12-23 |
| 2 | [Spring Framework 7.1 Method Arguments](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html) | official | `Errors`/`BindingResult` placement | 2026-12-23 |
| 3 | [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes) | official | Data-binding nesting depth and 400 behavior | 2026-12-23 |
| 4 | [Spring Boot 4.2 Validation](https://docs.spring.io/spring-boot/4.2/reference/io/validation.html) and [Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html) | official | Hibernate Validator starter, method validation, MessageSource | 2026-12-23 |
| 5 | [Boot 4.2.1 BOM](https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom) | official | Hibernate Validator 9.1.6.Final | 2026-12-23 |
| 6 | `sources/excerpts/06-validation-at-the-boundary.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
