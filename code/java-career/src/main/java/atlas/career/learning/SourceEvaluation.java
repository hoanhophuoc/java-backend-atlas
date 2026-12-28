package atlas.career.learning;

import java.time.LocalDate;

public record SourceEvaluation(
        String title,
        String url,
        String publisher,
        SourceKind kind,
        LocalDate updated,
        boolean primary,
        String versionChecked,
        String relevance) {

    public SourceEvaluation {
        requireText(title, "title");
        requireText(url, "url");
        requireText(publisher, "publisher");
        if (kind == null) {
            throw new IllegalArgumentException("kind is required");
        }
        if (updated == null) {
            throw new IllegalArgumentException("updated is required");
        }
        versionChecked = versionChecked == null ? "" : versionChecked;
        requireText(relevance, "relevance");
        if (!url.startsWith("https://")) {
            throw new IllegalArgumentException("url must start with https://");
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
