package bible.career.interview;

import java.util.ArrayList;
import java.util.List;

/**
 * Structured scorecard checks: rate every dimension, record evidence, and keep the overall
 * recommendation consistent with the dimension ratings.
 */
public final class ScorecardValidator {

    public List<String> findings(InterviewScorecard scorecard) {
        if (scorecard == null) {
            throw new IllegalArgumentException("scorecard is required");
        }
        List<String> findings = new ArrayList<>();
        for (Dimension dimension : Dimension.values()) {
            Rating rating = scorecard.ratings().get(dimension);
            if (rating == null) {
                findings.add("missing rating for " + dimension);
            }
            String evidence = scorecard.evidence().get(dimension);
            if (evidence == null || evidence.isBlank()) {
                findings.add("missing evidence notes for " + dimension);
            }
        }
        boolean anyPoor = scorecard.ratings().values().stream()
                .anyMatch(rating -> rating == Rating.POOR);
        boolean allAtLeastSolid = !scorecard.ratings().isEmpty()
                && Dimension.values().length == scorecard.ratings().size()
                && scorecard.ratings().values().stream()
                        .allMatch(rating -> rating.atLeast(Rating.SOLID));
        if (anyPoor && scorecard.recommendation() != HiringRecommendation.NO_HIRE) {
            findings.add("a POOR dimension requires NO_HIRE or calibrated escalation");
        }
        if (scorecard.recommendation() == HiringRecommendation.STRONG_HIRE
                && !allAtLeastSolid) {
            findings.add("STRONG_HIRE requires every dimension at SOLID or better");
        }
        if (scorecard.recommendation() == HiringRecommendation.HIRE
                && anyPoor) {
            findings.add("HIRE is inconsistent with a POOR rating");
        }
        if (allAtLeastSolid && scorecard.recommendation() == HiringRecommendation.NO_HIRE) {
            findings.add("NO_HIRE is inconsistent with all dimensions at SOLID or better; recalibrate");
        }
        return List.copyOf(findings);
    }

    public boolean consistent(InterviewScorecard scorecard) {
        return findings(scorecard).isEmpty();
    }
}
