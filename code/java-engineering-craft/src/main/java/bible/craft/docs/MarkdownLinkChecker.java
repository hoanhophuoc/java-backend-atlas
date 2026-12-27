package bible.craft.docs;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Checks relative Markdown links in a file so docs do not rot. */
public final class MarkdownLinkChecker {

    private static final Pattern LINK = Pattern.compile("\\[[^\\]]*\\]\\(([^)]+)\\)");

    public List<String> brokenLinks(Path markdownFile) throws IOException {
        String content = Files.readString(markdownFile, StandardCharsets.UTF_8);
        List<String> broken = new ArrayList<>();
        Matcher matcher = LINK.matcher(content);
        Path base = markdownFile.toAbsolutePath().getParent();
        while (matcher.find()) {
            String target = matcher.group(1).trim();
            if (target.startsWith("http://") || target.startsWith("https://")
                    || target.startsWith("mailto:") || target.startsWith("#")) {
                continue;
            }
            int hash = target.indexOf('#');
            String pathPart = hash >= 0 ? target.substring(0, hash) : target;
            if (pathPart.isBlank()) {
                continue;
            }
            Path resolved = base.resolve(pathPart).normalize();
            if (!Files.exists(resolved)) {
                broken.add(target);
            }
        }
        return List.copyOf(broken);
    }
}
