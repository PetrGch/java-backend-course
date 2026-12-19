package course.s1_5;

// Requires JDK 24+ (Stream Gatherers, JEP 485). The course baseline is JDK 25.

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Gatherers;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

public final class RollingStatsJdk25 {
    private RollingStatsJdk25() {}

    /** Bookings per day, then a 7-day sliding window: one average per window. */
    public static List<Double> sevenDayAverages(List<BookingRecord> all) {
        Map<LocalDate, Long> perDay = all.stream()
                .collect(groupingBy(BookingRecord::date, TreeMap::new, counting()));
        return perDay.values().stream()
                .gather(Gatherers.windowSliding(7))                 // [d1..d7], [d2..d8], ...
                .map(week -> week.stream().mapToLong(Long::longValue).average().orElse(0))
                .toList();
    }

    /** Running total of revenue in booking order: scan emits every intermediate result. */
    public static List<Integer> runningRevenue(List<Integer> prices) {
        return prices.stream()
                .gather(Gatherers.scan(() -> 0, Integer::sum))
                .toList();
    }
}
