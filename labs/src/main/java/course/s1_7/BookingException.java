package course.s1_7;

import course.s1_2.BookingId;
import course.s1_2.TimeSlot;

/**
 * Root of the booking domain's exceptions. Unchecked: callers rarely can
 * recover locally, so the exception travels to one place (the API layer)
 * that turns it into a response. Sealed (1.6): the translator below can
 * handle every case exhaustively.
 */
public abstract sealed class BookingException extends RuntimeException
        permits BookingException.SlotUnavailable, BookingException.NotFound, BookingException.PaymentDeclined {

    private final String code;

    protected BookingException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /** A stable, machine-readable code that clients can rely on (unlike the message). */
    public String code() { return code; }

    public static final class SlotUnavailable extends BookingException {
        private final transient TimeSlot slot;
        public SlotUnavailable(TimeSlot slot) {
            super("SLOT_UNAVAILABLE", "Slot " + slot.start() + " is already booked", null);
            this.slot = slot;
        }
        public TimeSlot slot() { return slot; }
    }

    public static final class NotFound extends BookingException {
        public NotFound(BookingId id) {
            super("BOOKING_NOT_FOUND", "No booking " + id.value(), null);
        }
    }

    public static final class PaymentDeclined extends BookingException {
        public PaymentDeclined(String reason, Throwable cause) {
            super("PAYMENT_DECLINED", "Payment declined: " + reason, cause);   // keep the cause!
        }
    }
}
