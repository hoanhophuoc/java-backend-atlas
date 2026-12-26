---
id: packet.11.micrometer-and-opentelemetry
chapter: 11.micrometer-and-opentelemetry
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1", micrometer: "1.18.1", micrometer-tracing: "1.8.1", opentelemetry: "1.68.0" }
status: complete
---

# Research Packet: Micrometer and OpenTelemetry in Spring Boot 4.2.1

## Official excerpts (accessed 2026-12-23)

- Micrometer: Concepts — https://docs.micrometer.io/micrometer/reference/concepts.html
  - A `MeterRegistry` creates and holds meters; a meter is identified by its name and tags (dimensions); Micrometer supports many monitoring systems through registry implementations.
  - Micrometer 1.18.1 documentation covers registries, naming, meters, rate aggregation, histograms, high-cardinality tags, and observation.
- Micrometer: Meters — https://docs.micrometer.io/micrometer/reference/concepts/meters.html
  - Micrometer provides meters including `Counter`, `Gauge`, `Timer`, `DistributionSummary`, and `LongTaskTimer`; counters are monotonic, gauges report an instantaneous value, and timers record durations and counts.
- Micrometer: Naming Meters — https://docs.micrometer.io/micrometer/reference/concepts/naming.html
  - Micrometer uses a naming convention per registry; names are normalized for the backend, and Prometheus naming converts dots to underscores and adds suffixes such as `_total` for counters.
- Micrometer: Observation — https://docs.micrometer.io/micrometer/reference/observation.html
  - `Observation` instruments a unit of work once; `ObservationRegistry` holds registered handlers that produce metrics, traces, and logs from the observation.
  - Spring Boot supports scanning observability annotations such as `@Observed`, `@Timed`, `@Counted`, `@MeterTag`, and `@NewSpan` when `management.observations.annotations.enabled=true` and AspectJ (`spring-boot-starter-aspectj`) is on the classpath.
- Micrometer: Prometheus — https://docs.micrometer.io/micrometer/reference/implementations/prometheus.html
  - Micrometer's Prometheus registry exports meters for scraping; exemplars can link histogram observations to trace span contexts when a `SpanContext` is available.
- Micrometer: OTLP — https://docs.micrometer.io/micrometer/reference/implementations/otlp.html
  - Micrometer's OTLP registry exports metrics to an OTLP endpoint and supports configuration of URL and export step.
- Micrometer Tracing Reference — https://docs.micrometer.io/tracing/reference/
  - Micrometer Tracing 1.8.1 provides a facade over tracer libraries, including Brave and OpenTelemetry, with span and baggage APIs and an ObservationHandler that creates a span for each Observation.
- Spring Boot 4.2: Observability — https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html
  - Injecting an `ObservationRegistry` lets application code create observations that produce metrics and traces.
  - `spring-boot-starter-opentelemetry` brings Micrometer metrics and tracing with the OpenTelemetry bridge and OTLP exporter; OpenTelemetry can be disabled with `management.opentelemetry.enabled=false`.
  - Spring Boot configures OTLP endpoint, headers, and compression for traces, logs, and metrics with `management.opentelemetry.otlp.*`; signal-specific properties take precedence.
- Spring Boot 4.2: Metrics — https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html
  - Spring Boot auto-configures a composite `MeterRegistry` and adds each supported registry found on the classpath.
  - The Prometheus endpoint at `/actuator/prometheus` exposes a Prometheus scrape; Prometheus scrape configuration should target that path.
  - The `/actuator/metrics/{name}` endpoint exposes a meter's measurements; tag filters can select a dimension value.
- Spring Boot 4.2: Tracing — https://docs.spring.io/spring-boot/4.2/reference/actuator/tracing.html
  - Default sampling probability is 0.1; `management.tracing.sampling.probability=1.0` samples all requests for a lab or test.
  - Spring Boot auto-configures W3C and B3 propagation properties (`management.tracing.propagation.consume` and `produce`); W3C is the default produced format.
  - OpenTelemetry tracing requires `org.springframework.boot:spring-boot-starter-opentelemetry`; OTLP span export uses `management.opentelemetry.tracing.export.otlp.*`.
- OpenTelemetry: Collector Architecture — https://opentelemetry.io/docs/collector/architecture/
  - A collector pipeline has receivers, processors, and exporters; telemetry enters through receivers, is processed, and leaves through exporters.
  - The collector configuration defines pipelines for traces, metrics, and logs; processors such as batch and memory limiter are configured in a pipeline.
- OpenTelemetry: Collector — https://opentelemetry.io/docs/collector/
  - The OpenTelemetry Collector is a vendor-neutral component for receiving, processing, and exporting telemetry.
- OpenTelemetry: Semantic Conventions — https://opentelemetry.io/docs/concepts/semantic-conventions/
  - Semantic conventions define common attribute names and values for resources, spans, metrics, and logs.

## Books (in-scope locators)

- *Observability Engineering* 2e: instrumentation, OpenTelemetry, and high-cardinality event design.
- *Java Performance* 2e: JVM and application measurement discipline.

## Lab evidence (`code/java-observability/`, 2026-12-23)

- `metrics.CatalogMetricsTest` (3 tests): records counters and timers with bounded tags, tracks in-flight lookups with a gauge, and asserts the registry contains only the expected catalog meters.
- `metrics.BoundedTagsTest` (3 tests): rejects unbounded high-cardinality keys before a meter is created.
- `metrics.CatalogObservabilityIntegrationTest` (4 tests): with Spring Boot 4.2.1 and `spring-boot-starter-opentelemetry`, sends a W3C `traceparent`, receives the same trace ID in the response, and verifies `/actuator/metrics/catalog.requests` and `/actuator/prometheus` expose `catalog_requests_total`, `catalog_lookup_seconds_count`, and `catalog_inflight`.
- `metrics.StructuredLoggingTest` (1 test): verifies ECS JSON log output with `traceId` and `spanId` fields produced during an observed HTTP request.
- `slo.SloArtifactsTest.collectorArtifactDeclaresAllThreeSignalPipelines` (1 test): parses `observability/collector/otel-collector.yaml` and asserts OTLP receivers, memory-limiter and batch processors, and debug exporters feed traces, metrics, and logs pipelines.
- Spring Boot 4.2.1 BOM manages Micrometer 1.18.1, Micrometer Tracing 1.8.1, OpenTelemetry 1.68.0, Prometheus client 1.10.0, and Logback 1.6.8. Maven Central metadata lists Micrometer 1.18.1, Micrometer Tracing 1.8.1, and OpenTelemetry SDK 1.69.1 as latest releases on 2026-12-17; the lab uses the BOM-managed OpenTelemetry 1.68.0.
