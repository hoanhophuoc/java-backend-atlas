---
id: 14.refactoring-brownfield-codebases
title: Refactoring Brownfield Codebases
part: 14-engineering-craft
chapter: 4
level: senior
status: outline
verified_at: null
versions:
  java: '27'
sources: []
prerequisites: []
related: []
tags:
- refactoring
- brownfield
---

# Refactoring Brownfield Codebases

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** most engineering work happens in existing systems; safe change needs characterization tests, seams, and small refactors instead of risky rewrites.
- **Mental model:** understand behavior and tests → create a safety net (characterization/contract tests) → identify seams → small refactors and strangler steps → verify preserved behavior → deploy and observe.
- **Learning outcomes:** change brownfield code safely; write characterization tests; find and introduce seams; refactor in small verified steps; modernize dependencies and APIs incrementally.
- **Prerequisites / artifact:** testing, refactoring, CI; lab with an existing-style module, characterization tests, refactor steps, and before/after behavior evidence.
- **Code module (planned):** `code/java-brownfield-refactor/` — not written.

## 2. How it works (deep dive)

- Brownfield realities: missing tests, tight coupling, undocumented behavior, risky dependencies, and change risk.
- Characterization and golden-master tests: capture current behavior, approval testing, snapshot tests, contract tests, and handling nondeterminism (clock, random, external I/O).
- Finding seams: extract method/class, wrap external dependencies, introduce interfaces/ports, dependency injection, parameterize, and break static/singleton coupling.
- Refactoring catalog: extract function/variable/class, inline, rename, move method/field, replace conditional, introduce parameter object, remove duplication, split phase; keep refactor and feature hats separate.
- Incremental modernization: strangler fig, branch by abstraction, adapter/anti-corruption layer, feature flags, parallel run, and bounded Spring Boot 4.2.1/Java 27 upgrades.
- Testing strategy: risk-based tests, transaction/database/container tests, golden files, approvals, property tests, and test pyramid cost decisions.
- Process and team: code archaeology, documenting discovered behavior, deleting dead code safely, boy-scout rule, small PRs, monitoring, and rollback; avoid big-bang rewrites.
- When rewrite is justified: failing architecture or constraints, cost/risk analysis, coexistence plan; most cases favor incremental change.
- AI-assisted refactoring caution: verify behavior and tests; never trust generated patches without comprehension.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Java 27, Spring Boot 4.2.1, JUnit 6.1.3/AssertJ, Testcontainers 2.0.5, ArchUnit, Gradle 9.9.4, Git/worktree; examples from an existing-style module.
- **Guided labs:** characterize an untested module; add seams/DI; refactor a large method/class with tests after each step; adapt an integration through an anti-corruption layer/strangler; upgrade a dependency incrementally.
- **Best practices:** preserve behavior before changing it; small verified steps; tests as safety net; feature flags and frequent deploys; remove dead code; document discovered behavior.
- **Code module (planned):** `code/java-brownfield-refactor/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Current refactoring techniques for Java 27 and Spring Boot 4.2.1 codebases.
- Characterization tests, approval testing, Strangler Fig, and safe dependency changes.

## 5. Alternatives and trade-offs

- **Incremental refactor vs rewrite:** refactoring preserves value and behavior with controlled risk; a rewrite can simplify a broken design but carries high risk and uncertain payoff.
- **Characterization tests vs redesign tests:** characterization captures current behavior quickly; redesign tests express new behavior; use characterization before change.
- **Strangler/parallel run vs big-bang cutover:** strangler limits blast radius but requires coexistence; big-bang is fast but risky and hard to roll back.
- **Feature flags vs long branches:** flags enable incremental deploy and rollback; branches delay integration and cause conflicts.
- **Delete dead code vs keep caution:** deleting reduces maintenance; verify usage, runtime, and consumers first.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Untested behavior | Characterization/golden tests | Refactor without safety net |
| Replace framework or module | Strangler/anti-corruption layer + parallel run | Big-bang rewrite |
| Large method/class | Extract/seams in small steps | Refactor and feature in one change |
| Nondeterministic code | Inject clock/random/external seams | Flaky characterization tests |
| Suspected dead code | Usage analysis + safe deletion | Deleting without proof |

## 7. Production checklist

- [ ] Safety-net tests cover critical behavior and edge cases.
- [ ] Refactor steps are small, behavior-preserving, reviewed, and deployed often.
- [ ] Seams and anti-corruption layers isolate external dependencies; rollback plan exists.
- [ ] Dead code and unused APIs are tracked and removed safely.
- [ ] Nondeterminism is controlled; monitoring and rollback are ready.

## 8. Pitfalls

1. **Refactoring without tests** — behavior changes silently; characterize first.
2. **Big-bang rewrite** — years lost and requirements drift; use measurable strangler steps.
3. **Mixing refactor and feature** — review and debugging become hard; separate commits and PRs.
4. **Characterization tests coupled to implementation** — break on safe refactors; assert observable behavior.
5. **Leaving dead code and flags forever** — complexity accumulates; remove after rollout.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** existing-style module with hidden behavior; characterization tests; extract seams and refactor in steps with tests after each; strangler/anti-corruption-layer sketch; before/after evidence.
- **Evidence required at verification:** Gradle test output after each step on Java 27, diff/refactor artifacts, and official refactoring/Spring docs.

## 10. Self-check

1. Why are characterization tests useful before refactoring?
2. What is a seam, and how do you introduce one?
3. How does strangler fig reduce migration risk?
4. When is a rewrite justified over incremental refactoring?

## 11. Sources

- **Target official sources:** Spring Boot 4.2.1 and Spring Framework 7.1.1 reference docs, Java 27 API docs, JUnit 6.1.3/Testcontainers 2.0.5 docs, ArchUnit docs.
- **Volume books:** Working Effectively with Legacy Code; Refactoring 2e; Monolith to Microservices; The Pragmatic Programmer.
- **Packet plan:** create `sources/excerpts/14-refactoring-brownfield-codebases.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
