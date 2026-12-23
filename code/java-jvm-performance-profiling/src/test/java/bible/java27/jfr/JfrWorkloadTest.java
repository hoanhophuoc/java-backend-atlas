package bible.java25.jfr;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import jdk.jfr.EventType;
import jdk.jfr.FlightRecorder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JfrWorkloadTest {

    @TempDir
    Path tempDir;

    @Test
    void customEventTypeIsRegisteredWithMetadata() {
        new WorkloadEvent();
        EventType type = FlightRecorder.getFlightRecorder().getEventTypes().stream()
                .filter(t -> JfrWorkload.EVENT_NAME.equals(t.getName()))
                .findFirst()
                .orElseThrow();

        assertEquals("Workload", type.getLabel());
    }

    @Test
    void recordedEventRoundTripsThroughRecordingFile() throws Exception {
        Path file = tempDir.resolve("workload.jfr");

        assertEquals(file, JfrWorkload.record(file, "index-refresh", 42));

        List<JfrWorkload.WorkloadSample> events = JfrWorkload.readAll(file);
        assertEquals(List.of(new JfrWorkload.WorkloadSample("index-refresh", 42)), events);
    }

    @Test
    void streamReceivesCustomEventFromFile() throws Exception {
        Path file = JfrWorkload.record(tempDir.resolve("stream.jfr"), "report", 7);

        assertEquals(
                List.of(new JfrWorkload.WorkloadSample("report", 7)),
                JfrWorkload.stream(file));
    }
}
