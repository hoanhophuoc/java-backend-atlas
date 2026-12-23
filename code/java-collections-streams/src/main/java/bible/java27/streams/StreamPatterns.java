package bible.java25.streams;

import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Final Java 25 Stream patterns: laziness, single-use pipelines, mapMulti,
 * toList, and representative collectors.
 */
public final class StreamPatterns {

    private StreamPatterns() {}

    public static List<Integer> firstSquares(List<Integer> values, int limit) {
        return values.stream()
                .map(value -> value * value)
                .limit(limit)
                .toList();
    }

    public static List<Integer> expandPositiveAndNegative(List<Integer> values) {
        return values.stream()
                .<Integer>mapMulti((value, downstream) -> {
                    if (value > 0) {
                        downstream.accept(value);
                        downstream.accept(-value);
                    } else if (value == 0) {
                        downstream.accept(0);
                    }
                })
                .toList();
    }

    public static Map<Integer, String> uniqueByLength(List<String> words) {
        return words.stream()
                .collect(Collectors.toMap(String::length, word -> word));
    }

    public static Map<Integer, String> joinByLength(List<String> words) {
        return words.stream()
                .collect(Collectors.toMap(
                        String::length,
                        word -> word,
                        (left, right) -> left + "," + right));
    }

    public static Map<Integer, List<String>> groupByLength(List<String> words) {
        return words.stream().collect(Collectors.groupingBy(String::length));
    }

    public static Map<Integer, Long> countByLength(List<String> words) {
        return words.stream()
                .collect(Collectors.groupingBy(String::length, Collectors.counting()));
    }

    public static String summarizeRange(List<Integer> values) {
        return values.stream()
                .collect(Collectors.teeing(
                        Collectors.minBy(Integer::compareTo),
                        Collectors.maxBy(Integer::compareTo),
                        (min, max) -> min.orElseThrow() + ".." + max.orElseThrow()));
    }

    public static String joinWithSeparator(Stream<String> values, String separator) {
        return values.collect(Collector.of(
                StringBuilder::new,
                (builder, value) -> {
                    if (!builder.isEmpty()) {
                        builder.append(separator);
                    }
                    builder.append(value);
                },
                (left, right) -> {
                    if (left.isEmpty()) {
                        return right;
                    }
                    if (right.isEmpty()) {
                        return left;
                    }
                    return left.append(separator).append(right);
                },
                StringBuilder::toString));
    }

    public static List<String> unmodifiableList(Stream<String> values) {
        return values.collect(Collectors.toUnmodifiableList());
    }
}
