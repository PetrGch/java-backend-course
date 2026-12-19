package course.s1_5;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class StreamMechanicsTest {

    @Test
    void nothingRunsWithoutATerminalOperation() {
        List<String> log = new ArrayList<>();
        Stream<Integer> s = Stream.of(1, 2, 3).peek(i -> log.add("saw " + i));
        assertTrue(log.isEmpty());                 // lazy: only a recipe so far
        s.toList();
        assertEquals(3, log.size());
    }

    @Test
    void elementsFlowOneByOneAndShortCircuit() {
        List<String> log = new ArrayList<>();
        Optional<Integer> firstBig = Stream.of(1, 5, 12, 7, 30)
                .peek(i -> log.add("filter " + i))
                .filter(i -> i > 10)
                .peek(i -> log.add("map " + i))
                .map(i -> i * 2)
                .findFirst();
        assertEquals(24, firstBig.orElseThrow());
        // Vertical, element by element, and it stops at 12: 7 and 30 are never touched.
        assertEquals(List.of("filter 1", "filter 5", "filter 12", "map 12"), log);
    }

    @Test
    void aStreamCanBeConsumedOnce() {
        Stream<String> s = Stream.of("a");
        s.count();
        assertThrows(IllegalStateException.class, s::count);
    }

    @Test
    void toMapFailsOnDuplicateKeysUnlessYouMerge() {
        List<String> names = List.of("ann", "amy", "bo");
        assertThrows(IllegalStateException.class,
                () -> names.stream().collect(Collectors.toMap(n -> n.charAt(0), n -> n)));
        Map<Character, String> merged = names.stream()
                .collect(Collectors.toMap(n -> n.charAt(0), n -> n, (a, b) -> a + "," + b));
        assertEquals("ann,amy", merged.get('a'));
    }

    @Test
    void flatMapFlattensNestedStructures() {
        record Order(List<String> items) {}
        List<Order> orders = List.of(new Order(List.of("x", "y")), new Order(List.of("z")));
        assertEquals(List.of("x", "y", "z"), orders.stream().flatMap(o -> o.items().stream()).toList());
    }

    @Test
    void optionalIsForReturnValues() {
        Optional<String> none = Optional.empty();
        assertEquals("guest", none.map(String::toUpperCase).orElse("guest"));
        assertEquals("ANN", Optional.of("ann").map(String::toUpperCase).orElseGet(() -> "never called"));
        assertThrows(java.util.NoSuchElementException.class, none::orElseThrow);
    }
}
