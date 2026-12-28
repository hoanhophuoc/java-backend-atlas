package atlas.craft.quality;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** A suppression is allowed only with a rule id, justification, owner, and future expiry. */
public final class SuppressionPolicy {

    public List<String> validate(List<Suppression> suppressions, LocalDate today) {
        List<String> failures = new ArrayList<>();
        for (Suppression suppression : suppressions) {
            String prefix = "suppression " + suppression.id() + ": ";
            if (isBlank(suppression.rule())) {
                failures.add(prefix + "rule is required");
            }
            if (isBlank(suppression.justification()) || suppression.justification().trim().length() < 12) {
                failures.add(prefix + "justification must explain why (at least 12 characters)");
            }
            if (isBlank(suppression.owner())) {
                failures.add(prefix + "owner is required");
            }
            if (suppression.expiresOn() == null || !suppression.expiresOn().isAfter(today)) {
                failures.add(prefix + "expiry must be after " + today);
            }
        }
        return List.copyOf(failures);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public record Suppression(String id, String rule, String justification, String owner, LocalDate expiresOn) {
    }
}
