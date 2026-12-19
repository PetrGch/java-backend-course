package course.s1_4;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResultAndEventBusTest {

    record BookingCreated(String id) {}
    record BookingCancelled(String id) {}

    static Result<Integer, String> parseGuests(String text) {
        try { return Result.ok(Integer.parseInt(text)); }
        catch (NumberFormatException e) { return Result.err("not a number: " + text); }
    }

    static Result<Integer, String> checkLimit(int guests) {
        return guests <= 10 ? Result.ok(guests) : Result.err("too many guests: " + guests);
    }

    @Test
    void resultChainsWithoutExceptions() {
        assertEquals(Result.ok(4), parseGuests("4").flatMap(ResultAndEventBusTest::checkLimit));
        assertEquals(Result.err("too many guests: 12"), parseGuests("12").flatMap(ResultAndEventBusTest::checkLimit));
        assertEquals(Result.err("not a number: x"), parseGuests("x").flatMap(ResultAndEventBusTest::checkLimit));
        assertEquals("4 guests", parseGuests("4").map(n -> n + " guests").orElse("?"));
    }

    @Test
    void eventBusDeliversByTypeToken() {
        var bus = new TypedEventBus();
        List<String> seen = new ArrayList<>();
        bus.subscribe(BookingCreated.class, e -> seen.add("created " + e.id()));
        bus.subscribe(BookingCancelled.class, e -> seen.add("cancelled " + e.id()));
        bus.subscribe(BookingCreated.class, (Object e) -> seen.add("audit " + e));   // Consumer<Object> is fine

        assertEquals(2, bus.publish(BookingCreated.class, new BookingCreated("b1")));
        assertEquals(1, bus.publish(BookingCancelled.class, new BookingCancelled("b1")));
        assertEquals(List.of("created b1", "audit BookingCreated[id=b1]", "cancelled b1"), seen);
    }
}
