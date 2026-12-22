---
id: 11.micrometer-and-opentelemetry
title: Micrometer and OpenTelemetry in Spring Boot 4
part: 11-observability-jvm
chapter: 2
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
- observability
- opentelemetry
---

# Micrometer and OpenTelemetry in Spring Boot 4

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** instrumentation APIs and vendor lock-in are expensive to change; Micrometer + OpenTelemetry give portable metrics/tracing across backends.
- **Mental model:** app code instruments via Micrometer/OTel APIs → SDK/tracing bridge → exporters/registry → OTel Collector/backend; resources/semantic conventions unify data.
- **Learning outcomes:** instrument custom metrics/spans; configure Micrometer registries/tracing; propagate context; manage tags/sampling; validate telemetry with tests.
- **Prerequisites / artifact:** observability pillars; lab with custom Micrometer metrics, OTel tracing across HTTP/async, and collector export config.

## 2. How it works (deep dive)

- Micrometer core: `MeterRegistry`, `Counter`/`Gauge`/`Timer`/`DistributionSummary`/`LongTaskTimer`, naming/tags/units, percentiles/histogram, `@Timed`/`@Counted` AOP, binder/metrics auto-config.
- Registries: Prometheus, OTLP, JMX, composite registries; export endpoints/scrape vs push; Prometheus naming conventions.
- Micrometer Tracing/OTel: `Tracer`/`Observation`/`@Observed`, spans/attributes/events/status, `ObservationRegistry`/handlers, context propagation (W3C/HTTP/messaging/executors), baggage.
- Auto-instrumentation in Boot: MVC/RestClient/WebClient/Data JPA/Kafka/actuator instrumentation, observability properties (`management.observability.*`, tracing sampling), resource attributes/service name.
- Log correlation: trace/span IDs in MDC, structured logging, logging pattern/config.
- OTel Collector pipeline: receivers/processors/exporters, batching/memory limiting/redaction/sampling/tail sampling, resource detection; backend pivoting.
- Cardinality/performance: tag allowlists, timers/histograms cost, sampling, dropping sensitive labels, avoiding registry contention on hot paths.
- Testing: `SimpleMeterRegistry`/assertions, span exporter/assertions, context propagation tests, Testcontainers collector optional.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1 Actuator/Micrometer, Micrometer Tracing/OTel bridge, OTLP exporter, Logback; Java 25; OTel Collector config example.
- **Guided labs:** custom Timer/Counter tags; `@Observed`/Observation span; trace across WebClient + Kafka/async; Prometheus/OTLP export test; trace/span assertion tests; collector redaction/sampling config.
- **Best practices:** use Observation API for unified metrics/traces; standard names/units/attributes; bounded tags; sample non-critical traces; propagate context; validate instrumentation.
- **Code module (planned):** `code/java-micrometer-otel/` — not written.

## 4. What changed, deprecated, or removed

- Boot 4.2 Micrometer/Micrometer Tracing versions and observability module consolidation/property changes; verify docs.
- Deprecated `micrometer-tracing` bridges/Spring Cloud Sleuth removal history; OTel API/SDK version changes.
- Prometheus/OTLP exporter config changes; semantic convention renames.

## 5. Alternatives and trade-offs

- **Micrometer vs direct OTel API:** Micrometer native to Spring metrics and integrates registries; OTel API/SDK gives vendor-neutral traces/logs/metrics; Observation bridges both.
- **Push vs scrape metrics:** Prometheus scrape is pull-based/simple aggregation; OTLP push fits dynamic/collector pipelines; choose by platform.
- **Head vs tail sampling:** discussed in chapter 01; collector tail sampling keeps errors but costs collector resources.
- **Auto vs manual instrumentation:** auto covers frameworks; manual adds business semantics/async context; combine.
- **When to avoid high-cardinality tags:** per-user/request IDs in metrics; put in logs/traces instead.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Business/domain metric | Micrometer Counter/Timer with bounded tags | High-cardinality user IDs |
| Endpoint/job observability | Observation API spans+metrics | Separate ad-hoc logging only |
| Export to backend | OTLP/Collector or Prometheus registry | Tight coupling to vendor SDK |
| Async/executor context | Propagate trace context explicitly | Losing span across threads |
| PII in telemetry | Collector/processor redaction or omit | Sending raw sensitive labels |

## 7. Production checklist

- [ ] Service/resource attributes and semantic conventions consistent.
- [ ] Metric names/units/tags/cardinality reviewed.
- [ ] Trace propagation verified across HTTP/messaging/async.
- [ ] Collector sampling/redaction/batching/memory limits configured.
- [ ] Instrumentation tested (meter/span assertions); backend export verified.

## 8. Pitfalls

1. **High-cardinality metric tags** — registry/backend blowup; use bounded dimensions.
2. **Lost async context** — broken traces in executors/Kafka; propagate via wrappers/interceptors.
3. **Trace IDs not in logs** — can't correlate; configure MDC/structured logging.
4. **Vendor SDK everywhere** — lock-in and duplicate instrumentation; use Micrometer/OTel APIs.
5. **No collector guardrails** — telemetry outage/cost; batch/limit/sample/redact.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** custom metrics + Observation spans; tracing across HTTP and async/Kafka; meter/span assertion tests; OTLP/Prometheus config and collector redaction/sampling sample.
- **Evidence required at verification:** Gradle test output, metrics/span export evidence, and official Micrometer/OTel citations.

## 10. Self-check

1. How does Micrometer Observation unify metrics and traces?
2. How do you propagate trace context across threads/messages?
3. Which tags belong in metrics vs traces/logs?
4. What does an OTel Collector do, and why use one?

## 11. Sources

- **Target official sources:** Micrometer/Micrometer Tracing docs, Spring Boot 4.2 observability/actuator docs, OpenTelemetry Java instrumentation/semantic conventions/collector docs.
- **Volume books:** Observability Engineering; Site Reliability Engineering; Building Microservices 2e; Spring Boot observability references.
- **Packet plan:** create `sources/excerpts/11-micrometer-and-opentelemetry.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
