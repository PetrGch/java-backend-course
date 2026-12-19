package course.s1_6;

import course.s1_2.Money;

import java.time.Instant;

/**
 * Every state a payment can be in. "sealed" closes the hierarchy: these five
 * records are the only implementations, so a switch over PaymentState can be
 * checked for exhaustiveness by the compiler. The records are nested in the
 * same file, so the permits clause could even be left out (it is inferred).
 */
public sealed interface PaymentState
        permits PaymentState.Pending, PaymentState.Authorized, PaymentState.Captured,
                PaymentState.Refunded, PaymentState.Failed {

    record Pending(Money amount) implements PaymentState {}

    record Authorized(Money amount, String authCode) implements PaymentState {}

    record Captured(Money amount, Instant at) implements PaymentState {}

    record Refunded(Money amount, Money refunded) implements PaymentState {}

    record Failed(String reason, boolean retryable) implements PaymentState {}
}
