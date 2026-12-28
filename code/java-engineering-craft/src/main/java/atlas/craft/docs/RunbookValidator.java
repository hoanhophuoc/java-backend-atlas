package atlas.craft.docs;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Validates operational runbooks and flags stale review dates. */
public final class RunbookValidator {

    public static final int MAX_FRESHNESS_DAYS = 180;

    public List<String> validate(String markdown, LocalDate today) {
        List<String> failures = new ArrayList<>();
        MarkdownDocument doc = MarkdownDocument.parse(markdown);
        if (doc.containsPlaceholder()) {
            failures.add("runbook still contains a placeholder (TBD/TODO/template token)");
        }
        for (String heading : List.of("Alert", "Diagnosis", "Mitigation", "Escalation")) {
            if (!doc.hasSection(heading) || doc.section(heading).isBlank()) {
                failures.add("missing or empty section: ## " + heading);
            }
        }
        String lower = doc.raw().toLowerCase(Locale.ROOT);
        if (!lower.matches("(?s).*\\bowner:\\s*\\S+.*")) {
            failures.add("runbook needs an owner line");
        }
        if (!lower.matches("(?s).*\\blast[- ]reviewed:\\s*\\d{4}-\\d{2}-\\d{2}\\b.*")) {
            failures.add("runbook needs a last-reviewed ISO date");
        } else {
            String date = lower.replaceAll("(?s).*?\\blast[- ]reviewed:\\s*(\\d{4}-\\d{2}-\\d{2})\\b.*", "$1");
            try {
                LocalDate reviewed = LocalDate.parse(date);
                if (reviewed.isAfter(today)) {
                    failures.add("last-reviewed date is in the future: " + reviewed);
                } else if (reviewed.plusDays(MAX_FRESHNESS_DAYS).isBefore(today)) {
                    failures.add("runbook is stale: last reviewed " + reviewed + " (> "
                            + MAX_FRESHNESS_DAYS + " days ago)");
                }
            } catch (DateTimeParseException exception) {
                failures.add("last-reviewed date is not a valid date: " + date);
            }
        }
        if (!doc.section("Diagnosis").contains("```")) {
            failures.add("Diagnosis should include a reproducible command block");
        }
        return List.copyOf(failures);
    }
}
