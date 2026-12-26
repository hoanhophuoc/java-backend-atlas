package bible.builddelivery.aws;

import java.util.ArrayList;
import java.util.List;

public final class AdrDocument {

    private static final List<String> REQUIRED_SECTIONS = List.of(
            "## Status", "## Context", "## Decision", "## Consequences");

    private AdrDocument() {
    }

    public static List<String> validate(String markdown) {
        List<String> missing = new ArrayList<>();
        for (String section : REQUIRED_SECTIONS) {
            if (!markdown.contains(section)) {
                missing.add(section);
            }
        }
        return missing;
    }
}
