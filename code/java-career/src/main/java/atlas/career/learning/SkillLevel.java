package atlas.career.learning;

public enum SkillLevel {
    AWARE(1),
    WORKING(2),
    PROFICIENT(3),
    EXPERT(4);

    private final int rank;

    SkillLevel(int rank) {
        this.rank = rank;
    }

    public int rank() {
        return rank;
    }
}
