package bible.career.levels;

/**
 * A common IC ladder. Organizations calibrate titles, scope, and impact differently.
 */
public enum CareerLevel {
    JUNIOR(
            "Task-scoped",
            "Owns well-defined tasks with review support",
            "Builds reliable fundamentals, tests, and review habits"),
    MID(
            "Feature-scoped",
            "Owns features end to end within a team",
            "Handles feature ambiguity and reviews peers' changes"),
    SENIOR(
            "System-scoped",
            "Owns technical direction for a system or domain",
            "Drives designs, reliability, and cross-team alignment"),
    STAFF(
            "Organization-scoped",
            "Leads technical domains and multi-team programs",
            "Sets strategy, multiplies teams, and resolves ambiguous problems");

    private final String scope;
    private final String autonomy;
    private final String leverage;

    CareerLevel(String scope, String autonomy, String leverage) {
        this.scope = scope;
        this.autonomy = autonomy;
        this.leverage = leverage;
    }

    public String scope() {
        return scope;
    }

    public String autonomy() {
        return autonomy;
    }

    public String leverage() {
        return leverage;
    }

    public static CareerLevel next(CareerLevel current) {
        if (current == null) {
            throw new IllegalArgumentException("current level is required");
        }
        return switch (current) {
            case JUNIOR -> MID;
            case MID -> SENIOR;
            case SENIOR, STAFF -> STAFF;
        };
    }
}
