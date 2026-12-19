package course.s1_8;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Lower-level NIO: channels, buffers and memory-mapped files. */
public final class NioTools {
    private NioTools() {}

    /** Reads through a channel into one reusable buffer: fill, flip, drain, clear. */
    public static long countNewlinesWithChannel(Path file) throws IOException {
        long count = 0;
        ByteBuffer buf = ByteBuffer.allocateDirect(64 * 1024);    // off-heap, good for I/O
        try (FileChannel ch = FileChannel.open(file, StandardOpenOption.READ)) {
            while (ch.read(buf) != -1) {
                buf.flip();                                       // switch from writing to reading
                while (buf.hasRemaining()) if (buf.get() == '\n') count++;
                buf.clear();                                      // ready to be filled again
            }
        }
        return count;
    }

    /** Maps the file into memory: the OS pages it in on demand, no read() calls. */
    public static long countNewlinesMapped(Path file) throws IOException {
        long count = 0;
        try (FileChannel ch = FileChannel.open(file, StandardOpenOption.READ)) {
            long size = ch.size(), pos = 0;
            while (pos < size) {                                  // a single mapping is limited to 2 GB
                long len = Math.min(size - pos, Integer.MAX_VALUE);
                MappedByteBuffer map = ch.map(FileChannel.MapMode.READ_ONLY, pos, len);
                while (map.hasRemaining()) if (map.get() == '\n') count++;
                pos += len;
            }
        }
        return count;
    }

    /** Stream copy in one call: InputStream.transferTo (Java 9). */
    public static long copy(Path from, Path to) throws IOException {
        try (InputStream in = Files.newInputStream(from);
             OutputStream out = Files.newOutputStream(to)) {
            return in.transferTo(out);
        }
    }
}
