package bible.career.levels;

public record EvidenceItem(
        String title,
        Competency competency,
        String situation,
        String task,
        String action,
        String result,
        String metric,
        String scope,
        String evidenceLink) {

    public EvidenceItem {
        requireText(title, "title");
        if (competency == null) {
            throw new IllegalArgumentException("competency is required");
        }
        requireText(situation, "situation");
        requireText(task, "task");
        requireText(action, "action");
        requireText(result, "result");
        requireText(metric, "metric");
        requireText(scope, "scope");
        requireText(evidenceLink, "evidenceLink");
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }

    public boolean hasNumericMetric() {
        return metric.matches(".*\\d.*");
    }

    public boolean hasEvidenceLink() {
        return evidenceLink.startsWith("https://")
                || evidenceLink.endsWith(".md")
                || evidenceLink.contains(".md#");
    }
}
