package atlas.craft.review;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Automated guardrails for PR size, intent, tests, and rollback notes. */
public final class PullRequestPolicy {

    public static final int MAX_FILES = 25;
    public static final int MAX_CHANGED_LINES = 500;

    public ReviewResult evaluate(PullRequest pullRequest) {
        List<String> blockers = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();

        if (pullRequest.filesChanged() > MAX_FILES) {
            blockers.add("PR changes " + pullRequest.filesChanged() + " files; split below " + MAX_FILES);
        }
        if (pullRequest.changedLines() > MAX_CHANGED_LINES) {
            blockers.add("PR changes " + pullRequest.changedLines() + " lines; split below " + MAX_CHANGED_LINES);
        }
        try {
            ConventionalCommit commit = ConventionalCommit.parse(pullRequest.title());
            if ((commit.type().equals("feat") || commit.type().equals("fix"))
                    && isBlank(pullRequest.linkedIssue())) {
                blockers.add("feat/fix PR must link an issue");
            }
            if (commit.type().equals("feat") || commit.type().equals("fix")) {
                if (!pullRequest.testsAdded() && isBlank(pullRequest.testEvidence())) {
                    blockers.add("feat/fix PR needs tests or explicit test evidence");
                }
            }
        } catch (IllegalArgumentException exception) {
            blockers.add("PR title must follow Conventional Commits: " + exception.getMessage());
        }

        String description = pullRequest.description() == null ? "" : pullRequest.description();
        for (String required : List.of("Problem", "Change", "Tests")) {
            if (!hasSection(description, required)) {
                blockers.add("description must include a '" + required + "' section");
            }
        }
        if (!hasSection(description, "Risk") && !hasSection(description, "Rollback")) {
            blockers.add("description must include a 'Risk' or 'Rollback' section");
        }
        if (description.length() > 4000) {
            suggestions.add("description is long; keep intent and test evidence near the top");
        }
        if (pullRequest.filesChanged() > 15) {
            suggestions.add("consider splitting into stacked PRs for faster review");
        }
        return new ReviewResult(blockers.isEmpty(), List.copyOf(blockers), List.copyOf(suggestions));
    }

    private static boolean hasSection(String markdown, String heading) {
        String lower = markdown.toLowerCase(Locale.ROOT);
        return lower.contains("## " + heading.toLowerCase(Locale.ROOT));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public record PullRequest(
            String title,
            String description,
            int filesChanged,
            int changedLines,
            String linkedIssue,
            boolean testsAdded,
            String testEvidence) {
    }

    public record ReviewResult(boolean approved, List<String> blockers, List<String> suggestions) {
    }
}
