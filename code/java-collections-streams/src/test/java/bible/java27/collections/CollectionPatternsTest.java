package bible.java27.collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedCollection;
import java.util.SequencedSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(15)
class CollectionPatternsTest {

    @Test
    void linkedHashSetAddFirstAndAddLastRepositionExistingElements() {
        LinkedHashSet<String> set = CollectionPatterns.orderedSet("a", "b", "c");
        CollectionPatterns.moveToFront(set, "c");
        assertEquals(List.of("c", "a", "b"), List.copyOf(set));
        CollectionPatterns.moveToBack(set, "a");
        assertEquals(List.of("c", "b", "a"), List.copyOf(set));
    }

    @Test
    void sortedSetRejectsExplicitPositioning() {
        SequencedSet<String> sorted = new TreeSet<>(List.of("a", "b"));
        assertThrows(UnsupportedOperationException.class,
                () -> CollectionPatterns.moveToFront(sorted, "c"));
        assertThrows(UnsupportedOperationException.class,
                () -> CollectionPatterns.moveToBack(sorted, "c"));
    }

    @Test
    void reversedListViewReflectsSourceChangesAndWritesThrough() {
        ArrayList<String> list = new ArrayList<>(List.of("a", "b", "c"));
        List<String> reversed = CollectionPatterns.reversedView(list);
        assertEquals(List.of("c", "b", "a"), reversed);

        list.add("d");
        assertEquals(List.of("d", "c", "b", "a"), reversed);

        reversed.addFirst("z");
        assertEquals(List.of("a", "b", "c", "d", "z"), list);
    }

    @Test
    void linkedHashMapPutFirstAndPutLastRepositionEntries() {
        LinkedHashMap<String, Integer> map = CollectionPatterns.orderedMap("a", "b", "c");
        assertEquals(3, CollectionPatterns.putFirst(map, "c", 30));
        assertEquals(List.of("c", "a", "b"), List.copyOf(map.keySet()));
        assertEquals(30, map.get("c"));

        assertEquals(1, CollectionPatterns.putLast(map, "a", 10));
        assertEquals(List.of("c", "b", "a"), List.copyOf(map.keySet()));
        assertEquals(10, map.get("a"));

        Map.Entry<String, Integer> first = map.firstEntry();
        assertEquals("c", first.getKey());
        assertThrows(UnsupportedOperationException.class, () -> first.setValue(99));
        assertEquals(30, map.get("c"));
    }

    @Test
    void sortedMapRejectsExplicitPositioning() {
        TreeMap<String, Integer> sorted = new TreeMap<>(Map.of("a", 1, "b", 2));
        assertThrows(UnsupportedOperationException.class,
                () -> CollectionPatterns.putLast(sorted, "c", 3));
    }

    @Test
    void factoriesAreUnmodifiableAndRejectNullsAndDuplicates() {
        List<String> list = List.of("a", "b");
        assertThrows(UnsupportedOperationException.class, () -> list.add("c"));
        assertThrows(NullPointerException.class, () -> List.of("a", null));
        assertThrows(NullPointerException.class, () -> List.copyOf(Arrays.asList("a", null)));

        Set<String> set = Set.of("a", "b");
        assertThrows(UnsupportedOperationException.class, () -> set.add("c"));
        assertThrows(NullPointerException.class, () -> Set.of("a", null));
        assertThrows(IllegalArgumentException.class, () -> Set.of("a", "a"));

        Map<String, Integer> map = Map.of("a", 1);
        assertThrows(UnsupportedOperationException.class, () -> map.put("b", 2));
        assertThrows(NullPointerException.class, () -> Map.of("a", null));
        assertThrows(NullPointerException.class, () -> Map.of(null, 1));
        assertThrows(IllegalArgumentException.class, () -> Map.of("a", 1, "a", 2));
    }

    @Test
    void copyOfIsAnIsolatedSnapshotWhileUnmodifiableViewIsLive() {
        List<String> source = new ArrayList<>(List.of("a"));
        List<String> copy = CollectionPatterns.unmodifiableCopy(source);
        List<String> view = CollectionPatterns.unmodifiableView(source);

        source.add("b");

        assertEquals(List.of("a"), copy);
        assertEquals(List.of("a", "b"), view);
        assertThrows(UnsupportedOperationException.class, () -> copy.add("c"));
        assertThrows(UnsupportedOperationException.class, () -> view.add("c"));
    }

    @Test
    void mutableSnapshotAndSetMapCopies() {
        List<String> original = new ArrayList<>(List.of("a", "b"));
        List<String> mutable = CollectionPatterns.mutableSnapshot(original);
        mutable.add("c");
        assertEquals(List.of("a", "b"), original);

        Set<String> setSource = new LinkedHashSet<>(List.of("x", "y"));
        Set<String> setCopy = CollectionPatterns.unmodifiableSetCopy(setSource);
        setSource.add("z");
        assertEquals(Set.of("x", "y"), setCopy);

        Map<String, Integer> mapSource = new LinkedHashMap<>();
        mapSource.put("a", 1);
        Map<String, Integer> mapCopy = CollectionPatterns.unmodifiableMapCopy(mapSource);
        mapSource.put("b", 2);
        assertEquals(Map.of("a", 1), mapCopy);
    }

    @Test
    void unmodifiableSequencedViewReadsThroughButRejectsMutation() {
        ArrayList<String> source = new ArrayList<>(List.of("a", "b"));
        SequencedCollection<String> view = CollectionPatterns.unmodifiableSequencedView(source);
        source.add("c");

        assertEquals("c", view.getLast());
        assertEquals(List.of("c", "b", "a"), List.copyOf(view.reversed()));
        assertThrows(UnsupportedOperationException.class, () -> view.addFirst("x"));
        assertThrows(UnsupportedOperationException.class, () -> view.reversed().addLast("x"));
    }

    @Test
    void unmodifiableViewDoesNotFreezeMutableElements() {
        List<String> inner = new ArrayList<>(List.of("a"));
        List<List<String>> outer = new ArrayList<>();
        outer.add(inner);
        List<List<String>> view = Collections.unmodifiableList(outer);

        CollectionPatterns.mutateFirstElement(view);

        assertEquals(List.of("a", "mutated"), view.getFirst());
        assertThrows(UnsupportedOperationException.class, () -> view.add(List.of("b")));
    }
}
