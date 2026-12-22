---
id: 02.spring-7-1-boot-4-2-overview
title: "Spring Framework 7.1 and Spring Boot 4.2: What's New"
part: 02-spring-boot-4-2
chapter: 1
level: middle
status: verified
verified_at: "2026-12-22"
versions:
  java: "25"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
sources:
  - id: spring-boot-system-requirements
    type: official
    locator: "Version requirements"
    url: "https://docs.spring.io/spring-boot/system-requirements.html"
  - id: spring-boot-4-2-announcement
    type: official
    locator: "Release post"
    url: "https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now"
  - id: spring-boot-4-2-release-notes
    type: official
    locator: "Upgrading from 4.1; New and Noteworthy; Deprecations"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes"
  - id: spring-boot-4-2-1-release-notes
    type: official
    locator: "Attention Required; Bug Fixes; Dependency Upgrades"
    url: "https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1"
  - id: spring-framework-7-1-release-notes
    type: official
    locator: "Baselines; Removed; Breaking; Deprecations; New and Noteworthy"
    url: "https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes"
  - id: spring-framework-7-1-1-release-notes
    type: official
    locator: "New Features; Bug Fixes"
    url: "https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1"
  - id: spring-boot-4-2-build-systems
    type: official
    locator: "Starters"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html"
  - id: spring-boot-modularizing-blog
    type: official
    locator: "Starter renaming"
    url: "https://spring.io/blog/2025/10/28/modularizing-spring-boot"
prerequisites: []
related: []
tags:
  - spring-boot
  - spring-framework
  - release-notes
---

# Spring Framework 7.1 and Spring Boot 4.2: What's New

> **TL;DR** — Spring Boot 4.2.1 (18 December 2026) is the current patch on the 4.2 line
> and manages Spring Framework 7.1.1 (17 December 2026); Spring Boot 4.2.0 shipped on
> 19 November 2026 on Spring Framework 7.1.0. The line needs Java 17+ (supported through
> Java 27) and runs well on Java 25 LTS. The main service-level changes: `RestTemplate`
> and `TestRestTemplate` are deprecated in favor of `RestClient`/`RestTestClient`; the
> web starter is `spring-boot-starter-webmvc` (renamed in Boot 4.0); Spring MVC can opt
> in to rendering unhandled exceptions as RFC 9457 problem details; opt-in OpenTelemetry
> semantic conventions and shared OTLP settings arrive; HTTP `QUERY` (RFC 10008) gains
> framework support. Boot 4.2.1 disables gRPC reflection by default; new code should not
> start on `RestTemplate` or the old `spring-boot-starter-web`.

## 1. Why it matters / mental model

