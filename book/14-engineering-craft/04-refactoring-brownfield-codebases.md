---
id: 14.refactoring-brownfield-codebases
title: Refactoring Brownfield Codebases
part: 14-engineering-craft
chapter: 4
level: senior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  gradle: "9.9.4"
  spring-boot: "4.2.1"
sources:
  - id: refactoring-catalog
    type: official
    locator: "Martin Fowler: Catalog of Refactorings"
    url: "https://refactoring.com/catalog/"
  - id: strangler-fig
    type: official
    locator: "Martin Fowler: Strangler Fig"
    url: "https://martinfowler.com/bliki/StranglerFigApplication.html"
  - id: legacy-seam
    type: official
    locator: "Martin Fowler: Legacy Seam"
    url: "https://martinfowler.com/bliki/LegacySeam.html"
  - id: spring-boot-testing-docs
    type: official
    locator: "Spring Boot Testing reference"
    url: "https://docs.spring.io/spring-boot/reference/testing/index.html"
  - id: junit-docs
    type: official
    locator: "JUnit documentation"
    url: "https://junit.org/"
  - id: archunit-userguide
    type: official
    locator: "ArchUnit User Guide"
    url: "https://www.archunit.org/userguide/html/000_Index.html"
  - id: packet-14-refactoring
    type: internal
    locator: "sources/excerpts/14-refactoring-brownfield-codebases.md"
prerequisites: []
related:
  - 14.code-quality-and-sonarqube
  - 14.dependency-and-security-hygiene
tags:
  - refactoring
  - brownfield
  - strangler
---

# Refactoring Brownfield Codebases

