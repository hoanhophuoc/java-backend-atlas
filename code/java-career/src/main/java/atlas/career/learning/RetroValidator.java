package atlas.career.learning;

import java.util.ArrayList;
import java.util.List;

public final class RetroValidator {

    public List<String> findings(WeeklyRetro retro) {
        if (retro == null) {
            throw new IllegalArgumentException("retro is required");
        }
        List<String> findings = new ArrayList<>();
        if (retro.whatLearned().length() < 20) {
            findings.add("learning note must capture a concrete insight");
        }
        if (retro.whatBuilt().length() < 15) {
            findings.add("built note must point to a concrete output");
        }
        if (retro.nextExperiment().length() < 20) {
            findings.add("nextExperiment must be a small testable action");
        }
        if (!(retro.evidenceLink().startsWith("https://") || retro.evidenceLink().contains(".md"))) {
            findings.add("evidenceLink must be an https URL or markdown path");
        }
        return List.copyOf(findings);
    }

    public boolean actionable(WeeklyRetro retro) {
        return findings(retro).isEmpty();
    }
}
