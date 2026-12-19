package course.s1_8;

import java.io.*;

/**
 * Java serialization reconstructs ANY class named in the byte stream, which is
 * how "gadget chain" attacks work. If you must deserialize, allow-list classes
 * with an ObjectInputFilter. Better: use JSON or Protobuf for data you receive.
 */
public final class SafeDeserialization {
    private SafeDeserialization() {}

    public record Snapshot(String bookingId, int guests) implements Serializable {}

    public static byte[] serialize(Serializable value) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        return bytes.toByteArray();
    }

    /** Only Snapshot (and java.lang basics it needs) may be created; everything else is rejected. */
    public static Snapshot deserializeSnapshot(byte[] data) throws IOException, ClassNotFoundException {
        ObjectInputFilter onlySnapshots = ObjectInputFilter.Config.createFilter(
                "course.s1_8.SafeDeserialization$Snapshot;java.lang.*;!*");
        try (var in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            in.setObjectInputFilter(onlySnapshots);
            return (Snapshot) in.readObject();
        }
    }
}
