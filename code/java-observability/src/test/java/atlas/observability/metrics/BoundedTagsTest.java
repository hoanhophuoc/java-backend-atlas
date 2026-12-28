package atlas.observability.metrics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.micrometer.core.instrument.Tags;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BoundedTagsTest {

    @Test
    void allowsOnlyBoundedDimensions() {
        Tags tags = BoundedTags.of(Map.of("route", "/api/catalog/{id}", "status", "200", "method", "GET"));

        assertThat(tags.stream().collect(java.util.stream.Collectors.toMap(
                        tag -> tag.getKey(), tag -> tag.getValue())))
                .containsExactlyInAnyOrderEntriesOf(
                        Map.of("route", "/api/catalog/{id}", "status", "200", "method", "GET"));
    }

    @Test
    void rejectsHighCardinalityKeys() {
        assertThatThrownBy(() -> BoundedTags.of(Map.of("userId", "42")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("userId");
        assertThatThrownBy(() -> BoundedTags.of(Map.of("requestId", "req-1")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BoundedTags.of(Map.of("traceId", "4bf92f3577b34da6a3ce929d0e0e4736")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BoundedTags.of(Map.of("email", "user@example.com")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsTooManyTagsBlankValuesAndOversizedValues() {
        Map<String, String> tooMany = new LinkedHashMap<>();
        tooMany.put("route", "/api/catalog/{id}");
        tooMany.put("method", "GET");
        tooMany.put("status", "200");
        tooMany.put("result", "found");
        tooMany.put("operation", "lookup");
        tooMany.put("dependency", "postgres");
        assertThatThrownBy(() -> BoundedTags.of(tooMany)).isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> BoundedTags.of(Map.of("route", " "))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BoundedTags.of(Map.of("route", "x".repeat(65))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
