package bible.craft.docs;

import java.util.LinkedHashMap;
import java.util.Map;

/** Minimal Markdown section parser for repository docs-as-code checks. */
public final class MarkdownDocument {

    private final String raw;
    private final Map<String, String> sections;

    private MarkdownDocument(String raw, Map<String, String> sections) {
        this.raw = raw;
        this.sections = sections;
    }

    public static MarkdownDocument parse(String markdown) {
        String normalized = markdown == null ? "" : markdown.replace("\r\n", "\n");
        Map<String, String> sections = new LinkedHashMap<>();
        String current = null;
        StringBuilder body = new StringBuilder();
        for (String line : normalized.split("\n", -1)) {
            if (line.startsWith("## ")) {
                if (current != null) {
                    sections.put(current, body.toString().trim());
                }
                current = line.substring(3).trim();
                body.setLength(0);
            } else if (current != null) {
                body.append(line).append('\n');
            }
        }
        if (current != null) {
            sections.put(current, body.toString().trim());
        }
        return new MarkdownDocument(normalized, sections);
    }

    public String raw() {
        return raw;
    }

    public boolean hasSection(String heading) {
        return sections.containsKey(heading);
    }

    public String section(String heading) {
        return sections.getOrDefault(heading, "");
    }

    public Map<String, String> sections() {
        return Map.copyOf(sections);
    }

    public boolean containsPlaceholder() {
        String upper = raw.toUpperCase(java.util.Locale.ROOT);
        return upper.contains("TBD") || upper.contains("TODO") || raw.contains("{describe");
    }
}
