package atlas.distributed.idempotency;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(@Positive long amount, @NotBlank String currency) {
}
