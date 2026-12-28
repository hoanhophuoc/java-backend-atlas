package atlas.java27;

import static java.lang.ScopedValue.where;

import java.lang.ScopedValue;

/**
 * Small pipeline that shows multiple bindings, nested rebinding and
 * value-returning scopes with final Scoped Values (JEP 506).
 */
public final class ScopedPipeline {

    public static final ScopedValue<String> TENANT = ScopedValue.newInstance();

    private ScopedPipeline() {
    }

    /** Bind two scoped values at one call site; call() returns the value. */
    public static String run(String tenant, String requestId) throws Exception {
        return where(TENANT, tenant)
                .where(RequestContext.REQUEST_ID, requestId)
                .call(() -> "auth/" + TENANT.get() + "/" + RequestContext.currentRequestId());
    }

    /** A nested binding is visible only to the inner scope. */
    public static String nestedVisit() throws Exception {
        return where(TENANT, "outer").call(() -> {
            String outer = TENANT.get();
            String inner = where(TENANT, "inner").call(TENANT::get);
            return outer + ">" + inner + ">" + TENANT.get();
        });
    }
}
