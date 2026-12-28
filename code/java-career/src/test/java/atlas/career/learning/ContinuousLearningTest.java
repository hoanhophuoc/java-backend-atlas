package atlas.career.learning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ContinuousLearningTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 4);

    private static LearningGoal goal(String skill, int hours, LocalDate reviewDate) {
        return new LearningGoal(
                skill,
                "Needs a concrete artifact to prove depth.",
                "Read primary documentation and build one experiment each week.",
                "Publish an experiment note with before and after evidence.",
                "Reviewed one-page artifact with test output and peer feedback.",
                hours,
                reviewDate);
    }

    private static LearningPlan validPlan() {
        return new LearningPlan(
                "Quarter 1 2027 plan",
                START,
                List.of(
                        goal("System design", 3, LocalDate.of(2027, 1, 30)),
                        goal("PostgreSQL 19", 2, LocalDate.of(2027, 2, 20)),
                        goal("Technical writing", 2, LocalDate.of(2027, 3, 10))));
    }

    @Test
    void skillTracksGapAndRejectsRegression() {
        Skill skill = new Skill("PostgreSQL 19", "Database", SkillLevel.WORKING, SkillLevel.PROFICIENT);
        assertTrue(skill.hasGap());
        assertFalse(new Skill("Java 27", "Java", SkillLevel.PROFICIENT, SkillLevel.PROFICIENT).hasGap());
        assertThrows(IllegalArgumentException.class,
                () -> new Skill("Kafka 4.4", "Messaging", SkillLevel.EXPERT, SkillLevel.WORKING));
    }

    @Test
    void learningPlanValidatorAcceptsBalancedPlan() {
        LearningPlanValidator validator = new LearningPlanValidator();
        assertEquals(List.of(), validator.findings(validPlan()));
        assertTrue(validator.balanced(validPlan()));
    }

    @Test
    void learningPlanRejectsTooManyGoalsOverloadAndLateReview() {
        LearningPlan overloaded = new LearningPlan(
                "Overloaded plan",
                START,
                List.of(
                        goal("System design", 3, LocalDate.of(2027, 1, 30)),
                        goal("PostgreSQL 19", 3, LocalDate.of(2027, 2, 20)),
                        goal("Technical writing", 3, LocalDate.of(2027, 3, 10)),
                        goal("Kafka 4.4", 2, LocalDate.of(2027, 5, 1))));
        List<String> findings = new LearningPlanValidator().findings(overloaded);
        assertTrue(findings.stream().anyMatch(f -> f.contains("1-3 goals")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("at most 8 hours")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("within 90 days")));
    }

    @Test
    void learningGoalValidationAndDuplicateSkills() {
        assertThrows(IllegalArgumentException.class,
                () -> goal("System design", 0, LocalDate.of(2027, 1, 30)));
        assertThrows(IllegalArgumentException.class,
                () -> goal("System design", 2, null));
        LearningPlan duplicate = new LearningPlan(
                "Duplicate plan",
                START,
                List.of(
                        goal("System design", 2, LocalDate.of(2027, 1, 30)),
                        goal("system design", 2, LocalDate.of(2027, 2, 10))));
        assertTrue(new LearningPlanValidator().findings(duplicate).stream()
                .anyMatch(f -> f.contains("duplicate goal skill")));
    }

    @Test
    void sourcePolicyAcceptsCurrentPrimaryVersionedSource() {
        SourceEvaluation source = new SourceEvaluation(
                "OpenJDK JDK 27",
                "https://openjdk.org/projects/jdk/27/",
                "OpenJDK",
                SourceKind.OFFICIAL_DOC,
                LocalDate.of(2026, 9, 15),
                true,
                "JDK 27",
                "Current Java release status and JEP set");
        SourceDecision decision = new SourceQualityPolicy()
                .evaluate(source, LocalDate.of(2026, 12, 26));
        assertEquals(SourceDecision.Decision.ACCEPT, decision.decision());
        assertTrue(decision.reasons().isEmpty());
    }

    @Test
    void sourcePolicyVerifiesSecondaryOrUnpinnedSources() {
        SourceQualityPolicy policy = new SourceQualityPolicy();
        SourceEvaluation blog = new SourceEvaluation(
                "Release summary blog",
                "https://example.org/blog/release",
                "Example Publisher",
                SourceKind.BLOG,
                LocalDate.of(2026, 12, 20),
                false,
                "",
                "Summary of a release");
        SourceDecision blogDecision = policy.evaluate(blog, LocalDate.of(2026, 12, 26));
        assertEquals(SourceDecision.Decision.VERIFY, blogDecision.decision());
        assertTrue(blogDecision.reasons().stream().anyMatch(r -> r.contains("not a primary source")));
        assertTrue(blogDecision.reasons().stream().anyMatch(r -> r.contains("low-tier source")));

        SourceEvaluation unpinned = new SourceEvaluation(
                "Spring Boot reference",
                "https://docs.spring.io/spring-boot/",
                "Broadcom",
                SourceKind.OFFICIAL_DOC,
                LocalDate.of(2026, 12, 1),
                true,
                "",
                "Current APIs");
        SourceDecision unpinnedDecision = policy.evaluate(unpinned, LocalDate.of(2026, 12, 26));
        assertEquals(SourceDecision.Decision.VERIFY, unpinnedDecision.decision());
        assertTrue(unpinnedDecision.reasons().stream().anyMatch(r -> r.contains("pin the version")));
    }

    @Test
    void sourcePolicyRejectsStaleSecondaryAndFutureDates() {
        SourceQualityPolicy policy = new SourceQualityPolicy();
        SourceEvaluation oldBlog = new SourceEvaluation(
                "Old summary",
                "https://example.org/blog/old",
                "Example Publisher",
                SourceKind.BLOG,
                LocalDate.of(2025, 1, 1),
                false,
                "",
                "Summary");
        SourceDecision oldDecision = policy.evaluate(oldBlog, LocalDate.of(2026, 12, 26));
        assertEquals(SourceDecision.Decision.REJECT, oldDecision.decision());
        assertTrue(oldDecision.reasons().stream().anyMatch(r -> r.contains("secondary and stale")));

        SourceEvaluation future = new SourceEvaluation(
                "Future doc",
                "https://example.org/future",
                "OpenJDK",
                SourceKind.OFFICIAL_DOC,
                LocalDate.of(2027, 1, 1),
                true,
                "27",
                "Current APIs");
        SourceDecision futureDecision = policy.evaluate(future, LocalDate.of(2026, 12, 26));
        assertEquals(SourceDecision.Decision.REJECT, futureDecision.decision());
        assertTrue(futureDecision.reasons().stream().anyMatch(r -> r.contains("future")));
    }

    @Test
    void reviewRhythmValidatesMinutesDayAndQuestions() {
        ReviewRhythm valid = new ReviewRhythm(
                30, "Friday", List.of("What did I learn?", "What did I build?", "What is next?"));
        assertEquals(List.of(), valid.findings());
        assertThrows(IllegalArgumentException.class,
                () -> new ReviewRhythm(10, "Friday", List.of("a", "b", "c")));
        assertThrows(IllegalArgumentException.class,
                () -> new ReviewRhythm(30, "Funday", List.of("a", "b", "c")));
        ReviewRhythm shortRetro = new ReviewRhythm(30, "Monday", List.of("a", "b"));
        assertEquals(1, shortRetro.findings().size());
    }

    @Test
    void weeklyRetroValidatorRequiresActionableExperiment() {
        WeeklyRetro valid = new WeeklyRetro(
                "Capacity assumptions change design choices more than component names.",
                "Built the capacity estimator and finished a worked URL shortener answer.",
                "I read extra articles instead of asking for a score.",
                "Complete one timed design and ask a peer to score reliability.",
                "https://example.org/evidence/weekly-retro");
        assertTrue(new RetroValidator().actionable(valid));

        WeeklyRetro weak = new WeeklyRetro(
                "Read docs.",
                "Notes",
                "None",
                "Read more",
                "internal");
        List<String> findings = new RetroValidator().findings(weak);
        assertTrue(findings.stream().anyMatch(f -> f.contains("learning note")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("built note")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("testable action")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("evidenceLink")));
    }

    @Test
    void releaseWatchLimitsFeedsRejectsDuplicatesAndFindsDueItems() {
        ReleaseWatch watch = new ReleaseWatch();
        for (int i = 0; i < 5; i++) {
            watch.add(new ReleaseWatchItem(
                    "Feed " + i,
                    "https://example.org/feed/" + i,
                    WatchCadence.WEEKLY,
                    LocalDate.of(2026, 12, 26)));
        }
        assertThrows(IllegalArgumentException.class, () -> watch.add(new ReleaseWatchItem(
                "Overflow",
                "https://example.org/overflow",
                WatchCadence.MONTHLY,
                LocalDate.of(2026, 12, 26))));
        ReleaseWatch duplicate = new ReleaseWatch();
        duplicate.add(new ReleaseWatchItem(
                "Same", "https://example.org/a", WatchCadence.WEEKLY, LocalDate.of(2026, 12, 26)));
        assertThrows(IllegalArgumentException.class, () -> duplicate.add(new ReleaseWatchItem(
                "same", "https://example.org/b", WatchCadence.WEEKLY, LocalDate.of(2026, 12, 26))));
        assertEquals(0, watch.due(LocalDate.of(2027, 1, 1)).size());
        assertEquals(5, watch.due(LocalDate.of(2027, 1, 2)).size());
    }
}
