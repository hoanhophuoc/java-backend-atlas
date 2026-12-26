package bible.observability.jvm;

public record HeapSizing(int containerLimitMb, double maxRamPercentage) {

    public HeapSizing {
        if (containerLimitMb <= 0) {
            throw new IllegalArgumentException("containerLimitMb must be positive");
        }
        if (maxRamPercentage <= 0 || maxRamPercentage > 100) {
            throw new IllegalArgumentException("maxRamPercentage must be in (0, 100]");
        }
    }

    public int maxHeapMb() {
        return (int) Math.floor(containerLimitMb * maxRamPercentage / 100.0);
    }

    public int headroomMb() {
        return containerLimitMb - maxHeapMb();
    }

    public String jvmOption() {
        return "-XX:MaxRAMPercentage=" + maxRamPercentage;
    }
}
