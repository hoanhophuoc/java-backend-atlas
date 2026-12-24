---
id: packet.06.validation-at-the-boundary
chapter: 06.validation-at-the-boundary
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_framework: "7.1.1", spring_boot: "4.2.1", hibernate_validator: "9.1.6.Final" }
status: complete
---

# Research Packet: Validation at the Boundary

## Official excerpts (accessed 2026-12-23)

- Spring Framework 7.1 Validation Reference — https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html
  - Java Bean Validation applies to `@ModelAttribute`, `@RequestBody`, and `@RequestPart` parameters annotated with `@jakarta.validation.Valid` or `@Validated` when the parameter is a command object rather than a container, has no `Errors`/`BindingResult` immediately after, and does not otherwise require method validation.
  - `MethodArgumentNotValidException` is raised when validating a method parameter individually.
  - Method validation applies when `@Constraint` annotations such as `@Min`, `@NotBlank`, and others are declared directly on method parameters or on the method for the return value; `HandlerMethodValidationException` is raised.
  - Applications should handle both `MethodArgumentNotValidException` and `HandlerMethodValidationException` because either may be raised depending on the controller method signature.
  - `@Valid` is not a constraint annotation; it enables nested constraints within an object. A class-level `@Validated` applies AOP method validation; Spring MVC's built-in method validation applies when the controller has no class-level `@Validated`.
- Spring Framework 7.1 Method Arguments — https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html
  - `Errors`/`BindingResult` can access errors from validation and binding for `@ModelAttribute`, `@RequestBody`, or `@RequestPart` arguments and must be declared immediately after the validated argument.
- Spring Framework 7.1 Release Notes — https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes
  - For web data binding via `WebDataBinder`, request parameter names have a maximum nesting depth of 5 by default; requests exceeding the limit and beginning with a target property result in `400 Bad Request` as of 7.1.1.
- Spring Boot 4.2 Validation Reference — https://docs.spring.io/spring-boot/4.2/reference/io/validation.html
  - Bean Validation method validation is automatically enabled when a JSR-303 implementation such as Hibernate Validator (typically from `spring-boot-starter-validation`) is on the classpath. The application's `MessageSource` resolves `{parameters}` in constraint messages.
  - Target classes with annotated methods need `@Validated` at the type level for method validation to search their methods; Spring MVC's built-in method validation is the controller-specific mechanism described above.
- Boot 4.2.1 BOM — https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom
  - Manages `hibernate-validator` 9.1.6.Final and `spring-boot-starter-validation` 4.2.1.

## Lab evidence (`code/java-api-design/`, 2026-12-23)

- `CreateBookRequest` record: `@NotBlank`, `@Size(max=120)`, `@Min/@Max` year, `@Pattern("\\d{13}")`, `@NotNull @Valid PublisherRequest` nested record, and class-level `@ValidIsbn` + `IsbnChecksumValidator` that reports a property violation on `isbn`.
- `BookApiController` uses `@Valid @RequestBody CreateBookRequest`; `list` uses `@RequestParam @Min(1) @Max(50) int limit`.
- `ApiExceptionHandler` maps both `MethodArgumentNotValidException` and `HandlerMethodValidationException` to `application/problem+json` with `errors[]` containing `field` and `message`.
- `ValidationBoundaryTest` (4 tests): blank/oversized/nested field errors plus assertion that rejected ISBN value is not echoed; class-level ISBN checksum error on `isbn`; `limit=999` maps through `HandlerMethodValidationException` with field `limit`; invalid sort and cursor map to `invalid-query` ProblemDetail.
- `ProblemDetailTest` covers malformed JSON, 415, and 406 boundary behavior.

## Open questions

- None blocking. Validation groups are covered as design guidance from the reference; the lab uses dedicated create/update DTOs and class-level constraints.
