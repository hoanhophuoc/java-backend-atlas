---
id: 09.microservices-boundaries
title: Microservices Boundaries and Decomposition
part: 09-architecture
chapter: 5
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-modulith: "2.2.0"
sources:
  - id: microservices-io-microservices
    type: official
    locator: "microservices.io: Pattern: Microservice Architecture"
    url: "https://microservices.io/patterns/microservices.html"
  - id: microservices-io-database-per-service
    type: official
    locator: "microservices.io: Pattern: Database per service"
    url: "https://microservices.io/patterns/data/database-per-service.html"
  - id: microservices-io-messaging
    type: official
    locator: "microservices.io: Pattern: Messaging"
    url: "https://microservices.io/patterns/communication-style/messaging.html"
  - id: microservices-io-idempotent-consumer
    type: official
    locator: "microservices.io: Pattern: Idempotent Consumer"
    url: "https://microservices.io/patterns/communication-style/idempotent-consumer.html"
  - id: microservices-io-transactional-outbox
    type: official
    locator: "microservices.io: Pattern: Transactional outbox"
    url: "https://microservices.io/patterns/data/transactional-outbox.html"
  - id: microservices-io-saga
    type: official
    locator: "microservices.io: Pattern: Saga"
    url: "https://microservices.io/patterns/data/saga.html"
  - id: kubernetes-architecture
    type: official
    locator: "Kubernetes Documentation: Kubernetes Components"
    url: "https://kubernetes.io/docs/concepts/architecture/"
  - id: kubernetes-liveness-readiness-startup-probes
    type: official
    locator: "Kubernetes Documentation: Configure Liveness, Readiness and Startup Probes"
    url: "https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/"
  - id: spring-modulith-2-2-events
    type: official
    locator: "Spring Modulith 2.2 Reference: Working with Application Events"
    url: "https://docs.spring.io/spring-modulith/reference/events.html"
  - id: spring-modulith-2-2-production-ready
    type: official
    locator: "Spring Modulith 2.2 Reference: Production-ready Features"
    url: "https://docs.spring.io/spring-modulith/reference/production-ready.html"
  - id: packet-09-microservices-boundaries
    type: internal
    locator: "sources/excerpts/09-microservices-boundaries.md"
prerequisites:
  - 09.modular-monolith-and-spring-modulith
related:
  - 09.ddd-strategic-and-tactical
  - 09.architecture-tradeoffs-and-adrs
  - 05.event-driven-patterns
tags:
  - architecture
  - microservices
  - decomposition
  - service-boundaries
---

# Microservices Boundaries and Decomposition

> **TL;DR.** A microservice boundary is justified by an independent business capability, team ownership, data ownership, and a release/scaling/compliance driver — not by code size. Keep data private per service, choose synchronous or asynchronous communication per interaction, design for partial failure with timeouts, idempotency, retries, and sagas, and run services on a platform with probes, logs, metrics, and traces. Extract one module at a time from a verified modular monolith behind stable API and event contracts.

## 1. Why it matters / mental model

Microservices solve organizational and scaling problems: independent deployment, independent scaling, clear ownership, and technology freedom. They introduce distributed-system problems: network latency and failure, partial failure, data consistency without a shared transaction, contract versioning, deployment automation, and observability across processes. Choosing microservices for a small product or unclear boundaries buys the costs before the benefits.

