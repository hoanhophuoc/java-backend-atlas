package atlas.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

class ThreatModelTest {

    private static final Path MODEL = Path.of("threat-model/book-api-threat-model.md");

    @Test
    void modelHasScopeTrustBoundaryAndStrideCategories() throws Exception {
        String text = Files.readString(MODEL);
        assertThat(text).contains("TRUST BOUNDARY");
        assertThat(text).contains("Assets:");
        assertThat(text).contains("Actors:");
        assertThat(text).contains("Assumptions:");
        List<String> categories = List.of("Spoofing", "Tampering", "Repudiation",
                "Information disclosure", "Denial of service", "Elevation of privilege");
        for (String category : categories) {
            assertThat(text.toLowerCase(Locale.ROOT)).contains(category.toLowerCase(Locale.ROOT));
        }
    }

    @Test
    void everyRiskRowHasOwnerMitigationAndVerification() throws Exception {
        List<String> riskRows = Files.readAllLines(MODEL).stream()
                .filter(line -> line.startsWith("| R-"))
                .toList();
        assertThat(riskRows).hasSizeGreaterThanOrEqualTo(6);
        for (String row : riskRows) {
            String[] columns = row.split("\\|");
            assertThat(columns).hasSizeGreaterThanOrEqualTo(10);
            for (int i = 2; i <= 9; i++) {
                assertThat(columns[i].trim()).isNotBlank();
            }
        }
    }

    @Test
    void riskRegisterLinksToExistingVerificationTests() throws Exception {
        String text = Files.readString(MODEL);
        Matcher matcher = Pattern.compile("`([A-Za-z]+Test)`").matcher(text);
        List<String> classes = new ArrayList<>();
        while (matcher.find()) {
            classes.add(matcher.group(1));
        }
        assertThat(classes).isNotEmpty();
        for (String className : classes) {
            assertThat(Class.forName("atlas.security." + className)).isNotNull();
        }
    }
}
