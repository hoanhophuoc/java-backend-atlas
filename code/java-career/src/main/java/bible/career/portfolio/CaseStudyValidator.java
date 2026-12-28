package bible.career.portfolio;

import java.util.ArrayList;
import java.util.List;

public final class CaseStudyValidator {

    public List<String> findings(CaseStudy study) {
        if (study == null) {
            throw new IllegalArgumentException("study is required");
        }
        List<String> findings = new ArrayList<>();
        if (study.context().length() < 60) {
            findings.add("context must explain the problem and stakes");
        }
        if (study.constraints().size() < 2) {
            findings.add("include at least two constraints");
        }
        if (study.options().size() < 2) {
            findings.add("compare at least two options");
        }
        if (study.evidence().isEmpty()) {
            findings.add("link at least one piece of implementation evidence");
        }
        if (study.results().chars().noneMatch(Character::isDigit)) {
            findings.add("results must include a measured outcome");
        }
        if (study.lessons().length() < 40) {
            findings.add("lessons must state what changed in your practice");
        }
        if (study.nextSteps().isEmpty()) {
            findings.add("include at least one next step");
        }
        return List.copyOf(findings);
    }

    public boolean complete(CaseStudy study) {
        return findings(study).isEmpty();
    }
}
