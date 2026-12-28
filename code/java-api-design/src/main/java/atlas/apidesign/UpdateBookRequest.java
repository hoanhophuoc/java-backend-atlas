package atlas.apidesign;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateBookRequest(
        @NotBlank(message = "title must not be blank") String title,
        @NotNull(message = "year must not be null")
        @Min(value = 1900, message = "year must be >= 1900")
        @Max(value = 2100, message = "year must be <= 2100")
        Integer year,
        @NotBlank(message = "genre must not be blank") String genre) {
}
