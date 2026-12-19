package course.s1_8;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Run from the IDE or the command line to see memory behaviour on a big file:
 *   java -Xmx64m -cp target/classes course.s1_8.ImportBenchmark 10000000
 * (10 million rows is roughly 500 MB of CSV.)
 */
public final class ImportBenchmark {
    public static void main(String[] args) throws Exception {
        long rows = args.length > 0 ? Long.parseLong(args[0]) : 1_000_000;
        Path file = Path.of("target", "bookings-" + rows + ".csv");
        if (Files.notExists(file)) {
            long t0 = System.nanoTime();
            CsvGenerator.write(file, rows, 42);
            System.out.printf("generated %,d rows, %,d MB in %d ms%n", rows,
                    Files.size(file) >> 20, (System.nanoTime() - t0) / 1_000_000);
        }
        long t0 = System.nanoTime();
        var stats = CsvImporter.importStreaming(file);
        long ms = (System.nanoTime() - t0) / 1_000_000;
        var rt = Runtime.getRuntime();
        System.out.printf("streaming: %,d rows, revenue %s, %d ms, %.0f MB/s, heap used %d MB of max %d MB%n",
                stats.rows(), stats.revenue(), ms, (Files.size(file) / 1e6) / (ms / 1000.0),
                (rt.totalMemory() - rt.freeMemory()) >> 20, rt.maxMemory() >> 20);

        System.out.println("now readAllLines (expect OutOfMemoryError with -Xmx64m on a big file)...");
        System.out.println("rows: " + CsvImporter.countWithReadAllLines(file));
    }
}
