package bible.craft.refactor;

import java.util.Locale;

/** Refactored pricing with explicit policies/seams; preserves LegacyOrderPricing behavior. */
public final class OrderPricingService {

    private final DiscountPolicy discountPolicy;
    private final CouponPolicy couponPolicy;
    private final RushFeePolicy rushFeePolicy;

    public OrderPricingService(DiscountPolicy discountPolicy, CouponPolicy couponPolicy, RushFeePolicy rushFeePolicy) {
        this.discountPolicy = discountPolicy;
        this.couponPolicy = couponPolicy;
        this.rushFeePolicy = rushFeePolicy;
    }

    public static OrderPricingService standard() {
        return new OrderPricingService(new StandardDiscountPolicy(), new CappedCouponPolicy(), new FlatRushFeePolicy());
    }

    public int total(Request request) {
        if (request.unitCents() < 0 || request.quantity() <= 0) {
            throw new IllegalArgumentException("unitCents must be >= 0 and quantity > 0");
        }
        int subtotal = Math.multiplyExact(request.unitCents(), request.quantity());
        int afterDiscount = discountPolicy.apply(subtotal, request.quantity(), request.tier());
        int afterCoupon = couponPolicy.apply(afterDiscount, request.couponPercent());
        return Math.max(0, afterCoupon + rushFeePolicy.fee(request.rush()));
    }

    public record Request(int unitCents, int quantity, String tier, boolean rush, int couponPercent) {
        public static Request of(int unitCents, int quantity, String tier, boolean rush, int couponPercent) {
            return new Request(unitCents, quantity, tier, rush, couponPercent);
        }
    }

    public interface DiscountPolicy {
        int apply(int subtotal, int quantity, String tier);
    }

    public interface CouponPolicy {
        int apply(int amount, int couponPercent);
    }

    public interface RushFeePolicy {
        int fee(boolean rush);
    }

    static final class StandardDiscountPolicy implements DiscountPolicy {
        @Override
        public int apply(int subtotal, int quantity, String tier) {
            int afterTier = subtotal - roundPercent(subtotal, tierPercent(tier));
            if (quantity >= 10) {
                return afterTier - roundPercent(afterTier, 5);
            }
            return afterTier;
        }

        private static int tierPercent(String tier) {
            String normalized = tier == null ? "STANDARD" : tier.trim().toUpperCase(Locale.ROOT);
            return switch (normalized) {
                case "VIP" -> 15;
                case "GOLD" -> 10;
                case "STANDARD" -> 0;
                default -> throw new IllegalArgumentException("Unknown tier: " + tier);
            };
        }
    }

    static final class CappedCouponPolicy implements CouponPolicy {
        @Override
        public int apply(int amount, int couponPercent) {
            int capped = Math.max(0, Math.min(30, couponPercent));
            return amount - roundPercent(amount, capped);
        }
    }

    static final class FlatRushFeePolicy implements RushFeePolicy {
        @Override
        public int fee(boolean rush) {
            return rush ? 1200 : 0;
        }
    }

    private static int roundPercent(int amount, int percent) {
        return (int) Math.round(amount * percent / 100.0);
    }
}
