package bible.java27.collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(15)
class GenericPatternsTest {

    @Test
    void copyIntoReadsProducerAndWritesConsumer() {
        List<Number> numbers = new ArrayList<>();
        GenericPatterns.copyInto(numbers, List.of(1, 2, 3));

        List<Object> objects = new ArrayList<>();
        GenericPatterns.copyInto(objects, List.of("a", "b"));

        assertEquals(List.of(1, 2, 3), numbers);
        assertEquals(List.of("a", "b"), objects);
    }

    @Test
    void boundedTypeParameterUsesComparableSuper() {
        assertEquals("c", GenericPatterns.max(List.of("b", "a", "c")));
        assertEquals(7, GenericPatterns.max(List.of(7, 3, 5)));
    }

    @Test
    void sumReadsNumbersThroughExtendsBoundAndFlattenNestedLists() {
        assertEquals(6.5, GenericPatterns.sumNumbers(List.<Number>of(1, 2.5, 3.0f)), 0.0);
        assertEquals(List.of("a", "b", "c"),
                GenericPatterns.flatten(List.of(List.of("a", "b"), List.of("c"))));
        assertEquals(List.<String>of(),
                GenericPatterns.<String>flatten(List.<List<String>>of()));
    }

    @Test
    void parameterizedListsShareTheSameErasedRuntimeClass() {
        List<String> strings = new ArrayList<>();
        List<Integer> integers = new ArrayList<>();
        assertEquals(strings.getClass(), integers.getClass());
        assertEquals("java.util.ArrayList", strings.getClass().getName());
    }

    @Test
    void maxRejectsEmptyInput() {
        assertThrows(IllegalArgumentException.class,
                () -> GenericPatterns.max(List.<String>of()));
    }
}
