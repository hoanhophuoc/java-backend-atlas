# Runbook: catalog-api availability burn

## Trigger

`CatalogApiFastBurn`, `CatalogApiMediumBurn`, or `CatalogApiSlowBurn` fires.
The alert expression compares the observed 5xx ratio with 0.001 (the 99.9% SLO error budget)
over paired long and short windows.

## Impact

Book lookups for the storefront and partner integrations return errors or time out.
Check the alert labels for the affected `application` and `slo`.

## Diagnosis

1. Confirm the active alert and current burn rate in Prometheus or Alertmanager.
2. Check `GET /actuator/health` and `GET /actuator/metrics/catalog.requests` for the pod.
3. Split errors by `route` and `result` tags; never add user identifiers as tags.
4. Find a correlated trace by `traceId` in logs and inspect its slow span or error.
5. For JVM symptoms, collect `jcmd <pid> VM.info`, `jcmd <pid> Thread.print`, and a short JFR recording.
6. Check recent deployments, dependency health, database connection pools, and GC pauses.

## Mitigation

- Roll back the latest deployment when errors started with a release.
- Shed or rate-limit non-critical traffic when a dependency is saturated.
- Disable a failing optional integration and keep the catalog read path available.
- Scale out when CPU or heap saturation is the bottleneck; verify container memory headroom first.

## Escalation

- Page the catalog on-call for `severity: page` alerts.
- Create a ticket for `severity: ticket` alerts and assign the service owner.
- Escalate to the platform team when the root cause is shared infrastructure.

## Verification

- Confirm the burn rate stays below the alert threshold for two short windows.
- Confirm `catalog.requests` with `result=found` returns and 5xx errors stop.
- Record the incident timeline and open a postmortem for any page.
