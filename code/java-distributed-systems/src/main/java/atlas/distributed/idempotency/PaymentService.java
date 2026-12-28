package atlas.distributed.idempotency;

import java.time.Clock;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business write and its idempotency record commit in one transaction. The
 * primary key on the key table makes a concurrent duplicate fail with a unique
 * constraint violation.
 */
@Service
public class PaymentService {

    private final IdempotencyKeyRepository keys;
    private final PaymentRepository payments;
    private final Clock clock;

    public PaymentService(IdempotencyKeyRepository keys, PaymentRepository payments, Clock clock) {
        this.keys = keys;
        this.payments = payments;
        this.clock = clock;
    }

    @Transactional
    public PaymentResult charge(String idempotencyKey, String requestHash, long amount) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency-Key must not be blank");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        Optional<IdempotencyKeyEntity> existing = keys.findById(idempotencyKey);
        if (existing.isPresent()) {
            return replay(existing.get(), requestHash);
        }
        PaymentEntity payment = payments.saveAndFlush(new PaymentEntity(idempotencyKey, amount));
        PaymentResponse response = new PaymentResponse(payment.getId(), amount, "CHARGED");
        keys.saveAndFlush(new IdempotencyKeyEntity(
                idempotencyKey, requestHash, response.paymentId(), response.amount(), response.status(),
                clock.instant()));
        return new PaymentResult(response, false);
    }

    @Transactional(readOnly = true)
    public PaymentResult replay(String idempotencyKey, String requestHash) {
        IdempotencyKeyEntity existing = keys.findById(idempotencyKey)
                .orElseThrow(() -> new IllegalStateException("idempotency record disappeared: " + idempotencyKey));
        return replay(existing, requestHash);
    }

    private PaymentResult replay(IdempotencyKeyEntity existing, String requestHash) {
        if (!existing.getRequestHash().equals(requestHash)) {
            throw new IdempotencyConflictException(existing.getIdempotencyKey());
        }
        PaymentResponse response = new PaymentResponse(
                existing.getPaymentId(), existing.getAmount(), existing.getStatus());
        return new PaymentResult(response, true);
    }
}
