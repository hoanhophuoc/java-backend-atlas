---
chapter: 11.observability-pillars
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Logs, Metrics, and Traces: Pillars of Observability

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | OpenTelemetry supports traces, metrics, logs, and baggage; profiles are listed under development or at the proposal stage; context propagation injects outbound and extracts inbound context. | OpenTelemetry: Signals; Context Propagation | yes |
| 2 | A trace records a request path; spans carry trace ID, span ID, parent ID, timestamps, attributes, events, and status. | OpenTelemetry: Traces | yes |
| 3 | Metrics are runtime measurements with instruments and cardinality limits; log records carry timestamp, severity, body, resource, scope, attributes, and optional TraceId, SpanId, and TraceFlags. | OpenTelemetry: Metrics; Logs | yes |
| 4 | Head sampling decides near trace start; tail sampling decides in a collector after observing a trace; probability sampling samples a fraction of traces. | OpenTelemetry: Sampling | yes |
| 5 | Spring Boot supports ECS, GELF, and Logstash structured logging via `logging.structured.format.console` or `.file`. | Spring Boot 4.2: Logging | yes |
| 6 | Spring Boot samples 10% of requests by default; `management.tracing.sampling.probability` changes the fraction; trace and span IDs appear in logs through MDC correlation IDs. | Spring Boot 4.2: Tracing | yes |
| 7 | The four golden signals are latency, traffic, errors, and saturation; SLI, SLO, and error budget definitions match Google SRE. | Google SRE Book: Monitoring Distributed Systems; Service Level Objectives | yes |
| 8 | Lab `CorrelationContextTest` (4), `TelemetryPillarsTest` (3), `BoundedTagsTest` (3), `StructuredLoggingTest` (1), and `CatalogObservabilityIntegrationTest` (4) verify correlation, bounded tags, ECS structured logs, trace propagation, Actuator metrics, Prometheus exposition, and health; module has 41 tests. | Local `code/java-observability/` build | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-observability` — 41 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS with two wording corrections; both were applied. OpenTelemetry profiles are listed as under development or at the proposal stage, not as a currently supported signal, so the chapter and packet now qualify profiles. The mapping of operational questions to signals and the sampling plan are lab abstractions, clearly attributed to the lab rather than official OTel API.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
