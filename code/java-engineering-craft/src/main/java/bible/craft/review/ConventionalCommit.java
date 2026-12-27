package bible.craft.review;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parser for Conventional Commits 1.0.0 headers and breaking-change markers. */
public record ConventionalCommit(String type, String scope, String description, String body, boolean breaking) {

    private static final Pattern HEADER =
            Pattern.compile("^(feat|fix|docs|refactor|test|build|ci|chore|perf|style|revert)(?:\\(([a-z0-9-]+)\\))?(!)?: (.+)$");
    private static final Set<String> TYPES = Set.of(
            "feat", "fix", "docs", "refactor", "test", "build", "ci", "chore", "perf", "style", "revert");

    public static ConventionalCommit parse(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("commit message is blank");
        }
        String normalized = message.replace("\r\n", "\n");
        String[] lines = normalized.split("\n", -1);
        Matcher matcher = HEADER.matcher(lines[0]);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("header must be '<type>[optional scope][!]: <description>': " + lines[0]);
        }
        String type = matcher.group(1);
        String description = matcher.group(4).trim();
        if (description.isEmpty() || description.endsWith(".")) {
            throw new IllegalArgumentException("description must be non-empty and must not end with a period");
        }
        String body = lines.length > 1 ? String.join("\n", java.util.Arrays.copyOfRange(lines, 1, lines.length)).trim() : "";
        boolean breaking = matcher.group(3) != null || body.contains("BREAKING CHANGE:");
        return new ConventionalCommit(type, matcher.group(2), description, body, breaking);
    }

    public String semverImpact() {
        if (breaking) {
            return "MAJOR";
        }
        return switch (type) {
            case "feat" -> "MINOR";
            case "fix" -> "PATCH";
            default -> "NONE";
        };
    }

    public boolean isValidType(String candidate) {
        return TYPES.contains(candidate);
    }
}
