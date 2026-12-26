package bible.distributed.resilience;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.function.Supplier;

/**
 * Small, explicit decorators for the Resilience4j 2.4 core modules. The
 * ordering is chosen by the caller, not hidden in annotations.
 */
public final class ResilienceDecorators {

    private ResilienceDecorators() {
    }

    public static <T> Supplier<T> retry(Retry retry, Supplier<T> call) {
        return Retry.decorateSupplier(retry, call);
    }

    public static <T> Supplier<T> circuitBreaker(CircuitBreaker breaker, Supplier<T> call) {
        return CircuitBreaker.decorateSupplier(breaker, call);
    }

    public static <T> Supplier<T> bulkhead(Bulkhead bulkhead, Supplier<T> call) {
        return Bulkhead.decorateSupplier(bulkhead, call);
    }

    public static <T> Supplier<T> rateLimiter(RateLimiter rateLimiter, Supplier<T> call) {
        return RateLimiter.decorateSupplier(rateLimiter, call);
    }

    public static <T> T withTimeLimiter(TimeLimiter timeLimiter, ExecutorService executor, Callable<T> call)
            throws Exception {
        return timeLimiter.executeFutureSupplier(() -> executor.submit(call));
    }
}
