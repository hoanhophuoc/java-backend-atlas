package bible.craft.refactor;

import java.util.List;
import java.util.function.Function;

/** Deterministic golden-master helper for characterizing legacy behavior. */
public final class GoldenMaster {

    private GoldenMaster() {
    }

    public static String capture(List<OrderPricingService.Request> cases,
                                 Function<OrderPricingService.Request, Integer> calculator) {
        StringBuilder out = new StringBuilder();
        for (OrderPricingService.Request request : cases) {
            out.append("unit=").append(request.unitCents())
                    .append(",qty=").append(request.quantity())
                    .append(",tier=").append(request.tier())
                    .append(",rush=").append(request.rush())
                    .append(",coupon=").append(request.couponPercent())
                    .append(" => ").append(calculator.apply(request))
                    .append('\n');
        }
        return out.toString();
    }

    public static List<OrderPricingService.Request> standardCases() {
        return List.of(
                OrderPricingService.Request.of(2500, 2, "VIP", true, 10),
                OrderPricingService.Request.of(1000, 12, "GOLD", false, 0),
                OrderPricingService.Request.of(1999, 3, "STANDARD", true, 50),
                OrderPricingService.Request.of(333, 7, "STANDARD", false, 5),
                OrderPricingService.Request.of(500, 10, "VIP", true, 25),
                OrderPricingService.Request.of(100, 1, "STANDARD", false, 0)
        );
    }
}
