Every backend service reads and writes bytes all day: files, network sockets, messages from Kafka, HTTP bodies. This section explains how Java moves those bytes, how it turns them into text and objects, how to process data far larger than your memory, and why Java's built-in serialization is a security risk you should avoid.

We'll go in three parts. Classic I/O: streams and readers, the decorator design, buffering and charsets. NIO dot 2: the Files and Path API, then channels, buffers, memory-mapped files and zero-copy. And objects as bytes: Java serialization and how to make it safe, and JSON with Jackson, which is what you'll actually use.

Java's classic I/O has two families. Byte streams, InputStream and OutputStream, move raw bytes: images, zip files, network protocols, anything binary. Character streams, Reader and Writer, move text. To go from bytes to characters you always need a charset, which tells Java how bytes encode letters.

The classes are designed to be stacked. Look at the picture. FileInputStream reads raw bytes from the operating system. BufferedInputStream wraps it and reads eight kilobytes at a time. InputStreamReader wraps that and decodes bytes into characters using UTF-8. BufferedReader wraps that and adds readLine. Each wrapper adds one capability and delegates everything else to the object inside it. That's the Decorator pattern, the same idea as the ForwardingSet you wrote in 1.1.

In practice you rarely build the stack by hand. Files dot newBufferedReader with a path and UTF-8 gives you exactly this stack in one call, and closing the outer reader closes everything inside it.

Why does buffering matter so much? An unbuffered read can be a system call: the CPU leaves your program, enters the operating system kernel, does the read, and comes back. That round trip costs far more than copying a byte. Reading a hundred-megabyte file one byte at a time means about a hundred million system calls. With an eight-kilobyte buffer it's about twelve thousand eight hundred, and with sixty-four kilobytes about sixteen hundred. Same data, thousands of times fewer trips.

A buffer reads a big block in one call and then serves your small reads from memory. Writing works in reverse: data collects in the buffer and is written in blocks. That's why you must flush or close a writer, otherwise the last partial block never reaches the file. Try-with-resources handles that for you.

And look at the loop on the left. It reads one line, processes it, and forgets it. Only the buffer and the current line are in memory, so it uses constant memory whether the file is ten kilobytes or fifty gigabytes. That's the shape of every large import you'll write, including today's lab.

Text doesn't exist in a file; only bytes do. A charset is the rule that maps characters to bytes and back. UTF-8, the standard today, uses one byte for plain ASCII and two to four bytes for everything else. So “zoë” is four bytes: z, o, and two bytes for e with diaeresis.

Now decode those four bytes with the wrong charset, say ISO-8859-1, which treats every byte as one character. You get “zo”, then two strange characters: A with a tilde and a guillemet. That's called mojibake. And if that corrupted text is saved back, the original is gone for good. In the lab, a test reproduces exactly this.

An important history point: before Java 18, the default charset came from the operating system, often Windows-1252 on Windows, so the same code produced different results on a developer's laptop and on a Linux server. Since Java 18, JEP 400, the default is UTF-8 everywhere.

Still, always pass the charset explicitly, to every reader, writer, getBytes and new String from bytes. Files from partners, legacy systems and old spreadsheet exports are often not UTF-8, and an explicit charset documents what you expect.

NIO dot 2, since Java 7, is the modern file API: Path for locations and the Files class for operations.

Path dot of builds a path in a platform-independent way, and resolve appends to it. For small files, readString and writeString do the whole job in one line. For large files, newBufferedReader gives you the streaming reader from the previous slides.

Why not the old java dot io dot File? Its methods, like delete or mkdirs, often just return false on failure without saying why. Files throws precise exceptions, like NoSuchFileException or AccessDeniedException, which you can log and handle.

One trap matters in production. Files dot lines, walk and list return lazy streams that keep a file handle open until the stream is closed. A stream doesn't close itself when it's consumed. If you forget try-with-resources, a long-running service leaks file handles until the operating system refuses with “Too many open files”.

And a pattern for safe writes: write to a temporary file, then move it into place with ATOMIC_MOVE. Readers then see either the old file or the complete new one, never a half-written file. Files dot mismatch, from Java 12, compares two files and returns minus one when they're identical; we use it in the lab.

Under NIO there are channels and buffers. A channel is a connection to a file or a socket that reads into buffers and writes from them, and socket channels can be non-blocking, multiplexed by a Selector. That's the foundation of Netty, which powers Spring WebFlux in Chapter 11.

