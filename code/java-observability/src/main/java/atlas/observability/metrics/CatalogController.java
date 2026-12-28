package atlas.observability.metrics;

import io.micrometer.tracing.Tracer;
import java.time.Duration;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogController {

    public static final String ROUTE = "/api/catalog/{id}";

    private static final Logger log = LoggerFactory.getLogger(CatalogController.class);

    private final CatalogService service;
    private final CatalogMetrics metrics;
    private final Tracer tracer;

    public CatalogController(CatalogService service, CatalogMetrics metrics, Tracer tracer) {
        this.service = service;
        this.metrics = metrics;
        this.tracer = tracer;
    }

    @GetMapping(ROUTE)
    public ResponseEntity<CatalogResponse> get(@PathVariable String id) {
        metrics.enter();
        long startedNanos = System.nanoTime();
        try {
            Optional<String> title = service.find(id);
            String result = title.isPresent() ? "found" : "missing";
            metrics.recordLookup(ROUTE, result, Duration.ofNanos(System.nanoTime() - startedNanos));
            io.micrometer.tracing.Span current = tracer.currentSpan();
            String traceId = current != null ? current.context().traceId() : "unavailable";
            log.info("catalog lookup completed result={} traceId={}", result, traceId);
            if (title.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(new CatalogResponse(id, title.get(), traceId));
        } finally {
            metrics.exit();
        }
    }
}
