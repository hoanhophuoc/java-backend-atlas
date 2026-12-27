package bible.career.learning;

import java.util.List;

public record SourceDecision(Decision decision, List<String> reasons) {

    public enum Decision {
        ACCEPT,
        VERIFY,
        REJECT
    }

    public SourceDecision {
        if (decision == null) {
            throw new IllegalArgumentException("decision is required");
        }
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
    }
}
