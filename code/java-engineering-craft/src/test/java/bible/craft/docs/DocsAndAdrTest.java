package bible.craft.docs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DocsAndAdrTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 26);

    @Test
    void acceptsRepositoryAdr() throws Exception {
        String adr = Files.readString(Path.of("docs", "adr", "0001-pricing-seams-and-quality-gate.md"));
        assertTrue(new AdrValidator().validate(adr).isEmpty());
    }

    @Test
    void rejectsAdrWithoutAlternativesOrConsequencesOrWithPlaceholder() {
        String invalid = """
                # ADR-0002: Unclear choice
                - Status: maybe
                - Date: 2026-13-40
                ## Context and Problem Statement
                TBD
                ## Considered Options
                1. Only one option
                ## Decision Outcome
                Yes
                ## Consequences
                Good things.
                """;
        List<String> failures = new AdrValidator().validate(invalid);
        assertTrue(failures.stream().anyMatch(f -> f.contains("placeholder")));
        assertTrue(failures.stream().anyMatch(f -> f.contains("status")));
        assertTrue(failures.stream().anyMatch(f -> f.contains("valid calendar date")));
        assertTrue(failures.stream().anyMatch(f -> f.contains("two alternatives")));
        assertTrue(failures.stream().anyMatch(f -> f.contains("negative (Bad)")));
    }

    @Test
    void acceptsFreshRepositoryRunbook() throws Exception {
        String runbook = Files.readString(Path.of("docs", "runbooks", "pricing-quality-gate.md"));
        assertTrue(new RunbookValidator().validate(runbook, TODAY).isEmpty());
    }

    @Test
    void flagsStaleAndFutureRunbooks() throws Exception {
        String runbook = Files.readString(Path.of("docs", "runbooks", "pricing-quality-gate.md"));
        RunbookValidator validator = new RunbookValidator();
        assertTrue(validator.validate(runbook, LocalDate.of(2027, 7, 1)).stream()
                .anyMatch(failure -> failure.contains("stale")));
        assertTrue(validator.validate(runbook, LocalDate.of(2026, 12, 25)).stream()
                .anyMatch(failure -> failure.contains("future")));
    }

    @Test
    void requiresRunnableDiagnosisBlockInRunbook() {
        String runbook = """
                Owner: platform
                Last reviewed: 2026-12-26
                ## Alert
                Gate red.
                ## Diagnosis
                Look at the report.
                ## Mitigation
                Fix it.
                ## Escalation
                Call on-call.
                """;
        assertTrue(new RunbookValidator().validate(runbook, TODAY).stream()
                .anyMatch(failure -> failure.contains("command block")));
    }

    @Test
    void acceptsRepositoryReadmeAndRejectsMissingInstructions() throws Exception {
        String readme = Files.readString(Path.of("README.md"));
        assertTrue(new ReadmeValidator().validate(readme).isEmpty());
        List<String> failures = new ReadmeValidator().validate("# Demo\n\nNo instructions.\n");
        assertTrue(failures.stream().anyMatch(f -> f.contains("## Run")));
        assertTrue(failures.stream().anyMatch(f -> f.contains("## Test")));
    }

    @Test
    void detectsBrokenRelativeLinksAndIgnoresExternalLinks(@TempDir Path tempDir) throws Exception {
        Files.writeString(tempDir.resolve("exists.md"), "# Exists\n");
        Path doc = tempDir.resolve("guide.md");
        Files.writeString(doc, """
                [ok](exists.md#section)
                [web](https://example.com/docs)
                [missing](nope.md)
                [anchor](#local)
                """);
        List<String> broken = new MarkdownLinkChecker().brokenLinks(doc);
        assertEquals(List.of("nope.md"), broken);
    }

    @Test
    void parsesSectionsAndPlaceholders() {
        MarkdownDocument document = MarkdownDocument.parse("## Run\n```bash\n./gradlew test\n```\n## Test\nTBD\n");
        assertTrue(document.hasSection("Run"));
        assertTrue(document.containsPlaceholder());
        assertFalse(document.hasSection("Architecture"));
    }
}
