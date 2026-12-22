---
id: 09.microservices-boundaries
title: Microservices Boundaries and Decomposition
part: 09-architecture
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
- architecture
- microservices
---

# Microservices Boundaries and Decomposition

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** microservices solve organizational/scaling problems but introduce network, data consistency, deployment, and observability costs; wrong boundaries make things worse.
- **Mental model:** service = independently deployable business capability with data ownership, explicit API/events, and team ownership; boundaries follow bounded contexts and change/scale needs.
- **Learning outcomes:** decide monolith vs services; define service boundaries/data ownership; design sync/async APIs and consistency; plan decomposition/migration and operations.
- **Prerequisites / artifact:** modules/DDD/architecture/Distributed basics; lab with boundary canvas, service decomposition plan, and a sync/async interaction design.

## 2. How it works (deep dive)

- When/when not: team autonomy, independent scaling/release cadence, fault isolation, compliance vs operational overhead/distributed complexity.
- Boundaries: bounded contexts, high cohesion/low coupling, data ownership per service, shared DB anti-pattern, distributed monolith signs.
- Communication: sync REST/gRPC vs async events; contracts/schemas/versioning; timeouts/retries/circuit breakers; sagas/process managers; outbox/inbox.
- Data: database per service, polyglot persistence trade-offs, reporting/read models/CQRS, data migration/sync, referential integrity via events.
- Platform/operations: deployment pipelines, container/Kubernetes, service discovery/load balancing, config/secrets, observability/tracing, SLOs/on-call, environments.
- Security: service-to-service auth/mTLS, zero trust, secrets, network policies, API gateway/BFF.
- Decomposition/migration: strangler fig, domain events, branch by abstraction, anti-corruption layer, incremental extraction, monolith-first guidance.
- Testing/contracts: consumer-driven contracts, service tests, E2E smoke, chaos/ failure drills.
- Cost modelling and team ownership (inverse Conway, team topologies).

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring Cloud/Config/Bus versions verified in research, Spring Modulith for extraction seams, Testcontainers for service tests; Java 25.
- **Guided labs:** boundary canvas for book/commerce domain; design one extracted service with API/event contract and DB ownership; outbox + idempotent consumer; failure-mode walkthrough (timeout/retry/DLQ).
- **Best practices:** extract only with a driver; own data per service; contract-test; automate deployment/observability; design for failure/idempotency; avoid shared DB and chatty sync chains.
- **Code module (planned):** `code/java-microservice-boundaries/` — not written.

## 4. What changed, deprecated, or removed

- Spring Cloud/Spring Boot 4.2 compatibility versions, Spring Cloud Config/Bus/Gateway changes; verify release notes.
- Service discovery/load balancer/client libraries changing (e.g. Netflix components); verify current supported options.
- Kubernetes/tooling/API versions and Spring Modulith extraction docs.

## 5. Alternatives and trade-offs

- **Modular monolith vs microservices:** monolith simpler transactions/local calls/ops; services give independent deploy/scale/fault isolation at network/data consistency cost.
- **Sync vs async communication:** sync is simple/consistent/request-response; async decouples/fault-tolerates but adds eventual consistency/ops/debugging.
- **Database per service vs shared DB:** per-service preserves autonomy; shared DB simpler joins but couples schemas/deployments.
- **Orchestration vs choreography:** orchestration centralizes flow/visibility; choreography decouples but harder to reason/observe; choose by workflow complexity.
- **When not to split:** unclear boundaries, small team, low scale, strong transactional needs; keep modules first.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Independent team scaling/releases | Extract service with own data/API | Splitting by layer/entity |
| Cross-domain side effects | Async events/outbox + idempotency | Distributed transaction/2PC in microservices |
| Request-response consistency | Sync API with timeouts/contract | Long chatty sync chains |
| Reporting across services | Read model/events/warehouse | Direct cross-service DB joins |
| Low scale/new product | Modular monolith first | Premature service explosion |

## 7. Production checklist

- [ ] Each service owns data and has explicit API/event contracts.
- [ ] Timeouts/retries/circuit breakers/idempotency/sagas defined.
- [ ] Deployment, config/secrets, discovery, observability/tracing, SLOs/on-call in place.
- [ ] Service-to-service auth/TLS/network policy configured.
- [ ] Contract and failure-mode tests automated; migration/rollback planned.

## 8. Pitfalls

1. **Distributed monolith** — shared DB/sync deploys/coupling; boundaries/ownership not real.
2. **Nano-services/entity services** — chatty, many deployments; split by capability/context.
3. **No timeouts/retries policy** — cascading failures; budget/backoff/circuit breakers.
4. **Ignoring observability/tracing** — cross-service debugging impossible; instrument from start.
5. **Distributed transactions/2PC** — brittle coupling; use sagas/outbox/eventual consistency.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** boundary canvas + extraction decision + service interaction design (sync/async, data ownership, failure modes) + outbox/idempotency lab; optional minimal extracted service test.
- **Evidence required at verification:** Gradle test output if code included, architecture artifacts, and official/canonical citations.

## 10. Self-check

1. Which organizational/technical drivers justify microservices?
2. Why should each service own its data?
3. When do you choose sync vs async interactions?
4. What are signs of a distributed monolith?

## 11. Sources

- **Target official sources:** Spring Cloud/Spring Boot 4.2 docs, Spring Modulith docs, Kubernetes/docs as used, microservices/DDD canonical references.
- **Volume books:** Building Microservices 2e; Monolith to Microservices; Software Architecture: The Hard Parts; Team Topologies; Domain-Driven Design.
- **Packet plan:** create `sources/excerpts/09-microservices-boundaries.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
