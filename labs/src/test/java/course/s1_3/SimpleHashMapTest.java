package course.s1_3;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimpleHashMapTest {

    /** Every instance has the same hash code: the worst possible key. */
    record BadKey(int id) {
        @Override public int hashCode() { return 42; }
    }

    @Test
    void putGetReplaceRemove() {
        var map = new SimpleHashMap<String, Integer>();
        assertNull(map.put("a", 1));
        assertEquals(1, map.put("a", 2));          // replace returns the old value
        assertEquals(2, map.get("a"));
        assertNull(map.get("missing"));
        assertEquals(2, map.remove("a"));
        assertEquals(0, map.size());
    }

    @Test
    void supportsNullKey() {
        var map = new SimpleHashMap<String, String>();
        map.put(null, "nothing");
        assertEquals("nothing", map.get(null));
    }

    @Test
    void resizesAtLoadFactorAndKeepsAllEntries() {
        var map = new SimpleHashMap<Integer, Integer>();
        for (int i = 0; i < 13; i++) map.put(i, i * i);   // 13 > 16 * 0.75 = 12
        assertEquals(32, map.capacity());
        assertEquals(1, map.resizes());
        for (int i = 0; i < 13; i++) assertEquals(i * i, map.get(i));
    }

    @Test
    void goodHashCodesGiveShortChains() {
        var map = new SimpleHashMap<Integer, Integer>();
        for (int i = 0; i < 10_000; i++) map.put(i, i);
        assertTrue(map.longestChain() <= 2, "longest chain " + map.longestChain());
    }

    @Test
    void constantHashCodeTurnsTheMapIntoAList() {
        var map = new SimpleHashMap<BadKey, Integer>();
        for (int i = 0; i < 1_000; i++) map.put(new BadKey(i), i);
        assertEquals(1_000, map.longestChain());   // every lookup is now O(n)
        assertEquals(500, map.get(new BadKey(500)));
    }
}
