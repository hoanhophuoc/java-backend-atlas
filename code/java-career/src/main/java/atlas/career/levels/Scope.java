package atlas.career.levels;

/**
 * Scope of an evidence item, ordered from a local task to organization-wide impact.
 */
public enum Scope {
    TASK,
    FEATURE,
    SYSTEM,
    TEAM,
    CROSS_TEAM,
    ORG;

    public boolean atLeast(Scope other) {
        return ordinal() >= other.ordinal();
    }
}
