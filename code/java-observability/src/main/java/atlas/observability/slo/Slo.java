package atlas.observability.slo;

public record Slo(String name, double targetRatio, int windowDays) {

    public Slo {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (targetRatio <= 0 || targetRatio >= 1) {
            throw new IllegalArgumentException("targetRatio must be in (0, 1)");
        }
        if (windowDays <= 0) {
            throw new IllegalArgumentException("windowDays must be positive");
        }
    }

    public static Slo ofPercent(String name, double targetPercent, int windowDays) {
        if (targetPercent <= 0 || targetPercent >= 100) {
            throw new IllegalArgumentException("targetPercent must be in (0, 100)");
        }
        return new Slo(name, targetPercent / 100.0, windowDays);
    }

    public double errorBudgetRatio() {
        return 1.0 - targetRatio;
    }

    public double errorBudgetMinutes() {
        return windowDays * 24.0 * 60.0 * errorBudgetRatio();
    }

    public double burnRate(double observedErrorRatio) {
        if (observedErrorRatio < 0 || observedErrorRatio > 1 || Double.isNaN(observedErrorRatio)) {
            throw new IllegalArgumentException("observedErrorRatio must be in [0, 1]");
        }
        return observedErrorRatio / errorBudgetRatio();
    }
}
