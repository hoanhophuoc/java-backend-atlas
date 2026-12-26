---
id: packet.11.observability-pillars
chapter: 11.observability-pillars
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1", micrometer: "1.18.1", opentelemetry: "1.68.0" }
status: complete
---

# Research Packet: Logs, Metrics, and Traces: Pillars of Observability

## Official excerpts (accessed 2026-12-23)

- OpenTelemetry: Signals — https://opentelemetry.io/docs/concepts/signals/
  - OpenTelemetry organizes telemetry into signals; the concepts section lists currently supported traces, metrics, logs, and baggage, lists profiles as under development or at the proposal stage, and describes context propagation as the mechanism that carries execution context across process and network boundaries.
- OpenTelemetry: Traces — https://opentelemetry.io/docs/concepts/signals/traces/
  - A trace records the path of a request through a system; each unit of work is a span with a trace ID, span ID, parent ID, timestamps, attributes, events, and status.
- OpenTelemetry: Metrics — https://opentelemetry.io/docs/concepts/signals/metrics/
  - A metric is a measurement captured at runtime; metrics use instruments such as counters, gauges, and histograms, and can be aggregated with views and limited by cardinality limits.
- OpenTelemetry: Logs — https://opentelemetry.io/docs/concepts/signals/logs/
  - A log record carries a timestamp, severity, body, resource, instrumentation scope, attributes, and optional TraceId, SpanId, and TraceFlags fields, which lets logs correlate with traces.
- OpenTelemetry: Context Propagation — https://opentelemetry.io/docs/concepts/context-propagation/
  - Context propagation moves execution-context values across service and process boundaries; context must be injected into outbound requests and extracted from inbound requests.
- OpenTelemetry: Sampling — https://opentelemetry.io/docs/concepts/sampling/
  - Head sampling decides whether to sample a trace near its start; tail sampling decides after observing a trace, typically in a collector; probability sampling samples a configurable fraction of traces.
- OpenTelemetry: Semantic Conventions — https://opentelemetry.io/docs/concepts/semantic-conventions/
  - Semantic conventions define common names, units, and attribute schemas for telemetry so signals are consistent across libraries and services.
- Spring Boot 4.2: Logging — https://docs.spring.io/spring-boot/4.2/reference/features/logging.html
  - Spring Boot supports structured logging formats including Elastic Common Schema (ECS), Graylog Extended Log Format (GELF), and Logstash.
  - Set `logging.structured.format.console` or `logging.structured.format.file` to the format id to enable structured output for console or file logging.
- Spring Boot 4.2: Tracing — https://docs.spring.io/spring-boot/4.2/reference/actuator/tracing.html
  - Spring Boot samples 10% of requests by default; set `management.tracing.sampling.probability` to change the fraction.
  - Spring Boot exposes trace and span IDs in logs through MDC correlation IDs backed by context propagation.
- Google SRE Book: Monitoring Distributed Systems — https://sre.google/sre-book/monitoring-distributed-systems/
  - The four golden signals for user-facing systems are latency, traffic, errors, and saturation.
  - Monitoring should answer questions about symptoms and causes rather than require an operator to stare at dashboards.

## Books (in-scope locators)

- *Observability Engineering* 2e: structured events, wide events, high cardinality, and observability cost.
- *Google SRE Book* 2e and *Google SRE Workbook*: monitoring, SLOs, alerting, and postmortem culture.
- *Release It!* 2e: stability anti-patterns, observability, and incident response.

## Lab evidence (`code/java-observability/`, 2026-12-23)

- `pillars.CorrelationContextTest` (4 tests): sets `traceId`, `spanId`, and `requestId` in SLF4J MDC; clears them on close; restores outer values for nested scopes; derives a request ID; rejects blank and oversized IDs.
- `pillars.TelemetryPillarsTest` (3 tests): maps operational questions to metrics, traces, profiles, or deployment events; orders the telemetry signals; models head sampling with tail retention for errors and slow traces.
- `metrics.BoundedTagsTest` (3 tests): allows only bounded metric tag keys and rejects high-cardinality keys such as `userId`, `requestId`, `traceId`, and `email`, as well as too many tags, blank values, and oversized values.
- `metrics.StructuredLoggingTest` (1 test): starts Spring Boot 4.2.1 with ECS structured logging and verifies JSON log output contains `log.level`, `service.name`, the catalog log message, `traceId`, and `spanId`.
- `metrics.CatalogObservabilityIntegrationTest` (4 tests): runs the real Spring Boot server; verifies a catalog request emits a metric and a correlated structured log, propagates an incoming W3C `traceparent` trace ID, exposes `/actuator/metrics/catalog.requests` and `/actuator/prometheus`, and reports `/actuator/health` as `UP`.
- Lab totals: 41 tests across metrics, observability, JVM diagnostics, and SLO evaluation; Spring Boot 4.2.1 BOM manages Micrometer 1.18.1, Micrometer Tracing 1.8.1, OpenTelemetry 1.68.0, Prometheus client 1.10.0, and Logback 1.6.8.
