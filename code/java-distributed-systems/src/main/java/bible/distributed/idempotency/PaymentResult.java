package bible.distributed.idempotency;

public record PaymentResult(PaymentResponse response, boolean replayed) {
}
