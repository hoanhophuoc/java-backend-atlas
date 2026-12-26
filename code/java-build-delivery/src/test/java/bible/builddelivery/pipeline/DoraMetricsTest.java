package bible.builddelivery.pipeline;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class DoraMetricsTest {

    @Test
    void computesFiveDoraMetricsFromDeploymentHistory() {
        Instant start = Instant.parse("2026-12-01T00:00:00Z");
        Instant end = Instant.parse("2026-12-11T00:00:00Z");
        List<DoraMetrics.Deployment> deployments = List.of(
                new DoraMetrics.Deployment("d1", start, start.plusSeconds(2 * 3600), null, false, false),
                new DoraMetrics.Deployment("d2", start.plusSeconds(86_400), start.plusSeconds(86_400 + 4 * 3600), null, false, false),
                new DoraMetrics.Deployment("d3", start.plusSeconds(2 * 86_400), start.plusSeconds(2 * 86_400 + 6 * 3600),
                        start.plusSeconds(3 * 86_400), true, false),
                new DoraMetrics.Deployment("d4", start.plusSeconds(4 * 86_400), start.plusSeconds(4 * 86_400 + 4 * 3600), null, false, true));

        DoraMetrics.Summary summary = DoraMetrics.from(deployments, start, end);

        assertThat(summary.changeLeadTimeHours()).isEqualTo(4.0);
        assertThat(summary.deploymentFrequencyPerDay()).isEqualTo(0.4);
        assertThat(summary.failedDeploymentRecoveryTimeHours()).isEqualTo(18.0);
        assertThat(summary.changeFailRate()).isEqualTo(0.25);
        assertThat(summary.deploymentReworkRate()).isEqualTo(0.25);
    }

    @Test
    void ignoresDeploymentsOutsideWindowAndHandlesEmptyHistory() {
        Instant start = Instant.parse("2026-12-01T00:00:00Z");
        Instant end = Instant.parse("2026-12-02T00:00:00Z");
        DoraMetrics.Deployment inside = new DoraMetrics.Deployment(
                "inside", start, start.plusSeconds(3600), null, false, false);
        DoraMetrics.Deployment outside = new DoraMetrics.Deployment(
                "outside", end.plusSeconds(3600), end.plusSeconds(7200), null, true, true);

        DoraMetrics.Summary summary = DoraMetrics.from(List.of(inside, outside), start, end);

        assertThat(summary.deploymentFrequencyPerDay()).isEqualTo(1.0);
        assertThat(summary.changeLeadTimeHours()).isEqualTo(1.0);
        assertThat(summary.changeFailRate()).isZero();
        assertThat(DoraMetrics.from(List.of(), start, end).deploymentFrequencyPerDay()).isZero();
    }
}
