Everything you can throw extends Throwable, which splits into two branches.

Error means the JVM itself is in trouble: OutOfMemoryError, StackOverflowError. Business code shouldn't catch these, because there's usually nothing sensible to do, and the JVM may be in a broken state. Let them propagate; at most, log them at the very top of the application.

Exception splits again. Checked exceptions are every Exception that isn't a RuntimeException: IOException, SQLException, InterruptedException. The compiler forces every caller to either catch them or declare them with throws. They were designed for recoverable conditions outside the program, like a missing file or a network failure.

RuntimeException and its subclasses are unchecked: the compiler doesn't enforce anything. They're used for programming errors, like IllegalArgumentException, IllegalStateException and NullPointerException, and in modern code for most domain failures too. Let's look at why.
