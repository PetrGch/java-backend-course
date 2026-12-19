package course.s1_5;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/** Deterministic sample data: the same seed always produces the same bookings. */
public final class BookingData {
    private BookingData() {}

    static final List<String> RESOURCES = List.of("court-1", "court-2", "studio", "room-a");
    static final List<String> CUSTOMERS = List.of("ann", "bo", "cy", "dee", "ed", "fay");

    public static List<BookingRecord> generate(int count, long seed) {
        Random rnd = new Random(seed);
        LocalDate start = LocalDate.of(2026, 12, 1);
        return IntStream.range(0, count)
                .mapToObj(i -> new BookingRecord(
                        "b" + i,
                        RESOURCES.get(rnd.nextInt(RESOURCES.size())),
                        CUSTOMERS.get(rnd.nextInt(CUSTOMERS.size())),
                        start.plusDays(rnd.nextInt(28)),
                        30 * (1 + rnd.nextInt(4)),                       // 30..120 minutes
                        BigDecimal.valueOf(10 + rnd.nextInt(91)),        // 10..100
                        rnd.nextInt(10) == 0))                           // ~10% cancelled
                .toList();
    }
}
