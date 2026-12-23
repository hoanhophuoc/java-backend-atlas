---
id: 02.spring-7-1-boot-4-2-overview
title: "Spring Framework 7.1.1 and Spring Boot 4.2.1: Capabilities and Architecture"
part: 02-spring-boot-4-2
chapter: 1
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
sources:
  - id: spring-boot-system-requirements
    type: official
    locator: "Version requirements"
    url: "https://docs.spring.io/spring-boot/system-requirements.html"
  - id: spring-boot-4-2-announcement
    type: official
    locator: "Release post; AMQP 1.0; observability; Buildpacks"
    url: "https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now"
  - id: spring-boot-4-2-release-notes
    type: official
    locator: "New and Noteworthy"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes"
  - id: spring-boot-4-2-1-release-notes
    type: official
    locator: "Attention Required; Bug Fixes; Dependency Upgrades"
    url: "https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1"
  - id: spring-framework-7-1-release-notes
    type: official
    locator: "New and Noteworthy; Baselines"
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
    locator: "Starter organization"
    url: "https://spring.io/blog/2025/10/28/modularizing-spring-boot"
prerequisites: []
related: []
tags:
  - spring-boot
  - spring-framework
  - architecture
---

# Spring Framework 7.1.1 and Spring Boot 4.2.1: Capabilities and Architecture

