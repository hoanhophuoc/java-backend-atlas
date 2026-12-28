package atlas.career.learning;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * A 90-day learning plan stays small: at most three goals, at most eight hours per week,
 * one concrete build artifact and teaching artifact per goal, and a review inside the window.
 */
public final class LearningPlanValidator {

    public List<String> findings(LearningPlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("plan is required");
        }
        List<String> findings = new ArrayList<>();
        if (plan.goals().isEmpty() || plan.goals().size() > 3) {
            findings.add("plan must contain 1-3 goals");
        }
        int totalHours = 0;
        Set<String> skills = new HashSet<>();
        LocalDate end = plan.startDate().plusDays(90);
        for (int i = 0; i < plan.goals().size(); i++) {
            LearningGoal goal = plan.goals().get(i);
            if (goal == null) {
                findings.add("goal[" + i + "] is null");
                continue;
            }
            totalHours += goal.weeklyHours();
            String key = goal.skill().toLowerCase(Locale.ROOT);
            if (!skills.add(key)) {
                findings.add("duplicate goal skill: " + goal.skill());
            }
            if (!goal.reviewDate().isAfter(plan.startDate())
                    || goal.reviewDate().isAfter(end)) {
                findings.add("goal[" + i + "] review date must be after start and within 90 days");
            }
            if (goal.evidenceOfCompletion().length() < 20) {
                findings.add("goal[" + i + "] evidence must be a reviewable artifact");
            }
            if (goal.action().length() < 20) {
                findings.add("goal[" + i + "] action must be specific");
            }
        }
        if (totalHours > 8) {
            findings.add("weekly learning load must be at most 8 hours");
        }
        return List.copyOf(findings);
    }

    public boolean balanced(LearningPlan plan) {
        return findings(plan).isEmpty();
    }
}
