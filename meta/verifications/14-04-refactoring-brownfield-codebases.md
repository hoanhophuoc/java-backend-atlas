---
chapter: 14.refactoring-brownfield-codebases
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Refactoring Brownfield Codebases

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Refactoring catalog includes Extract Function/Class/Variable, Inline Function, Move Function, Introduce Parameter Object, Decompose/Consolidate Conditional, Replace Command with Function, Split Phase, Remove Dead Code, Substitute Algorithm | refactoring.com/catalog | yes | All 12 names confirmed as 2nd-edition catalog entries. |
| 2 | Strangler Fig: gradual modernization with small additions separate from legacy, moving behavior, seams, transitional coexistence, reduced risk/earlier value | martinfowler.com Strangler Fig | yes | Confirmed; page is dated 2024 (original 2004 post has a separate URL). |
| 3 | Seam definition: behavior can be altered without editing source code / "without editing in that place"; wrapping and extract interface are Feathers object seams | Fowler Legacy Seam; Working Effectively with Legacy Code | yes with correction | Chapter now attributes the definition quote to Feathers and separates Fowler's examples from Feathers' wrapping/extract-interface techniques. |
| 4 | Boot 4.2.1 BOM imports `junit-bom` 6.1.3 and `assertj-bom` 3.27.7; `@SpringBootTest` loads context, no server unless webEnvironment sets port | Maven POM 4.2.1; Spring Boot testing docs | yes | Chapter now wording matches BOM imports and notes JUnit 4.13.2 is still managed; `@SpringBootTest` nuance added. |
| 5 | Lab: 51 tests; RefactorCharacterizationTest 8 tests; golden master 6 cases; 240-combination matrix; seam service; deterministic strangler router with fallback | Local run and source inspection | yes (local) | Verifier confirmed arithmetic 4*5*6*2=240; local build confirms 51 tests / 0 failures; golden-master rules and coupon set documented in chapter. |

## Version-specific checks

- [x] Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
- [x] Current Spring Boot testing, JUnit 6, ArchUnit, Java records/switch usage; no legacy framework APIs.
- [x] Lab offline; no Docker/cloud calls.

## Code checks

- [x] `LegacyOrderPricing` oracle and `OrderPricingService` with `DiscountPolicy`, `CouponPolicy`, `RushFeePolicy`, `Request` record.
- [x] `GoldenMaster` and `StranglerRouter` (`LEGACY`, `MODERN`, `FALLBACK`).
- [x] `RefactorCharacterizationTest` 8 tests; `CraftArtifactsTest` checks plans/links.
- [x] `cd code/java-engineering-craft && ./gradlew --no-daemon clean test build` — 51 tests, 0 failures.

## Findings

1. [minor, applied] Seam definition now attributes the quoted "without editing in that place" wording to Michael Feathers and keeps Fowler's bliki for the seam concept/DI examples; wrapping/extract-interface moved under Feathers/WELC.
2. [minor, applied] BOM wording changed to imports `junit-bom` 6.1.3 and `assertj-bom` 3.27.7, and `@SpringBootTest` clarified as loading the context without starting a server by default.
3. [minor, applied] Added explicit pricing rules (tier percentages, quantity bonus, coupon cap, rush fee, per-step `Math.round`) and named the matrix sets (4 tiers x 5 quantities x 6 coupons x 2 rush = 240) so the totals are reproducible.
4. [minor, noted] Strangler Fig bliki is dated 2024; chapter cites it without a 2004 date claim.

## Verdict

pass — externally checkable claims match official sources; seam/BOM/rounding precision fixes applied; lab passes 51 tests.
