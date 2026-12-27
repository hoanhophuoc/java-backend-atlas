package bible.career.levels;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * A review packet: target level plus STAR evidence. It is not a substitute for manager calibration.
 */
public record PromotionPacket(CareerLevel targetLevel, List<EvidenceItem> evidence) {

    public PromotionPacket {
        if (targetLevel == null) {
            throw new IllegalArgumentException("targetLevel is required");
        }
        if (evidence == null) {
            throw new IllegalArgumentException("evidence is required");
        }
        evidence = List.copyOf(evidence);
    }

    public Set<Competency> competenciesCovered() {
        Set<Competency> covered = EnumSet.noneOf(Competency.class);
        for (EvidenceItem item : evidence) {
            if (item != null) {
                covered.add(item.competency());
            }
        }
        return Set.copyOf(covered);
    }

    public List<String> reviewFindings() {
        List<String> findings = new java.util.ArrayList<>();
        StarEvidenceValidator validator = new StarEvidenceValidator();
        if (evidence.size() < 3) {
            findings.add("promotion packet needs at least 3 evidence items");
        }
        for (int i = 0; i < evidence.size(); i++) {
            EvidenceItem item = evidence.get(i);
            if (item == null) {
                findings.add("evidence[" + i + "] is null");
                continue;
            }
            for (String finding : validator.findings(item)) {
                findings.add("evidence[" + i + "] " + item.title() + ": " + finding);
            }
        }
        if (competenciesCovered().size() < 4) {
            findings.add("evidence must cover at least 4 competencies");
        }
        if (targetLevel == CareerLevel.SENIOR || targetLevel == CareerLevel.STAFF) {
            boolean hasBeyondTeamScope = evidence.stream()
                    .filter(java.util.Objects::nonNull)
                    .map(EvidenceItem::scope)
                    .map(scope -> scope.toLowerCase(Locale.ROOT))
                    .anyMatch(scope -> scope.contains("team")
                            || scope.contains("cross-team")
                            || scope.contains("org"));
            if (!hasBeyondTeamScope) {
                findings.add("senior+ packet needs at least one team, cross-team, or org-scoped item");
            }
        }
        return List.copyOf(findings);
    }

    public boolean readyForReview() {
        return reviewFindings().isEmpty();
    }
}
