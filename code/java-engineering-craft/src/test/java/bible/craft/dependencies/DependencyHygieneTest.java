package bible.craft.dependencies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class DependencyHygieneTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 26);

    @Test
    void acceptsPinnedAllowedDependency() {
        List<String> failures = new DependencyPolicy().validate(List.of(
                new DependencyPolicy.DependencyCoordinate(
                        "org.springframework.boot", "spring-boot-starter-webmvc",
                        "4.2.1", "Apache-2.0", "mavenCentral")));
        assertTrue(failures.isEmpty());
    }

    @Test
    void rejectsDynamicVersionsBadLicenseUnapprovedRepoAndConflicts() {
        List<String> failures = new DependencyPolicy().validate(List.of(
                new DependencyPolicy.DependencyCoordinate(
                        "com.example", "demo-a", "1.0-SNAPSHOT", "Apache-2.0", "mavenCentral"),
                new DependencyPolicy.DependencyCoordinate(
                        "com.example", "demo-b", "1.+", "GPL-3.0-only", "mavenCentral"),
                new DependencyPolicy.DependencyCoordinate(
                        "com.example", "demo-c", "2.0.0", "MIT", "unknown-repo"),
                new DependencyPolicy.DependencyCoordinate(
                        "com.example", "demo-d", "1.0.0", "MIT", "mavenCentral"),
                new DependencyPolicy.DependencyCoordinate(
                        "com.example", "demo-d", "1.1.0", "MIT", "mavenCentral")));
        assertTrue(failures.stream().anyMatch(f -> f.contains("demo-a") && f.contains("pinned")));
        assertTrue(failures.stream().anyMatch(f -> f.contains("demo-b") && f.contains("license")));
        assertTrue(failures.stream().anyMatch(f -> f.contains("demo-c") && f.contains("repository")));
        assertTrue(failures.stream().anyMatch(f -> f.contains("demo-d") && f.contains("conflicting versions")));
        assertTrue(new DependencyPolicy().isDynamic("latest"));
        assertTrue(new DependencyPolicy().isDynamic("[1.0,2.0)"));
        assertFalse(new DependencyPolicy().isDynamic("4.2.1"));
    }

    @Test
    void triagesKevAndCriticalReachableWithinSevenDays() {
        CveTriagePolicy policy = new CveTriagePolicy();
        CveTriagePolicy.TriageDecision kev = policy.triage(
                new CveTriagePolicy.CveFinding("EXAMPLE-004", 6.1, 0.71, true, true, "2.0.1"), TODAY);
        assertEquals(CveTriagePolicy.Action.PATCH_EMERGENCY, kev.action());
        assertEquals(TODAY.plusDays(7), kev.dueDate());
        assertTrue(kev.rationale().contains("Known Exploited"));

        CveTriagePolicy.TriageDecision critical = policy.triage(
                new CveTriagePolicy.CveFinding("EXAMPLE-001", 9.8, 0.42, false, true, "2.1.0"), TODAY);
        assertEquals(CveTriagePolicy.Action.PATCH_EMERGENCY, critical.action());
        assertEquals(TODAY.plusDays(7), critical.dueDate());
    }

    @Test
    void triagesNonCriticalAndUnreachableFindingsBySla() {
        CveTriagePolicy policy = new CveTriagePolicy();
        CveTriagePolicy.TriageDecision criticalUnreachable = policy.triage(
                new CveTriagePolicy.CveFinding("A", 9.1, 0.01, false, false, "2.0.0"), TODAY);
        assertEquals(CveTriagePolicy.Action.PATCH_SPRINT, criticalUnreachable.action());
        assertEquals(TODAY.plusDays(30), criticalUnreachable.dueDate());

        CveTriagePolicy.TriageDecision high = policy.triage(
                new CveTriagePolicy.CveFinding("B", 7.5, 0.08, false, true, "4.2.2"), TODAY);
        assertEquals(CveTriagePolicy.Action.PATCH_SPRINT, high.action());
        assertEquals(TODAY.plusDays(30), high.dueDate());

        CveTriagePolicy.TriageDecision medium = policy.triage(
                new CveTriagePolicy.CveFinding("C", 5.3, 0.01, false, true, "7.1.2"), TODAY);
        assertEquals(CveTriagePolicy.Action.PATCH_PLANNED, medium.action());
        assertEquals(TODAY.plusDays(90), medium.dueDate());

        CveTriagePolicy.TriageDecision low = policy.triage(
                new CveTriagePolicy.CveFinding("D", 2.0, 0.0, false, true, "1.0.1"), TODAY);
        assertEquals(TODAY.plusDays(180), low.dueDate());

        CveTriagePolicy.TriageDecision unreachable = policy.triage(
                new CveTriagePolicy.CveFinding("E", 8.8, 0.03, false, false, "3.0.0"), TODAY);
        assertEquals(CveTriagePolicy.Action.MONITOR, unreachable.action());
        assertEquals(TODAY.plusDays(180), unreachable.dueDate());
    }

    @Test
    void rejectsInvalidCveInput() {
        assertThrows(IllegalArgumentException.class, () -> new CveTriagePolicy.CveFinding("", 5, 0.1, false, true, "1"));
        assertThrows(IllegalArgumentException.class, () -> new CveTriagePolicy.CveFinding("A", 11, 0.1, false, true, "1"));
        assertThrows(IllegalArgumentException.class, () -> new CveTriagePolicy.CveFinding("A", 5, 1.1, false, true, "1"));
    }

    @Test
    void generatesCycloneDxBomWithRequiredFields() {
        SbomGenerator generator = new SbomGenerator();
        String json = generator.generate("demo", "0.1.0", List.of(
                new SbomGenerator.SbomComponent(
                        "org.springframework.boot", "spring-boot-starter-webmvc", "4.2.1", "Apache-2.0"),
                new SbomGenerator.SbomComponent(
                        "org.junit.jupiter", "junit-jupiter", "6.1.3", "EPL-2.0")));
        assertTrue(generator.requiredFields(json).isEmpty());
        assertTrue(json.contains("\"specVersion\": \"1.7\""));
        assertTrue(json.contains("pkg:maven/org.springframework.boot/spring-boot-starter-webmvc@4.2.1"));
        assertTrue(generator.generate("demo", "0.1.0", List.of()).contains("\"components\": ["));
    }

    @Test
    void validatesGradleDependencyVerificationMetadata() throws Exception {
        DependencyVerificationPolicy policy = new DependencyVerificationPolicy();
        String example = java.nio.file.Files.readString(
                java.nio.file.Path.of("dependencies", "verification-metadata-example.xml"));
        assertTrue(policy.validate(example).isEmpty());
        assertFalse(policy.validate("<verification-metadata><components/></verification-metadata>").isEmpty());
        assertFalse(policy.validate("").isEmpty());
        assertFalse(policy.validate("<verification-metadata><components><component/></components></verification-metadata>")
                .isEmpty());
    }
}