A ByteBuffer is a fixed-size block with three markers: capacity, its total size; position, where the next read or write happens; and limit, where the usable data ends. Look at the picture. After channel dot read, the buffer is in writing mode: the data runs from zero to position, and limit equals capacity. To consume the data you call flip, which sets limit to the current position and position back to zero. Now you drain the buffer from zero to limit. Then clear resets it for the next fill. Forgetting flip is the classic NIO bug: you read zero bytes, or garbage.

Buffers come in two kinds. A heap buffer, from allocate, is a normal Java array. A direct buffer, from allocateDirect, lives outside the Java heap, so the operating system can read or write it without copying through an intermediate buffer. Direct buffers are more expensive to create, so allocate them once and reuse them, as the loop does.

Two advanced techniques worth knowing for interviews.

Memory-mapped files. FileChannel dot map makes a file appear as a region of memory. Your code reads it like a buffer, while the operating system loads pages on demand from its page cache. There are no read calls in your code at all. It's excellent for large files that you read randomly or repeatedly, like an index. Two limits: a single mapping can't exceed two gigabytes, which is why the lab maps a big file in chunks, and the mapping is only released when the buffer object is garbage collected, which makes deleting the file on Windows tricky.

Zero-copy transfer. FileChannel dot transferTo with a socket as the target asks the operating system to send the file bytes straight to the network card, using sendfile on Linux, without ever copying them into Java memory. That's one of the main reasons Kafka can serve so many consumers so fast: log segments go from the disk cache to the socket with almost no CPU. At the stream level, InputStream dot transferTo, from Java 9, is the simple way to copy one stream to another.

But keep the order of preference: a buffered streaming reader first, and channels or mapping only when profiling shows that I/O really is your bottleneck.

Java has built-in serialization: ObjectOutputStream turns an object graph into bytes, class names included, and ObjectInputStream rebuilds it. It's convenient, and it's one of the biggest security problems in Java's history.

The core problem: deserialization creates instances of any class named in the byte stream, as long as it's on the classpath. Attackers discovered gadget chains: crafted bytes that, while being deserialized, chain together methods of ordinary library classes until they execute arbitrary commands. The famous case in 2015 used Apache Commons Collections, which was on the classpath of countless servers, and it led to remote code execution in many products.

There are more problems. Deserialized objects are created without calling your constructor, so your validation is bypassed. And versioning through serialVersionUID is fragile.

If legacy code must deserialize, Java 9 added ObjectInputFilter. An allow-list filter like this one accepts only the classes you name and rejects everything else. In the lab, a test shows a HashMap being rejected. One nice detail: records are deserialized through their canonical constructor, so their validation does run.

But the real rule is simple. Never deserialize Java-serialized data from outside your trust boundary. For data that crosses services or is stored, use JSON, Protobuf or Avro, which we'll cover with Kafka in Chapter 12.

In practice, objects become bytes as JSON, and in the Java world that means Jackson. Spring Boot 4 moved to Jackson 3, which lives in a new package, tools dot jackson, and builds mappers through an immutable builder, like JsonMapper dot builder. Its exceptions are unchecked, matching yesterday's advice.

Writing an object is writeValueAsString; reading is readValue with the target class. For a generic type like a list of BookingRecord you pass a TypeReference, the super type token from 1.4. Now you see why it exists.

Three practical points. Creating a mapper is expensive, because it builds and caches serializers, while using one is thread-safe. So build it once and share it; in Spring you inject the auto-configured mapper, so your global settings apply everywhere.

Records map naturally through their components, and java dot time types like Instant and LocalDate are supported out of the box in Jackson 3.

And unknown properties: failing on unknown fields catches typos, but between services it means that when a producer adds a new field, every older consumer breaks. Being a tolerant reader, ignoring unknown fields, is usually the right default between services. We'll come back to schema evolution with Kafka.

Here's what to say in an interview. Byte streams are for binary data and readers for text; decorators stack capabilities like buffering and decoding; and the bridge from bytes to characters always needs a charset.

Buffering turns millions of system calls into thousands, and a streaming read loop processes a file of any size in constant memory.

UTF-8 has been the default since Java 18, but always pass the charset explicitly, because the wrong one produces mojibake.

Use Files and Path, close the lazy streams from lines, walk and list, and write to a temporary file then move it atomically.

With buffers, flip to read and clear to refill, and reach for memory mapping and zero-copy only when I/O is the proven bottleneck.

And never deserialize untrusted Java-serialized data: allow-list with ObjectInputFilter if you must, and otherwise use JSON, Protobuf or Avro, with one shared Jackson mapper. Now open the lab: you'll import a CSV of any size with constant memory and measure it.
