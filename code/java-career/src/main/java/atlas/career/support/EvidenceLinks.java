package atlas.career.support;

/**
 * Shared evidence-link rule: HTTPS URL or a relative repository artifact path.
 */
public final class EvidenceLinks {

    private EvidenceLinks() {
    }

    public static boolean isValid(String link) {
        if (link == null || link.isBlank()) {
            return false;
        }
        if (link.startsWith("https://")) {
            return true;
        }
        return link.matches("[^\\s]+\\.(md|java|kts|ya?ml|json|txt)(#.*)?");
    }
}
