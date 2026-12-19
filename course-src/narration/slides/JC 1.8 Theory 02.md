Java's classic I/O has two families. Byte streams, InputStream and OutputStream, move raw bytes: images, zip files, network protocols, anything binary. Character streams, Reader and Writer, move text. To go from bytes to characters you always need a charset, which tells Java how bytes encode letters.

The classes are designed to be stacked. Look at the picture. FileInputStream reads raw bytes from the operating system. BufferedInputStream wraps it and reads eight kilobytes at a time. InputStreamReader wraps that and decodes bytes into characters using UTF-8. BufferedReader wraps that and adds readLine. Each wrapper adds one capability and delegates everything else to the object inside it. That's the Decorator pattern, the same idea as the ForwardingSet you wrote in 1.1.

In practice you rarely build the stack by hand. Files dot newBufferedReader with a path and UTF-8 gives you exactly this stack in one call, and closing the outer reader closes everything inside it.
