---
chapter: 11.micrometer-and-opentelemetry
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Micrometer and OpenTelemetry in Spring Boot 4.2.1

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | A `MeterRegistry` creates and holds meters identified by name and tags; meter types include `Counter`, `Gauge`, `Timer`, `DistributionSummary`, and `LongTaskTimer`. | Micrometer: Concepts; Meters | yes |
| 2 | Prometheus naming converts dots to underscores and adds `_total` for counters; Micrometer's Prometheus registry supports exemplars with a span context. | Micrometer: Naming Meters; Prometheus | yes |
| 3 | `Observation` instruments work once; `ObservationRegistry` holds handlers that produce metrics, traces, and logs. | Micrometer: Observation; ObservationHandler | yes |
| 4 | Spring Boot scans observability annotations when `management.observations.annotations.enabled=true` and AspectJ (`spring-boot-starter-aspectj`) is on the classpath. | Spring Boot 4.2: Observability | yes |
| 5 | Micrometer Tracing 1.8.1 is a facade over tracer libraries including Brave and OpenTelemetry; its ObservationHandler creates a span per observation. | Micrometer Tracing Reference | yes |
| 6 | Spring Boot auto-configures a composite `MeterRegistry`, `/actuator/metrics/{name}`, and `/actuator/prometheus` when the registry is present. | Spring Boot 4.2: Metrics | yes |
| 7 | Spring Boot sampling defaults to 0.1; `management.tracing.sampling.probability` changes it; W3C is the default produced propagation type and consume supports W3C and B3 variants. | Spring Boot 4.2: Tracing | yes |
| 8 | `spring-boot-starter-opentelemetry` integrates OpenTelemetry with Micrometer metrics/tracing and OTLP export; `management.opentelemetry.enabled=false` disables OpenTelemetry support; `management.opentelemetry.otlp.*` sets common endpoint/headers/compression with signal-specific precedence. | Spring Boot 4.2: Observability; Tracing | yes |
| 9 | OpenTelemetry Collector pipelines have receivers, processors, and exporters for traces, metrics, and logs. | OpenTelemetry: Collector; Collector Architecture | yes |
| 10 | Spring Boot 4.2.1 BOM manages Micrometer 1.18.1, Micrometer Tracing 1.8.1, OpenTelemetry 1.68.0, Prometheus client 1.10.0, and Logback 1.6.8; Maven Central metadata lists Micrometer 1.18.1, Micrometer Tracing 1.8.1, and OpenTelemetry SDK 1.69.1 as latest releases on 2026-12-17. | Spring Boot 4.2.1 BOM; Maven Central metadata | yes |
| 11 | Lab `CatalogMetricsTest` (3), `BoundedTagsTest` (3), `CatalogObservabilityIntegrationTest` (4), `StructuredLoggingTest` (1), and collector artifact validation verify bounded tags, meters, W3C trace propagation, ECS logs, Actuator endpoints, Prometheus scrape output, and collector pipelines. | Local `code/java-observability/` build | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-observability` — 41 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS with one wording correction: annotation support is AspectJ/AOP-based with `management.observations.annotations.enabled=true` and `spring-boot-starter-aspectj`, not annotation-processor-based. The chapter and packet now state the verified mechanism. The verifier also noted that Spring Boot 4.2 documentation pages are labeled as in development; version claims are anchored to the Boot 4.2.1 BOM and Maven metadata, and the lab uses the BOM-managed OpenTelemetry 1.68.0 while noting latest SDK 1.69.1.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
