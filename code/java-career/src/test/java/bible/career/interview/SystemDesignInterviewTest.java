package bible.career.interview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SystemDesignInterviewTest {

    private static DesignAnswer completeAnswer() {
        return new DesignAnswer(
                "Design a URL shortener",
                List.of("Create short links", "Redirect to long URL"),
                List.of("99.9% redirect availability", "p99 latency under 100 ms"),
                List.of("10M DAU", "90% reads", "Analytics can be eventual"),
                List.of("231.5 average QPS", "694.4 peak QPS", "4.98 TiB replicated storage"),
                List.of("POST /v1/urls", "url_mapping(code PK, long_url, owner_id)"),
                List.of("Client -> gateway -> redirect service -> cache -> database"),
                List.of("Cache hot codes with TTL", "Allocate base62 ranges per node"),
                List.of("Retry reads with jitter", "Analytics is eventually consistent via a queue"),
                List.of("Rate limit per key and IP", "Validate long URL schemes"),
                List.of("SQL primary/replica vs NoSQL", "Cache vs read replica"),
                List.of("Multi-region reads", "Add abuse scoring off the write path"));
    }

    private static Map<Dimension, String> evidenceNotes() {
        Map<Dimension, String> notes = new EnumMap<>(Dimension.class);
        for (Dimension dimension : Dimension.values()) {
            notes.put(dimension, "Concrete evidence for " + dimension);
        }
        return notes;
    }

    private static Map<Dimension, Rating> ratings(Rating defaultRating) {
        Map<Dimension, Rating> ratings = new EnumMap<>(Dimension.class);
        for (Dimension dimension : Dimension.values()) {
            ratings.put(dimension, defaultRating);
        }
        return ratings;
    }

    @Test
    void urlShortenerEstimateMatchesWorkedExample() {
        CapacityPlan plan = new CapacityEstimator().estimate(
                10_000_000, 2, 3.0, 90, 500, 5, 3.0);
        assertEquals(231.48, plan.averageQps(), 0.01);
        assertEquals(694.44, plan.peakQps(), 0.01);
        assertEquals(1_388.89, plan.peakWithHeadroomQps(), 0.01);
        assertEquals(625.0, plan.readQps(), 0.01);
        assertEquals(69.44, plan.writeQps(), 0.01);
        assertEquals(4.98, plan.storageTiB(), 0.01);
        assertEquals(2_000_000.0, plan.dailyWrites(), 0.01);
    }

    @Test
    void estimatorRejectsInvalidInputs() {
        CapacityEstimator estimator = new CapacityEstimator();
        assertThrows(IllegalArgumentException.class,
                () -> estimator.estimate(0, 2, 3.0, 90, 500, 5, 3.0));
        assertThrows(IllegalArgumentException.class,
                () -> estimator.estimate(100, 2, 0.5, 90, 500, 5, 3.0));
        assertThrows(IllegalArgumentException.class,
                () -> estimator.estimate(100, 2, 3.0, 101, 500, 5, 3.0));
        assertThrows(IllegalArgumentException.class,
                () -> estimator.estimate(100, 2, 3.0, 90, 500, 11, 3.0));
        assertThrows(IllegalArgumentException.class,
                () -> estimator.estimate(100, 2, 3.0, 90, 500, 5, 6.0));
    }

    @Test
    void estimatorHandlesWriteOnlyTraffic() {
        CapacityPlan plan = new CapacityEstimator().estimate(
                1_000_000, 10, 2.0, 0, 100, 1, 1.0);
        assertEquals(0.0, plan.readQps(), 0.0001);
        assertEquals(plan.peakQps(), plan.writeQps(), 0.0001);
        assertEquals(231.48, plan.peakQps(), 0.01);
    }

    @Test
    void formatsStorageUnits() {
        assertEquals("512.0 MiB", CapacityEstimator.formatGiB(0.5));
        assertEquals("2.5 GiB", CapacityEstimator.formatGiB(2.5));
        assertEquals("2.00 TiB", CapacityEstimator.formatGiB(2048.0));
    }

    @Test
    void designAnswerValidatorFindsMissingSections() {
        DesignAnswer empty = new DesignAnswer(
                "Design a feed", List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        List<String> missing = new DesignAnswerValidator().missingSections(empty);
        assertEquals(11, missing.size());
        assertTrue(missing.contains("at least two explicit trade-offs"));
        assertFalse(new DesignAnswerValidator().isComplete(empty));
    }

    @Test
    void completeDesignAnswerPasses() {
        DesignAnswer answer = completeAnswer();
        assertEquals(List.of(), new DesignAnswerValidator().missingSections(answer));
        assertTrue(new DesignAnswerValidator().isComplete(answer));
    }

    @Test
    void scorecardValidatorRequiresEveryDimensionAndEvidence() {
        InterviewScorecard scorecard = new InterviewScorecard(
                "Interviewer A", "URL shortener", Map.of(), Map.of(),
                HiringRecommendation.BORDERLINE, "Incomplete notes");
        List<String> findings = new ScorecardValidator().findings(scorecard);
        assertEquals(14, findings.size());
        assertEquals(7, findings.stream().filter(f -> f.startsWith("missing rating")).count());
        assertEquals(7, findings.stream().filter(f -> f.startsWith("missing evidence")).count());
    }

    @Test
    void strongHireRequiresAllSolidOrBetter() {
        Map<Dimension, Rating> ratings = ratings(Rating.SOLID);
        ratings.put(Dimension.TRADE_OFFS, Rating.BORDERLINE);
        InterviewScorecard scorecard = new InterviewScorecard(
                "Interviewer A", "URL shortener", ratings, evidenceNotes(),
                HiringRecommendation.STRONG_HIRE, "Strong overall");
        List<String> findings = new ScorecardValidator().findings(scorecard);
        assertEquals(1, findings.size());
        assertTrue(findings.getFirst().contains("STRONG_HIRE requires every dimension"));
        assertFalse(new ScorecardValidator().consistent(scorecard));
    }

    @Test
    void poorRatingRequiresNoHire() {
        Map<Dimension, Rating> ratings = ratings(Rating.SOLID);
        ratings.put(Dimension.DESIGN, Rating.POOR);
        InterviewScorecard scorecard = new InterviewScorecard(
                "Interviewer A", "URL shortener", ratings, evidenceNotes(),
                HiringRecommendation.HIRE, "Hire despite design gap");
        List<String> findings = new ScorecardValidator().findings(scorecard);
        assertEquals(2, findings.size());
        assertTrue(findings.stream().anyMatch(f -> f.contains("POOR dimension requires NO_HIRE")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("HIRE is inconsistent")));
    }

    @Test
    void consistentSolidScorecardIsHireReadyAndFlagsNoHireMismatch() {
        InterviewScorecard hire = new InterviewScorecard(
                "Interviewer A", "URL shortener", ratings(Rating.SOLID), evidenceNotes(),
                HiringRecommendation.HIRE, "Every dimension solid");
        assertTrue(new ScorecardValidator().consistent(hire));

        InterviewScorecard mismatch = new InterviewScorecard(
                "Interviewer A", "URL shortener", ratings(Rating.SOLID), evidenceNotes(),
                HiringRecommendation.NO_HIRE, "Inconsistent");
        assertTrue(new ScorecardValidator().findings(mismatch).stream()
                .anyMatch(f -> f.contains("recalibrate")));
    }
}
