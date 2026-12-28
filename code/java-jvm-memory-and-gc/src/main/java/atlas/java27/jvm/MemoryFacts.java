package atlas.java27.jvm;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.lang.management.MemoryUsage;
import java.util.List;

/**
 * Deterministic facts about the running JVM's memory and garbage collectors,
 * read through the standard {@code java.lang.management} MXBeans.
 *
 * <p>No method forces a collection or measures elapsed time.
 */
public final class MemoryFacts {

    private MemoryFacts() {
    }

    /** Snapshot of heap usage in bytes; {@code maxHeap} is -1 when undefined. */
    public record HeapSnapshot(long usedHeap, long committedHeap, long maxHeap) {
    }

    /** Names of the garbage collectors configured on this JVM, in MXBean order. */
    public static List<String> garbageCollectorNames() {
        return ManagementFactory.getGarbageCollectorMXBeans().stream()
                .map(GarbageCollectorMXBean::getName)
                .toList();
    }

    /** Current heap usage including whatever the last collection left behind. */
    public static HeapSnapshot heapSnapshot() {
        MemoryUsage usage = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        return new HeapSnapshot(usage.getUsed(), usage.getCommitted(), usage.getMax());
    }

    /** Names of every memory pool reported by this JVM. */
    public static List<String> memoryPoolNames() {
        return ManagementFactory.getMemoryPoolMXBeans().stream()
                .map(MemoryPoolMXBean::getName)
                .toList();
    }

    /** Names of the memory pools whose type is {@link MemoryType#HEAP}. */
    public static List<String> heapPoolNames() {
        return ManagementFactory.getMemoryPoolMXBeans().stream()
                .filter(pool -> pool.getType() == MemoryType.HEAP)
                .map(MemoryPoolMXBean::getName)
                .toList();
    }
}
