package bible.observability.slo;

import java.util.ArrayList;
import java.util.List;

public final class RunbookValidator {

    private static final List<String> RUNBOOK_SECTIONS = List.of(
            "## Trigger", "## Impact", "## Diagnosis", "## Mitigation", "## Escalation", "## Verification");
    private static final List<String> POSTMORTEM_SECTIONS = List.of(
            "## Summary", "## Impact", "## Timeline", "## Root Cause", "## What Went Well",
            "## What Went Poorly", "## Action Items");

    private RunbookValidator() {
    }

    public static List<String> validateRunbook(String markdown) {
        return missingSections(markdown, RUNBOOK_SECTIONS);
    }

    public static List<String> validatePostmortem(String markdown) {
        return missingSections(markdown, POSTMORTEM_SECTIONS);
    }

    static List<String> missingSections(String markdown, List<String> requiredSections) {
        String content = markdown == null ? "" : markdown.toLowerCase();
        List<String> missing = new ArrayList<>();
        for (String section : requiredSections) {
            if (!content.contains(section.toLowerCase())) {
                missing.add(section);
            }
        }
        return List.copyOf(missing);
    }
}
