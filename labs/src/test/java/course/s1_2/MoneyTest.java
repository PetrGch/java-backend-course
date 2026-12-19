package course.s1_2;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void sameValueWithDifferentScaleIsEqual() {
        Money a = Money.of("10", "USD");
        Money b = Money.of("10.00", "USD");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(1, new HashSet<>(Set.of(a)).size());
    }

    @Test
    void equalsContract() {
        Money x = Money.of("5", "EUR"), y = Money.of("5.00", "EUR"), z = Money.of("5.0", "EUR");
        assertEquals(x, x);                                     // reflexive
        assertTrue(x.equals(y) && y.equals(x));                 // symmetric
        assertTrue(x.equals(y) && y.equals(z) && x.equals(z));  // transitive
        assertFalse(x.equals(null));                            // null
        assertNotEquals(Money.of("5", "EUR"), Money.of("5", "USD"));
    }

    @Test
    void rejectsMoreDecimalsThanTheCurrencyAllows() {
        assertThrows(ArithmeticException.class, () -> Money.of("10.001", "USD"));
        assertEquals("1000 JPY", Money.of("1000", "JPY").toString());   // yen has no cents
    }

    @Test
    void cannotMixCurrencies() {
        assertThrows(IllegalArgumentException.class,
                () -> Money.of("1", "USD").plus(Money.of("1", "EUR")));
        assertEquals(Money.of("3.50", "USD"), Money.of("1.25", "USD").plus(Money.of("2.25", "USD")));
    }
}
