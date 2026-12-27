package bible.springai.chat;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record BookRecommendation(
        @NotBlank String title,
        @NotBlank String author,
        @Min(1900) int year,
        @NotBlank String reason) {
}
