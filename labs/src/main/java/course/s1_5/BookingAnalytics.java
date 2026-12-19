package course.s1_5;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.*;

/** Reporting queries over booking history, each one a single stream pipeline. */
public final class BookingAnalytics {
    private BookingAnalytics() {}

    private static final Predicate<BookingRecord> ACTIVE = b -> !b.cancelled();

    /** Revenue per resource, sorted by resource name. groupingBy + a reducing downstream. */
    public static Map<String, BigDecimal> revenueByResource(List<BookingRecord> all) {
        return all.stream()
                .filter(ACTIVE)
                .collect(groupingBy(BookingRecord::resource, TreeMap::new,
                        reducing(BigDecimal.ZERO, BookingRecord::price, BigDecimal::add)));
    }

    /** The n customers who spent the most, highest first. */
    public static List<String> topCustomers(List<BookingRecord> all, int n) {
        Map<String, BigDecimal> spend = all.stream()
                .filter(ACTIVE)
                .collect(toMap(BookingRecord::customer, BookingRecord::price, BigDecimal::add));
        return spend.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(n)
                .map(Map.Entry::getKey)
                .toList();
    }

    /** true -> cancelled count, false -> active count. partitioningBy always has both keys. */
    public static Map<Boolean, Long> cancelledVsActive(List<BookingRecord> all) {
        return all.stream().collect(partitioningBy(BookingRecord::cancelled, counting()));
    }

    /** Which customers used each resource: groupingBy + mapping to a sorted set. */
    public static Map<String, Set<String>> customersByResource(List<BookingRecord> all) {
        return all.stream().collect(groupingBy(BookingRecord::resource, TreeMap::new,
                mapping(BookingRecord::customer, toCollection(TreeSet::new))));
    }

    /** The day with the most active bookings (earliest day wins a tie). */
    public static Optional<LocalDate> busiestDay(List<BookingRecord> all) {
        return all.stream()
                .filter(ACTIVE)
                .collect(groupingBy(BookingRecord::date, TreeMap::new, counting()))
                .entrySet().stream()
                .max(Map.Entry.<LocalDate, Long>comparingByValue()
                        .thenComparing(Map.Entry.<LocalDate, Long>comparingByKey().reversed()))
                .map(Map.Entry::getKey);
    }

    public record PriceRange(BigDecimal min, BigDecimal max) {}

    /** teeing (Java 12): run two collectors over one pass and combine their results. */
    public static PriceRange priceRange(List<BookingRecord> all) {
        return all.stream()
                .map(BookingRecord::price)
                .collect(teeing(
                        minBy(Comparator.<BigDecimal>naturalOrder()),
                        maxBy(Comparator.<BigDecimal>naturalOrder()),
                        (min, max) -> new PriceRange(min.orElseThrow(), max.orElseThrow())));
    }

    /** Average duration per resource in minutes. */
    public static Map<String, Double> averageMinutes(List<BookingRecord> all) {
        return all.stream().filter(ACTIVE)
                .collect(groupingBy(BookingRecord::resource, TreeMap::new, averagingInt(BookingRecord::minutes)));
    }

    /** Comma-separated ids of one customer's cancelled bookings. */
    public static String cancelledIds(List<BookingRecord> all, String customer) {
        return all.stream()
                .filter(b -> b.customer().equals(customer) && b.cancelled())
                .map(BookingRecord::id)
                .collect(Collectors.joining(", ", "[", "]"));
    }
}
