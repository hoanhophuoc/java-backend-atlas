package atlas.java27.jfr;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import jdk.jfr.Recording;
import jdk.jfr.consumer.EventStream;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;

public final class JfrWorkload {

    public static final String EVENT_NAME = "atlas.Workload";

    public record WorkloadSample(String task, int items) {}

    private JfrWorkload() {}

    public static Path record(Path file, String task, int items) throws IOException {
        try (Recording recording = new Recording()) {
            recording.enable(WorkloadEvent.class);
            recording.start();
            WorkloadEvent event = new WorkloadEvent();
            event.task = task;
            event.items = items;
            event.commit();
            recording.stop();
            recording.dump(file);
        }
        return file;
    }

    public static List<WorkloadSample> readAll(Path file) throws IOException {
        return RecordingFile.readAllEvents(file).stream()
                .filter(JfrWorkload::isWorkload)
                .map(JfrWorkload::toSample)
                .toList();
    }

    public static List<WorkloadSample> stream(Path file) throws IOException, InterruptedException {
        List<WorkloadSample> samples = new CopyOnWriteArrayList<>();
        CountDownLatch done = new CountDownLatch(1);
        try (EventStream stream = EventStream.openFile(file)) {
            stream.onEvent(EVENT_NAME, event -> {
                samples.add(toSample(event));
                done.countDown();
                stream.close();
            });
            stream.startAsync();
            if (!done.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting for " + EVENT_NAME);
            }
        }
        return List.copyOf(samples);
    }

    private static boolean isWorkload(RecordedEvent event) {
        return EVENT_NAME.equals(event.getEventType().getName());
    }

    private static WorkloadSample toSample(RecordedEvent event) {
        return new WorkloadSample(event.getString("task"), event.getInt("items"));
    }
}
