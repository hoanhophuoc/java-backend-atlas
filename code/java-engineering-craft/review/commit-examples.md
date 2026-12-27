# Commit message examples

```text
feat(pricing): add VIP tier discount policy

Extract tier discount into an explicit policy so behavior is testable before
the legacy calculator is retired.

Refs: #142
```

```text
fix(quality): reject suppressions without an expiry date

The gate now fails when a suppression has no owner or has expired, matching
the review checklist and quality policy.

Refs: #157
```

```text
refactor(pricing): extract coupon policy behind an interface

Behavior is preserved by the characterization tests; no feature change.

BREAKING CHANGE: `LegacyOrderPricing` is deprecated and now delegates to the new service.
```
