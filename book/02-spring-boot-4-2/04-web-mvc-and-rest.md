---
id: 02.web-mvc-and-rest
title: Spring MVC and REST Controllers
part: 02-spring-boot-4-2
chapter: 4
level: middle
status: verified
verified_at: "2026-12-22"
versions:
  java: "25"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
sources:
  - id: spring-framework-web-mvc
    type: official
    locator: "Spring Web MVC; Section Summary"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc.html"
  - id: spring-framework-mvc-servlet
    type: official
    locator: "DispatcherServlet"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-servlet.html"
  - id: spring-framework-mvc-controller-declaration
    type: official
    locator: "Declaration; AOP Proxies"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann.html"
  - id: spring-framework-mvc-request-mapping
    type: official
    locator: "@RequestMapping; URI patterns; Consumable and Producible Media Types; Parameters and headers; API Version; HTTP HEAD and OPTIONS; @HttpExchange"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html"
  - id: spring-framework-mvc-method-arguments
    type: official
    locator: "Controller method arguments"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html"
  - id: spring-framework-mvc-return-values
    type: official
    locator: "Controller method return values"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/return-types.html"
  - id: spring-framework-mvc-request-body
    type: official
    locator: "@RequestBody"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/requestbody.html"
  - id: spring-framework-mvc-message-converters
    type: official
    locator: "HTTP Message Conversion; JacksonJsonHttpMessageConverter"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/message-converters.html"
  - id: spring-framework-mvc-controller-advice
    type: official
    locator: "Controller Advice"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-advice.html"
  - id: spring-framework-mvc-validation
    type: official
    locator: "Validation"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html"
  - id: spring-framework-error-responses
    type: official
    locator: "Error Responses; Render; Non-Standard Fields; Customization and i18n"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html"
  - id: spring-framework-mvc-api-versioning
    type: official
    locator: "API Versioning; ApiVersionStrategy; Resolution; Validation; Deprecation"
    url: "https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html"
  - id: spring-framework-7-1-1-problemdetail-javadoc
    type: official
    locator: "ProblemDetail; setInstance; setProperty"
    url: "https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/http/ProblemDetail.html"
  - id: spring-framework-7-0-release-notes
    type: official
    locator: "Baseline Upgrades; Removed APIs; Deprecations; API Versioning; Jackson 3; PathPattern; mvc XML"
    url: "https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes"
  - id: spring-framework-7-1-release-notes
    type: official
    locator: "Baseline Upgrades; Removed APIs; Breaking Changes; Deprecations; New and Noteworthy"
    url: "https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes"
  - id: spring-framework-7-1-1-release-notes
    type: official
    locator: "New Features; Bug Fixes"
    url: "https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1"
  - id: spring-boot-4-2-servlet-web-applications
    type: official
    locator: "Spring MVC Auto-configuration; HttpMessageConverters; Error Handling; API Versioning"
    url: "https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html"
  - id: spring-boot-4-2-validation
    type: official
    locator: "Validation"
    url: "https://docs.spring.io/spring-boot/4.2/reference/io/validation.html"
  - id: spring-boot-4-2-testing-spring-boot-applications
    type: official
    locator: "Auto-configured Spring MVC Tests; Mocking and Spying Beans"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html"
  - id: spring-boot-4-2-build-systems
    type: official
    locator: "Dependency Management; Starters"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html"
  - id: spring-boot-4-2-application-properties
    type: official
    locator: "Web Properties: spring.mvc.problemdetails.enabled; spring.mvc.apiversion.*"
    url: "https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html"
  - id: spring-boot-4-0-migration-guide
    type: official
    locator: "Module Dependencies; Test Code; Starters; Upgrading Jackson; Using MockMVC and @SpringBootTest; @MockBean and @SpyBean Removal; HttpMessageConverters Deprecation"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide"
  - id: spring-boot-4-2-release-notes
    type: official
    locator: "Deprecation of (Test)RestTemplate Support; Deprecations in Spring Boot 4.2.0"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes"
  - id: 1e6da264347e
    type: book
    locator: "Ch. 3 Web Development, PDF pp. 84-86, 88-93"
  - id: cb5f0f7eb327
    type: book
    locator: "Ch. 2 PDF pp. 56, 84-86; Ch. 5 PDF pp. 187-188"
  - id: ea537ad8d955
    type: book
    locator: "Ch. 10 PDF pp. 252, 259, 265"
  - id: 7989556559b4
    type: book
    locator: "Ch. 3 PDF pp. 112, 121-126"
  - id: research-packet-04-web-mvc-and-rest
    type: internal
    locator: "sources/excerpts/04-web-mvc-and-rest.md"
prerequisites:
  - 01.java-25-overview
  - 02.spring-7-1-boot-4-2-overview
  - 02.ioc-container-and-beans
related:
  - 02.auto-configuration-and-starters
  - 02.configuration-and-profiles
  - 02.spring-boot-testing-overview
  - 02.migration-spring-boot-3-to-4
tags:
  - spring-boot
  - spring-mvc
  - rest
  - problem-detail
---

# Spring MVC and REST Controllers

