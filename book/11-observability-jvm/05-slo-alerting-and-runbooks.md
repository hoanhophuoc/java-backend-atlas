---
id: 11.slo-alerting-and-runbooks
title: SLOs, Alerting, and Runbooks
part: 11-observability-jvm
chapter: 5
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  micrometer: "1.18.1"
  opentelemetry: "1.68.0"
sources:
  - id: google-sre-service-level-objectives
    type: official
    locator: "Google SRE Book: Service Level Objectives"
    url: "https://sre.google/sre-book/service-level-objectives/"
  - id: google-sre-implementing-slos
    type: official
    locator: "Google SRE Workbook: Implementing SLOs"
    url: "https://sre.google/workbook/implementing-slos/"
  - id: google-sre-alerting-on-slos
    type: official
    locator: "Google SRE Workbook: Alerting on SLOs"
    url: "https://sre.google/workbook/alerting-on-slos/"
  - id: google-sre-monitoring-distributed-systems
    type: official
    locator: "Google SRE Book: Monitoring Distributed Systems"
    url: "https://sre.google/sre-book/monitoring-distributed-systems/"
  - id: google-sre-postmortem-culture
    type: official
    locator: "Google SRE Book: Postmortem Culture: Learning from Failure"
    url: "https://sre.google/sre-book/postmortem-culture/"
  - id: prometheus-alerting-rules
    type: official
    locator: "Prometheus: Alerting Rules"
    url: "https://prometheus.io/docs/prometheus/latest/configuration/alerting_rules/"
  - id: prometheus-alertmanager
    type: official
    locator: "Prometheus: Alertmanager"
    url: "https://prometheus.io/docs/alerting/latest/alertmanager/"
  - id: spring-boot-4-2-metrics
    type: official
    locator: "Spring Boot 4.2: Metrics"
    url: "https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html"
  - id: spring-boot-4-2-observability
    type: official
    locator: "Spring Boot 4.2: Observability"
    url: "https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html"
  - id: micrometer-prometheus
    type: official
    locator: "Micrometer: Prometheus"
    url: "https://docs.micrometer.io/micrometer/reference/implementations/prometheus.html"
  - id: packet-11-slo-alerting-and-runbooks
    type: internal
    locator: "sources/excerpts/11-slo-alerting-and-runbooks.md"
prerequisites:
  - 11.observability-pillars
  - 11.micrometer-and-opentelemetry
related:
  - 11.profiling-and-troubleshooting
tags:
  - observability
  - slo
  - alerting
  - prometheus
  - runbooks
  - sre
---

# SLOs, Alerting, and Runbooks