Spring Boot 4.2 is a feature release on the Spring Boot 4 generation (Spring Framework
7.x, Jakarta EE 11, Jackson 3). It is **not** a new baseline generation: Java 17 is still
the minimum, Spring Framework 7.1.0 is required, and Boot 4.2.1 manages Spring Framework
7.1.1 ([System Requirements](https://docs.spring.io/spring-boot/system-requirements.html);
[Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1)).
Applications already on Boot 4.1 or 4.2 should track two kinds of change:

1. **Deprecations you should migrate away from now**: `RestTemplate` support,
   `TestRestTemplate`, Apache Pulsar support, old forwarded-header properties,
   `DisallowedFields` on `DataBinder`, `AllEncompassingFormHttpMessageConverter`.
2. **New capabilities worth adopting**: opt-in RFC 9457 error rendering for unhandled
   exceptions in Spring MVC,
   HTTP `QUERY`, `JdbcClient` batch updates, OpenTelemetry semantic conventions, shared
   OTLP configuration, faster executable-jar startup, image-based Buildpacks cache.

The mental model for this Bible: **pin Spring Boot 4.2.1 with Spring Framework 7.1.1 and
Java 25 LTS; replace deprecated HTTP client APIs; use the new defaults on purpose.**

## 2. How it works (deep dive)

### 2.1 Release facts and baselines

| Item | Value | Source |
|---|---|---|
| Spring Boot GA | 4.2.0, 19 November 2026 | [Spring blog](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now) |
| Spring Boot latest patch | 4.2.1, 18 December 2026 | [GitHub release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1) |
| Spring Framework | 7.1.0 required; 7.1.1 managed by Boot 4.2.1, 17 December 2026 | [System Requirements](https://docs.spring.io/spring-boot/system-requirements.html), [GitHub release](https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1) |
| Java | 17 minimum, compatible up to and including 27 | [System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) |
| Build tools | Gradle 8.14+ / 9.x; Maven 3.6.3+ | [System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) |
| Servlet containers | Tomcat 11.0.x, Jetty 12.1.x (Servlet 6.1) | [System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) |
| Native images | GraalVM 25 or above | [System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) |
| Framework 7.1 baselines | Jackson 3.1 LTS; Hibernate ORM 7.4; HtmlUnit 5.4 | [Framework 7.1 notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes) |

#### Patch releases (Spring Boot 4.2.1 and Spring Framework 7.1.1)

- **Spring Boot 4.2.1** is a bug-fix and dependency-upgrade release: its BOM upgrades
  Spring Framework to 7.1.1, Spring Security to 7.2.1, Spring Kafka to 4.2.1, Spring Data
  to 2026.1.1, Hibernate ORM to 7.4.18.Final, Jackson 3 to 3.1.9, and Tomcat to 11.0.30.
  Two behavior changes: gRPC reflection is no longer enabled by default (set
  `spring.grpc.server.reflection.enabled=true` to restore it), and
  `spring.grpc.server.inbound.message.max-size` / `inbound.metadata.max-size` accept `-1`
  for unlimited ([release notes](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1)).
- **Spring Framework 7.1.1** lowers the default web data-binding nesting depth to 5
  (still 100 for plain `DataBinder`/`BeanWrapper` and constructor binding) and rejects
  over-limit request parameters that match a target property with 400 instead of ignoring
  them or returning 500. Use `setMaxNestedPathDepth()` and
  `setMaxNestedConstructorDepth()` to raise the limits. It also adds Hibernate Validator
  9.2 `BeanProvider` support and `@ConcurrencyLimit` timeout support
  ([release notes](https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1);
  [Framework 7.1 notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).

### 2.2 Spring Boot 4.2.0 headline features

From the [announcement](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now)
and [release notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes):

- **AMQP 1.0 support.** `spring-boot-starter-amqp` now provides generic AMQP 1.0 support
  (Qpid ProtonJ2). RabbitMQ-tailored AMQP 1.0 is available via
  `spring-boot-starter-amqp-rabbitmq`. The old AMQP 0.9 module is now
  `spring-boot-module-rabbitmq` / `spring-boot-rabbitmq` with classes moved from
  `org.springframework.boot.amqp` to `org.springframework.boot.rabbitmq`; staying on
  AMQP 0.9 requires `spring-boot-starter-rabbitmq`.
- **Observability.** Opt in to stable OpenTelemetry semantic conventions with
  `management.observations.conventions=open-telemetry`. Share OTLP endpoint, headers, and
  compression across tracing/logging/metrics under `management.opentelemetry.otlp.*`
  (signal-specific properties still win). Baggage fields in
  `management.tracing.baggage.tag-fields` are added to spans when received with a request.
- **LDAP SSL bundles.** `spring.ldap.ssl.bundle` works for the auto-configured
  `LdapContextSource`; embedded LDAP requires an SSL bundle when SSL is enabled.
- **Faster executable jars.** Classes and resources are looked up directly in nested jars
  instead of opening a URL connection per lookup, reducing startup time and startup
  memory allocation.
- **Buildpacks.** Image-based build cache support; default builder is now
  `paketobuildpacks/ubuntu-resolute-builder` (Ubuntu 26.04).
- **WebFlux multipart limits.** New defaults: `max-disk-usage-per-part=1MB`,
  `max-parts=50` (previously unlimited).
- **Kafka.** Dedicated `KafkaAdmin` for template and listener via
  `spring.kafka.template.admin.*` and `spring.kafka.listener.admin.*`.
- **GraphQL.** Allowed HTTP methods configurable via `spring.graphql.http.methods` and
  `spring.graphql.http.sse.methods`; only `POST` by default.

### 2.3 Spring Framework 7.1 changes

#### New and noteworthy

- **Problem details for unhandled exceptions in Spring MVC (opt-in).** Spring MVC can
  render any unhandled exception as an RFC 9457 problem detail without a
  `@ControllerAdvice` that extends `ResponseEntityExceptionHandler`. This is **off by
  default**; enable it with `WebMvcConfigurer#configureProblemDetails` and
  `configurer.renderUnhandledExceptions(true)`. When enabled, `ErrorResponse`,
  `ResponseStatusException`, and `@ResponseStatus` exceptions keep their status and
  detail; framework exceptions get the same defaults as `ResponseEntityExceptionHandler`;
  any other exception returns a generic 500 and the exception message is never exposed.
  Type, title, and detail can be customized via `MessageSource`; browsers can get an HTML
  error page through `ErrorResponseViewResolver`.
- **HTTP `QUERY` (RFC 10008).** An idempotent HTTP method with a request body, between
  `GET` and `POST`. Framework 7.1 ships minimal support; no `@QueryMapping` annotation or
  DSL extensions yet.
- **Multipart read and write.** New `MultipartHttpMessageConverter` can write and read
  multipart payloads, so clients and `RestTestClient` can read multipart responses.
  `FormHttpMessageConverter` is dedicated to URL-encoded forms.
- **`JdbcClient` batch updates.** A fluent batch update API supersedes the basic
  `batchUpdate` on `JdbcTemplate`.
- **JPA 4.0 and Hibernate 8.0 support** (optional integration) while Hibernate ORM 7.4 is
  the baseline.
- **JsonUnit in `spring-test`.** JSON comparison supports JsonUnit in addition to
  JSONassert, which is no longer maintained.

#### Removed and breaking changes

- **`HandlerMappingIntrospector` removed.** No direct replacement; `DispatcherServlet`
  already performs CORS checks. A `CorsConfigurationSource` bean may now be absent. A
  `DefaultPreFlightRequestHandler` bean handles preflight requests early.
- **HTTP client timeouts.** A timeout of `0` now means "no timeout" consistently; negative
  timeouts and sub-millisecond durations that would truncate to `0` are rejected.
- **Stricter `MimeType`/`MediaType` parsing.** Duplicate parameters and parameters without
  a value are rejected; on the server an invalid `Accept` header returns HTTP 406; on the
  client an invalid `Content-Type` throws `InvalidMediaTypeException`.
- **Data binding nesting depth.** Web data binding now limits nesting depth: default 100 in
  7.1.0, and default 5 with a 400 response as of 7.1.1 (plain `DataBinder` and constructor
  binding stay at 100).
- **Static resources.** Configuring the classpath root (`classpath:` or `classpath:/`) as a
  static resource location now fails at startup.
- **`RestClient.Builder` converters.** The builder always starts from default converters;
  use `disableDefaults()` if you really want a minimal set.
- **JAXB converters.** Server-side `HttpMessageConverters` no longer auto-detect JAXB
  converters; `RestTemplate` and `RestClient` still do.
- **`PropertySource.toString()`** now prints concise output independent of log level.

### 2.4 Deprecations to act on

| Deprecated | Since | Replacement |
|---|---|---|
| `RestTemplate` and related types | Framework 7.1 (removal planned for 8.0) | `RestClient` |
| Boot `RestTemplateBuilder`, `RestTemplateCustomizer`, `TestRestTemplate` | Boot 4.2.0 | `RestClient.Builder`, `RestClientCustomizer`, `RestTestClient` |
| Apache Pulsar support in Boot | Boot 4.2.0 | Apache Pulsar Spring project |
| `server.forward-headers-strategy` | Boot 4.2.0 | `server.request.header.forwarded.strategy` (`web-server`, `framework`, `none`) |
| Default constructors of `ForwardedHeaderFilter` / `ForwardedHeaderTransformer` | Framework 7.1 | Constructor with boolean: "Forwarded" vs "X-Forwarded-*" |
| `AllEncompassingFormHttpMessageConverter` | Framework 7.1 | `MultipartHttpMessageConverter` |
| `DataBinder#setDisallowedFields` | Framework 7.1 | Constructor binding / input model / `allowedFields` |
| Apache Derby support | Framework 7.1 | Another database |
| `PropertyAccessorUtils` | Framework 7.1 | `PropertyPath` |
| `spring-boot-starter-web` | Boot 4.x | `spring-boot-starter-webmvc` |
| Tomcat `server.tomcat.use-relative-redirects` etc. | Boot 4.2.0 | `server.tomcat.servlet.*` equivalents |

Sources: [Boot 4.2 release notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes),
[Framework 7.1 release notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes),
[Boot build systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html).

## 3. Modern usage (Java 25 LTS / Spring Boot 4.2)

### 3.1 Gradle setup (Kotlin DSL)

```kotlin
plugins {
    java
    id("org.springframework.boot") version "4.2.1"
}

java {
    toolchain { languageVersion = JavaLanguageVersion.of(25) }
}

repositories { mavenCentral() }

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
```

Use `spring-boot-starter-webmvc`, not the deprecated `spring-boot-starter-web`; the 4.2.1
BOM manages Spring Framework 7.1.1.

### 3.2 Replace `RestTemplate` with `RestClient`

```java
RestClient client = RestClient.builder()
        .baseUrl("https://inventory.example.internal")
        .build();

Item item = client.get()
        .uri("/items/{id}", id)
        .retrieve()
        .body(Item.class);
```

In tests, use `RestTestClient` instead of `TestRestTemplate`.

### 3.3 Opt in to problem details for unhandled exceptions

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureProblemDetails(ProblemDetailsConfigurer configurer) {
        configurer.renderUnhandledExceptions(true);
    }
}
```

Without this configuration, unhandled exceptions keep the previous behavior. With it
enabled, throw a typed exception that implements `ErrorResponse`, or annotate with
`@ResponseStatus(code = HttpStatus.NOT_FOUND, reason = "Item not found")`, and Spring MVC
renders RFC 9457 JSON without a custom `@ControllerAdvice`. Never leak raw exception
messages: the default for unknown exceptions is a generic 500.

### 3.4 Choose forwarded-header naming explicitly

```yaml
server:
  request:
    header:
      forwarded:
        strategy: framework
        naming: x-forwarded   # default in Boot; use rfc-7239 for the standard "Forwarded" header
```

Boot uses `X-Forwarded-*` by default. Setting both the old
`server.forward-headers-strategy` and the new property fails startup.

## 4. What changed, deprecated, or removed

See the tables in sections 2.3 and 2.4. Key removals in this line: Spring Framework 7.1
removes `HandlerMappingIntrospector`; Boot 4.2 keeps `RestTemplate` classes but marks all
support deprecated and targets removal in Framework 8.0 (not yet scheduled); Boot 4.2
moves AMQP 0.9 classes to the `rabbitmq` namespace and gives the `amqp` starter a new
meaning (AMQP 1.0).

## 5. Alternatives and trade-offs

| Decision | Option A | Option B | Guidance |
|---|---|---|---|
| HTTP client | `RestClient` (synchronous, fluent) | `WebClient` (reactive) | `RestClient` for blocking backend services; `WebClient` only when the stack is already reactive. Avoid new `RestTemplate` code. |
| Error responses | Opt-in problem details for unhandled exceptions (`renderUnhandledExceptions(true)`) | Custom `@ControllerAdvice` extending `ResponseEntityExceptionHandler` | Enable the opt-in for uniform RFC 9457 errors; add advice only for domain-specific mapping. |
| AMQP client | `spring-boot-starter-amqp` (generic AMQP 1.0) | `spring-boot-starter-rabbitmq` (RabbitMQ AMQP 0.9) | Choose by broker protocol. Existing RabbitMQ 0.9 apps must move to `spring-boot-starter-rabbitmq`. |
| Telemetry names | Boot default names | `open-telemetry` semantic conventions | Opt in if dashboards use OTel conventions; some Boot customization properties stop affecting names. |
| Buildpacks builder | Ubuntu Resolute default | Explicit builder / run image | Check run-image compatibility; old stack-ID checks are gone. |

## 6. Decision guide

- **New service:** Boot 4.2.1 (Framework 7.1.1), Java 25 LTS,
  `spring-boot-starter-webmvc`, `RestClient`, problem details, OTel conventions if your
  platform uses them.
- **Upgrading 4.1 → 4.2:** fix `RestTemplate` deprecations, check forwarded headers,
  embedded LDAP SSL, WebFlux multipart limits, Micrometer `Jvm*MeterConventions` renames,
  and Pulsar if used.
- **Upgrading 3.x → 4.2:** also account for Boot 4 starter renames
  (`spring-boot-starter-webmvc`), Jackson 3 (`tools.jackson`), Spring Framework 7
  baseline changes, and removed `@MockBean`-era APIs. See the migration chapter
  (`02.migration-spring-boot-3-to-4`).
- **Need HTTP QUERY:** use Framework 7.1 support; remember it is new and minimal.

## 7. Production checklist

- [ ] Pin Spring Boot `4.2.1` and Spring Framework `7.1.1`; verify with `./gradlew dependencies`.
- [ ] Run on Java 25 LTS (supported range is Java 17–27).
- [ ] Replace `RestTemplateBuilder`/`RestTemplate`/`TestRestTemplate` usage with `RestClient`/`RestTestClient`.
- [ ] Use `spring-boot-starter-webmvc` and `spring-boot-starter-webmvc-test`.
- [ ] Decide forwarded-header naming explicitly and remove the old property.
- [ ] Check max data-binding nesting depth (100 in 7.1.0; web binding 5 with 400 and constructor binding 100 in 7.1.1).
- [ ] If you rely on gRPC reflection, set `spring.grpc.server.reflection.enabled=true` (off by default in 4.2.1).
- [ ] Check WebFlux multipart limits if clients upload large files.
- [ ] Audit static resource locations for `classpath:` / `classpath:/`.
- [ ] Verify custom `RestClient.Builder` code still expects default converters.
- [ ] If using RabbitMQ AMQP 0.9, switch to `spring-boot-starter-rabbitmq`.
- [ ] Re-check dashboards/metric names if enabling OpenTelemetry conventions.
- [ ] Review the Boot 4.2 deprecations list in CI warnings.

## 8. Pitfalls

- **Thinking `RestTemplate` is removed in 4.2.** It is deprecated; removal is planned for
  Framework 8.0. Migrate anyway.
- **Old starter name.** `spring-boot-starter-web` is deprecated in favor of
  `spring-boot-starter-webmvc`; old tutorials use the old name.
- **Setting `0` timeout thinking it means immediate failure.** In Framework 7.1, `0` means
  no timeout; negatives are rejected.
- **Keeping a broad `DataBinder#setDisallowedFields`.** Deprecated; use constructor binding
  or `allowedFields`.
- **Expecting problem details for unhandled exceptions without configuration.** It is
  opt-in via `WebMvcConfigurer#configureProblemDetails`; with it enabled, unknown
  exceptions return a generic 500 and never expose the exception message.
- **Forgetting the AMQP starter changed meaning.** `spring-boot-starter-amqp` is now AMQP
  1.0; RabbitMQ 0.9 code breaks without `spring-boot-starter-rabbitmq`.
- **Using `management.observations.http.server.requests.name` with OTel conventions.**
  Those Boot-specific naming properties no longer take effect when OTel conventions are on.
- **Assuming classpath root static resource works.** It now fails startup.

## 9. Verified example

Path: `code/spring-boot-4-2-overview/`

- `BibleApplication.java` — `@SpringBootApplication` entry point.
- `GreetingController.java` — `@RestController` with a record return value and
  `@GetMapping("/api/hello/{name}")`.
- `GreetingControllerTest.java` — standalone `MockMvc` test asserting JSON fields.

Build (run on 2026-12-22 with Temurin 25.0.5.1 and Gradle 9.9.4; `dependencies`
resolves Spring Boot 4.2.1 and Spring Framework 7.1.1):

```bash
cd code/spring-boot-4-2-overview
./gradlew build      # BUILD SUCCESSFUL — bootJar built, 1 test passes
```

## 10. Self-check

1. Which Spring Framework version does Spring Boot 4.2 require, which version does 4.2.1
   manage, and which Java versions are supported?
2. What replaces `RestTemplate` and `TestRestTemplate`, and when is removal planned?
3. Which starter do you use for a new Spring MVC application in Boot 4.2?
4. What does `spring-boot-starter-amqp` provide in Boot 4.2, and what should an existing
   RabbitMQ 0.9 app use?
5. How do you opt in to problem detail rendering for unhandled exceptions in Spring MVC,
   and what happens to an unknown exception's message?
6. What is HTTP `QUERY`, and which RFC defines it?
7. What changed about `0` timeouts and invalid `Content-Type` headers in Framework 7.1?
8. Which property opts into OpenTelemetry semantic conventions?
9. Name three Framework 7.1 removals or breaking changes.
10. What is the new default web data-binding nesting-depth limit in 7.1.1, and what is it
    for constructor binding?
11. Which gRPC behavior changed in Spring Boot 4.2.1?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) | official | Version requirements | 2026-12-22 |
| 2 | [Spring Boot 4.2.0 announcement](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now) | official | Release post | 2026-12-17 |
| 2a | [Spring Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1) | official | Attention Required, Bug Fixes, Dependency Upgrades | 2026-12-22 |
| 3 | [Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes) | official | Upgrading, New and Noteworthy, Deprecations | 2026-12-17 |
| 4 | [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes) | official | Baselines, Removed, Breaking, Deprecations, New, 7.1.1 fixes | 2026-12-22 |
| 4a | [Spring Framework 7.1.1 release](https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1) | official | New Features, Bug Fixes | 2026-12-22 |
| 5 | [Spring Boot 4.2 Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html) | official | Starters | 2026-12-17 |
| 5a | [Spring Framework 7.1 Error Responses](https://docs.spring.io/spring/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html) | official | Problem details opt-in | 2026-12-17 |
| 6 | [Modularizing Spring Boot](https://spring.io/blog/2025/10/28/modularizing-spring-boot) | official | Starter renaming | 2026-12-17 |
| 7 | Maven Central metadata and BOM POM (`spring-boot-starter-parent`, `spring-core`, `spring-boot-dependencies:4.2.1`) | official | release 4.2.1 / Framework 7.1.1 | 2026-12-22 |
| 8 | Research packet `sources/excerpts/02-spring-7-1-boot-4-2-overview.md` | internal | full excerpts (updated 2026-12-22) | 2026-12-22 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-17: research packet and draft authored; verified example built and tested.
- 2026-12-17: independent verification passed after fixing problem-details opt-in wording;
  status set to verified (`meta/verifications/02-spring-7-1-boot-4-2-overview.md`).
- 2026-12-22: refreshed pins to Spring Boot 4.2.1 / Spring Framework 7.1.1, added patch
  release notes, updated the Gradle example and test, and rebuilt it.
