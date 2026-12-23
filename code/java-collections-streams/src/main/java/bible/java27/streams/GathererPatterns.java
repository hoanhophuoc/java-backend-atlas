package bible.java27.streams;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Gatherer;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

/**
 * Final Java 27 Gatherer patterns (JEP 485, final in Java 24).
 */
public final class GathererPatterns {

    private GathererPatterns() {}

    public static List<List<Integer>> fixedWindows(List<Integer> values, int windowSize) {
        return values.stream().gather(Gatherers.windowFixed(windowSize)).toList();
    }

    public static List<List<Integer>> slidingWindows(List<Integer> values, int windowSize) {
        return values.stream().gather(Gatherers.windowSliding(windowSize)).toList();
    }

    public static List<String> foldDigits(List<Integer> values) {
        return values.stream()
                .gather(Gatherers.fold(() -> "", (acc, value) -> acc + value))
                .toList();
    }

    public static List<String> scanDigits(List<Integer> values) {
        return values.stream()
                .gather(Gatherers.scan(() -> "", (acc, value) -> acc + value))
                .toList();
    }

    public static <T, R> List<R> mapConcurrently(List<T> values, int maxConcurrency,
            Function<? super T, ? extends R> mapper) {
        Gatherer<T, ?, R> gatherer = Gatherers.mapConcurrent(maxConcurrency, mapper);
        return values.stream()
                .gather(gatherer)
                .toList();
    }

    public static <T> Gatherer<T, ?, T> distinctAdjacent() {
        final class State {
            T previous;
            boolean hasPrevious;
        }
        return Gatherer.<T, State, T>ofSequential(
                State::new,
                Gatherer.Integrator.ofGreedy((state, element, downstream) -> {
                    if (state.hasPrevious && Objects.equals(state.previous, element)) {
                        return true;
                    }
                    state.previous = element;
                    state.hasPrevious = true;
                    return downstream.push(element);
                }));
    }

    public static Gatherer<String, ?, String> joinWithComma() {
        return Gatherer.<String, StringBuilder, String>ofSequential(
                StringBuilder::new,
                Gatherer.Integrator.ofGreedy((builder, element, downstream) -> {
                    if (!builder.isEmpty()) {
                        builder.append(',');
                    }
                    builder.append(element);
                    return true;
                }),
                (builder, downstream) -> {
                    if (!builder.isEmpty()) {
                        downstream.push(builder.toString());
                    }
                });
    }

    public static List<Integer> windowSums(List<Integer> values, int windowSize) {
        Gatherer<Integer, ?, List<Integer>> windows = Gatherers.windowFixed(windowSize);
        Gatherer<List<Integer>, ?, Integer> sums = Gatherers.fold(
                () -> 0,
                (sum, window) -> sum + window.stream().mapToInt(Integer::intValue).sum());
        return values.stream().gather(windows.andThen(sums)).toList();
    }
}
