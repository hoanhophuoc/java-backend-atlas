package atlas.distributed.idempotency;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * Adds the retry-after-race branch: if two callers insert the same key at the
 * same time, one wins and the loser reads the stored response in a new
 * transaction after its own transaction rolled back.
 */
@Service
public class IdempotentPaymentGateway implements PaymentGateway {

    private final PaymentService payments;

    public IdempotentPaymentGateway(PaymentService payments) {
        this.payments = payments;
    }

    @Override
    public PaymentResult charge(String idempotencyKey, String requestHash, long amount) {
        try {
            return payments.charge(idempotencyKey, requestHash, amount);
        } catch (DataIntegrityViolationException duplicateKey) {
            return payments.replay(idempotencyKey, requestHash);
        }
    }
}
