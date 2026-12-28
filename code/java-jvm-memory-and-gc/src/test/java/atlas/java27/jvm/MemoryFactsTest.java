package atlas.java27.jvm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import atlas.java27.jvm.MemoryFacts.HeapSnapshot;
import java.util.List;
import org.junit.jupiter.api.Test;

class MemoryFactsTest {

    @Test
    void garbageCollectorNamesAreNonEmpty() {
        List<String> names = MemoryFacts.garbageCollectorNames();

        assertFalse(names.isEmpty(), "a running JVM exposes at least one garbage collector");
        for (String name : names) {
            assertFalse(name.isBlank(), "collector name must not be blank");
        }
    }

    @Test
    void heapSnapshotIsConsistent() {
        HeapSnapshot snapshot = MemoryFacts.heapSnapshot();

        assertTrue(snapshot.committedHeap() > 0, "committed heap must be positive");
        assertTrue(snapshot.usedHeap() >= 0, "used heap must not be negative");
        if (snapshot.maxHeap() >= 0) {
            assertTrue(snapshot.usedHeap() <= snapshot.maxHeap(),
                    "used heap must not exceed the configured maximum");
            assertTrue(snapshot.committedHeap() <= snapshot.maxHeap(),
                    "committed heap must not exceed the configured maximum");
        } else {
            assertEquals(-1L, snapshot.maxHeap(), "undefined maximum is reported as -1");
        }
    }

    @Test
    void defaultCollectorIsG1InAllEnvironments() {
        List<String> names = MemoryFacts.garbageCollectorNames();

        assertTrue(names.stream().anyMatch(name -> name.startsWith("G1")),
                "Java 27 selects G1 by default when no collector flag is given: " + names);
    }

    @Test
    void memoryPoolsIncludeHeapAndNonHeap() {
        List<String> allPools = MemoryFacts.memoryPoolNames();
        List<String> heapPools = MemoryFacts.heapPoolNames();

        assertFalse(allPools.isEmpty(), "a running JVM exposes memory pools");
        assertFalse(heapPools.isEmpty(), "a running JVM exposes at least one heap pool");
        assertTrue(allPools.containsAll(heapPools), "heap pools must be a subset of all pools");
        assertTrue(allPools.size() > heapPools.size(),
                "a running JVM also exposes non-heap pools (class metadata, code cache, ...)");
    }

    @Test
    void runtimeVersionReportsFeature27() {
        assertEquals(27, Runtime.version().feature(),
                "the module targets the pinned Java 27 toolchain");
    }
}
