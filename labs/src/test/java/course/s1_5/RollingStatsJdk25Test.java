package course.s1_5;

// Requires JDK 24+ (Stream Gatherers).

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RollingStatsJdk25Test {

    @Test
    void scanEmitsEveryRunningTotal() {
        assertEquals(List.of(10, 30, 60), RollingStatsJdk25.runningRevenue(List.of(10, 20, 30)));
    }

    @Test
    void slidingWindowsOverTwentyEightDays() {
        List<BookingRecord> data = BookingData.generate(5_000, 7);
        // 28 days of data -> 28 - 7 + 1 = 22 seven-day windows
        assertEquals(22, RollingStatsJdk25.sevenDayAverages(data).size());
    }
}
