package bible.craft.docs;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Validates the minimum README contract: purpose, run, test, architecture, decisions. */
public final class ReadmeValidator {

    public List<String> validate(String markdown) {
        List<String> failures = new ArrayList<>();
        MarkdownDocument doc = MarkdownDocument.parse(markdown);
        if (doc.containsPlaceholder()) {
            failures.add("README still contains a placeholder");
        }
        for (String heading : List.of("Run", "Test", "Architecture", "Decisions")) {
            if (!doc.hasSection(heading) || doc.section(heading).isBlank()) {
                failures.add("missing or empty section: ## " + heading);
            }
        }
        String run = doc.section("Run");
        if (!run.contains("```") || !run.toLowerCase(Locale.ROOT).contains("./gradlew")) {
            failures.add("Run section must include a runnable ./gradlew command block");
        }
        String tests = doc.section("Test");
        if (!tests.toLowerCase(Locale.ROOT).contains("./gradlew") || !tests.toLowerCase(Locale.ROOT).contains("test")) {
            failures.add("Test section must include a reproducible ./gradlew test command");
        }
        if (!doc.raw().toLowerCase(Locale.ROOT).matches("(?s).*\\bowner:\\s*\\S+.*")) {
            failures.add("README needs an owner line");
        }
        return List.copyOf(failures);
    }
}
