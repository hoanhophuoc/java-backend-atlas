package bible.career.portfolio;

import java.util.ArrayList;
import java.util.List;

public final class DemoValidator {

    public List<String> findings(DemoOutline outline) {
        if (outline == null) {
            throw new IllegalArgumentException("outline is required");
        }
        List<String> findings = new ArrayList<>();
        if (outline.durationMinutes() < 5 || outline.durationMinutes() > 10) {
            findings.add("demo must be timeboxed to 5-10 minutes");
        }
        if (outline.problem().length() < 30) {
            findings.add("problem statement must be concrete");
        }
        if (outline.steps().size() < 3) {
            findings.add("include at least three demo steps");
        }
        if (outline.proofPoints().size() < 2) {
            findings.add("include at least two proof points");
        }
        if (outline.fallbackPlan().length() < 20) {
            findings.add("fallback plan must be specific");
        }
        if (outline.qaTopics().size() < 2) {
            findings.add("prepare at least two Q&A topics");
        }
        return List.copyOf(findings);
    }

    public boolean presentable(DemoOutline outline) {
        return findings(outline).isEmpty();
    }
}
