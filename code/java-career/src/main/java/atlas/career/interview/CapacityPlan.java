package atlas.career.interview;

public record CapacityPlan(
        double averageQps,
        double peakQps,
        double peakWithHeadroomQps,
        double readQps,
        double writeQps,
        double dailyWrites,
        double storageBytes) {

    public double storageGiB() {
        return storageBytes / (1024.0 * 1024.0 * 1024.0);
    }

    public double storageTiB() {
        return storageGiB() / 1024.0;
    }
}
