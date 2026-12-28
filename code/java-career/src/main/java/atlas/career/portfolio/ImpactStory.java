package atlas.career.portfolio;

public record ImpactStory(
        String title,
        String situation,
        String task,
        String action,
        String result,
        String metric,
        String evidenceLink,
        Audience audience) {

    public ImpactStory {
        requireText(title, "title");
        requireText(situation, "situation");
        requireText(task, "task");
        requireText(action, "action");
        requireText(result, "result");
        requireText(metric, "metric");
        requireText(evidenceLink, "evidenceLink");
        if (audience == null) {
            throw new IllegalArgumentException("audience is required");
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }

    public boolean hasNumericMetric() {
        return metric.matches(".*\\d.*");
    }
}
