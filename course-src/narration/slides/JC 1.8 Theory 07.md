Two advanced techniques worth knowing for interviews.

Memory-mapped files. FileChannel dot map makes a file appear as a region of memory. Your code reads it like a buffer, while the operating system loads pages on demand from its page cache. There are no read calls in your code at all. It's excellent for large files that you read randomly or repeatedly, like an index. Two limits: a single mapping can't exceed two gigabytes, which is why the lab maps a big file in chunks, and the mapping is only released when the buffer object is garbage collected, which makes deleting the file on Windows tricky.

Zero-copy transfer. FileChannel dot transferTo with a socket as the target asks the operating system to send the file bytes straight to the network card, using sendfile on Linux, without ever copying them into Java memory. That's one of the main reasons Kafka can serve so many consumers so fast: log segments go from the disk cache to the socket with almost no CPU. At the stream level, InputStream dot transferTo, from Java 9, is the simple way to copy one stream to another.

But keep the order of preference: a buffered streaming reader first, and channels or mapping only when profiling shows that I/O really is your bottleneck.
