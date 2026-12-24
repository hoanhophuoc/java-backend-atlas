package bible.apidesign;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@ValidIsbn
public record CreateBookRequest(
        @NotBlank(message = "title must not be blank")
        @Size(max = 120, message = "title must be at most 120 characters")
        String title,

        @NotBlank(message = "author must not be blank")
        String author,

        @Min(value = 1900, message = "year must be >= 1900")
        @Max(value = 2100, message = "year must be <= 2100")
        int year,

        @NotBlank(message = "isbn must not be blank")
        @Pattern(regexp = "\\d{13}", message = "isbn must be 13 digits")
        String isbn,

        @NotBlank(message = "genre must not be blank")
        String genre,

        @NotNull(message = "publisher must not be null")
        @Valid
        PublisherRequest publisher) {
}
