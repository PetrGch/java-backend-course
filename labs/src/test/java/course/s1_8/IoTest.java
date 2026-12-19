package course.s1_8;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InvalidClassException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IoTest {

    static Path tempDir() throws IOException { return Files.createTempDirectory("lab18"); }

    @Test
    void allThreeImportsAgree() throws IOException {
        Path file = tempDir().resolve("bookings.csv");
        CsvGenerator.write(file, 100_000, 42);
        var streaming = CsvImporter.importStreaming(file);
        assertEquals(100_000, streaming.rows());
        assertEquals(0, streaming.badRows());
        assertEquals(streaming, CsvImporter.importWithFilesLines(file));
        assertEquals(100_000, CsvImporter.countWithReadAllLines(file));
    }

    @Test
    void badRowsAreCountedNotFatal() throws IOException {
        Path file = tempDir().resolve("dirty.csv");
        Files.write(file, List.of(CsvGenerator.HEADER, "b1,court-1,ann,2026-12-20,60,40.00",
                "broken line", "b2,studio,bo,2026-12-21,30,abc"), StandardCharsets.UTF_8);
        var stats = CsvImporter.importStreaming(file);
        assertEquals(1, stats.rows());
        assertEquals(2, stats.badRows());
        assertEquals(new BigDecimal("40.00"), stats.revenue());
    }

    @Test
    void wrongCharsetCorruptsText() throws IOException {
        Path file = tempDir().resolve("names.txt");
        Files.writeString(file, "zoë", StandardCharsets.UTF_8);
        assertEquals("zoë", Files.readString(file, StandardCharsets.UTF_8));
        assertEquals("zoÃ«", Files.readString(file, StandardCharsets.ISO_8859_1));   // mojibake
        assertEquals(4, Files.size(file));                                           // ë is 2 bytes in UTF-8
    }

    @Test
    void channelAndMappedCountsMatch() throws IOException {
        Path file = tempDir().resolve("b.csv");
        CsvGenerator.write(file, 25_000, 1);
        assertEquals(25_001, NioTools.countNewlinesWithChannel(file));   // header + rows
        assertEquals(25_001, NioTools.countNewlinesMapped(file));
        Path copy = file.resolveSibling("copy.csv");
        assertEquals(Files.size(file), NioTools.copy(file, copy));
        assertEquals(-1L, Files.mismatch(file, copy));                     // identical content
    }

    @Test
    void missingFileIsAClearException() {
        assertThrows(NoSuchFileException.class, () -> CsvImporter.importStreaming(Path.of("nope.csv")));
    }

    @Test
    void deserializationIsAllowListed() throws Exception {
        var snap = new SafeDeserialization.Snapshot("b1", 3);
        assertEquals(snap, SafeDeserialization.deserializeSnapshot(SafeDeserialization.serialize(snap)));

        byte[] unexpected = SafeDeserialization.serialize(new HashMap<>(java.util.Map.of("k", "v")));
        assertThrows(InvalidClassException.class, () -> SafeDeserialization.deserializeSnapshot(unexpected));
    }
}
