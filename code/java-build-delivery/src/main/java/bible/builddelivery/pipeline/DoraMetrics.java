package bible.builddelivery.pipeline;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public final class DoraMetrics {

    private DoraMetrics() {
    }

    public record Deployment(
            String id,
            Instant committedAt,
            Instant deployedAt,
            Instant recoveredAt,
            boolean failed,
            boolean unplannedRework) {
    }

    public record Summary(
            double changeLeadTimeHours,
            double deploymentFrequencyPerDay,
            double failedDeploymentRecoveryTimeHours,
            double changeFailRate,
            double deploymentReworkRate) {
    }

    public static Summary from(List<Deployment> deployments, Instant windowStart, Instant windowEnd) {
        List<Deployment> inWindow = deployments.stream()
                .filter(deployment -> !deployment.deployedAt().isBefore(windowStart)
                        && !deployment.deployedAt().isAfter(windowEnd))
                .toList();
        if (inWindow.isEmpty()) {
            return new Summary(0, 0, 0, 0, 0);
        }
        double days = Math.max(1.0 / 24.0, Duration.between(windowStart, windowEnd).toSeconds() / 86_400.0);
        double leadTime = inWindow.stream()
                .mapToDouble(deployment -> Duration.between(deployment.committedAt(), deployment.deployedAt()).toSeconds() / 3600.0)
                .average()
                .orElse(0);
        long failed = inWindow.stream().filter(Deployment::failed).count();
        double recovery = inWindow.stream()
                .filter(deployment -> deployment.failed() && deployment.recoveredAt() != null)
                .mapToDouble(deployment -> Duration.between(deployment.deployedAt(), deployment.recoveredAt()).toSeconds() / 3600.0)
                .average()
                .orElse(0);
        long rework = inWindow.stream().filter(Deployment::unplannedRework).count();
        return new Summary(
                round(leadTime),
                round(inWindow.size() / days),
                round(recovery),
                round((double) failed / inWindow.size()),
                round((double) rework / inWindow.size()));
    }

    private static double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
