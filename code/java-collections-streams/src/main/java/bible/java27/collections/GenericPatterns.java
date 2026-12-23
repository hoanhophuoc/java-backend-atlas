package bible.java25.collections;

import java.util.ArrayList;
import java.util.List;

/**
 * Generics patterns: PECS wildcards, bounded type parameters, and type erasure.
 */
public final class GenericPatterns {

    private GenericPatterns() {}

    /** Producer extends, consumer super: reads T from source and writes T into destination. */
    public static <T> void copyInto(List<? super T> destination, List<? extends T> source) {
        for (T element : source) {
            destination.add(element);
        }
    }

    public static <T extends Comparable<? super T>> T max(List<? extends T> values) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("values must not be empty");
        }
        T best = values.getFirst();
        for (T value : values) {
            if (value.compareTo(best) > 0) {
                best = value;
            }
        }
        return best;
    }

    public static double sumNumbers(List<? extends Number> numbers) {
        double total = 0.0;
        for (Number number : numbers) {
            total += number.doubleValue();
        }
        return total;
    }

    public static <T> List<T> flatten(List<? extends List<? extends T>> nested) {
        List<T> result = new ArrayList<>();
        for (List<? extends T> inner : nested) {
            result.addAll(inner);
        }
        return List.copyOf(result);
    }
}
