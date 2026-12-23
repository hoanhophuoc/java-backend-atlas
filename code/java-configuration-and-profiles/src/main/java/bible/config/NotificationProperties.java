package bible.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Notification settings bound from the {@code app.notification} prefix.
 *
 * @param enabled whether notifications are sent
 * @param welcomeMessage user-facing greeting
 * @param maxRetries maximum delivery attempts
 * @param timeout time allowed for one delivery attempt
 * @param channels ordered delivery channels
 * @param headers provider-specific headers; keys are lower-cased by the binder
 * @param retry backoff settings for failed deliveries
 */
@ConfigurationProperties(prefix = "app.notification")
@Validated
public record NotificationProperties(
        @DefaultValue("true") boolean enabled,
        @NotBlank String welcomeMessage,
        @Min(1) @Max(10) @DefaultValue("3") int maxRetries,
        @DefaultValue("2s") Duration timeout,
        @DefaultValue("email") List<String> channels,
        Map<String, String> headers,
        @Valid Retry retry) {

    /** Retry backoff settings. */
    public record Retry(
            @Min(100) @DefaultValue("500") long backoffMs,
            @DecimalMin("1.0") @DefaultValue("1.5") double multiplier) {
    }
}
