# ADR-0001: Modular monolith with Spring Modulith

## Status

Accepted

## Context and Problem Statement

The Book Commerce product has three business capabilities — catalog, orders, and inventory — and a small team. We need clear module boundaries so features do not become a big ball of mud, but we do not yet need independent deployments, independent data stores, or distributed operations. Should the system start as microservices or as a modular monolith?

## Decision Drivers

- Keep one deployment and local ACID transactions for current scale.
- Enforce module boundaries in code so future extraction stays possible.
- Keep build, test, and local development feedback fast for a small team.
- Avoid distributed tracing, network failure handling, and multi-service releases before a real driver exists.

## Considered Options

- Modular monolith with Spring Modulith verification and event-based module interaction.
- Microservices per bounded context from day one.
- Layered monolith with package conventions and code review only.

## Decision Outcome

Chosen option: "Modular monolith with Spring Modulith verification and event-based module interaction", because it keeps the operational simplicity of one Spring Boot application while making module ownership and dependencies executable fitness functions. Modules expose a public API in their base package and keep implementation in `internal` subpackages; cross-module work uses events.

### Consequences

- Good, because one transaction and one deployment keep consistency and operations simple.
- Good, because `ApplicationModules.of(ArchitectureApplication.class).verify()` blocks cycles and access to other modules' internals in CI.
- Good, because a module can later be extracted behind its API and events.
- Bad, because all modules share one runtime, so a memory leak or blocking call can affect the whole application.
- Bad, because module boundaries require discipline in package layout and event design.

## Confirmation

`ModularMonolithTest` runs Spring Modulith verification, checks the expected modules, and generates module documentation. `HexagonalArchitectureTest` and fixture tests in `ModulithViolationTest` confirm the fitness function fails for illegal dependencies.

## Pros and Cons of the Options

### Modular monolith with Spring Modulith

- Good, because boundaries are verified automatically.
- Good, because transactions stay local and deployment stays simple.
- Bad, because scaling is per application, not per module.

### Microservices per bounded context

- Good, because each service can deploy and scale independently.
- Bad, because network calls, data ownership, contracts, and observability become immediate costs.
- Bad, because the team has no current independent release or scaling driver.

### Layered monolith with review only

- Good, because it has no framework learning cost.
- Bad, because boundaries erode under delivery pressure and are not executable.

## More Information

- [ADR-0002: In-process domain events without a publication log](0002-in-process-domain-events.md)
- [ADR-0003: Module-owned database tables](0003-database-per-module.md)
- Spring Modulith 2.2.0 Fundamentals and Verifying Application Module Structure documentation.
