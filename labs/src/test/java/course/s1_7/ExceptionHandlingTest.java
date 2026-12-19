package course.s1_7;

import course.s1_2.BookingId;
import course.s1_2.TimeSlot;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ConnectException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionHandlingTest {

    static final Instant T = Instant.parse("2026-12-21T18:00:00Z");

    @Test
    void domainExceptionsMapToHttpResponses() {
        var slot = new TimeSlot(T, T.plusSeconds(3600));
        assertEquals(409, ApiError.from(new BookingException.SlotUnavailable(slot)).status());
        assertEquals("BOOKING_NOT_FOUND", ApiError.from(new BookingException.NotFound(BookingId.newId())).code());
        assertEquals(400, ApiError.from(new IllegalArgumentException("guests must be > 0")).status());

        ApiError unknown = ApiError.from(new NullPointerException("secret internal detail"));
        assertEquals(500, unknown.status());
        assertFalse(unknown.detail().contains("secret"));      // never leak internals to clients
    }

    @Test
    void translationKeepsTheOriginalCause() {
        var client = new PaymentGatewayClient((path, body) -> { throw new ConnectException("connection refused"); });
        var e = assertThrows(BookingException.PaymentDeclined.class, () -> client.charge("b1", "10.00"));
        assertEquals("PAYMENT_DECLINED", e.code());
        assertInstanceOfConnect(e.getCause());
    }

    private static void assertInstanceOfConnect(Throwable cause) {
        assertTrue(cause instanceof ConnectException, "cause was " + cause);
    }

    @Test
    void declinedResponseBecomesADomainException() {
        var client = new PaymentGatewayClient((path, body) -> "DECLINED:insufficient funds");
        var e = assertThrows(BookingException.PaymentDeclined.class, () -> client.charge("b1", "10.00"));
        assertEquals("Payment declined: insufficient funds", e.getMessage());
        assertNull(e.getCause());
    }

    @Test
    void resourcesCloseInReverseOrderEvenOnFailure() {
        List<String> log = new ArrayList<>();
        assertThrows(IllegalStateException.class, () -> Resources.useTwo(log, true, false));
        assertEquals(List.of("open db", "open file", "use db", "use file", "close file", "close db"), log);
    }

    @Test
    void closeFailureIsSuppressedNotLost() {
        List<String> log = new ArrayList<>();
        var e = assertThrows(IllegalStateException.class, () -> Resources.useTwo(log, true, true));
        assertEquals("use failed: file", e.getMessage());                    // the primary error wins
        assertEquals(1, e.getSuppressed().length);                           // the close error is attached
        assertEquals("close failed: file", e.getSuppressed()[0].getMessage());
    }

    @Test
    void returnInFinallySwallowsTheException() {
        assertEquals("finally won", Resources.finallySwallows());            // no exception reaches us
    }

    @Test
    void interruptFlagIsRestored() {
        Thread.currentThread().interrupt();                 // someone asked us to stop
        assertFalse(Resources.sleepRespectingInterrupts(1_000));
        assertTrue(Thread.interrupted(), "flag must still be set"); // interrupted() also clears it
    }

    @Test
    void cheapExceptionsHaveNoStackTrace() {
        var cheap = new Resources.ValidationFailure("bad input");
        assertEquals(0, cheap.getStackTrace().length);
        assertTrue(new IOException("normal").getStackTrace().length > 0);
    }
}
