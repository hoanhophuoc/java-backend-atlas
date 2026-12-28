package bible.career.portfolio;

import bible.career.support.EvidenceLinks;
import java.util.ArrayList;
import java.util.List;

public final class ImpactStoryValidator {

    public List<String> findings(ImpactStory story) {
        if (story == null) {
            throw new IllegalArgumentException("story is required");
        }
        List<String> findings = new ArrayList<>();
        if (!story.hasNumericMetric()) {
            findings.add("metric must include a number");
        }
        if (story.situation().length() < 30) {
            findings.add("situation must set enough context");
        }
        if (story.action().length() < 50) {
            findings.add("action must explain your specific decisions and contribution");
        }
        if (story.result().length() < 25) {
            findings.add("result must describe the outcome");
        }
        if (!EvidenceLinks.isValid(story.evidenceLink())) {
            findings.add("evidenceLink must be an https URL or repository artifact link");
        }
        return List.copyOf(findings);
    }

    public boolean ready(ImpactStory story) {
        return findings(story).isEmpty();
    }
}
