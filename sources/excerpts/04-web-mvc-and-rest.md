---
id: packet.04-web-mvc-and-rest
chapter: 02.web-mvc-and-rest
created: 2026-12-22
updated: 2026-12-22
versions: { java: "25", spring-framework: "7.1.1", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Spring MVC and REST Controllers

## Questions to answer

1. What is the Spring MVC request-processing model and the role of `DispatcherServlet`?
2. How do `@Controller`/`@RestController`, `@RequestMapping`, method mappings,
   argument binding, and return values work for REST endpoints?
3. How does JSON message conversion work in Spring Framework 7.1 / Boot 4.2 (Jackson 3)?
4. How does validation work on `@RequestBody` and handler parameters, and which
   exceptions are raised?
5. How should REST errors be rendered (`@RestControllerAdvice`, `ProblemDetail`,
   RFC 9457, `ResponseEntityExceptionHandler`, Spring Boot's problem-details property)?
6. How do content negotiation, `consumes`/`produces`, and media types behave?
7. What API versioning support does Spring Framework 7.0/7.1 and Boot 4.2 provide?
8. What changed, was deprecated, or was removed for MVC/REST and its test slice?
9. What deterministic Java 27 / Spring Boot 4.2.1 example proves routing, JSON,
   validation, error responses, content negotiation, and the MVC test slice?

## Version pin

- Spring Boot 4.2.1 (published 2026-12-18) manages Spring Framework 7.1.1 and
  Jackson Bom 3.1.9 (`spring-boot-dependencies-4.2.1.pom`, checked 2026-12-22 in
  the previous session; Boot 4.2.1 release notes list Spring Framework 7.1.1 and
  Jackson Bom 3.1.9). Java 27 LTS is the chapter baseline; Boot 4.2 supports Java
  17 through 27.
- Spring Framework reference pages at `/reference/7.1/` and Boot reference pages at
  `/4.2/` are the pinned documentation lines. On 2026-12-22 the Framework 7.1 pages
  showed an in-development banner pointing at 7.0.x stable docs and some links to
  7.1.0-M2/RC2 Javadoc; Boot 4.2 pages also showed an in-development banner in
  places. Use the pinned URLs, do not quote those banners as version facts.

## Official sources (tier 1)

### spring-framework-web-mvc: Spring Web MVC (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc.html
- Accessed: 2026-12-22
- Locator: Spring Web MVC; Section Summary
- Verbatim excerpts:
  > "Spring Web MVC is the original web framework built on the Servlet API and has
  > been included in the Spring Framework from the very beginning. The formal name,
  > \"Spring Web MVC,\" comes from the name of its source module
  > (`spring-webmvc`), but it is more commonly known as \"Spring MVC\"."
  > "Parallel to Spring Web MVC, Spring Framework 5.0 introduced a reactive-stack web
  > framework whose name, \"Spring WebFlux,\" is also based on its source module
  > (`spring-webflux`)."
- Section list includes DispatcherServlet, Filters, HTTP Message Conversion, Annotated
  Controllers, Functional Endpoints, URI Links, Asynchronous Requests, Range Requests,
  Data Binding, CORS, API Versioning, Error Responses, Web Security, HTTP Caching,
  View Technologies, MVC Config, HTTP/2.

### spring-framework-mvc-servlet: DispatcherServlet (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-servlet.html
- Accessed: 2026-12-22
- Locator: DispatcherServlet
- Verbatim excerpts:
  > "Spring MVC, as many other web frameworks, is designed around the front controller
  > pattern where a central `Servlet`, the `DispatcherServlet`, provides a shared
  > algorithm for request processing, while actual work is performed by configurable
  > delegate components."
  > "In turn, the `DispatcherServlet` uses Spring configuration to discover the
  > delegate components it needs for request mapping, view resolution, exception
  > handling, and more."
  > "Spring Boot follows a different initialization sequence. Rather than hooking into
  > the lifecycle of the Servlet container, Spring Boot uses Spring configuration to
  > bootstrap itself and the embedded Servlet container."

### spring-framework-mvc-controller-declaration: Declaration (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann.html
- Accessed: 2026-12-22
- Locator: Declaration; AOP Proxies
- Verbatim excerpts:
  > "You can define controller beans by using a standard Spring bean definition in the
  > Servlet's `WebApplicationContext`. The `@Controller` stereotype allows for
  > auto-detection, aligned with Spring general support for detecting `@Component`
  > classes in the classpath and auto-registering bean definitions for them."
  > "`@RestController` is a composed annotation that is itself meta-annotated with
  > `@Controller` and `@ResponseBody` to indicate a controller whose every method
  > inherits the type-level `@ResponseBody` annotation and, therefore, writes directly
  > to the response body versus view resolution and rendering with an HTML template."
  > "Keep in mind that as of 6.0, with interface proxying, Spring MVC no longer detects
  > controllers based solely on a type-level `@RequestMapping` annotation on the
  > interface. Please, enable class based proxying, or otherwise the interface must
  > also have an `@Controller` annotation."

### spring-framework-mvc-request-mapping: Mapping Requests (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-requestmapping.html
- Accessed: 2026-12-22
- Locator: @RequestMapping; URI patterns; Consumable Media Types; Producible Media
  Types; Parameters, headers; API Version; HTTP HEAD, OPTIONS; Custom Annotations;
  @HttpExchange
- Verbatim excerpts:
  > "You can use the `@RequestMapping` annotation to map requests to controllers
  > methods. It has various attributes to match by URL, HTTP method, request
  > parameters, headers, and media types. You can use it at the class level to express
  > shared mappings or at the method level to narrow down to a specific endpoint
  > mapping."
  > "There are also HTTP method specific shortcut variants of `@RequestMapping`:
  > `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PatchMapping`."
  > "The shortcuts are Custom Annotations that are provided because, arguably, most
  > controller methods should be mapped to a specific HTTP method versus using
  > `@RequestMapping`, which, by default, matches to all HTTP methods. A
  > `@RequestMapping` is still needed at the class level to express shared mappings."
  > "`@RequestMapping` cannot be used in conjunction with other `@RequestMapping`
  > annotations that are declared on the same element (class, interface, or method).
  > If multiple `@RequestMapping` annotations are detected on the same element, a
  > warning will be logged, and only the first mapping will be used."
  > "When multiple patterns match a URL, the best match must be selected."
  > "The `consumes` attribute also supports negation expressions — for example,
  > `!text/plain` means any content type other than `text/plain`. ... when used at
  > the class level, a method-level `consumes` attribute overrides rather than
  > extends the class-level declaration."
  > "You can declare a shared `produces` attribute at the class level. Unlike most
  > other request-mapping attributes, however, when used at the class level, a
  > method-level `produces` attribute overrides rather than extends the class-level
  > declaration."
  > "`@GetMapping` (and `@RequestMapping(method=HttpMethod.GET)`) support HTTP HEAD
  > transparently for request mapping. Controller methods do not need to change."
  > "By default, HTTP OPTIONS is handled by setting the `Allow` response header to the
  > list of HTTP methods listed in all `@RequestMapping` methods that have matching
  > URL patterns."
  > "Once API versioning is enabled, you can begin to map requests with versions. The
  > `@RequestMapping` `version` attribute supports the following:
  > Fixed version (\"1.2\") — matches the given version only;
  > Baseline version (\"1.2+\") — matches the given and supported versions above;
  > No value — matches any version, but is superseded by a more specific version
  > match."
  > "In this scenario, a `NotAcceptableApiVersionException` results in a 400 response.
  > Controller methods without a version are intended to support clients created
  > before a versioned alternative was introduced. Therefore, even though an
  > unversioned controller method is considered a match for any version, it is in fact
  > given the lowest priority, and is effectively superseded by any alternative
  > controller method with a version."
  > "`@HttpExchange` and `@RequestMapping` have differences. `@RequestMapping` can map
  > to any number of requests by path patterns, HTTP methods, and more, while
  > `@HttpExchange` declares a single endpoint with a concrete HTTP method, path, and
  > content types."

### spring-framework-mvc-method-arguments: Method Arguments (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/arguments.html
- Accessed: 2026-12-22
- Locator: Controller method argument table
- Verbatim excerpts:
  > "`@PathVariable` — For access to URI template variables."
  > "`@RequestParam` — For access to the Servlet request parameters, including
  > multipart files. Parameter values are converted to the declared method argument
  > type."
  > "`@RequestHeader` — For access to request headers. Header values are converted to
  > the declared method argument type."
  > "`@RequestBody` — For access to the HTTP request body. Body content is converted
  > to the declared method argument type by using `HttpMessageConverter`
  > implementations."
  > "`Errors`, `BindingResult` — For access to errors from validation and data
  > binding for a command object (that is, a `@ModelAttribute` argument) or errors from
  > the validation of a `@RequestBody` or `@RequestPart` arguments. You must declare
  > an `Errors`, or `BindingResult` argument immediately after the validated method
  > argument."

### spring-framework-mvc-return-values: Return Values (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/return-types.html
- Accessed: 2026-12-22
- Locator: Controller method return value table
- Verbatim excerpts:
  > "`@ResponseBody` — The return value is converted through `HttpMessageConverter`
  > implementations and written to the response."
  > "`HttpEntity<B>`, `ResponseEntity<B>` — The return value that specifies the full
  > response (including HTTP headers and body) is to be converted through
  > `HttpMessageConverter` implementations and written to the response."
  > "`ErrorResponse`, `ProblemDetail` — To render an RFC 9457 error response with
  > details in the body, see Error Responses."
  > "A method with a `void` return type (or `null` return value) is considered to have
  > fully handled the response if it also has a `ServletResponse`, an `OutputStream`
  > argument, or an `@ResponseStatus` annotation. ... If none of the above is true, a
  > `void` return type can also indicate \"no response body\" for REST controllers or a
  > default view name selection for HTML controllers."

### spring-framework-mvc-request-body: @RequestBody (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-methods/requestbody.html
- Accessed: 2026-12-22
- Locator: @RequestBody
- Verbatim excerpts:
  > "You can use the `@RequestBody` annotation to have the request body read and
  > deserialized into an `Object` through an `HttpMessageConverter`."
  > "Form data should be read using `@RequestParam`, not with `@RequestBody` which
  > can't always be used reliably since in the Servlet API, request parameter access
  > causes the request body to be parsed, and it can't be read again."
  > "You can use `@RequestBody` in combination with `jakarta.validation.Valid` or
  > Spring's `@Validated` annotation, both of which cause Standard Bean Validation to
  > be applied. By default, validation errors cause a `MethodArgumentNotValidException`,
  > which is turned into a 400 (BAD_REQUEST) response. Alternatively, you can handle
  > validation errors locally within the controller through an `Errors` or
  > `BindingResult` argument."
  > "If method validation applies because other parameters have `@Constraint`
  > annotations, then `HandlerMethodValidationException` is raised instead."

### spring-framework-mvc-message-converters: HTTP Message Conversion (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/message-converters.html
- Accessed: 2026-12-22
- Locator: HTTP Message Conversion; converter table
- Verbatim excerpts:
  > "The `spring-web` module contains the `HttpMessageConverter` interface for reading
  > and writing the body of HTTP requests and responses through `InputStream` and
  > `OutputStream`. `HttpMessageConverter` instances are used on the client side (for
  > example, in the `RestClient`) and on the server side (for example, in Spring MVC
  > REST controllers)."
  > "Concrete implementations for the main media (MIME) types are provided in the
  > framework and are, by default, registered with the `RestClient` and `RestTemplate`
  > on the client side and with `RequestMappingHandlerAdapter` on the server side."
  > "`JacksonJsonHttpMessageConverter` — An `HttpMessageConverter` implementation that
  > can read and write JSON by using Jackson's `JsonMapper`. ... By default, this
  > converter supports `application/json`. This requires the
  > `tools.jackson.core:jackson-databind` dependency."

### spring-framework-mvc-controller-advice: Controller Advice (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-advice.html
- Accessed: 2026-12-22
- Locator: Controller Advice
- Verbatim excerpts:
  > "`@ExceptionHandler`, `@InitBinder`, and `@ModelAttribute` methods apply only to
  > the `@Controller` class, or class hierarchy, in which they are declared. If,
  > instead, they are declared in an `@ControllerAdvice` or `@RestControllerAdvice`
  > class, then they apply to any controller."
  > "`@RestControllerAdvice` is a shortcut annotation that combines `@ControllerAdvice`
  > with `@ResponseBody`, in effect simply an `@ControllerAdvice` whose exception
  > handler methods render to the response body."
  > "Global `@ExceptionHandler` methods, from an `@ControllerAdvice`, are applied
  > after local ones, from the `@Controller`. By contrast, global `@ModelAttribute`
  > and `@InitBinder` methods are applied before local ones."
  > "The selectors in the preceding example are evaluated at runtime and may
  > negatively impact performance if used extensively."

### spring-framework-mvc-validation: Validation (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-controller/ann-validation.html
- Accessed: 2026-12-22
- Locator: Validation
- Verbatim excerpts:
  > "Spring MVC has built-in validation for `@RequestMapping` methods, including Java
  > Bean Validation."
  > "Java Bean Validation is applied individually to an `@ModelAttribute`,
  > `@RequestBody`, and `@RequestPart` method parameter annotated with
  > `@jakarta.validation.Valid` or Spring's `@Validated` so long as it is a command
  > object rather than a container such as `Map` or `Collection`, it does not have
  > `Errors` or `BindingResult` immediately after in the method signature, and does
  > not otherwise require method validation. `MethodArgumentNotValidException` is the
  > exception raised when validating a method parameter individually."
  > "Java Bean Validation is applied to the method when `@Constraint` annotations such
  > as `@Min`, `@NotBlank` and others are declared directly on method parameters, or
  > on the method for the return value, and it supersedes any validation that would be
  > applied otherwise to a method parameter individually ... `HandlerMethodValidationException`
  > is the exception raised validation is applied to the method."
  > "Applications should handle both `MethodArgumentNotValidException` and
  > `HandlerMethodValidationException` since either may be raised depending on the
  > controller method signature."
  > "`@Valid` is not a constraint annotation, but rather for nested constraints
  > within an Object. Therefore, by itself `@Valid` does not lead to method
  > validation."
  > "If a controller has a class level `@Validated`, then method validation is
  > applied through an AOP proxy. In order to take advantage of the Spring MVC
  > built-in support for method validation added in Spring Framework 6.1, you need to
  > remove the class level `@Validated` annotation from the controller."

### spring-framework-error-responses: Error Responses (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html
- Accessed: 2026-12-22
- Locator: Error Responses; Render; Non-Standard Fields; Customization and i18n
- Verbatim excerpts:
  > "A common requirement for REST services is to include details in the body of error
  > responses. The Spring Framework supports the \"Problem Details for HTTP APIs\"
  > specification, RFC 9457."
  > "`ProblemDetail` — representation for an RFC 9457 problem detail; a simple
  > container for both standard fields defined in the spec, and for non-standard
  > ones."
  > "`ErrorResponse` — contract to expose HTTP error response details including HTTP
  > status, response headers, and a body in the format of RFC 9457; this allows
  > exceptions to encapsulate and expose the details of how they map to an HTTP
  > response. All Spring MVC exceptions implement this."
  > "`ResponseEntityExceptionHandler` — convenient base class for an
  > `@ControllerAdvice` that handles all Spring MVC exceptions, and any
  > `ErrorResponseException`, and renders an error response with a body."
  > "You can return `ProblemDetail` or `ErrorResponse` from any `@ExceptionHandler`
  > or from any `@RequestMapping` method to render an RFC 9457 response."
  > "The `status` property of `ProblemDetail` determines the HTTP status."
  > "The Jackson JSON and XML codecs use \"application/problem+json\" or
  > \"application/problem+xml\" respectively as the producible media types for
  > `ProblemDetail` to ensure they are favored for content negotiation."
  > "As of version 7.1, the ProblemDetail instance field is no longer set to the
  > path. The spec expects it to serve as a unique identifier for the specific
  > occurrence of the problem, and when the URI is dereferenceable, to provide
  > information about the problem."
  > "In Spring Boot, the `spring.mvc.problemdetails.enabled` property autoconfigures
  > a `ResponseEntityExceptionHandler` that handles built-in exceptions with problem
  > details. In that case, you may prefer to create another `@ControllerAdvice`
  > instead of extending `ResponseEntityExceptionHandler` if you want to take over
  > the handling of a specific built-in exception. You'll need to ensure your handler
  > is ordered ahead of the one configured by Spring Boot whose order is 0."
  > "The default strategy for message codes is as follows:
  > \"type\": `problemDetail.type.[fully qualified exception class name]`;
  > \"title\": `problemDetail.title.[fully qualified exception class name]`;
  > \"detail\": `problemDetail.[fully qualified exception class name][suffix]`."

### spring-framework-7-1-1-problemdetail-javadoc: Spring Framework 7.1.1 API: ProblemDetail
- URL: https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/http/ProblemDetail.html
- Accessed: 2026-12-22
- Locator: setInstance; setProperty
- Verbatim excerpts:
  > "By default, when `ProblemDetail` is returned from an `@ExceptionHandler` method,
  > this is initialized to the request path."
  > "Set a \"dynamic\" property to be added to a generic properties map. When Jackson
  > JSON is present on the classpath, any properties set here are rendered as top
  > level key-value pairs in the output JSON."

### spring-framework-mvc-api-versioning: API Versioning (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-versioning.html
- Accessed: 2026-12-22
- Locator: API Versioning; ApiVersionStrategy; ApiVersionResolver; ApiVersionParser;
  Validation; ApiVersionDeprecationHandler; Request Mapping
- Verbatim excerpts:
  > "Spring MVC supports API versioning. This section provides an overview of the
  > support and underlying strategies."
  > "Client support for API versioning is available also in `RestClient`, `WebClient`,
  > and HTTP Service clients, as well as for testing in MockMvc and `WebTestClient`."
  > "This is the central strategy for API versioning that holds all configured
  > preferences related to versioning. It does the following: Resolves versions from
  > the requests via ApiVersionResolver; Parses raw version values into `Comparable<?>`
  > with an ApiVersionParser; Validates request versions; Sends deprecation hints in
  > the responses."
  > "The MVC config provides built-in options to resolve from a header, query
  > parameter, media type parameter, or from the URL path. You can also use a custom
  > `ApiVersionResolver`."
  > "By default, the built-in `SemanticApiVersionParser` parses a version into `major`,
  > `minor`, and `patch` integer values. Minor and patch values are set to 0 if not
  > present."
  > "If a request version is not supported, `InvalidApiVersionException` is raised
  > resulting in a 400 response."
  > "By default, a version is required when API versioning is enabled, and
  > `MissingApiVersionException` is raised resulting in a 400 response if not present.
  > You can make it optional in which case the most recent version is used. You can
  > also specify a default version to use."
  > "This strategy can be configured to send hints and information about deprecated
  > versions to clients via response headers. The built-in
  > `StandardApiVersionDeprecationHandler` can set the \"Deprecation\" \"Sunset\"
  > headers and \"Link\" headers as defined in RFC 9745 and RFC 8594."

### spring-boot-4-2-servlet-web-applications: Servlet Web Applications (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/web/servlet.html
- Accessed: 2026-12-22
- Locator: Spring MVC Auto-configuration; HttpMessageConverters; Error Handling; API
  Versioning
- Verbatim excerpts:
  > "Spring Boot provides auto-configuration for Spring MVC that works well with most
  > applications. It replaces the need for `@EnableWebMvc` and the two cannot be used
  > together."
  > "For example, objects can be automatically converted to JSON (by using the
  > Jackson library) or XML (by using the Jackson XML extension, if available, or by
  > using JAXB if the Jackson XML extension is not available)."
  > The custom-converter example imports `tools.jackson.databind.json.JsonMapper` and
  > `org.springframework.http.converter.json.JacksonJsonHttpMessageConverter` and
  > uses `ClientHttpMessageConvertersCustomizer` / `ServerHttpMessageConvertersCustomizer`.
  > "By default, Spring Boot provides an `/error` mapping that handles all errors in a
  > sensible way, and it is registered as a \"global\" error page in the servlet
  > container. For machine clients, it produces a JSON response with details of the
  > error, the HTTP status, and the exception message."
  > "As of Spring Framework 6.0, RFC 9457 Problem Details is supported. Spring MVC can
  > produce custom error messages with the `application/problem+json` media type ...
  > This support can be enabled by setting `spring.mvc.problemdetails.enabled` to
  > `true`."
  > "In some cases, errors handled at the controller level are not recorded by web
  > observations or the metrics infrastructure. Applications can ensure that such
  > exceptions are recorded with the observations by setting the handled exception on
  > the observation context."
  > "`ApiVersionDeprecationHandler` beans which will be injected into the
  > auto-configured Spring MVC configuration."

### spring-boot-4-2-validation: Validation (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/io/validation.html
- Accessed: 2026-12-22
- Locator: Validation
- Verbatim excerpts:
  > "The method validation feature supported by Bean Validation 1.1 is automatically
  > enabled as long as a JSR-303 implementation (such as Hibernate Validator,
  > typically provided by `spring-boot-starter-validation`) is on the classpath."
  > "Target classes with such annotated methods need to be annotated with the
  > `@Validated` annotation at the type level for their methods to be searched for
  > inline constraint annotations."
  > "The application's `MessageSource` is used when resolving `{parameters}` in
  > constraint messages."

### spring-boot-4-2-testing-spring-boot-applications: Testing Spring Boot Applications (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html
- Accessed: 2026-12-22
- Locator: Auto-configured Spring MVC Tests; Mocking and Spying Beans
- Verbatim excerpts:
  > "To test whether Spring MVC controllers are working as expected, use the
  > `@WebMvcTest` annotation from the `spring-boot-webmvc-test` module."
  > "`@WebMvcTest` auto-configures the Spring MVC infrastructure and limits scanned
  > beans to `@Controller`, `@ControllerAdvice`, `@JacksonComponent`, `@JsonComponent`
  > (deprecated), ..."
  > "Often, `@WebMvcTest` is limited to a single controller and is used in combination
  > with `@MockitoBean` to provide mock implementations for required collaborators.
  > `@WebMvcTest` also auto-configures `MockMvc`."
  > "Spring Framework includes a `@MockitoBean` annotation that can be used to define
  > a Mockito mock for a bean inside your `ApplicationContext`."
  > Example imports `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` and
  > `org.springframework.test.context.bean.override.mockito.MockitoBean`.

### spring-boot-4-2-build-systems: Build Systems (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html
- Accessed: 2026-12-22
- Locator: Dependency Management; Starters
- Verbatim excerpts:
  > "`spring-boot-starter-webmvc` | Starter for using Spring MVC and Tomcat"
  > "`spring-boot-starter-webmvc-test` | Starter for testing Spring MVC and Tomcat"
  > "`spring-boot-starter-web` | Starter for building web, including RESTful,
  > applications using Spring MVC. Uses Tomcat as the default embedded container
  > (deprecated in favor of `spring-boot-starter-webmvc`)"
  > "`spring-boot-starter-validation` | Starter for using Java Bean Validation with
  > Hibernate Validator"
  > "`spring-boot-starter-validation-test` | Starter for testing Java Bean Validation
  > with Hibernate Validator"

### spring-boot-4-2-application-properties: Spring Boot 4.2 Application Properties
- URL: https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html
- Accessed: 2026-12-22
- Locator: Web Properties (`spring.mvc.*`)
- Verbatim excerpts:
  > "`spring.mvc.problemdetails.enabled` Whether RFC 9457 Problem Details support
  > should be enabled. `false`"
  > "`spring.mvc.apiversion.default` Default version that should be used for each
  > request."
  > "`spring.mvc.apiversion.detect-supported` Whether supported versions should be
  > detected from controllers."
  > "`spring.mvc.apiversion.required` Whether the API version is required with each
  > request."
  > "`spring.mvc.apiversion.supported` Supported versions."
  > "`spring.mvc.apiversion.use.header` Use the HTTP header with the given name to
  > obtain the version."
  > "`spring.mvc.apiversion.use.media-type-parameter.*` Use the media type parameter
  > with the given name to obtain the version."
  > "`spring.mvc.apiversion.use.path-segment` Use the path segment at the given index
  > to obtain the version."

### spring-framework-7-0-release-notes: Spring Framework 7.0 Release Notes
- URL: https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes
- Accessed: 2026-12-22
- Locator: Baseline Upgrades; Removed APIs; Deprecations; API Versioning; JSON/Jackson;
  PathPattern matching improved; HttpMessageConverters
- Verbatim excerpts:
  > "Spring Framework 7.0 retains a JDK 17 baseline while at the same time
  > recommending JDK 25 as the latest LTS release. It also introduces a Jakarta EE 11
  > baseline ... Specifically, this new generation raises its minimum requirements for
  > the following: Servlet 6.1 (Tomcat 11.0, Jetty 12.1) ... Bean Validation 3.1
  > (Hibernate Validator 9.0/9.1)"
  > "Several path mapping options have been marked for removal since 6.0. They are now
  > removed completely. This includes: `suffixPatternMatch` /
  > `registeredSuffixPatternMatch` for annotated controller methods;
  > `trailingSlashMatch` for extensions of `AbstractHandlerMapping`;
  > `favorPathExtension` / `ignoreUnknownPathExtensions` and underlying ... content
  > negotiation ...; `matchOptionalTrailingSeparator` in `PathPatternParser`."
  > "Jackson 2.x support has been deprecated in favor of Jackson 3.x."
  > "As of #33798, we default to supporting Jackson 3.x in our entire stack, falling
  > back to Jackson 2.x. Support for the Jackson 2.x generation has been deprecated in
  > Spring Framework, and our current plan is to disable its auto-detection in 7.1
  > and remove its support entirely in 7.2. Jackson 3.x uses a new `tools.jackson`
  > package, which differs from the traditional `com.fasterxml.jackson` package.
  > Classes from the \"jackson-annotation\" artifact (such as `@JsonView` and
  > `@JsonTypeInfo`) remain in the `com.fasterxml.jackson` package for easier
  > upgrading."
  > "Spring MVC and WebFlux now provide first class support for API versioning. On
  > the server side, you can map requests to controller methods and route requests to
  > functional endpoints by taking into account the API version of the request. You
  > can configure how the API version is resolved, parsed, and validated, mark
  > versions as deprecated in order to notify clients, and more."
  > "As of Spring Framework 7.0, the legacy `AntPathMatcher` variant for matching HTTP
  > request mappings is being deprecated."
  > "The `<mvc:*` XML configuration namespace for Spring MVC is now deprecated in
  > favor of the Java configuration variant."
  > "This release introduces first class support for API versioning ... On the
  > testing side, there is support in `WebTestClient` as well as in MockMvc."

### spring-framework-7-1-release-notes: Spring Framework 7.1 Release Notes
- URL: https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes
- Accessed: 2026-12-22
- Locator: Baseline Upgrades; Removed APIs; Breaking Changes; Deprecations; New and
  Noteworthy
- Verbatim excerpts:
  > "Jackson 3.1 LTS baseline; runtime compatibility with Jackson 3.2 and 3.3 for
  > opt-in upgrades."
  > "`HandlerMappingIntrospector` has been removed."
  > "As of Framework 7.1, `HttpMessageConverters` will not auto-detect JAXB converters
  > for server applications. `RestTemplate` and `RestClient` will still detect it,
  > because the CPU overhead there is less important."
  > "The `instance` field of `ProblemDetail` is no longer set automatically. ...
  > Applications can set the field directly on `ProblemDetail` or `ErrorResponse`
  > locally, or configure an `ErrorResponse.Interceptor` through the MVC or WebFlux
  > Java config."
  > "The `MimeType` and `MediaType` parser now follows the RFCs more closely. ...
  > Duplicate parameters ... Parameters without a value ... On the server side,
  > receiving an invalid \"Accept\" header leads to a HTTP `406` response."
  > "For web data binding via a `WebDataBinder`, the name of a request parameter may
  > have a nesting depth of at most 5 by default. ... A request parameter that exceeds
  > the limit and begins with a property of the target object results in a `400 Bad
  > Request` response in Spring MVC and WebFlux. ... Note that the default of 5 for web
  > data binding and the `400` response apply as of 7.1.1."
  > "`RestTemplate` and related types are formally deprecated as of 7.1. Their
  > actual removal is scheduled for Spring Framework 8.0 (not yet scheduled)."
  > "The `AllEncompassingFormHttpMessageConverter` is deprecated in favor of the new
  > `MultipartHttpMessageConverter`."
  > "`RFC 10008 introduces the new QUERY HTTP method`. This spans the gap between
  > `GET` and `POST`: `QUERY` is an idempotent method with a request body."
  > "Spring MVC can now render any unhandled exception as an RFC 9457 problem detail,
  > without requiring a `@ControllerAdvice` that extends
  > `ResponseEntityExceptionHandler`."
  > "This is opt-in through `WebMvcConfigurer`: `configureProblemDetails(ProblemDetailsConfigurer
  > configurer)` ... `configurer.renderUnhandledExceptions(true)`."
  > "With this enabled, exceptions that no `@ExceptionHandler` method handles are
  > rendered as `application/problem+json` responses: `ErrorResponse` exceptions,
  > `ResponseStatusException` and `@ResponseStatus` exceptions keep their status and
  > detail; Framework exceptions get the same status and detail as
  > `ResponseEntityExceptionHandler`; Any other exception results in a generic 500
  > response. The exception message is never exposed; Type, title and detail can be
  > customized through the `MessageSource`."

### spring-framework-7-1-1-release-notes: Spring Framework 7.1.1 Release Notes
- URL: https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1
- Accessed: 2026-12-22
- Locator: New Features; Bug Fixes
- Verbatim excerpts (from the chapter 01 packet, re-checked 2026-12-22):
  > "Lower default maximum nesting depth for web data binding (#37845)"
  > "Reject property paths that exceed the maximum nesting depth as a client error (#37844)"
  > "Introduce separate nesting depth limit for constructor binding in `DataBinder` (#37842)"
  > "Support for Hibernate Validator 9.2 BeanProvider SPI (#37562)"

### spring-boot-4-0-migration-guide: Spring Boot 4.0 Migration Guide
- URL: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide
- Accessed: 2026-12-22
- Locator: Module Dependencies; Test Code; Starters; Upgrading Jackson; Using MockMVC
  and @SpringBootTest; @MockBean and @SpyBean Removal; HttpMessageConverters
  Deprecation
- Verbatim excerpts:
  > "The Spring Web MVC starter is `spring-boot-starter-webmvc` with test dependency
  > `spring-boot-starter-webmvc-test`; Jakarta Validation is
  > `spring-boot-starter-validation` with `spring-boot-starter-validation-test`."
  > "All test modules are named `spring-boot-<technology>-test`. ... All test
  > \"starter\" POMs are named `spring-boot-starter-<technology>-test`."
  > "Given that all test \"starter\" POMs bring `spring-boot-starter-test`
  > transitively, you don't need to define this starter anymore. Rather, you should
  > list the starters of the technologies that are under test for the module."
  > "`spring-boot-starter-web` | `spring-boot-starter-webmvc`"
  > "Spring Boot now uses Jackson 3 as its preferred JSON library. Jackson 3 uses new
  > group IDs and package names with `com.fasterxml.jackson` becoming
  > `tools.jackson`. An exception to this is the `jackson-annotations` module which
  > continues to use the `com.fasterxml.jackson.core` group ID and
  > `com.fasterxml.jackson.annotation` package."
  > "`@JsonComponent`, `@JsonMixin`, and related supporting classes have been renamed
  > ... `@JsonComponent` is now `@JacksonComponent` and `@JsonMixin` is now
  > `@JacksonMixin`."
  > "`Jackson2ObjectMapperBuilderCustomizer` to `JsonMapperBuilderCustomizer`."
  > "The JSON-specific `spring.jackson.read.*` and `spring.jackson.write.*` properties
  > have moved beneath `spring.jackson.json.read` and `spring.jackson.json.write`
  > respectively."
  > "A `JsonMapper` is auto-configured for working with JSON and an `XmlMapper` for
  > working with XML. To replace one of these auto-configured beans, defining an
  > `ObjectMapper` bean is no longer sufficient. Define a `JsonMapper` or `XmlMapper`
  > bean instead."
  > "`@JsonComponent` ... renamed ... `@JacksonComponent`."
  > "Spring Boot's `@MockBean` and `@SpyBean` support has been removed in this release,
  > in favor of `@MockitoBean` and `@MockitoSpyBean` support."
  > "Using the `@SpringBootTest` annotation will no longer provide any MockMVC
  > support. If you want to use MockMVC in your tests you should now add an
  > `@AutoConfigureMockMvc` annotation to the test class."
  > "This release deprecates Spring Boot's `HttpMessageConverters` because Spring
  > Framework improved the converter configuration in the traditional stack. ...
  > Instead, your application can declare one or more
  > `ClientHttpMessageConvertersCustomizer` and `ServerHttpMessageConvertersCustomizer`."
  > "Due to the modularization effort, supporting both Spring Boot 3 and Spring Boot 4
  > within the same artifact is strongly discouraged."

### spring-boot-4-2-release-notes: Spring Boot 4.2 Release Notes
- URL: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes
- Accessed: 2026-12-22
- Locator: Deprecation of (Test)RestTemplate Support; Deprecations in Spring Boot
  4.2.0; AMQP; Forwarded Headers
- Verbatim excerpts:
  > "With Spring Framework 7.1 deprecating `RestTemplate` for removal, Spring Boot's
  > supporting infrastructure has been deprecated as well, in favor of `RestClient`:
  > `RestTemplateAutoConfiguration` and `RestTemplateObservationAutoConfiguration`."
  > "For tests, `TestRestTemplate` is deprecated as well. ... For tests, `RestTestClient`
  > is an obvious choice."
  > "`spring.mvc.pathmatch.matching-strategy`, with no replacement, as path matching
  > is no longer configurable."
  > "For example, objects can be automatically converted ..." (not here; see Boot
  > reference).

## Books (tier 2)

### 1e6da264347e — Pro Spring Boot 4 (4th ed., 2026)
- Locator: Ch. 3 Web Development, PDF pp. 84-86, 88-93.
- Excerpts/paraphrases:
  > p. 84: "`@RestController`: This is a combination of `@Controller` and
  > `@ResponseBody`. It tells Spring that every method in this class will return data
  > directly to the response body instead of rendering an HTML template."
  > p. 85: "`@RequestMapping`: This annotation registers a method as a web handler.
  > Internally, Spring creates a RequestMappingInfo object at startup for every
  > annotated method, which is then used by the HandlerMapping to route requests."
  > p. 85: "`@RequestBody`: This signals that the body of the HTTP request should be
  > deserialized into the method parameter. Spring uses an HttpMessageConverter
  > (Jackson 3 by default) to perform this magic."
  > p. 85: "`@PathVariable`: This instructs the HandlerAdapter to extract a variable
  > from the URI template and bind it to the method parameter."
  > p. 86: "Spring Boot 4 and Spring Framework 7 support various versioning strategies
  > (URL path, header, media type)." The chapter uses URL path versioning in the
  > example; the validation sections use `spring-boot-starter-validation`.
  > p. 90: "`ResponseEntity<T>`: This wrapper gives you full control over the HTTP
  > response. It allows you to set the status code, headers, and body." "`@Valid`:
  > This annotation triggers the validation logic ... If validation fails, Spring
  > throws a MethodArgumentNotValidException."
  > p. 91-92: "`@RestControllerAdvice`: This is a specialization of `@Component` that
  > allows you to define `@ExceptionHandler` methods that apply globally to all
  > `@RequestMapping` methods across your application."
  > p. 92: "`@ExceptionHandler`: This annotation declares that a specific method
  > handles exceptions of the type(s) listed in its value."
  > p. 91-93: The book presents `ProblemDetail` for RFC 7807 errors and custom
  > properties; note that the current official name is RFC 9457 (the book uses the
  > older RFC number).

### cb5f0f7eb327 — Learning Spring Boot 4 (4th ed., 2026)
- Locator: Ch. 2 PDF pp. 56, 84-86; Ch. 5 PDF pp. 187-188.
- Excerpts/paraphrases:
  > p. 56: "`@Controller`: Spring MVC's annotation to communicate that this class is
  > a web controller."
  > pp. 84-86: "We can version our API in four ways": URI (path), request header,
  > query parameter, and media type parameter. Shows
  > `spring.mvc.apiversion.use.path-segment=1`,
  > `spring.mvc.apiversion.use.query-parameter=version`, and
  > `spring.mvc.apiversion.use.media-type-parameter[application/json]=version`.
  > p. 187: `@WebMvcTest(controllers = HomeController.class)` with `@Autowired
  > MockMvc` and `@MockitoBean VideoService videoService`; p. 188: "In Spring Boot 4,
  > web MVC testing annotations have been updated. The `@WebMvcTest` annotation is
  > now imported from `org.springframework.boot.webmvc.test.autoconfigure`."

### ea537ad8d955 — Spring Start Here (2021)
- Locator: Ch. 10 Implementing REST services, PDF pp. 252, 259, 265.
- Excerpts/paraphrases:
  > p. 252: "`@RestController` annotation, a combination of `@Controller` and
  > `@ResponseBody`. You use `@RestController` to instruct Spring that all the
  > controller's actions are REST endpoints."
  > p. 259: "The `ResponseEntity` class provided by Spring allows you to specify the
  > response body, status, and headers on the HTTP response."
  > p. 265: "To mark it as a REST controller advice, we use the `@RestControllerAdvice`
  > annotation. ... You specify what exceptions trigger a controller advice method
  > using the `@ExceptionHandler` annotation over the method."
  > Book-era caveat: 2021 Spring Boot 2.x era; use the concepts, not its old dependency
  > coordinates or `javax.*` imports.

### 7989556559b4 — Cloud Native Spring in Action (2023)
- Locator: Ch. 3 PDF pp. 112, 121-126.
- Excerpts/paraphrases:
  > p. 112: "The DispatcherServlet component provides a central entry point for
  > request processing. ... It delegates the actual HTTP request processing to a
  > controller identified by HandlerMapping as the one responsible for a given
  > endpoint."
  > p. 122: `@PostMapping` + `@ResponseStatus(HttpStatus.CREATED)` returns 201 when a
  > book is created; `@DeleteMapping` + `@ResponseStatus(HttpStatus.NO_CONTENT)`
  > returns 204; `@RequestBody` binds a method parameter to the body of a web
  > request; `@PathVariable` binds a URI variable.
  > p. 123: "Spring MVC relies on an `HttpMessageConverter` bean to convert the
  > returned object into a specific representation the client supports. The decision
  > about the content type is driven by a process called content negotiation ... The
  > client can inform the server about which content types it supports through the
  > `Accept` header."
  > pp. 124-126: Validation constraints on a record (`@NotBlank`, `@Pattern`, etc.),
  > `@Valid @RequestBody`, and `@RestControllerAdvice` with `@ExceptionHandler`;
  > "When the validation constraints we have just defined are not met, a
  > MethodArgumentNotValidException is thrown."
  > Book-era caveat: the 2023 example imports `javax.validation.constraints.*`; Boot 4
  > / Spring Framework 7 use `jakarta.validation.constraints.*`.

## Verification notes / open questions

- The Spring Framework `/reference/7.1/` and Boot `/4.2/` pages show in-development
  banners and some Javadoc links use 7.1.0-M2/RC2 or 4.2.0-M2 URLs on 2026-12-22.
  The chapter targets the verified 7.1.1 / 4.2.1 artifacts and uses pinned reference
  URLs; do not quote the banner as a version fact.
- `spring.mvc.problemdetails.enabled` default is `false` in the official Boot 4.2
  Application Properties page (checked 2026-12-22). The verified example sets it to
  `true` so built-in MVC exceptions (including validation failures) become
  `application/problem+json`; custom business exceptions are mapped by
  `@RestControllerAdvice`.
- Spring Framework 7.1 release notes describe an opt-in `ProblemDetailsConfigurer`
  `renderUnhandledExceptions(true)` for even unhandled exceptions; Boot's
  `spring.mvc.problemdetails.enabled` auto-configures a `ResponseEntityExceptionHandler`
  for built-in MVC exceptions. Keep these two mechanisms distinct in prose.
- Pro Spring Boot 4 mentions "RFC 7807"; the current specification and Spring
  Framework 7.1 docs use RFC 9457. Use RFC 9457 in the chapter with a short note that
  the book uses the older RFC number.
- Pro Spring Boot 4 p. 83 says Boot 4 completes the transition to `PathPattern`;
  Spring Framework 7.0 release notes say legacy path mapping options are removed and
  `AntPathMatcher` is deprecated; Boot 4.2 release notes say
  `spring.mvc.pathmatch.matching-strategy` is deprecated with no replacement because
  path matching is no longer configurable. Do not say the property was removed.
- Boot 4.2 starter list verified in Boot 4.2 Build Systems and Boot 4.0 migration
  guide: `spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test`,
  `spring-boot-starter-validation`, `spring-boot-starter-validation-test`;
  `spring-boot-starter-web` is deprecated. Test starter companions bring
  `spring-boot-starter-test` transitively.
- Learning Spring Boot 4 shows `spring.mvc.apiversion.*` properties matching the Boot
  4.2 Application Properties appendix; the chapter can describe the mapping rules
  from the Framework reference and mention the Boot properties briefly without
  relying on a code example.
- Conflicting `ProblemDetail.instance` documentation (checked 2026-12-22): the
  Framework 7.1 reference and 7.1 release notes say `instance` is no longer set to the
  request path, while the 7.1.1 `ProblemDetail` Javadoc (`setInstance`) still says
  "By default, when `ProblemDetail` is returned from an `@ExceptionHandler` method,
  this is initialized to the request path." The chapter follows the reference and
  release notes, tells readers to set `instance` explicitly when needed, and the
  verified test asserts that `instance` is absent from the advice's 404 response.
- API versioning mapping mismatch: the request-mapping reference's version scenario
  says a request that has no matching mapping results in
  `NotAcceptableApiVersionException` and a 400 response. Keep this distinct from
  `InvalidApiVersionException` (unsupported version during validation) and
  `MissingApiVersionException` (required version absent).
- Book locator re-check (2026-12-22): key phrases were found at the cited pages in
  the local extracts: Pro Spring Boot 4 pp. 84, 85, 90-93; Learning Spring Boot 4
  p. 84 and p. 188 (including the Boot 4 `@WebMvcTest` import package note); Spring
  Start Here pp. 252, 259, 265; Cloud Native Spring in Action pp. 112, 122-125
  (including `javax.validation` caveat).
- Code module `code/java-web-mvc-and-rest/` verifies: JSON GET/POST/DELETE,
  `@WebMvcTest` with `@MockitoBean`, `@Valid @RequestBody` -> 400 problem detail,
  custom `@RestControllerAdvice` -> 404 ProblemDetail, 201 + `Location`, 204, 415,
  406, query parameter binding, and `produces`/`Accept` content negotiation.

## 2026-12-23 latest-only revision

- Chapter updated to Java 27 / Spring Framework 7.1.1 / Spring Boot 4.2.1 with
  current APIs only; section 4 rewritten as a current capability map. Spring Boot
  4.2.1 reference/Javadoc/release notes checked 2026-12-23 with current citations.
- Lab code stays on Boot 4.2.1 BOM; tests pass on Temurin 27.0.1.1.
