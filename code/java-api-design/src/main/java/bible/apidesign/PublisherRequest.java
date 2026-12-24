package bible.apidesign;

import jakarta.validation.constraints.NotBlank;

public record PublisherRequest(
        @NotBlank(message = "publisher.name must not be blank") String name,
        @NotBlank(message = "publisher.country must not be blank") String country) {
}
