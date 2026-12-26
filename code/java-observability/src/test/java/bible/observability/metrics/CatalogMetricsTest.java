package bible.observability.metrics;

import static org.assertj.core.api.Assertions.assertThat;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CatalogMetricsTest {

    private SimpleMeterRegistry registry;
    private CatalogMetrics metrics;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        metrics = new CatalogMetrics(registry);
    }

    @Test
    void recordsCounterAndTimerWithBoundedTags() {
        metrics.recordLookup("/api/catalog/{id}", "found", Duration.ofMillis(25));
        metrics.recordLookup("/api/catalog/{id}", "found", Duration.ofMillis(35));
        metrics.recordLookup("/api/catalog/{id}", "missing", Duration.ofMillis(5));

        assertThat(registry.get(CatalogMetrics.REQUESTS)
                        .tag("route", "/api/catalog/{id}")
                        .tag("result", "found")
                        .counter()
                        .count())
                .isEqualTo(2.0);
        assertThat(registry.get(CatalogMetrics.REQUESTS)
                        .tag("route", "/api/catalog/{id}")
                        .tag("result", "missing")
                        .counter()
                        .count())
                .isEqualTo(1.0);
        assertThat(registry.get(CatalogMetrics.LOOKUP)
                        .tag("route", "/api/catalog/{id}")
                        .tag("result", "found")
                        .timer()
                        .count())
                .isEqualTo(2);
        assertThat(registry.get(CatalogMetrics.LOOKUP)
                        .tag("route", "/api/catalog/{id}")
                        .tag("result", "found")
                        .timer()
                        .totalTime(java.util.concurrent.TimeUnit.MILLISECONDS))
                .isEqualTo(60.0);
    }

    @Test
    void gaugeTracksInFlightLookups() {
        metrics.enter();
        metrics.enter();
        assertThat(registry.get(CatalogMetrics.IN_FLIGHT).gauge().value()).isEqualTo(2.0);
        assertThat(metrics.inFlight()).isEqualTo(2);

        metrics.exit();
        assertThat(registry.get(CatalogMetrics.IN_FLIGHT).gauge().value()).isEqualTo(1.0);
    }

    @Test
    void registryContainsOnlyExpectedCatalogMeters() {
        metrics.recordLookup("/api/catalog/{id}", "found", Duration.ofMillis(1));

        assertThat(registry.getMeters())
                .extracting(meter -> meter.getId().getName())
                .containsExactlyInAnyOrder(CatalogMetrics.REQUESTS, CatalogMetrics.LOOKUP, CatalogMetrics.IN_FLIGHT);
    }
}
