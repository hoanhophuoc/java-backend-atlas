package bible.career.learning;

import java.util.List;
import java.util.Locale;
import java.util.Set;

public record ReviewRhythm(int weeklyMinutes, String reviewDay, List<String> retroQuestions) {

    private static final Set<String> DAYS = Set.of(
            "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday");

    public ReviewRhythm {
        if (weeklyMinutes < 15 || weeklyMinutes > 120) {
            throw new IllegalArgumentException("weeklyMinutes must be between 15 and 120");
        }
        if (reviewDay == null || !DAYS.contains(reviewDay.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("reviewDay must be a weekday or weekend name");
        }
        retroQuestions = retroQuestions == null ? List.of() : List.copyOf(retroQuestions);
    }

    public List<String> findings() {
        java.util.List<String> findings = new java.util.ArrayList<>();
        if (retroQuestions.size() < 3 || retroQuestions.size() > 6) {
            findings.add("retro must ask 3-6 questions");
        }
        if (retroQuestions.stream().anyMatch(question -> question == null || question.isBlank())) {
            findings.add("retro questions must be non-blank");
        }
        return List.copyOf(findings);
    }
}
