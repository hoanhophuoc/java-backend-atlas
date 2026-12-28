package atlas.observability.metrics;

import io.micrometer.core.instrument.Tags;
import java.util.Map;
import java.util.Set;

public final class BoundedTags {

    public static final Set<String> ALLOWED_KEYS = Set.of(
            "route", "method", "status", "result", "operation", "dependency");
    public static final int MAX_TAGS = 5;
    public static final int MAX_VALUE_LENGTH = 64;

    private BoundedTags() {
    }

    public static Tags of(Map<String, String> values) {
        if (values == null) {
            throw new IllegalArgumentException("tags must not be null");
        }
        if (values.size() > MAX_TAGS) {
            throw new IllegalArgumentException("at most " + MAX_TAGS + " tags are allowed");
        }
        String[] keyValues = new String[values.size() * 2];
        int index = 0;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key == null || !ALLOWED_KEYS.contains(key)) {
                throw new IllegalArgumentException("tag key is not allowed: " + key);
            }
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException("tag value must not be blank for " + key);
            }
            if (value.length() > MAX_VALUE_LENGTH) {
                throw new IllegalArgumentException("tag value is too long for " + key);
            }
            keyValues[index++] = key;
            keyValues[index++] = value;
        }
        return Tags.of(keyValues);
    }
}
