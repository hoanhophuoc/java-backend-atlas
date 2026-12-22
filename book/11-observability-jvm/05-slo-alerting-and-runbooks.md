---
id: 11.slo-alerting-and-runbooks
title: SLOs, Alerting, and Runbooks
part: 11-observability-jvm
chapter: 5
level: senior
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- sre
- observability
---

# SLOs, Alerting, and Runbooks

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** alerts tied to symptoms/SLOs focus on user impact; runbooks turn pager noise into fast diagnosis/mitigation; without them reliability degrades.
- **Mental model:** SLI (measured) → SLO (target) → error budget → burn-rate alerts → runbook → incident response/postmortem; dashboards tell the story.
- **Learning outcomes:** define SLIs/SLOs; design error budgets/burn-rate alerts; write actionable runbooks; set up dashboards; conduct incident reviews.
- **Prerequisites / artifact:** observability pillars/Micrometer; lab with SLO definitions, alert rules, runbook, and game-day walkthrough.

## 2. How it works (deep dive)

- SLIs: availability/latency/throughput/error rate/freshness/saturation; user-centric vs infra signals; measurement windows/populations; request-based vs time-based.
- SLOs/error budgets: target choice (99.9 vs 99.99), budget consumption, policy for exhausted budget (freeze/risk review), dependencies/composite SLOs.
- Alerting: symptom-based vs cause-based, multi-window/multi-burn-rate alerts, thresholds/durations, page vs ticket vs log; avoiding alert fatigue/duplicates/grouping/inhibition.
- Dashboards: service overview (golden signals), dependency health, deployments/incidents annotations, drill-down to traces/logs; audience-specific views.
- Runbooks: trigger, impact, verification steps, dashboards/queries, diagnosis tree, mitigation/rollback, escalation contacts/escalation path, data/secret-safe commands, post-incident cleanup; testability/review.
- Incident response: roles (IC, ops, comms), severity, mitigation-first, status updates, timelines, handoff; postmortem/action tracking.
- Measuring reliability: SLI/SLO reviews, error-budget reports, toil tracking, reliability tests/chaos/game days, capacity planning.
- Tooling: Prometheus alert rules/Alertmanager or OTel-based alerting, Grafana dashboards, runbook links; verifiable config.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2 Actuator/Micrometer/Prometheus/OTLP, Prometheus alert rules + Alertmanager/Grafana (or equivalent) configs; Java 25.
- **Guided labs:** define SLIs from Micrometer metrics; multi-window burn-rate alert; dashboard JSON/config; runbook + game-day incident; error-budget policy artifact.
- **Best practices:** alert on user symptoms/SLO burn; link every page to runbook; clear ownership/escalation; test alerts/runbooks; review SLOs regularly; reduce noise with inhibition/grouping.
- **Artifact (planned):** SLO/alert rule configs, dashboard definition, runbook template + worked example, incident/postmortem template — not written.

## 4. What changed, deprecated, or removed

- Prometheus alerting rule syntax/Alertmanager features, Grafana dashboard schema, Micrometer metric names/OTel semantic conventions; verify current versions.
- Boot 4.2 Actuator metrics/properties changes affecting SLI queries.
- Deprecated tooling/config formats; update examples.

## 5. Alternatives and trade-offs

- **Symptom alerts vs cause alerts:** symptom alerts catch user impact broadly; cause alerts catch specific resources early; page on symptoms, ticket/log on causes.
- **Threshold vs burn-rate alerts:** thresholds are simple but noisy/miss slow burn; burn-rate/multi-window tracks error budget with fewer false pages.
- **Static SLOs vs adaptive:** static gives clear targets; adaptive/rolling adjusts to traffic but complicates communication/budget policy.
- **Page vs ticket vs dashboard:** pages require immediate action; tickets for trends; dashboards for exploration; don't page on untriaged trends.
- **When to alert at all:** no runbook/action or non-user-impacting metric = not a page; log/observe instead.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| User-visible failure/latency | SLO burn-rate/symptom alert + runbook | Alert on every CPU spike |
| Slow degradation trend | Ticket + dashboard/trend alert | Pager fatigue from threshold noise |
| Deployment-related incident | Deploy annotations + rollback runbook | Uncorrelated dashboard hunting |
| Dependency failure | Dependency SLO/alerts + fallback runbook | Ignoring third-party impact |
| Repeated minor issue | Ticket/backlog + reliability review | Paging without action |

## 7. Production checklist

- [ ] SLI/SLO definitions, measurement windows, and owners documented.
- [ ] Error-budget policy and multi-window burn-rate alerts configured/tested.
- [ ] Every page links to an actionable, reviewed runbook/escalation path.
- [ ] Dashboards show golden signals, dependencies, and deploy/incident markers.
- [ ] Incidents/postmortems/action items reviewed; alert noise tracked.

## 8. Pitfalls

1. **Paging on causes/noisy thresholds** — alert fatigue; page on SLO symptoms.
2. **Runbook missing/outdated** — slow response; test and link from alerts.
3. **SLO target too strict/unachievable** — constant budget exhaustion/despair; align with user needs/cost.
4. **No error-budget policy** — budget has no consequence; define freeze/risk review.
5. **Dashboards without annotations/correlation** — hard to connect deploys/incidents; annotate and link traces/logs.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** Prometheus/Grafana/Alertmanager or equivalent configs for a book API SLO; burn-rate alert test; runbook + game-day walkthrough; incident/postmortem artifact.
- **Evidence required at verification:** validated alert/rule config, dashboard artifact, runbook review, and official SRE/Prometheus citations.

## 10. Self-check

1. What makes a good SLI and SLO for a user-facing API?
2. How do multi-window burn-rate alerts reduce alert noise?
3. What must a runbook contain to be useful at 3 a.m.?
4. How does an error budget change release decisions?

## 11. Sources

- **Target official sources:** Google SRE Workbook SLO/alerting chapters, Prometheus alerting rules/Alertmanager docs, Grafana docs, OpenTelemetry semantic conventions, Spring Boot 4.2 metrics docs.
- **Volume books:** Site Reliability Engineering; The Site Reliability Workbook; Implementing SLOs; Observability Engineering.
- **Packet plan:** create `sources/excerpts/11-slo-alerting-and-runbooks.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
