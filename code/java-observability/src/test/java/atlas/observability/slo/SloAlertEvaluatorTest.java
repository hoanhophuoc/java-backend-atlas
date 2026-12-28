package atlas.observability.slo;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SloAlertEvaluatorTest {

    private final Slo availability = Slo.ofPercent("catalog-availability", 99.9, 30);

    @Test
    void fastBurnOverOneHourAndFiveMinutesPages() {
        Map<Duration, Double> windows = allWindows(0.02);

        List<AlertDecision> decisions = SloAlertEvaluator.evaluate(availability, windows);

        AlertDecision fast = decision(decisions, "catalog-fast-burn");
        assertThat(fast.firing()).isTrue();
        assertThat(fast.longBurnRate()).isEqualTo(20.0, org.assertj.core.data.Offset.offset(1e-9));
        assertThat(SloAlertEvaluator.highestSeverityFiring(availability, windows))
                .get()
                .extracting(AlertDecision::severity)
                .isEqualTo(BurnRateRule.Severity.PAGE);
    }

    @Test
    void mediumBurnPagesWhileFastBurnStaysQuiet() {
        Map<Duration, Double> windows = allWindows(0.01);

        List<AlertDecision> decisions = SloAlertEvaluator.evaluate(availability, windows);

        assertThat(decision(decisions, "catalog-fast-burn").firing()).isFalse();
        AlertDecision medium = decision(decisions, "catalog-medium-burn");
        assertThat(medium.firing()).isTrue();
        assertThat(medium.severity()).isEqualTo(BurnRateRule.Severity.PAGE);
        assertThat(SloAlertEvaluator.highestSeverityFiring(availability, windows))
                .get()
                .extracting(AlertDecision::ruleName)
                .isEqualTo("catalog-medium-burn");
    }

    @Test
    void shortWindowSuppressesAnAlertAfterAFastRecovery() {
        Map<Duration, Double> windows = new LinkedHashMap<>();
        windows.put(Duration.ofHours(1), 0.02);
        windows.put(Duration.ofMinutes(5), 0.0);
        windows.put(Duration.ofHours(6), 0.02);
        windows.put(Duration.ofMinutes(30), 0.0);
        windows.put(Duration.ofHours(72), 0.02);
        windows.put(Duration.ofHours(6), 0.0);

        assertThat(SloAlertEvaluator.evaluate(availability, windows))
                .noneMatch(AlertDecision::firing);
        assertThat(SloAlertEvaluator.highestSeverityFiring(availability, windows)).isEmpty();
    }

    @Test
    void slowBurnOverThreeDaysCreatesATicket() {
        Map<Duration, Double> windows = allWindows(0.0012);

        List<AlertDecision> decisions = SloAlertEvaluator.evaluate(availability, windows);

        assertThat(decision(decisions, "catalog-fast-burn").firing()).isFalse();
        assertThat(decision(decisions, "catalog-medium-burn").firing()).isFalse();
        AlertDecision slow = decision(decisions, "catalog-slow-burn");
        assertThat(slow.firing()).isTrue();
        assertThat(slow.severity()).isEqualTo(BurnRateRule.Severity.TICKET);
        assertThat(SloAlertEvaluator.highestSeverityFiring(availability, windows))
                .get()
                .extracting(AlertDecision::severity)
                .isEqualTo(BurnRateRule.Severity.TICKET);
    }

    private static Map<Duration, Double> allWindows(double errorRatio) {
        Map<Duration, Double> windows = new LinkedHashMap<>();
        for (BurnRateRule rule : SloAlertEvaluator.defaultRules()) {
            windows.put(rule.longWindow(), errorRatio);
            windows.put(rule.shortWindow(), errorRatio);
        }
        return windows;
    }

    private static AlertDecision decision(List<AlertDecision> decisions, String name) {
        return decisions.stream().filter(decision -> decision.ruleName().equals(name)).findFirst().orElseThrow();
    }
}
