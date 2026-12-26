package bible.distributed.idempotency;

public class IdempotencyConflictException extends RuntimeException {

    public IdempotencyConflictException(String key) {
        super("Idempotency-Key reused with a different request: " + key);
    }
}
