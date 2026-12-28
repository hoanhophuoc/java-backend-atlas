package atlas.distributed.resilience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class ResiliencePatternsTest {

    @Test
    void retryRetriesTransientFailureAndSucceeds() {
        Retry retry = Retry.of("flaky", RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(1))
                .retryExceptions(IllegalStateException.class)
                .build());
        AtomicInteger attempts = new AtomicInteger();

        String result = ResilienceDecorators.retry(retry, () -> {
            if (attempts.incrementAndGet() < 3) {
                throw new IllegalStateException("temporary");
            }
            return "ok";
        }).get();

        assertThat(result).isEqualTo("ok");
        assertThat(attempts).hasValue(3);
    }

    @Test
    void retryStopsOnNonRetryableException() {
        Retry retry = Retry.of("non-retryable", RetryConfig.custom()
                .maxAttempts(4)
                .waitDuration(Duration.ofMillis(1))
                .retryExceptions(IllegalStateException.class)
                .ignoreExceptions(IllegalArgumentException.class)
                .build());
        AtomicInteger attempts = new AtomicInteger();

        assertThatThrownBy(() -> ResilienceDecorators.retry(retry, () -> {
            attempts.incrementAndGet();
            throw new IllegalArgumentException("bad request");
        }).get()).isInstanceOf(IllegalArgumentException.class);
        assertThat(attempts).hasValue(1);
    }

    @Test
    void circuitBreakerOpensAfterFailureThreshold() {
        CircuitBreaker breaker = CircuitBreaker.of("catalog", CircuitBreakerConfig.custom()
                .slidingWindowSize(2)
                .minimumNumberOfCalls(2)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(1))
                .build());
        Supplier<String> call = ResilienceDecorators.circuitBreaker(breaker, () -> {
            throw new IllegalStateException("down");
        });

        assertThatThrownBy(call::get).isInstanceOf(IllegalStateException.class);
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        assertThatThrownBy(call::get).isInstanceOf(IllegalStateException.class);
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        assertThatThrownBy(call::get).isInstanceOf(CallNotPermittedException.class);
    }

    @Test
    void halfOpenProbeClosesCircuitBreakerOnSuccess() {
        CircuitBreaker breaker = CircuitBreaker.of("recovering", CircuitBreakerConfig.custom()
                .slidingWindowSize(2)
                .minimumNumberOfCalls(2)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(1))
                .permittedNumberOfCallsInHalfOpenState(1)
                .build());
        breaker.transitionToOpenState();
        breaker.transitionToHalfOpenState();
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.HALF_OPEN);

        String result = ResilienceDecorators.circuitBreaker(breaker, () -> "recovered").get();

        assertThat(result).isEqualTo("recovered");
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    void bulkheadRejectsCallsWhenSaturated() throws Exception {
        Bulkhead bulkhead = Bulkhead.of("limited", BulkheadConfig.custom()
                .maxConcurrentCalls(1)
                .maxWaitDuration(Duration.ZERO)
                .build());
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        try {
            Future<String> first = executor.submit(() -> ResilienceDecorators.bulkhead(bulkhead, () -> {
                entered.countDown();
                try {
                    release.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                return "first";
            }).get());
            assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();

            assertThatThrownBy(() -> ResilienceDecorators.bulkhead(bulkhead, () -> "second").get())
                    .isInstanceOf(BulkheadFullException.class);
            release.countDown();
            assertThat(first.get(5, TimeUnit.SECONDS)).isEqualTo("first");
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void rateLimiterAllowsPermitsWithinCycleAndRejectsExcess() {
        RateLimiter rateLimiter = RateLimiter.of("limited", RateLimiterConfig.custom()
                .limitForPeriod(2)
                .limitRefreshPeriod(Duration.ofMinutes(1))
                .timeoutDuration(Duration.ZERO)
                .build());
        Supplier<String> call = ResilienceDecorators.rateLimiter(rateLimiter, () -> "ok");

        assertThat(call.get()).isEqualTo("ok");
        assertThat(call.get()).isEqualTo("ok");
        assertThatThrownBy(call::get).isInstanceOf(RequestNotPermitted.class);
    }

    @Test
    void timeLimiterTimesOutSlowCall() throws Exception {
        TimeLimiter timeLimiter = TimeLimiter.of("deadline", TimeLimiterConfig.custom()
                .timeoutDuration(Duration.ofMillis(30))
                .cancelRunningFuture(true)
                .build());
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        try {
            assertThat(ResilienceDecorators.withTimeLimiter(timeLimiter, executor, () -> "fast"))
                    .isEqualTo("fast");
            assertThatThrownBy(() -> ResilienceDecorators.withTimeLimiter(timeLimiter, executor, () -> {
                Thread.sleep(300);
                return "late";
            })).isInstanceOf(TimeoutException.class);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void resilientClientReturnsFallbackWhenCircuitIsOpen() {
        CircuitBreaker breaker = CircuitBreaker.of("catalog", CircuitBreakerConfig.custom()
                .slidingWindowSize(2)
                .minimumNumberOfCalls(2)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(1))
                .build());
        Retry retry = Retry.of("catalog", RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(1))
                .retryExceptions(IllegalStateException.class)
                .ignoreExceptions(CallNotPermittedException.class)
                .build());
        ResilientCatalogClient client = new ResilientCatalogClient(breaker, retry);
        AtomicInteger remoteCalls = new AtomicInteger();

        String first = client.fetch(() -> {
            remoteCalls.incrementAndGet();
            throw new IllegalStateException("dependency down");
        }, () -> "fallback");
        String second = client.fetch(() -> {
            remoteCalls.incrementAndGet();
            throw new IllegalStateException("dependency down");
        }, () -> "fallback");

        assertThat(first).isEqualTo("fallback");
        assertThat(second).isEqualTo("fallback");
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        assertThat(remoteCalls).hasValue(2);
    }
}
