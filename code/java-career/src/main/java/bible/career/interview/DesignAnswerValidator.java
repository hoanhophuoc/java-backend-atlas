package bible.career.interview;

import java.util.ArrayList;
import java.util.List;

/**
 * A design-interview completeness check. It prompts better coverage, not a single "right" architecture.
 */
public final class DesignAnswerValidator {

    public List<String> missingSections(DesignAnswer answer) {
        if (answer == null) {
            throw new IllegalArgumentException("answer is required");
        }
        List<String> missing = new ArrayList<>();
        if (answer.functionalRequirements().isEmpty()) {
            missing.add("functional requirements");
        }
        if (answer.nonFunctionalRequirements().isEmpty()) {
            missing.add("non-functional requirements or SLOs");
        }
        if (answer.assumptions().isEmpty()) {
            missing.add("assumptions and out-of-scope");
        }
        if (answer.estimates().isEmpty()) {
            missing.add("capacity estimates");
        }
        if (answer.apiAndDataModel().isEmpty()) {
            missing.add("API and data model");
        }
        if (answer.diagram().isEmpty()) {
            missing.add("component diagram");
        }
        if (answer.deepDive().isEmpty()) {
            missing.add("deep dive");
        }
        if (answer.failuresAndConsistency().isEmpty()) {
            missing.add("failures and consistency");
        }
        if (answer.security().isEmpty()) {
            missing.add("security");
        }
        if (answer.tradeOffs().size() < 2) {
            missing.add("at least two explicit trade-offs");
        }
        if (answer.evolution().isEmpty()) {
            missing.add("evolution and next steps");
        }
        return List.copyOf(missing);
    }

    public boolean isComplete(DesignAnswer answer) {
        return missingSections(answer).isEmpty();
    }
}
