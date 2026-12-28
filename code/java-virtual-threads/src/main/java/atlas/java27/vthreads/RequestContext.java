package atlas.java27.vthreads;

/** Request metadata shared through a scoped value (JEP 506, final in Java 27). */
public final class RequestContext {

    public static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

    private RequestContext() {}

    /** Returns the bound request id, or "none" when called outside a binding. */
    public static String currentRequestId() {
        return REQUEST_ID.isBound() ? REQUEST_ID.get() : "none";
    }
}
