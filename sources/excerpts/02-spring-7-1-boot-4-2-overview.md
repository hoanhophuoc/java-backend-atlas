---
id: packet.02-spring-7-1-boot-4-2-overview
chapter: 02.spring-7-1-boot-4-2-overview
created: 2026-12-17
versions: { java: "25", spring-framework: "7.1.0", spring-boot: "4.2.0" }
status: complete
---

# Research Packet: Spring Framework 7.1 and Spring Boot 4.2 — What's New

## Questions to answer

1. What are the release dates, baselines, and supported versions?
2. What headline features does Spring Boot 4.2.0 add?
3. What did Spring Framework 7.1 change (new, removed, deprecated, breaking)?
4. Which starters and build setup should a Java 25 project use?
5. What should teams migrate from right away?

## Official sources (tier 1)

### spring-boot-system-requirements
- URL: https://docs.spring.io/spring-boot/system-requirements.html
- Accessed: 2026-12-17
- Excerpt: "Spring Boot 4.2.0 requires at least Java 17 and is compatible with versions up
  to and including Java 27. Spring Framework 7.1.0 or above is also required."
  Gradle 8.14+ and 9.x; Maven 3.6.3+; Tomcat 11.0.x / Jetty 12.1.x (Servlet 6.1);
  GraalVM 25 or above.

### spring-boot-4-2-announcement
- URL: https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now
- Accessed: 2026-12-17
- Excerpt: Released November 19, 2026. Highlights: "AMQP 1.0 support, both generic and
  tailored for RabbitMQ"; "Opt-in support for OpenTelemetry's semantic conventions, plus
  other observability improvements"; "SSL bundle support for LDAP, including the embedded
  LDAP server"; "Registry-backed build caches for Cloud Native Buildpacks"; images based
  on Ubuntu 26.04 by default; "Faster startup of executable jars". "This release also
  deprecates RestTemplate and TestRestTemplate support, in favor of RestClient and
  RestTestClient, and Apache Pulsar support".

### spring-boot-4-2-release-notes
- URL: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes
- Accessed: 2026-12-17
- Excerpts:
  - RestTemplate deprecations: `RestTemplateAutoConfiguration`, `RestTemplateBuilder`,
    `RestTemplateCustomizer`, `TestRestTemplate`, etc. deprecated in favor of
    `RestClient` / `RestTestClient`.
  - AMQP: "The spring-boot-amqp module is now spring-boot-rabbitmq... spring-boot-starter-amqp
    and spring-boot-starter-amqp-test now provide generic AMQP 1.0 support."
  - Default Buildpacks builder `paketobuildpacks/ubuntu-resolute-builder` (Ubuntu 26.04).
  - WebFlux multipart now limited by default: max-disk-usage-per-part 1MB, max-parts 50.
  - Observability: `management.observations.conventions=open-telemetry` opts into stable
    OpenTelemetry semantic conventions; common OTLP endpoint/headers/compression under
    `management.opentelemetry.otlp.*`; baggage tag fields added to spans.
  - Startup: "Classes and resources are now looked up directly in the nested jars of an
    executable jar... This reduces startup time and the memory allocated during startup."
  - Dedicated KafkaAdmin for template/listener (`spring.kafka.template.admin`,
    `spring.kafka.listener.admin`); GraphQL HTTP methods configurable (POST default).
  - Deprecations list includes Apache Pulsar support, `server.forward-headers-strategy` in
    favor of `server.request.header.forwarded.strategy`, Tomcat
    `server.tomcat.use-relative-redirects` etc. in favor of `server.tomcat.servlet.*`.
  - Forwarded headers: property values `web-server`, `framework`, `none`; setting both old
    and new property fails startup; Framework 7.1 requires choosing "Forwarded" vs
    "X-Forwarded-*"; Boot uses X-Forwarded-* by default, `server.request.header.forwarded.naming=rfc-7239`
    for RFC 7239.

