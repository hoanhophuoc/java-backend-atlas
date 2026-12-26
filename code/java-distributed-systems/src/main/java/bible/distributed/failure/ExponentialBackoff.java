package bible.distributed.failure;

import java.time.Duration;
import java.util.random.RandomGenerator;

/**
 * Exponential backoff with bounded jitter. Attempt 1 waits base; each later
 * attempt doubles the delay up to max, then adds jitter up to jitterRatio.
 */
public final class ExponentialBackoff {

    private final long baseMillis;
    private final long maxMillis;
    private final double jitterRatio;

    public ExponentialBackoff(Duration base, Duration max, double jitterRatio) {
        if (base.isNegative() || base.isZero()) {
            throw new IllegalArgumentException("base must be positive");
        }
        if (max.compareTo(base) < 0) {
            throw new IllegalArgumentException("max must be >= base");
        }
        if (jitterRatio < 0.0 || jitterRatio > 1.0) {
            throw new IllegalArgumentException("jitterRatio must be between 0 and 1");
        }
        this.baseMillis = base.toMillis();
        this.maxMillis = max.toMillis();
        this.jitterRatio = jitterRatio;
    }

    public Duration delay(int attempt, RandomGenerator random) {
        if (attempt < 1) {
            throw new IllegalArgumentException("attempt must be >= 1");
        }
        long exponential = baseMillis;
        for (int i = 1; i < attempt && exponential < maxMillis; i++) {
            exponential = exponential > maxMillis / 2 ? maxMillis : exponential * 2;
        }
        long capped = Math.min(exponential, maxMillis);
        long jitter = (long) (capped * jitterRatio * random.nextDouble());
        return Duration.ofMillis(Math.min(capped + jitter, maxMillis));
    }
}
