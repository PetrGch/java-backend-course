package course.s1_6;

// Requires JDK 25.

import course.s1_2.Money;
import course.s1_6.PaymentState.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ModernSyntaxJdk25Test {

    @Test
    void unnamedPatterns() {
        assertTrue(ModernSyntaxJdk25.isMoneyHeld(new Captured(Money.of("1", "USD"), Instant.EPOCH)));
        assertFalse(ModernSyntaxJdk25.isMoneyHeld(new Failed("x", false)));
        assertEquals("free", ModernSyntaxJdk25.moneyLabel(Money.of("0", "USD")));
    }

    @Test
    void validationBeforeSuper() {
        assertEquals("court-1", ModernSyntaxJdk25.normalizedName("  Court-1 "));
        assertThrows(IllegalArgumentException.class, () -> ModernSyntaxJdk25.normalizedName("   "));
    }
}