The microservice architecture pattern structures an application as a set of two or more independently deployable, loosely coupled services; each service consists of one or more subdomains (business capabilities) and is owned by the team that owns those subdomains, with its own repository and deployment pipeline [microservices.io Microservices](https://microservices.io/patterns/microservices.html). A service boundary must therefore align with a bounded context and its data: each service owns its database and exposes data through APIs or events, never by sharing tables [Database per service](https://microservices.io/patterns/data/database-per-service.html).

Mental model:

```text
Business capability + team ownership + data ownership + release/scaling driver
        |
        v
Service boundary canvas: purpose | owned data | API | events | sync deps | failure modes
        |
        +--> synchronous interaction: request/response, timeout, retry budget, circuit breaker, idempotency key
        +--> asynchronous interaction: message/event, outbox, idempotent consumer, retry/DLQ, lag alerts
        +--> multi-service write: saga with local transactions + compensating actions
        |
        v
Platform: containers/Pods, probes, dashboards, traces, SLOs, on-call, runbooks
```

Learning outcomes:

- decide when extraction to services is justified, and when a modular monolith is the better choice;
- define boundaries with owned data, API/event contracts, and failure modes;
- choose synchronous vs asynchronous communication and handle delivery semantics;
- coordinate writes across services with sagas and compensation instead of distributed transactions;
- design probes, observability, security, and ownership for each service;
- plan an incremental extraction from a modular monolith using a service boundary canvas.

## 2. How it works (deep dive)

**Decomposition drivers.** Candidate drivers include independent release cadence for a team, independent scaling of a hot capability, regulatory/compliance isolation, separate availability requirements, and technology constraints. Decompose by business capability or bounded context, not by technical layer ("the database service", "the controller service"). If two capabilities always change together and share transactions, they are a poor split.

**Service boundary canvas.** For each candidate service, write a canvas before extracting: business capability, data owned, public API, events published/consumed, synchronous dependencies, failure modes, scaling/team driver, extraction trigger, and observability/runbook plan. In the lab, `architecture/service-boundary-canvas.md` documents `catalog`, `order`, and `inventory`: `catalog` owns `catalog_books`; `order` owns `orders` and publishes `OrderPlaced`; `inventory` owns `inventory_stock` and consumes `OrderPlaced`. No module or service reads another's tables.

**Data ownership and database per service.** Each service has a private database or schema and treats it as an implementation detail [Database per service](https://microservices.io/patterns/data/database-per-service.html). Other services ask the owner's API or react to its events. Cross-service reporting uses composed APIs, events, or a read model rather than joins. Schema changes are owned by the service team; contracts are versioned and tested.

**Synchronous communication.** Request/response is natural for queries or commands where the caller needs an immediate answer. Design for failure: explicit timeouts, retry budgets with backoff and jitter, circuit breakers, bulkheads, and idempotency keys for retried writes. Avoid long synchronous call chains; a deep chain multiplies latency and failure probability. Payloads use stable contracts (JSON/OpenAPI, gRPC/protobuf) with backward-compatible evolution.

**Asynchronous communication.** Messaging supports asynchronous communication styles and documents their benefits and drawbacks [Messaging pattern](https://microservices.io/patterns/communication-style/messaging.html). Delivery semantics are handled by explicit patterns: at-least-once delivery requires idempotent consumers [Idempotent Consumer](https://microservices.io/patterns/communication-style/idempotent-consumer.html), and reliable event publication uses a transactional outbox so database changes and outgoing messages commit atomically [Transactional outbox](https://microservices.io/patterns/data/transactional-outbox.html). Consumers must be idempotent, retries must be bounded, failed messages go to a dead-letter path with an operator runbook, and consumer lag is monitored. Spring Modulith's publication registry and `@Externalized` provide the outbox-like pattern inside a modular monolith and a path to broker externalization [Spring Modulith Events](https://docs.spring.io/spring-modulith/reference/events.html).

**Distributed writes and sagas.** A distributed transaction across services is usually avoided; instead, a saga coordinates a sequence of local transactions across services with compensating transactions [Saga pattern](https://microservices.io/patterns/data/saga.html). Choreography sagas react to events; orchestration sagas use a coordinator. Make steps idempotent, record progress, handle timeouts, and design compensation for partial failures. A saga gives eventual consistency, so user-facing flows must reflect pending states.

**Failure modes and resilience.** Partial failure is normal: a service may be slow, unavailable, or return errors while others are healthy. Protect callers with timeouts, circuit breakers, fallbacks where business-safe, and bounded queues. Make failure modes explicit in the canvas: for `inventory`, insufficient stock and failed listener publication need resubmit/retry and operator visibility. Test failure paths, not only the happy path.

**Platform and operations.** Kubernetes runs containerized services as Pods on nodes, managed by a control plane and controllers [Kubernetes Components](https://kubernetes.io/docs/concepts/architecture/). Configure liveness probes to restart unhealthy containers, readiness probes to control traffic, and startup probes for slow-starting containers [Kubernetes probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/). Each service needs structured logs, metrics, distributed traces, dashboards, SLOs, alerting, and an owner. Spring Modulith's production support exposes module architecture via actuator and observes inter-module interaction with metrics/traces as a baseline before extraction [Spring Modulith Production-ready](https://docs.spring.io/spring-modulith/reference/production-ready.html).

**Security.** Service-to-service calls use authenticated TLS, least-privilege network policies and identities, and secrets from a secret manager. Validate inputs at every service boundary; do not assume internal traffic is trusted. External APIs use authentication/authorization and rate limits.

**Extraction plan and migration.** Extract one module at a time behind its public API and event contract. Run contract tests for the API/event schema before extraction, move the owning tables, add externalization/broker delivery for cross-service events, and route traffic with a strangler/dual-write approach while comparing results. Keep a rollback path until the new service proves its SLOs. Decomposition is incremental; avoid a big-bang rewrite.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Modulith 2.2.0)

The lab's modular monolith models the candidate service boundaries and proves the contracts before extraction. `architecture/service-boundary-canvas.md` contains the core table:

| Module | Business capability | Owns data | Public API | Events published | Events consumed | Sync dependencies | Failure modes |
|---|---|---|---|---|---|---|---|
| `catalog` | Maintain book metadata and ISBN records | `catalog_books` table | `CatalogService`, `CatalogBook` | none | none | none | Duplicate ISBN, invalid metadata |
| `order` | Accept customer book orders | `orders` table | `OrderService`, `OrderView`, `OrderPlaced` | `OrderPlaced` | none | none | Invalid ISBN/quantity, rejected order transaction |
| `inventory` | Track stock and reserve ordered copies | `inventory_stock` table | `InventoryService` | none | `OrderPlaced` | Order event only (no synchronous call) | Insufficient stock, failed listener publication requiring resubmit |

The canvas also records extraction triggers (for example, scaling `inventory` during order peaks or a separate inventory team), the contract to keep stable (`OrderPlaced` schema and inventory API), and the observability/failure plan (idempotent consumer, retry/DLQ, lag alerts, SLOs). The decomposition plan starts with contract tests, then extracts one module at a time with strangler routing and rollback.

In code, the current in-process boundary is an event through the publication registry:

```java
// order module
events.publishEvent(new OrderPlaced("order-" + saved.getId(), isbn, quantity));

// inventory module
@ApplicationModuleListener
void on(OrderPlaced event) {
    StockEntity stock = repository.findByIsbn(event.isbn()).orElseThrow();
    stock.reserve(event.quantity());
    repository.save(stock);
}
```

When `inventory` becomes a separate service, the same event can be externalized with `@Externalized` and a broker artifact; the publisher does not need to know the consumer location [Spring Modulith Events](https://docs.spring.io/spring-modulith/reference/events.html). The `OrderPlaced` record is the contract to version and test. Inside the monolith, the event publication registry already gives durable publication and resubmission; after extraction, the broker plus an outbox provides the equivalent.

The lab verifies the boundary artifacts and event behavior with tests:

```java
// ArchitectureArtifactsTest: canvas and decision artifacts are executable
assertThat(canvas)
        .contains("catalog_books")
        .contains("inventory_stock")
        .contains("`OrderPlaced`")
        .contains("No module reads another module's tables")
        .contains("## Extraction triggers")
        .contains("## Failure modes and operations")
        .contains("## Decomposition plan")
        .contains("idempotent")
        .contains("strangler");
```

`ModuleEventsIntegrationTest` uses `Scenario` to wait for the stock state change and `OrderPlaced` arrival; `ModuleEventsRegistryTest` and `ModuleEventsCleanupTest` verify publication registry completion and cleanup. These tests prove the event boundary and contract behavior before a service split adds network and operations complexity.

For a deployed service, Spring Boot Actuator health groups map naturally to Kubernetes probes: liveness checks process health, readiness checks dependencies needed to serve traffic, and startup checks allow slow initialization [Kubernetes probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/). Expose metrics and traces with Micrometer/OpenTelemetry and define SLOs and alerts per service.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / pattern | What it provides |
|---|---|---|
| Service boundaries | Business capability + bounded context | Independently deployable services [microservices.io](https://microservices.io/patterns/microservices.html) |
| Data ownership | Database per service | Private schema, API/event-only access [Database per service](https://microservices.io/patterns/data/database-per-service.html) |
| Asynchronous communication | Messaging + Idempotent Consumer + Transactional outbox | Async styles, deduplicated side effects, reliable publication [Messaging](https://microservices.io/patterns/communication-style/messaging.html), [Idempotent Consumer](https://microservices.io/patterns/communication-style/idempotent-consumer.html), [Outbox](https://microservices.io/patterns/data/transactional-outbox.html) |
| Distributed writes | Saga + compensating transactions | Eventual consistency without distributed transactions [Saga](https://microservices.io/patterns/data/saga.html) |
| Event externalization | Spring Modulith `@Externalized` + broker artifact | Route selected module events to Kafka/AMQP/JMS/Messaging [Modulith Events](https://docs.spring.io/spring-modulith/reference/events.html) |
| Production visibility | Spring Modulith actuator + metrics/traces | Architectural and interaction observability [Modulith Production-ready](https://docs.spring.io/spring-modulith/reference/production-ready.html) |
| Container orchestration | Kubernetes Pods, control plane, nodes | Scheduling, desired-state controllers, service discovery [Kubernetes Components](https://kubernetes.io/docs/concepts/architecture/) |
| Health probes | Liveness, readiness, startup probes | Restart, traffic routing, slow-start protection [Kubernetes probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/) |

## 5. Alternatives and trade-offs

- **Modular monolith vs microservices:** the monolith keeps local transactions, one deployment, and low operational cost; microservices add independent deployment/scaling and team autonomy at the cost of network failure, data consistency, and platform operations [microservices.io](https://microservices.io/patterns/microservices.html). Extract only when a concrete driver outweighs those costs.
- **Synchronous HTTP/gRPC vs asynchronous messaging:** synchronous calls are simple for queries and immediate responses but couple availability and latency; messaging decouples and buffers but adds delivery semantics, idempotency, and operational tooling [Messaging](https://microservices.io/patterns/communication-style/messaging.html). Choose per interaction; avoid long sync chains.
- **Choreography vs orchestration sagas:** choreography has no central coordinator and scales with events but makes the overall flow harder to see; orchestration centralizes flow logic and state but adds a coordinator component [Saga](https://microservices.io/patterns/data/saga.html). Use orchestration for complex multi-step processes with clear ownership; choreography for simple event chains.
- **Database per service vs shared database:** private databases enable independent evolution and deployment but require API composition/events instead of joins and sagas instead of distributed transactions [Database per service](https://microservices.io/patterns/data/database-per-service.html). A shared database creates coupling and blocks independent deployment.
- **Strangler extraction vs big-bang rewrite:** strangler routing lets the monolith and new service coexist, compare results, and roll back; a rewrite delays delivery and concentrates risk. Extract one capability at a time behind contracts.
- **Kubernetes vs simpler deployment platform:** Kubernetes provides scheduling, controllers, probes, and ecosystem observability, but requires platform expertise and operational overhead [Kubernetes Components](https://kubernetes.io/docs/concepts/architecture/). Choose it when scale/team/platform needs justify it; keep services deployable on a simpler platform if not.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| One team, shared transactions, no scaling/release driver | Modular monolith with verified boundaries | Microservices for code size alone |
| A module needs independent scaling/ownership/release | Extract that module behind API/event contract | Big-bang rewrite of all modules |
| Another service needs data | Owner's API or event subscription | Direct database access or shared tables |
| Caller needs immediate answer | Synchronous API with timeout/retry/circuit breaker | Deep synchronous call chains |
| Side effect can be eventual | Messaging with idempotent consumer and DLQ | Fire-and-forget with no retry/visibility |
| Multi-service write | Saga with compensation and idempotent steps | Distributed ACID transaction |
| Deploying to Kubernetes | Liveness/readiness/startup probes + SLOs | Probes that call slow dependencies or restart on transient load |
| Migrating a capability | Contract tests + strangler routing + rollback path | Dual-write without reconciliation |

## 7. Production checklist

- [ ] Each service has a business capability, owner, service boundary canvas, and extraction driver.
- [ ] Each service owns its data store; no cross-service table access or shared writes.
- [ ] API and event contracts are versioned, documented, and covered by contract tests.
- [ ] Synchronous calls define timeouts, retry budgets, circuit breakers, and idempotency keys.
- [ ] Asynchronous consumers are idempotent; retries, DLQ, and lag monitoring exist.
- [ ] Multi-service writes use sagas with compensation and observable progress.
- [ ] Liveness, readiness, and startup probes match actual health semantics; deployments are automated.
- [ ] Logs, metrics, traces, dashboards, alerts, SLOs, and an on-call owner exist per service.
- [ ] Service-to-service traffic uses authenticated TLS, least privilege, and secret management.
- [ ] Extraction uses contract tests, incremental routing, reconciliation, and rollback until SLOs are proven.

## 8. Pitfalls

1. **Microservices by code size:** splitting a small system creates distributed complexity without organizational benefit. Start with a modular monolith and extract only for a concrete driver.
2. **Shared database:** another service reading/writing tables creates hidden coupling and blocks independent deployment. Keep data private and use APIs/events.
3. **Distributed transactions:** two-phase commit across services is fragile and couples availability. Use sagas with idempotent steps and compensation.
4. **Sync call chains:** service A → B → C → D multiplies latency and failure probability. Prefer async for side effects and limit synchronous depth.
5. **Naive retries:** retrying non-idempotent writes duplicates side effects. Use idempotency keys and idempotent consumers.
6. **Bad readiness probes:** readiness checks that depend on non-critical systems or slow calls cause cascading outages; liveness probes that are too aggressive cause restart loops. Match probe semantics to health.
7. **No observability or ownership:** distributed failures are hard to diagnose without traces, logs, metrics, and an on-call owner. Design observability with the service, not after an incident.
8. **Big-bang extraction:** moving everything at once loses rollback and makes comparison impossible. Extract incrementally with strangler routing.

## 9. Verified example

Path: `code/java-architecture/` — run `./gradlew --no-daemon test build`.

- `architecture/service-boundary-canvas.md` documents `catalog`, `order`, and `inventory`: business capability, owned tables (`catalog_books`, `orders`, `inventory_stock`), public APIs, `OrderPlaced` async interaction, extraction triggers, failure modes/operations, and decomposition plan (contract tests, strangler migration, one module at a time).
- `ArchitectureArtifactsTest` (5 tests) verifies the canvas contains ownership, `OrderPlaced`, no cross-module table reads, interaction design, extraction triggers, failure modes, decomposition plan, idempotency, and strangler migration, plus ADR/matrix/checklist artifacts.
- `ModuleEventsIntegrationTest` (2 tests), `ModuleEventsRegistryTest` (1 test), and `ModuleEventsCleanupTest` (1 test) verify the event boundary and publication registry before extraction.
- `ModularMonolithTest`, `ModulithViolationTest`, and `ConsumerBoundaryTest` keep module boundaries and data ownership enforceable while the system stays a modular monolith.
- The full lab passes 41 tests on Java 27, Spring Boot 4.2.1, Spring Modulith 2.2.0, and ArchUnit 1.5.1.

## 10. Self-check

1. Which drivers justify extracting a module into a separate service?
2. What belongs on a service boundary canvas, and why is data ownership central?
3. When do you choose synchronous vs asynchronous communication?
4. How does a saga replace a distributed transaction, and what does it cost?
5. How do liveness, readiness, and startup probes differ, and what observability does a service need?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [microservices.io: Pattern: Microservice Architecture](https://microservices.io/patterns/microservices.html) | official | Service characteristics and trade-offs | 2026-12-23 |
| 2 | [microservices.io: Pattern: Database per service](https://microservices.io/patterns/data/database-per-service.html) | official | Private data ownership | 2026-12-23 |
| 3 | [microservices.io: Pattern: Messaging](https://microservices.io/patterns/communication-style/messaging.html) | official | Asynchronous communication and delivery concerns | 2026-12-23 |
| 4 | [microservices.io: Pattern: Idempotent Consumer](https://microservices.io/patterns/communication-style/idempotent-consumer.html) | official | At-least-once delivery and idempotent consumers | 2026-12-23 |
| 5 | [microservices.io: Pattern: Transactional outbox](https://microservices.io/patterns/data/transactional-outbox.html) | official | Reliable event publication without dual writes | 2026-12-23 |
| 6 | [microservices.io: Pattern: Saga](https://microservices.io/patterns/data/saga.html) | official | Distributed writes and compensation | 2026-12-23 |
| 7 | [Kubernetes Documentation: Kubernetes Components](https://kubernetes.io/docs/concepts/architecture/) | official | Control plane, nodes, Pods | 2026-12-23 |
| 8 | [Kubernetes Documentation: Liveness, Readiness and Startup Probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/) | official | Health probe semantics | 2026-12-23 |
| 9 | [Spring Modulith 2.2: Working with Application Events](https://docs.spring.io/spring-modulith/reference/events.html) | official | Event publication and externalization | 2026-12-23 |
| 10 | [Spring Modulith 2.2: Production-ready Features](https://docs.spring.io/spring-modulith/reference/production-ready.html) | official | Actuator, metrics, traces | 2026-12-23 |
| 11 | `sources/excerpts/09-microservices-boundaries.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-architecture/`), and verification record.
