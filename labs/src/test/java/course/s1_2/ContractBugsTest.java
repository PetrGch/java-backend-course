package course.s1_2;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ContractBugsTest {

    @Test
    void equalsWithoutHashCodeBreaksHashSet() {
        Set<BrokenPoint> set = new HashSet<>();
        set.add(new BrokenPoint(1, 2));
        assertTrue(new BrokenPoint(1, 2).equals(new BrokenPoint(1, 2)));
        // Equal objects, different identity hash codes -> looked up in the wrong bucket.
        assertFalse(set.contains(new BrokenPoint(1, 2)));
    }

    @Test
    void mutatingAKeyLosesTheEntry() {
        Map<MutableKey, String> map = new HashMap<>();
        MutableKey key = new MutableKey("alice");
        map.put(key, "booking-1");
        key.rename("bob");                         // hashCode changes
        assertNull(map.get(key));                  // searched in the new bucket: not found
        assertEquals(1, map.size());               // ...but the entry is still inside
    }

    @Test
    void bigDecimalEqualsIsNotConsistentWithCompareTo() {
        BigDecimal one = new BigDecimal("1.0"), oneOO = new BigDecimal("1.00");
        assertNotEquals(one, oneOO);               // equals compares scale too
        assertEquals(0, one.compareTo(oneOO));     // compareTo compares value only
        assertEquals(2, new HashSet<>(List.of(one, oneOO)).size());   // uses equals
        assertEquals(1, new TreeSet<>(List.of(one, oneOO)).size());   // uses compareTo
    }

    @Test
    void comparatorChainsSortByTwoKeys() {
        record Guest(String last, String first) {}
        var guests = new ArrayList<>(List.of(new Guest("Lee", "Ann"), new Guest("Kim", "Bo"), new Guest("Lee", "Al")));
        guests.sort(Comparator.comparing(Guest::last).thenComparing(Guest::first));
        assertEquals(List.of(new Guest("Kim", "Bo"), new Guest("Lee", "Al"), new Guest("Lee", "Ann")), guests);
    }
}
