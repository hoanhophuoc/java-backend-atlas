---
id: 11.observability-pillars
title: 'Logs, Metrics, and Traces: Pillars of Observability'
part: 11-observability-jvm
chapter: 1
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  micrometer: "1.18.1"
  opentelemetry: "1.68.0"
sources:
  - id: opentelemetry-signals
    type: official
    locator: "OpenTelemetry: Signals"
    url: "https://opentelemetry.io/docs/concepts/signals/"
  - id: opentelemetry-traces
    type: official
    locator: "OpenTelemetry: Traces"
    url: "https://opentelemetry.io/docs/concepts/signals/traces/"
  - id: opentelemetry-metrics
    type: official
    locator: "OpenTelemetry: Metrics"
    url: "https://opentelemetry.io/docs/concepts/signals/metrics/"
  - id: opentelemetry-logs
    type: official
    locator: "OpenTelemetry: Logs"
    url: "https://opentelemetry.io/docs/concepts/signals/logs/"
  - id: opentelemetry-context-propagation
    type: official
    locator: "OpenTelemetry: Context Propagation"
    url: "https://opentelemetry.io/docs/concepts/context-propagation/"
  - id: opentelemetry-sampling
    type: official
    locator: "OpenTelemetry: Sampling"
    url: "https://opentelemetry.io/docs/concepts/sampling/"
  - id: opentelemetry-semantic-conventions
    type: official
    locator: "OpenTelemetry: Semantic Conventions"
    url: "https://opentelemetry.io/docs/concepts/semantic-conventions/"
  - id: spring-boot-4-2-logging
    type: official
    locator: "Spring Boot 4.2: Logging"
    url: "https://docs.spring.io/spring-boot/4.2/reference/features/logging.html"
  - id: spring-boot-4-2-tracing
    type: official
    locator: "Spring Boot 4.2: Tracing"
    url: "https://docs.spring.io/spring-boot/4.2/reference/actuator/tracing.html"
  - id: google-sre-monitoring-distributed-systems
    type: official
    locator: "Google SRE Book: Monitoring Distributed Systems"
    url: "https://sre.google/sre-book/monitoring-distributed-systems/"
  - id: google-sre-service-level-objectives
    type: official
    locator: "Google SRE Book: Service Level Objectives"
    url: "https://sre.google/sre-book/service-level-objectives/"
  - id: packet-11-observability-pillars
    type: internal
    locator: "sources/excerpts/11-observability-pillars.md"
prerequisites:
  - 11.micrometer-and-opentelemetry
related:
  - 11.micrometer-and-opentelemetry
  - 11.slo-alerting-and-runbooks
tags:
  - observability
  - logging
  - metrics
  - tracing
  - opentelemetry
  - spring-boot
---

# Logs, Metrics, and Traces: Pillars of Observability

