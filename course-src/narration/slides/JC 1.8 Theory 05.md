NIO dot 2, since Java 7, is the modern file API: Path for locations and the Files class for operations.

Path dot of builds a path in a platform-independent way, and resolve appends to it. For small files, readString and writeString do the whole job in one line. For large files, newBufferedReader gives you the streaming reader from the previous slides.

Why not the old java dot io dot File? Its methods, like delete or mkdirs, often just return false on failure without saying why. Files throws precise exceptions, like NoSuchFileException or AccessDeniedException, which you can log and handle.

One trap matters in production. Files dot lines, walk and list return lazy streams that keep a file handle open until the stream is closed. A stream doesn't close itself when it's consumed. If you forget try-with-resources, a long-running service leaks file handles until the operating system refuses with “Too many open files”.

And a pattern for safe writes: write to a temporary file, then move it into place with ATOMIC_MOVE. Readers then see either the old file or the complete new one, never a half-written file. Files dot mismatch, from Java 12, compares two files and returns minus one when they're identical; we use it in the lab.
