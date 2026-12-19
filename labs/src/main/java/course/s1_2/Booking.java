package course.s1_2;

import java.util.List;
import java.util.Objects;

/**
 * A record is only SHALLOWLY immutable: a List component could still be
 * changed through the caller's reference. List.copyOf makes an unmodifiable
 * snapshot, so the record is deeply immutable.
 */
public record Booking(BookingId id, TimeSlot slot, Money price, List<String> guests) {

    public Booking {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(slot, "slot");
        Objects.requireNonNull(price, "price");
        guests = List.copyOf(guests);   // defensive copy IN; also rejects null elements
    }
    // No defensive copy OUT is needed: the stored list is already unmodifiable.
}
