package course.s1_3;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CollectionsBehaviourTest {

    @Test
    void lruCacheEvictsTheLeastRecentlyUsed() {
        var cache = new LruCache<String, String>(2);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.get("a");                 // touch a: b is now least recently used
        cache.put("c", "C");            // evicts b
        assertEquals(Set.of("a", "c"), cache.keySet());
        assertEquals(List.of("a", "c"), new ArrayList<>(cache.keySet()));   // order = recency
    }

    @Test
    void removingInsideForEachFailsFast() {
        List<Integer> ids = new ArrayList<>(List.of(1, 2, 3, 4));
        assertThrows(ConcurrentModificationException.class, () -> {
            for (Integer id : ids) {
                if (id == 2) ids.remove(id);
            }
        });
    }

    @Test
    void removeIfIsTheSafeWay() {
        List<Integer> ids = new ArrayList<>(List.of(1, 2, 3, 4));
        ids.removeIf(id -> id % 2 == 0);
        assertEquals(List.of(1, 3), ids);
    }

    @Test
    void immutableFactoriesVersusViews() {
        List<String> source = new ArrayList<>(List.of("x"));
        List<String> view = Collections.unmodifiableList(source);
        List<String> copy = List.copyOf(source);
        source.add("y");
        assertEquals(List.of("x", "y"), view);       // a view follows its source
        assertEquals(List.of("x"), copy);            // a copy does not
        assertThrows(UnsupportedOperationException.class, () -> copy.add("z"));
        assertThrows(NullPointerException.class, () -> List.of("a", null));   // no nulls allowed
    }

    @Test
    void sequencedCollectionsJava21() {
        List<String> list = new ArrayList<>(List.of("b", "c"));
        list.addFirst("a");
        assertEquals("a", list.getFirst());
        assertEquals("c", list.getLast());
        assertEquals(List.of("c", "b", "a"), list.reversed());

        LinkedHashMap<String, Integer> m = new LinkedHashMap<>();
        m.put("one", 1); m.put("two", 2);
        assertEquals("one", m.firstEntry().getKey());
        assertEquals("two", m.lastEntry().getKey());
    }

    @Test
    void treeMapNavigation() {
        TreeMap<Integer, String> slotsByHour = new TreeMap<>(Map.of(9, "free", 11, "booked", 14, "free"));
        assertEquals(11, slotsByHour.ceilingKey(10));   // first slot at or after 10
        assertEquals(9, slotsByHour.floorKey(10));      // last slot at or before 10
        assertEquals(Set.of(11, 14), slotsByHour.tailMap(11, true).keySet());
    }

    @Test
    void priorityQueueIsAHeapNotASortedList() {
        var pq = new PriorityQueue<>(List.of(5, 1, 4, 2, 3));
        assertEquals(1, pq.peek());                     // smallest at the head
        List<Integer> polled = new ArrayList<>();
        while (!pq.isEmpty()) polled.add(pq.poll());
        assertEquals(List.of(1, 2, 3, 4, 5), polled);   // poll() order is sorted...
        // ...but iterating a PriorityQueue (or printing it) is NOT in sorted order.
    }
}
