---
id: packet.09.microservices-boundaries
chapter: 09.microservices-boundaries
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1", spring-modulith: "2.2.0" }
status: complete
---

# Research Packet: Microservices Boundaries and Decomposition

## Official excerpts (accessed 2026-12-23)

- microservices.io: Pattern: Microservice Architecture — https://microservices.io/patterns/microservices.html
  - Structures the application as a set of two or more independently deployable, loosely coupled services; each service consists of one or more subdomains (business capabilities) and is owned by the team that owns those subdomains; distributed operations use service collaboration patterns and each service typically has its own repository and deployment pipeline.
  - The pattern forces explicit service boundaries and decentralized data management, with trade-offs in productivity, operational complexity, and distributed-system failure modes.
- microservices.io: Pattern: Database per service — https://microservices.io/patterns/data/database-per-service.html
  - Each service owns its database and exposes data only through its API or events; other services must not access the tables directly.
  - Keeping the database private enables independent schema evolution and deployment, at the cost of replacing cross-service joins and transactions with composition, events, or sagas.
- microservices.io: Pattern: Messaging — https://microservices.io/patterns/communication-style/messaging.html
  - Messaging supports asynchronous communication styles and describes their benefits and drawbacks.
- microservices.io: Pattern: Idempotent Consumer — https://microservices.io/patterns/communication-style/idempotent-consumer.html
  - At-least-once delivery means a consumer must be idempotent so duplicate message delivery does not duplicate side effects.
- microservices.io: Pattern: Transactional outbox — https://microservices.io/patterns/data/transactional-outbox.html
  - A service saves outgoing messages in its database as part of the local transaction and a message relay publishes them, avoiding lost events and dual writes.
- microservices.io: Pattern: Saga — https://microservices.io/patterns/data/saga.html
  - A saga coordinates a sequence of local transactions across services using compensating transactions; it replaces distributed ACID transactions with eventual consistency.
- Kubernetes Documentation: Kubernetes Components — https://kubernetes.io/docs/concepts/architecture/
  - A Kubernetes cluster consists of a control plane and worker nodes; Pods are the smallest deployable units and run containers scheduled on nodes, with controllers managing desired state.
- Kubernetes Documentation: Configure Liveness, Readiness and Startup Probes — https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/
  - Liveness probes determine whether a container should be restarted; readiness probes determine whether a container is ready to receive traffic; startup probes protect slow-starting containers before liveness/readiness checks run.
- Spring Modulith 2.2 Reference: Working with Application Events — https://docs.spring.io/spring-modulith/reference/events.html
  - Event externalization can publish selected events annotated with `@Externalized` through broker-specific artifacts (Kafka, AMQP, JMS, Spring Messaging); publication registry supports retry/resubmission inside the monolith before extraction.
- Spring Modulith 2.2 Reference: Production-ready Features — https://docs.spring.io/spring-modulith/reference/production-ready.html
  - Spring Modulith exposes architectural information through a Spring Boot actuator endpoint and observes inter-module interaction through metrics and traces, providing a baseline for service observability.

## Books (in-scope locators)

- *Monolith to Microservices* (Newman): decomposition patterns, strangler fig migration, data migration, and extraction triggers.
- *Building Microservices 2e* (Newman): service boundaries, independent deployability, resilience, observability, and platform costs.
- *Software Architecture: The Hard Parts*: decomposition, data ownership, and coupling trade-offs.
- *Designing Data-Intensive Applications 2e*: reliability, scalability, consistency, and distributed system failure modes.

## Lab evidence (`code/java-architecture/`, 2026-12-23)

- Artifact `architecture/service-boundary-canvas.md` defines catalog/order/inventory capabilities, owned tables (`catalog_books`, `orders`, `inventory_stock`), public APIs, `OrderPlaced` async interaction, extraction triggers, failure modes/operations, and decomposition plan (contract tests, strangler migration, one module at a time).
- `ArchitectureArtifactsTest` (5 tests) verifies the canvas includes data ownership, `OrderPlaced`, no cross-module table reads, interaction design, extraction triggers, failure modes, decomposition plan, idempotency, and strangler migration.
- `ModuleEventsIntegrationTest`, `ModuleEventsRegistryTest`, and `ModuleEventsCleanupTest` verify the in-process event boundary and publication registry behavior that precedes extraction.
- Whole lab: `./gradlew --no-daemon test build` passes 41 tests on Java 27 / Spring Boot 4.2.1 / Spring Modulith 2.2.0 / ArchUnit 1.5.1.
