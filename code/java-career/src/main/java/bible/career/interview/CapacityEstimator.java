package bible.career.interview;

/**
 * Deterministic back-of-the-envelope capacity model for interview practice.
 * It makes assumptions explicit; it is not a benchmark or a billing calculator.
 */
public final class CapacityEstimator {

    public CapacityPlan estimate(
            long dailyActiveUsers,
            int requestsPerUserPerDay,
            double peakFactor,
            int readPercent,
            int bytesPerWrite,
            int retentionYears,
            double replicationFactor) {
        if (dailyActiveUsers <= 0) {
            throw new IllegalArgumentException("dailyActiveUsers must be positive");
        }
        if (requestsPerUserPerDay <= 0) {
            throw new IllegalArgumentException("requestsPerUserPerDay must be positive");
        }
        if (peakFactor < 1.0 || peakFactor > 20.0) {
            throw new IllegalArgumentException("peakFactor must be between 1 and 20");
        }
        if (readPercent < 0 || readPercent > 100) {
            throw new IllegalArgumentException("readPercent must be between 0 and 100");
        }
        if (bytesPerWrite <= 0) {
            throw new IllegalArgumentException("bytesPerWrite must be positive");
        }
        if (retentionYears < 1 || retentionYears > 10) {
            throw new IllegalArgumentException("retentionYears must be between 1 and 10");
        }
        if (replicationFactor < 1.0 || replicationFactor > 5.0) {
            throw new IllegalArgumentException("replicationFactor must be between 1 and 5");
        }

        double requestsPerDay = dailyActiveUsers * (double) requestsPerUserPerDay;
        double averageQps = requestsPerDay / 86_400.0;
        double peakQps = averageQps * peakFactor;
        double readQps = peakQps * (readPercent / 100.0);
        double writeQps = peakQps * ((100 - readPercent) / 100.0);
        double dailyWrites = requestsPerDay * ((100 - readPercent) / 100.0);
        double storageBytes = dailyWrites
                * bytesPerWrite
                * 365.0
                * retentionYears
                * replicationFactor;
        double peakWithHeadroom = peakQps * 2.0;
        return new CapacityPlan(
                averageQps,
                peakQps,
                peakWithHeadroom,
                readQps,
                writeQps,
                dailyWrites,
                storageBytes);
    }

    public static String formatGiB(double gib) {
        if (gib < 1.0) {
            return String.format(java.util.Locale.ROOT, "%.1f MiB", gib * 1024.0);
        }
        if (gib < 1024.0) {
            return String.format(java.util.Locale.ROOT, "%.1f GiB", gib);
        }
        return String.format(java.util.Locale.ROOT, "%.2f TiB", gib / 1024.0);
    }
}
