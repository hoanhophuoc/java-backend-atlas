package atlas.builddelivery.nativeimage;

import java.util.List;

public final class NativeImageAdvisor {

    private NativeImageAdvisor() {
    }

    public record NativeWorkload(
            boolean coldStartCritical,
            boolean scaleToZero,
            boolean cli,
            boolean highPeakThroughput,
            boolean heavyDynamicReflection,
            boolean longRunningServer) {
    }

    public enum RuntimeChoice {
        NATIVE_IMAGE,
        JVM
    }

    public static RuntimeChoice recommend(NativeWorkload workload) {
        if (workload.heavyDynamicReflection() || workload.highPeakThroughput()) {
            return RuntimeChoice.JVM;
        }
        if (workload.coldStartCritical() || workload.scaleToZero() || workload.cli()) {
            return RuntimeChoice.NATIVE_IMAGE;
        }
        return RuntimeChoice.JVM;
    }

    public static List<String> readinessChecks() {
        return List.of(
                "GraalVM 25 or above on the build machine",
                "Spring Boot AOT processed with Boot 4.2.1",
                "RuntimeHintsRegistrar covered by RuntimeHintsPredicates tests",
                "JVM tests remain the main test suite",
                "nativeTest or a native smoke test runs in CI",
                "startup, memory, and throughput measured against the JVM build");
    }
}
