package atlas.observability.jvm;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import jdk.jfr.EventType;
import jdk.jfr.FlightRecorder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JfrRecorderTest {

    @TempDir
    Path tempDir;

    @Test
    void incidentMarkerIsRegisteredAsACustomJfrEvent() {
        new IncidentMarker();
        EventType type = FlightRecorder.getFlightRecorder().getEventTypes().stream()
                .filter(event -> JfrRecorder.MARKER_EVENT.equals(event.getName()))
                .findFirst()
                .orElseThrow();

        assertThat(type.getLabel()).isEqualTo("Incident marker");
    }

    @Test
    void recordsIncidentMarkerAndDiagnosticEventsToAFile() throws Exception {
        Path file = tempDir.resolve("incident.jfr");

        JfrRecorder.Capture capture = JfrRecorder.record(file, "catalog-latency", () -> allocateGarbage(1));

        assertThat(capture.file()).isEqualTo(file);
        assertThat(capture.sizeBytes()).isPositive();
        assertThat(capture.markerEvents()).isEqualTo(1);
        assertThat(capture.gcEvents()).isNotNegative();
        assertThat(Files.exists(file)).isTrue();
        assertThat(JfrRecorder.anyEventContains(file, "catalog-latency")).isTrue();
    }

    @Test
    void redactsSensitiveInitialSystemPropertiesByDefault() throws Exception {
        Path file = tempDir.resolve("redaction.jfr");

        JfrRecorder.record(file, "redaction-check", () -> allocateGarbage(1));

        assertThat(JfrRecorder.hasInitialPropertyKey(file, "db.password")).isTrue();
        assertThat(JfrRecorder.anyEventContains(file, "lab-secret-value")).isFalse();
    }

    private static void allocateGarbage(int megabytes) {
        Random random = new Random(42);
        byte[][] blocks = new byte[megabytes * 4][];
        for (int i = 0; i < blocks.length; i++) {
            blocks[i] = new byte[256 * 1024];
            blocks[i][0] = (byte) random.nextInt();
        }
        assertThat(blocks[0][0]).isNotNull();
    }
}
