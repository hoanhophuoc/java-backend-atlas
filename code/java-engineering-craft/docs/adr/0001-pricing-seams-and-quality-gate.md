# ADR-0001: Pricing seams and new-code quality gate

- Status: accepted
- Date: 2026-12-26
- Owner: platform-engineering
- Deciders: pricing-team, platform-engineering

## Context and Problem Statement

The legacy order calculator mixes tier, quantity, coupon, and rush fee rules in one method
with nested conditionals. It has no seams for testing variants, and the team needs a safe path
to change pricing without breaking existing totals. Quality checks must also catch new defects
without blocking every change on historical debt.

## Decision Drivers

- Preserve current pricing behavior while making rules independently testable.
- Keep review feedback focused on new code, with a measurable quality gate.
- Keep dependencies and documentation versioned in the repository.

## Considered Options

1. Rewrite the calculator in one change and replace the legacy module.
2. Extract explicit pricing policies behind interfaces and keep a characterization oracle.
3. Keep the legacy method and add only comments and integration tests.

## Decision Outcome

Chosen option: "Extract explicit pricing policies behind interfaces and keep a characterization
oracle", because it preserves behavior with golden-master tests while removing nested
conditionals one rule at a time.

## Consequences

- Good, because each discount, coupon, and fee rule can be tested and changed independently.
- Good, because the new-code quality gate blocks new issues and requires coverage on changed lines.
- Bad, because the legacy calculator and the new service coexist during the migration.
- Bad, because a percentage canary router and fallback path add temporary operational complexity.

## Confirmation

`RefactorCharacterizationTest` compares the legacy and refactored implementations against
`refactor/golden-master.txt`. `QualityGateTest` verifies the gate thresholds, and
`CraftArtifactsTest` checks the repository docs and links. See
[quality policy](../../quality/quality-policy.md) and [Git workflow](../../review/git-workflow-policy.md).
