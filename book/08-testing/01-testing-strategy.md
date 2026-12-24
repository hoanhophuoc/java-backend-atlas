---
id: 08.testing-strategy
title: Testing Strategy and the Test Pyramid
part: 08-testing
chapter: 1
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
- testing
---

# Testing Strategy and the Test Pyramid

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** tests should buy confidence at sustainable cost; without strategy, teams get slow suites, useless mocks, and production gaps.
- **Mental model:** test portfolio by risk/speed/confidence — unit, slice, integration, contract, E2E, performance/security; each has a purpose and ownership.
- **Learning outcomes:** choose test level per risk; design deterministic test data/builders; manage flakiness; measure useful coverage; plan CI budgets and legacy testing.
- **Prerequisites / artifact:** Spring Boot basics, testing basics; lab with a test strategy map and a refactored test suite plan.

## 2. How it works (deep dive)

- Test levels and quadrants: unit, integration, contract, E2E, exploratory/manual; cost/feedback speed/confidence trade-offs.
- Test doubles: dummy/stub/spy/mock/fake; when mocks hide integration bugs; contract/sociable tests.
- Test design: arrange-act-assert, Given-When-Then, one behavior per test, naming, black-box behavior, edge cases/equivalence classes.
- Test data: builders/object mothers, factories, fixtures, isolation, cleanup, deterministic clocks/IDs/randomness, database per test/transaction rollback.
- Flakiness: timing, shared state, ordering, concurrency, network/Docker, external clocks; detection/quarantine/root-cause fixes.
- Coverage: line/branch/mutation/contract coverage; meaningful tests vs aiming for 100%; risk-based coverage.
- CI/feedback: test pyramid budgets, parallelization, test splitting, caching, environment/containers, fast PR checks vs nightly integration/performance.
- Brownfield test strategy: characterization tests, seams, strangler, risk backlog, pairing/monitoring; test debt tracking.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / junit=6.1.3 / testcontainers=2.0.5)

- **Version-pinned setup:** JUnit 6.1.3, AssertJ, Boot 4.2.1 test slices, Testcontainers 2.0.5, Java 27; example test plan mapped to CI stages.
- **Guided labs:** classify existing tests by level; rewrite a brittle mock test into a slice/integration test; add test data builder/clock injection; measure test times/flakiness.
- **Best practices:** test behaviors/risks; keep unit tests fast; use real infra where risk is high; make tests deterministic/isolated; track flaky rate and suite duration.
- **Artifact (planned):** test strategy matrix, test review checklist, flaky-test runbook — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Current test portfolio using JUnit 6.1.3, Testcontainers 2.0.5, and Spring Boot 4.2.1 test slices.
- Cost/speed trade-offs and deterministic CI design.

## 5. Alternatives and trade-offs

- **Many unit tests vs fewer integration tests:** units are fast/isolated; integration catches wiring/SQL/serialization; balance by risk.
- **Mock-heavy vs real-infra tests:** mocks are fast/stable; real DB/broker catches real failures at container/CI cost.
- **Coverage target vs risk-based tests:** targets can become vanity; focus on critical behaviors and mutation/contract checks.
- **E2E vs contract tests:** E2E gives end-to-end confidence but slow/flaky; contract tests catch interface drift faster.
- **When to skip a test:** trivial getters/config or behavior already covered at a cheaper layer; don't duplicate assertions.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Pure domain rule | Fast unit test | Spring context |
| Controller validation/error mapping | `@WebMvcTest` slice | Full E2E |
| Real SQL/transaction behavior | Integration test + Testcontainers | H2-only test for PostgreSQL-specific logic |
| Cross-service contract | Contract test/pact/schema check | Brittle full E2E for every change |
| Critical user journey | Small E2E smoke set | Huge slow E2E suite on every commit |

## 7. Production checklist

- [ ] Test strategy maps risks/systems to test levels and CI stages.
- [ ] Deterministic time/random/data builders used; tests isolated.
- [ ] Flaky tests tracked, quarantined, and fixed with owners.
- [ ] Coverage measured for critical paths, not just totals.
- [ ] CI runtime budgets and parallel/test-splitting configured.

## 8. Pitfalls

1. **Testing implementation details** — brittle tests break on refactor; assert behavior/contracts.
2. **Over-mocking** — everything mocked proves only mocks interact; keep real boundary tests.
3. **Shared test state/ordering** — tests pass alone, fail together; isolate data and cleanup.
4. **Coverage worship** — high coverage with weak assertions misses bugs; review test quality.
5. **Ignoring flaky tests** — erodes trust; quarantine and fix root cause promptly.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** test strategy matrix for the book API (unit/slice/integration/contract/E2E) plus a deterministic test-data/clock example and flaky-test checklist.
- **Evidence required at verification:** runnable sample tests at multiple levels, CI timing data, and official testing references.

## 10. Self-check

1. What confidence does each test level provide, and at what cost?
2. When does mocking reduce test value?
3. How do you make tests deterministic across time/data/order?
4. Which metrics matter more than raw coverage percentage?

## 11. Sources

- **Target official sources:** JUnit 6 user guide, AssertJ docs, Spring Boot 4.2.1 testing reference, Testcontainers 2.x docs.
- **Volume books:** Unit Testing (Khorikov); Effective Software Testing; TDD by Example; Testing Spring Boot Applications Demystified.
- **Packet plan:** create `sources/excerpts/08-testing-strategy.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
