package course.s1_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Three ways to import the same CSV, with very different memory behaviour. */
public final class CsvImporter {
    private CsvImporter() {}

    public record ImportStats(long rows, long badRows, BigDecimal revenue) {
        ImportStats add(BigDecimal price) { return new ImportStats(rows + 1, badRows, revenue.add(price)); }
        ImportStats bad() { return new ImportStats(rows, badRows + 1, revenue); }
    }

    /** STREAMING: memory stays flat no matter how big the file is. */
    public static ImportStats importStreaming(Path file) throws IOException {
        long rows = 0, bad = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            in.readLine();                                  // skip the header
            for (String line; (line = in.readLine()) != null; ) {
                String[] f = line.split(",", -1);
                if (f.length != 6) { bad++; continue; }
                try {
                    revenue = revenue.add(new BigDecimal(f[5]));
                    rows++;
                } catch (NumberFormatException e) {
                    bad++;
                }
            }
        }
        return new ImportStats(rows, bad, revenue);
    }

    /** STREAMING with Files.lines: lazy too, but the Stream MUST be closed (it holds the file open). */
    public static ImportStats importWithFilesLines(Path file) throws IOException {
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return lines.skip(1)
                    .map(l -> l.split(",", -1))
                    .reduce(new ImportStats(0, 0, BigDecimal.ZERO),
                            (s, f) -> f.length == 6 ? s.add(new BigDecimal(f[5])) : s.bad(),
                            (a, b) -> new ImportStats(a.rows() + b.rows(), a.badRows() + b.badRows(),
                                    a.revenue().add(b.revenue())));
        } catch (UncheckedIOException e) {
            throw e.getCause();          // Files.lines wraps read errors; unwrap for callers
        }
    }

    /** ALL AT ONCE: simple, but needs memory for every line of the file. Fine for small files only. */
    public static long countWithReadAllLines(Path file) throws IOException {
        List<String> all = Files.readAllLines(file, StandardCharsets.UTF_8);
        return all.size() - 1;
    }
}
