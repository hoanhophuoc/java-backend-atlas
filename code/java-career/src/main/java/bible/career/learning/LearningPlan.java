package bible.career.learning;

import java.time.LocalDate;
import java.util.List;

public record LearningPlan(String title, LocalDate startDate, List<LearningGoal> goals) {

    public LearningPlan {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("startDate is required");
        }
        goals = goals == null ? List.of() : List.copyOf(goals);
    }
}
