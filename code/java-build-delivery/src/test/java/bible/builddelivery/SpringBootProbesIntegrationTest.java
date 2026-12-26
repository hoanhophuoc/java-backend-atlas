package bible.builddelivery;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationEventPublisher;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "management.endpoint.health.probes.enabled=true",
                "management.endpoints.web.exposure.include=health",
                "spring.lifecycle.timeout-per-shutdown-phase=20s",
                "server.shutdown=graceful"
        })
class SpringBootProbesIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ApplicationEventPublisher events;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void livenessAndReadinessProbesAreUp() throws Exception {
        HttpResponse<String> liveness = get("/actuator/health/liveness");
        HttpResponse<String> readiness = get("/actuator/health/readiness");

        assertThat(liveness.statusCode()).isEqualTo(200);
        assertThat((String) JsonPath.read(liveness.body(), "$.status")).isEqualTo("UP");
        assertThat(readiness.statusCode()).isEqualTo(200);
        assertThat((String) JsonPath.read(readiness.body(), "$.status")).isEqualTo("UP");
    }

    @Test
    void readinessRefusesTrafficAndRecovers() throws Exception {
        AvailabilityChangeEvent.publish(events, this, ReadinessState.REFUSING_TRAFFIC);
        HttpResponse<String> refusing = get("/actuator/health/readiness");
        assertThat(refusing.statusCode()).isEqualTo(503);
        assertThat((String) JsonPath.read(refusing.body(), "$.status")).isEqualTo("OUT_OF_SERVICE");

        AvailabilityChangeEvent.publish(events, this, ReadinessState.ACCEPTING_TRAFFIC);
        HttpResponse<String> accepting = get("/actuator/health/readiness");
        assertThat(accepting.statusCode()).isEqualTo(200);
        assertThat((String) JsonPath.read(accepting.body(), "$.status")).isEqualTo("UP");
        assertThat(get("/actuator/health/liveness").statusCode()).isEqualTo(200);
    }

    @Test
    void deliveryStatusEndpointIsServedByTheBootApplication() throws Exception {
        HttpResponse<String> response = get("/api/delivery/status");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat((String) JsonPath.read(response.body(), "$.service")).isEqualTo("catalog-api");
        assertThat((String) JsonPath.read(response.body(), "$.version")).isEqualTo("0.1.0");
        assertThat((String) JsonPath.read(response.body(), "$.readiness")).isEqualTo("ready");
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
