package bible.career.portfolio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PortfolioAndCommunicationTest {

    private static final String VALID_README = """
            # Career Lab

            ## What it does
            Models career evidence rules.

            ## Why it matters
            Reviewers need runnable proof.

            ## How to run
            ./gradlew --no-daemon clean test build

            ## How to test
            ./gradlew --no-daemon test

            ## Trade-offs
            Offline policy model instead of a hosted service.

            ## Evidence
            See the test suite.
            """;

    private static PortfolioProject validProject() {
        return new PortfolioProject(
                "java-career",
                "https://github.com/example/java-career",
                "Deterministic career evidence lab built with Java 27 and Spring Boot 4.2.1.",
                VALID_README,
                "./gradlew --no-daemon clean test build",
                "./gradlew --no-daemon test");
    }

    private static CaseStudy validCaseStudy() {
        return new CaseStudy(
                "Career evidence lab",
                "Career advice is prose and hard to apply, so engineers lack a feedback loop for "
                        + "promotion evidence, design practice, and portfolio proof.",
                List.of("Offline build", "No company data"),
                List.of("Prose only", "Hosted web app", "Policy components plus artifacts"),
                "Policy components plus artifacts",
                "Four packages and Markdown artifacts checked by tests.",
                List.of("CareerArtifactsTest.java"),
                "47 tests pass with 0 failures.",
                "Executable artifacts make review conversations concrete and testable.",
                List.of("Add a salary comparison worksheet"));

    }

    @Test
    void validPortfolioProjectIsPublishReady() {
        PortfolioValidator validator = new PortfolioValidator();
        assertEquals(List.of(), validator.findings(validProject()));
        assertTrue(validator.publishReady(validProject()));
    }

    @Test
    void missingReadmeSectionsAreFlagged() {
        PortfolioProject project = new PortfolioProject(
                "java-career",
                "https://github.com/example/java-career",
                "Deterministic career evidence lab built with Java 27 and Spring Boot 4.2.1.",
                "# Career Lab\n## What it does\nModels rules.",
                "./gradlew --no-daemon clean test build",
                "./gradlew --no-daemon test");
        List<String> findings = new PortfolioValidator().findings(project);
        assertTrue(findings.stream().anyMatch(f -> f.contains("README missing section: ## How to run")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("## Evidence")));
        assertFalse(new PortfolioValidator().publishReady(project));
    }

    @Test
    void secretPatternsInReadmeAreFlagged() {
        for (String sample : List.of(
                "Use AKIAABCDEFGHIJKLMNOP for the demo.",
                "GitHub token ghp_ABCDEFGHIJKLMNOPQRST1234.",
                "-----BEGIN RSA PRIVATE KEY-----",
                "password: hunter2",
                "{\"api_key\": \"abc123\"}")) {
            String readme = VALID_README + "\n" + sample + "\n";
            PortfolioProject project = new PortfolioProject(
                    "java-career",
                    "https://github.com/example/java-career",
                    "Deterministic career evidence lab built with Java 27 and Spring Boot 4.2.1.",
                    readme,
                    "./gradlew --no-daemon clean test build",
                    "./gradlew --no-daemon test");
            List<String> findings = new PortfolioValidator().findings(project);
            assertTrue(findings.stream().anyMatch(f -> f.contains("possible secret")),
                    "expected secret finding for: " + sample);
        }
    }

    @Test
    void placeholderAndWeakSummaryAreFlagged() {
        PortfolioProject project = new PortfolioProject(
                "java-career",
                "https://github.com/example/java-career",
                "Too short",
                VALID_README + "\nTODO: add benchmarks\n",
                "./gradlew --no-daemon clean test build",
                "./gradlew --no-daemon test");
        List<String> findings = new PortfolioValidator().findings(project);
        assertTrue(findings.stream().anyMatch(f -> f.contains("summary must be 20-280")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("placeholder: TODO")));
    }

    @Test
    void portfolioRepositoryUrlRequiresHttps() {
        assertThrows(IllegalArgumentException.class, () -> new PortfolioProject(
                "java-career",
                "http://github.com/example/java-career",
                "Deterministic career evidence lab built with Java 27 and Spring Boot 4.2.1.",
                VALID_README,
                "./gradlew --no-daemon clean test build",
                "./gradlew --no-daemon test"));
    }

    @Test
    void caseStudyValidatorChecksConstraintsOptionsEvidenceAndMetric() {
        CaseStudyValidator validator = new CaseStudyValidator();
        assertTrue(validator.complete(validCaseStudy()));

        CaseStudy weak = new CaseStudy(
                "Career evidence lab",
                "Too short",
                List.of("Offline build"),
                List.of("Prose only"),
                "Policy components",
                "Four packages",
                List.of(),
                "faster reviews",
                "Learned a lot.",
                List.of());
        List<String> findings = validator.findings(weak);
        assertTrue(findings.stream().anyMatch(f -> f.contains("context must explain")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("at least two constraints")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("at least two options")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("implementation evidence")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("measured outcome")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("next step")));
    }

    @Test
    void impactStoryValidatorChecksMetricActionAndLink() {
        ImpactStory valid = new ImpactStory(
                "Checkout contract",
                "Checkout validation errors changed shape during the Spring Boot upgrade.",
                "Restore a stable API contract before busy season.",
                "Mapped validation paths, added contract tests, and published the migration note.",
                "Reduced checkout support tickets and helped two other services adopt the contract.",
                "38% fewer tickets over 4 weeks",
                "https://example.org/case-study",
                Audience.MANAGER);
        assertTrue(new ImpactStoryValidator().ready(valid));

        ImpactStory weak = new ImpactStory(
                "Checkout contract",
                "Short",
                "Task",
                "did work",
                "faster",
                "improved latency",
                "internal",
                Audience.ENGINEER);
        List<String> findings = new ImpactStoryValidator().findings(weak);
        assertTrue(findings.stream().anyMatch(f -> f.contains("metric must include a number")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("situation must set")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("action must explain")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("evidenceLink")));
    }

    @Test
    void communicationValidatorTailorsUpdatesToManagedAudience() {
        StatusUpdate managerMissing = new StatusUpdate(
                Audience.MANAGER, "Checkout status", "Checkout upgrade is on track.",
                List.of("Validation tests pass"), "", "", List.of("Deploy Friday"));
        List<String> findings = new CommunicationValidator().findings(managerMissing);
        assertEquals(2, findings.size());
        assertTrue(findings.stream().anyMatch(f -> f.contains("impact statement")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("clear ask")));

        StatusUpdate engineerMissing = new StatusUpdate(
                Audience.ENGINEER, "Checkout status", "Checkout upgrade is on track.",
                List.of("Validation tests pass"), "", "", List.of("Deploy Friday"));
        assertTrue(new CommunicationValidator().findings(engineerMissing).stream()
                .anyMatch(f -> f.contains("at least two concrete facts")));

        StatusUpdate validManager = new StatusUpdate(
                Audience.MANAGER, "Checkout status", "Checkout error contract is ready to deploy.",
                List.of("Contract tests pass", "2 clients verified"),
                "38% fewer support tickets expected", "Approve Friday deploy", List.of("Deploy Friday"));
        assertTrue(new CommunicationValidator().audienceReady(validManager));
    }

    @Test
    void demoValidatorChecksDurationStepsProofAndFallback() {
        DemoOutline valid = new DemoOutline(
                "Career lab in 10 minutes",
                Audience.MANAGER,
                10,
                "Career advice is prose and hard to verify in a review.",
                List.of("Show README", "Walk a policy", "Run tests"),
                List.of("47 tests pass", "Validator catches bad README"),
                "Open the committed test report if Gradle cannot run.",
                List.of("Why not a web app?", "How do secrets leak?"));
        assertTrue(new DemoValidator().presentable(valid));

        DemoOutline weak = new DemoOutline(
                "Long demo",
                Audience.ENGINEER,
                15,
                "Short",
                List.of("One step"),
                List.of("One proof"),
                "Try again",
                List.of("Only one"));
        List<String> findings = new DemoValidator().findings(weak);
        assertTrue(findings.stream().anyMatch(f -> f.contains("5-10 minutes")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("problem statement")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("three demo steps")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("two proof points")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("fallback plan")));
        assertTrue(findings.stream().anyMatch(f -> f.contains("Q&A topics")));
    }

    @Test
    void customerUpdateRejectsInternalDetail() {
        StatusUpdate customer = new StatusUpdate(
                Audience.CUSTOMER,
                "Service update",
                "The catalog API is available with a minor latency bump.",
                List.of("internal rollout ticket 42"),
                "No data loss", "", List.of("Post an update at 18:00"));
        List<String> findings = new CommunicationValidator().findings(customer);
        assertTrue(findings.stream().anyMatch(f -> f.contains("internal-only")));

        StatusUpdate safe = new StatusUpdate(
                Audience.CUSTOMER,
                "Service update",
                "The catalog API is available with a minor latency bump.",
                List.of("Requests may take 200 ms longer for 15 minutes"),
                "No data loss", "", List.of("Post an update at 18:00"));
        assertTrue(new CommunicationValidator().audienceReady(safe));
    }
}
