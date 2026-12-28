package atlas.career.learning;

import java.time.LocalDate;

/**
 * A source triage policy for a continuous-learning system. Primary and versioned sources are
 * accepted; secondary or stale sources need verification before they drive a decision.
 */
public final class SourceQualityPolicy {

    public SourceDecision evaluate(SourceEvaluation source, LocalDate asOf) {
        if (source == null) {
            throw new IllegalArgumentException("source is required");
        }
        if (asOf == null) {
            throw new IllegalArgumentException("asOf is required");
        }
        if (source.updated().isAfter(asOf)) {
            return new SourceDecision(
                    SourceDecision.Decision.REJECT,
                    java.util.List.of("source date is in the future relative to review date"));
        }
        java.util.List<String> reasons = new java.util.ArrayList<>();
        if (!source.primary()) {
            reasons.add("not a primary source");
        }
        if (source.kind().needsPinnedVersion() && source.versionChecked().isBlank()) {
            reasons.add("pin the version or release before using this API claim");
        }
        if (source.kind().weight() == 1) {
            reasons.add("low-tier source: verify against a primary source");
        }
        if (source.updated().isBefore(asOf.minusDays(365))) {
            reasons.add("older than 12 months: check for newer release notes or docs");
        }
        if (reasons.isEmpty()) {
            return new SourceDecision(SourceDecision.Decision.ACCEPT, java.util.List.of());
        }
        if (!source.primary() && source.kind().weight() == 1
                && source.updated().isBefore(asOf.minusDays(365))) {
            reasons.add("secondary and stale: reject until replaced by a current primary source");
            return new SourceDecision(SourceDecision.Decision.REJECT, reasons);
        }
        return new SourceDecision(SourceDecision.Decision.VERIFY, reasons);
    }

    public boolean accept(SourceEvaluation source, LocalDate asOf) {
        return evaluate(source, asOf).decision() == SourceDecision.Decision.ACCEPT;
    }
}