> **TL;DR.** An SLI is a quantitative measure of service level, an SLO is a target for that SLI, and the error budget is how far the service can miss the target [Google SRE Book: Service Level Objectives](https://sre.google/sre-book/service-level-objectives/). Alert on **burn rate** rather than on raw error thresholds: reset with paired long and short windows, so a page fires on 14.4x burn over 1 hour and 5 minutes, a second page fires on 6x burn over 6 hours and 30 minutes, and a ticket fires on 1x burn over 3 days and 6 hours [Google SRE Workbook: Alerting on SLOs](https://sre.google/workbook/alerting-on-slos/). Every alert links to a runbook with trigger, diagnosis, mitigation, escalation, and verification.

## 1. Why it matters / mental model

Users experience reliability through latency, errors, and availability; an SLO turns that experience into a measurable target. An SLI is a quantitative measure of a level of service (for example, fraction of successful requests or fraction under 300 ms), an SLO is a target value or range for that SLI, and an error budget is the rate at which the SLO may be missed [Google SRE Book: Service Level Objectives](https://sre.google/sre-book/service-level-objectives/). The Google SRE Workbook describes implementing an SLO process: choose SLIs, set targets, track error budgets, and use them in release and reliability decisions [Google SRE Workbook: Implementing SLOs](https://sre.google/workbook/implementing-slos/).

Mental model:

- **Symptom-based alerting:** alert on what users feel (latency, errors, saturation), not on every internal metric [Google SRE Book: Monitoring Distributed Systems](https://sre.google/sre-book/monitoring-distributed-systems/).
- **Burn rate:** how fast the service spends its error budget relative to the SLO window.
- **Multiwindow alerts:** require both a long window and a short window to exceed the burn threshold; the long window catches sustained burn, and the short window suppresses alerts after a burst already stopped [Google SRE Workbook: Alerting on SLOs](https://sre.google/workbook/alerting-on-slos/).
- **Runbooks and postmortems:** an alert must tell the on-call what to do; an incident must produce a blameless written record with follow-up actions [Google SRE Book: Postmortem Culture](https://sre.google/sre-book/postmortem-culture/).

Learning outcomes:

- define SLIs, SLOs, error budgets, and an error budget policy;
- compute burn rate from observed error ratio and SLO target;
- write multiwindow Prometheus burn-rate alert rules and route them with Alertmanager;
- validate runbooks and postmortems against required sections;
- use the lab to test SLO math without a live Prometheus infrastructure.

## 2. How it works (deep dive)

**From SLI to error budget.** Suppose availability SLI is "fraction of HTTP requests not returning 5xx". A 99.9% SLO over 30 days allows 0.1% error budget, equivalent to 43.2 minutes of full outage, or 0.001 error ratio. Burn rate is:

```text
burn rate = observed error ratio / error budget ratio
```

For a 99.9% SLO, an observed 1.44% error ratio is a burn rate of `0.0144 / 0.001 = 14.4`. Burning at 14.4x for one hour consumes 2% of the 30-day budget; burning at 6x for six hours consumes 5%; burning at 1x for three days consumes 10% [Google SRE Workbook: Alerting on SLOs](https://sre.google/workbook/alerting-on-slos/).

**Multiwindow thresholds.** The workbook's table pairs severity with budget consumption:

| Budget consumed | Long window | Short window | Burn rate | Notification |
|---|---|---|---|---|
| 2% | 1 hour | 5 minutes | 14.4x | Page |
| 5% | 6 hours | 30 minutes | 6x | Page |
| 10% | 3 days | 6 hours | 1x | Ticket |

An alert fires only when **both** the long and short windows exceed the burn threshold. After a short incident, the long window still shows error budget spent, but the short window has recovered, so the page stops; the incident remains visible on dashboards and may still create a ticket if budget consumption persists [Google SRE Workbook: Alerting on SLOs](https://sre.google/workbook/alerting-on-slos/).

**Prometheus alerting rules.** Prometheus alerting rules define conditions on PromQL expressions and send firing alerts to Alertmanager; a rule declares `alert`, `expr`, `for`, `labels`, and `annotations` [Prometheus: Alerting Rules](https://prometheus.io/docs/prometheus/latest/configuration/alerting_rules/). Alertmanager receives alerts from Prometheus and handles routing, grouping, silencing, and inhibition [Prometheus: Alertmanager](https://prometheus.io/docs/alerting/latest/alertmanager/). Spring Boot 4.2 exposes `/actuator/prometheus`, and a Prometheus `scrape_configs` entry targets that path [Spring Boot 4.2: Metrics](https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html). Micrometer's Prometheus registry exports meters and can include exemplars with trace span contexts [Micrometer: Prometheus](https://docs.micrometer.io/micrometer/reference/implementations/prometheus.html).

**Runbooks.** A runbook turns an alert into an executable procedure. Required sections in the lab are:

- **Trigger:** which alerts own this runbook and what thresholds mean.
- **Impact:** user-visible symptoms and scope.
- **Diagnosis:** metrics, logs, traces, Actuator endpoints, and JVM tools to check, in order.
- **Mitigation:** safe actions such as rollback, rate limiting, dependency isolation, or scaling.
- **Escalation:** who to page or hand off to when the first steps fail.
- **Verification:** evidence that the service recovered and the alert cleared.

**Postmortems.** A postmortem is a written record of an incident, its impact, the actions taken to mitigate or resolve it, the root cause, and follow-up actions to prevent recurrence [Google SRE Book: Postmortem Culture](https://sre.google/sre-book/postmortem-culture/). The lab template requires summary, impact, timeline, root cause, what went well, what went poorly, and action items with owners and due dates. Keep the review blameless so responders share accurate timelines and latent causes.

**Linking telemetry to alerts.** SLO rules consume metrics such as request counts and error counts. HTTP server instrumentation, custom counters, and timers provide those series; keep labels bounded to avoid high-cardinality series. Add runbook links and ownership annotations to every alert rule so an on-call can move from alert to diagnosis without searching. The lab's rules template uses the standard HTTP server timer series name; adapt the metric names and label filters to the instrumentation actually exported by your service.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- Expose `/actuator/prometheus` from Spring Boot 4.2 with `micrometer-registry-prometheus`, and keep metric tags bounded (`route`, `method`, `status`, `result`).
- Configure Prometheus to scrape the service and evaluate SLO burn-rate rules such as `observability/prometheus/catalog-slo-rules.yml`.
- Route alerts in Alertmanager by severity (`page` vs `ticket`), service, and team; silence known maintenance windows with an expiration.
- Link every alert annotation to a runbook such as `observability/runbooks/catalog-api.md`.
- Keep SLO definitions in version control alongside the service, including target, window, error budget policy, and the metric definitions used for the SLI.
- In Spring Boot tests, evaluate the rule artifacts with SnakeYAML and test SLO math directly; avoid requiring a live Prometheus or Alertmanager for unit verification.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring Boot 4.2 auto-configures the Prometheus scrape endpoint `/actuator/prometheus` when the Prometheus registry is present [Spring Boot 4.2: Metrics](https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html).
- Spring Boot 4.2 configures OpenTelemetry resources, propagation, and OTLP endpoints commonly or per signal; traces and metrics can carry shared resource attributes [Spring Boot 4.2: Observability](https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html).
- Micrometer's Prometheus registry supports exemplars linked to trace span contexts when a span context is available [Micrometer: Prometheus](https://docs.micrometer.io/micrometer/reference/implementations/prometheus.html).
- Current Prometheus alerting rules use PromQL expressions with `for`, `labels`, and `annotations`; Alertmanager handles routing, grouping, silencing, and inhibition [Prometheus: Alerting Rules](https://prometheus.io/docs/prometheus/latest/configuration/alerting_rules/), [Prometheus: Alertmanager](https://prometheus.io/docs/alerting/latest/alertmanager/).

## 5. Alternatives and trade-offs

| Approach | Strengths | Costs / trade-offs |
|---|---|---|
| Raw threshold alert (error rate > 1%) | Simple to write | Can page on harmless bursts or miss slow burn; no error-budget context |
| Burn-rate alert (single window) | Tied to SLO budget consumption | Can keep firing after a brief spike while the long window drains |
| Multiwindow burn-rate alert | Fast detection and fewer false positives after recovery | More series and query cost; requires paired windows |
| Page vs ticket severity | Matches urgency to action | Misclassified severity causes fatigue or missed incidents |
| Manual runbook in a wiki | Easy to edit | Drifts from alerts; link and validate sections in review |
| Alertmanager routing | Central grouping, silencing, inhibition | Requires ownership of routing config and on-call rotation |

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Define service reliability target | Explicit SLI, SLO target, window, and error budget | Vague "high availability" goals |
| Choose alerting signal | Symptom-based burn rate from user-facing SLIs | Alerting on every CPU or GC spike |
| Fast burn during outage | 14.4x over 1h and 5m, page | Waiting for a daily budget alert |
| Slow budget erosion | 1x over 3d and 6h, ticket | Paging on a slow burn |
| Incident underway | Runbook diagnosis and mitigation steps | Improvising without evidence |
| Incident resolved | Blameless postmortem with owned action items | Closing without follow-up |

## 7. Production checklist

- [ ] Each user-facing service has at least one SLI/SLO with target, window, and owner.
- [ ] Error budget policy states what changes at 50%, 100%, and exhaustion.
- [ ] Alerts use multiwindow burn-rate thresholds and page/ticket severity.
- [ ] Every alert has a runbook link and a clear escalation path.
- [ ] Alerts and runbooks are reviewed after incidents and load tests.
- [ ] Prometheus scrape config targets `/actuator/prometheus` and labels match the rules.
- [ ] Postmortem template records impact, timeline, root cause, and action items with owners and due dates.
- [ ] Alert noise and missed incidents are reviewed on a regular cadence.

## 8. Pitfalls

1. **Alerting on every internal metric.** CPU or GC spikes may not affect users; alert on symptoms and SLO burn.
2. **Using a single long window only.** Alerts stay firing after recovery; pair with a short window [Google SRE Workbook: Alerting on SLOs](https://sre.google/workbook/alerting-on-slos/).
3. **Mismatched SLI definition and metric query.** The rule counts something different from the documented SLI; write the PromQL companions beside the SLO definition.
4. **No runbook or stale runbook.** On-call wastes time searching; validate required sections and link the runbook in the rule annotation.
5. **Page and ticket treated the same.** Paging on slow burn creates fatigue; route ticket alerts to a work queue.
6. **Unbounded label filters in rules.** High-cardinality labels explode query and storage cost; use bounded route and status dimensions.
7. **Blameless postmortem skipped.** Without a written record and owned actions, the same failure recurs.

## 9. Verified example

Path: `code/java-observability/` and `observability/`.

- `slo/Slo.java` and `SloTest` (3 tests) model a 99.9% 30-day SLO: error budget ratio `0.001`, `43.2` error-budget minutes, burn rate `14.4` for observed error ratio `0.0144`, and validation of targets, windows, and observed ratios.
- `slo/SloAlertEvaluator.java` and `SloAlertEvaluatorTest` (4 tests) implement the three default rules: fast burn (`14.4x`, 1h/5m, page), medium burn (`6x`, 6h/30m, page), and slow burn (`1x`, 3d/6h, ticket). Tests cover fast page, medium page with quiet fast rule, short-window recovery suppression, and slow ticket.
- `observability/slo/catalog-api.md` defines the catalog API availability SLI, 99.9% 30-day SLO, error budget, error budget policy, and alert references.
- `observability/prometheus/catalog-slo-rules.yml` defines `CatalogApiFastBurn`, `CatalogApiMediumBurn`, and `CatalogApiSlowBurn` with paired windows, thresholds, severity labels, summaries, and runbook links.
- `observability/runbooks/catalog-api.md` and `observability/postmortem-template.md` pass section validation in `slo/SloArtifactsTest` (4 tests).
- `metrics/CatalogObservabilityIntegrationTest` (4 tests) verifies `/actuator/prometheus` exposition for catalog meters; the module's Prometheus scrape test does not require an external Prometheus server.

```bash
cd code/java-observability
./gradlew --no-daemon test build
```

The module passes 41 tests on Java 27 and Spring Boot 4.2.1.

## 10. Self-check

1. What is the difference between an SLI, an SLO, and an error budget?
   - SLI is the measured service level, SLO is the target for that SLI, and error budget is the allowed distance from the target.
2. For a 99.9% SLO, what burn rate does a 1.44% error ratio represent, and which window pair pages?
   - Burn rate is 14.4x; the fast page uses 1 hour and 5 minutes windows at 14.4x threshold.
3. Why does a multiwindow alert require both long and short windows to exceed the threshold?
   - The long window detects sustained budget consumption; the short window stops paging after a burst has recovered.
4. What does Alertmanager do after Prometheus fires an alert?
   - It handles routing, grouping, silencing, and inhibition for notifications.
5. What sections must a runbook contain in the lab, and why?
   - Trigger, impact, diagnosis, mitigation, escalation, and verification; they make the alert actionable and auditable.
6. What belongs in a postmortem?
   - Summary, impact, timeline, root cause, what went well, what went poorly, and action items with owners and due dates.

## 11. Sources

- Google SRE Book: Service Level Objectives — https://sre.google/sre-book/service-level-objectives/
- Google SRE Workbook: Implementing SLOs — https://sre.google/workbook/implementing-slos/
- Google SRE Workbook: Alerting on SLOs — https://sre.google/workbook/alerting-on-slos/
- Google SRE Book: Monitoring Distributed Systems — https://sre.google/sre-book/monitoring-distributed-systems/
- Google SRE Book: Postmortem Culture: Learning from Failure — https://sre.google/sre-book/postmortem-culture/
- Prometheus: Alerting Rules — https://prometheus.io/docs/prometheus/latest/configuration/alerting_rules/
- Prometheus: Alertmanager — https://prometheus.io/docs/alerting/latest/alertmanager/
- Spring Boot 4.2: Metrics — https://docs.spring.io/spring-boot/4.2/reference/actuator/metrics.html
- Spring Boot 4.2: Observability — https://docs.spring.io/spring-boot/4.2/reference/actuator/observability.html
- Micrometer: Prometheus — https://docs.micrometer.io/micrometer/reference/implementations/prometheus.html
- Research packet — `sources/excerpts/11-slo-alerting-and-runbooks.md`

## 12. Changelog

- 2026-12-23: verified against Google SRE, Prometheus, Spring Boot 4.2, and Micrometer sources; lab `code/java-observability/` built and tested with 41 tests total.