> **TL;DR** — Spring MVC is the Servlet-based web framework built around the
> `DispatcherServlet` front controller. For JSON APIs, annotate a class with
> `@RestController` (a composed `@Controller` and `@ResponseBody`), map class-level
> paths with `@RequestMapping`, and map methods with `@GetMapping`, `@PostMapping`,
> and `@DeleteMapping`. Bind path and query values with `@PathVariable` and
> `@RequestParam`, and JSON bodies with `@RequestBody`, which converts through an
> `HttpMessageConverter` (Jackson 3 by default in Spring Framework 7.1). Validate
> request DTOs with `@Valid` and Jakarta Bean Validation. Return `ResponseEntity` when
> status, headers, and body need full control, and return RFC 9457 `ProblemDetail`
> objects from `@RestControllerAdvice` for consistent errors. In Spring Boot 4.2.1,
> use `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, and
> `spring-boot-starter-webmvc-test`; `spring.mvc.problemdetails.enabled` defaults to
> `false`, and `@WebMvcTest` + `@MockitoBean` test the web slice without a running
> server.

## 1. Why it matters / mental model

Spring Web MVC is the original web framework built on the Servlet API and has been
part of the Spring Framework from the beginning; its formal name comes from the
`spring-webmvc` module, and it is commonly called Spring MVC. Spring WebFlux is the
parallel reactive-stack framework introduced in Spring Framework 5.0
([Spring Web MVC](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc.html)).
Most Java backend teams still build blocking REST services with Spring MVC because it
fits the Servlet container, JDBC/JPA, and the mainstream Spring Boot web starters;
this chapter focuses on that server-side MVC and REST controller path.

Spring MVC uses the **front controller pattern**: a central `DispatcherServlet`
provides the shared request-processing algorithm while configurable delegate
components do the actual work. The `DispatcherServlet` uses Spring configuration to
discover delegates for request mapping, view resolution, exception handling, and more
([DispatcherServlet](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-servlet.html)).
Cloud Native Spring in Action describes the same flow: the `DispatcherServlet` is the
central entry point and delegates request processing to a controller identified by
`HandlerMapping` for the endpoint (Book: Cloud Native Spring in Action, 2023, Ch. 3
PDF p. 112).

The request path in a REST application looks like this:

1. The Servlet container accepts the HTTP request and hands it to the
   `DispatcherServlet`.
2. A handler mapping selects a controller method from its URL, HTTP method, parameters,
   headers, media types, and optional API version mapping
   ([Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)).
3. The handler adapter resolves method arguments: `@PathVariable` and `@RequestParam`
   values, headers, and the `@RequestBody` converted from JSON by an
   `HttpMessageConverter`
   ([Method Arguments](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html);
   [HTTP Message Conversion](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/message-converters.html)).
4. Bean Validation runs if the argument is annotated with `@Valid` or `@Validated`;
   failures raise an exception that an exception resolver or controller advice turns
   into a 4xx response
   ([@RequestBody](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/requestbody.html)).
5. The return value handler writes the response. A plain object with `@ResponseBody`
   is converted by `HttpMessageConverter`; `ResponseEntity` carries status, headers,
   and body; `ProblemDetail` renders an RFC 9457 error response
   ([Return Values](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/return-types.html)).
6. If a handler throws, local `@ExceptionHandler` methods and then global
   `@ControllerAdvice`/`@RestControllerAdvice` exception handlers can render the error
   ([Controller Advice](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-advice.html)).

The mental model is **thin controller, thick service**: the controller translates HTTP
to method calls and back. It binds and validates the request, delegates business logic
to a service, and chooses the HTTP response. It does not hold domain rules, talk to a
database directly, or leak internal exception messages.

## 2. How it works (deep dive)

### 2.1 Declaring controllers and mapping requests

You define controllers as Spring beans; the `@Controller` stereotype enables
auto-detection like `@Component`. `@RestController` is a composed annotation
meta-annotated with `@Controller` and `@ResponseBody`, so every method inherits
`@ResponseBody` and writes directly to the response body instead of resolving an HTML
view ([Declaration](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann.html)).
Pro Spring Boot 4 makes the same point: `@RestController` combines `@Controller` and
`@ResponseBody` and tells Spring that methods return data directly
(Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 3 PDF p. 84; Book: Spring Start Here,
2021, Ch. 10 PDF p. 252). With interface-based AOP proxies, Spring MVC no longer
detects a controller only from a type-level `@RequestMapping` on the interface; enable
class-based proxying or add `@Controller` to the interface
([Declaration](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann.html)).

Use `@RequestMapping` at class level for a shared prefix and method-level shortcuts
for a concrete HTTP method. The shortcuts are `@GetMapping`, `@PostMapping`,
`@PutMapping`, `@DeleteMapping`, and `@PatchMapping`; plain `@RequestMapping` matches
all HTTP methods by default, so class-level `@RequestMapping` plus method-level
shortcuts is the usual REST shape
([Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)).
Two rules are easy to miss:

- Do not put multiple `@RequestMapping` annotations on the same element. Spring logs a
  warning and uses only the first mapping
  ([Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)).
- `consumes` and `produces` restrict request and response media types. At class level
  they declare a shared value, but a method-level `consumes` or `produces` **overrides**
  rather than extends the class-level declaration; `consumes` also supports negation
  such as `!text/plain`
  ([Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)).

For GET mappings, HTTP `HEAD` is supported transparently, and HTTP `OPTIONS` is
handled by default by setting the `Allow` response header from the matching mappings
([Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)).
`@HttpExchange` is an alternative for declaring a single concrete client/server
endpoint with a fixed method, path, and content types; `@RequestMapping` remains the
general server-side server mapping tool because it can map patterns and multiple
methods
([Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)).

### 2.2 Binding method arguments

A controller method declares only the arguments it needs; Spring resolves them from
the request. The most common REST arguments are:

| Argument annotation | Reads from | Typical REST use |
|---|---|---|
| `@PathVariable` | URI template variable | `/api/books/{id}` → `id` |
| `@RequestParam` | Servlet request parameter, including multipart files | Query filters such as `?author=Martin` or form data |
| `@RequestHeader` | Request header, converted to the declared type | API version, trace, or `Accept-Language` headers |
| `@RequestBody` | HTTP request body, converted by `HttpMessageConverter` | JSON create/update payload |
| `@ModelAttribute` | Query parameters and form fields bound to an object | HTML form or non-JSON query object |
| `Errors`, `BindingResult` | Binding and validation errors | Local handling immediately after the validated argument |

These argument rules come from the method-argument reference
([Method Arguments](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html)).
`@RequestBody` reads and deserializes the body through an `HttpMessageConverter`.
Form data should be read with `@RequestParam`, not `@RequestBody`, because in the
Servlet API request-parameter access causes the body to be parsed and it cannot be
read again
([@RequestBody](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/requestbody.html)).
`@PathVariable` binds a URI template variable; Pro Spring Boot 4 describes the
handler adapter extracting the variable and binding it to the parameter
(Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 3 PDF p. 85). Cloud Native Spring in
Action similarly shows `@RequestBody` binding a method parameter to the web request
body and `@PathVariable` binding a URI variable
(Book: Cloud Native Spring in Action, 2023, Ch. 3 PDF p. 122).

If you want to inspect validation errors inside the handler instead of raising an
exception, declare `Errors` or `BindingResult` **immediately after** the validated
`@RequestBody`, `@RequestPart`, or `@ModelAttribute` argument
([Method Arguments](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html)).
Pro Spring Boot 4 notes that `@RequestBody` uses an `HttpMessageConverter`, Jackson 3
by default, for deserialization (Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 3 PDF
p. 85).

### 2.3 Message conversion, JSON, and content negotiation

`spring-web` contains the `HttpMessageConverter` interface for reading and writing HTTP
request and response bodies through `InputStream` and `OutputStream`. Converters are
used on both client and server; Spring MVC registers defaults with
`RequestMappingHandlerAdapter`
([HTTP Message Conversion](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/message-converters.html)).
For JSON, `JacksonJsonHttpMessageConverter` reads and writes with Jackson's
`JsonMapper`, supports `application/json` by default, and requires the
`tools.jackson.core:jackson-databind` dependency
([HTTP Message Conversion](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/message-converters.html)).
That `tools.jackson` package is the Jackson 3 namespace; Jackson 3 is the default in
Spring Framework 7.0, while Jackson 2 support is deprecated (Jackson 2.x was the old
default in the Boot 3 era)
([Spring Framework 7.0 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes)).

Content selection is two-sided. The client's `Content-Type` describes the request body
and drives `consumes` matching and request-body converter selection. The client's
`Accept` header describes acceptable response media types and drives `produces`
matching and response converter selection. Cloud Native Spring in Action explains that
Spring MVC relies on `HttpMessageConverter` to convert a returned object into a
representation the client supports, and that the client communicates supported content
types with `Accept` (Book: Cloud Native Spring in Action, 2023, Ch. 3 PDF p. 123).
When no converter or mapping matches, the request fails with 415 (unsupported request
media type) or 406 (not acceptable response media type). In Spring Framework 7.1, MIME
parsing is stricter: duplicate parameters, parameters without values, and other
`MimeType`/`MediaType` parsing changes are rejected, and on the server an invalid
`Accept` header leads to HTTP 406
([Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).

### 2.4 Return values and HTTP status choices

A controller method can return several shapes, each with a distinct behavior
([Return Values](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/return-types.html)):

- A plain object under `@RestController`/`@ResponseBody` is converted by an
  `HttpMessageConverter` and written with status 200 by default.
- `ResponseEntity<B>` (or `HttpEntity<B>`) specifies the full response: status,
  headers, and body, all converted by `HttpMessageConverter`. This is the right tool
  when status or headers are dynamic.
- `ProblemDetail` or an `ErrorResponse` renders an RFC 9457 problem response.
- `void` with `@ResponseStatus` or a `ServletResponse`/`OutputStream` argument means
  the method handled the response itself; for REST, a `void` method without those can
  mean no response body.

`ResponseEntity` is consistently described across the books as full response control.
Pro Spring Boot 4 says `ResponseEntity<T>` gives full control over status code,
headers, and body (Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 3 PDF p. 90), and
Spring Start Here says `ResponseEntity` lets you specify the response body, status,
and headers (Book: Spring Start Here, 2021, Ch. 10 PDF p. 259). Cloud Native Spring in
Action shows `@ResponseStatus(HttpStatus.CREATED)` for 201 and
`@ResponseStatus(HttpStatus.NO_CONTENT)` for 204 on delete
(Book: Cloud Native Spring in Action, 2023, Ch. 3 PDF p. 122). Use whichever is
clearer: annotations for fixed statuses, `ResponseEntity` when status, location, or
headers depend on runtime values.

Typical REST choices:

| Operation | Status | Response detail |
|---|---|---|
| `GET` collection or item | 200 | JSON body, or 404 if the item is missing |
| `POST` create | 201 | `Location` header pointing to the new resource and optionally the created body |
| `DELETE` | 204 | Empty body; 404 when the resource does not exist |
| Invalid request body | 400 | RFC 9457 problem detail with validation errors |
| Wrong `Content-Type` | 415 | Unsupported media type |
| Wrong `Accept` | 406 | Not acceptable |
| Missing resource / domain rule | 404 / 409 / 422 | RFC 9457 problem detail from advice |

### 2.5 Validation at the boundary

Spring MVC has built-in Bean Validation support for `@RequestMapping` methods, and
Spring Boot automatically enables method validation when a JSR-303 implementation such
as Hibernate Validator is on the classpath, typically via
`spring-boot-starter-validation`
([Validation (Spring MVC)](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html);
[Spring Boot 4.2: Validation](https://docs.spring.io/spring-boot/4.2/reference/io/validation.html)).
Two validation paths exist, and they raise different exceptions:

1. **Argument-level Bean Validation.** Annotate an `@ModelAttribute`, `@RequestBody`,
   or `@RequestPart` parameter with `jakarta.validation.Valid` or Spring's
   `@Validated`, and put constraints on the DTO fields. By default, a failure raises
   `MethodArgumentNotValidException`, which becomes a 400 response unless you handle
   it locally with an `Errors` or `BindingResult` argument immediately after the
   validated parameter
   ([@RequestBody](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/requestbody.html)).
2. **Method-level Bean Validation.** When `@Constraint` annotations such as `@Min` or
   `@NotBlank` are declared directly on method parameters or on the method return
   value, method validation applies and raises
   `HandlerMethodValidationException`
   ([Validation (Spring MVC)](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html)).

The reference explicitly says applications should handle **both**
`MethodArgumentNotValidException` and `HandlerMethodValidationException`, because
either may be raised depending on the method signature
([Validation (Spring MVC)](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html)).
Also note two subtleties from the same reference:

- `@Valid` is not a constraint annotation; it triggers nested constraints on an
  object. By itself it does not lead to method validation
  ([Validation (Spring MVC)](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html)).
- A class-level `@Validated` on a controller applies method validation through an AOP
  proxy. To use Spring MVC's built-in method validation support added in Spring
  Framework 6.1, remove the class-level `@Validated` annotation
  ([Validation (Spring MVC)](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html)).

Boot's validation reference adds that inline constraint annotations on target methods
require `@Validated` at the type level for method validation to search those methods,
and that the application's `MessageSource` resolves `{parameters}` in constraint
messages ([Spring Boot 4.2: Validation](https://docs.spring.io/spring-boot/4.2/reference/io/validation.html)).
Keep those two mechanisms in mind: MVC controller arguments use the MVC validation
integration, while ordinary Spring beans with `@Validated` use method validation
proxies.

### 2.6 Error handling: controller advice and RFC 9457 ProblemDetail

`@ExceptionHandler`, `@InitBinder`, and `@ModelAttribute` methods declared in a
controller apply only to that controller class or hierarchy. Declared in an
`@ControllerAdvice` or `@RestControllerAdvice`, they apply to any controller.
`@RestControllerAdvice` combines `@ControllerAdvice` with `@ResponseBody`, so its
exception handlers render to the response body
([Controller Advice](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-advice.html)).
Ordering matters: global `@ExceptionHandler` methods are applied **after** local ones,
while global `@ModelAttribute` and `@InitBinder` methods are applied **before** local
ones ([Controller Advice](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-advice.html)).
The reference also warns that advice selectors are evaluated at runtime and may affect
performance if used extensively
([Controller Advice](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-advice.html)).
Spring Start Here describes the same pattern: `@RestControllerAdvice` marks a class as
controller advice and `@ExceptionHandler` selects the exceptions a method handles
(Book: Spring Start Here, 2021, Ch. 10 PDF p. 265).

RFC 9457 ("Problem Details for HTTP APIs") is the standard error body shape in Spring
Framework 7.1. The framework provides three building blocks
([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)):

- `ProblemDetail` — a container for the standard fields (`type`, `title`, `status`,
  `detail`, `instance`) plus arbitrary non-standard properties.
- `ErrorResponse` — a contract exposing HTTP status, headers, and an RFC 9457 body;
  all Spring MVC exceptions implement it.
- `ResponseEntityExceptionHandler` — a convenient base class for a
  `@ControllerAdvice` that handles Spring MVC exceptions and `ErrorResponseException`.

You can return `ProblemDetail` or `ErrorResponse` from any `@ExceptionHandler` or
`@RequestMapping` method, and the `status` property determines the HTTP status. Jackson
JSON and XML codecs use `application/problem+json` and `application/problem+xml` as
producible media types for `ProblemDetail` so content negotiation favors them
([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)).
Pro Spring Boot 4 covers `ProblemDetail` in its REST advice example but calls the
standard "RFC 7807"; RFC 9457 is the current specification name used by Spring
Framework 7.1 (Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 3 PDF pp. 91-93;
[Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)).

Two 7.1 details matter in production:

- **`instance` is no longer set automatically.** As of 7.1, `ProblemDetail.instance` is
  no longer set to the request path; the spec expects it to identify the specific
  problem occurrence and, if dereferenceable, describe the problem. Set it directly or
  through an `ErrorResponse` interceptor/configuration if you need it
  ([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html);
  [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).
  The 7.1.1 `ProblemDetail` Javadoc still says the field is initialized to the request
  path when returned from an `@ExceptionHandler` method, which conflicts with the
  7.1 reference and release notes; follow the reference/release notes and set
  `instance` explicitly if clients depend on it
  ([ProblemDetail Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/http/ProblemDetail.html)).
- **Spring Boot's property is opt-in and off by default.** In Boot 4.2,
  `spring.mvc.problemdetails.enabled` defaults to `false`. Setting it to `true`
  auto-configures a `ResponseEntityExceptionHandler` that handles built-in MVC
  exceptions with ProblemDetail bodies
  ([Spring Boot 4.2: Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html);
  [Spring Boot 4.2: Servlet Web Applications](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html)).
  If you want to take over one built-in exception, the reference recommends creating
  another `@ControllerAdvice` and ordering it ahead of the Boot-configured handler,
  whose order is 0
  ([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)).

Do not confuse Boot's property with Spring Framework 7.1's separate opt-in
`ProblemDetailsConfigurer.renderUnhandledExceptions(true)` in `WebMvcConfigurer`. That
Framework option renders even unhandled exceptions as RFC 9457 responses: it preserves
status/detail for `ErrorResponse`, `ResponseStatusException`, and `@ResponseStatus`,
uses `ResponseEntityExceptionHandler` semantics for framework exceptions, and maps any
other exception to a generic 500 response without ever exposing the exception message;
type, title, and detail can be customized through `MessageSource`
([Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).

### 2.7 API versioning in Spring Framework 7.1 and Boot 4.2

Spring Framework 7.0 introduced first-class API versioning for Spring MVC and WebFlux,
including request mapping, functional endpoints, clients, and tests
([Spring Framework 7.0 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes)).
In Spring Framework 7.1, `@RequestMapping` has a `version` attribute with three shapes
([Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)):

- Fixed version, for example `"1.2"` — matches only that version.
- Baseline version, for example `"1.2+"` — matches that version and supported versions
  above it.
- No value — matches any version, but has the lowest priority and is superseded by any
  more specific versioned mapping.

The central `ApiVersionStrategy` resolves versions from the request using an
`ApiVersionResolver`, parses raw values with an `ApiVersionParser`, validates request
versions, and sends deprecation hints
([API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html)).
MVC config provides built-in resolvers for a header, query parameter, media type
parameter, or URL path segment, and you can supply a custom `ApiVersionResolver`.
The default `SemanticApiVersionParser` parses `major`, `minor`, and `patch` integers
and defaults missing minor/patch to 0. If a requested version is not supported,
`InvalidApiVersionException` produces a 400 response; by default a version is required
and `MissingApiVersionException` produces a 400 response if it is absent, though
versioning can be made optional or given a default version
([API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html)).
`StandardApiVersionDeprecationHandler` can send `Deprecation`, `Sunset`, and `Link`
headers as defined in RFC 9745 and RFC 8594
([API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html)).

Spring Boot exposes these settings through properties such as
`spring.mvc.apiversion.default`, `.detect-supported`, `.required`, `.supported`,
`.use.header`, `.use.media-type-parameter.*`, `.use.path-segment`, and
`.use.query-parameter`; Boot also injects `ApiVersionDeprecationHandler` beans into the
auto-configured MVC configuration
([Spring Boot 4.2: Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html);
[Spring Boot 4.2: Servlet Web Applications](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html)).
Learning Spring Boot 4 walks through four common versioning strategies — URI path,
request header, query parameter, and media type parameter — and shows Boot properties
such as `spring.mvc.apiversion.use.path-segment=1`,
`spring.mvc.apiversion.use.query-parameter=version`, and
`spring.mvc.apiversion.use.media-type-parameter[application/json]=version`
(Book: Learning Spring Boot 4, 4th ed., 2026, Ch. 2 PDF pp. 84-86). Keep version
validation and mapping failures distinct: an unsupported or missing request version
raises `InvalidApiVersionException` or `MissingApiVersionException` during validation,
while a request version that cannot match a versioned mapping raises
`NotAcceptableApiVersionException`; all three result in a 400 response
([API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html);
[Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)).
Client-side support exists in `RestClient`, `WebClient`, HTTP Service clients,
`MockMvc`, and `WebTestClient`
([API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html)).

## 3. Modern usage (Java 25 / Spring Framework 7.1.1 / Spring Boot 4.2.1)

The verified module uses the Boot 4.2.1 BOM, the focused Boot 4 web starters, Java 25
toolchain, and only `spring-boot-starter-webmvc-test` for tests (the test starter brings
`spring-boot-starter-test` transitively)
([Spring Boot 4.2: Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html);
[Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)):

```kotlin
// code/java-web-mvc-and-rest/build.gradle.kts (excerpt)
dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
```

Enable Boot's built-in ProblemDetail handling in `application.properties`:

```properties
# code/java-web-mvc-and-rest/src/main/resources/application.properties
spring.mvc.problemdetails.enabled=true
```

The controller keeps HTTP concerns in the web layer and delegates to
`BookService`:

```java
// code/java-web-mvc-and-rest/src/main/java/bible/webmvc/BookController.java
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<Book> list(@RequestParam(required = false) String author) {
        return bookService.findAll(author);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Book get(@PathVariable String id) {
        return findBook(id);
    }

    @GetMapping(value = "/{id}/citation", produces = MediaType.TEXT_PLAIN_VALUE)
    public String citation(@PathVariable String id) {
        Book book = findBook(id);
        return book.author() + ". " + book.title() + " (" + book.year() + ").";
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Book> create(@Valid @RequestBody CreateBookRequest request) {
        Book created = bookService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (!bookService.deleteById(id)) {
            throw new BookNotFoundException(id);
        }
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    private Book findBook(String id) {
        return bookService.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }
}
```

The request DTO records Jakarta Bean Validation constraints; Jackson 3 binds the JSON
body to this record before validation runs:

```java
// code/java-web-mvc-and-rest/src/main/java/bible/webmvc/CreateBookRequest.java
public record CreateBookRequest(
        @NotBlank(message = "title must not be blank") String title,
        @NotBlank(message = "author must not be blank") String author,
        @Min(value = 1450, message = "year must be 1450 or later")
        @Max(value = 2100, message = "year must be 2100 or earlier") int year,
        @NotBlank(message = "isbn must not be blank")
        @Pattern(regexp = "^(?:\\d{9}[\\dX]|\\d{13})$",
                message = "isbn must be ISBN-10 or ISBN-13") String isbn) {
}
```

The advice renders business errors and validation failures as `ProblemDetail`. It is
ordered ahead of Boot's auto-configured `ResponseEntityExceptionHandler` (order 0) so
its validation handler wins for `MethodArgumentNotValidException`; other built-in
exceptions such as malformed JSON still fall through to Boot's handler because
`spring.mvc.problemdetails.enabled=true`
([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)):

```java
// code/java-web-mvc-and-rest/src/main/java/bible/webmvc/ApiExceptionHandler.java
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    @ExceptionHandler(BookNotFoundException.class)
    ProblemDetail handleBookNotFound(BookNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Book not found");
        problem.setType(URI.create("https://example.com/problems/book-not-found"));
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidationFailure(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "One or more request fields are invalid");
        problem.setTitle("Validation failed");
        problem.setType(URI.create("https://example.com/problems/validation-failed"));
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map((error) -> Map.of(
                        "field", error.getField(),
                        "message", error.getDefaultMessage()))
                .toList();
        problem.setProperty("errors", errors);
        return problem;
    }
}
```

The controller tests use the Boot 4 web slice. `@WebMvcTest` lives in the
`spring-boot-webmvc-test` module under
`org.springframework.boot.webmvc.test.autoconfigure`; it auto-configures Spring MVC
infrastructure and `MockMvc`, limits scanned beans to `@Controller`, `@ControllerAdvice`,
`@JacksonComponent`, and related web beans, and pairs with `@MockitoBean` to replace
the service collaborator
([Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html);
Book: Learning Spring Boot 4, 4th ed., 2026, Ch. 5 PDF pp. 187-188):

```java
// code/java-web-mvc-and-rest/src/test/java/bible/webmvc/BookControllerTest.java (excerpt)
@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Test
    void createReturns201WithLocationAndBody() throws Exception {
        when(bookService.create(any(CreateBookRequest.class))).thenReturn(EFFECTIVE_JAVA);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Effective Java",
                                  "author": "Joshua Bloch",
                                  "year": 2018,
                                  "isbn": "9780134685991"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION,
                        "http://localhost/api/books/book-1"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("book-1"))
                .andExpect(jsonPath("$.title").value("Effective Java"));
    }
}
```

`BookApiApplication`, `Book`, `BookService`, `InMemoryBookService`,
`BookNotFoundException`, and the complete test class live next to these files under
`code/java-web-mvc-and-rest/src/`.

## 4. What changed, deprecated, or removed

The chapter targets Java 25, Spring Framework 7.1.1 (managed by Boot 4.2.1), and
Spring Boot 4.2.1. The table covers MVC/REST changes that affect code, tests, and
migrations in this line.

| Feature / behavior | Status | Since | Replacement / notes |
|---|---|---|---|
| `spring-boot-starter-webmvc` and `spring-boot-starter-webmvc-test` | **New** | Boot 4.0 | Use the focused MVC starter and its test companion; the MVC test module is `spring-boot-webmvc-test` with package `org.springframework.boot.webmvc.test.autoconfigure` ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide); [Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html); [Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html)). |
| `spring-boot-starter-web` | **Deprecated** | Boot 4.0 | Use `spring-boot-starter-webmvc` for Servlet MVC; WebFlux remains a separate starter ([Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html); [Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)). |
| `spring-boot-starter-validation` and `spring-boot-starter-validation-test` | **New / focused** | Boot 4.0 | Validation has its own starter and test starter; test starters bring `spring-boot-starter-test` transitively ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)). |
| `@MockBean` / `@SpyBean` | **Removed** | Boot 4.0 | Use Spring Framework's `@MockitoBean` / `@MockitoSpyBean` ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide); [Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)). |
| `@SpringBootTest` MockMvc support | **Removed** | Boot 4.0 | `@SpringBootTest` no longer provides MockMvc; add `@AutoConfigureMockMvc` ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)). |
| Jackson 3 as preferred JSON library | **New default** | Framework 7.0 / Boot 4.0 | Package changes from `com.fasterxml.jackson` to `tools.jackson`; `jackson-annotations` stays in `com.fasterxml.jackson.annotation`. `@JsonComponent` → `@JacksonComponent`, `@JsonMixin` → `@JacksonMixin`, `Jackson2ObjectMapperBuilderCustomizer` → `JsonMapperBuilderCustomizer`; JSON properties move under `spring.jackson.json.read/write`; define `JsonMapper`/`XmlMapper` beans to replace auto-configured ones ([Framework 7.0 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes); [Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)). |
| Jackson 2 support | **Deprecated** | Framework 7.0 | Default support is Jackson 3 with fallback to Jackson 2; Jackson 2 is deprecated ([Framework 7.0 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes)). |
| Legacy path-mapping options (`suffixPatternMatch`, `trailingSlashMatch`, `favorPathExtension`, etc.) | **Removed** | Framework 7.0 | Use `PathPattern`; `AntPathMatcher` for HTTP request mappings is deprecated ([Framework 7.0 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes)). |
| `@RequestMapping(version = ...)` and API versioning across MVC, WebFlux, clients, tests | **New** | Framework 7.0 | Configure resolvers/strategy and Boot `spring.mvc.apiversion.*` properties; unsupported/missing versions raise 400 exceptions ([Framework 7.0 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes); [API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html)). |
| `<mvc:*` XML configuration namespace | **Deprecated** | Framework 7.0 | Use Java configuration ([Framework 7.0 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes)). |
| `HandlerMappingIntrospector` | **Removed** | Framework 7.1 | Remove references; no replacement is listed in the release notes ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)). |
| JAXB server message converter auto-detection | **Removed** | Framework 7.1 | Server applications no longer auto-detect JAXB converters; clients still detect JAXB because CPU overhead is less important there ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)). |
| Auto-populated `ProblemDetail.instance` | **Changed** | Framework 7.1 | `instance` is no longer set automatically; set it directly or with an `ErrorResponse` interceptor/config ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes); [Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)). |
| Unhandled exception rendering as ProblemDetail | **New opt-in** | Framework 7.1 | `ProblemDetailsConfigurer.renderUnhandledExceptions(true)` in `WebMvcConfigurer`; generic 500 without exposing exception messages; separate from Boot's `spring.mvc.problemdetails.enabled` ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)). |
| MIME type parsing | **Stricter** | Framework 7.1 | Duplicate/valueless parameters and similar invalid forms are rejected; invalid `Accept` headers on the server produce 406 ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)). |
| Web data-binding nesting depth | **Changed** | Framework 7.1 / 7.1.1 | Default maximum nesting depth for web data binding is 5 as of 7.1.1 (it was 100 in 7.1.0); exceeding it results in 400 in MVC and WebFlux ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes); [Framework 7.1.1 Release Notes](https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1)). |
| HTTP `QUERY` | **New** | Framework 7.1 | RFC 10008 introduces an idempotent HTTP method with a request body ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)). |
| `RestTemplate` and Spring Boot's `RestTemplate`/`TestRestTemplate` support | **Deprecated** | Framework 7.1 / Boot 4.2 | Use `RestClient`, `RestTestClient`, and `RestClientCustomizer` equivalents; removal of `RestTemplate` is planned for Framework 8.0 ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes); [Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)). |
| `AllEncompassingFormHttpMessageConverter` | **Deprecated** | Framework 7.1 | Use the new `MultipartHttpMessageConverter` ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)). |
| `spring.mvc.pathmatch.matching-strategy` | **Deprecated** | Boot 4.2 | No replacement; path matching is no longer configurable in Boot 4.2 ([Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)). |
| `spring.mvc.problemdetails.enabled` | **Default `false`** | Boot 4.2 | Set to `true` to auto-configure a `ResponseEntityExceptionHandler` for built-in MVC exceptions ([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html); [Servlet Web Applications](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html)). |

## 5. Alternatives and trade-offs

- **Spring MVC vs Spring WebFlux.** Spring MVC is built on the Servlet API and uses
  the blocking request/response model; WebFlux is the reactive-stack framework
  introduced in Spring Framework 5.0
  ([Spring Web MVC](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc.html)).
  Choose MVC for the mainstream Servlet/JDBC/JPA stack and teams already fluent in it;
  choose WebFlux when you need non-blocking streaming, high fan-out concurrency, or a
  reactive client/server chain end to end. Both support annotated controllers, but
  MVC's `DispatcherServlet` and WebFlux's reactive runtime are distinct.
- **`@RestController` vs `@Controller`.** `@RestController` means every method writes
  the response body; `@Controller` without `@ResponseBody` resolves views
  ([Declaration](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann.html)).
  Use `@RestController` for JSON APIs and `@Controller` for server-rendered HTML or
  view templates. Do not put `@RestController` on a class that returns view names.
- **`@RequestBody` vs `@RequestParam`/`@ModelAttribute`.** `@RequestBody` runs an
  `HttpMessageConverter` over the request body, which fits JSON and XML APIs.
  `@RequestParam` and `@ModelAttribute` bind query/form parameters; form data should be
  read with `@RequestParam`, not `@RequestBody`, because Servlet request-parameter
  access consumes the body
  ([@RequestBody](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/requestbody.html)).
- **`ResponseEntity` vs annotations.** `ResponseEntity` gives full control of status,
  headers, and body for dynamic cases such as 201 + `Location`
  ([Return Values](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/return-types.html)).
  `@ResponseStatus` is shorter for a fixed status such as 201 or 204
  (Book: Cloud Native Spring in Action, 2023, Ch. 3 PDF p. 122). Mixing both styles
  arbitrarily makes tests inconsistent; pick one convention.
- **Custom `@RestControllerAdvice` vs Boot auto-configured ProblemDetail.** A custom
  advice controls error type/title/detail and custom fields, and is required for
  domain exceptions. Boot's `spring.mvc.problemdetails.enabled=true` covers built-in MVC
  exceptions (binding, media type, missing handler, validation) without boilerplate
  ([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html);
  [Servlet Web Applications](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html)).
  Use both: Boot handles framework exceptions, custom advice handles domain exceptions
  and overrides selected framework exceptions ahead of order 0.
- **`ResponseEntityExceptionHandler` subclass vs separate advice.** The reference
  recommends creating another `@ControllerAdvice` rather than extending
  `ResponseEntityExceptionHandler` when you want to take over a specific built-in
  exception from Boot's auto-configured handler; order your advice ahead of order 0
  ([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)).
- **Argument validation vs method validation.** `@Valid @RequestBody` validates a DTO
  object and raises `MethodArgumentNotValidException`; direct `@Constraint` annotations
  on handler method parameters trigger method validation and raise
  `HandlerMethodValidationException`. Both are legitimate, but handle both in your
  error translation layer
  ([Validation (Spring MVC)](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html)).
- **API versioning strategies.** Path segments are visible and easy to route/cache;
  headers keep URLs clean; query parameters are simple to test; media type parameters
  are REST-friendly but harder for casual clients. Spring Framework 7.1 supports all
  four as built-in resolvers for `ApiVersionStrategy`
  ([API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html)).
  Pick one primary strategy and document deprecation via `Deprecation`/`Sunset`/`Link`
  headers rather than inventing ad-hoc headers.
- **`@WebMvcTest` slice vs standalone MockMvc vs full context.** `@WebMvcTest` loads
  the MVC infrastructure, controller advice, Jackson components, and a mocked service,
  which tests routing, validation, serialization, and error mapping quickly
  ([Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
  Standalone MockMvc (no Spring Boot context) is even faster for a pure controller
  unit test but skips Boot auto-configuration such as
  `spring.mvc.problemdetails.enabled`. Full `@SpringBootTest` + `@AutoConfigureMockMvc`
  is for integration paths that need real beans; remember Boot 4 no longer provides
  MockMvc automatically in `@SpringBootTest`
  ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
- **`RestClient` vs `RestTemplate`.** `RestTemplate` is formally deprecated as of
  Framework 7.1, with removal planned for Framework 8.0, and Boot 4.2 deprecates its
  `RestTemplate`/`TestRestTemplate` support in favor of `RestClient`/`RestTestClient`
  ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes);
  [Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)).
  This chapter only covers the server side; client chapters should use `RestClient` and
  `RestTestClient` for new code.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Build a JSON REST API | `@RestController` + `@RequestMapping` + method shortcuts | Putting `@ResponseBody` on every method; `@RestController` already implies it ([Declaration](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann.html)). |
| Serve HTML/templates from the same app | `@Controller` returning view names | `@RestController` on view controllers ([Declaration](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann.html)). |
| Share a URL prefix across endpoints | Class-level `@RequestMapping("/api/books")` | Multiple `@RequestMapping` on the same element; only the first is used with a warning ([Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)). |
| Read a JSON request body | `@Valid @RequestBody CreateBookRequest` | Using `@RequestBody` for form data; use `@RequestParam`/`@ModelAttribute` ([@RequestBody](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/requestbody.html)). |
| Return 201 with a new resource URL | `ResponseEntity.created(location).body(created)` | Hard-coding a relative `Location` when the framework can build an absolute URI ([Return Values](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/return-types.html)). |
| Delete with an empty body | `ResponseEntity.noContent().build()` or 204 status | Returning a JSON body with 204 ([Return Values](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/return-types.html)). |
| Handle domain "not found" | Custom exception + `@RestControllerAdvice` returning `ProblemDetail` | Returning `null` with 200 ([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)). |
| Built-in MVC exceptions should be RFC 9457 | `spring.mvc.problemdetails.enabled=true` (Boot 4.2 default is `false`) | Assuming Boot enables ProblemDetail without the property ([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)). |
| Override one built-in exception response | Separate `@ControllerAdvice` ordered ahead of order 0 | Extending Boot's auto-configured `ResponseEntityExceptionHandler` and expecting to override it ([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)). |
| Even unhandled exceptions should be RFC 9457 | Framework 7.1 `ProblemDetailsConfigurer.renderUnhandledExceptions(true)` (opt-in) | Expecting Boot's property to render arbitrary unhandled exceptions without fallback handling ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)). |
| Validation on controller parameters | DTO constraints + `@Valid @RequestBody`; handle `MethodArgumentNotValidException` and `HandlerMethodValidationException` | Handling only one exception type ([Validation (Spring MVC)](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html)). |
| Inspect binding errors in the handler | `Errors`/`BindingResult` immediately after the validated parameter | Declaring it later in the signature ([Method Arguments](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html)). |
| Expose a versioned API | `@RequestMapping(version = ...)` + one resolver strategy and `spring.mvc.apiversion.*` | Ad-hoc version headers without configuring the strategy ([API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html)). |
| Test controllers | `@WebMvcTest(Controller.class)` + `MockMvc` + `@MockitoBean` | Full `@SpringBootTest` for every controller test; it no longer auto-provides MockMvc in Boot 4 ([Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html); [Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)). |
| Call another HTTP service | `RestClient` + `RestTestClient` in tests | New code using deprecated `RestTemplate`/`TestRestTemplate` ([Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)). |

## 7. Production checklist

- [ ] Use focused Boot 4 starters: `spring-boot-starter-webmvc` (not deprecated
      `spring-boot-starter-web`), `spring-boot-starter-validation` when using Bean
      Validation, and `spring-boot-starter-webmvc-test` for MVC tests
      ([Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html);
      [Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
- [ ] Do not add `@EnableWebMvc` next to Boot's MVC auto-configuration; the two cannot
      be used together
      ([Servlet Web Applications](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html)).
- [ ] Keep controllers thin: bind/validate HTTP input, call a service, choose status and
      representation; no persistence or domain logic in controller methods.
- [ ] Use DTO records with Jakarta Bean Validation constraints and `@Valid @RequestBody`
      for JSON payloads; use `@RequestParam`/`@ModelAttribute` for form/query input
      ([@RequestBody](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/requestbody.html)).
- [ ] Handle both `MethodArgumentNotValidException` and
      `HandlerMethodValidationException` if handlers use direct parameter constraints
      ([Validation (Spring MVC)](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html)).
- [ ] Do not put `Errors` or `BindingResult` anywhere except immediately after the
      validated parameter
      ([Method Arguments](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html)).
- [ ] Decide explicitly whether Boot's ProblemDetail support is enabled; it defaults to
      `false` in Boot 4.2
      ([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)).
- [ ] Order custom `@RestControllerAdvice` ahead of Boot's `ResponseEntityExceptionHandler`
      (order 0) when overriding built-in exception responses, and keep advice selectors
      narrow because runtime selector evaluation can affect performance
      ([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html);
      [Controller Advice](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-advice.html)).
- [ ] Never leak stack traces or internal exception messages; use stable `type`,
      `title`, `detail`, and explicit custom fields in `ProblemDetail`. If using 7.1
      unhandled-exception rendering, remember it maps unknown exceptions to a generic 500
      and never exposes the message
      ([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html);
      [Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).
- [ ] Set `ProblemDetail.instance` explicitly or via an `ErrorResponse` interceptor if
      clients rely on it; Framework 7.1 no longer fills it automatically
      ([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)).
- [ ] Test positive and negative media negotiation: wrong `Content-Type` → 415,
      unacceptable `Accept` → 406, including 7.1's stricter MIME parsing
      ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).
- [ ] If API versioning is enabled, choose one resolver strategy, set supported/default
      versions, require versions deliberately, and test missing/unsupported versions
      (400) plus deprecation headers
      ([API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html)).
- [ ] Use Jackson 3 packages (`tools.jackson`) for `JsonMapper` and related types, keep
      `com.fasterxml.jackson.annotation` for annotations, and update renamed Boot
      Jackson annotations/customizers during migration
      ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
- [ ] Test controllers with `@WebMvcTest` + `MockMvc` + `@MockitoBean`; cover 201
      `Location`, 204, 400 validation, 404/409 domain errors, 406, and 415
      ([Testing](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html)).
- [ ] Replace `RestTemplate`, `TestRestTemplate`, `@MockBean`, and `@SpyBean` usage in
      new code/tests with `RestClient`, `RestTestClient`, `@MockitoBean`, and
      `@MockitoSpyBean`
      ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes);
      [Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes);
      [Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).

## 8. Pitfalls

1. **Using `@Controller` for a JSON API.** Without `@ResponseBody`, a returned object or
   string is treated as a view name, not serialized JSON. Use `@RestController`, which
   composes `@Controller` and `@ResponseBody`
   ([Declaration](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann.html)).
2. **Reading form data with `@RequestBody`.** Servlet request-parameter access parses
   the body and the body cannot be read again, so form data is unreliable with
   `@RequestBody`; use `@RequestParam`
   ([@RequestBody](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/requestbody.html)).
3. **Putting `Errors`/`BindingResult` in the wrong place.** It must be declared
   immediately after the validated `@RequestBody`, `@RequestPart`, or `@ModelAttribute`
   argument to receive that argument's errors
   ([Method Arguments](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html)).
4. **Handling only `MethodArgumentNotValidException`.** If any handler method uses a
   `@Constraint` annotation directly on a parameter or return value, method validation
   raises `HandlerMethodValidationException` instead. Handle both
   ([Validation (Spring MVC)](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html)).
5. **Expecting class-level `@Validated` to behave like MVC built-in method validation.**
   Class-level `@Validated` applies method validation through an AOP proxy; remove it
   from controllers when you want Spring MVC's built-in method validation support
   ([Validation (Spring MVC)](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html)).
6. **Forgetting `spring.mvc.problemdetails.enabled=true`.** Boot 4.2 defaults it to
   `false`; without it, built-in MVC exceptions do not automatically become
   `application/problem+json` ProblemDetail responses
   ([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html);
   [Servlet Web Applications](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html)).
7. **Advice ordering surprises.** Global exception handlers run after local
   controller handlers, and Boot's auto-configured `ResponseEntityExceptionHandler` has
   order 0. A custom advice without explicit order will not override its handlers; order
   your advice ahead of 0
   ([Controller Advice](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-advice.html);
   [Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html)).
8. **Expecting `ProblemDetail.instance` to contain the request path in 7.1.** The 7.1
   reference and release notes say it is no longer set automatically; set it directly
   or through an `ErrorResponse` interceptor. The 7.1.1 Javadoc still describes the old
   automatic path initialization, so do not rely on that conflicting note
   ([Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html);
   [Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes);
   [ProblemDetail Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/http/ProblemDetail.html)).
9. **Multiple `@RequestMapping` annotations on the same element.** Only the first mapping
   is used and a warning is logged; compose an annotation or use one mapping per element
   ([Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)).
10. **Assuming method-level `consumes`/`produces` extends a class-level declaration.** It
    overrides the class-level declaration for both attributes
    ([Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html)).
11. **Leaking exception messages in custom advice.** A custom `ProblemDetail` handler
    chooses its `detail` string; do not pass raw exception messages from unexpected
    failures. Framework 7.1's opt-in unhandled-exception renderer deliberately maps
    unknown exceptions to a generic 500 and never exposes the message
    ([Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).
12. **Copying Jackson 2 or Boot 3 imports into Boot 4.** Jackson 3 uses `tools.jackson`
    for `JsonMapper` (annotations stay under `com.fasterxml.jackson.annotation`), and
    Boot 4 renames `@JsonComponent` to `@JacksonComponent`, moves JSON properties under
    `spring.jackson.json.*`, and requires a `JsonMapper`/`XmlMapper` bean rather than an
    `ObjectMapper` bean to replace the auto-configured mapper
    ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
13. **Using `@MockBean` or expecting `@SpringBootTest` to supply MockMvc.** `@MockBean`
    and `@SpyBean` are removed in Boot 4 (`@MockitoBean`/`@MockitoSpyBean` replace
    them), and `@SpringBootTest` no longer provides MockMvc unless you add
    `@AutoConfigureMockMvc`
    ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
14. **Trying to configure path matching with the old property.** Boot 4.2 deprecates
    `spring.mvc.pathmatch.matching-strategy` with no replacement because path matching
    is no longer configurable; legacy path-matching options were already removed in
    Framework 7.0
    ([Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes);
    [Framework 7.0 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes)).

## 9. Verified example

Path: `code/java-web-mvc-and-rest/`

Main files:

- `src/main/java/bible/webmvc/BookApiApplication.java` — `@SpringBootApplication`.
- `src/main/java/bible/webmvc/Book.java` — `record Book(id, title, author, year, isbn)`.
- `src/main/java/bible/webmvc/CreateBookRequest.java` — request DTO with Jakarta
  validation constraints (`@NotBlank`, `@Min`, `@Max`, `@Pattern`).
- `src/main/java/bible/webmvc/BookController.java` — `@RestController` with
  `@RequestMapping("/api/books")`, `@GetMapping`, `@PostMapping`, `@DeleteMapping`,
  `@PathVariable`, `@RequestParam`, `@RequestBody`, `@Valid`, `ResponseEntity`,
  `produces`, and `consumes`.
- `src/main/java/bible/webmvc/BookService.java` and
  `InMemoryBookService.java` — service boundary and a thread-safe in-memory demo
  implementation (not a production persistence layer).
- `src/main/java/bible/webmvc/BookNotFoundException.java` — domain error translated to
  a 404 ProblemDetail.
- `src/main/java/bible/webmvc/ApiExceptionHandler.java` — `@RestControllerAdvice` with
  `@Order(Ordered.HIGHEST_PRECEDENCE)` handling `BookNotFoundException` and
  `MethodArgumentNotValidException` with `ProblemDetail`.
- `src/main/resources/application.properties` — sets
  `spring.mvc.problemdetails.enabled=true`.
- `build.gradle.kts` — Boot 4.2.1 BOM, `spring-boot-starter-webmvc`,
  `spring-boot-starter-validation`, `spring-boot-starter-webmvc-test`; Java 25
  toolchain.

Tests (`BookControllerTest.java` with 12 tests, `InMemoryBookServiceTest.java` with 1
test; 13 total):

1. `listReturnsJsonArray` — GET `/api/books` returns a JSON array through Jackson.
2. `listBindsOptionalAuthorRequestParam` — query parameter `author` binds to
   `@RequestParam` and is passed to the service.
3. `getReturnsBookJson` — GET `/api/books/{id}` returns the book JSON.
4. `citationProducesPlainText` — GET `/api/books/{id}/citation` with
   `Accept: text/plain` returns text produced by the `produces` mapping.
5. `citationRejectsJsonOnlyAcceptHeaderWith406` — the same endpoint with
   `Accept: application/json` returns 406.
6. `getUnknownBookReturns404ProblemDetail` — missing book returns 404
   `application/problem+json` with `type`, `title`, `status`, `detail`, and no
   `instance` (verifying the 7.1 behavior).
7. `createReturns201WithLocationAndBody` — POST returns 201, an absolute `Location`
   header built with `ServletUriComponentsBuilder`, the created JSON body, and the bound
   `CreateBookRequest` passed to the service.
8. `createWithInvalidBodyReturns400ValidationProblemDetail` — blank title returns 400
   with the custom advice's `Validation failed` ProblemDetail, `errors[0].field` =
   `title`; service is never called.
9. `createWithMalformedJsonReturns400ProblemDetailFromBoot` — malformed JSON returns
   400 with Boot's auto-configured `Bad Request` ProblemDetail; service is never
   called.
10. `createWithUnsupportedMediaTypeReturns415` — POST with `text/plain` returns 415;
    service is never called.
11. `deleteReturns204NoContent` — DELETE returns 204 with an empty body.
12. `deleteUnknownBookReturns404ProblemDetail` — DELETE of an unknown id returns 404
    ProblemDetail.
13. `createsFindsFiltersAndDeletesBooks` — the in-memory service trims titles, assigns
    ids, filters authors case-insensitively, and deletes books.

Build (run on 2026-12-22 with the Java 25 toolchain and Gradle 9.9.4; test count checked
in the JUnit XML report):

```bash
cd code/java-web-mvc-and-rest
./gradlew clean build --console=plain    # BUILD SUCCESSFUL — 13 tests, 0 failures
```

## 10. Self-check

1. What is the role of `DispatcherServlet`, and which components does it delegate to?
2. What is the difference between `@Controller` and `@RestController`?
3. How do class-level `@RequestMapping` and method-level `@GetMapping`/`@PostMapping`
   combine, and what happens if you put two `@RequestMapping` annotations on one element?
4. What is the difference between `consumes` and `produces`, and how does class-level vs
   method-level declaration behave?
5. How do `@PathVariable`, `@RequestParam`, and `@RequestBody` bind request data, and
   why is `@RequestBody` unreliable for form data?
6. How does Spring choose an `HttpMessageConverter` for a JSON request/response in
   Boot 4.2 / Framework 7.1?
7. What exceptions are raised by argument-level validation versus method-level
   validation, and why should you handle both?
8. Why is `Errors`/`BindingResult` position in the method signature important?
9. How do local `@ExceptionHandler` methods, global `@RestControllerAdvice` handlers,
   and Boot's auto-configured `ResponseEntityExceptionHandler` interact in ordering?
10. What does `spring.mvc.problemdetails.enabled=true` enable, what is its default, and
    how does it differ from Framework 7.1's
    `ProblemDetailsConfigurer.renderUnhandledExceptions(true)`?
11. What changed about `ProblemDetail.instance` and MIME parsing in Spring Framework
    7.1?
12. How does API versioning work with `@RequestMapping(version = ...)` and Boot's
    `spring.mvc.apiversion.*` properties?
13. Which Boot 4 starter, test annotation, and mocking annotation replace
    `spring-boot-starter-web`, `@MockBean`, and `@SpringBootTest` MockMvc support?
14. What do the 13 verified tests prove about status codes, `Location`, content
    negotiation, validation, and ProblemDetail?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [Spring Framework 7.1: Spring Web MVC](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc.html) | official | Overview; section summary | 2026-12-22 |
| 2 | [Spring Framework 7.1: DispatcherServlet](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-servlet.html) | official | DispatcherServlet; Boot initialization | 2026-12-22 |
| 3 | [Spring Framework 7.1: Annotated Controllers — Declaration](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann.html) | official | `@Controller`; `@RestController`; AOP proxies | 2026-12-22 |
| 4 | [Spring Framework 7.1: Mapping Requests](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html) | official | `@RequestMapping`; shortcuts; `consumes`/`produces`; API version; HEAD/OPTIONS; `@HttpExchange` | 2026-12-22 |
| 5 | [Spring Framework 7.1: Handler Method Arguments](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html) | official | Method argument table; `Errors`/`BindingResult` position | 2026-12-22 |
| 6 | [Spring Framework 7.1: Handler Method Return Values](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/return-types.html) | official | `@ResponseBody`; `ResponseEntity`; `ProblemDetail`; `void` | 2026-12-22 |
| 7 | [Spring Framework 7.1: @RequestBody](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/requestbody.html) | official | Conversion; form data; `@Valid`/`@Validated`; exceptions | 2026-12-22 |
| 8 | [Spring Framework 7.1: HTTP Message Conversion](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/message-converters.html) | official | `HttpMessageConverter`; `JacksonJsonHttpMessageConverter` | 2026-12-22 |
| 9 | [Spring Framework 7.1: Controller Advice](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-advice.html) | official | Local vs global; `@RestControllerAdvice`; selector performance | 2026-12-22 |
| 10 | [Spring Framework 7.1: Validation](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html) | official | Argument vs method validation; exceptions; `@Validated` | 2026-12-22 |
| 11 | [Spring Framework 7.1: Error Responses](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html) | official | RFC 9457; `ProblemDetail`; `ResponseEntityExceptionHandler`; Boot order 0; `instance`; i18n | 2026-12-22 |
| 12 | [Spring Framework 7.1: API Versioning](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html) | official | `ApiVersionStrategy`; resolvers; validation; deprecation headers; client support | 2026-12-22 |
| 13 | [Spring Framework 7.0 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes) | official | Baselines; removed path options; Jackson 3; API versioning; `PathPattern`; XML deprecation | 2026-12-22 |
| 14 | [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes) | official | Removed/deprecated APIs; ProblemDetail changes; MIME parsing; binding depth; HTTP QUERY; `RestTemplate` | 2026-12-22 |
| 15 | [Spring Framework 7.1.1 Release Notes](https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1) | official | Data binding nesting depth; client error on excess depth | 2026-12-22 |
| 16 | [Spring Boot 4.2: Servlet Web Applications](https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html) | official | MVC auto-config; message converters; error handling; API versioning | 2026-12-22 |
| 17 | [Spring Boot 4.2: Validation](https://docs.spring.io/spring-boot/4.2/reference/io/validation.html) | official | Automatic method validation; `@Validated`; `MessageSource` | 2026-12-22 |
| 18 | [Spring Boot 4.2: Testing Spring Boot Applications](https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html) | official | `@WebMvcTest`; scanned beans; `MockMvc`; `@MockitoBean` | 2026-12-22 |
| 19 | [Spring Boot 4.2: Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html) | official | Starters for MVC, tests, validation | 2026-12-22 |
| 20 | [Spring Boot 4.2: Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html) | official | `spring.mvc.problemdetails.enabled` default; `spring.mvc.apiversion.*` | 2026-12-22 |
| 21 | [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide) | official | Starters/modules; test module packages; Jackson 3; `@MockitoBean`; `@SpringBootTest` MockMvc; `HttpMessageConverters` | 2026-12-22 |
| 22 | [Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes) | official | `RestTemplate`/`TestRestTemplate` deprecation; `spring.mvc.pathmatch.matching-strategy` | 2026-12-22 |
| 23 | [ProblemDetail Javadoc (7.1.1 API)](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/http/ProblemDetail.html) | official | `instance`; `setInstance`; `setProperty`; conflicting path-initialization note | 2026-12-22 |
| 24 | Pro Spring Boot 4, 4th Edition (2026) | book | Ch. 3 PDF pp. 84-86, 88-93 | 2026-12-22 |
| 25 | Learning Spring Boot 4, 4th Edition (2026) | book | Ch. 2 PDF pp. 56, 84-86; Ch. 5 PDF pp. 187-188 | 2026-12-22 |
| 26 | Spring Start Here (2021) | book | Ch. 10 PDF pp. 252, 259, 265 | 2026-12-22 |
| 27 | Cloud Native Spring in Action (2023) | book | Ch. 3 PDF pp. 112, 121-126 | 2026-12-22 |
| 28 | Research packet `sources/excerpts/04-web-mvc-and-rest.md` | internal | Full excerpts, locators, caveats | 2026-12-22 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: research packet authored; draft written; runnable Gradle module
  `code/java-web-mvc-and-rest/` built with 13 passing tests.
- 2026-12-22: independently verified against live official sources and local book
  extracts/code build; `status: verified`. Verifier minor fixes applied: documented
  the conflicting 7.1.1 `ProblemDetail` Javadoc on `instance`, and distinguished
  `NotAcceptableApiVersionException` from version-validation exceptions.
