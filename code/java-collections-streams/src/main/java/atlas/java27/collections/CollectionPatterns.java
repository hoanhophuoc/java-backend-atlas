package atlas.java27.collections;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedCollection;
import java.util.SequencedMap;
import java.util.SequencedSet;
import java.util.Set;

/**
 * Final Java 27 collections patterns: sequenced collections (JEP 431),
 * unmodifiable factories, copies, and live views.
 */
public final class CollectionPatterns {

    private CollectionPatterns() {}

    public static LinkedHashSet<String> orderedSet(String... elements) {
        return new LinkedHashSet<>(List.of(elements));
    }

    public static LinkedHashMap<String, Integer> orderedMap(String... keys) {
        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], i + 1);
        }
        return map;
    }

    public static void moveToFront(SequencedSet<String> set, String element) {
        set.addFirst(element);
    }

    public static void moveToBack(SequencedSet<String> set, String element) {
        set.addLast(element);
    }

    public static Integer putFirst(SequencedMap<String, Integer> map, String key, int value) {
        return map.putFirst(key, value);
    }

    public static Integer putLast(SequencedMap<String, Integer> map, String key, int value) {
        return map.putLast(key, value);
    }

    public static List<String> reversedView(List<String> source) {
        return source.reversed();
    }

    public static List<String> unmodifiableCopy(List<String> source) {
        return List.copyOf(source);
    }

    public static List<String> unmodifiableView(List<String> source) {
        return Collections.unmodifiableList(source);
    }

    public static List<String> mutableSnapshot(List<String> source) {
        return new ArrayList<>(source);
    }

    public static SequencedCollection<String> unmodifiableSequencedView(SequencedCollection<String> source) {
        return Collections.unmodifiableSequencedCollection(source);
    }

    public static Set<String> unmodifiableSetCopy(Set<String> source) {
        return Set.copyOf(source);
    }

    public static Map<String, Integer> unmodifiableMapCopy(Map<String, Integer> source) {
        return Map.copyOf(source);
    }

    /**
     * Demonstrates that an unmodifiable view protects only its own structure:
     * mutable elements remain mutable through the view.
     */
    public static void mutateFirstElement(List<List<String>> unmodifiableView) {
        unmodifiableView.getFirst().add("mutated");
    }
}
