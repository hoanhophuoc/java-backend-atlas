package bible.career.portfolio;

public record PortfolioProject(
        String name,
        String repoUrl,
        String summary,
        String readme,
        String runCommand,
        String testCommand) {

    public PortfolioProject {
        requireText(name, "name");
        requireText(repoUrl, "repoUrl");
        requireText(summary, "summary");
        requireText(readme, "readme");
        requireText(runCommand, "runCommand");
        requireText(testCommand, "testCommand");
        if (!repoUrl.startsWith("https://")) {
            throw new IllegalArgumentException("repoUrl must start with https://");
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
