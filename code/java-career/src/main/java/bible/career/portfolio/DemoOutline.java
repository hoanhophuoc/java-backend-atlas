package bible.career.portfolio;

import java.util.List;

public record DemoOutline(
        String title,
        Audience audience,
        int durationMinutes,
        String problem,
        List<String> steps,
        List<String> proofPoints,
        String fallbackPlan,
        List<String> qaTopics) {

    public DemoOutline {
        requireText(title, "title");
        if (audience == null) {
            throw new IllegalArgumentException("audience is required");
        }
        requireText(problem, "problem");
        requireText(fallbackPlan, "fallbackPlan");
        steps = steps == null ? List.of() : List.copyOf(steps);
        proofPoints = proofPoints == null ? List.of() : List.copyOf(proofPoints);
        qaTopics = qaTopics == null ? List.of() : List.copyOf(qaTopics);
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
