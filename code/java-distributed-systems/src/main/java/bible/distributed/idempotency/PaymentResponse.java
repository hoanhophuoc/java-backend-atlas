package bible.distributed.idempotency;

public record PaymentResponse(Long paymentId, long amount, String status) {
}
