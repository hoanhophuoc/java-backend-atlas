package atlas.career.levels;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks STAR evidence for the details a promotion reviewer or manager needs.
 */
public final class StarEvidenceValidator {

    public List<String> findings(EvidenceItem item) {
        if (item == null) {
            throw new IllegalArgumentException("evidence item is required");
        }
        List<String> findings = new ArrayList<>();
        if (!item.hasNumericMetric()) {
            findings.add("metric must include a number, percentage, duration, or count");
        }
        if (item.action().length() < 40) {
            findings.add("action must describe a concrete personal contribution");
        }
        if (item.result().length() < 20) {
            findings.add("result must describe the outcome, not only the activity");
        }
        if (!item.hasEvidenceLink()) {
            findings.add("evidenceLink must be an https URL or a repository markdown reference");
        }
        return List.copyOf(findings);
    }

    public boolean isValid(EvidenceItem item) {
        return findings(item).isEmpty();
    }
}
