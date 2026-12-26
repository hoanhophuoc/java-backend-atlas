package bible.distributed.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;

/**
 * Retry wraps the circuit breaker: each retry goes through the breaker, and
 * once the breaker is OPEN the retry ignores CallNotPermittedException and the
 * caller gets the fallback immediately.
 */
@Service
public class ResilientCatalogClient {

    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public ResilientCatalogClient(CircuitBreaker circuitBreaker, Retry retry) {
        this.circuitBreaker = circuitBreaker;
        this.retry = retry;
    }

    public String fetch(Supplier<String> remote, Supplier<String> fallback) {
        Supplier<String> guarded = ResilienceDecorators.retry(
                retry, ResilienceDecorators.circuitBreaker(circuitBreaker, remote));
        try {
            return guarded.get();
        } catch (RuntimeException failure) {
            return fallback.get();
        }
    }
}