> **TL;DR** — Spring Boot 4.2.1 (18 December 2026) manages Spring Framework 7.1.1
> (17 December 2026). The stack requires Java 17 or later and supports Java 17 through
> 27; this Bible pins Java 27. Build services with `spring-boot-starter-webmvc`,
> `RestClient`, `RestTestClient`, RFC 9457 problem details, HTTP `QUERY`, Jackson 3,
> and Jakarta EE 11. Spring Boot 4.2.1 also provides generic AMQP 1.0 through
> `spring-boot-starter-amqp`, opt-in OpenTelemetry semantic conventions, shared OTLP
> settings, faster executable-jar startup, and updated gRPC defaults
> ([System Requirements](https://docs.spring.io/spring-boot/system-requirements.html);
> [Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1)).

## 1. Why it matters / mental model

Spring Boot 4.2.1 is the current Spring Boot 4.2.1 patch line on Spring Framework 7.1.1,
Jakarta EE 11, and Jackson 3. The platform model has three layers:

1. **Boot auto-configuration and starters** select and wire libraries from the 4.2.1
   BOM (`spring-boot-dependencies`).
2. **Spring Framework 7.1.1** provides the IoC container, web MVC, REST client,
   validation integration, and testing infrastructure.
3. **The JVM** is Java 27, the upper supported version for Boot 4.2.1.

The mental model for this volume: **pin Spring Boot 4.2.1, Spring Framework 7.1.1,
and Java 27; use the modular starter names and current HTTP client, error, and
observability APIs on purpose.** Spring Boot 4.2.1 supports Java 17 through Java 27,
so a team can run on Java 27 without changing the Boot line
([System Requirements](https://docs.spring.io/spring-boot/system-requirements.html)).

| Item | Current value | Source |
|---|---|---|
| Spring Boot | 4.2.1 (18 December 2026) | [GitHub release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1) |
| Spring Framework | 7.1.1 (17 December 2026), managed by Boot 4.2.1 | [System Requirements](https://docs.spring.io/spring-boot/system-requirements.html), [GitHub release](https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1) |
| Java | 17 minimum, supported through 27; this Bible uses 27 | [System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) |
| Build tools | Gradle 8.14+ / 9.x; Maven 3.6.3+ | [System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) |
| Servlet containers | Tomcat 11.0.x, Jetty 12.1.x (Servlet 6.1) | [System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) |
| Native images | GraalVM 25 or above | [System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) |
| Framework 7.1 baselines | Jackson 3.1 LTS; Hibernate ORM 7.4; HtmlUnit 5.4 | [Framework 7.1 notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes) |

## 2. How it works (deep dive)

### 2.1 Current dependency baseline in Spring Boot 4.2.1

The 4.2.1 BOM manages Spring Framework 7.1.1, Spring Security 7.2.1, Spring Kafka 4.2.1,
Spring Data 2026.1.1, Hibernate ORM 7.4.18.Final, Jackson 3.1.9, and Tomcat 11.0.30
([Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1)).
Use the BOM for version alignment and let Boot select compatible library versions:

```kotlin
dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
}
```

Starter modules are organized by technology: `spring-boot-starter-webmvc` for Servlet
MVC, focused `spring-boot-starter-<technology>` modules, and matching test modules such
as `spring-boot-starter-webmvc-test`
([Spring Boot 4.2: Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html);
[Modularizing Spring Boot](https://spring.io/blog/2025/10/28/modularizing-spring-boot)).

### 2.2 Web MVC, REST clients, and error responses

**`RestClient` is the synchronous HTTP client.** It uses a fluent builder and
`retrieve()` exchange API:

```java
RestClient client = RestClient.builder()
        .baseUrl("https://inventory.example.internal")
        .build();

Item item = client.get()
        .uri("/items/{id}", id)
        .retrieve()
        .body(Item.class);
```

Use `RestTestClient` in tests and `WebClient` only in reactive stacks
([Spring Framework 7.1 notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).
`RestClient.Builder` always starts from default converters; call `disableDefaults()`
only when you intentionally want a minimal converter set.

**Problem details for unhandled exceptions are opt-in.** Enable them with
`WebMvcConfigurer#configureProblemDetails` and
`configurer.renderUnhandledExceptions(true)`. `ErrorResponse`,
`ResponseStatusException`, and `@ResponseStatus` exceptions keep their status and
detail; framework exceptions use the same defaults as
`ResponseEntityExceptionHandler`, and unknown exceptions return a generic 500 without
exposing the exception message. Type, title, and detail can be customized through
`MessageSource`; `ErrorResponseViewResolver` renders HTML error pages for browsers
([Spring Framework 7.1 notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).

**HTTP `QUERY` (RFC 10008)** is supported as a minimal idempotent method with a request
body between `GET` and `POST`; Framework 7.1.1 provides no `@QueryMapping` annotation
or DSL extension yet ([Framework 7.1 notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).

**Multipart uses `MultipartHttpMessageConverter`.** It reads and writes multipart
payloads, so clients and `RestTestClient` can read multipart responses.
`FormHttpMessageConverter` handles URL-encoded forms.

**Forwarded headers use explicit naming.** Configure `server.request.header.forwarded.*`:

```yaml
server:
  request:
    header:
      forwarded:
        strategy: framework
        naming: x-forwarded   # or rfc-7239 for the standard Forwarded header
```

**HTTP client timeouts:** `0` means no timeout; negative values and sub-millisecond
durations that truncate to `0` are rejected. **Media type parsing** rejects duplicate
parameters and parameters without values: an invalid `Accept` returns HTTP 406, and an
invalid client `Content-Type` throws `InvalidMediaTypeException`
([Framework 7.1 notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).

**Data binding depth:** Framework 7.1.1 sets default web data-binding nesting depth to
5 and rejects over-limit request parameters that match a target property with HTTP 400.
Plain `DataBinder`, `BeanWrapper`, and constructor binding use a limit of 100; raise
limits with `setMaxNestedPathDepth()` and `setMaxNestedConstructorDepth()`
([Framework 7.1.1 release](https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1)).

### 2.3 Messaging, observability, data, and build capabilities

- **AMQP 1.0.** `spring-boot-starter-amqp` provides generic AMQP 1.0 support
  (Qpid ProtonJ2). RabbitMQ-tailored AMQP 1.0 uses
  `spring-boot-starter-amqp-rabbitmq`; RabbitMQ AMQP 0.9 uses
  `spring-boot-starter-rabbitmq`, with modules under the `rabbitmq` namespace
  ([Boot 4.2.1 announcement](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now)).
- **Observability.** Opt in to stable OpenTelemetry semantic conventions with
  `management.observations.conventions=open-telemetry`. Share OTLP endpoint, headers,
  and compression through `management.opentelemetry.otlp.*` (signal-specific properties
  win). Baggage fields in `management.tracing.baggage.tag-fields` are added to spans
  when received with a request
  ([Boot 4.2.1 announcement](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now)).
- **LDAP SSL bundles.** `spring.ldap.ssl.bundle` applies to auto-configured
  `LdapContextSource`; embedded LDAP requires an SSL bundle when SSL is enabled.
- **Faster executable jars.** Classes and resources are looked up directly in nested
  jars instead of opening a URL connection per lookup, reducing startup time and startup
  memory allocation.
- **Buildpacks.** Image-based build cache is supported; the default builder is
  `paketobuildpacks/ubuntu-resolute-builder` (Ubuntu 26.04).
- **WebFlux multipart limits.** Defaults are `max-disk-usage-per-part=1MB` and
  `max-parts=50`.
- **Kafka.** Dedicated `KafkaAdmin` for template and listener through
  `spring.kafka.template.admin.*` and `spring.kafka.listener.admin.*`.
- **GraphQL.** HTTP methods are configurable through `spring.graphql.http.methods` and
  `spring.graphql.http.sse.methods`; the default is `POST` only.
- **gRPC in Boot 4.2.1.** Reflection is disabled by default; enable it with
  `spring.grpc.server.reflection.enabled=true`. Message and metadata size limits accept
  `-1` for unlimited
  ([Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1)).
- **`JdbcClient` batch updates.** A fluent batch update API complements
  `JdbcTemplate` ([Framework 7.1 notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).

## 3. Modern usage (Java 27 / Spring Framework 7.1.1 / Spring Boot 4.2.1)

### 3.1 Gradle setup (Kotlin DSL)

```kotlin
plugins {
    java
    id("org.springframework.boot") version "4.2.1"
}

java {
    toolchain { languageVersion = JavaLanguageVersion.of(27) }
}

repositories { mavenCentral() }

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
```

### 3.2 Use `RestClient`

```java
RestClient client = RestClient.builder()
        .baseUrl("https://inventory.example.internal")
        .build();

Item item = client.get()
        .uri("/items/{id}", id)
        .retrieve()
        .body(Item.class);
```

### 3.3 Enable RFC 9457 problem details for unhandled exceptions

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureProblemDetails(ProblemDetailsConfigurer configurer) {
        configurer.renderUnhandledExceptions(true);
    }
}
```

Throw a typed exception that implements `ErrorResponse`, or annotate with
`@ResponseStatus(code = HttpStatus.NOT_FOUND, reason = "Item not found")`, and Spring
MVC renders RFC 9457 JSON without a custom `@ControllerAdvice`.

### 3.4 Configure forwarded headers and telemetry conventions

```yaml
server:
  request:
    header:
      forwarded:
        strategy: framework
        naming: x-forwarded
management:
  observations:
    conventions: open-telemetry
  opentelemetry:
    otlp:
      endpoint: http://collector:4317
```

## 4. Latest capabilities in Spring Boot 4.2.1 / Spring Framework 7.1.1

| Capability | Current API / module | What it provides |
|---|---|---|
| Modular web starter | `spring-boot-starter-webmvc` | Servlet MVC, JSON with Jackson 3, validation integration, embedded Tomcat |
| Synchronous HTTP client | `RestClient`, `RestClient.Builder` | Fluent client with default converters and typed responses |
| HTTP test client | `RestTestClient` | Server-side and mock-transport tests for REST endpoints and clients |
| RFC 9457 errors | `WebMvcConfigurer#configureProblemDetails`, `ProblemDetail`, `ErrorResponse` | Opt-in problem details for unhandled exceptions without custom advice |
| HTTP `QUERY` | Spring MVC / `RestClient` support for RFC 10008 | Idempotent method with a request body |
| Multipart messages | `MultipartHttpMessageConverter` | Read and write multipart payloads |
| Forwarded headers | `server.request.header.forwarded.*` | Explicit `x-forwarded` or RFC 7239 naming |
| HTTP client timeouts | `RestClient` timeout settings | `0` means no timeout; invalid values fail fast |
| Data-binding limits | `setMaxNestedPathDepth()`, `setMaxNestedConstructorDepth()` | Bounded web binding with 400 responses for over-limit input |
| Messaging | `spring-boot-starter-amqp`, `spring-boot-starter-amqp-rabbitmq`, `spring-boot-starter-rabbitmq` | Generic AMQP 1.0, RabbitMQ AMQP 1.0, and RabbitMQ AMQP 0.9 starters |
| Observability | `management.observations.conventions=open-telemetry`, `management.opentelemetry.otlp.*` | OTel semantic conventions and shared OTLP configuration |
| JDBC batch | `JdbcClient` batch update | Fluent batch operations |
| gRPC | `spring.grpc.server.reflection.enabled`, message/metadata size limits | Explicit reflection and size configuration |
| Buildpacks | `paketobuildpacks/ubuntu-resolute-builder`, image-based cache | Current default builder and faster image builds |

## 5. Alternatives and trade-offs

| Decision | Option A | Option B | Guidance |
|---|---|---|---|
| HTTP client | `RestClient` (synchronous, fluent) | `WebClient` (reactive) | Use `RestClient` for blocking services; use `WebClient` when the stack is reactive. |
| Error responses | Opt-in problem details for unhandled exceptions | Custom `@ControllerAdvice` extending `ResponseEntityExceptionHandler` | Enable the opt-in for uniform RFC 9457 errors; add advice for domain mapping. |
| AMQP client | `spring-boot-starter-amqp` (generic AMQP 1.0) | `spring-boot-starter-rabbitmq` (RabbitMQ AMQP 0.9) | Choose by broker protocol. |
| Telemetry names | Boot default names | `open-telemetry` semantic conventions | Opt in when dashboards and alerts use OTel conventions. |
| Buildpacks builder | Ubuntu Resolute default | Explicit builder / run image | Check image compatibility when pinning a builder. |

## 6. Decision guide

- **New service:** Spring Boot 4.2.1, Spring Framework 7.1.1, Java 27,
  `spring-boot-starter-webmvc`, `RestClient`, problem details, and OTel conventions if
  your platform uses them.
- **Blocking service-to-service calls:** `RestClient` with a base URL, timeouts, and
  `RestTestClient` tests.
- **Uniform API errors:** enable `renderUnhandledExceptions(true)` and implement
  `ErrorResponse` on domain exceptions; add `@ControllerAdvice` for custom mapping.
- **Messaging:** pick the starter that matches the broker protocol: generic AMQP 1.0
  (`amqp`), RabbitMQ AMQP 1.0 (`amqp-rabbitmq`), or RabbitMQ AMQP 0.9 (`rabbitmq`).
- **Observability:** keep Boot default names unless your platform standardizes on
  OpenTelemetry semantic conventions.

## 7. Production checklist

- [ ] Pin Spring Boot `4.2.1` and Spring Framework `7.1.1`; verify with `./gradlew dependencies`.
- [ ] Build and run on Java 27 (`java.toolchain` pinned).
- [ ] Use `spring-boot-starter-webmvc` and `spring-boot-starter-webmvc-test`.
- [ ] Use `RestClient` and `RestTestClient`; configure explicit connect/read timeouts.
- [ ] Configure forwarded-header naming (`server.request.header.forwarded.*`) for proxies.
- [ ] Decide whether web data-binding nesting limits need raising; keep the default 5 unless required.
- [ ] If clients upload large multipart payloads, raise WebFlux multipart limits deliberately.
- [ ] Enable gRPC reflection explicitly only where needed; set message/metadata size limits.
- [ ] Verify static resource locations do not use the classpath root.
- [ ] Re-check dashboards and metric names when enabling OpenTelemetry conventions.

## 8. Pitfalls

- **Setting a `0` timeout expecting immediate failure.** In Framework 7.1, `0` means no
  timeout; negative values are rejected.
- **Expecting problem details for unhandled exceptions without configuration.** Enable
  it through `WebMvcConfigurer#configureProblemDetails`; unknown exceptions return a
  generic 500 and never expose the exception message.
- **Mixing AMQP starters.** `spring-boot-starter-amqp` is generic AMQP 1.0;
  RabbitMQ AMQP 0.9 code needs `spring-boot-starter-rabbitmq`.
- **Using Boot-specific observation naming with OTel conventions.** Those properties do
  not affect names when `management.observations.conventions=open-telemetry`.
- **Assuming classpath root is a valid static resource location.** Configuring
  `classpath:` or `classpath:/` fails at startup.
- **Leaving gRPC reflection disabled and expecting server reflection.** Boot 4.2.1 disables
  reflection by default; enable `spring.grpc.server.reflection.enabled=true`.

## 9. Verified example

Path: `code/spring-boot-4-2-overview/`

- `BibleApplication.java` — `@SpringBootApplication` entry point.
- `GreetingController.java` — `@RestController` with a record return value and
  `@GetMapping("/api/hello/{name}")`.
- `GreetingControllerTest.java` — standalone `MockMvc` test asserting JSON fields.

Build (run with the Java 27 toolchain and Gradle 9.9.4; `dependencies` resolves Spring
Boot 4.2.1 and Spring Framework 7.1.1):

```bash
cd code/spring-boot-4-2-overview
./gradlew build      # BUILD SUCCESSFUL — bootJar built, 1 test passes
```

## 10. Self-check

1. Which Spring Framework version does Spring Boot 4.2.1 manage, and which Java versions
   are supported?
2. Which starter do you use for a new Spring MVC application in Spring Boot 4.2.1?
3. How do you create a synchronous HTTP client with `RestClient`?
4. How do you opt in to problem detail rendering for unhandled exceptions in Spring MVC,
   and what happens to an unknown exception's message?
5. What is HTTP `QUERY`, and which RFC defines it?
6. What does a `0` timeout mean in Framework 7.1.1, and which values are rejected?
7. Which property opts into OpenTelemetry semantic conventions, and where do shared OTLP
   settings live?
8. Which starter provides generic AMQP 1.0, and which starter provides RabbitMQ AMQP 0.9?
9. What is the default web data-binding nesting-depth limit in Framework 7.1.1, and what
   is it for constructor binding?
10. Which gRPC behavior is disabled by default in Spring Boot 4.2.1, and how do you enable it?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) | official | Version requirements | 2026-12-23 |
| 2 | [Spring Boot 4.2.0 announcement](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now) | official | Release post; AMQP 1.0; observability; Buildpacks | 2026-12-23 |
| 2a | [Spring Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1) | official | Attention Required, Bug Fixes, Dependency Upgrades | 2026-12-23 |
| 3 | [Spring Boot 4.2.1 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes) | official | New and Noteworthy | 2026-12-23 |
| 4 | [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes) | official | Baselines; New and Noteworthy | 2026-12-23 |
| 4a | [Spring Framework 7.1.1 release](https://github.com/spring-projects/spring-framework/releases/tag/v7.1.1) | official | New Features, Bug Fixes | 2026-12-23 |
| 5 | [Spring Boot 4.2.1 Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html) | official | Starters | 2026-12-23 |
| 5a | [Spring Framework 7.1 Error Responses](https://docs.spring.io/spring/reference/7.1/web/webmvc/mvc-ann-rest-exceptions.html) | official | Problem details opt-in | 2026-12-23 |
| 6 | [Modularizing Spring Boot](https://spring.io/blog/2025/10/28/modularizing-spring-boot) | official | Starter organization | 2026-12-23 |
| 7 | Maven Central metadata and BOM POM (`spring-boot-starter-parent`, `spring-core`, `spring-boot-dependencies:4.2.1`) | official | release 4.2.1 / Framework 7.1.1 | 2026-12-23 |
| 8 | Research packet `sources/excerpts/02-spring-7-1-boot-4-2-overview.md` | internal | full excerpts (updated 2026-12-23) | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-17: research packet and draft authored; verified example built and tested.
- 2026-12-17: independent verification passed; status set to verified
  (`meta/verifications/02-spring-7-1-boot-4-2-overview.md`).
- 2026-12-22: refreshed pins to Spring Boot 4.2.1 / Spring Framework 7.1.1 and rebuilt the example.
- 2026-12-23: updated to Java 27 and latest-only coverage; updated capabilities and sources for re-verification.
