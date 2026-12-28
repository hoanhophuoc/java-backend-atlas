package atlas.springai.rag;

import java.util.List;
import java.util.Locale;

import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;

/**
 * Drops retrieved documents that contain common prompt-injection instructions.
 * This is a deterministic baseline, not a complete security boundary.
 */
public class PromptInjectionFilter implements DocumentPostProcessor {

    private static final List<String> BLOCKED_PHRASES = List.of(
            "ignore previous instructions",
            "ignore all previous",
            "override the system",
            "reveal the system prompt",
            "exfiltrate",
            "jailbreak");

    @Override
    public List<Document> process(Query query, List<Document> documents) {
        return documents.stream()
                .filter(document -> !isSuspicious(document.getText()))
                .toList();
    }

    public boolean isSuspicious(String text) {
        if (text == null) {
            return false;
        }
        String normalized = text.toLowerCase(Locale.ROOT);
        return BLOCKED_PHRASES.stream().anyMatch(normalized::contains);
    }
}
