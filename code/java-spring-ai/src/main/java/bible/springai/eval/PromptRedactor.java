package bible.springai.eval;

import java.util.regex.Pattern;

public class PromptRedactor {

    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern API_KEY = Pattern.compile("\\bsk-[A-Za-z0-9_-]{8,}");
    private static final Pattern BEARER = Pattern.compile("(?i)Bearer\\s+[A-Za-z0-9._-]{8,}");
    private static final Pattern PASSWORD = Pattern.compile("(?i)(password|secret|token)\\s*=\\s*(?!\\[REDACTED\\])[^\\s&,;]+");

    public String redact(String text) {
        if (text == null) {
            return null;
        }
        String result = EMAIL.matcher(text).replaceAll("[REDACTED_EMAIL]");
        result = API_KEY.matcher(result).replaceAll("[REDACTED_KEY]");
        result = BEARER.matcher(result).replaceAll("Bearer [REDACTED_TOKEN]");
        result = PASSWORD.matcher(result).replaceAll("$1=[REDACTED]");
        return result;
    }

    public boolean containsSensitiveData(String text) {
        if (text == null) {
            return false;
        }
        return EMAIL.matcher(text).find() || API_KEY.matcher(text).find()
                || BEARER.matcher(text).find() || PASSWORD.matcher(text).find();
    }
}
