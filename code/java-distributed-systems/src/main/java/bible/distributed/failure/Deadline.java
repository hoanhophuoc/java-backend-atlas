package bible.distributed.failure;

import java.time.Duration;
import java.util.function.LongSupplier;

/**
 * Monotonic request deadline. Use nanoTime, never wall-clock time, so clock
 * adjustments do not change a request timeout.
 */
public final class Deadline {

    private final long deadlineNanos;
    private final LongSupplier nanoTime;

    private Deadline(long deadlineNanos, LongSupplier nanoTime) {
        this.deadlineNanos = deadlineNanos;
        this.nanoTime = nanoTime;
    }

    public static Deadline after(Duration timeout, LongSupplier nanoTime) {
        if (timeout.isNegative()) {
            throw new IllegalArgumentException("timeout must not be negative");
        }
        long now = nanoTime.getAsLong();
        return new Deadline(now + timeout.toNanos(), nanoTime);
    }

    public Duration remaining() {
        long remaining = deadlineNanos - nanoTime.getAsLong();
        return remaining <= 0 ? Duration.ZERO : Duration.ofNanos(remaining);
    }

    public boolean isExpired() {
        return remaining().isZero();
    }
}
