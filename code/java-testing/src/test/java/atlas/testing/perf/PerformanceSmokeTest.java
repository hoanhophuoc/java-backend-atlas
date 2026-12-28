package atlas.testing.perf;

import static org.assertj.core.api.Assertions.assertThat;

import atlas.testing.book.BookInputRules;
import atlas.testing.book.IsbnValidator;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class PerformanceSmokeTest {

    private static final int WARMUP_ITERATIONS = 5_000;
    private static final int MEASURED_ITERATIONS = 100_000;

    @Test
    void isbnValidationBulkSmokeStaysWithinGenerousBudget() {
        String validIsbn = "9780134685991";
        int checksum = runValidation(validIsbn, WARMUP_ITERATIONS);
        assertThat(checksum).isEqualTo(WARMUP_ITERATIONS);

        long start = System.nanoTime();
        int valid = runValidation(validIsbn, MEASURED_ITERATIONS);
        Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

        assertThat(valid).isEqualTo(MEASURED_ITERATIONS);
        assertThat(elapsed).as("bulk ISBN validation smoke budget").isLessThan(Duration.ofSeconds(5));
    }

    @Test
    void normalizationBulkSmokeStaysWithinGenerousBudget() {
        runNormalization(WARMUP_ITERATIONS);

        long start = System.nanoTime();
        int totalLength = runNormalization(MEASURED_ITERATIONS);
        Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

        assertThat(totalLength).isPositive();
        assertThat(elapsed).as("bulk normalization smoke budget").isLessThan(Duration.ofSeconds(5));
    }

    private static int runValidation(String isbn, int iterations) {
        int valid = 0;
        for (int i = 0; i < iterations; i++) {
            if (IsbnValidator.isValid(isbn)) {
                valid++;
            }
        }
        return valid;
    }

    private static int runNormalization(int iterations) {
        int totalLength = 0;
        for (int i = 0; i < iterations; i++) {
            String title = BookInputRules.normalizeTitle("  Effective Java  ");
            String author = BookInputRules.normalizeAuthor("  Joshua Bloch ");
            totalLength += title.length() + author.length();
        }
        return totalLength;
    }
}
