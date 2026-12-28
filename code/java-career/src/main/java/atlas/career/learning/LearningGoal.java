package atlas.career.learning;

import java.time.LocalDate;

public record LearningGoal(
        String skill,
        String gap,
        String action,
        String project,
        String evidenceOfCompletion,
        int weeklyHours,
        LocalDate reviewDate) {

    public LearningGoal {
        requireText(skill, "skill");
        requireText(gap, "gap");
        requireText(action, "action");
        requireText(project, "project");
        requireText(evidenceOfCompletion, "evidenceOfCompletion");
        if (weeklyHours < 1 || weeklyHours > 6) {
            throw new IllegalArgumentException("weeklyHours must be between 1 and 6");
        }
        if (reviewDate == null) {
            throw new IllegalArgumentException("reviewDate is required");
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
