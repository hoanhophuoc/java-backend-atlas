---
id: packet.11.slo-alerting-and-runbooks
chapter: 11.slo-alerting-and-runbooks
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1", micrometer: "1.18.1", opentelemetry: "1.68.0" }
status: complete
---

# Research Packet: SLOs, Alerting, and Runbooks

## Official excerpts (accessed 2026-12-23)

- Google SRE Book: Service Level Objectives — https://sre.google/sre-book/service-level-objectives/
  - An SLI is a quantitative measure of a level of service, such as latency, throughput, error rate, or durability.
  - An SLO is a target value or range for an SLI; an SLA is a contract with consequences, and an error budget is the rate at which the SLO can be missed.
- Google SRE Workbook: Implementing SLOs — https://sre.google/workbook/implementing-slos/
  - The workbook chapter covers choosing SLIs, setting SLO targets, using error budgets, and operating an SLO process.
- Google SRE Workbook: Alerting on SLOs — https://sre.google/workbook/alerting-on-slos/
  - Alerts on SLO burn rate use paired long and short windows; the workbook table lists 14.4x burn rate over 1 hour (2% of 30-day budget) as a page, 6x over 6 hours (5% of budget) as a page, and 1x over 3 days (10% of budget) as a ticket.
  - Multiwindow alerting requires the short window to also exceed the threshold to reduce false positives after a burst has stopped.
  - An example alert expression compares error ratios over long and short windows with threshold times the SLO error budget.
- Google SRE Book: Monitoring Distributed Systems — https://sre.google/sre-book/monitoring-distributed-systems/
  - The four golden signals are latency, traffic, errors, and saturation; alerting should be tied to symptoms that affect users.
- Google SRE Book: Postmortem Culture: Learning from Failure — https://sre.google/sre-book/postmortem-culture/
  - A postmortem is a written record of an incident, its impact, the actions taken to mitigate or resolve it, the root cause, and follow-up actions that prevent recurrence.
- Prometheus: Alerting Rules — https://prometheus.io/docs/prometheus/latest/configuration/alerting_rules/
  - Alerting rules allow you to define conditions on Prometheus expression language expressions and send notifications to an external service when they fire; rules declare `alert`, `expr`, `for`, `labels`, and `annotations`.
  - Prometheus sends firing alerts to Alertmanager, which routes notifications and handles grouping, inhibition, and silencing.
- Prometheus: Alertmanager — https://prometheus.io/docs/alerting/latest/alertmanager/
  - Alertmanager receives alerts from Prometheus and handles routing, grouping, silencing, and inhibition.
- Spring Boot 4.2: Metrics — https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html
  - `/actuator/prometheus` exposes a Prometheus scrape; an example Prometheus `scrape_configs` entry targets `/actuator/prometheus`.
- Micrometer: Prometheus — https://docs.micrometer.io/micrometer/reference/implementations/prometheus.html
  - Micrometer's Prometheus registry exports meters in Prometheus format and supports exemplars with trace span contexts.
- Spring Boot 4.2: Observability — https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html
  - Spring Boot auto-configures OpenTelemetry resources and propagation; OTLP endpoints can be configured commonly or per signal.

## Books (in-scope locators)

- *Google SRE Book* 2e and *Google SRE Workbook*: SLOs, error budgets, alerting on burn rate, and postmortems.
- *Observability Engineering* 2e: SLO-driven instrumentation and actionable alerts.
- *Release It!* 2e: incident response, stability, and runbook operations.

## Lab evidence (`code/java-observability/`, 2026-12-23)

- `slo.SloTest` (3 tests): computes error budget for a 99.9% 30-day SLO, computes burn rate relative to error budget, and rejects invalid targets, windows, and observed error ratios.
- `slo.SloAlertEvaluatorTest` (4 tests): evaluates 14.4x fast-burn page, 6x medium-burn page, short-window recovery suppression, and 1x slow-burn ticket using the default multiwindow rules.
- `slo.SloArtifactsTest` (4 tests): parses `observability/prometheus/catalog-slo-rules.yml` and verifies three multiwindow burn-rate rules with page/page/ticket severities and PromQL expressions; validates `observability/runbooks/catalog-api.md` and `observability/postmortem-template.md` required sections; checks `observability/slo/catalog-api.md` contains target, window, burn-rate definition, and alert rule reference; parses `observability/collector/otel-collector.yaml` pipelines.
- `metrics.CatalogObservabilityIntegrationTest` (4 tests): verifies `/actuator/prometheus` exposes the catalog counters, timers, and gauge scraped by Prometheus rules.
- Lab totals: 41 tests on Java 27 and Spring Boot 4.2.1.
