package bible.craft.quality;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates a Sonar-style quality gate focused on new code.
 * Default thresholds follow the documented Sonar way gate: zero new issues,
 * all new security hotspots reviewed, >= 80% new-code coverage, <= 3% new-code duplication.
 * Small changes (< 20 new lines) ignore coverage and duplication by default,
 * matching SonarQube's quality gate fudge factor.
 */
public final class QualityGatePolicy {

    public static final double MIN_COVERAGE_PERCENT = 80.0;
    public static final double MAX_DUPLICATION_PERCENT = 3.0;
    public static final int SMALL_CHANGE_LINES = 20;

    private final double minCoveragePercent;
    private final double maxDuplicationPercent;
    private final boolean ignoreSmallChanges;

    public QualityGatePolicy() {
        this(MIN_COVERAGE_PERCENT, MAX_DUPLICATION_PERCENT, true);
    }

    public QualityGatePolicy(double minCoveragePercent, double maxDuplicationPercent, boolean ignoreSmallChanges) {
        if (minCoveragePercent < 0 || minCoveragePercent > 100) {
            throw new IllegalArgumentException("minCoveragePercent must be 0..100");
        }
        if (maxDuplicationPercent < 0 || maxDuplicationPercent > 100) {
            throw new IllegalArgumentException("maxDuplicationPercent must be 0..100");
        }
        this.minCoveragePercent = minCoveragePercent;
        this.maxDuplicationPercent = maxDuplicationPercent;
        this.ignoreSmallChanges = ignoreSmallChanges;
    }

    public GateResult evaluate(QualityReport report) {
        List<String> failures = new ArrayList<>();
        if (report.newIssues() > 0) {
            failures.add("new issues must be 0, was " + report.newIssues());
        }
        if (report.reviewedSecurityHotspotPercent() < 100.0) {
            failures.add("new security hotspots reviewed must be 100%, was "
                    + report.reviewedSecurityHotspotPercent() + "%");
        }
        boolean applySizeMetrics = !ignoreSmallChanges || report.newLines() >= SMALL_CHANGE_LINES;
        if (applySizeMetrics) {
            if (report.coveragePercent() < minCoveragePercent) {
                failures.add("new-code coverage must be >= " + minCoveragePercent + "%, was "
                        + report.coveragePercent() + "%");
            }
            if (report.duplicationPercent() > maxDuplicationPercent) {
                failures.add("new-code duplication must be <= " + maxDuplicationPercent + "%, was "
                        + report.duplicationPercent() + "%");
            }
        }
        return new GateResult(failures.isEmpty(), List.copyOf(failures));
    }

    public record QualityReport(
            int newLines,
            int newIssues,
            int newSecurityHotspots,
            int reviewedSecurityHotspots,
            double coveragePercent,
            double duplicationPercent) {

        public QualityReport {
            if (newLines < 0 || newIssues < 0 || newSecurityHotspots < 0 || reviewedSecurityHotspots < 0) {
                throw new IllegalArgumentException("counts must be non-negative");
            }
            if (reviewedSecurityHotspots > newSecurityHotspots) {
                throw new IllegalArgumentException("reviewed hotspots cannot exceed new hotspots");
            }
            if (coveragePercent < 0 || coveragePercent > 100 || duplicationPercent < 0 || duplicationPercent > 100) {
                throw new IllegalArgumentException("percentages must be 0..100");
            }
        }

        public double reviewedSecurityHotspotPercent() {
            if (newSecurityHotspots == 0) {
                return 100.0;
            }
            return reviewedSecurityHotspots * 100.0 / newSecurityHotspots;
        }
    }

    public record GateResult(boolean passed, List<String> failures) {
    }
}
