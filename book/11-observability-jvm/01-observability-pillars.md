---
id: 11.observability-pillars
title: 'Logs, Metrics, and Traces: Pillars of Observability'
part: 11-observability-jvm
chapter: 1
level: middle
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- observability
---

# Logs, Metrics, and Traces: Pillars of Observability

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** you cannot operate what you cannot see; logs/metrics/traces answer different questions about health, trends, and request flows.
- **Mental model:** three pillars (metrics, logs, traces) + events/profiles → correlated by attributes/trace/context; optimize for questions not data volume.
- **Learning outcomes:** choose signals for questions; design structured logs/metrics/traces; use correlation context; manage cardinality/cost; build actionable dashboards/alerts.
- **Prerequisites / artifact:** Spring Boot, HTTP/JVM basics; lab with correlated log/metric/trace instrumentation and dashboards.

## 2. How it works (deep dive)

- Pillars and purposes: metrics (aggregates/trends/alerts), logs (discrete events/detail), traces (request flows/spans/latency attribution), profiles (CPU/memory), events/deploys; when each fits.
- Signals/telemetry design: SLIs/SLOs, golden signals (latency/traffic/errors/saturation), RED/USE methods, business metrics.
- Context propagation: trace IDs/span IDs, correlation IDs, baggage/tenant/user (careful PII), log context (MDC), request context across async/messaging.
- Structured logging: JSON/ECS/OTel semantic conventions, levels, sampling, no secrets/PII, log aggregation/retention/cost.
- Metrics: counter/gauge/histogram, tags/dimensions, cardinality traps, units, aggregation/percentiles, exemplars.
- Tracing: distributed spans, context propagation (W3C trace context), sampling (head/tail), async/messaging spans, sensitive data.
- OpenTelemetry conventions and pipeline: SDK/agent/collector, exporters, resource attributes, sampling/processing; vendor-neutral instrumentation.
- Dashboards/alerts/runbooks: signal-to-action, alert fatigue, runbook links, ownership; observability cost management.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1 Actuator/Micrometer, Micrometer Tracing/OpenTelemetry, Logback structured logging, Java 27; local OTel collector/Jaeger/Prometheus/Grafana or logs placeholder.
- **Guided labs:** instrument endpoint with metric+span+structured log with correlation; propagate trace across async/HTTP; build dashboard/alert for error rate/latency; test PII/cardinality guardrails.
- **Best practices:** instrument for questions/SLOs; standard semantic conventions; consistent resource attributes/service names; bounded metric tags; sample traces smartly; correlate all pillars.
- **Code module (planned):** `code/java-observability/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Micrometer, OpenTelemetry, structured logs, metrics, and traces with Spring Boot 4.2.1 Actuator.
- Correlation, sampling, and sensitive-data redaction with current JFR features.

## 5. Alternatives and trade-offs

- **Metrics vs logs vs traces:** metrics are cheap/aggregated but lack detail; logs retain detail but expensive/unstructured; traces show flow but sampled/storage-heavy; use all appropriately.
- **OpenTelemetry vs vendor SDK:** OTel is vendor-neutral/standard; vendor SDK may offer native features but lock-in.
- **Head vs tail sampling:** head sampling is cheap/simple but misses rare errors; tail sampling keeps interesting traces at collector cost/complexity.
- **High-cardinality vs low-cardinality metrics:** high-cardinality useful for per-tenant but explodes cost/series; use logs/traces/dimensions carefully.
- **When to instrument manually:** business invariants/async boundaries/external calls; auto-instrumentation won't know semantic context.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| System-wide health/alerting | Metrics (SLI/golden signals) | Scanning logs manually |
| Debug specific failure | Correlated logs + trace | Uncorrelated dashboard only |
| Slow request attribution | Distributed trace/spans | Guessing from aggregates |
| Per-request detail | Structured logs with correlation/context | Unstructured console prints |
| Cost control | Sampling/retention/bounded tags | Unbounded cardinality/log volume |

## 7. Production checklist

- [ ] SLIs/SLOs and golden signals defined per service.
- [ ] Structured logs/traces/metrics carry consistent service/resource/trace context.
- [ ] PII/secrets redaction and retention/access policies applied.
- [ ] Dashboards and alerts link to runbooks/owners; tested.
- [ ] Sampling/cardinality/cost budgets monitored.

## 8. Pitfalls

1. **Logging everything unstructured/PII** — cost and privacy risk; structured, sampled, redacted logs.
2. **Unbounded metric tags** — cardinality explosion; allowlisted low-cardinality dimensions.
3. **Trace context lost across async/broker/HTTP** — broken traces; propagate context explicitly.
4. **Alerts with no runbook/action** — fatigue/noise; tie to SLOs and runbooks.
5. **Instrumentation without semantic conventions** — inconsistent/unusable telemetry; follow OTel conventions/resources.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** correlated log/metric/trace demo; trace across async/HTTP; dashboard/alert JSON or config; cardinality/PII checks; sampling experiment.
- **Evidence required at verification:** runnable instrumentation tests/logs/trace output, configs, and official references.

## 10. Self-check

1. Which question does each observability pillar answer best?
2. What are golden signals and RED/USE methods?
3. How do you avoid metric cardinality explosion?
4. How do trace context and logs correlate across async work?

## 11. Sources

- **Target official sources:** OpenTelemetry docs/semantic conventions, Spring Boot 4.2.1 observability/actuator docs, Micrometer/Micrometer Tracing docs, Logback docs, SRE workbook.
- **Volume books:** Site Reliability Engineering; Observability Engineering; Distributed Systems Observability; Building Microservices 2e.
- **Packet plan:** create `sources/excerpts/11-observability-pillars.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
