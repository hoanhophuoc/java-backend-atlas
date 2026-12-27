package bible.craft.dependencies;

import java.time.LocalDate;

/** Risk-based vulnerability triage using CVSS, KEV, reachability, and an emergency patch SLA. */
public final class CveTriagePolicy {

    public enum Action {
        PATCH_EMERGENCY, PATCH_SPRINT, PATCH_PLANNED, MONITOR
    }

    public record CveFinding(
            String id, double cvss, double epss, boolean inKev, boolean reachable, String fixedVersion) {
        public CveFinding {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("finding id is required");
            }
            if (cvss < 0 || cvss > 10) {
                throw new IllegalArgumentException("cvss must be 0..10");
            }
            if (epss < 0 || epss > 1) {
                throw new IllegalArgumentException("epss must be 0..1");
            }
        }
    }

    public record TriageDecision(Action action, LocalDate dueDate, String rationale) {
    }

    public TriageDecision triage(CveFinding finding, LocalDate today) {
        if (finding.inKev()) {
            return new TriageDecision(Action.PATCH_EMERGENCY, today.plusDays(7),
                    "listed in the Known Exploited Vulnerabilities catalog; emergency patch");
        }
        if (finding.cvss() >= 9.0) {
            if (finding.reachable()) {
                return new TriageDecision(Action.PATCH_EMERGENCY, today.plusDays(7),
                        "critical reachable vulnerability");
            }
            return new TriageDecision(Action.PATCH_SPRINT, today.plusDays(30),
                    "critical but not currently reachable; patch in current sprint");
        }
        if (finding.reachable() && finding.cvss() >= 7.0) {
            return new TriageDecision(Action.PATCH_SPRINT, today.plusDays(30),
                    "high reachable vulnerability");
        }
        if (finding.reachable() && finding.cvss() >= 4.0) {
            return new TriageDecision(Action.PATCH_PLANNED, today.plusDays(90),
                    "medium reachable vulnerability");
        }
        if (finding.reachable()) {
            return new TriageDecision(Action.PATCH_PLANNED, today.plusDays(180),
                    "low reachable vulnerability");
        }
        return new TriageDecision(Action.MONITOR, today.plusDays(180),
                "not reachable from application code; monitor upstream fix and advisories");
    }
}
