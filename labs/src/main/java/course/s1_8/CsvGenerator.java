package course.s1_8;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/** Writes a large bookings CSV without holding it in memory: one buffered line at a time. */
public final class CsvGenerator {
    private CsvGenerator() {}

    public static final String HEADER = "id,resource,customer,date,minutes,price";

    public static void write(Path file, long rows, long seed) throws IOException {
        Random rnd = new Random(seed);
        String[] resources = {"court-1", "court-2", "studio", "room-a"};
        String[] customers = {"ann", "bo", "cy", "dee", "ed", "fay", "zoë"};   // one non-ASCII name on purpose
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.write(HEADER);
            out.newLine();
            for (long i = 0; i < rows; i++) {
                out.write("b" + i + ',' + resources[rnd.nextInt(4)] + ',' + customers[rnd.nextInt(7)]
                        + ",2026-12-" + (10 + rnd.nextInt(18)) + ',' + 30 * (1 + rnd.nextInt(4))
                        + ',' + (10 + rnd.nextInt(91)) + ".00");
                out.newLine();
            }
        }
    }
}
