package atlas.observability.jvm;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class GcDiagnostics {

    public record GcSnapshot(
            List<String> collectors,
            long heapUsedBytes,
            long heapMaxBytes,
            long collectionCount,
            long collectionTimeMillis) {

        public String describe() {
            return "collectors=%s heapUsedMB=%d heapMaxMB=%d collections=%d pauseMillis=%d".formatted(
                    collectors,
                    heapUsedBytes / (1024 * 1024),
                    heapMaxBytes / (1024 * 1024),
                    collectionCount,
                    collectionTimeMillis);
        }
    }

    public GcSnapshot snapshot() {
        List<String> collectors = ManagementFactory.getGarbageCollectorMXBeans().stream()
                .map(GarbageCollectorMXBean::getName)
                .sorted()
                .toList();
        long collectionCount = ManagementFactory.getGarbageCollectorMXBeans().stream()
                .mapToLong(GarbageCollectorMXBean::getCollectionCount)
                .filter(value -> value >= 0)
                .sum();
        long collectionTime = ManagementFactory.getGarbageCollectorMXBeans().stream()
                .mapToLong(GarbageCollectorMXBean::getCollectionTime)
                .filter(value -> value >= 0)
                .sum();
        MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        return new GcSnapshot(collectors, heap.getUsed(), heap.getMax(), collectionCount, collectionTime);
    }

    public boolean usesG1ByDefault() {
        return snapshot().collectors().stream().anyMatch(name -> name.contains("G1"));
    }
}
