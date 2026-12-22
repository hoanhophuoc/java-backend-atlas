---
id: 00.backend-mental-models
title: Backend Mental Models
part: 00-orientation
chapter: 3
level: middle
status: outline
verified_at: null
versions: {}
sources: []
prerequisites: []
related: []
tags:
- fundamentals
---

# Backend Mental Models

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** senior debugging and design decisions depend on one shared end-to-end model of how a backend request becomes state and response.
- **Mental model:** client → edge/network → Servlet container → application boundary → domain/service → persistence/cache/broker → response; every hop has state, failure modes, and observability.
- **Learning outcomes:** draw the request lifecycle; explain sync vs async boundaries; locate state ownership; identify failure and security boundaries.
- **Prerequisites / artifact:** basic HTTP and Java; produce a one-page architecture sketch for a sample service.

## 2. How it works (deep dive)

- Request lifecycle: DNS/TLS, reverse proxy, thread/task model, filters/interceptors, controller, validation, transaction, serialization, error mapping.
- Layering: presentation, application, domain, infrastructure; what belongs in each layer and how dependencies point inward.
- State: stateless services vs session state, database ownership, caches, event logs, idempotency keys, consistency boundaries.
- Concurrency: threads, pools, virtual threads, backpressure, queueing, timeouts, cancellation, graceful shutdown.
- Failure and observability: retries, partial failure, correlation IDs, metrics/logs/traces, health checks, alerts.
- Security boundaries: authentication, authorization, input trust, secrets, least privilege, data exposure.

## 3. Modern usage (general engineering)

- **Version-pinned setup:** illustrate with Java 25 virtual threads and Spring Boot 4.2 request flow where examples need a runtime.
- **Guided labs:** diagram a REST create flow with DB transaction and outbox event; inject a timeout at one hop and trace the failure.
- **Best practices:** draw boundaries before choosing tools; state assumptions; keep diagrams version-neutral but examples pinned.
- **Artifact (planned):** reusable backend architecture canvas and failure-mode checklist — not written.

## 4. What changed, deprecated, or removed

- Separate durable mental models from version-specific details; update examples when Java/Spring change concurrency or HTTP behavior.
- Retire diagrams that assume removed deployment patterns or APIs.
- Track evolving topics such as virtual threads, observability standards, and zero-trust boundaries.

## 5. Alternatives and trade-offs

- **Monolith vs microservices:** monolith simplifies transactions/operations; microservices isolate scaling/teams but add network failure and distributed data problems.
- **Sync request/response vs async messaging:** sync is simple but couples availability/latency; async decouples but adds eventual consistency and operations.
- **Shared database vs service-owned data:** shared DB is faster initially; ownership enables independent evolution but needs integration design.
- **When not to over-model:** small prototypes can start simple, but production boundaries must still be explicit.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| New service with one team | Modular monolith with clear boundaries | Premature microservice split |
| Strong consistency required | Single transactional boundary in one service/DB | Distributed transaction without need |
| Spike in slow dependency | Timeout, observability, backpressure first | Unbounded retries and queues |
| Security-sensitive endpoint | Explicit authn/authz and input trust boundary | Trusting network location or client validation |

## 7. Production checklist

- [ ] Every hop has a timeout and a defined failure behavior.
- [ ] State ownership is documented; no hidden shared writes.
- [ ] Logs/metrics/traces carry correlation context.
- [ ] Security boundaries and trust assumptions are written down.

## 8. Pitfalls

1. **Drawing only the happy path** — missing timeouts, retries, and partial failure hides the real design.
2. **Confusing layers with folders** — moving classes without dependency rules does not create a boundary.
3. **Hiding shared state** — multiple services writing one table create invisible coupling.
4. **Treating sync calls as reliable** — networks fail; design deadlines and fallbacks.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** architecture diagram plus failure-injection exercise tied to a sample service flow.
- **Evidence required at verification:** diagram, scenario checklist, and references to official docs/books with locators.

## 10. Self-check

1. What happens to a request at each layer, and where can it fail?
2. Which component owns each piece of state in your design?
3. Where are the sync/async boundaries and their consistency implications?
4. How would you observe a slow dependency across three hops?

## 11. Sources

- **Target official sources:** Spring Framework/Boot request lifecycle docs, Java concurrency docs, HTTP/observability specifications as needed.
- **Volume books:** architecture, distributed systems, and Spring books (Pro Spring Boot 4, Learning Spring Boot 4, DDIA 2e, Fundamentals of Software Architecture 2e).
- **Packet plan:** create `sources/excerpts/00-backend-mental-models.md` with excerpts and locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
