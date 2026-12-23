package bible.java25.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Gatherers;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(15)
class GathererPatternsTest {

    @Test
    void fixedWindowsIncludeSmallerLastWindowAndRejectNonPositiveSize() {
        assertEquals(List.of(List.of(1, 2, 3), List.of(4, 5, 6), List.of(7, 8)),
                GathererPatterns.fixedWindows(List.of(1, 2, 3, 4, 5, 6, 7, 8), 3));
        assertEquals(List.of(), GathererPatterns.fixedWindows(List.of(), 3));
        assertThrows(IllegalArgumentException.class,
                () -> GathererPatterns.fixedWindows(List.of(1), 0));

        List<List<Integer>> windows = GathererPatterns.fixedWindows(List.of(1, 2, 3), 2);
        assertThrows(UnsupportedOperationException.class, () -> windows.getFirst().add(99));
    }

    @Test
    void slidingWindowsOverlapAndShortStreamYieldsOneWindow() {
        assertEquals(List.of(List.of(1, 2), List.of(2, 3), List.of(3, 4)),
                GathererPatterns.slidingWindows(List.of(1, 2, 3, 4), 2));
        assertEquals(List.of(List.of(1, 2)),
                GathererPatterns.slidingWindows(List.of(1, 2), 5));
        assertEquals(List.of(), GathererPatterns.slidingWindows(List.of(), 2));
        assertThrows(IllegalArgumentException.class,
                () -> GathererPatterns.slidingWindows(List.of(1), 0));
    }

    @Test
    void foldEmitsOneAggregateAndScanEmitsEachPrefix() {
        assertEquals(List.of("123"), GathererPatterns.foldDigits(List.of(1, 2, 3)));
        assertEquals(List.of(""), GathererPatterns.foldDigits(List.of()));

        assertEquals(List.of("1", "12", "123"), GathererPatterns.scanDigits(List.of(1, 2, 3)));
        assertEquals(List.of(), GathererPatterns.scanDigits(List.of()));
    }

    @Test
    void mapConcurrentPreservesOrderAndValidatesArguments() {
        assertEquals(List.of("v1", "v2", "v3"),
                GathererPatterns.mapConcurrently(List.of(1, 2, 3), 2, value -> "v" + value));
        assertThrows(IllegalArgumentException.class,
                () -> GathererPatterns.mapConcurrently(List.of(1), 0, value -> value));
        assertThrows(NullPointerException.class,
                () -> GathererPatterns.mapConcurrently(List.of(1), 1,
                        (Function<Integer, Integer>) null));
    }

    @Test
    void customSequentialGathererDropsConsecutiveDuplicates() {
        List<Integer> result = Stream.of(1, 1, 2, 2, 2, 1)
                .gather(GathererPatterns.<Integer>distinctAdjacent())
                .toList();
        assertEquals(List.of(1, 2, 1), result);
    }

    @Test
    void customGathererWithFinisherEmitsNothingForEmptyStream() {
        assertEquals(List.of("a,b,c"),
                Stream.of("a", "b", "c")
                        .gather(GathererPatterns.joinWithComma())
                        .toList());
        assertEquals(List.of(),
                Stream.<String>empty()
                        .gather(GathererPatterns.joinWithComma())
                        .toList());
    }

    @Test
    void andThenCompositionMatchesConsecutiveGatherCalls() {
        var windows = Gatherers.<Integer>windowFixed(2);
        var sums = Gatherers.<List<Integer>, Integer>fold(
                () -> 0,
                (sum, window) -> sum + window.stream().mapToInt(Integer::intValue).sum());

        List<Integer> composed = GathererPatterns.windowSums(List.of(1, 2, 3, 4, 5), 2);
        List<Integer> consecutive = Stream.of(1, 2, 3, 4, 5)
                .gather(windows)
                .gather(sums)
                .toList();

        assertEquals(List.of(15), composed);
        assertEquals(consecutive, composed);
    }

    @Test
    void parallelWindowFixedStillProducesEncounterOrderedWindows() {
        List<List<Integer>> parallel = Stream.of(1, 2, 3, 4, 5, 6)
                .parallel()
                .gather(Gatherers.windowFixed(2))
                .toList();
        assertEquals(List.of(List.of(1, 2), List.of(3, 4), List.of(5, 6)), parallel);
    }
}
