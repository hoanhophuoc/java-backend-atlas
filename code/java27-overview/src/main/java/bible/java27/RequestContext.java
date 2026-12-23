package bible.java25;

import java.lang.ScopedValue;

/**
 * Per-request data shared with callees without passing parameters.
 * Uses final Scoped Values from JEP 506 (Java 25).
 */
public final class RequestContext {

    public static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

    private RequestContext() {
    }

    public static void handle(String requestId, Runnable handler) {
        ScopedValue.where(REQUEST_ID, requestId).run(handler);
    }

    public static String currentRequestId() {
        return REQUEST_ID.orElse("no-request");
    }
}