### spring-framework-7-1-release-notes
- URL: https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes
- Accessed: 2026-12-17
- Excerpts:
  - Baselines: "Jackson 3.1 LTS baseline"; "Hibernate ORM 7.4 support; runtime
    compatibility with Hibernate ORM 7.1, 7.2 and 7.3 is retained for the time being";
    "HtmlUnit 5.4 for the spring-test integration with MockMvc".
  - Removed: `HandlerMappingIntrospector` removed (no direct replacement; `DispatcherServlet`
    handles CORS checks; `DefaultPreFlightRequestHandler` bean for preflight).
  - Breaking: `PropertySource.toString()` concise output; server `HttpMessageConverters`
    no longer auto-detect JAXB; `RestClient.Builder` always starts from default
    converters (use `disableDefaults()` for minimal); timeouts `0` = no timeout, negative
    and sub-millisecond rejected; classpath root rejected as static resource location;
    stricter `MimeType`/`MediaType` parsing (duplicate/valueless params rejected; invalid
    Accept -> 406, invalid Content-Type on client -> `InvalidMediaTypeException`);
    maximum nesting depth for data binding (default 5 in 7.1.1, was 100 in 7.1.0).
  - Deprecations: "`RestTemplate` and related types are formally deprecated as of 7.1.
    Their actual removal is scheduled for Spring Framework 8.0 (not yet scheduled)."
    Default constructors of `ForwardedHeaderFilter`/`ForwardedHeaderTransformer` deprecated
    (new boolean arg: standard Forwarded or X-Forwarded); `AllEncompassingFormHttpMessageConverter`
    deprecated in favor of new `MultipartHttpMessageConverter`; `DataBinder#disallowedFields`
    deprecated (use constructor binding, model object, or `allowedFields`);
    Apache Derby support deprecated; `PropertyAccessorUtils` deprecated in favor of `PropertyPath`.
  - New: HTTP QUERY support (RFC 10008: idempotent method with a request body);
    `MultipartHttpMessageConverter` can write and read Multipart payloads; Spring MVC can
    render any unhandled exception as RFC 9457 problem detail without a
    `@ControllerAdvice` extending `ResponseEntityExceptionHandler` (ErrorResponse /
    ResponseStatusException / @ResponseStatus keep status/detail; other exceptions ->
    generic 500, message never exposed; type/title/detail customizable via MessageSource;
    `ErrorResponseViewResolver` for browsers); `JdbcClient` batch update support;
    JPA 4.0 and Hibernate 8.0 optional support; JsonUnit support for JSON comparison in
    spring-test (JSONassert unmaintained); `classpath*:` support for
    `ResourceLoader#getResource` with fully specified path.

### spring-boot-4-2-build-systems / spring-boot-modularizing-blog
- URL: https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html ;
  https://spring.io/blog/2025/10/28/modularizing-spring-boot
- Accessed: 2026-12-17
- Excerpt: `spring-boot-starter-web` is "deprecated in favor of
  spring-boot-starter-webmvc"; Boot 4 tutorial uses `spring-boot-starter-webmvc` for web
  apps. Boot 4 modularized modules: "the web starter is now named webmvc".

### Maven Central
- URL: https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-gradle-plugin/maven-metadata.xml ;
  https://repo1.maven.org/maven2/org/springframework/spring-core/maven-metadata.xml
- Accessed: 2026-12-17
- Excerpt: spring-boot release 4.2.0; spring-core release 7.1.0; artifacts
  `spring-boot-starter-webmvc:4.2.0`, `spring-boot-starter-webmvc-test:4.2.0` exist.

## Books (tier 2)

- Pro Spring Boot 4 (Apress 2026), Learning Spring Boot 4 (Packt 2026, 4th ed):
  chapter and page locators to be added when book content is indexed for this chapter;
  content claims are taken from official docs first.

## Supplementary sources (tier 3)

None used.

## Open questions / contradictions

- `spring-boot-starter-web` still exists in 4.2.0 but official docs mark it deprecated in
  favor of `spring-boot-starter-webmvc`.
- Max data-binding nesting depth: 100 in 7.1.0, default 5 in 7.1.1. State both.
- `RestTemplate` is deprecated, not removed; removal is planned for Framework 8.0.

### spring-framework-error-responses
- URL: https://docs.spring.io/spring/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html
- Accessed: 2026-12-17
- Excerpt: Unhandled-exception problem details are opt-in via `WebMvcConfigurer`:
  `configureProblemDetails(ProblemDetailsConfigurer configurer)` with
  `configurer.renderUnhandledExceptions(true)`. `ProblemDetailsConfigurer#renderUnhandledExceptions`
  javadoc: "By default, this is set to false." Boot property
  `spring.mvc.problemdetails.enabled` auto-configures a `ResponseEntityExceptionHandler`
  for built-in exceptions.
