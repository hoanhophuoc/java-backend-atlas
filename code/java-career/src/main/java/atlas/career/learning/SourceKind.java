package atlas.career.learning;

public enum SourceKind {
    OFFICIAL_DOC(3),
    SPEC(3),
    RELEASE_NOTE(3),
    SECURITY_ADVISORY(3),
    BOOK(2),
    COURSE(2),
    BLOG(1),
    VIDEO(1);

    private final int weight;

    SourceKind(int weight) {
        this.weight = weight;
    }

    public int weight() {
        return weight;
    }

    public boolean needsPinnedVersion() {
        return this == OFFICIAL_DOC || this == SPEC || this == RELEASE_NOTE;
    }
}
