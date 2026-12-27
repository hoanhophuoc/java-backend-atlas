# Characterization plan

1. Keep `LegacyOrderPricing` unchanged as the behavior oracle during the migration.
2. Capture a deterministic golden master across tiers, quantities, rush flags, and coupon
   values in `golden-master.txt`.
3. Add `OrderPricingService` with seams for tier/quantity discount, coupon cap, and rush fee.
4. Run the same matrix through both implementations; any difference fails the build.
5. Only add new behavior after the refactor is deployed with a green gate and a canary.

## Nondeterminism

The calculator has no clock, random, or network input. If a future rule adds time-based
promotions, inject a `Clock` parameter instead of calling `Instant.now()` inside the domain.
