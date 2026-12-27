package bible.craft.refactor;

import java.util.function.Function;

/** Percentage canary router with legacy fallback for an incremental strangler migration. */
public final class StranglerRouter<T> {

    public enum Route {
        LEGACY, MODERN, FALLBACK
    }

    public record RouteResult<T>(T value, Route route) {
    }

    private final int modernPercentage;
    private final Function<String, T> legacy;
    private final Function<String, T> modern;

    public StranglerRouter(int modernPercentage, Function<String, T> legacy, Function<String, T> modern) {
        if (modernPercentage < 0 || modernPercentage > 100) {
            throw new IllegalArgumentException("modernPercentage must be 0..100");
        }
        this.modernPercentage = modernPercentage;
        this.legacy = legacy;
        this.modern = modern;
    }

    public RouteResult<T> route(String requestKey) {
        if (requestKey == null) {
            throw new IllegalArgumentException("requestKey is required");
        }
        if (!usesModern(requestKey)) {
            return new RouteResult<>(legacy.apply(requestKey), Route.LEGACY);
        }
        try {
            return new RouteResult<>(modern.apply(requestKey), Route.MODERN);
        } catch (RuntimeException exception) {
            return new RouteResult<>(legacy.apply(requestKey), Route.FALLBACK);
        }
    }

    public boolean usesModern(String requestKey) {
        if (modernPercentage == 100) {
            return true;
        }
        if (modernPercentage == 0) {
            return false;
        }
        return Math.floorMod(requestKey.hashCode(), 100) < modernPercentage;
    }
}
