package bible.java27.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(15)
class StreamPatternsTest {

    @Test
    void intermediateOperationsAreLazyAndLimitShortCircuits() {
        List<Integer> visited = new ArrayList<>();
        Stream<Integer> pipeline = Stream.of(1, 2, 3, 4)
                .map(value -> {
                    visited.add(value);
                    return value * value;
                })
                .limit(2);

        assertTrue(visited.isEmpty());
        assertEquals(List.of(1, 4), pipeline.toList());
        assertEquals(List.of(1, 2), visited);
        assertEquals(List.of(1, 4), StreamPatterns.firstSquares(List.of(1, 2, 3, 4), 2));
    }

    @Test
    void singleUseStreamRejectsSecondTerminalOperation() {
        Stream<String> stream = Stream.of("a", "b");
        assertEquals(List.of("a", "b"), stream.toList());
        assertThrows(IllegalStateException.class, () -> stream.count());
    }

    @Test
    void toListPreservesOrderAndIsUnmodifiable() {
        List<String> list = Stream.of("b", "a", "c").toList();
        assertEquals(List.of("b", "a", "c"), list);
        assertThrows(UnsupportedOperationException.class, () -> list.add("d"));
        assertThrows(UnsupportedOperationException.class, () -> list.set(0, "x"));
    }

    @Test
    void mapMultiExpandsEachElementIntoZeroOrMore() {
        assertEquals(List.of(3, -3, 0),
                StreamPatterns.expandPositiveAndNegative(List.of(3, 0, -4)));
    }

    @Test
    void toMapRejectsDuplicateKeysUnlessMergeFunctionIsSupplied() {
        assertEquals(Map.of(1, "a", 2, "bb"),
                StreamPatterns.uniqueByLength(List.of("a", "bb")));
        assertThrows(IllegalStateException.class,
                () -> StreamPatterns.uniqueByLength(List.of("bb", "cc")));

        Map<Integer, String> joined = StreamPatterns.joinByLength(List.of("bb", "a", "cc"));
        assertEquals("a", joined.get(1));
        assertEquals("bb,cc", joined.get(2));
    }

    @Test
    void groupingBySupportsDefaultListsAndDownstreamCollectors() {
        Map<Integer, List<String>> grouped =
                StreamPatterns.groupByLength(List.of("a", "bb", "c"));
        assertEquals(List.of("a", "c"), grouped.get(1));
        assertEquals(List.of("bb"), grouped.get(2));

        assertEquals(Map.of(1, 2L, 2, 1L),
                StreamPatterns.countByLength(List.of("a", "bb", "c")));
    }

    @Test
    void teeingRunsTwoDownstreamCollectorsAndMergesResults() {
        assertEquals("-2..9", StreamPatterns.summarizeRange(List.of(5, -2, 9)));
        assertThrows(NoSuchElementException.class,
                () -> StreamPatterns.summarizeRange(List.of()));
    }

    @Test
    void customCollectorWorksSequentiallyAndInParallel() {
        List<String> words = List.of("a", "b", "c", "d");
        assertEquals("a|b|c|d", StreamPatterns.joinWithSeparator(words.stream(), "|"));
        assertEquals("a|b|c|d", StreamPatterns.joinWithSeparator(words.parallelStream(), "|"));
    }

    @Test
    void unmodifiableCollectorRejectsNullsAndMutation() {
        List<String> list = StreamPatterns.unmodifiableList(Stream.of("a", "b"));
        assertEquals(List.of("a", "b"), list);
        assertThrows(UnsupportedOperationException.class, () -> list.add("c"));
        assertThrows(NullPointerException.class,
                () -> StreamPatterns.unmodifiableList(Stream.of("a", null)));
    }

    @Test
    void parallelStreamPreservesEncounterOrderForOrderedSources() {
        List<Integer> sequential = IntStream.rangeClosed(1, 200)
                .map(value -> value * 2)
                .boxed()
                .toList();
        List<Integer> parallel = IntStream.rangeClosed(1, 200)
                .parallel()
                .map(value -> value * 2)
                .boxed()
                .toList();
        assertEquals(sequential, parallel);
    }

    @Test
    void concurrentCollectorsProduceConcurrentMaps() {
        ConcurrentMap<Integer, Long> counts = Stream.of("a", "bb", "c")
                .parallel()
                .collect(Collectors.groupingByConcurrent(String::length, Collectors.counting()));
        assertEquals(Map.of(1, 2L, 2, 1L), counts);

        ConcurrentMap<Integer, String> words = Stream.of("a", "bb")
                .parallel()
                .collect(Collectors.toConcurrentMap(String::length, word -> word));
        assertEquals("bb", words.get(2));
    }
}
