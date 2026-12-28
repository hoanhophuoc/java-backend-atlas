package bible.career.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CareerLevelsTest {

    private static EvidenceItem evidence(
            String title, Competency competency, Scope scope, String metric) {
        return new EvidenceItem(
                title,
                competency,
                "Checkout validation responses changed during the Spring Boot upgrade.",
                "Stabilize the checkout API contract before the busy season.",
                "Mapped validation paths and added contract tests for each error response path.",
                "Reduced checkout support tickets by 38% over four weeks.",
                metric,
                scope,
                "https://example.org/evidence/" + title.replace(' ', '-'));
    }

    @Test
    void referenceMatrixCoversEveryLevelAndCompetency() {
        LevelMatrix matrix = LevelMatrix.referenceMatrix();
        for (CareerLevel level : CareerLevel.values()) {
            assertEquals(10, matrix.competenciesFor(level).size());
            assertTrue(matrix.missingExpectations(level).isEmpty());
        }
    }

    @Test
    void levelProgressionReachesStaffAndCapsAtStaff() {
        assertEquals(CareerLevel.MID, CareerLevel.next(CareerLevel.JUNIOR));
        assertEquals(CareerLevel.SENIOR, CareerLevel.next(CareerLevel.MID));
        assertEquals(CareerLevel.STAFF, CareerLevel.next(CareerLevel.SENIOR));
        assertEquals(CareerLevel.STAFF, CareerLevel.next(CareerLevel.STAFF));
        assertThrows(IllegalArgumentException.class, () -> CareerLevel.next(null));
    }

    @Test
    void matrixGapsListMissingCompetencies() {
        LevelMatrix matrix = LevelMatrix.referenceMatrix();
        List<Competency> gaps = matrix.gaps(
                CareerLevel.SENIOR,
                Set.of(Competency.DESIGN, Competency.OWNERSHIP));
        assertEquals(8, gaps.size());
        assertFalse(gaps.contains(Competency.DESIGN));
        assertTrue(gaps.contains(Competency.OPERATIONS));
        assertThrows(IllegalArgumentException.class, () -> matrix.expectation(CareerLevel.SENIOR, null));
    }

    @Test
    void evidenceRequiresAllStarFields() {
        assertThrows(IllegalArgumentException.class, () -> new EvidenceItem(
                "Title", Competency.DELIVERY, "s", "t", "a", "r", "m", Scope.TEAM, " "));
        assertThrows(IllegalArgumentException.class, () -> new EvidenceItem(
                "Title", null, "s", "t", "a", "r", "m", Scope.TEAM, "link"));
        assertThrows(IllegalArgumentException.class, () -> new EvidenceItem(
                "Title", Competency.DELIVERY, "s", "t", "a", "r", "m", null, "link"));
    }

    @Test
    void starValidatorRejectsMissingNumericMetricAndShortAction() {
        EvidenceItem weak = new EvidenceItem(
                "Weak story",
                Competency.QUALITY,
                "A short situation",
                "A task",
                "did work",
                "faster",
                "improved latency",
                Scope.TEAM,
                "https://example.org/evidence/weak");
        List<String> findings = new StarEvidenceValidator().findings(weak);
        assertEquals(3, findings.size());
        assertTrue(findings.stream().anyMatch(f -> f.contains("metric must include a number")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("action must describe")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("result must describe")));
    }

    @Test
    void starValidatorAcceptsCompleteEvidence() {
        assertTrue(new StarEvidenceValidator().isValid(
                evidence("Checkout contract", Competency.QUALITY, Scope.TEAM, "38% fewer tickets")));
    }

    @Test
    void promotionPacketNeedsThreeItemsFourCompetenciesAndSeniorScope() {
        PromotionPacket empty = new PromotionPacket(CareerLevel.SENIOR, List.of());
        List<String> findings = empty.reviewFindings();
        assertEquals(3, findings.size());
        assertTrue(findings.stream().anyMatch(f -> f.contains("at least 3 evidence items")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("at least 4 competencies")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("team, cross-team, or org-scoped")));
        assertFalse(empty.readyForReview());
    }

    @Test
    void promotionPacketReadyForSeniorWithCompleteEvidence() {
        PromotionPacket packet = new PromotionPacket(CareerLevel.SENIOR, List.of(
                evidence("Checkout contract", Competency.QUALITY, Scope.TEAM, "38% fewer tickets"),
                evidence("Capacity model", Competency.DESIGN, Scope.CROSS_TEAM, "4.98 TiB estimate"),
                evidence("Onboarding path", Competency.MENTORING, Scope.CROSS_TEAM, "2 of 2 engineers"),
                evidence("Incident follow-up", Competency.OPERATIONS, Scope.TEAM, "99.9% SLO")));
        assertTrue(packet.readyForReview(), () -> packet.reviewFindings().toString());
        assertEquals(4, packet.competenciesCovered().size());
    }

    @Test
    void bragDocRejectsDuplicatesAndCountsByCompetency() {
        BragDoc doc = new BragDoc();
        doc.add(evidence("Checkout contract", Competency.QUALITY, Scope.TEAM, "38% fewer tickets"));
        doc.add(evidence("Capacity model", Competency.DESIGN, Scope.CROSS_TEAM, "4.98 TiB estimate"));
        assertEquals(2, doc.entries().size());
        assertEquals(1L, doc.countByCompetency().get(Competency.QUALITY));
        assertThrows(IllegalArgumentException.class, () -> doc.add(
                evidence("Checkout contract", Competency.DELIVERY, Scope.TEAM, "10% faster")));
    }

    @Test
    void bragDocListsWeakCompetencies() {
        BragDoc doc = new BragDoc();
        doc.add(evidence("Checkout contract", Competency.QUALITY, Scope.TEAM, "38% fewer tickets"));
        List<Competency> weak = doc.weakestCompetencies(1);
        assertEquals(9, weak.size());
        assertFalse(weak.contains(Competency.QUALITY));
    }

    @Test
    void levelExpectationRejectsBlankFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new LevelExpectation(CareerLevel.JUNIOR, Competency.DELIVERY, " "));
        assertThrows(IllegalArgumentException.class,
                () -> new LevelExpectation(CareerLevel.JUNIOR, null, "Valid expectation"));
    }
}
