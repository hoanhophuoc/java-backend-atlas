package atlas.observability.slo;

public record AlertDecision(
        String ruleName,
        BurnRateRule.Severity severity,
        double longBurnRate,
        double shortBurnRate,
        boolean firing) {
}
