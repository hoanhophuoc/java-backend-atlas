package atlas.distributed.failure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.time.Duration;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class FailureModesTest {

    @Test
    void classifiesRetryableAndNonRetryableFailures() {
        assertThat(FailureClassifier.classifyStatus(408)).isEqualTo(FailureClassifier.Kind.RETRYABLE);
        assertThat(FailureClassifier.classifyStatus(429)).isEqualTo(FailureClassifier.Kind.RETRYABLE);
        assertThat(FailureClassifier.classifyStatus(503)).isEqualTo(FailureClassifier.Kind.RETRYABLE);
        assertThat(FailureClassifier.classifyStatus(400)).isEqualTo(FailureClassifier.Kind.NON_RETRYABLE);
        assertThat(FailureClassifier.classifyStatus(404)).isEqualTo(FailureClassifier.Kind.NON_RETRYABLE);
        assertThat(FailureClassifier.classifyStatus(409)).isEqualTo(FailureClassifier.Kind.NON_RETRYABLE);
        assertThat(FailureClassifier.isRetryable(new IOException("reset"))).isTrue();
        assertThat(FailureClassifier.isRetryable(new IllegalArgumentException("bad input"))).isFalse();
    }

    @Test
    void deadlineUsesMonotonicTimeAndNeverGoesNegative() {
        AtomicLong nanos = new AtomicLong(1_000_000_000L);
        Deadline deadline = Deadline.after(Duration.ofMillis(500), nanos::get);

        assertThat(deadline.remaining()).isEqualTo(Duration.ofMillis(500));
        assertThat(deadline.isExpired()).isFalse();

        nanos.addAndGet(Duration.ofMillis(200).toNanos());
        assertThat(deadline.remaining()).isEqualTo(Duration.ofMillis(300));

        nanos.addAndGet(Duration.ofMillis(400).toNanos());
        assertThat(deadline.remaining()).isZero();
        assertThat(deadline.isExpired()).isTrue();
    }

    @Test
    void exponentialBackoffGrowsCapsAndJittersWithinBounds() {
        ExponentialBackoff policy = new ExponentialBackoff(
                Duration.ofMillis(100), Duration.ofSeconds(1), 0.5);
        Random random = new Random(42);

        Duration first = policy.delay(1, random);
        Duration second = policy.delay(2, random);
        Duration capped = policy.delay(10, random);

        assertThat(first.toMillis()).isBetween(100L, 150L);
        assertThat(second.toMillis()).isBetween(200L, 300L);
        assertThat(capped).isEqualTo(Duration.ofSeconds(1));
        assertThatThrownBy(() -> policy.delay(0, random)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void retryBudgetSlidesWithTheWindow() {
        AtomicLong now = new AtomicLong(0);
        RetryBudget budget = new RetryBudget(2, Duration.ofSeconds(1), now::get);

        assertThat(budget.tryAcquire()).isTrue();
        assertThat(budget.tryAcquire()).isTrue();
        assertThat(budget.tryAcquire()).isFalse();
        assertThat(budget.used()).isEqualTo(2);

        now.addAndGet(Duration.ofMillis(1100).toNanos());
        assertThat(budget.tryAcquire()).isTrue();
        assertThat(budget.used()).isEqualTo(1);
    }

    @Test
    void retryBudgetBoundsCallAmplificationDuringAnOutage() {
        AtomicLong now = new AtomicLong(0);
        RetryBudget budget = new RetryBudget(2, Duration.ofSeconds(10), now::get);
        AtomicInteger dependencyCalls = new AtomicInteger();
        int clientRequests = 20;

        for (int request = 0; request < clientRequests; request++) {
            dependencyCalls.incrementAndGet();
            for (int retry = 0; retry < 3; retry++) {
                if (!budget.tryAcquire()) {
                    break;
                }
                dependencyCalls.incrementAndGet();
            }
        }

        assertThat(dependencyCalls.get()).isEqualTo(clientRequests + 2);
    }
}
