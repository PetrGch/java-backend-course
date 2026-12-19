package course.s1_5;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BookingAnalyticsTest {

    static BookingRecord b(String id, String res, String cust, int day, int min, int price, boolean cancelled) {
        return new BookingRecord(id, res, cust, LocalDate.of(2026, 12, day), min, BigDecimal.valueOf(price), cancelled);
    }

    // A tiny hand-made dataset: every expected value can be checked by eye.
    static final List<BookingRecord> DATA = List.of(
            b("b1", "court-1", "ann", 1, 60, 40, false),
            b("b2", "court-1", "bo", 1, 30, 20, false),
            b("b3", "studio", "ann", 2, 90, 70, false),
            b("b4", "studio", "cy", 2, 60, 50, true),      // cancelled
            b("b5", "court-1", "cy", 3, 120, 80, false));

    @Test
    void revenueByResourceIgnoresCancelled() {
        assertEquals(Map.of("court-1", BigDecimal.valueOf(140), "studio", BigDecimal.valueOf(70)),
                BookingAnalytics.revenueByResource(DATA));
    }

    @Test
    void topCustomersBySpend() {
        // ann 110, cy 80 (the cancelled 50 doesn't count), bo 20
        assertEquals(List.of("ann", "cy"), BookingAnalytics.topCustomers(DATA, 2));
    }

    @Test
    void partitioningAlwaysHasBothKeys() {
        Map<Boolean, Long> p = BookingAnalytics.cancelledVsActive(DATA);
        assertEquals(1L, p.get(true));
        assertEquals(4L, p.get(false));
        assertEquals(Map.of(true, 0L, false, 0L), BookingAnalytics.cancelledVsActive(List.of()));
    }

    @Test
    void groupingWithMappingDownstream() {
        assertEquals(Map.of("court-1", Set.of("ann", "bo", "cy"), "studio", Set.of("ann", "cy")),
                BookingAnalytics.customersByResource(DATA));
    }

    @Test
    void busiestDayAndEmptyInput() {
        assertEquals(LocalDate.of(2026, 12, 1), BookingAnalytics.busiestDay(DATA).orElseThrow());
        assertTrue(BookingAnalytics.busiestDay(List.of()).isEmpty());
    }

    @Test
    void teeingAndAveragingAndJoining() {
        assertEquals(new BookingAnalytics.PriceRange(BigDecimal.valueOf(20), BigDecimal.valueOf(80)),
                BookingAnalytics.priceRange(DATA));
        assertEquals(70.0, BookingAnalytics.averageMinutes(DATA).get("court-1"), 0.001);
        assertEquals("[b4]", BookingAnalytics.cancelledIds(DATA, "cy"));
    }

    @Test
    void worksOnALargeGeneratedDataset() {
        List<BookingRecord> big = BookingData.generate(100_000, 42);
        BigDecimal total = BookingAnalytics.revenueByResource(big).values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal direct = big.stream().filter(r -> !r.cancelled()).map(BookingRecord::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(direct, total);
        assertEquals(BookingData.generate(100_000, 42), big);    // deterministic
    }
}
