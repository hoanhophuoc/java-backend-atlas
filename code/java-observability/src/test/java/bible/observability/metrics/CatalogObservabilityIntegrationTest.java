package bible.observability.metrics;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import io.micrometer.core.instrument.MeterRegistry;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "management.tracing.sampling.probability=1.0",
                "management.tracing.propagation.consume=W3C",
                "management.tracing.propagation.produce=W3C",
                "management.tracing.export.otlp.enabled=false",
                "management.otlp.metrics.export.enabled=false",
                "management.logging.export.otlp.enabled=false"
        })
class CatalogObservabilityIntegrationTest {

    private static final String TRACE_ID = "4bf92f3577b34da6a3ce929d0e0e4736";
    private static final String TRACE_PARENT = "00-" + TRACE_ID + "-00f067aa0ba902b7-01";

    @LocalServerPort
    private int port;

    @Autowired
    private MeterRegistry registry;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void lookupRecordsMetricsAndPropagatesIncomingTraceContext() throws Exception {
        double before = counter("/api/catalog/{id}", "found");

        HttpResponse<String> response = get("/api/catalog/42", TRACE_PARENT);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat((String) JsonPath.read(response.body(), "$.id")).isEqualTo("42");
        assertThat((String) JsonPath.read(response.body(), "$.title")).isEqualTo("Book 42");
        assertThat((String) JsonPath.read(response.body(), "$.traceId")).isEqualTo(TRACE_ID);
        assertThat(counter("/api/catalog/{id}", "found")).isEqualTo(before + 1.0);
        assertThat(registry.get(CatalogMetrics.LOOKUP)
                        .tag("route", "/api/catalog/{id}")
                        .tag("result", "found")
                        .timer()
                        .count())
                .isGreaterThan(0);
        assertThat(registry.get(CatalogMetrics.IN_FLIGHT).gauge().value()).isZero();
    }

    @Test
    void missingLookupReturns404AndRecordsMissingResult() throws Exception {
        double before = counter("/api/catalog/{id}", "missing");

        HttpResponse<String> response = get("/api/catalog/missing", TRACE_PARENT);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(counter("/api/catalog/{id}", "missing")).isEqualTo(before + 1.0);
    }

    @Test
    void actuatorMetricsAndPrometheusExposeCatalogMeters() throws Exception {
        assertThat(get("/api/catalog/7", TRACE_PARENT).statusCode()).isEqualTo(200);

        HttpResponse<String> metrics = get("/actuator/metrics/catalog.requests", null);
        assertThat(metrics.statusCode()).isEqualTo(200);
        assertThat((String) JsonPath.read(metrics.body(), "$.name")).isEqualTo("catalog.requests");
        assertThat((java.util.List<?>) JsonPath.read(metrics.body(), "$.measurements")).isNotEmpty();

        HttpResponse<String> prometheus = get("/actuator/prometheus", null);
        assertThat(prometheus.statusCode()).isEqualTo(200);
        assertThat(prometheus.body())
                .contains("http_server_requests_seconds_count")
                .contains("catalog_requests_total")
                .contains("catalog_lookup_seconds_count")
                .contains("catalog_inflight");
    }

    @Test
    void healthEndpointIsUp() throws Exception {
        HttpResponse<String> health = get("/actuator/health", null);

        assertThat(health.statusCode()).isEqualTo(200);
        assertThat((String) JsonPath.read(health.body(), "$.status")).isEqualTo("UP");
    }

    private HttpResponse<String> get(String path, String traceParent) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).GET();
        if (traceParent != null) {
            builder.header("traceparent", traceParent);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private double counter(String route, String result) {
        var counter = registry.find(CatalogMetrics.REQUESTS).tag("route", route).tag("result", result).counter();
        return counter == null ? 0.0 : counter.count();
    }
}
