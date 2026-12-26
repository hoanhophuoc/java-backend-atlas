package bible.observability.jvm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;

public final class JfrRecorder {

    public static final String MARKER_EVENT = "bible.observability.Incident";
    private static final List<String> INITIAL_VALUE_EVENTS =
            List.of("jdk.InitialSystemProperty", "jdk.InitialEnvironmentVariable");

    public record Capture(Path file, long sizeBytes, int markerEvents, int gcEvents, int initialValueEvents) {
    }

    private JfrRecorder() {
    }

    public static Capture record(Path file, String incident, Runnable workload) throws IOException {
        try (Recording recording = new Recording()) {
            recording.enable(IncidentMarker.class);
            recording.enable("jdk.GarbageCollection");
            recording.enable("jdk.InitialSystemProperty");
            recording.enable("jdk.InitialEnvironmentVariable");
            recording.start();
            workload.run();
            IncidentMarker marker = new IncidentMarker();
            marker.incident = incident;
            marker.step = 1;
            marker.commit();
            recording.stop();
            recording.dump(file);
        }
        List<RecordedEvent> events = RecordingFile.readAllEvents(file);
        int markers = (int) events.stream().filter(event -> MARKER_EVENT.equals(name(event))).count();
        int gcEvents = (int) events.stream().filter(event -> "jdk.GarbageCollection".equals(name(event))).count();
        int initialValues = (int) events.stream().filter(event -> INITIAL_VALUE_EVENTS.contains(name(event))).count();
        return new Capture(file, Files.size(file), markers, gcEvents, initialValues);
    }

    public static boolean anyEventContains(Path file, String text) throws IOException {
        for (RecordedEvent event : RecordingFile.readAllEvents(file)) {
            if (INITIAL_VALUE_EVENTS.contains(name(event))) {
                String value = event.hasField("value") ? event.getString("value") : null;
                if (value != null && value.contains(text)) {
                    return true;
                }
            }
            if (event.toString().contains(text)) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasInitialPropertyKey(Path file, String key) throws IOException {
        return RecordingFile.readAllEvents(file).stream()
                .filter(event -> "jdk.InitialSystemProperty".equals(name(event)))
                .anyMatch(event -> key.equals(event.getString("key")));
    }

    private static String name(RecordedEvent event) {
        return event.getEventType().getName();
    }
}
