package atlas.distributed.failure;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.LongSupplier;

/**
 * Sliding-window retry budget. A client can retry only while the number of
 * retries in the window stays below the configured limit.
 */
public final class RetryBudget {

    private final int maxRetries;
    private final long windowNanos;
    private final LongSupplier nanoTime;
    private final Deque<Long> retryTimes = new ArrayDeque<>();

    public RetryBudget(int maxRetries, Duration window, LongSupplier nanoTime) {
        if (maxRetries < 0) {
            throw new IllegalArgumentException("maxRetries must not be negative");
        }
        if (window.isNegative() || window.isZero()) {
            throw new IllegalArgumentException("window must be positive");
        }
        this.maxRetries = maxRetries;
        this.windowNanos = window.toNanos();
        this.nanoTime = nanoTime;
    }

    public synchronized boolean tryAcquire() {
        long now = nanoTime.getAsLong();
        long cutoff = now - windowNanos;
        while (!retryTimes.isEmpty() && retryTimes.peekFirst() <= cutoff) {
            retryTimes.removeFirst();
        }
        if (retryTimes.size() >= maxRetries) {
            return false;
        }
        retryTimes.addLast(now);
        return true;
    }

    public synchronized int used() {
        return retryTimes.size();
    }
}
