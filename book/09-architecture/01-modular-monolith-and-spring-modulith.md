---
id: 09.modular-monolith-and-spring-modulith
title: Modular Monolith and Spring Modulith
part: 09-architecture
chapter: 1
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
- modulith
---

# Modular Monolith and Spring Modulith

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** a big ball of mud is hard to change even without microservices; modular monolith gives clear boundaries and deferred deployment complexity.
- **Mental model:** modules = explicit public API + internal hidden packages + allowed dependencies; Spring Modulith verifies structure and records events; extract modules to services only when justified.
- **Learning outcomes:** design module boundaries; use Spring Modulith verification/events/observability; document module docs; evolve toward extraction.
- **Prerequisites / artifact:** Spring Boot, package/architecture basics; lab with Modulith modules, dependency tests, domain events, and module docs.

## 2. How it works (deep dive)

- Module design: cohesive business capabilities, public API packages, internal packages, dependency direction, cycles/illegal dependencies, shared kernel avoidance.
- Spring Modulith: `@Modulith`/`@ApplicationModule`, `@ApplicationModuleListener`, package conventions, `ApplicationModules.of(...).verify()`, named interfaces/open module types, allowed dependencies.
- Application events: `@DomainEvents`/`ApplicationEventPublisher`, transactional outbox/event externalization, `@Externalized`, event publication registry, persistence/replay/republish, idempotency.
- Module documentation: `Documenter`/PlantUML/C4 component diagrams, module canvas, generated docs/tests.
- Event-driven decoupling inside monolith: ordering, transaction boundaries (`@TransactionalEventListener`), after-commit semantics, failure handling/DLQ, async execution.
- Observability: module metrics/traces, event publication metrics, health.
- Testing modules: module-level integration tests, `Scenario`/`@ApplicationModuleTest`, dependency verification in build.
- Evolution: module extraction seams (events/API), strangler pattern, shared data/DB ownership, avoiding premature microservices.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / spring-modulith=2.0.x)

- **Version-pinned setup:** Boot 4.2.1, Spring Modulith 2.0.x (verify exact), Spring Framework 7.1, Java 25; Testcontainers for event registry/JPA.
- **Guided labs:** create order/book/catalog modules with API/internal boundaries; `verify()` failure/repair; domain event + transactional listener; externalized event registry test; generate module docs.
- **Best practices:** enforce boundaries in tests/build; keep API small/explicit; use events for cross-module decoupling; document modules; extract only with scaling/team need.
- **Code module (planned):** `code/java-spring-modulith/` — not written.

## 4. What changed, deprecated, or removed

- Spring Modulith 2.0 Boot 4/Spring Framework 7 compatibility, package/API changes (event publication registry/Jackson 3), and starter changes; verify docs/release notes.
- Boot 4/Spring 7 changes affecting module tests/events; deprecated APIs.
- Verify current Modulith version at research time.

## 5. Alternatives and trade-offs

- **Modular monolith vs microservices:** monolith gives simple deployment/transactions/low ops; microservices give independent scaling/deployments at distributed-systems cost.
- **ArchUnit vs Spring Modulith verification:** ArchUnit is general/flexible; Modulith understands application modules/events and generates docs; can combine.
- **In-process events vs external broker:** in-process is simple/transactional; broker adds decoupling/replay at ops complexity; externalization bridges.
- **Strong module boundaries vs package-private sharing:** strict APIs prevent coupling but require mappers/DTOs; pragmatism needed for small modules.
- **When to extract a module:** independent scaling/team ownership/compliance/release cadence; not just code size.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Mid-sized product with clear domains | Modular monolith + enforced boundaries | Early microservices sprawl |
| Cross-module side effects | Domain events + transactional listener/outbox | Direct repository access across modules |
| Need module diagrams | Spring Modulith Documenter/docs tests | Hand-maintained stale diagrams |
| Module needs independent scaling/team | Extract with API/event contract | Extracting without clear boundary |
| Complex event delivery | Outbox/event registry + idempotency | Fire-and-forget after-commit event only |

## 7. Production checklist

- [ ] Module boundaries verified in CI; no cycles/illegal dependencies.
- [ ] Public APIs documented; internal packages not referenced externally.
- [ ] Cross-module events/outbox semantics, retries, idempotency defined.
- [ ] Module docs/diagrams generated in sync with code.
- [ ] Extraction seams/ownership documented for future services.

## 8. Pitfalls

1. **Modules in name only** — shared repositories/entities everywhere; enforce package/API rules.
2. **Anemic events inside transactions** — listeners expect committed data or fail silently; use transactional/after-commit semantics.
3. **Synchronous event assumptions** — listeners coupled via exceptions/latency; design async/outbox where needed.
4. **Cyclic dependencies** — modules mutually depend; refactor via events/API or merge modules.
5. **Premature extraction** — distributed complexity without need; keep modular monolith until justified.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** Modulith app with verified modules, illegal dependency test, transactional domain event/outbox registry test, generated module docs, and extraction-seam ADR.
- **Evidence required at verification:** Gradle test output, Modulith verification/docs artifacts, and pinned Modulith/Boot citations.

## 10. Self-check

1. What makes a module boundary effective in a monolith?
2. How does Spring Modulith verify dependencies and generate docs?
3. How do in-process domain events interact with transactions?
4. When should a module become a separate service?

## 11. Sources

- **Target official sources:** Spring Modulith reference/Javadoc/release notes, Spring Boot 4.2 docs, Spring Framework 7.1 event/transaction docs.
- **Volume books:** Software Architecture: The Hard Parts; Building Microservices 2e; Monolith to Microservices.
- **Packet plan:** create `sources/excerpts/09-modular-monolith-and-spring-modulith.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
