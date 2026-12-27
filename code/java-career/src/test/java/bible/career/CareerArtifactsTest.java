package bible.career;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bible.career.portfolio.PortfolioProject;
import bible.career.portfolio.PortfolioValidator;
import bible.career.support.MarkdownLinkChecker;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CareerArtifactsTest {

    @Test
    void allMarkdownArtifactsHaveNoBrokenRelativeLinks() throws Exception {
        MarkdownLinkChecker checker = new MarkdownLinkChecker();
        try (Stream<Path> files = Files.walk(Path.of("."))) {
            List<Path> markdown = files
                    .filter(path -> path.toString().endsWith(".md"))
                    .filter(path -> !path.toString().startsWith("./build"))
                    .filter(path -> !path.toString().startsWith("./.gradle"))
                    .filter(Files::isRegularFile)
                    .toList();
            assertTrue(markdown.size() >= 19, "expected at least 19 markdown artifacts, found " + markdown.size());
            for (Path path : markdown) {
                List<String> broken = checker.brokenLinks(path);
                assertTrue(broken.isEmpty(), path + " has broken links: " + broken);
            }
        }
    }

    @Test
    void levelArtifactsCoverMatrixBragGrowthAnd1on1() throws Exception {
        String matrix = Files.readString(Path.of("levels", "level-matrix.md"));
        assertTrue(matrix.contains("# Level Matrix"));
        assertTrue(matrix.contains("| Junior | Task-scoped |"));
        assertTrue(matrix.contains("## Competency expectations"));
        assertTrue(matrix.contains("https://handbook.gitlab.com/handbook/engineering/careers/matrix/"));

        String brag = Files.readString(Path.of("levels", "brag-doc.md"));
        assertTrue(brag.contains("# Brag Doc"));
        assertTrue(brag.contains("## Entry 1"));
        assertTrue(brag.contains("**Metric:** 38% fewer checkout support tickets"));
        assertTrue(brag.contains("## Maintenance rules"));

        String growth = Files.readString(Path.of("levels", "growth-plan.md"));
        assertTrue(growth.contains("## Gap analysis"));
        assertTrue(growth.contains("## 90-day plan"));
        assertTrue(growth.contains("## Feedback loop"));

        String promotion = Files.readString(Path.of("levels", "promotion-1on1.md"));
        assertTrue(promotion.contains("## 1. Context"));
        assertTrue(promotion.contains("## 3. Gaps"));
    }

    @Test
    void interviewArtifactsCoverFrameworkEstimationScorecardAndWorkedDesigns() throws Exception {
        String framework = Files.readString(Path.of("interview", "framework.md"));
        assertTrue(framework.contains("# 45-Minute System Design Interview Framework"));
        assertTrue(framework.contains("| 0-5 | Clarify |"));
        assertTrue(framework.contains("## Failure modes to avoid"));
        assertTrue(framework.contains("rework.withgoogle.com"));

        String estimation = Files.readString(Path.of("interview", "estimation-cheatsheet.md"));
        assertTrue(estimation.contains("231.5 QPS"));
        assertTrue(estimation.contains("4.98 TiB"));
        assertTrue(estimation.contains("86,400"));

        String scorecard = Files.readString(Path.of("interview", "scorecard.md"));
        assertTrue(scorecard.contains("| Dimension | Poor (1) | Borderline (2) | Solid (3) | Outstanding (4) |"));
        assertTrue(scorecard.contains("## Scoring rules"));
        assertTrue(scorecard.contains("solid, borderline, and poor answers"));

        String designs = Files.readString(Path.of("interview", "worked-designs.md"));
        assertTrue(designs.contains("## 1. URL shortener"));
        assertTrue(designs.contains("## 2. Notification fan-out"));
        assertTrue(designs.contains("## 3. Order and payment idempotency"));
        assertTrue(designs.contains("Idempotency-Key"));
    }

    @Test
    void portfolioReadmePassesValidatorAndArtifactsCoverRequiredTopics() throws Exception {
        Path readmePath = Path.of("portfolio", "README.md");
        String readme = Files.readString(readmePath);
        PortfolioProject project = new PortfolioProject(
                "java-career",
                "https://github.com/example/java-career",
                "A deterministic career evidence lab built with Java 27 and Spring Boot 4.2.1.",
                readme,
                "./gradlew --no-daemon clean test build",
                "./gradlew --no-daemon test");
        List<String> findings = new PortfolioValidator().findings(project);
        assertEquals(List.of(), findings, findings.toString());

        String caseStudy = Files.readString(Path.of("portfolio", "case-study.md"));
        assertTrue(caseStudy.contains("## Constraints"));
        assertTrue(caseStudy.contains("## Results"));
        assertTrue(caseStudy.contains("47 deterministic tests"));

        String impact = Files.readString(Path.of("portfolio", "impact-stories.md"));
        assertTrue(impact.contains("## Story 1"));
        assertTrue(impact.contains("## Story 2"));
        assertTrue(impact.contains("38% fewer"));

        String demo = Files.readString(Path.of("portfolio", "demo-outline.md"));
        assertTrue(demo.contains("## Fallback plan"));
        assertTrue(demo.contains("## Q&A topics"));

        String checklist = Files.readString(Path.of("portfolio", "communication-checklist.md"));
        assertTrue(checklist.contains("## Audience matrix"));
        assertTrue(checklist.contains("## Incident communication rules"));
    }

    @Test
    void learningArtifactsCoverPlanSourcesRetroAndReleaseWatch() throws Exception {
        String plan = Files.readString(Path.of("learning", "90-day-plan.md"));
        assertTrue(plan.contains("Start: 2027-01-04"));
        assertTrue(plan.contains("Weekly budget: 7 hours"));
        assertTrue(plan.contains("## Goal 1: System design clarity"));
        assertTrue(plan.contains("## Goal 3: Technical writing"));

        String skills = Files.readString(Path.of("learning", "skills-map.md"));
        assertTrue(skills.contains("## Focus for this quarter"));
        assertTrue(skills.contains("PostgreSQL 19"));

        String sources = Files.readString(Path.of("learning", "source-checklist.md"));
        assertTrue(sources.contains("## Evaluation questions"));
        assertTrue(sources.contains("## Decision rules"));
        assertTrue(sources.contains("OpenJDK JDK 27"));

        String retro = Files.readString(Path.of("learning", "weekly-retro.md"));
        assertTrue(retro.contains("## Week of 2026-12-21"));
        assertTrue(retro.contains("## Retro questions"));

        String watch = Files.readString(Path.of("learning", "release-watch.md"));
        assertTrue(watch.contains("## Check routine (20 minutes)"));
        assertTrue(watch.contains("GitHub Advisory Database"));
        assertTrue(Files.exists(Path.of("learning", "release-watch.md")));
    }
}