> **TL;DR.** Observability is the ability to answer questions about a running system from its telemetry. Metrics show aggregates and trends, logs preserve discrete events and detail, and traces show how one request flows through spans and services [OpenTelemetry: Signals](https://opentelemetry.io/docs/concepts/signals/). OpenTelemetry adds context propagation and semantic conventions so signals correlate across process boundaries [OpenTelemetry: Context Propagation](https://opentelemetry.io/docs/concepts/context-propagation/). In the lab, Spring Boot 4.2.1 emits ECS JSON logs with trace correlation, exposes Micrometer metrics over Actuator and Prometheus, and propagates W3C `traceparent` into a catalog request.

## 1. Why it matters / mental model

You cannot operate a service safely when its internal state is invisible. Observability is not "collect every byte"; it is the practice of designing telemetry that answers specific operational questions: Is the service healthy now? Is it getting slower? Which dependency caused this request to fail? What changed before the incident? The four golden signals for user-facing systems are latency, traffic, errors, and saturation [Google SRE Book: Monitoring Distributed Systems](https://sre.google/sre-book/monitoring-distributed-systems/).

A useful mental model is **signals for questions**:

- **Metrics** are numeric measurements captured at runtime, such as counters, gauges, and histograms [OpenTelemetry: Metrics](https://opentelemetry.io/docs/concepts/signals/metrics/).
- **Traces** record the path of a request; each unit of work is a span with trace ID, span ID, parent ID, timestamps, attributes, events, and status [OpenTelemetry: Traces](https://opentelemetry.io/docs/concepts/signals/traces/).
- **Logs** are timestamped records with severity, body, resource, scope, attributes, and optional trace and span IDs [OpenTelemetry: Logs](https://opentelemetry.io/docs/concepts/signals/logs/).
- **Profiles (under development in OpenTelemetry) and deployment events** explain CPU, allocation, and change history when aggregates and request paths are not enough [OpenTelemetry: Signals](https://opentelemetry.io/docs/concepts/signals/).

The learning outcomes for this chapter are:

- choose a signal for an operational question instead of collecting undifferentiated data;
- design structured logs, bounded metric dimensions, and correlated traces;
- propagate context across HTTP and asynchronous boundaries;
- apply sampling, redaction, and retention rules;
- connect telemetry to dashboards, alerts, runbooks, and owners.

## 2. How it works (deep dive)

**Signal selection.** A symptom such as "error rate is rising" is a metric question. A causal question such as "which dependency made this request slow?" needs a trace. A detail question such as "what was the exact input for this failed order?" needs a structured log event. Metrics are cheap to aggregate and alert on, logs preserve high-dimensional detail, and traces preserve causality across services; the three complement each other rather than compete. The lab's `TelemetryPillars` maps questions to a signal and encodes a sampling plan that keeps error and slow traces.

**SLIs and the four golden signals.** A service level indicator (SLI) is a quantitative measure of a service level, such as latency, throughput, error rate, or durability; an SLO is a target for that SLI [Google SRE Book: Service Level Objectives](https://sre.google/sre-book/service-level-objectives/). For a user-facing service, measure latency separately for successful and failed requests, traffic, errors, and saturation [Google SRE Book: Monitoring Distributed Systems](https://sre.google/sre-book/monitoring-distributed-systems/). Metrics derived from those signals become the basis for SLO burn-rate alerts in Chapter 5.

**Context correlation.** Correlation connects signals for the same request. OpenTelemetry context propagation carries values such as the active trace and span across process and network boundaries; outbound instrumentation injects context into requests and inbound instrumentation extracts it [OpenTelemetry: Context Propagation](https://opentelemetry.io/docs/concepts/context-propagation/). In logs, trace and span identifiers belong in structured fields or MDC so a log query can pivot to the trace. Spring Boot exposes trace and span IDs in logs through MDC correlation IDs backed by context propagation, and samples 10% of requests by default [Spring Boot 4.2: Tracing](https://docs.spring.io/spring-boot/4.2/reference/actuator/tracing.html).

**Structured logging.** A structured log writes fields as data instead of a single message string. Spring Boot 4.2 supports ECS, GELF, and Logstash formats and enables them with `logging.structured.format.console` or `logging.structured.format.file` [Spring Boot 4.2: Logging](https://docs.spring.io/spring-boot/4.2/reference/features/logging.html). A log record includes timestamp, severity, body, resource, scope, attributes, and optional trace fields; use semantic conventions for attribute names and units so queries and dashboards stay consistent [OpenTelemetry: Logs](https://opentelemetry.io/docs/concepts/signals/logs/), [OpenTelemetry: Semantic Conventions](https://opentelemetry.io/docs/concepts/semantic-conventions/).

**Cardinality and cost.** Each unique combination of metric name and tags creates a time series. A tag such as `userId`, `requestId`, or `email` multiplies series without bound and raises storage and query cost; logs and traces are better places for per-request identifiers. Keep metric dimensions low-cardinality and bounded, for example `route`, `method`, `status`, `result`, `operation`, and `dependency`. The lab enforces this with a tag allowlist.

**Sampling.** Head sampling decides near the start of a trace whether to sample it; tail sampling decides after the trace has been observed, usually in a collector, so it can retain errors or slow traces [OpenTelemetry: Sampling](https://opentelemetry.io/docs/concepts/sampling/). Head sampling is simple and cheap at scale; tail sampling improves fidelity for rare failures at the cost of collector memory and processing. Combine a small head sample with tail retention for error status and slow latency when the volume justifies it.

**Redaction and retention.** Telemetry can contain credentials, tokens, personal data, and internal topology. Log redaction must remove secrets before data leaves the process; JFR in-process redaction covers command-line arguments and initial values of environment variables and system properties by default in Java 27 (JEP 536). Set retention and access policies per signal, and avoid logging request bodies or headers unless a reviewed allowlist permits them.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Dependencies:** `spring-boot-starter-webmvc`, `spring-boot-starter-actuator`, and `spring-boot-starter-opentelemetry` give HTTP endpoints, Actuator, Micrometer Observation, Micrometer Tracing, OpenTelemetry, and OTLP export; `micrometer-registry-prometheus` adds the Prometheus scrape endpoint. Spring Boot 4.2.1 BOM manages Micrometer 1.18.1, Micrometer Tracing 1.8.1, OpenTelemetry 1.68.0, and Logback 1.6.8.
- **Structured log configuration:** set `logging.structured.format.console: ecs` and let MDC carry `traceId` and `spanId`; set `spring.application.name` so resource attributes identify the service.
- **Endpoint instrumentation:** add a custom `Observation` around the service call and metrics with bounded tags; Spring Boot auto-configures the `ObservationRegistry`, `MeterRegistry`, tracer, and HTTP server observation.
- **Sampling:** keep `management.tracing.sampling.probability` small in production and set it to `1.0` in tests that assert trace propagation.
- **Collector pipeline:** export OTLP to an OpenTelemetry Collector that batches and limits memory; the lab ships `observability/collector/otel-collector.yaml` with OTLP receivers, memory-limiter and batch processors, and debug exporters for traces, metrics, and logs.

## 4. Latest capabilities in the pinned version (current APIs only)

- Java 27 includes JFR in-process data redaction by default, so sensitive command-line arguments and initial environment or system property values are redacted before a recording leaves the process (JEP 536).
- Spring Boot 4.2 structured logging supports ECS, GELF, and Logstash formats through configuration properties, with trace correlation IDs backed by context propagation [Spring Boot 4.2: Logging](https://docs.spring.io/spring-boot/4.2/reference/features/logging.html), [Spring Boot 4.2: Tracing](https://docs.spring.io/spring-boot/4.2/reference/actuator/tracing.html).
- Spring Boot 4.2 exposes a composite `MeterRegistry`, `/actuator/metrics/{name}`, and `/actuator/prometheus` for the Prometheus registry [Spring Boot 4.2: Metrics](https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html).
- OpenTelemetry semantic conventions and context propagation give logs, metrics, and traces shared names and correlation fields across services [OpenTelemetry: Semantic Conventions](https://opentelemetry.io/docs/concepts/semantic-conventions/).

## 5. Alternatives and trade-offs

- **Metrics vs logs vs traces:** metrics are compact and alertable but lack per-request detail; logs hold detail but cost more at high volume; traces show causality but are sampled and storage-heavy. Use each for the question it answers.
- **OpenTelemetry vs vendor SDK:** OpenTelemetry provides a vendor-neutral API, SDK, and collector pipeline; a vendor SDK may expose proprietary features but couples instrumentation to one backend.
- **Head vs tail sampling:** head sampling is simple and bounded per service; tail sampling keeps interesting traces but requires collector capacity and careful policy design [OpenTelemetry: Sampling](https://opentelemetry.io/docs/concepts/sampling/).
- **High-cardinality metrics vs wide events:** high-cardinality dimensions can answer per-tenant questions but explode time-series cost; wide structured logs or traces answer those questions without metric cardinality.
- **Manual vs automatic instrumentation:** automatic instrumentation covers frameworks and clients uniformly; manual observations and events add business meaning at service boundaries and asynchronous handoffs.

## 6. Decision guide

| Question | Prefer | Avoid / note |
|---|---|---|
| Is the service healthy now? | Metrics and SLO burn-rate alerts | Reading raw logs manually |
| Which dependency made this request slow? | Distributed trace with spans | Guessing from aggregate latency |
| What happened in this specific failure? | Structured log correlated by trace ID | Unstructured console text |
| Which method allocates or burns CPU? | JFR or sampling profiler | Adding high-cardinality metric tags |
| What changed before the outage? | Deployment and change events | Untraceable manual changes |
| Can we keep this trace? | Tail policy for errors and slow traces | Sampling every trace blindly |

## 7. Production checklist

- [ ] SLIs, SLOs, and golden signals are defined per service.
- [ ] Logs, metrics, traces, and resources share consistent service and semantic-convention attributes.
- [ ] Metric tags come from a bounded allowlist; no user, request, or trace IDs are metric tags.
- [ ] Trace and span IDs appear in structured log fields through MDC or equivalent context.
- [ ] Secrets, tokens, and personal data are redacted before export; retention and access are documented.
- [ ] Sampling, collector memory limits, and telemetry cost budgets are reviewed.
- [ ] Dashboards and alerts link to runbooks and named owners.

## 8. Pitfalls

1. **Logging secrets or personal data.** Tokens, passwords, and request bodies leak into log stores; redact at the source and test the output.
2. **Using high-cardinality metric tags.** `userId`, `requestId`, or raw URLs create unbounded time series; use bounded route templates and put identifiers in logs or traces.
3. **Losing context across async or HTTP boundaries.** Logs and spans become unrelated; inject and extract W3C trace context and use observations around async work.
4. **Sampling only at the head.** Rare errors disappear before reaching the backend; add tail sampling or error-biased retention.
5. **Alerts without action.** An alert with no runbook, owner, or SLO link causes fatigue; tie alerts to burn rate and an actionable procedure.
6. **Unstructured logs in a structured pipeline.** Free-text messages defeat field queries; log key-value data and consistent event names.

## 9. Verified example

Path: `code/java-observability/` (Java 27, Spring Boot 4.2.1, 41 tests).

- `pillars/CorrelationContext.java` and `CorrelationContextTest` (4 tests) put `traceId`, `spanId`, and `requestId` in SLF4J MDC, restore nested values, and reject invalid IDs.
- `pillars/TelemetryPillars.java` and `TelemetryPillarsTest` (3 tests) select a signal for an operational question and model head sampling with error and latency retention.
- `metrics/BoundedTags.java` and `BoundedTagsTest` (3 tests) reject high-cardinality metric tag keys before a meter is created.
- `metrics/CatalogController.java` logs with trace context and records metrics; `CatalogObservabilityIntegrationTest` (4 tests) verifies a W3C `traceparent` trace ID survives the HTTP request, Actuator exposes metrics, Prometheus exposes `catalog_requests_total`, and health is `UP`.
- `StructuredLoggingTest` (1 test) runs with `logging.structured.format.console: ecs` and verifies JSON output contains `log.level`, `service.name`, the catalog message, `traceId`, and `spanId`.
- `observability/collector/otel-collector.yaml` declares OTLP receivers, memory-limiter and batch processors, and traces, metrics, and logs pipelines, verified by `SloArtifactsTest`.

Run the lab with:

```bash
cd code/java-observability
./gradlew --no-daemon test build
```

## 10. Self-check

1. Which signal answers "is the error rate rising right now", and which answers "which dependency made this request slow"?
   - Metrics answer aggregate error rate; traces answer request-specific latency attribution.
2. Why is `userId` a bad metric tag, and where should a user identifier go instead?
   - It creates unbounded time series; put it in a structured log or trace attribute only when policy allows.
3. What does W3C `traceparent` carry, and what must a service do at inbound and outbound boundaries?
   - It carries trace and span context; inbound instrumentation extracts it and outbound instrumentation injects the current context.
4. What is the difference between head and tail sampling?
   - Head sampling decides near trace start; tail sampling decides after observing the trace, typically in a collector.
5. What command verifies that Prometheus can scrape a Spring Boot 4.2 service, and what endpoint does it target?
   - A Prometheus `scrape_configs` entry targets `/actuator/prometheus`.

## 11. Sources

- OpenTelemetry: Signals — https://opentelemetry.io/docs/concepts/signals/
- OpenTelemetry: Traces — https://opentelemetry.io/docs/concepts/signals/traces/
- OpenTelemetry: Metrics — https://opentelemetry.io/docs/concepts/signals/metrics/
- OpenTelemetry: Logs — https://opentelemetry.io/docs/concepts/signals/logs/
- OpenTelemetry: Context Propagation — https://opentelemetry.io/docs/concepts/context-propagation/
- OpenTelemetry: Sampling — https://opentelemetry.io/docs/concepts/sampling/
- OpenTelemetry: Semantic Conventions — https://opentelemetry.io/docs/concepts/semantic-conventions/
- Spring Boot 4.2: Logging — https://docs.spring.io/spring-boot/4.2/reference/features/logging.html
- Spring Boot 4.2: Tracing — https://docs.spring.io/spring-boot/4.2/reference/actuator/tracing.html
- Google SRE Book: Monitoring Distributed Systems — https://sre.google/sre-book/monitoring-distributed-systems/
- Google SRE Book: Service Level Objectives — https://sre.google/sre-book/service-level-objectives/
- Research packet — `sources/excerpts/11-observability-pillars.md`

## 12. Changelog

- 2026-12-23: verified against official OpenTelemetry, Spring Boot 4.2, and Google SRE sources; lab `code/java-observability/` built and tested with 41 tests in the module.