> **TL;DR.** Brownfield change is a risk-management problem. Capture current behavior with characterization/golden-master tests, introduce seams (interfaces, injected policies, wrappers), change in small behavior-preserving steps, and migrate with a strangler router that can fall back to the old path [Strangler Fig](https://martinfowler.com/bliki/StranglerFigApplication.html). Keep refactoring separate from feature work and run tests after every step. The lab `code/java-engineering-craft/` proves a legacy calculator and its seam-based rewrite agree across 240 input combinations with 51 tests.

## 1. Why it matters / mental model

Most engineering happens in systems you did not design. They lack tests, mix concerns, hide business rules in long conditionals, and carry behavior that users depend on even if nobody documented it. Rewriting from scratch feels clean but frequently fails because the existing behavior is hard to specify, requirements move while the rewrite runs, and users will not wait for new features [Strangler Fig](https://martinfowler.com/bliki/StranglerFigApplication.html).

Mental model:

1. **Understand observable behavior** and capture it with characterization tests.
2. **Create seams** so rules, clocks, gateways, and external systems can be substituted in tests.
3. **Refactor in small steps** using named moves from the catalog, keeping tests green.
4. **Introduce the replacement behind an abstraction** (branch by abstraction, anti-corruption layer, strangler router).
5. **Cut over gradually** with canary/parallel run and a fallback path; delete the old path when safe.

Learning outcomes:

- write characterization/golden-master tests for untested behavior;
- control nondeterminism with injected clock/random/external seams;
- apply named refactorings safely (Extract Function, Decompose Conditional, Introduce Parameter Object, Split Phase, Remove Dead Code);
- plan a strangler migration with coexistence, canary routing, fallback, and rollback;
- decide when incremental refactoring is better than a rewrite, and avoid mixing feature and refactor changes.

Prerequisites: testing and basic refactoring concepts. Lab artifacts are in `code/java-engineering-craft/refactor/` and `src/main/java/bible/craft/refactor/`.

## 2. How it works (deep dive)

### Brownfield realities

Brownfield code usually has missing tests, tight coupling to static utilities or singletons, undocumented edge cases, and risky dependencies. The first goal is not beauty; it is a safety net and an honest map. Observe inputs, outputs, side effects, and error behavior. Separate intentional business rules from accidents, then decide which accidents to preserve during migration and which to fix later as explicit behavior changes.

### Characterization and golden-master tests

A characterization test records what the system actually does, not what the documentation says it should do. Start with a broad, deterministic matrix of inputs and capture results in a golden file. The lab keeps `LegacyOrderPricing` unchanged as an oracle and stores six representative cases in `refactor/golden-master.txt`:

```text
unit=2500,qty=2,tier=VIP,rush=true,coupon=10 => 5025
unit=1000,qty=12,tier=GOLD,rush=false,coupon=0 => 10260
unit=1999,qty=3,tier=STANDARD,rush=true,coupon=50 => 5398
...
```

The pricing rules are explicit so the golden master is reproducible: tier discount is 15% for VIP and 10% for GOLD (0 for STANDARD or null); quantities of 10 or more take another 5% on the post-tier amount; the coupon is capped to 0–30% and applied last to the post-quantity amount; rush adds a flat 1200 cents; and each percentage discount is rounded independently with `Math.round` (half-up for non-negative amounts). `RefactorCharacterizationTest` checks two things: the legacy implementation matches the checked-in golden master, and `OrderPricingService` produces the same golden master. It then compares both implementations across 4 tiers (`STANDARD`, `GOLD`, `VIP`, null), 5 quantities (`1, 2, 7, 10, 25`), 6 coupons (`-5, 0, 5, 25, 30, 60`), and 2 rush values — 240 combinations. Any difference fails the build with the exact inputs.

For larger systems, use approval testing or snapshot files when output is large. Keep snapshots deterministic: inject a `Clock`, a seeded random source, and a fake gateway instead of calling system time, random, or network inside the code under test. If output includes dates or IDs, normalize them in the test harness or inject a fixed source. Review golden-master diffs carefully; a changed golden file is a behavior change, not a test maintenance detail.

### Finding and introducing seams

Fowler's Legacy Seam bliki defines a seam as a place where behavior can be altered without editing source code, quoting Michael Feathers' definition: "a place where you can alter behavior in your program without editing in that place" [Legacy Seam](https://martinfowler.com/bliki/LegacySeam.html). Fowler's page illustrates passing a function as a parameter and overriding a service locator; Feathers' *Working Effectively with Legacy Code* adds object seams such as extracting an interface and wrapping a dependency. In Java, common seams are:

- **Method/class extraction:** `Extract Function`, `Extract Class`, `Decompose Conditional` from the refactoring catalog [Catalog of Refactorings](https://refactoring.com/catalog/).
- **Interface/policy injection:** extract tier/quantity discount, coupon cap, and rush fee behind `DiscountPolicy`, `CouponPolicy`, and `RushFeePolicy`. `OrderPricingService` takes them through its constructor; tests can inject a no-discount policy without subclassing or reflection.
- **Parameter object:** replace a long parameter list with `OrderPricingService.Request(unitCents, quantity, tier, rush, couponPercent)`.
- **Anti-corruption layer/adapter:** wrap a legacy external service or old data model behind a new interface so the new domain does not depend on legacy types.
- **Singleton/static breaker:** pass a collaborator (clock, repository, gateway) instead of calling `Instant.now()` or a static registry inside the domain.
- **Branch by abstraction:** introduce an interface used by callers, implement the old behavior first, add the new implementation behind a flag/router, then switch.

### Refactoring catalog in practice

The 2nd-edition catalog gives teams a shared vocabulary and small mechanical steps [Catalog of Refactorings](https://refactoring.com/catalog/). A practical brownfield sequence for a long calculator method:

1. **Extract Function / Extract Variable** to name intermediate values (subtotal, after-tier, after-quantity, after-coupon, fee).
2. **Decompose Conditional / Consolidate Conditional Expression** to separate tier, quantity, coupon, and rush rules.
3. **Introduce Parameter Object** when method signatures grow.
4. **Replace Command with Function** or **Split Phase** when a method both parses input, computes, and writes side effects.
5. **Remove Dead Code** only after usage analysis (search, runtime telemetry, consumer checks) proves it is unused.
6. **Substitute Algorithm** only with a characterization safety net and an explicit behavior-change decision.

Keep refactoring and feature changes in separate commits/PRs. Google's review guidance makes the same point: reformatting or refactoring mixed with behavior changes makes review and rollback hard [Google looking-for](https://google.github.io/eng-practices/review/reviewer/looking-for.html).

### Incremental modernization and strangler fig

The Strangler Fig pattern replaces a legacy system gradually: build new components alongside the old system, move pieces of behavior over time, and let both coexist through transitional architecture [Strangler Fig](https://martinfowler.com/bliki/StranglerFigApplication.html). Key elements:

- **Coexistence:** old and new paths run side by side; define which path owns each request.
- **Routing:** `StranglerRouter` sends a deterministic percentage of requests to the modern path based on a request key, so a retry for the same key gets the same implementation. Start at 0%, raise to 5%, 25%, 100%; set back to 0% to roll back.
- **Fallback:** if the modern path throws, route to legacy and record the fallback for investigation. The lab's `StranglerRouter` returns `LEGACY`, `MODERN`, or `FALLBACK`.
- **Parallel run:** compare old and new outputs on real traffic (shadow mode) before switching writes; alert on mismatches.
- **Anti-corruption layer:** isolate data/API differences so legacy models do not leak into the new domain.
- **Cleanup:** after old traffic is zero and the rollback window passes, delete the legacy path, router, and flags. Transitional code is a cost, not a permanent architecture.

`refactor/strangler-plan.md` records the lab's cutover and rollback plan. A real migration also needs metrics for mismatch rate, fallback rate, latency, and errors, plus an owner for removing the old path.

### Testing strategy and cost

Use the cheapest test that proves the behavior:

- **Golden-master/characterization tests** for existing deterministic logic;
- **Contract tests** at boundaries (request/response, message schema) to pin integration behavior;
- **Integration tests** with Spring Boot context (`@SpringBootTest`) or Testcontainers only where wiring/database/broker behavior matters [Spring Boot Testing](https://docs.spring.io/spring-boot/reference/testing/index.html);
- **Architecture tests** with ArchUnit to prevent new dependencies on legacy packages [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html);
- **Property-based tests** where input domains are large and invariants are clear.

The lab stays offline: domain logic uses plain JUnit 6 tests plus one Spring Boot context test; it does not use containers or a database. That is a deliberate cost choice for a craft lab, not a claim that database migrations need no integration tests.

### Process, team, and when to rewrite

Brownfield modernization is as much organizational as technical. Keep changes small and deploy often, measure outcomes, and document discovered behavior. Avoid big-bang rewrites unless the old architecture blocks required capabilities, the cost/risk is understood, and there is a coexistence plan. Even then, strangler-style increments reduce risk. AI-assisted patches are drafts: require tests, diff review, and comprehension before accepting generated refactors.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

The lab is `code/java-engineering-craft/`. Relevant files:

- `src/main/java/bible/craft/refactor/LegacyOrderPricing.java` — unchanged oracle with nested conditionals;
- `src/main/java/bible/craft/refactor/OrderPricingService.java` — seam-based implementation with `DiscountPolicy`, `CouponPolicy`, `RushFeePolicy`, and `Request` record;
- `src/main/java/bible/craft/refactor/GoldenMaster.java` — deterministic golden-master renderer;
- `src/main/java/bible/craft/refactor/StranglerRouter.java` — percentage canary router with legacy fallback;
- `refactor/golden-master.txt`, `refactor/characterization-plan.md`, `refactor/strangler-plan.md`.

Run:

```bash
cd code/java-engineering-craft
./gradlew --no-daemon clean test build
```

Verified: 51 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1. `RefactorCharacterizationTest` (8 tests) proves golden-master equality for both implementations, the 240-case equivalence matrix, invalid input/unknown tier rejection, injected policy seams, deterministic canary routing, fallback on modern-path exception, and invalid router configuration.

Example seam injection:

```java
OrderPricingService noDiscounts = new OrderPricingService(
        (subtotal, quantity, tier) -> subtotal,
        (amount, couponPercent) -> amount,
        rush -> 0);
int total = noDiscounts.total(OrderPricingService.Request.of(250, 10, "VIP", true, 30));
// total == 2500: services compose policies without conditionals
```

Modern upgrades that support safe brownfield work:

- Java 27 records and switch expressions make request/value objects and tier rules concise; keep behavior pinned by characterization tests.
- Spring Boot 4.2.1's BOM aligns Spring Framework 7.1.1 and imports `junit-bom` 6.1.3 and `assertj-bom` 3.27.7 (it also still manages JUnit 4.13.2) so incremental upgrades stay compatible. `@SpringBootTest` loads the application context; it does not start an embedded server unless `webEnvironment` is set to `RANDOM_PORT` or `DEFINED_PORT` [Spring Boot Testing](https://docs.spring.io/spring-boot/reference/testing/index.html).
- Strangler routing can sit behind a Spring bean or controller; feature flags and metrics should use the same percentage/key strategy so retries are stable.

For an integration in a real service, sketch the seam around the external system:

```java
public interface TaxGateway {
    int taxCents(int taxableCents);
}

// Legacy adapter wraps the old client; new adapter calls the new service.
// OrderPricingService depends on TaxGateway, so tests use a deterministic fake.
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current setup | What it gives the migration |
|---|---|---|
| Named refactorings | Refactoring 2e catalog | Shared vocabulary and safe small steps [Catalog](https://refactoring.com/catalog/) |
| Strangler migration | Strangler Fig + seams + transitional architecture | Gradual replacement with coexistence and rollback [Strangler Fig](https://martinfowler.com/bliki/StranglerFigApplication.html) |
| Seams | Interfaces, constructor injection, wrappers, parameter objects | Testable legacy behavior and replaceable dependencies [Legacy Seam](https://martinfowler.com/bliki/LegacySeam.html) |
| Characterization | Golden master + matrix equivalence + deterministic router | Behavior proof before and after refactoring |
| Testing | JUnit 6.1.3, AssertJ 3.27.7, `@SpringBootTest` | Fast domain tests and context/integration tests [Spring Boot Testing](https://docs.spring.io/spring-boot/reference/testing/index.html), [JUnit](https://junit.org/) |
| Architecture guards | ArchUnit 1.5.1 | Prevent new code from depending on legacy packages [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html) |
| Pinned build | Java 27, Gradle 9.9.4, Spring Boot 4.2.1 | Reproducible safety net |

## 5. Alternatives and trade-offs

**Incremental refactor vs rewrite.** Refactoring preserves behavior and value with bounded risk; a rewrite can simplify a broken architecture but carries high cost, requirements drift, and a long time before feedback. Prefer incremental unless the architecture is a hard blocker and you can fund a coexistence plan.

**Characterization tests vs redesign tests.** Characterization captures current behavior quickly and accepts “weird but real” rules. Redesign tests express desired new behavior. Use characterization before refactoring, then add explicit tests for intentional behavior changes.

**Strangler/parallel run vs big-bang cutover.** Strangler limits blast radius and allows rollback but requires transitional code and routing. Big-bang is faster to plan but risky and hard to reverse.

**Feature flags vs long branches.** Flags allow incomplete code to merge and deploy behind a switch, with rollback by flipping the flag. Long branches delay integration and cause merge conflicts.

**Delete dead code vs keep caution.** Dead code adds maintenance and security surface, but deletion without usage proof can break hidden consumers. Verify static references, runtime telemetry, and API consumers before removal.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Untested behavior | Characterization/golden-master tests | Refactoring without a safety net |
| Replace framework/module | Strangler/anti-corruption layer + parallel run | Big-bang rewrite |
| Large method/class | Extract/seams in small steps | Refactor and feature in one change |
| Nondeterministic code | Inject `Clock`/random/gateway seams | Flaky characterization tests |
| Suspected dead code | Usage analysis + safe deletion | Deleting without proof |
| Core behavior change | Separate commit after refactor + new tests | Hiding behavior change in a refactor |

## 7. Production checklist

- [ ] Safety-net tests cover critical behavior and edge cases (golden master + matrix).
- [ ] Refactor steps are small, behavior-preserving, reviewed, and deployed frequently.
- [ ] Seams and anti-corruption layers isolate external systems; fallback/rollback exists.
- [ ] Canary/strangler routing is deterministic and monitored (mismatch, fallback, error rates).
- [ ] Nondeterminism is controlled; legacy oracle is retained until behavior is proven.
- [ ] Dead code, flags, and transitional routers have an owner and removal date.
- [ ] New code has architecture rules preventing dependencies on legacy packages.
- [ ] Behavior changes are separate, documented (ADR), and tested.

## 8. Pitfalls

1. **Refactoring without tests.** Behavior changes silently. Characterize first, even if the tests look boring.
2. **Big-bang rewrite.** Years pass, requirements drift, old edge cases are forgotten. Use measurable strangler steps.
3. **Mixing refactor and feature.** Review and debugging become hard; bugs hide in mechanical changes. Separate commits and PRs.
4. **Characterization tests coupled to implementation details.** Tests break on safe refactors. Assert observable outputs/contracts, not private helpers.
5. **Flaky characterization tests.** Calling system time/random/network makes golden files unstable. Inject seams and normalize output.
6. **Leaving transitional code forever.** Routers, flags, and legacy adapters accumulate complexity. Track and remove them.
7. **Trusting AI-generated refactors blindly.** Generated patches can change rounding, ordering, or edge behavior. Run characterization tests and read every diff.

## 9. Verified example

Path: `code/java-engineering-craft/`.

Verified commands and results (2026-12-26):

- `cd code/java-engineering-craft && ./gradlew --no-daemon clean test build` — 51 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
- `RefactorCharacterizationTest` (8 tests) compares legacy and refactored implementations against `refactor/golden-master.txt` and a 240-case matrix; proves alternative policies inject through seams, deterministic 0%/100%/50% router behavior, legacy fallback when modern throws, and invalid config rejection.
- `refactor/characterization-plan.md` and `refactor/strangler-plan.md` document the safety net and cutover/rollback plan.
- `CraftArtifactsTest` checks the plans exist and all Markdown relative links resolve.

## 10. Self-check

1. Why write characterization tests before refactoring, and what makes a good golden master?
2. What is a seam? Name three ways to introduce one in Java.
3. How does `StranglerRouter` make a canary retry-safe, and what does it do when the modern path throws?
4. When is a rewrite justified over incremental refactoring?
5. Why must refactoring commits stay separate from feature commits?

## 11. Sources

- Martin Fowler: Catalog of Refactorings — https://refactoring.com/catalog/
- Martin Fowler: Strangler Fig — https://martinfowler.com/bliki/StranglerFigApplication.html
- Martin Fowler: Legacy Seam — https://martinfowler.com/bliki/LegacySeam.html
- Spring Boot Testing reference — https://docs.spring.io/spring-boot/reference/testing/index.html
- JUnit documentation — https://junit.org/
- ArchUnit User Guide — https://www.archunit.org/userguide/html/000_Index.html
- Internal packet: `sources/excerpts/14-refactoring-brownfield-codebases.md`
- Books: *Working Effectively with Legacy Code*; *Refactoring* (2e); *Monolith to Microservices*; *The Pragmatic Programmer*.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (51 tests), independently verified in `meta/verifications/14-04-refactoring-brownfield-codebases.md`.
