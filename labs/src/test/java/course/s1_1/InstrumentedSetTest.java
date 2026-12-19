package course.s1_1;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InstrumentedSetTest {

    @Test
    void inheritanceDoubleCountsAddAll() {
        var set = new InstrumentedHashSet<String>();
        set.addAll(List.of("a", "b", "c"));
        // We added 3 elements, but HashSet.addAll calls our add() 3 more times.
        assertEquals(6, set.getAddCount());
    }

    @Test
    void compositionCountsCorrectly() {
        var set = new InstrumentedSet<String>(new HashSet<>());
        set.addAll(List.of("a", "b", "c"));
        assertEquals(3, set.getAddCount());
        assertEquals(3, set.size());
    }

    @Test
    void compositionWorksWithAnySetImplementation() {
        var sorted = new InstrumentedSet<Integer>(new TreeSet<>());
        sorted.add(3);
        sorted.addAll(List.of(1, 2));
        assertEquals(3, sorted.getAddCount());
        assertEquals("[1, 2, 3]", sorted.toString());   // TreeSet ordering is kept
    }
}
