package bible.career.levels;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A running log of verified impact. Entries use STAR fields and link to evidence.
 */
public final class BragDoc {

    private final List<EvidenceItem> entries = new ArrayList<>();

    public void add(EvidenceItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item is required");
        }
        boolean duplicate = entries.stream().anyMatch(existing -> existing.title().equals(item.title()));
        if (duplicate) {
            throw new IllegalArgumentException("duplicate evidence title: " + item.title());
        }
        entries.add(item);
    }

    public List<EvidenceItem> entries() {
        return List.copyOf(entries);
    }

    public Map<Competency, Long> countByCompetency() {
        Map<Competency, Long> counts = new EnumMap<>(Competency.class);
        for (EvidenceItem item : entries) {
            counts.merge(item.competency(), 1L, Long::sum);
        }
        return Map.copyOf(counts);
    }

    public List<Competency> weakestCompetencies(int minimumCount) {
        List<Competency> weak = new ArrayList<>();
        Map<Competency, Long> counts = countByCompetency();
        for (Competency competency : Competency.values()) {
            if (counts.getOrDefault(competency, 0L) < minimumCount) {
                weak.add(competency);
            }
        }
        return weak;
    }
}
