package bible.observability.slo;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class SloAlertEvaluator {

    private SloAlertEvaluator() {
    }

    public static List<BurnRateRule> defaultRules() {
        return List.of(
                new BurnRateRule("catalog-fast-burn", Duration.ofHours(1), Duration.ofMinutes(5), 14.4, BurnRateRule.Severity.PAGE),
                new BurnRateRule("catalog-medium-burn", Duration.ofHours(6), Duration.ofMinutes(30), 6.0, BurnRateRule.Severity.PAGE),
                new BurnRateRule("catalog-slow-burn", Duration.ofHours(72), Duration.ofHours(6), 1.0, BurnRateRule.Severity.TICKET));
    }

    public static List<AlertDecision> evaluate(Slo slo, Map<Duration, Double> errorRatioByWindow) {
        return defaultRules().stream().map(rule -> evaluate(slo, rule, errorRatioByWindow)).toList();
    }

    public static AlertDecision evaluate(Slo slo, BurnRateRule rule, Map<Duration, Double> errorRatioByWindow) {
        double longBurnRate = slo.burnRate(errorRatioByWindow.getOrDefault(rule.longWindow(), 0.0));
        double shortBurnRate = slo.burnRate(errorRatioByWindow.getOrDefault(rule.shortWindow(), 0.0));
        boolean firing = longBurnRate >= rule.threshold() && shortBurnRate >= rule.threshold();
        return new AlertDecision(rule.name(), rule.severity(), longBurnRate, shortBurnRate, firing);
    }

    public static Optional<AlertDecision> highestSeverityFiring(Slo slo, Map<Duration, Double> errorRatioByWindow) {
        return evaluate(slo, errorRatioByWindow).stream()
                .filter(AlertDecision::firing)
                .max(Comparator.comparingInt(decision -> decision.severity().priority()));
    }
}
