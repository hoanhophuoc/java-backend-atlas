package bible.java25.scoped;

/**
 * Request-scoped context backed by the finalized ScopedValue API (JEP 506).
 * This class uses no preview APIs and compiles with plain {@code javac --release 25}.
 */
public final class RequestContext {

    private static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();
    private static final ScopedValue<String> TENANT_ID = ScopedValue.newInstance();

    private RequestContext() {}

    /** Runs {@code op} with both a request id and a tenant id bound. */
    public static <T, X extends Throwable> T withContext(
            String requestId, String tenantId, ScopedValue.CallableOp<T, X> op) throws X {
        return ScopedValue.where(REQUEST_ID, requestId)
                .where(TENANT_ID, tenantId)
                .call(op);
    }

    /** Runs {@code op} with only a request id bound. */
    public static <T, X extends Throwable> T withRequestId(
            String requestId, ScopedValue.CallableOp<T, X> op) throws X {
        return ScopedValue.where(REQUEST_ID, requestId).call(op);
    }

    /** Returns the bound request id, or {@code "none"} when called outside a binding. */
    public static String currentRequestId() {
        return REQUEST_ID.isBound() ? REQUEST_ID.get() : "none";
    }

    /** Returns the bound tenant id, or {@code "none"} when called outside a binding. */
    public static String currentTenantId() {
        return TENANT_ID.isBound() ? TENANT_ID.get() : "none";
    }
}
