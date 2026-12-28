package atlas.career.learning;

import java.time.LocalDate;

public record ReleaseWatchItem(
        String name,
        String url,
        WatchCadence cadence,
        LocalDate lastChecked) {

    public ReleaseWatchItem {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (url == null || !url.startsWith("https://")) {
            throw new IllegalArgumentException("url must start with https://");
        }
        if (cadence == null) {
            throw new IllegalArgumentException("cadence is required");
        }
        if (lastChecked == null) {
            throw new IllegalArgumentException("lastChecked is required");
        }
    }

    public LocalDate nextCheck() {
        return lastChecked.plusDays(cadence.days());
    }
}
