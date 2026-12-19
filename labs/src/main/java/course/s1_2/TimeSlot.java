package course.s1_2;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** Immutable half-open interval [start, end). Instant is itself immutable. */
public record TimeSlot(Instant start, Instant end) {

    public TimeSlot {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("start must be before end: " + start + " / " + end);
        }
    }

    public Duration duration() {
        return Duration.between(start, end);
    }

    /** Two half-open intervals overlap when each starts before the other ends. */
    public boolean overlaps(TimeSlot other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }
}
