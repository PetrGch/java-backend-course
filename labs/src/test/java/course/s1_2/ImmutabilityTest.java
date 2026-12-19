package course.s1_2;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImmutabilityTest {

    static final Instant T0 = Instant.parse("2026-12-19T15:00:00Z");

    @Test
    void bookingKeepsASnapshotOfTheGuestList() {
        List<String> guests = new ArrayList<>(List.of("Ann"));
        Booking b = new Booking(BookingId.newId(), new TimeSlot(T0, T0.plusSeconds(3600)), Money.of("50", "USD"), guests);
        guests.add("Mallory");                                   // caller changes its own list
        assertEquals(List.of("Ann"), b.guests());                // booking is unaffected
        assertThrows(UnsupportedOperationException.class, () -> b.guests().add("Eve"));
    }

    @Test
    void timeSlotValidatesAndDetectsOverlap() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(T0, T0));
        var nine = new TimeSlot(T0, T0.plusSeconds(3600));
        var ten = new TimeSlot(T0.plusSeconds(3600), T0.plusSeconds(7200));
        var half = new TimeSlot(T0.plusSeconds(1800), T0.plusSeconds(5400));
        assertFalse(nine.overlaps(ten));     // touching half-open intervals don't overlap
        assertTrue(nine.overlaps(half));
        assertEquals(3600, nine.duration().toSeconds());
    }

    @Test
    void stringPoolAndIdentity() {
        String a = "booking", b = "booking", c = new String("booking");
        assertSame(a, b);               // literals share one pooled instance
        assertNotSame(a, c);            // new String always creates an object
        assertEquals(a, c);             // ...but equals compares content
        assertSame(a, c.intern());      // intern() returns the pooled instance
    }
}
