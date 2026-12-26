---
chapter: 11.slo-alerting-and-runbooks
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: SLOs, Alerting, and Runbooks

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | An SLI is a quantitative measure of service level; an SLO is a target for an SLI; an error budget is the rate at which the SLO can be missed. | Google SRE Book: Service Level Objectives | yes |
| 2 | The four golden signals are latency, traffic, errors, and saturation. | Google SRE Book: Monitoring Distributed Systems | yes |
| 3 | Multiwindow burn-rate table: 14.4x over 1h and 5m pages (2% budget), 6x over 6h and 30m pages (5%), 1x over 3d and 6h creates a ticket (10%); both long and short windows must exceed the threshold. | Google SRE Workbook: Alerting on SLOs | yes |
| 4 | Prometheus alerting rules declare `alert`, `expr`, `for`, `labels`, and `annotations` and send firing alerts to Alertmanager; Alertmanager handles routing, grouping, silencing, and inhibition. | Prometheus: Alerting Rules; Alertmanager | yes |
| 5 | Spring Boot exposes `/actuator/prometheus` for a Prometheus scrape when the Prometheus registry is present; Micrometer's Prometheus registry exports meters and exemplars with span contexts. | Spring Boot 4.2: Metrics; Micrometer: Prometheus | yes |
| 6 | A postmortem is a written record of an incident, its impact, actions taken to mitigate or resolve it, root cause, and follow-up actions to prevent recurrence. | Google SRE Book: Postmortem Culture | yes |
| 7 | Lab `SloTest` (3) verifies 99.9% 30-day error budget ratio 0.001, 43.2 error-budget minutes, burn rate 14.4 at observed error ratio 0.0144, and validation; `SloAlertEvaluatorTest` (4) verifies fast page, medium page, short-window suppression, and slow ticket. | Local `code/java-observability/` build | yes |
| 8 | Lab `SloArtifactsTest` (4) parses the three multiwindow rules with page/page/ticket severity and thresholds 14.4/6/1, validates SLO, runbook, postmortem, and collector artifacts, and reports missing sections; `CatalogObservabilityIntegrationTest` (4) verifies Prometheus exposition. | Local `code/java-observability/` build | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-observability` — 41 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS and confirmed the burn-rate table, window values, Prometheus rule fields, and Alertmanager behavior. The verifier did not read the SRE SLO and postmortem-definition pages in that run; those excerpts were checked from the fetched official pages in the research packet. The Prometheus rule artifact uses `http_server_requests_seconds_count`, which the lab's Spring Boot Actuator scrape verifies is present alongside the custom catalog meters.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
