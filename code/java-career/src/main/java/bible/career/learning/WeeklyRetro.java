package bible.career.learning;

public record WeeklyRetro(
        String whatLearned,
        String whatBuilt,
        String whatBlocked,
        String nextExperiment,
        String evidenceLink) {

    public WeeklyRetro {
        requireText(whatLearned, "whatLearned");
        requireText(whatBuilt, "whatBuilt");
        requireText(whatBlocked, "whatBlocked");
        requireText(nextExperiment, "nextExperiment");
        requireText(evidenceLink, "evidenceLink");
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
