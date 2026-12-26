package bible.observability.metrics;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

@Component
public class CatalogMetrics {

    public static final String REQUESTS = "catalog.requests";
    public static final String LOOKUP = "catalog.lookup";
    public static final String IN_FLIGHT = "catalog.inflight";

    private final MeterRegistry registry;
    private final AtomicInteger inFlight = new AtomicInteger();

    public CatalogMetrics(MeterRegistry registry) {
        this.registry = registry;
        Gauge.builder(IN_FLIGHT, inFlight, AtomicInteger::get)
                .description("Catalog lookups currently in flight")
                .register(registry);
    }

    public void recordLookup(String route, String result, Duration latency) {
        Tags tags = BoundedTags.of(Map.of("route", route, "result", result));
        registry.counter(REQUESTS, tags).increment();
        registry.timer(LOOKUP, tags).record(latency);
    }

    public void enter() {
        inFlight.incrementAndGet();
    }

    public void exit() {
        inFlight.decrementAndGet();
    }

    public int inFlight() {
        return inFlight.get();
    }
}
