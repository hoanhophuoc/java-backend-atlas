---
chapter: 09.microservices-boundaries
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Microservices Boundaries and Decomposition

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Microservices form a set of independently deployable, loosely coupled services; each service consists of subdomains within one service (except shared libraries), is owned by the team owning those subdomains, and typically has its own repository and deployment pipeline. | microservices.io: Pattern: Microservice Architecture | yes, after wording correction |
| 2 | Database per service keeps each service's data private and accessible only via its API/events; direct database access by other services is disallowed. | microservices.io: Database per service | yes |
| 3 | Messaging supports asynchronous styles; at-least-once delivery requires idempotent consumers; transactional outbox saves outgoing messages with the local transaction for reliable publication. | microservices.io: Messaging, Idempotent Consumer, Transactional outbox | yes, after attribution correction |
| 4 | Sagas coordinate local transactions across services with compensating transactions instead of distributed transactions. | microservices.io: Saga | yes |
| 5 | Kubernetes clusters have a control plane and worker nodes hosting Pods; liveness probes restart unhealthy containers, readiness probes control traffic, and startup probes protect slow-starting containers. | Kubernetes Components; Kubernetes Probes | yes |
| 6 | Spring Modulith externalizes selected events with `@Externalized` and broker artifacts, and production support exposes architecture via actuator plus metrics/traces. | Spring Modulith 2.2 Events/Production-ready | yes |
| 7 | Lab canvas defines catalog/order/inventory capabilities, owned tables, `OrderPlaced` async interaction, extraction triggers, failure modes/operations, and decomposition plan; `ArchitectureArtifactsTest` and event tests verify the boundary before extraction. | Local `code/java-architecture/` test run | yes |

## Code and gates

- [x] Lab tests pass on Java 27 / Spring Boot 4.2.1 (`code/java-architecture/`).
- [x] `./gradlew --no-daemon test build` in `code/java-architecture` — 41 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS with two corrections, both applied: (1) service ownership/repository/deployment wording was aligned with the current `microservices.html` page; (2) delivery-semantics/idempotency/retry guidance is attributed to Idempotent Consumer and Transactional outbox instead of the Messaging page, and both official source entries were added. The lab's canvas and artifact tests were verified locally.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
