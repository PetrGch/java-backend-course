package course.s1_6;

import course.s1_2.Money;
import course.s1_6.PaymentState.*;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PaymentRulesTest {

    static final Money HUNDRED = Money.of("100.00", "USD");
    static final Instant NOW = Instant.parse("2026-12-21T20:00:00Z");

    @Test
    void labelsUseRecordPatternsAndGuards() {
        assertEquals("Authorized 100.00 USD (A1)", PaymentRules.label(new Authorized(HUNDRED, "A1")));
        assertEquals("Fully refunded", PaymentRules.label(new Refunded(HUNDRED, HUNDRED)));
        assertEquals("Partially refunded 30.00 USD",
                PaymentRules.label(new Refunded(HUNDRED, Money.of("30", "USD"))));
        assertEquals("Failed, will retry: timeout", PaymentRules.label(new Failed("timeout", true)));
        assertEquals("Failed: card declined", PaymentRules.label(new Failed("card declined", false)));
    }

    @Test
    void captureIsAValidTransitionOnlyFromAuthorized() {
        PaymentState captured = PaymentRules.capture(new Authorized(HUNDRED, "A1"), NOW);
        assertEquals(new Captured(HUNDRED, NOW), captured);
        assertSame(captured, PaymentRules.capture(captured, NOW.plusSeconds(60)));   // idempotent
        assertThrows(IllegalStateException.class, () -> PaymentRules.capture(new Pending(HUNDRED), NOW));
        assertThrows(IllegalStateException.class, () -> PaymentRules.capture(new Failed("x", false), NOW));
    }

    @Test
    void feeOnlyForCapturedMoney() {
        assertEquals(Money.of("2.90", "USD"), PaymentRules.fee(new Captured(HUNDRED, NOW)));
        assertEquals(Money.of("0.29", "USD"), PaymentRules.fee(new Captured(Money.of("10.00", "USD"), NOW)));
        assertEquals(Money.of("0", "USD"), PaymentRules.fee(new Pending(HUNDRED)));
    }

    @Test
    void switchExpressionOverEnum() {
        assertEquals(20, PaymentRules.surchargePercent(DayOfWeek.SUNDAY));
        assertEquals(10, PaymentRules.surchargePercent(DayOfWeek.FRIDAY));
        assertEquals(0, PaymentRules.surchargePercent(DayOfWeek.TUESDAY));
    }

    @Test
    void sealedHierarchyIsVisibleThroughReflection() {
        assertTrue(PaymentState.class.isSealed());
        assertEquals(5, PaymentState.class.getPermittedSubclasses().length);
    }
}
