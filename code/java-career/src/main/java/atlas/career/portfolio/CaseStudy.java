package atlas.career.portfolio;

import java.util.List;

public record CaseStudy(
        String title,
        String context,
        List<String> constraints,
        List<String> options,
        String decision,
        String architecture,
        List<String> evidence,
        String results,
        String lessons,
        List<String> nextSteps) {

    public CaseStudy {
        requireText(title, "title");
        requireText(context, "context");
        requireText(decision, "decision");
        requireText(architecture, "architecture");
        requireText(results, "results");
        requireText(lessons, "lessons");
        constraints = constraints == null ? List.of() : List.copyOf(constraints);
        options = options == null ? List.of() : List.copyOf(options);
        evidence = evidence == null ? List.of() : List.copyOf(evidence);
        nextSteps = nextSteps == null ? List.of() : List.copyOf(nextSteps);
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
