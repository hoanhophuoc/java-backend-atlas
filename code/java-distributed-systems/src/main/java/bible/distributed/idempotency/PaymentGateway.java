package bible.distributed.idempotency;

public interface PaymentGateway {

    PaymentResult charge(String idempotencyKey, String requestHash, long amount);
}
