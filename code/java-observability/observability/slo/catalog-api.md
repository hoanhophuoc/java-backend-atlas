# SLO: catalog-api

## Service and users

`catalog-api` serves book lookups to the storefront and partner integrations.

## SLI

- Availability SLI: successful requests / all requests, measured at the HTTP server.
  A request is successful when it returns a status below 500.
- Latency SLI: requests that complete in under 300 ms / all requests, measured at the HTTP server.

## SLO

| SLI | Target | Window |
| --- | --- | --- |
| Availability | 99.9% | 30 days |
| Latency | 99% under 300 ms | 30 days |

## Error budget

- Availability error budget: 0.1% of requests.
- Over 30 days the availability budget is 43.2 minutes of full outage equivalent.
- Burn rate = observed error ratio / 0.001.

## Error budget policy

1. Below 50% budget consumed: ship normal changes.
2. 50% to 100% consumed: prioritize reliability work and review risky changes.
3. Budget exhausted: freeze feature releases until reliability work restores headroom.

## Alerts

Prometheus rules are in `observability/prometheus/catalog-slo-rules.yml`.
They use multiwindow, multi-burn-rate thresholds: 14.4x over 1h and 5m pages,
6x over 6h and 30m pages, and 1x over 3d and 6h creates a ticket.
