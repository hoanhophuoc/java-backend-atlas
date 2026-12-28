package atlas.observability.jvm;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GcDiagnosticsTest {

    private final GcDiagnostics diagnostics = new GcDiagnostics();

    @Test
    void snapshotReportsCollectorsHeapAndCollectionTotals() {
        GcDiagnostics.GcSnapshot snapshot = diagnostics.snapshot();

        assertThat(snapshot.collectors()).isNotEmpty();
        assertThat(snapshot.heapMaxBytes()).isPositive();
        assertThat(snapshot.heapUsedBytes()).isNotNegative();
        assertThat(snapshot.collectionCount()).isNotNegative();
        assertThat(snapshot.collectionTimeMillis()).isNotNegative();
        assertThat(snapshot.describe())
                .contains("collectors=")
                .contains("heapUsedMB=")
                .contains("heapMaxMB=");
    }

    @Test
    void java27RunsWithG1ByDefault() {
        assertThat(diagnostics.usesG1ByDefault()).isTrue();
        assertThat(diagnostics.snapshot().collectors())
                .anyMatch(name -> name.contains("G1 Young Generation"))
                .anyMatch(name -> name.contains("G1 Old Generation"));
    }

    @Test
    void heapSizingLeavesNativeHeadroomInAContainer() {
        HeapSizing sixty = new HeapSizing(1024, 60.0);
        assertThat(sixty.maxHeapMb()).isEqualTo(614);
        assertThat(sixty.headroomMb()).isEqualTo(410);
        assertThat(sixty.jvmOption()).isEqualTo("-XX:MaxRAMPercentage=60.0");

        HeapSizing seventyFive = new HeapSizing(2048, 75.0);
        assertThat(seventyFive.maxHeapMb()).isEqualTo(1536);
        assertThat(seventyFive.headroomMb()).isEqualTo(512);
    }

    @Test
    void heapSizingRejectsInvalidInputs() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new HeapSizing(0, 60.0))
                .isInstanceOf(IllegalArgumentException.class);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new HeapSizing(512, 0))
                .isInstanceOf(IllegalArgumentException.class);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new HeapSizing(512, 101.0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
