package course.s1_2;

import java.util.Objects;
import java.util.UUID;

/** A typed id: a BookingId can never be passed where a CustomerId is expected. */
public record BookingId(UUID value) {

    public BookingId {
        Objects.requireNonNull(value, "value");
    }

    public static BookingId newId() {
        return new BookingId(UUID.randomUUID());
    }

    public static BookingId parse(String text) {
        return new BookingId(UUID.fromString(text));
    }
}
