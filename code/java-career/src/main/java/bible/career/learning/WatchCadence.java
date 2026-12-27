package bible.career.learning;

public enum WatchCadence {
    WEEKLY(7),
    BIWEEKLY(14),
    MONTHLY(30);

    private final int days;

    WatchCadence(int days) {
        this.days = days;
    }

    public int days() {
        return days;
    }
}
