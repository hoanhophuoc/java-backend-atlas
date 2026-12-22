---
id: 14.legacy-code-and-refactoring
title: Working with Legacy Code and Refactoring
part: 14-engineering-craft
chapter: 4
level: senior
status: outline
verified_at: null
versions:
  java: '25'
sources: []
prerequisites: []
related: []
tags:
- refactoring
- legacy
---

# Working with Legacy Code and Refactoring

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** most engineering work happens in existing code; safe change requires characterization tests, seams, and incremental refactoring instead of rewrites.
- **Mental model:** understand behavior/tests → create safety net (characterization/contract tests) → identify seams → small refactors/strangler steps → verify behavior preserved → deploy/observe.
- **Learning outcomes:** work with legacy code safely; write characterization tests; find seams; refactor with small steps/patterns; modernize framework/API incrementally.
- **Prerequisites / artifact:** testing/refactoring/CI; lab with legacy-style module, characterization tests, refactor steps, and before/after behavior evidence.
- **Code module (planned):** `code/java-legacy-refactor/` — not written.

## 2. How it works (deep dive)

- Legacy code reality: missing tests, tight coupling, hidden behavior, outdated dependencies; risk of change;
- Characterization/golden-master tests: capture current behavior (not desired), approval testing, snapshot/OCR, contract tests; handling nondeterminism (clock/random/external I/O).
- Finding seams: extract method/class, wrap external dependencies, introduce interfaces/ports, dependency injection, parameterize, break static/singleton dependencies.
- Safe refactoring catalog (Fowler): extract function/variable/class, inline, rename, move method/field, replace conditional, introduce parameter object, remove duplication/feature envy, split phase; two hats (refactor vs feature).
- Legacy dependency/framework migration: strangler fig, branch by abstraction, adapter/anticorruption layer, feature flags, dual-run/parallel run, incremental Spring Boot/Java upgrades, deprecation inventory.
- Testing strategy for legacy: risk-based tests, transaction/DB/container tests, golden files, approvals, property tests; test pyramid vs cost.
- Process/team: code archaeology, documentation of behavior, delete dead code, boy-scout rule, small PRs, monitoring/rollback; avoiding big-bang rewrites.
- When rewrite is justified: failing architecture/constraints, cost/risk analysis, migration plan with coexistence; most of the time incremental path wins.
- AI-assisted refactoring caution: verify behavior/tests, don't trust generated patches without comprehension.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Java 25, Boot 4.2.1, JUnit 6/AssertJ, Testcontainers, ArchUnit, Git/worktree; examples from legacy-style module.
- **Guided labs:** characterize untested module; add seams/DI; refactor a large method/class with tests after each step; adapt legacy integration via ACL/strangler; upgrade a deprecated API incrementally.
- **Best practices:** preserve behavior before changing it; small verified steps; tests as safety net; feature flags/deploy frequently; remove dead code; document discovered behavior.
- **Code module (planned):** `code/java-legacy-refactor/` — not written.

## 4. What changed, deprecated, or removed

- Java 25 deprecations/removals affecting legacy APIs, Spring Boot 4/Spring Framework 7 migration changes, Hibernate 7/Jackson 3; verify official migration docs.
- Refactoring/approval-testing tool versions (JUnit 6/approvaltests etc.); verify.
- Update upgrade-path advice for Boot 4.2/Jakarta baseline.

## 5. Alternatives and trade-offs

- **Incremental refactor vs rewrite:** refactor preserves value/behavior with controlled risk; rewrite can simplify fundamentally broken design but high risk/uncertain payoff.
- **Characterization tests vs redesign tests:** characterization captures current behavior quickly; redesign tests express new behavior; use characterization before change.
- **Strangler/parallel run vs big-bang cutover:** strangler limits blast radius but requires coexistence; big-bang is fast but risky/rollback hard.
- **Feature flags vs long branches:** flags enable incremental deploy/rollback; branches delay integration/conflict.
- **Delete dead code vs keep caution:** deleting reduces maintenance; verify usage/runtime/legacy consumers first.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Untested legacy behavior | Characterization/golden tests | Refactor without safety net |
| Replace old framework/module | Strangler/ACL + parallel run | Big-bang rewrite |
| Large method/class | Extract/seams in small steps | Refactor+feature in one change |
| Nondeterministic legacy code | Inject clock/random/external seams | Flaky characterization tests |
| Suspected dead code | Usage analysis + safe removal | Deleting without proof |

## 7. Production checklist

- [ ] Safety net tests cover critical legacy behavior and edge cases.
- [ ] Refactor steps small, behavior-preserving, reviewed/deployed often.
- [ ] Seams/ACL isolate legacy dependencies; migration plan + rollback.
- [ ] Dead code/deprecated APIs tracked and removed safely.
- [ ] Nondeterminism controlled; monitoring/rollback ready.

## 8. Pitfalls

1. **Refactoring without tests** — behavior changes silently; characterize first.
2. **Big-bang rewrite** — years/lost requirements; incremental strangler with measurable steps.
3. **Mixing refactor and feature** — review/debug hard; separate commits/PRs.
4. **Characterization tests coupled to implementation** — break on safe refactors; assert observable behavior.
5. **Leaving dead code/flags forever** — complexity accumulates; remove after rollout.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** legacy-style module with hidden behavior; characterization tests; extract seams/refactor in steps with tests after each; strangler/ACL migration sketch; before/after evidence.
- **Evidence required at verification:** Gradle test output after each step, diff/refactor artifacts, and official refactoring/Spring docs.

## 10. Self-check

1. Why are characterization tests useful before refactoring?
2. What is a seam, and how do you introduce one?
3. How does strangler fig reduce migration risk?
4. When is a rewrite justified over incremental refactoring?

## 11. Sources

- **Target official sources:** Spring Boot 4/Spring Framework 7 migration docs, Java 25 migration guide, JUnit/Testcontainers docs, ArchUnit docs.
- **Volume books:** Working Effectively with Legacy Code; Refactoring 2e; Monolith to Microservices; The Pragmatic Programmer.
- **Packet plan:** create `sources/excerpts/14-legacy-code-and-refactoring.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
