---
id: 09.ddd-strategic-and-tactical
title: 'DDD: Strategic and Tactical Patterns'
part: 09-architecture
chapter: 2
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
- ddd
---

# DDD: Strategic and Tactical Patterns

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** domain complexity is the main source of long-term software cost; DDD gives language, boundaries, and modeling tools to keep code aligned with business rules.
- **Mental model:** strategic DDD (bounded contexts, ubiquitous language, context maps) shapes boundaries; tactical DDD (entities/value objects/aggregates/repositories/domain events/services) shapes code.
- **Learning outcomes:** discover bounded contexts/context maps; model aggregates/invariants; use value objects/domain events; choose tactical patterns pragmatically in Spring.
- **Prerequisites / artifact:** Spring/JPA basics, architecture thinking; lab with event storming artifact, context map, aggregate model, and domain tests.

## 2. How it works (deep dive)

- Strategic DDD: domain/subdomain, bounded context, ubiquitous language, context map patterns (partnership, shared kernel, customer-supplier, ACL, conformist, open host), event storming/domain storytelling.
- Context integration: shared kernel cost, anticorruption layer mapping, published language, team/ownership alignment (Conway’s law).
- Tactical building blocks: entity identity, value objects, invariants, aggregate root/consistency boundary, references by ID, domain events, domain services, factories, repositories, specifications.
- Aggregates/transactions: one aggregate per transaction, eventual consistency across aggregates, optimistic locking/version, avoiding anemic models.
- Mapping to Spring/JPA: entity vs domain model separation (rich domain + persistence mapping), aggregate repositories, domain events, `@Embeddable`/converters, ID generation, lazy loading pitfalls.
- Subdomains/core/supporting/generic: build vs buy, off-the-shelf for generic subdomains; investment in core domain.
- Boundaries/over-engineering: when DDD is worth it, avoiding ceremony for CRUD, using modular monolith/microservices boundaries, evolving model.
- Testing domain model: pure unit tests of invariants/value objects/aggregates, property tests, event assertions.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring Data JPA/Hibernate 7, Spring Modulith context for boundaries; Java 25 records/value objects; Testcontainers for persistence tests.
- **Guided labs:** event storming for book lending/order domain; context map; rich aggregate with invariants/value objects; domain events + Spring persistence mapping; unit + integration tests.
- **Best practices:** ubiquitous language in code/tests; keep aggregates small; enforce invariants inside aggregate; map persistence separately; document context map; model only complexity that pays off.
- **Code module (planned):** `code/java-ddd-model/` — not written.

## 4. What changed, deprecated, or removed

- JPA/Hibernate 7 mapping details, Spring Modulith context integration, Java records/value-object style; verify pinned framework changes.
- DDD library/tooling deprecations if examples use them; keep framework-agnostic principles clear.
- Update examples where Boot 4/Spring 7 changes repositories/events.

## 5. Alternatives and trade-offs

- **Rich domain model vs transactional script/CRUD:** rich model fits complex invariants; scripts fit simple CRUD and are cheaper.
- **Full DDD vs lightweight tactical patterns:** full strategic DDD helps large domain/team boundaries; lightweight value objects/aggregates may suffice locally.
- **Separate domain vs JPA entity model:** separation preserves domain purity but needs mapping; direct JPA entities are simpler but couple domain to persistence.
- **Microservice per bounded context vs modular monolith modules:** contexts can be modules until deployment independence is needed.
- **When not to use DDD:** simple data-entry/admin apps, generic subdomains, short-lived prototypes.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Complex business invariants | Aggregates/value objects/domain services | Anemic getters/setters everywhere |
| Multiple teams/domains | Bounded contexts + context map | One shared model across all teams |
| Legacy/external model mismatch | Anticorruption layer | Spreading external schema into domain |
| Simple CRUD subdomain | Simple service + database | Heavy DDD ceremony |
| Cross-aggregate change | Domain events/sagas/eventual consistency | One huge aggregate transaction |
| Generic subdomain | Buy/adopt standard tool | Custom-building all generic logic |

## 7. Production checklist

- [ ] Context boundaries/language documented; ownership clear.
- [ ] Aggregates small, invariants enforced, transaction boundaries intentional.
- [ ] External models isolated via ACL/DTO mapping.
- [ ] Domain tests cover invariants and domain events.
- [ ] Generic subdomains reuse standard/bought solutions; complexity justified.

## 8. Pitfalls

1. **Anemic domain with logic in services** — invariants scattered; model behavior in aggregates/value objects.
2. **Huge aggregates** — lock contention/transaction bloat; keep aggregate small, use events across aggregates.
3. **Shared kernel gone wild** — hidden coupling; limit shared kernel or use explicit contracts.
4. **Domain polluted by JPA/HTTP** — persistence/transport concerns leak; separate mappings where complexity warrants.
5. **DDD everywhere** — ceremony/cost without complexity; apply selectively.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** loan/order aggregate with value objects and invariants; repository mapping; domain event test; context map/event-storming artifact; CRUD contrast example.
- **Evidence required at verification:** Gradle unit/integration tests, model artifacts, and official/DDD references with book locators.

## 10. Self-check

1. What is the difference between a bounded context and a subdomain?
2. What consistency rule defines an aggregate boundary?
3. When do you use value objects, domain events, and domain services?
4. Why is one aggregate per transaction a useful rule?

## 11. Sources

- **Target official sources:** Spring Data JPA/Spring Modulith reference for implementation mapping; domain/Domain-Driven Design canonical references.
- **Volume books:** Domain-Driven Design (Evans); Implementing Domain-Driven Design (Vernon); Learning Domain-Driven Design (Khononov); Software Architecture: The Hard Parts.
- **Packet plan:** create `sources/excerpts/09-ddd-strategic-and-tactical.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
