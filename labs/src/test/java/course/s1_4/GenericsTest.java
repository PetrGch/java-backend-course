package course.s1_4;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GenericsTest {

    @Test
    void pecsCopyAcceptsWiderDestinations() {
        List<Integer> ints = List.of(1, 2);
        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>();
        Generics.copy(numbers, ints);      // T = Integer, dst is List<? super Integer>
        Generics.copy(objects, ints);
        assertEquals(List.of(1, 2), numbers);
        assertEquals(List.of(1, 2), objects);
    }

    @Test
    void maxWorksThroughASupertypeComparable() {
        // LocalDate implements Comparable<ChronoLocalDate>, not Comparable<LocalDate>.
        // Without "? super T" this call would not compile.
        LocalDate d = Generics.max(List.of(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 19)));
        assertEquals(LocalDate.of(2026, 12, 19), d);
    }

    @Test
    void sumReadsAnyNumberList() {
        assertEquals(6.0, Generics.sum(List.of(1, 2, 3)), 0.0001);
        assertEquals(1.5, Generics.sum(List.of(new BigDecimal("1.25"), new BigDecimal("0.25"))), 0.0001);
    }

    @Test
    void arraysAreCovariantAndFailAtRuntime() {
        Object[] objects = new String[1];          // compiles: String[] is an Object[]
        assertThrows(ArrayStoreException.class, () -> objects[0] = 42);
        // The generic version, List<Object> objs = new ArrayList<String>(), does not compile at all.
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void rawTypesMoveTheFailureFarAway() {
        List<String> names = new ArrayList<>();
        List raw = names;                          // raw type: generic checks switched off
        raw.add(42);                               // no error here...
        assertThrows(ClassCastException.class, () -> {
            String first = names.get(0);           // ...the cast the compiler inserted fails here
        });
    }

    @Test
    void erasureMeansOneClassAtRuntime() {
        assertSame(new ArrayList<String>().getClass(), new ArrayList<Integer>().getClass());
    }
}
