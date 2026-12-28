package atlas.observability.slo;

import java.time.Duration;

public record BurnRateRule(String name, Duration longWindow, Duration shortWindow, double threshold, Severity severity) {

    public enum Severity {
        TICKET,
        PAGE;

        public int priority() {
            return this == PAGE ? 2 : 1;
        }
    }

    public BurnRateRule {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (longWindow == null || shortWindow == null || longWindow.isNegative() || shortWindow.isNegative()
                || longWindow.isZero() || shortWindow.isZero()) {
            throw new IllegalArgumentException("windows must be positive");
        }
        if (threshold <= 0) {
            throw new IllegalArgumentException("threshold must be positive");
        }
        if (severity == null) {
            throw new IllegalArgumentException("severity must not be null");
        }
    }
}
