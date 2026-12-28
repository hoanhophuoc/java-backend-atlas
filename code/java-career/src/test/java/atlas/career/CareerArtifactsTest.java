package atlas.career;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import atlas.career.interview.Dimension;
import atlas.career.interview.HiringRecommendation;
import atlas.career.interview.InterviewScorecard;
import atlas.career.interview.Rating;
import atlas.career.interview.ScorecardValidator;
import atlas.career.learning.LearningGoal;
import atlas.career.learning.LearningPlan;
import atlas.career.learning.LearningPlanValidator;
import atlas.career.learning.ReleaseWatch;
import atlas.career.learning.ReleaseWatchItem;
import atlas.career.learning.RetroValidator;
import atlas.career.learning.WatchCadence;
import atlas.career.learning.WeeklyRetro;
import atlas.career.levels.BragDoc;
import atlas.career.levels.Competency;
import atlas.career.levels.EvidenceItem;
import atlas.career.levels.Scope;
import atlas.career.levels.StarEvidenceValidator;
import atlas.career.portfolio.Audience;
import atlas.career.portfolio.CaseStudy;
import atlas.career.portfolio.CaseStudyValidator;
import atlas.career.portfolio.DemoOutline;
import atlas.career.portfolio.DemoValidator;
import atlas.career.portfolio.ImpactStory;
import atlas.career.portfolio.ImpactStoryValidator;
import atlas.career.portfolio.PortfolioProject;
import atlas.career.portfolio.PortfolioValidator;
import atlas.career.support.MarkdownLinkChecker;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CareerArtifactsTest {

    private static final List<String> EXPECTED_ARTIFACTS = List.of(
            "README.md",
            "levels/level-matrix.md",
            "levels/brag-doc.md",
            "levels/growth-plan.md",
            "levels/promotion-1on1.md",
            "interview/framework.md",
            "interview/estimation-cheatsheet.md",
            "interview/scorecard.md",
            "interview/worked-designs.md",
            "portfolio/README.md",
            "portfolio/case-study.md",
            "portfolio/impact-stories.md",
            "portfolio/demo-outline.md",
            "portfolio/communication-checklist.md",
            "learning/90-day-plan.md",
            "learning/skills-map.md",
            "learning/source-checklist.md",
            "learning/weekly-retro.md",
            "learning/release-watch.md");

    @Test
    void allMarkdownArtifactsHaveNoBrokenRelativeLinks() throws Exception {
        MarkdownLinkChecker checker = new MarkdownLinkChecker();
        List<Path> expected = EXPECTED_ARTIFACTS.stream().map(Path::of).toList();
        for (Path path : expected) {
            assertTrue(Files.isRegularFile(path), "missing artifact " + path);
            List<String> broken = checker.brokenLinks(path);
            assertTrue(broken.isEmpty(), path + " has broken links: " + broken);
            List<String> hygiene = new PortfolioValidator().hygieneFindings(Files.readString(path));
            assertTrue(hygiene.isEmpty(), path + " has hygiene findings: " + hygiene);
        }

        try (Stream<Path> files = Files.walk(Path.of("."))) {
            List<Path> markdown = files
                    .map(Path::normalize)
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".md"))
                    .filter(path -> !path.startsWith("build"))
                    .filter(path -> !path.startsWith(".gradle"))
                    .sorted()
                    .toList();
            assertEquals(expected.stream().sorted().toList(), markdown);
        }
    }

    @Test
    void levelArtifactsCoverMatrixBragGrowthAnd1on1() throws Exception {
        String matrix = read("levels", "level-matrix.md");
        assertTrue(matrix.contains("# Level Matrix"));
        assertTrue(matrix.contains("| Junior | Task-scoped |"));
        assertTrue(matrix.contains("## Competency expectations"));
        assertTrue(matrix.contains("https://handbook.gitlab.com/handbook/engineering/careers/matrix/"));

        String brag = read("levels", "brag-doc.md");
        assertTrue(brag.contains("# Brag Doc"));
        assertTrue(brag.contains("## Entry 1"));
        assertTrue(brag.contains("**Metric:** 38% fewer checkout support tickets"));
        assertTrue(brag.contains("## Maintenance rules"));

        List<EvidenceItem> items = parseBragEntries(brag);
        assertEquals(3, items.size());
        StarEvidenceValidator starValidator = new StarEvidenceValidator();
        BragDoc bragDoc = new BragDoc();
        for (EvidenceItem item : items) {
            List<String> findings = starValidator.findings(item);
            assertTrue(findings.isEmpty(), item.title() + ": " + findings);
            bragDoc.add(item);
        }
        assertEquals(3, bragDoc.entries().size());
        assertEquals(3, bragDoc.countByCompetency().keySet().size());

        String growth = read("levels", "growth-plan.md");
        assertTrue(growth.contains("## Gap analysis"));
        assertTrue(growth.contains("## 90-day plan"));
        assertTrue(growth.contains("## Feedback loop"));

        String promotion = read("levels", "promotion-1on1.md");
        assertTrue(promotion.contains("## 1. Context"));
        assertTrue(promotion.contains("## 3. Gaps"));
    }

    @Test
    void interviewArtifactsCoverFrameworkEstimationScorecardAndWorkedDesigns() throws Exception {
        String framework = read("interview", "framework.md");
        assertTrue(framework.contains("# 45-Minute System Design Interview Framework"));
        assertTrue(framework.contains("| 0-5 | Clarify |"));
        assertTrue(framework.contains("## Failure modes to avoid"));
        assertTrue(framework.contains("rework.withgoogle.com"));

        String estimation = read("interview", "estimation-cheatsheet.md");
        assertTrue(estimation.contains("231.5 QPS"));
        assertTrue(estimation.contains("4.98 TiB"));
        assertTrue(estimation.contains("86,400"));

        String scorecard = read("interview", "scorecard.md");
        assertTrue(scorecard.contains("| Dimension | Poor (1) | Borderline (2) | Solid (3) | Outstanding (4) |"));
        assertTrue(scorecard.contains("## Scoring rules"));
        assertTrue(scorecard.contains("solid, borderline, and poor answers"));
        InterviewScorecard workedScorecard = parseWorkedScorecard(scorecard);
        List<String> scorecardFindings = new ScorecardValidator().findings(workedScorecard);
        assertTrue(scorecardFindings.isEmpty(), scorecardFindings.toString());

        String designs = read("interview", "worked-designs.md");
        assertTrue(designs.contains("## 1. URL shortener"));
        assertTrue(designs.contains("## 2. Notification fan-out"));
        assertTrue(designs.contains("## 3. Order and payment idempotency"));
        assertTrue(designs.contains("Idempotency-Key"));
        List<String> requiredDesignLabels = List.of(
                "**Requirements.**", "**Estimates", "**API and data model.**", "**Diagram.**",
                "**Deep dive.**", "**Failures and consistency.**", "**Security.**",
                "**Trade-offs.**", "**Evolution.**");
        for (String heading : List.of(
                "## 1. URL shortener", "## 2. Notification fan-out", "## 3. Order and payment idempotency")) {
            String design = section(designs, heading);
            for (String label : requiredDesignLabels) {
                assertTrue(design.contains(label), heading + " missing " + label);
            }
        }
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
        assertTrue(readme.contains(project.runCommand()), "README must document the run command");
        assertTrue(readme.contains(project.testCommand()), "README must document the test command");

        String markdownCount = EXPECTED_ARTIFACTS.size() + " Markdown artifacts";
        String caseStudy = read("portfolio", "case-study.md");
        assertTrue(caseStudy.contains("## Constraints"));
        assertTrue(caseStudy.contains("## Results"));
        assertTrue(caseStudy.contains("44 deterministic tests"));
        assertTrue(caseStudy.contains(markdownCount), "case study must state " + markdownCount);
        CaseStudy parsedCaseStudy = new CaseStudy(
                "Case Study: Turning Career Advice into Tested Artifacts",
                sectionText(caseStudy, "## Context"),
                listItems(section(caseStudy, "## Constraints")),
                listItems(section(caseStudy, "## Options")),
                sectionText(caseStudy, "## Decision"),
                sectionText(caseStudy, "## Architecture"),
                listItems(section(caseStudy, "## Evidence")),
                sectionText(caseStudy, "## Results"),
                sectionText(caseStudy, "## Lessons"),
                listItems(section(caseStudy, "## Next steps")));
        List<String> caseStudyFindings = new CaseStudyValidator().findings(parsedCaseStudy);
        assertTrue(caseStudyFindings.isEmpty(), caseStudyFindings.toString());

        String impact = read("portfolio", "impact-stories.md");
        assertTrue(impact.contains("## Story 1"));
        assertTrue(impact.contains("## Story 2"));
        assertTrue(impact.contains("38% fewer"));
        int impactStories = 0;
        for (String block : impact.split("(?m)^## Story \\d+:")) {
            if (!block.contains("**Situation:**")) {
                continue;
            }
            Audience audience = field(block, "Audience").toLowerCase(Locale.ROOT).contains("manager")
                    ? Audience.MANAGER
                    : Audience.ENGINEER;
            ImpactStory story = new ImpactStory(
                    "Impact story " + (impactStories + 1),
                    field(block, "Situation"),
                    field(block, "Task"),
                    field(block, "Action"),
                    field(block, "Result"),
                    field(block, "Metric"),
                    linkTarget(field(block, "Evidence")),
                    audience);
            List<String> storyFindings = new ImpactStoryValidator().findings(story);
            assertTrue(storyFindings.isEmpty(), storyFindings.toString());
            impactStories++;
        }
        assertEquals(2, impactStories);

        String demo = read("portfolio", "demo-outline.md");
        assertTrue(demo.contains("## Fallback plan"));
        assertTrue(demo.contains("## Q&A topics"));
        assertTrue(demo.contains(markdownCount), "demo outline must state " + markdownCount);
        String demoTitle = demo.lines().findFirst().orElse("").replaceFirst("^# ", "").trim();
        Matcher durationMatcher = Pattern.compile("(\\d+)-Minute").matcher(demoTitle);
        assertTrue(durationMatcher.find(), "demo title must include a minute count");
        String problemItem = listItems(section(demo, "## Story arc")).stream()
                .filter(item -> item.startsWith("**Problem"))
                .findFirst()
                .orElseThrow();
        String problem = problemItem.replaceFirst("^\\*\\*Problem[^*]*\\*\\*\\s*", "");
        DemoOutline outline = new DemoOutline(
                demoTitle,
                Audience.MANAGER,
                Integer.parseInt(durationMatcher.group(1)),
                problem,
                listItems(section(demo, "## Live steps")),
                listItems(section(demo, "## Proof points")),
                sectionText(demo, "## Fallback plan"),
                listItems(section(demo, "## Q&A topics")));
        List<String> demoFindings = new DemoValidator().findings(outline);
        assertTrue(demoFindings.isEmpty(), demoFindings.toString());

        String checklist = read("portfolio", "communication-checklist.md");
        assertTrue(checklist.contains("## Audience matrix"));
        assertTrue(checklist.contains("## Incident communication rules"));
    }

    @Test
    void learningArtifactsCoverPlanSourcesRetroAndReleaseWatch() throws Exception {
        String planText = read("learning", "90-day-plan.md");
        assertTrue(planText.contains("Start: 2027-01-04"));
        assertTrue(planText.contains("Weekly budget: 7 hours"));
        assertTrue(planText.contains("## Goal 1: System design clarity"));
        assertTrue(planText.contains("## Goal 3: Technical writing"));
        LocalDate start = LocalDate.parse(match(planText, "(?m)^Start: (\\d{4}-\\d{2}-\\d{2})$"));
        List<LearningGoal> goals = new ArrayList<>();
        Matcher goalMatcher = Pattern.compile(
                "(?ms)^## Goal \\d+: (.*?) \\((\\d+) hours/week\\)\\R(.*?)(?=^## |\\z)")
                .matcher(planText);
        while (goalMatcher.find()) {
            String block = goalMatcher.group(3);
            String skillAndGap = field(block, "Skill and gap");
            String skill = skillAndGap.split("\\s+[—-]\\s+", 2)[0].trim();
            goals.add(new LearningGoal(
                    skill,
                    skillAndGap,
                    field(block, "Action"),
                    field(block, "Project"),
                    field(block, "Evidence of completion"),
                    Integer.parseInt(goalMatcher.group(2)),
                    LocalDate.parse(field(block, "Review date"))));
        }
        assertEquals(3, goals.size());
        LearningPlan plan = new LearningPlan("90-Day Learning Plan", start, goals);
        List<String> planFindings = new LearningPlanValidator().findings(plan);
        assertTrue(planFindings.isEmpty(), planFindings.toString());

        String skills = read("learning", "skills-map.md");
        assertTrue(skills.contains("## Focus for this quarter"));
        assertTrue(skills.contains("PostgreSQL 19"));

        String sources = read("learning", "source-checklist.md");
        assertTrue(sources.contains("## Evaluation questions"));
        assertTrue(sources.contains("## Decision rules"));
        assertTrue(sources.contains("OpenJDK JDK 27"));

        String retroText = read("learning", "weekly-retro.md");
        assertTrue(retroText.contains("## Week of 2026-12-21"));
        assertTrue(retroText.contains("## Retro questions"));
        WeeklyRetro retro = new WeeklyRetro(
                field(retroText, "What I learned"),
                field(retroText, "What I built"),
                field(retroText, "What blocked me"),
                field(retroText, "Next experiment"),
                linkTarget(field(retroText, "Evidence link")));
        List<String> retroFindings = new RetroValidator().findings(retro);
        assertTrue(retroFindings.isEmpty(), retroFindings.toString());

        String watchText = read("learning", "release-watch.md");
        assertTrue(watchText.contains("## Check routine (20 minutes)"));
        assertTrue(watchText.contains("GitHub Advisory Database"));
        LocalDate lastChecked = LocalDate.parse(
                match(watchText, "(?m)^Last checked for all feeds: (\\d{4}-\\d{2}-\\d{2})\\.?$"));
        ReleaseWatch watch = new ReleaseWatch();
        int feedRows = 0;
        for (String line : watchText.split("\n")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("|") || trimmed.startsWith("| Feed") || trimmed.startsWith("|---")) {
                continue;
            }
            List<String> cells = Stream.of(trimmed.split("\\|"))
                    .map(String::trim)
                    .filter(cell -> !cell.isEmpty())
                    .toList();
            assertEquals(4, cells.size(), "bad release-watch row: " + line);
            watch.add(new ReleaseWatchItem(
                    cells.get(0),
                    cells.get(1).replace("<", "").replace(">", ""),
                    WatchCadence.valueOf(cells.get(2).toUpperCase(Locale.ROOT)),
                    lastChecked));
            feedRows++;
        }
        assertEquals(5, feedRows);
        assertEquals(5, watch.items().size());
        assertTrue(watch.due(lastChecked).isEmpty());
    }

    private static String read(String directory, String file) throws Exception {
        return Files.readString(Path.of(directory, file));
    }

    private static String section(String markdown, String heading) {
        int start = markdown.indexOf(heading);
        assertTrue(start >= 0, "missing section " + heading);
        int end = markdown.indexOf("\n## ", start + heading.length());
        return end < 0 ? markdown.substring(start) : markdown.substring(start, end);
    }

    private static String sectionText(String markdown, String heading) {
        String block = section(markdown, heading);
        int newline = block.indexOf('\n');
        return newline < 0 ? "" : block.substring(newline + 1).trim();
    }

    private static String field(String block, String label) {
        String prefix = "- **" + label + ":**";
        StringBuilder value = new StringBuilder();
        boolean found = false;
        for (String line : block.split("\n")) {
            if (!found) {
                if (line.startsWith(prefix)) {
                    value.append(line.substring(prefix.length()).trim());
                    found = true;
                }
            } else if (line.startsWith("  ") && !line.isBlank()) {
                value.append(' ').append(line.trim());
            } else if (line.isBlank() || line.startsWith("- ") || line.startsWith("#")) {
                break;
            } else {
                value.append(' ').append(line.trim());
            }
        }
        assertTrue(found, "missing field " + label + " in " + block);
        return value.toString().trim();
    }

    private static List<String> listItems(String block) {
        List<String> items = new ArrayList<>();
        StringBuilder current = null;
        for (String line : block.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (line.matches("^(?:- |\\d+\\. ).*")) {
                if (current != null) {
                    items.add(current.toString().trim());
                }
                current = new StringBuilder(trimmed.replaceFirst("^(?:- |\\d+\\. )", ""));
            } else if (current != null) {
                current.append(' ').append(trimmed);
            }
        }
        if (current != null) {
            items.add(current.toString().trim());
        }
        return List.copyOf(items);
    }

    private static String linkTarget(String value) {
        Matcher matcher = Pattern.compile("\\]\\(([^)]+)\\)").matcher(value);
        return matcher.find() ? matcher.group(1).trim() : value.trim();
    }

    private static String match(String input, String pattern) {
        Matcher matcher = Pattern.compile(pattern).matcher(input);
        assertTrue(matcher.find(), "pattern not found: " + pattern);
        return matcher.group(1);
    }

    private static Scope scope(String label) {
        return Scope.valueOf(label.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_'));
    }

    private static List<EvidenceItem> parseBragEntries(String markdown) {
        List<EvidenceItem> items = new ArrayList<>();
        for (String block : markdown.split("(?m)^## Entry \\d+:")) {
            if (!block.contains("**Competency:**")) {
                continue;
            }
            String title = block.lines().findFirst().orElse("Entry").trim();
            items.add(new EvidenceItem(
                    title,
                    Competency.valueOf(field(block, "Competency")),
                    field(block, "Situation"),
                    field(block, "Task"),
                    field(block, "Action"),
                    field(block, "Result"),
                    field(block, "Metric"),
                    scope(field(block, "Scope")),
                    linkTarget(field(block, "Evidence"))));
        }
        return List.copyOf(items);
    }

    private static InterviewScorecard parseWorkedScorecard(String markdown) {
        String worked = section(markdown, "## Worked scorecard summary");
        Map<String, Dimension> dimensions = Map.of(
                "Requirements", Dimension.REQUIREMENTS,
                "Estimation", Dimension.ESTIMATION,
                "Design", Dimension.DESIGN,
                "Depth", Dimension.DEPTH,
                "Reliability", Dimension.RELIABILITY,
                "Communication", Dimension.COMMUNICATION,
                "Trade-offs", Dimension.TRADE_OFFS);
        Map<Dimension, Rating> ratings = new EnumMap<>(Dimension.class);
        Map<Dimension, String> evidence = new EnumMap<>(Dimension.class);
        String recommendationLine = "";
        for (String line : worked.split("\n")) {
            Matcher dimensionMatcher = Pattern.compile("^- ([^:]+): ([A-Za-z]+)\\.\\s*(.*)$").matcher(line);
            if (dimensionMatcher.matches() && dimensions.containsKey(dimensionMatcher.group(1))) {
                Dimension dimension = dimensions.get(dimensionMatcher.group(1));
                ratings.put(dimension, Rating.valueOf(dimensionMatcher.group(2).toUpperCase(Locale.ROOT)));
                evidence.put(dimension, dimensionMatcher.group(3).trim());
            }
            if (line.startsWith("- Recommendation:")) {
                recommendationLine = line;
            }
        }
        assertTrue(recommendationLine.startsWith("- Recommendation: "), "missing recommendation");
        Matcher recommendationMatcher = Pattern.compile("^- Recommendation: ([A-Z_]+)\\..*").matcher(recommendationLine);
        assertTrue(recommendationMatcher.matches(), "bad recommendation: " + recommendationLine);
        String rationale = recommendationLine.contains("Rationale:")
                ? recommendationLine.substring(recommendationLine.indexOf("Rationale:") + "Rationale:".length()).trim()
                : "Worked scorecard";
        return new InterviewScorecard(
                "Worked scorecard",
                "URL shortener with analytics",
                ratings,
                evidence,
                HiringRecommendation.valueOf(recommendationMatcher.group(1)),
                rationale);
    }
}
