package bible.craft.quality;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Approximate cyclomatic complexity from Java source, ignoring comments and literals. */
public final class SourceComplexityAnalyzer {

    private static final Pattern DECISION = Pattern.compile("\\b(if|for|while|case|catch)\\b|&&|\\|\\||\\?");

    public int cyclomaticComplexity(String source) {
        String code = stripCommentsAndLiterals(source);
        int decisions = 0;
        Matcher matcher = DECISION.matcher(code);
        while (matcher.find()) {
            decisions++;
        }
        return 1 + decisions;
    }

    private static String stripCommentsAndLiterals(String source) {
        StringBuilder out = new StringBuilder(source.length());
        int i = 0;
        while (i < source.length()) {
            char c = source.charAt(i);
            char next = i + 1 < source.length() ? source.charAt(i + 1) : '\0';
            if (c == '/' && next == '/') {
                while (i < source.length() && source.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && next == '*') {
                i += 2;
                while (i + 1 < source.length() && !(source.charAt(i) == '*' && source.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;
            } else if (c == '"' || c == '\'') {
                char quote = c;
                i++;
                while (i < source.length() && source.charAt(i) != quote) {
                    if (source.charAt(i) == '\\') {
                        i++;
                    }
                    i++;
                }
                i++;
                out.append(' ');
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }
}
