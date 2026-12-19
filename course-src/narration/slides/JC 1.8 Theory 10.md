Here's what to say in an interview. Byte streams are for binary data and readers for text; decorators stack capabilities like buffering and decoding; and the bridge from bytes to characters always needs a charset.

Buffering turns millions of system calls into thousands, and a streaming read loop processes a file of any size in constant memory.

UTF-8 has been the default since Java 18, but always pass the charset explicitly, because the wrong one produces mojibake.

Use Files and Path, close the lazy streams from lines, walk and list, and write to a temporary file then move it atomically.

With buffers, flip to read and clear to refill, and reach for memory mapping and zero-copy only when I/O is the proven bottleneck.

And never deserialize untrusted Java-serialized data: allow-list with ObjectInputFilter if you must, and otherwise use JSON, Protobuf or Avro, with one shared Jackson mapper. Now open the lab: you'll import a CSV of any size with constant memory and measure it.
