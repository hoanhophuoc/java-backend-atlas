---
id: 11.micrometer-and-opentelemetry
title: Micrometer and OpenTelemetry in Spring Boot 4.2.1
part: 11-observability-jvm
chapter: 2
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  micrometer: "1.18.1"
  micrometer-tracing: "1.8.1"
  opentelemetry: "1.68.0"
sources:
  - id: micrometer-concepts
    type: official
    locator: "Micrometer: Concepts"
    url: "https://docs.micrometer.io/micrometer/reference/concepts.html"
  - id: micrometer-meters
    type: official
    locator: "Micrometer: Meters"
    url: "https://docs.micrometer.io/micrometer/reference/concepts/meters.html"
  - id: micrometer-naming
    type: official
    locator: "Micrometer: Naming Meters"
    url: "https://docs.micrometer.io/micrometer/reference/concepts/naming.html"
  - id: micrometer-observation
    type: official
    locator: "Micrometer: Observation"
    url: "https://docs.micrometer.io/micrometer/reference/observation.html"
  - id: micrometer-prometheus
    type: official
    locator: "Micrometer: Prometheus"
    url: "https://docs.micrometer.io/micrometer/reference/implementations/prometheus.html"
  - id: micrometer-otlp
    type: official
    locator: "Micrometer: OTLP"
    url: "https://docs.micrometer.io/micrometer/reference/implementations/otlp.html"
  - id: micrometer-tracing
    type: official
    locator: "Micrometer Tracing Reference"
    url: "https://docs.micrometer.io/tracing/reference/"
  - id: spring-boot-4-2-metrics
    type: official
    locator: "Spring Boot 4.2: Metrics"
    url: "https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html"
  - id: spring-boot-4-2-observability
    type: official
    locator: "Spring Boot 4.2: Observability"
    url: "https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html"
  - id: spring-boot-4-2-tracing
    type: official
    locator: "Spring Boot 4.2: Tracing"
    url: "https://docs.spring.io/spring-boot/4.2/reference/actuator/tracing.html"
  - id: spring-boot-4-2-logging
    type: official
    locator: "Spring Boot 4.2: Logging"
    url: "https://docs.spring.io/spring-boot/4.2/reference/features/logging.html"
  - id: opentelemetry-collector
    type: official
    locator: "OpenTelemetry: Collector"
    url: "https://opentelemetry.io/docs/collector/"
  - id: opentelemetry-collector-architecture
    type: official
    locator: "OpenTelemetry: Collector Architecture"
    url: "https://opentelemetry.io/docs/collector/architecture/"
  - id: opentelemetry-semantic-conventions
    type: official
    locator: "OpenTelemetry: Semantic Conventions"
    url: "https://opentelemetry.io/docs/concepts/semantic-conventions/"
  - id: opentelemetry-java
    type: official
    locator: "OpenTelemetry Java documentation"
    url: "https://opentelemetry.io/docs/languages/java/"
  - id: packet-11-micrometer-and-opentelemetry
    type: internal
    locator: "sources/excerpts/11-micrometer-and-opentelemetry.md"
prerequisites:
  - 11.observability-pillars
related:
  - 11.observability-pillars
  - 11.slo-alerting-and-runbooks
tags:
  - observability
  - micrometer
  - opentelemetry
  - spring-boot
  - metrics
  - tracing
---

# Micrometer and OpenTelemetry in Spring Boot 4.2.1

