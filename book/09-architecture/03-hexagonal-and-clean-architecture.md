---
id: 09.hexagonal-and-clean-architecture
title: Hexagonal and Clean Architecture
part: 09-architecture
chapter: 3
level: middle
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- architecture
---

# Hexagonal and Clean Architecture

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** framework and infrastructure coupling makes domain logic hard to test/change; ports-and-adapters isolate core logic at a pragmatic cost.
- **Mental model:** domain/application core defines ports (interfaces); adapters implement inbound (HTTP/messaging) and outbound (DB/HTTP/broker); dependencies point inward.
- **Learning outcomes:** define ports/adapters and dependency direction; map Spring beans/transactions; test core without frameworks; avoid over-layering.
- **Prerequisites / artifact:** DDD/modules, Spring DI; lab refactoring a service into core/ports/adapters with tests.

## 2. How it works (deep dive)

- Core concepts: hexagonal/ports-and-adapters, clean architecture layers (entities/use cases/interface adapters/frameworks), dependency rule/inversion, boundaries.
- Ports: inbound ports (use-case interfaces/application services), outbound ports (repositories, gateways, event publishers), command/query signatures, DTO mapping.
- Adapters: REST controllers, messaging listeners, JPA repositories, external HTTP clients, file storage; anti-corruption mapping; error translation across boundaries.
- Spring wiring: composition root/config, adapter beans implementing ports, transactional boundaries in application/service layer vs adapters, `@Service`/`@Component` placement, avoiding annotations in domain.
- Testing: unit tests of use cases with in-memory/fake adapters; adapter tests with Testcontainers/slices; contract tests at ports.
- Pragmatism: package-by-feature + ports only where boundaries matter; avoid mapper/interface explosion, ceremony, duplicate DTOs for trivial CRUD.
- Interaction with modular monolith/DDD/microservices: module API = ports; anticorruption layers; extraction readiness.
- Worked refactor: before/after package layout, dependency tests (ArchUnit) enforcing direction.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring DI/transactions, JPA/Testcontainers, ArchUnit (version verified), Java 27 records; package layout examples.
- **Guided labs:** refactor order/book service into domain/application/adapters; in-memory fake repository test; JPA adapter test; ArchUnit dependency rule test; controller mapping test.
- **Best practices:** dependencies inward; use cases own transactions; keep domain framework-free; map at adapters; test core with fakes; apply only where complexity warrants.
- **Code module (planned):** `code/java-hexagonal/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Hexagonal and clean architecture with Spring Framework 7.1.1 dependency injection and ports/adapters.
- Testing boundaries and package rules with ArchUnit and Spring Modulith.

## 5. Alternatives and trade-offs

- **Layered architecture vs hexagonal/clean:** layered is simple/familiar but can couple core to persistence; ports/adapters isolate core at more interfaces/mappers.
- **Full clean architecture vs pragmatic ports:** full layers help large domains/long-lived systems; lightweight ports avoid ceremony in small services.
- **Separate domain/persistence models vs shared JPA entities:** separation decouples/preserves invariants; shared entities reduce mapping code but couple core to JPA.
- **Use-case classes vs application services:** one use-case class improves cohesion/testability; combined service is simpler for small domains.
- **When not to apply:** simple CRUD, tiny services, prototypes; package-by-feature with clear boundaries may suffice.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Complex domain with multiple integrations | Core + inbound/outbound ports | Domain importing Spring/JPA/HTTP directly |
| External system model mismatch | Dedicated ACL adapter | Leaking vendor types into core |
| Core logic testing | Fake/in-memory outbound adapters | Spring context for every domain test |
| Transaction boundary | Application/use-case service | Controller/JPA repository owning business flow |
| Small CRUD service | Simple layered/package-by-feature | Interfaces for every class |

## 7. Production checklist

- [ ] Dependency direction enforced (ArchUnit/build checks).
- [ ] Use cases/transactions mapped clearly; adapters translate errors/DTOs.
- [ ] Core tests run without framework/containers; adapters have integration tests.
- [ ] External models isolated via ACL.
- [ ] Package structure documented; ceremony proportional to complexity.

## 8. Pitfalls

1. **Interface explosion** — a port per method/class with one implementation; add ports for boundaries, not ceremony.
2. **Leaky domain annotations** — JPA/HTTP/Jackson annotations in core; keep core clean or accept documented pragmatism.
3. **Transactions in wrong layer** — controllers/adapters opening transactions around business flows; put boundaries in use cases.
4. **Mapper bugs/duplication** — many DTO layers drift; limit layers and test mappings.
5. **No enforcement** — architecture erodes; add dependency tests/review.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** before/after service refactor with core/use cases/ports/adapters, fake adapter unit tests, JPA adapter integration test, ArchUnit rule, controller test.
- **Evidence required at verification:** Gradle test output, package/dependency diagram, and official references.

## 10. Self-check

1. What is the dependency rule in hexagonal/clean architecture?
2. How do inbound and outbound ports differ?
3. Where do Spring transactions belong, and why?
4. When is full clean architecture over-engineering?

## 11. Sources

- **Target official sources:** Spring Framework 7.1.1 DI/transaction docs, Spring Data JPA docs, ArchUnit docs, Boot 4.2.1 docs.
- **Volume books:** Get Your Hands Dirty on Clean Architecture; Clean Architecture (Martin); Implementing Domain-Driven Design; Software Architecture: The Hard Parts.
- **Packet plan:** create `sources/excerpts/09-hexagonal-and-clean-architecture.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
