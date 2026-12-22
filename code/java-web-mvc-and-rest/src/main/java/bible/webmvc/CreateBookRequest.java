package bible.webmvc;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateBookRequest(
        @NotBlank(message = "title must not be blank") String title,
        @NotBlank(message = "author must not be blank") String author,
        @Min(value = 1450, message = "year must be 1450 or later")
        @Max(value = 2100, message = "year must be 2100 or earlier") int year,
        @NotBlank(message = "isbn must not be blank")
        @Pattern(regexp = "^(?:\\d{9}[\\dX]|\\d{13})$",
                message = "isbn must be ISBN-10 or ISBN-13") String isbn) {
}
