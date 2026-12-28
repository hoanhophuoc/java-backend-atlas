package atlas.testing.strategy;

import static org.assertj.core.api.Assertions.assertThat;

import atlas.testing.book.Book;
import atlas.testing.book.BookInputRules;
import atlas.testing.book.IsbnValidator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class TestingStrategyTest {

    private static final Path PROJECT = Path.of("").toAbsolutePath();
    private static final Path STRATEGY = PROJECT.resolve("testing/test-strategy.md");

    @Test
    void strategyDocumentDefinesLevelsBudgetsAndCiStages() throws IOException {
        String document = Files.readString(STRATEGY);

        assertThat(document)
                .contains("| Unit |", "| Slice |", "| Integration |", "| Contract |",
                        "| E2E smoke |", "| Performance |", "| CI stage |")
                .contains("pull request", "pre-merge", "post-deploy", "nightly");
    }

    @Test
    void riskMatrixRowsHaveOwnerVerificationAndTestClassExists() throws IOException {
        List<String> riskRows = Files.readAllLines(STRATEGY).stream()
                .filter(line -> line.startsWith("| R-"))
                .toList();

        assertThat(riskRows).hasSizeGreaterThanOrEqualTo(5);
        for (String row : riskRows) {
            String trimmed = row.trim();
            if (trimmed.startsWith("|")) {
                trimmed = trimmed.substring(1);
            }
            if (trimmed.endsWith("|")) {
                trimmed = trimmed.substring(0, trimmed.length() - 1);
            }
            List<String> cells = List.of(trimmed.split("\\|")).stream().map(String::trim).toList();
            assertThat(cells).hasSizeGreaterThanOrEqualTo(6);
            assertThat(cells).allMatch(cell -> !cell.isBlank());
            Matcher matcher = Pattern.compile("`([A-Za-z0-9]+Test)`").matcher(row);
            assertThat(matcher.find()).as("test class reference in %s", row).isTrue();
            String testClass = matcher.group(1);
            try (var files = Files.walk(PROJECT.resolve("src/test/java"))) {
                assertThat(files.map(Path::getFileName).map(Path::toString))
                        .as("test class %s exists", testClass)
                        .contains(testClass + ".java");
            }
        }
    }

    @Test
    void fixedClockAndNormalizationMakeDataDeterministic() {
        Clock fixed = Clock.fixed(Instant.parse("2026-12-23T10:15:30Z"), ZoneOffset.UTC);
        Book first = new Book(
                BookInputRules.normalizeTitle("  Effective Java  "),
                BookInputRules.normalizeAuthor("  Joshua Bloch "),
                "9780134685991", 416, fixed.instant());
        Book second = new Book(
                BookInputRules.normalizeTitle(" Effective Java "),
                BookInputRules.normalizeAuthor(" Joshua Bloch "),
                "9780134685991", 416, fixed.instant());

        assertThat(first.getTitle()).isEqualTo("Effective Java");
        assertThat(first.getAuthor()).isEqualTo("Joshua Bloch");
        assertThat(first.getCreatedAt()).isEqualTo(second.getCreatedAt())
                .isEqualTo(Instant.parse("2026-12-23T10:15:30Z"));
    }

    @Test
    void domainRulesCoverIsbnAndPageBoundaries() {
        assertThat(IsbnValidator.isValid("9780134685991")).isTrue();
        assertThat(IsbnValidator.isValid("9780132350884")).isTrue();
        assertThat(IsbnValidator.isValid("9780134685990")).isFalse();
        assertThat(IsbnValidator.isValid(null)).isFalse();
        assertThat(BookInputRules.isValidPages(1)).isTrue();
        assertThat(BookInputRules.isValidPages(5000)).isTrue();
        assertThat(BookInputRules.isValidPages(0)).isFalse();
        assertThat(BookInputRules.isValidPages(5001)).isFalse();
    }

    @Test
    void flakyRunbookNamesRootCausesAndQuarantineRules() throws IOException {
        String document = Files.readString(STRATEGY);

        assertThat(document)
                .contains("Flaky test runbook", "shared state", "clock", "container wait",
                        "Quarantine only with an owner and expiry date");
    }
}
