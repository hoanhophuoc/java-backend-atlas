# ADR-0004: Transactional event publication registry

## Status

Accepted

## Context and Problem Statement

`OrderPlaced` is published inside the order transaction and consumed asynchronously by inventory. If the inventory listener fails after the order commits, a plain in-process listener loses the stock update. How should the modular monolith deliver cross-module events reliably without adding a broker?

## Decision Drivers

- Record every event publication in the same transaction as the business change.
- Mark publications complete only after the listener transaction succeeds.
- Allow failed publications to be inspected and resubmitted.
- Keep the option to externalize selected events to a broker later.

## Considered Options

- In-process events with no publication log (superseded ADR-0002).
- Transactional event publication registry via `spring-modulith-starter-jpa`.
- Message broker with an outbox from day one.

## Decision Outcome

Chosen option: transactional event publication registry. Spring Modulith's event publication registry writes an entry for each transactional event listener as part of the publisher transaction, marks it complete after a successful listener invocation, and keeps incomplete entries for resubmission. `@ApplicationModuleListener` provides the default async, after-commit, new-transaction listener semantics. The order module publishes `OrderPlaced`; the inventory module listens and reserves stock.

### Consequences

- Good, because a committed order with a failed inventory update leaves a durable publication entry that can be retried.
- Good, because the registry integrates with JPA and the existing PostgreSQL/H2 transaction.
- Good, because event externalization can be added later for selected events with `@Externalized`.
- Bad, because the publication table adds cleanup work; this lab uses `spring.modulith.events.completion-mode=delete` to bound growth.
- Bad, because async listeners make integration tests wait on state instead of asserting immediately.

## Confirmation

`ModuleEventsRegistryTest` asserts that `OrderPlaced` appears as a completed `EventPublication` and that inventory stock changes. `ModuleEventsIntegrationTest` uses the Modulith `Scenario` API to wait for the stock state change.

## Pros and Cons of the Options

### Transactional event publication registry

- Good, because publication and business data commit atomically.
- Good, because resubmission operations exist for incomplete publications.
- Bad, because it requires JPA/JDBC/Mongo persistence and cleanup configuration.

### Plain in-process events

- Good, because there is no extra table or infrastructure.
- Bad, because failures after commit are lost.

### Broker with outbox from day one

- Good, because it supports external consumers and independent scaling.
- Bad, because broker operation and schema evolution are premature for in-process modules.

## More Information

- [ADR-0002: In-process domain events without a publication log](0002-in-process-domain-events.md)
- [Service boundary canvas](../service-boundary-canvas.md)
- Spring Modulith 2.2.0 Working with Application Events documentation.
