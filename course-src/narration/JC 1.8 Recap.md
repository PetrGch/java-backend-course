Before we recap Section 1.7, try to answer three questions out loud. Pulling an answer out of your memory, even a rough one, is what makes it stick. Pause the video whenever you need a moment.

One: Checked or unchecked exceptions: what is the modern default, and why?

Two: What is a suppressed exception?

Three: What must you do when you catch InterruptedException?

Got your answers? Now compare them with the recap.

Quick recap of error handling. Domain and infrastructure failures are unchecked by default and handled at the boundary; checked exceptions only when the direct caller can recover.

Adapters translate low-level exceptions like IOException into domain exceptions and always keep the cause, and one central place maps them to API errors without leaking internals.

Try-with-resources closes in reverse order and keeps close failures as suppressed exceptions, and you never return from a finally block. And when you catch InterruptedException, restore the flag or propagate it.

Today's topic is where exceptions live. Almost every method in java dot io and java dot nio dot file throws IOException, and almost every one opens something that must be closed: a file handle, a channel, a stream of lines. So you'll use yesterday's tools all the time: try-with-resources around every reader, and translation of IOException where it leaves the I/O layer. The Tracked resource from yesterday's lab behaves exactly like a BufferedReader over a file.
