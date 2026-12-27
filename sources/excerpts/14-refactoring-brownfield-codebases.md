---
id: packet.14.refactoring-brownfield-codebases
chapter: 14.refactoring-brownfield-codebases
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", gradle: "9.9.4", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Refactoring Brownfield Codebases

## Official excerpts (accessed 2026-12-26)

- Martin Fowler: Catalog of Refactorings — https://refactoring.com/catalog/
  - The catalog covers the refactorings of the 2nd edition, with names and aliases; examples include Extract Function (Extract Method), Extract Class, Extract Variable, Inline Function, Move Function, Introduce Parameter Object, Decompose Conditional, Consolidate Conditional Expression, Replace Command with Function, Split Phase, Remove Dead Code, and Substitute Algorithm.
- Martin Fowler: Strangler Fig — https://martinfowler.com/bliki/StranglerFigApplication.html
  - Describes a gradual modernization in contrast to wholesale replacement: "it begins with small additions, often new features, that are built on top of, yet separate to the legacy code base. As we do this we move bits of behavior from the legacy system into the new code base."
  - Replacing a serious system takes time and existing behavior is hard to specify; the gradual approach identifies seams, isolates small components, and lets old and new coexist. "There's considerable work in figuring out how to break it down into manageable pieces. This will involve identifying seams that we can insert into the system to allow it to be split."
  - Transitional architecture (coexistence code) is temporary and goes away after migration, but reduces risk and enables earlier value.
- Martin Fowler: Legacy Seam — https://martinfowler.com/bliki/LegacySeam.html
  - A seam is a place where behavior can be altered without editing source code; Fowler quotes Michael Feathers' definition "a place where you can alter behavior in your program without editing in that place" and illustrates passing a function as a parameter and overriding a service locator. Feathers' *Working Effectively with Legacy Code* adds object seams such as extracting an interface and wrapping a dependency.
- Spring Boot 4.2 testing reference — https://docs.spring.io/spring-boot/reference/testing/index.html
  - `@SpringBootTest` loads the application context for integration tests (it does not start an embedded server unless `webEnvironment` is set to a port); plain JUnit tests cover domain/policy logic without the container. Spring Boot 4.2.1's BOM imports `junit-bom` 6.1.3 and `assertj-bom` 3.27.7 (and still manages JUnit 4.13.2).
- JUnit documentation — https://junit.org/; JUnit 6.1.3 user guide — https://docs.junit.org/6.1.3/user-guide/
  - JUnit Jupiter provides test lifecycle, parameterized tests, and assertion APIs; tests fail the build when observable behavior changes.

## Books (in-scope locators)

- *Working Effectively with Legacy Code*, ch. 2–4, 9, 25: characterization tests capture current behavior before change; seams allow substitution; sprout/wrap techniques add behavior safely; test cover is grown around risky code.
- *Refactoring* (2e), ch. 2, ch. 5–6: refactoring is behavior-preserving; keep refactoring and feature changes in separate hats/commits; run tests after each small step; catalog of named moves.
- *Monolith to Microservices*, ch. 2–3: strangler fig, coexistence, and incremental migration from an existing system; avoid big-bang cutovers.
- *The Pragmatic Programmer* (2e): "don't live with broken windows" and reversible decisions; small, verified steps reduce risk.

## Lab evidence (`code/java-engineering-craft/`, 2026-12-26)

- `src/main/java/bible/craft/refactor/LegacyOrderPricing.java` is the unchanged nested-conditional oracle; `OrderPricingService.java` exposes seams `DiscountPolicy`, `CouponPolicy`, and `RushFeePolicy`; `StranglerRouter.java` provides deterministic percentage routing with legacy fallback.
- `refactor/golden-master.txt`, `refactor/characterization-plan.md`, `refactor/strangler-plan.md`.
- `RefactorCharacterizationTest` (8 tests): legacy matches checked-in golden master; refactored service matches golden master; both agree across 4 tiers (`STANDARD`, `GOLD`, `VIP`, null) × 5 quantities × 6 coupons (`-5, 0, 5, 25, 30, 60`) × 2 rush values (240 combinations); invalid input/unknown tier; alternative policies injected via seams; strangler 0%/100%/50% determinism; fallback when modern throws; invalid router config. Pricing applies tier discount (VIP 15%, GOLD 10%), then quantity>=10 extra 5%, then coupon capped 0..30, then flat 1200 rush fee, rounding each percentage separately with `Math.round` (half-up for non-negative amounts).
- `./gradlew --no-daemon clean test build`: 51 tests, 0 failures.

## Coverage gaps / open questions

- The lab exercises a domain calculator, not a database or container migration; Testcontainers integration tests are out of scope to keep the lab offline.
- The legacy class is synthetic teaching code; the chapter generalizes from the tested pattern, not from a specific production system.
