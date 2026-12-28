package atlas.career.portfolio;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Checks a public portfolio README for the evidence a hiring manager needs and for accidental secrets.
 * Content hygiene checks are shared across all public Markdown artifacts.
 */
public final class PortfolioValidator {

    private static final List<String> REQUIRED_SECTIONS = List.of(
            "## What it does",
            "## Why it matters",
            "## How to run",
            "## How to test",
            "## Trade-offs",
            "## Evidence");

    private static final List<Pattern> SECRET_PATTERNS = List.of(
            Pattern.compile("AKIA[0-9A-Z]{16}"),
            Pattern.compile("ghp_[A-Za-z0-9]{20,}"),
            Pattern.compile("github_pat_[A-Za-z0-9_]{20,}"),
            Pattern.compile("-----BEGIN [A-Z ]*PRIVATE KEY-----"),
            Pattern.compile("(?i)(password|secret|api[_-]?key)[\"']?\\s*[:=]\\s*[\"']?[^\\s\"'`]+"));

    private static final List<String> PLACEHOLDERS = List.of("TODO", "TBD", "CHANGEME", "<your-");

    public List<String> findings(PortfolioProject project) {
        if (project == null) {
            throw new IllegalArgumentException("project is required");
        }
        List<String> findings = new ArrayList<>();
        if (project.summary().length() < 20 || project.summary().length() > 280) {
            findings.add("summary must be 20-280 characters");
        }
        for (String section : REQUIRED_SECTIONS) {
            if (!project.readme().contains(section)) {
                findings.add("README missing section: " + section);
            }
        }
        findings.addAll(hygieneFindings(project.summary() + "\n" + project.readme()));
        if (!project.runCommand().contains("./gradlew") && !project.runCommand().contains("docker")) {
            findings.add("runCommand should be reproducible with ./gradlew or docker");
        }
        if (!project.testCommand().contains("test")) {
            findings.add("testCommand should run the automated tests");
        }
        return List.copyOf(findings);
    }

    public List<String> hygieneFindings(String content) {
        if (content == null) {
            throw new IllegalArgumentException("content is required");
        }
        List<String> findings = new ArrayList<>();
        for (Pattern pattern : SECRET_PATTERNS) {
            if (pattern.matcher(content).find()) {
                findings.add("possible secret or credential matched pattern: " + pattern.pattern());
            }
        }
        for (String placeholder : PLACEHOLDERS) {
            if (content.contains(placeholder)) {
                findings.add("artifact still contains placeholder: " + placeholder);
            }
        }
        return List.copyOf(findings);
    }

    public boolean publishReady(PortfolioProject project) {
        return findings(project).isEmpty();
    }
}
