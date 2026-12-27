package bible.craft.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SuppressionAndSonarConfigTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 26);

    @Test
    void acceptsCompleteUnexpiredSuppression() {
        SuppressionPolicy policy = new SuppressionPolicy();
        List<SuppressionPolicy.Suppression> suppressions = List.of(
                new SuppressionPolicy.Suppression("SUP-1", "java:S1186",
                        "Required by the framework proxy; covered by context test.",
                        "platform-engineering", LocalDate.of(2027, 3, 31)));
        assertTrue(policy.validate(suppressions, TODAY).isEmpty());
    }

    @Test
    void rejectsExpiredSuppressionWithoutJustificationOrOwner() {
        SuppressionPolicy policy = new SuppressionPolicy();
        List<String> failures = policy.validate(List.of(
                new SuppressionPolicy.Suppression("SUP-2", "java:S1128", "short",
                        "", LocalDate.of(2026, 12, 26))), TODAY);
        assertEquals(3, failures.size());
    }

    @Test
    void countsCyclomaticComplexityWhileIgnoringCommentsAndLiterals() {
        String source = """
                class Sample {
                    int f(int a, int b) {
                        // if comment && should not count
                        String text = "if for while && || ?";
                        if (a > 0 && b > 0) { return 1; }
                        for (int i = 0; i < a; i++) {
                            if (i == b) { return 2; }
                        }
                        return a > b ? 3 : 4;
                    }
                }
                """;
        assertEquals(6, new SourceComplexityAnalyzer().cyclomaticComplexity(source));
        assertEquals(1, new SourceComplexityAnalyzer().cyclomaticComplexity("class Empty {}"));
    }

    @Test
    void loadsScannerPropertiesAndRequiresCiQualityGateWait() throws Exception {
        SonarProperties properties = SonarProperties.load(Path.of("quality", "sonar-project.properties"));
        assertTrue(properties.validateForCi().isEmpty());
        assertEquals("java-engineering-craft", properties.get("sonar.projectKey"));
        assertEquals("true", properties.get("sonar.qualitygate.wait"));
    }

    @Test
    void reportsMissingScannerRequiredProperties(@TempDir Path tempDir) throws Exception {
        Path config = tempDir.resolve("sonar.properties");
        Files.writeString(config, "sonar.projectKey=demo\nsonar.qualitygate.wait=false\n");
        List<String> failures = SonarProperties.load(config).validateForCi();
        assertTrue(failures.contains("sonar.sources is required"));
        assertTrue(failures.contains("sonar.java.binaries is required"));
        assertTrue(failures.contains("sonar.coverage.jacoco.xmlReportPaths is required"));
        assertTrue(failures.stream().anyMatch(failure -> failure.contains("qualitygate.wait")));
    }
}
