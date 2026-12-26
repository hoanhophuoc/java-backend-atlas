package bible.observability.pillars;

import java.util.HashMap;
import java.util.Map;
import org.slf4j.MDC;

public final class CorrelationContext {

    public static final String TRACE_ID = "traceId";
    public static final String SPAN_ID = "spanId";
    public static final String REQUEST_ID = "requestId";

    private CorrelationContext() {
    }

    public static Scope open(String traceId, String spanId, String requestId) {
        requireValue(TRACE_ID, traceId);
        requireValue(SPAN_ID, spanId);
        requireValue(REQUEST_ID, requestId);
        Map<String, String> previous = new HashMap<>();
        previous.put(TRACE_ID, MDC.get(TRACE_ID));
        previous.put(SPAN_ID, MDC.get(SPAN_ID));
        previous.put(REQUEST_ID, MDC.get(REQUEST_ID));
        MDC.put(TRACE_ID, traceId);
        MDC.put(SPAN_ID, spanId);
        MDC.put(REQUEST_ID, requestId);
        return new Scope(previous);
    }

    public static Scope open(String traceId, String spanId) {
        return open(traceId, spanId, "request-" + traceId.substring(0, Math.min(8, traceId.length())));
    }

    public static String traceId() {
        return MDC.get(TRACE_ID);
    }

    public static String spanId() {
        return MDC.get(SPAN_ID);
    }

    public static String requestId() {
        return MDC.get(REQUEST_ID);
    }

    private static void requireValue(String name, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        if (value.length() > 64) {
            throw new IllegalArgumentException(name + " must be at most 64 characters");
        }
    }

    public static final class Scope implements AutoCloseable {

        private final Map<String, String> previous;
        private boolean closed;

        private Scope(Map<String, String> previous) {
            this.previous = previous;
        }

        @Override
        public void close() {
            if (closed) {
                return;
            }
            previous.forEach((key, value) -> {
                if (value == null) {
                    MDC.remove(key);
                } else {
                    MDC.put(key, value);
                }
            });
            closed = true;
        }
    }
}
