package course.s1_6;

// Requires JDK 25: unnamed variables (final in 22) and flexible constructor bodies (final in 25).

import course.s1_2.Money;
import course.s1_6.PaymentState.*;

public final class ModernSyntaxJdk25 {
    private ModernSyntaxJdk25() {}

    /** "_" marks a component we must match but don't use. */
    public static boolean isMoneyHeld(PaymentState state) {
        return switch (state) {
            case Authorized(_, _), Captured(_, _) -> true;
            case Pending _, Refunded _, Failed _ -> false;
        };
    }

    static class Named {
        final String name;
        Named(String name) { this.name = name; }
    }

    /** Flexible constructor bodies: validate and prepare arguments BEFORE calling super(...). */
    static final class ResourceName extends Named {
        ResourceName(String raw) {
            String clean = raw == null ? "" : raw.strip().toLowerCase();
            if (clean.isEmpty()) throw new IllegalArgumentException("resource name is blank");
            super(clean);   // before Java 25, super(...) had to be the first statement
        }
    }

    public static String normalizedName(String raw) {
        return new ResourceName(raw).name;
    }

    public static String moneyLabel(Money m) {
        return switch (m) {
            case Money(var amount, var currency) when amount.signum() == 0 -> "free";
            case Money(var amount, _) -> amount.toPlainString();
        };
    }
}
