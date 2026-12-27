package bible.career.learning;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * A low-noise release watch: a small set of primary feeds with explicit cadences.
 */
public final class ReleaseWatch {

    private static final int MAX_FEEDS = 5;
    private final List<ReleaseWatchItem> items = new ArrayList<>();

    public void add(ReleaseWatchItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item is required");
        }
        if (items.size() >= MAX_FEEDS) {
            throw new IllegalArgumentException("release watch supports at most " + MAX_FEEDS + " feeds");
        }
        boolean duplicate = items.stream().anyMatch(existing -> existing.name().equalsIgnoreCase(item.name()));
        if (duplicate) {
            throw new IllegalArgumentException("duplicate feed: " + item.name());
        }
        items.add(item);
    }

    public List<ReleaseWatchItem> items() {
        return List.copyOf(items);
    }

    public List<ReleaseWatchItem> due(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("today is required");
        }
        return items.stream().filter(item -> !item.nextCheck().isAfter(today)).toList();
    }
}
