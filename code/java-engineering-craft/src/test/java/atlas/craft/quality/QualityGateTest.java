package atlas.craft.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class QualityGateTest {

    private final QualityGatePolicy policy = new QualityGatePolicy();

    @Test
    void passesWhenNewCodeMeetsAllSonarWayThresholds() {
        QualityGatePolicy.QualityReport report =
                new QualityGatePolicy.QualityReport(40, 0, 2, 2, 80.0, 3.0);
        QualityGatePolicy.GateResult result = policy.evaluate(report);
        assertTrue(result.passed());
        assertEquals(0, result.failures().size());
    }

    @Test
    void failsWhenNewIssuesExist() {
        QualityGatePolicy.QualityReport report =
                new QualityGatePolicy.QualityReport(40, 1, 0, 0, 95.0, 0.0);
        QualityGatePolicy.GateResult result = policy.evaluate(report);
        assertFalse(result.passed());
        assertTrue(result.failures().getFirst().contains("new issues"));
    }

    @Test
    void failsWhenSecurityHotspotsAreNotReviewed() {
        QualityGatePolicy.QualityReport report =
                new QualityGatePolicy.QualityReport(40, 0, 2, 1, 95.0, 0.0);
        QualityGatePolicy.GateResult result = policy.evaluate(report);
        assertFalse(result.passed());
        assertEquals(50.0, report.reviewedSecurityHotspotPercent());
        assertTrue(result.failures().getFirst().contains("hotspots"));
    }

    @Test
    void failsWhenCoverageIsBelowEightyPercent() {
        QualityGatePolicy.QualityReport report =
                new QualityGatePolicy.QualityReport(40, 0, 0, 0, 79.9, 0.0);
        QualityGatePolicy.GateResult result = policy.evaluate(report);
        assertFalse(result.passed());
        assertTrue(result.failures().getFirst().contains("coverage"));
    }

    @Test
    void failsWhenDuplicationExceedsThreePercent() {
        QualityGatePolicy.QualityReport report =
                new QualityGatePolicy.QualityReport(40, 0, 0, 0, 90.0, 3.1);
        QualityGatePolicy.GateResult result = policy.evaluate(report);
        assertFalse(result.passed());
        assertTrue(result.failures().getFirst().contains("duplication"));
    }

    @Test
    void ignoresCoverageAndDuplicationForSmallChangesByDefault() {
        QualityGatePolicy.QualityReport report =
                new QualityGatePolicy.QualityReport(19, 0, 0, 0, 10.0, 50.0);
        assertTrue(policy.evaluate(report).passed());
    }

    @Test
    void canDisableSmallChangeFudgeFactor() {
        QualityGatePolicy strict = new QualityGatePolicy(80.0, 3.0, false);
        QualityGatePolicy.QualityReport report =
                new QualityGatePolicy.QualityReport(5, 0, 0, 0, 10.0, 50.0);
        QualityGatePolicy.GateResult result = strict.evaluate(report);
        assertFalse(result.passed());
        assertEquals(2, result.failures().size());
    }

    @Test
    void rejectsInconsistentOrOutOfRangeReport() {
        assertThrows(IllegalArgumentException.class,
                () -> new QualityGatePolicy.QualityReport(25, 0, 1, 2, 90.0, 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> new QualityGatePolicy.QualityReport(25, 0, 0, 0, 101.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new QualityGatePolicy(-1, 3, true));
    }
}
