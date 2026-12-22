---
id: 09.architecture-tradeoffs-and-adrs
title: Architecture Trade-offs and ADRs
part: 09-architecture
chapter: 4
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
- adr
---

# Architecture Trade-offs and ADRs

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** architecture is a series of trade-offs under uncertainty; undocumented decisions get relitigated and outlive their context.
- **Mental model:** decision context → forces/constraints → options with trade-offs → decision → consequences/risks → review trigger; capture as ADR and validate with fitness functions.
- **Learning outcomes:** write good ADRs; evaluate architectural trade-offs; use ATAM/quality attributes; create fitness functions; review/revise decisions.
- **Prerequisites / artifact:** architecture chapters 01–03; lab with ADR set and trade-off matrix for a real decision.

## 2. How it works (deep dive)

- Quality attributes: performance/scalability/availability/security/maintainability/cost; scenarios (six-part utility trees), constraints, assumptions.
- Trade-off analysis: options/decision matrix, sensitivity/evolution points (ATAM), build vs buy, reversibility/one-way doors, risk registers.
- ADR format and lifecycle: title/status/context/decision/consequences/alternatives/links; MADR/Nygard templates; superseding/amending; numbering/location/size.
- Decision records in practice: RFC vs ADR vs design doc; review cadence/approvers; communicating decisions; linking to code/tickets; avoiding stale ADRs.
- Architecture fitness functions: dependency rules (ArchUnit/Modulith), performance budgets, API compatibility checks, security/config checks in CI.
- Reversible vs irreversible decisions; proof-of-concept/spikes; strangler/migration strategy; documenting unknowns.
- Stakeholder/communication: risks in business terms, cost/operability, review checklists.

## 3. Modern usage (general engineering / spring context)

- **Version-pinned setup:** ADR templates in repo (`docs/adr` or meta), ArchUnit/Spring Modulith checks, CI fitness functions; examples from Spring Boot 4.2 stack.
- **Guided labs:** write 3 linked ADRs (e.g. modular monolith vs microservices, RabbitMQ vs Kafka, Postgres vs Mongo); build trade-off matrix; add ArchUnit/Modulith fitness check; run an architecture review with utility scenarios.
- **Best practices:** one decision per ADR; state alternatives/consequences honestly; date/status/version; link code/tests; supersede rather than rewrite history; automate constraints where possible.
- **Artifact (planned):** ADR template + worked ADR examples + review checklist + fitness-function examples — not written.

## 4. What changed, deprecated, or removed

- Refresh examples when Boot/Spring versions or recommended patterns change; keep ADR format/tooling references current.
- Update fitness-function tooling versions (ArchUnit/Modulith/CI tools) as pinned stack changes.
- Mark superseded ADRs instead of deleting historical decisions.

## 5. Alternatives and trade-offs

- **ADR vs RFC vs design doc:** ADR records one decision/consequences; RFC invites broad review; design doc covers full solution; use together.
- **Short Nygard ADR vs MADR:** Nygard is concise; MADR adds options/confirmation sections; choose team template and stay consistent.
- **ADRs in repo vs wiki:** repo keeps them versioned/close to code; wiki is searchable but can drift; repo preferred.
- **Automated fitness functions vs review only:** automation prevents erosion; reviews catch novel issues; combine.
- **When not to write an ADR:** trivial reversible choices with no lasting consequence; record team conventions instead.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Hard-to-reverse architecture choice | ADR with alternatives/consequences + review | Tribal knowledge/chat-only decision |
| New framework/broker/store | Decision matrix + spike + ADR | Choosing by trend |
| Decision changed later | New superseding ADR linking old | Editing old ADR silently |
| Prevent architecture erosion | Automated fitness functions in CI | Relying only on code review |
| Cross-team impact | RFC/design review + ADR | Hidden local decision |

## 7. Production checklist

- [ ] ADR template/status lifecycle documented and used.
- [ ] Key decisions link context, alternatives, consequences, risks, owners.
- [ ] Fitness functions automate critical constraints in CI.
- [ ] Superseded/stale ADRs marked with links.
- [ ] Architecture reviews include quality-attribute scenarios and stress points.

## 8. Pitfalls

1. **ADR without alternatives/consequences** — reads like a press release; document rejected options and costs.
2. **Decision log disconnected from code** — no one finds/updates it; keep in repo, link from PRs/tests.
3. **Rewriting history** — loses why past choices made sense; supersede instead.
4. **No fitness functions** — architecture drifts quietly; enforce key rules in CI.
5. **Analysis paralysis** — endless matrices; timebox with reversibility and spike evidence.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** 3 ADRs (monolith vs services, broker choice, DB choice), trade-off matrix, ArchUnit/Modulith fitness test, review checklist; no verified claims about non-existent code.
- **Evidence required at verification:** complete ADR artifacts, runnable fitness check output, and cited sources.

## 10. Self-check

1. What sections make an ADR useful?
2. How do you evaluate options against quality attributes?
3. Why should decisions be superseded rather than rewritten?
4. Which architecture rules can be automated as fitness functions?

## 11. Sources

- **Target official sources:** ArchUnit docs, Spring Modulith docs, ADR/MADR and ATAM references, Spring Boot 4.2 docs for examples.
- **Volume books:** Fundamentals of Software Architecture; Software Architecture: The Hard Parts; Building Evolutionary Architectures; Documenting Architecture Decisions.
- **Packet plan:** create `sources/excerpts/09-architecture-tradeoffs-and-adrs.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
