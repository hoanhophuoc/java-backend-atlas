# ADR-0002: In-process domain events without a publication log

## Status

Superseded by [ADR-0004](0004-transactional-event-publication-registry.md)

## Context and Problem Statement

Order placement must update inventory without making the order module call inventory directly. In-process Spring application events decouple the modules, but an asynchronous listener can fail after the order transaction commits. Should cross-module events be delivered without durable publication tracking?

## Decision Drivers

- Keep order and inventory independent at compile time.
- Avoid losing side effects when a listener fails after commit.
- Keep event delivery observable and recoverable.

## Considered Options

- Plain in-process Spring events with no publication log.
- Transactional event publication registry with retry/resubmission.
- External message broker for every module interaction.

## Decision Outcome

Originally chosen: plain in-process events. This was later superseded by ADR-0004 because the publication log is needed to recover failed listeners. The event-based interaction model remains.

### Consequences

- The order module publishes `OrderPlaced`; inventory reacts without a direct dependency on orders.
- Without durable tracking, a failed listener has no retry record; ADR-0004 adds that record.

## Confirmation

Superseded; see ADR-0004 confirmation and `ModuleEventsRegistryTest`.

## Pros and Cons of the Options

### Plain in-process events

- Good, because it is the smallest possible decoupling mechanism.
- Bad, because failure after commit loses the side effect unless the listener implements its own safety net.

### Transactional event publication registry

- Good, because failures are recorded and can be resubmitted.
- Bad, because it adds a table and operational cleanup work.

### External broker for every module interaction

- Good, because it supports cross-application consumers.
- Bad, because it adds broker operations for interactions that still live in one process.

## More Information

- [ADR-0004: Transactional event publication registry](0004-transactional-event-publication-registry.md)
- Spring Modulith 2.2.0 Working with Application Events documentation.
