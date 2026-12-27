package bible.career.portfolio;

import java.util.ArrayList;
import java.util.List;

public final class CommunicationValidator {

    public List<String> findings(StatusUpdate update) {
        if (update == null) {
            throw new IllegalArgumentException("update is required");
        }
        List<String> findings = new ArrayList<>();
        if (update.summary().length() > 280) {
            findings.add("summary must be at most 280 characters");
        }
        if (update.facts().isEmpty()) {
            findings.add("include at least one verifiable fact");
        }
        if (update.nextSteps().isEmpty()) {
            findings.add("include at least one next step");
        }
        if (update.audience() == Audience.ENGINEER && update.facts().size() < 2) {
            findings.add("engineer updates need at least two concrete facts");
        }
        if ((update.audience() == Audience.MANAGER || update.audience() == Audience.PRODUCT)
                && update.impact().isBlank()) {
            findings.add("manager/product updates need an impact statement");
        }
        if ((update.audience() == Audience.MANAGER || update.audience() == Audience.PRODUCT)
                && update.ask().isBlank()) {
            findings.add("manager/product updates need a clear ask or decision");
        }
        if (update.audience() == Audience.CUSTOMER && !update.facts().isEmpty()
                && update.facts().stream().anyMatch(fact -> fact.contains("internal"))) {
            findings.add("customer update contains an internal-only detail");
        }
        return List.copyOf(findings);
    }

    public boolean audienceReady(StatusUpdate update) {
        return findings(update).isEmpty();
    }
}
