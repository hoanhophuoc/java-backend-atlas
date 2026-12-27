package bible.craft.refactor;

/**
 * Legacy pricing code kept as a characterization oracle for the refactoring lab.
 * It has nested conditionals and no seams; do not add features here.
 */
public final class LegacyOrderPricing {

    public int total(int unitCents, int quantity, String tier, boolean rush, int couponPercent) {
        if (unitCents < 0 || quantity <= 0) {
            throw new IllegalArgumentException("unitCents must be >= 0 and quantity > 0");
        }
        int subtotal = unitCents * quantity;
        int afterTier = subtotal;
        String normalizedTier = tier == null ? "STANDARD" : tier.trim().toUpperCase(java.util.Locale.ROOT);
        if (normalizedTier.equals("VIP")) {
            afterTier = subtotal - roundPercent(subtotal, 15);
        } else if (normalizedTier.equals("GOLD")) {
            afterTier = subtotal - roundPercent(subtotal, 10);
        } else if (!normalizedTier.equals("STANDARD")) {
            throw new IllegalArgumentException("Unknown tier: " + tier);
        }
        int afterQuantity = afterTier;
        if (quantity >= 10) {
            afterQuantity = afterTier - roundPercent(afterTier, 5);
        }
        int cappedCoupon = Math.max(0, Math.min(30, couponPercent));
        int afterCoupon = afterQuantity - roundPercent(afterQuantity, cappedCoupon);
        int fee = rush ? 1200 : 0;
        return Math.max(0, afterCoupon + fee);
    }

    private static int roundPercent(int amount, int percent) {
        return (int) Math.round(amount * percent / 100.0);
    }
}
