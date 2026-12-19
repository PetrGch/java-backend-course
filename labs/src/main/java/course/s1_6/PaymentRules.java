package course.s1_6;

import course.s1_2.Money;
import course.s1_6.PaymentState.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Instant;

/**
 * Business rules written as exhaustive pattern-matching switches (data-oriented
 * programming). There is no "default" branch on purpose: adding a new state
 * makes every switch below a compile error until the rule is decided.
 */
public final class PaymentRules {
    private PaymentRules() {}

    /** Record patterns deconstruct a state; "when" guards refine a case. Order matters. */
    public static String label(PaymentState state) {
        return switch (state) {
            case Pending p -> "Waiting for authorization of " + p.amount();
            case Authorized(Money amount, String code) -> "Authorized " + amount + " (" + code + ")";
            case Captured(Money amount, Instant at) -> "Paid " + amount;
            case Refunded(Money amount, Money refunded) when refunded.equals(amount) -> "Fully refunded";
            case Refunded(Money amount, Money refunded) -> "Partially refunded " + refunded;
            case Failed(String reason, boolean retryable) when retryable -> "Failed, will retry: " + reason;
            case Failed f -> "Failed: " + f.reason();
        };
    }

    /** A state transition. Capturing twice is idempotent: the captured state is returned unchanged. */
    public static PaymentState capture(PaymentState state, Instant now) {
        return switch (state) {
            case Authorized(Money amount, String code) -> new Captured(amount, now);
            case Captured c -> c;
            case Pending p -> throw new IllegalStateException("not authorized yet");
            case Refunded r -> throw new IllegalStateException("already refunded");
            case Failed f -> throw new IllegalStateException("payment failed: " + f.reason());
        };
    }

    /** Processing fee: 2.9% of captured money, rounded half-even to the currency's digits. */
    public static Money fee(PaymentState state) {
        return switch (state) {
            case Captured(Money amount, Instant at) -> percentOf(amount, "0.029");
            case Pending p -> zero(p.amount());
            case Authorized a -> zero(a.amount());
            case Refunded r -> zero(r.amount());
            case Failed f -> Money.of("0", "USD");
        };
    }

    /** A classic switch expression over an enum: arrows, several labels, no fall-through. */
    public static int surchargePercent(DayOfWeek day) {
        return switch (day) {
            case SATURDAY, SUNDAY -> 20;
            case FRIDAY -> {
                int base = 5;
                yield base * 2;          // yield returns a value from a block
            }
            default -> 0;
        };
    }

    private static Money percentOf(Money m, String rate) {
        int digits = m.currency().getDefaultFractionDigits();
        BigDecimal v = m.amount().multiply(new BigDecimal(rate)).setScale(digits, RoundingMode.HALF_EVEN);
        return new Money(v, m.currency());
    }

    private static Money zero(Money like) {
        return new Money(BigDecimal.ZERO, like.currency());
    }
}
