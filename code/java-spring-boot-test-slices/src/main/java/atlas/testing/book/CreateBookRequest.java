package atlas.testing.book;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateBookRequest(
        @NotBlank String title,
        @NotBlank String author,
        @NotBlank @Pattern(regexp = "\\d{13}", message = "must contain exactly 13 digits") String isbn,
        @Min(1) @Max(5000) int pages) {
}
