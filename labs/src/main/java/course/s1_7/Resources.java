package course.s1_7;

import java.util.List;

/** Small experiments with try-with-resources, finally and interruption. */
public final class Resources {
    private Resources() {}

    /** A resource that records its lifecycle and can fail on close. */
    public static final class Tracked implements AutoCloseable {
        private final String name;
        private final List<String> log;
        private final boolean failOnClose;

        public Tracked(String name, List<String> log, boolean failOnClose) {
            this.name = name; this.log = log; this.failOnClose = failOnClose;
            log.add("open " + name);
        }

        public void use(boolean fail) {
            log.add("use " + name);
            if (fail) throw new IllegalStateException("use failed: " + name);
        }

        @Override
        public void close() {
            log.add("close " + name);
            if (failOnClose) throw new IllegalStateException("close failed: " + name);
        }
    }

    /** Opens two resources; they are closed in REVERSE order, even when use() throws. */
    public static void useTwo(List<String> log, boolean failInBody, boolean failOnClose) {
        try (var db = new Tracked("db", log, false);
             var file = new Tracked("file", log, failOnClose)) {
            db.use(false);
            file.use(failInBody);
        }
    }

    /** BROKEN ON PURPOSE: a return in finally discards the exception from the try block. */
    @SuppressWarnings("finally")
    public static String finallySwallows() {
        try {
            throw new IllegalStateException("this error disappears");
        } finally {
            return "finally won";
        }
    }

    /**
     * InterruptedException means "someone asked this thread to stop". If you
     * can't propagate it, restore the flag so code further up can still see it.
     */
    public static boolean sleepRespectingInterrupts(long millis) {
        try {
            Thread.sleep(millis);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();   // never just swallow it
            return false;
        }
    }

    /** An exception used for expected, frequent outcomes: no stack trace, so it is cheap. */
    public static final class ValidationFailure extends RuntimeException {
        public ValidationFailure(String message) {
            super(message, null, false, false);   // no suppression, no writable stack trace
        }
    }
}
