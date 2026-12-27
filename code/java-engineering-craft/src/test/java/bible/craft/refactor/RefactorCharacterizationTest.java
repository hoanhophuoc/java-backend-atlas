package bible.craft.refactor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class RefactorCharacterizationTest {

    private final LegacyOrderPricing legacy = new LegacyOrderPricing();
    private final OrderPricingService refactored = OrderPricingService.standard();

    @Test
    void legacyMatchesCheckedInGoldenMaster() throws Exception {
        String expected = Files.readString(Path.of("refactor", "golden-master.txt"));
        String actual = GoldenMaster.capture(GoldenMaster.standardCases(),
                request -> legacy.total(request.unitCents(), request.quantity(), request.tier(),
                        request.rush(), request.couponPercent()));
        assertEquals(expected, actual);
    }

    @Test
    void refactoredMatchesCheckedInGoldenMaster() throws Exception {
        String expected = Files.readString(Path.of("refactor", "golden-master.txt"));
        String actual = GoldenMaster.capture(GoldenMaster.standardCases(), refactored::total);
        assertEquals(expected, actual);
    }

    @Test
    void bothImplementationsAgreeAcrossMatrix() {
        int[] quantities = {1, 2, 7, 10, 25};
        int[] coupons = {-5, 0, 5, 25, 30, 60};
        String[] tiers = {"STANDARD", "GOLD", "VIP", null};
        for (String tier : tiers) {
            for (int quantity : quantities) {
                for (int coupon : coupons) {
                    for (boolean rush : new boolean[] {false, true}) {
                        int expected = legacy.total(1999, quantity, tier, rush, coupon);
                        int actual = refactored.total(
                                OrderPricingService.Request.of(1999, quantity, tier, rush, coupon));
                        assertEquals(expected, actual,
                                "mismatch for tier=" + tier + " qty=" + quantity
                                        + " coupon=" + coupon + " rush=" + rush);
                    }
                }
            }
        }
    }

    @Test
    void rejectsInvalidInputAndUnknownTierInBothImplementations() {
        assertThrows(IllegalArgumentException.class, () -> legacy.total(-1, 2, "VIP", false, 0));
        assertThrows(IllegalArgumentException.class, () -> legacy.total(100, 0, "VIP", false, 0));
        assertThrows(IllegalArgumentException.class, () -> legacy.total(100, 1, "PLATINUM", false, 0));
        assertThrows(IllegalArgumentException.class, () -> refactored.total(
                OrderPricingService.Request.of(100, 1, "PLATINUM", false, 0)));
    }

    @Test
    void seamsAllowAlternativePoliciesWithoutTouchingTheService() {
        OrderPricingService noDiscounts = new OrderPricingService(
                (subtotal, quantity, tier) -> subtotal,
                (amount, couponPercent) -> amount,
                rush -> 0);
        assertEquals(2500, noDiscounts.total(OrderPricingService.Request.of(250, 10, "VIP", true, 30)));
    }

    @Test
    void stranglerRouterSupportsZeroHundredPercentCanaryAndDeterministicSplit() {
        StranglerRouter<String> off = new StranglerRouter<>(0, key -> "legacy", key -> "modern");
        assertEquals(StranglerRouter.Route.LEGACY, off.route("order-1").route());
        assertEquals("legacy", off.route("order-1").value());

        StranglerRouter<String> on = new StranglerRouter<>(100, key -> "legacy", key -> "modern");
        assertEquals(StranglerRouter.Route.MODERN, on.route("order-1").route());
        assertEquals("modern", on.route("order-1").value());

        StranglerRouter<String> half = new StranglerRouter<>(50, key -> "legacy", key -> "modern");
        int modern = 0;
        for (int i = 0; i < 200; i++) {
            String key = "order-" + i;
            StranglerRouter.RouteResult<String> first = half.route(key);
            StranglerRouter.RouteResult<String> second = half.route(key);
            assertEquals(first.route(), second.route());
            if (first.route() == StranglerRouter.Route.MODERN) {
                modern++;
            }
        }
        assertTrue(modern > 50 && modern < 150, "expected roughly half modern, got " + modern);
    }

    @Test
    void stranglerRouterFallsBackToLegacyWhenModernPathThrows() {
        StranglerRouter<String> router = new StranglerRouter<>(100, key -> "legacy:" + key, key -> {
            throw new IllegalStateException("new path unavailable");
        });
        StranglerRouter.RouteResult<String> result = router.route("order-9");
        assertEquals("legacy:order-9", result.value());
        assertEquals(StranglerRouter.Route.FALLBACK, result.route());
    }

    @Test
    void stranglerRouterRejectsInvalidConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new StranglerRouter<String>(101, key -> key, key -> key));
        StranglerRouter<String> router = new StranglerRouter<>(10, key -> key, key -> key);
        assertThrows(IllegalArgumentException.class, () -> router.route(null));
    }
}
