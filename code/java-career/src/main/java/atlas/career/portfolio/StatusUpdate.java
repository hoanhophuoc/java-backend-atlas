package atlas.career.portfolio;

import java.util.List;

public record StatusUpdate(
        Audience audience,
        String subject,
        String summary,
        List<String> facts,
        String impact,
        String ask,
        List<String> nextSteps) {

    public StatusUpdate {
        if (audience == null) {
            throw new IllegalArgumentException("audience is required");
        }
        requireText(subject, "subject");
        requireText(summary, "summary");
        facts = facts == null ? List.of() : List.copyOf(facts);
        impact = impact == null ? "" : impact;
        ask = ask == null ? "" : ask;
        nextSteps = nextSteps == null ? List.of() : List.copyOf(nextSteps);
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
