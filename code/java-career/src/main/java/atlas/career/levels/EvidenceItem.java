package atlas.career.levels;

import atlas.career.support.EvidenceLinks;

public record EvidenceItem(
        String title,
        Competency competency,
        String situation,
        String task,
        String action,
        String result,
        String metric,
        Scope scope,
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
        if (scope == null) {
            throw new IllegalArgumentException("scope is required");
        }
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
        return EvidenceLinks.isValid(evidenceLink);
    }
}
