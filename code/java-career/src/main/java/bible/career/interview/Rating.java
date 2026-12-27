package bible.career.interview;

public enum Rating {
    POOR(1, "Poor"),
    BORDERLINE(2, "Borderline"),
    SOLID(3, "Solid"),
    OUTSTANDING(4, "Outstanding");

    private final int score;
    private final String label;

    Rating(int score, String label) {
        this.score = score;
        this.label = label;
    }

    public int score() {
        return score;
    }

    public String label() {
        return label;
    }

    public boolean atLeast(Rating other) {
        return score >= other.score;
    }
}
