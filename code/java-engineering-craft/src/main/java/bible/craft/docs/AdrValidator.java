package bible.craft.docs;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Validates MADR/Nygard-style decision records: context, options, decision, consequences, status, date. */
public final class AdrValidator {

    public List<String> validate(String markdown) {
        List<String> failures = new ArrayList<>();
        MarkdownDocument doc = MarkdownDocument.parse(markdown);
        if (doc.containsPlaceholder()) {
            failures.add("ADR still contains a placeholder (TBD/TODO/template token)");
        }
        String lower = doc.raw().toLowerCase(Locale.ROOT);
        if (!lower.matches("(?s).*\\bstatus:\\s*(proposed|accepted|rejected|superseded|deprecated)\\b.*")) {
            failures.add("ADR needs a status line with proposed/accepted/rejected/superseded/deprecated");
        }
        if (!lower.matches("(?s).*\\bdate:\\s*\\d{4}-\\d{2}-\\d{2}\\b.*")) {
            failures.add("ADR needs an ISO date line");
        } else {
            String date = lower.replaceAll("(?s).*?\\bdate:\\s*(\\d{4}-\\d{2}-\\d{2})\\b.*", "$1");
            try {
                LocalDate.parse(date);
            } catch (DateTimeParseException exception) {
                failures.add("ADR date is not a valid calendar date: " + date);
            }
        }
        requireSection(doc, failures, "Context and Problem Statement");
        requireSection(doc, failures, "Considered Options");
        requireSection(doc, failures, "Decision Outcome");
        requireSection(doc, failures, "Consequences");

        String options = doc.section("Considered Options");
        long optionLines = options.lines().filter(line -> line.trim().matches("(?:[-*]|\\d+\\.)\\s+.+")).count();
        if (optionLines < 2) {
            failures.add("Considered Options must list at least two alternatives");
        }
        String consequences = doc.section("Consequences").toLowerCase(Locale.ROOT);
        if (!consequences.contains("good") || !consequences.contains("bad")) {
            failures.add("Consequences must record both positive (Good) and negative (Bad) impacts");
        }
        if (doc.section("Decision Outcome").isBlank()) {
            failures.add("Decision Outcome must state the chosen option and why");
        }
        return List.copyOf(failures);
    }

    private static void requireSection(MarkdownDocument doc, List<String> failures, String heading) {
        if (!doc.hasSection(heading)) {
            failures.add("missing section: ## " + heading);
        } else if (doc.section(heading).isBlank()) {
            failures.add("empty section: ## " + heading);
        }
    }
}
