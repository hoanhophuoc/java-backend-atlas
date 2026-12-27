package bible.career.levels;

public record LevelExpectation(CareerLevel level, Competency competency, String expectation) {

    public LevelExpectation {
        if (level == null) {
            throw new IllegalArgumentException("level is required");
        }
        if (competency == null) {
            throw new IllegalArgumentException("competency is required");
        }
        if (expectation == null || expectation.isBlank()) {
            throw new IllegalArgumentException("expectation is required");
        }
    }
}
