package course.s1_5;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One row of booking history, used as the dataset for the analytics lab. */
public record BookingRecord(String id, String resource, String customer, LocalDate date,
                            int minutes, BigDecimal price, boolean cancelled) {
}
