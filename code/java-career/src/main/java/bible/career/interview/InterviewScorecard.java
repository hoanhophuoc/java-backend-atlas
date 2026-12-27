package bible.career.interview;

import java.util.Map;

public record InterviewScorecard(
        String interviewer,
        String prompt,
        Map<Dimension, Rating> ratings,
        Map<Dimension, String> evidence,
        HiringRecommendation recommendation,
        String summary) {

    public InterviewScorecard {
        if (interviewer == null || interviewer.isBlank()) {
            throw new IllegalArgumentException("interviewer is required");
        }
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("prompt is required");
        }
        ratings = ratings == null ? Map.of() : Map.copyOf(ratings);
        evidence = evidence == null ? Map.of() : Map.copyOf(evidence);
        if (recommendation == null) {
            throw new IllegalArgumentException("recommendation is required");
        }
        if (summary == null || summary.isBlank()) {
            throw new IllegalArgumentException("summary is required");
        }
    }
}