> **TL;DR.** Micrometer provides the application-facing instrumentation API: `MeterRegistry` owns meters, `Observation` instruments a unit of work once, and handlers produce metrics and traces [Micrometer: Concepts](https://docs.micrometer.io/micrometer/reference/concepts.html), [Micrometer: Observation](https://docs.micrometer.io/micrometer/reference/observation.html). Micrometer Tracing bridges observations to tracer libraries, including OpenTelemetry, through a span per observation [Micrometer Tracing Reference](https://docs.micrometer.io/tracing/reference/). Spring Boot 4.2.1 auto-configures a composite `MeterRegistry`, exposes `/actuator/metrics` and `/actuator/prometheus`, and provides `spring-boot-starter-opentelemetry` with OTLP export [Spring Boot 4.2: Metrics](https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html), [Spring Boot 4.2: Observability](https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html).

## 1. Why it matters / mental model

Observability code should be written once and routed to the backend through configuration. Micrometer is that instrumentation layer for the JVM: application code creates meters and observations, while registry implementations export data to Prometheus, OTLP, and other systems. OpenTelemetry supplies the vendor-neutral telemetry model, context propagation, and collector pipeline that carry traces, metrics, and logs across services [OpenTelemetry: Collector](https://opentelemetry.io/docs/collector/), [OpenTelemetry Java documentation](https://opentelemetry.io/docs/languages/java/).

The mental model in this chapter:

1. **MeterRegistry** owns meters identified by name and tags [Micrometer: Concepts](https://docs.micrometer.io/micrometer/reference/concepts.html).
2. **Observation** wraps a unit of work; registered handlers attach metrics, spans, and other behavior [Micrometer: Observation](https://docs.micrometer.io/micrometer/reference/observation.html).
3. **Tracing bridge** turns an observation into a span using a tracer implementation; OpenTelemetry propagates trace context over HTTP and messaging [Micrometer Tracing Reference](https://docs.micrometer.io/tracing/reference/).
4. **Registries and exporters** send data to `/actuator/prometheus`, an OTLP endpoint, or a collector [Spring Boot 4.2: Metrics](https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html), [Micrometer: OTLP](https://docs.micrometer.io/micrometer/reference/implementations/otlp.html).

Learning outcomes:

- create bounded counters, gauges, and timers with Micrometer;
- instrument a service with `Observation` and `ObservationRegistry`;
- configure Spring Boot tracing, sampling, and W3C propagation;
- choose between Prometheus scraping and OTLP export;
- shape a collector pipeline for traces, metrics, and logs.

## 2. How it works (deep dive)

**Registries, names, and tags.** A `MeterRegistry` creates and holds meters; each meter has a name and dimensions expressed as tags [Micrometer: Concepts](https://docs.micrometer.io/micrometer/reference/concepts.html). Meter names follow a registry-specific convention, and Prometheus naming converts dots to underscores and adds suffixes such as `_total` for counters [Micrometer: Naming Meters](https://docs.micrometer.io/micrometer/reference/concepts/naming.html). Registering the same name and tag set returns the same meter, which is why tags must be low-cardinality and deliberate.

**Meter types.** `Counter` is monotonic; `Gauge` reports an instantaneous value; `Timer` records durations and counts; `DistributionSummary` records a distribution of values; `LongTaskTimer` measures long-running work [Micrometer: Meters](https://docs.micrometer.io/micrometer/reference/concepts/meters.html). In the lab, `CatalogMetrics` records `catalog.requests` as a counter, `catalog.lookup` as a timer, and `catalog.inflight` as a gauge backed by an `AtomicInteger`. Prometheus exposes those as `catalog_requests_total`, `catalog_lookup_seconds_count`, and `catalog_inflight`.

**Observation API.** `Observation.createNotStarted(name, registry)` starts a unit of work; `ObservationRegistry` runs the registered handlers that create metrics and spans [Micrometer: Observation](https://docs.micrometer.io/micrometer/reference/observation.html). Spring Boot auto-configures the registry and supports scanning observability annotations such as `@Observed`, `@Timed`, `@Counted`, `@MeterTag`, and `@NewSpan` when `management.observations.annotations.enabled=true` and AspectJ (`spring-boot-starter-aspectj`) is on the classpath; the lab uses the programmatic API to keep the observation boundary explicit.

**Tracing and context propagation.** Micrometer Tracing 1.8.1 provides a facade over tracer libraries including Brave and OpenTelemetry, with span and baggage APIs and a tracing `ObservationHandler` that creates a span for each observation [Micrometer Tracing Reference](https://docs.micrometer.io/tracing/reference/). `spring-boot-starter-opentelemetry` adds the OpenTelemetry bridge and OTLP exporter [Spring Boot 4.2: Observability](https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html). Inbound W3C `traceparent` headers are extracted and outbound instrumentation injects the current context; Spring Boot samples 10% of requests by default and allows configuring the probability with `management.tracing.sampling.probability` [Spring Boot 4.2: Tracing](https://docs.spring.io/spring-boot/4.2/reference/actuator/tracing.html). The lab sets sampling to `1.0` in tests, sends a `traceparent`, and asserts the response carries the same trace ID.

**Prometheus scrape versus OTLP export.** With a Prometheus registry on the classpath, Spring Boot exposes `/actuator/prometheus` and Prometheus scrapes it [Spring Boot 4.2: Metrics](https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html), [Micrometer: Prometheus](https://docs.micrometer.io/micrometer/reference/implementations/prometheus.html). Micrometer's Prometheus registry can also produce exemplars linked to trace span contexts. The OTLP registry pushes metrics to an OTLP endpoint and supports URL and export step configuration [Micrometer: OTLP](https://docs.micrometer.io/micrometer/reference/implementations/otlp.html). Spring Boot configures OTLP endpoint, headers, and compression for traces, logs, and metrics with `management.opentelemetry.otlp.*`; signal-specific properties take precedence [Spring Boot 4.2: Observability](https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html).

**Collector pipelines.** An OpenTelemetry Collector pipeline has receivers, processors, and exporters: telemetry arrives through receivers, is processed, and leaves through exporters [OpenTelemetry: Collector Architecture](https://opentelemetry.io/docs/collector/architecture/). A typical deployment receives OTLP from applications, applies memory limiting and batching, then exports to a backend; separate pipelines carry traces, metrics, and logs. The lab artifact `observability/collector/otel-collector.yaml` demonstrates this shape with an OTLP receiver, `memory_limiter` and `batch` processors, and a debug exporter.

**Logs alongside metrics and traces.** Spring Boot 4.2 supports ECS, GELF, and Logstash structured output with `logging.structured.format.console` or `.file` [Spring Boot 4.2: Logging](https://docs.spring.io/spring-boot/4.2/reference/features/logging.html). With `logging.structured.format.console: ecs`, the lab verifies JSON log lines contain `log.level`, `service.name`, the message, `traceId`, and `spanId`. Attribute names should follow OpenTelemetry semantic conventions so logs join traces and resources consistently [OpenTelemetry: Semantic Conventions](https://opentelemetry.io/docs/concepts/semantic-conventions/).

## 3. Modern usage (java 27 / spring-boot 4.2.1)

`code/java-observability/build.gradle.kts` pins Java 27 and Spring Boot 4.2.1 and declares:

```kotlin
implementation("org.springframework.boot:spring-boot-starter-webmvc")
implementation("org.springframework.boot:spring-boot-starter-actuator")
implementation("org.springframework.boot:spring-boot-starter-opentelemetry")
implementation("io.micrometer:micrometer-registry-prometheus")
implementation("io.micrometer:micrometer-tracing")
```

`src/main/resources/application.yml` configures the application name, ECS structured logs, Actuator endpoint exposure, a base metric tag, sampling, and lab-safe OTLP export disablement:

```yaml
spring:
  application:
    name: java-observability
logging:
  structured:
    format:
      console: ecs
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    tags:
      application: ${spring.application.name}
  tracing:
    sampling:
      probability: 0.1
    export:
      otlp:
        enabled: false
  otlp:
    metrics:
      export:
        enabled: false
  logging:
    export:
      otlp:
        enabled: false
```

In a deployment with a collector, set `management.opentelemetry.otlp.endpoint` (or `OTEL_EXPORTER_OTLP_ENDPOINT`) and enable the signal exporters; keep the lab's `.gradle` tests independent of external collectors by disabling OTLP export and asserting Prometheus scraping through Actuator.

**Custom metrics pattern.** Create meters through the registry with bounded tag sets, and never interpolate raw user input into a tag key or value. The lab's `BoundedTags.of(...)` accepts only `route`, `method`, `status`, `result`, `operation`, and `dependency`, caps tags at five, and caps value length at 64 characters.

**Observation pattern.** Use `Observation.createNotStarted("catalog.find", registry).lowCardinalityKeyValue(...).observe(...)` around business work; Spring Boot's HTTP server observation adds the request span and the custom observation adds a child span with low-cardinality attributes.

## 4. Latest capabilities in the pinned version (current APIs only)

- Micrometer 1.18.1 is the current release used by the lab and is managed by Spring Boot 4.2.1; it includes `Observation`, Prometheus, and OTLP registries [Micrometer: Concepts](https://docs.micrometer.io/micrometer/reference/concepts.html), [Micrometer: OTLP](https://docs.micrometer.io/micrometer/reference/implementations/otlp.html).
- Micrometer Tracing 1.8.1 is managed by Spring Boot 4.2.1 and provides the ObservationHandler tracing bridge used with OpenTelemetry [Micrometer Tracing Reference](https://docs.micrometer.io/tracing/reference/).
- Spring Boot 4.2 `spring-boot-starter-opentelemetry` combines Micrometer metrics and tracing with the OpenTelemetry bridge and OTLP exporter; `management.opentelemetry.enabled=false` disables OpenTelemetry support [Spring Boot 4.2: Observability](https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html).
- Spring Boot 4.2 configures structured logging formats (ECS, GELF, Logstash) and trace correlation IDs with context propagation [Spring Boot 4.2: Logging](https://docs.spring.io/spring-boot/4.2/reference/features/logging.html), [Spring Boot 4.2: Tracing](https://docs.spring.io/spring-boot/4.2/reference/actuator/tracing.html).
- Boot 4.2.1 BOM manages OpenTelemetry 1.68.0; Maven Central metadata lists 1.69.1 as the latest SDK release on 2026-12-17, and the lab intentionally stays on the BOM-managed version.

## 5. Alternatives and trade-offs

| Choice | Strengths | Costs / constraints |
|---|---|---|
| Prometheus scrape via `/actuator/prometheus` | Simple pull model, easy local verification, PromQL ecosystem | Scrape interval limits resolution; exemplars need backend support |
| OTLP push to collector | One protocol for traces, metrics, and logs; collector processors centralize sampling and routing | Requires collector capacity and endpoint/credential management |
| Micrometer Observation | Instrument once, get metrics and spans; framework integration | Handler ordering and conventions must be understood |
| Direct meter API | Precise control over names and tags | Duplicates logic if also using observations |
| Micrometer Tracing facade | Vendor-neutral tracer API and baggage support | Bridge dependencies and sampling policy still matter |
| OpenTelemetry Collector | Vendor-neutral receive/process/export pipelines | Operational overhead; memory limits are essential |

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Local or test verification of metrics | `SimpleMeterRegistry` unit tests plus `/actuator/prometheus` integration test | Requiring a live Prometheus server |
| Production metrics backend already Prometheus | Prometheus registry, scrape `/actuator/prometheus` | Unbounded tag values |
| Unified traces, metrics, and logs | `spring-boot-starter-opentelemetry` plus OTLP collector | Creating three unrelated exporters by hand |
| Custom business timing and count | `Observation` with low-cardinality key values | Raw user identifiers in tags |
| Need a span per service layer | `Observation` or `@Observed` with aspect support | Ad-hoc MDC-only tracing |
| Collector transformation or tail sampling | OpenTelemetry Collector pipeline | Hard-coding backend-specific logic in each service |

## 7. Production checklist

- [ ] `spring.application.name` and resource attributes identify the service.
- [ ] Metric tag keys are allowlisted and values are bounded.
- [ ] `/actuator/health`, `/actuator/metrics`, and `/actuator/prometheus` exposure is intentional and secured.
- [ ] OTLP endpoints, headers, and compression are configured for traces, metrics, and logs.
- [ ] Trace sampling probability is set per environment and propagation supports W3C at boundaries.
- [ ] Structured logging format is consistent and tested for trace correlation.
- [ ] Collector pipelines have memory limiter and batch processors, plus monitoring for dropped data.

## 8. Pitfalls

1. **Creating a new `SimpleMeterRegistry` per request.** Meters disappear or multiply; keep one application registry.
2. **Putting raw paths or IDs in tags.** `/orders/12345` explodes cardinality; use the route template.
3. **Forgetting to close an `Observation` scope.** Timers never record; use `observe(...)` or close the scope in `finally`.
4. **Sampling disabled at the collector or service while tests assume propagation.** Set explicit sampling properties in tests and verify the `traceparent` result.
5. **Assuming `/actuator/prometheus` exists without the registry.** Add `micrometer-registry-prometheus` and expose the endpoint.
6. **Configuring only a signal-specific OTLP URL and expecting all signals to use it.** Set the common `management.opentelemetry.otlp.*` or configure each signal explicitly.
7. **Logging secrets in structured fields.** Redact at the source and test logs for sensitive values.

## 9. Verified example

Path: `code/java-observability/`.

- `metrics/BoundedTagsTest` (3 tests) proves high-cardinality keys are rejected.
- `metrics/CatalogMetricsTest` (3 tests) proves counters, timers, and gauges with bounded tags using `SimpleMeterRegistry`.
- `metrics/CatalogObservabilityIntegrationTest` (4 tests) starts a real Spring Boot 4.2.1 server with `spring-boot-starter-opentelemetry` and `micrometer-registry-prometheus`; it sends `traceparent: 00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01`, receives the same trace ID in JSON, and asserts `/actuator/metrics/catalog.requests`, `/actuator/prometheus` (`catalog_requests_total`, `catalog_lookup_seconds_count`, `catalog_inflight`), and `/actuator/health` (UP).
- `metrics/StructuredLoggingTest` verifies ECS JSON logs include `log.level`, `service.name`, `traceId`, and `spanId`.
- `slo/SloArtifactsTest.collectorArtifactDeclaresAllThreeSignalPipelines` parses `observability/collector/otel-collector.yaml` and verifies OTLP receivers, memory limiter and batch processors, and debug exporters for traces, metrics, and logs.

```bash
cd code/java-observability
./gradlew --no-daemon test build
```

The build runs 41 tests on Java 27 with Spring Boot 4.2.1; Micrometer 1.18.1, Micrometer Tracing 1.8.1, and OpenTelemetry 1.68.0 come from the Boot BOM.

## 10. Self-check

1. What identifies a Micrometer meter, and why does the tag set matter?
   - A meter is identified by its name and tags; unique tag combinations create time series, so tags must be bounded.
2. When would you use `Timer` versus `Counter`?
   - Use `Timer` to record duration and count for timed work; use `Counter` for a monotonic event count.
3. What does an ObservationHandler do?
   - It reacts to observation lifecycle events to produce metrics, spans, or other telemetry.
4. How does Spring Boot expose Prometheus metrics, and what dependency is required?
   - Add `micrometer-registry-prometheus`, expose the `prometheus` endpoint, and scrape `/actuator/prometheus`.
5. How do you configure a single OTLP endpoint for traces, metrics, and logs in Spring Boot 4.2?
   - Set `management.opentelemetry.otlp.endpoint` or the corresponding signal-specific properties.

## 11. Sources

- Micrometer: Concepts — https://docs.micrometer.io/micrometer/reference/concepts.html
- Micrometer: Meters — https://docs.micrometer.io/micrometer/reference/concepts/meters.html
- Micrometer: Naming Meters — https://docs.micrometer.io/micrometer/reference/concepts/naming.html
- Micrometer: Observation — https://docs.micrometer.io/micrometer/reference/observation.html
- Micrometer: Prometheus — https://docs.micrometer.io/micrometer/reference/implementations/prometheus.html
- Micrometer: OTLP — https://docs.micrometer.io/micrometer/reference/implementations/otlp.html
- Micrometer Tracing Reference — https://docs.micrometer.io/tracing/reference/
- Spring Boot 4.2: Metrics — https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html
- Spring Boot 4.2: Observability — https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html
- Spring Boot 4.2: Tracing — https://docs.spring.io/spring-boot/4.2/reference/actuator/tracing.html
- Spring Boot 4.2: Logging — https://docs.spring.io/spring-boot/4.2/reference/features/logging.html
- OpenTelemetry: Collector — https://opentelemetry.io/docs/collector/
- OpenTelemetry: Collector Architecture — https://opentelemetry.io/docs/collector/architecture/
- OpenTelemetry: Semantic Conventions — https://opentelemetry.io/docs/concepts/semantic-conventions/
- OpenTelemetry Java documentation — https://opentelemetry.io/docs/languages/java/
- Research packet — `sources/excerpts/11-micrometer-and-opentelemetry.md`

## 12. Changelog

- 2026-12-23: verified against Micrometer 1.18.1, Micrometer Tracing 1.8.1, Spring Boot 4.2, and OpenTelemetry documentation; lab built and tested with 41 tests.
