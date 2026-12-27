package bible.career.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Checks relative Markdown links in an artifact. External URLs are out of scope for the offline lab.
 */
public final class MarkdownLinkChecker {

    private static final Pattern LINK = Pattern.compile("\\[[^\\]]*]\\(([^)]+)\\)");

    public List<String> brokenLinks(Path markdown) throws IOException {
        String text = Files.readString(markdown);
        List<String> broken = new ArrayList<>();
        Matcher matcher = LINK.matcher(text);
        Path base = markdown.getParent();
        while (matcher.find()) {
            String raw = matcher.group(1).trim();
            String target = raw;
            if (target.startsWith("<") && target.contains(">")) {
                target = target.substring(1, target.indexOf('>'));
            } else {
                int whitespace = target.indexOf(' ');
                if (whitespace >= 0) {
                    target = target.substring(0, whitespace);
                }
            }
            if (target.isBlank()
                    || target.startsWith("#")
                    || target.startsWith("http://")
                    || target.startsWith("https://")
                    || target.startsWith("mailto:")
                    || target.startsWith("tel:")) {
                continue;
            }
            int fragment = target.indexOf('#');
            if (fragment >= 0) {
                target = target.substring(0, fragment);
            }
            if (target.isBlank()) {
                continue;
            }
            Path resolved = (base == null ? Path.of(target) : base.resolve(target)).normalize();
            if (!Files.exists(resolved)) {
                broken.add(raw);
            }
        }
        return broken;
    }
}
