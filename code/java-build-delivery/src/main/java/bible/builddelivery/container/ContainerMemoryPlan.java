package bible.builddelivery.container;

import java.util.ArrayList;
import java.util.List;

public record ContainerMemoryPlan(long limitMiB, int maxRamPercentage, long heapMiB, long headroomMiB) {

    public static ContainerMemoryPlan of(long limitMiB, int maxRamPercentage) {
        if (limitMiB <= 0) {
            throw new IllegalArgumentException("limitMiB must be positive");
        }
        if (maxRamPercentage < 25 || maxRamPercentage > 90) {
            throw new IllegalArgumentException("maxRamPercentage must be between 25 and 90");
        }
        long heap = Math.round(limitMiB * (maxRamPercentage / 100.0));
        return new ContainerMemoryPlan(limitMiB, maxRamPercentage, heap, limitMiB - heap);
    }

    public static List<String> validate(long limitMiB, int maxRamPercentage) {
        ContainerMemoryPlan plan = of(limitMiB, maxRamPercentage);
        List<String> findings = new ArrayList<>();
        long minimumHeadroom = Math.max(128, Math.round(limitMiB * 0.20));
        if (plan.headroomMiB() < minimumHeadroom) {
            findings.add("headroom " + plan.headroomMiB() + " MiB is below " + minimumHeadroom + " MiB");
        }
        if (plan.heapMiB() >= limitMiB) {
            findings.add("heap must leave room for metaspace, code cache, and threads");
        }
        return findings;
    }
}
