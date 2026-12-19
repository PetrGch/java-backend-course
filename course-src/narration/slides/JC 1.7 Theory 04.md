Try-with-resources, since Java 7, is the right way to handle anything you must close: database connections, files, streams, locks wrapped in an AutoCloseable.

Everything declared in the parentheses is closed automatically when the block ends, whether it ends normally or by an exception. And resources are closed in reverse order of opening, file first, then db, because later resources often depend on earlier ones. In the lab you'll log the exact sequence.

The subtle part is what happens when both the body and close throw. The exception from the body is the one that propagates, because it's the real cause. The exception from close is attached to it as a suppressed exception; you get it with getSuppressed, and it appears in the stack trace under “Suppressed”. Nothing is lost.

Compare that with the old manual style: try, then finally with close. If close throws in finally, its exception replaces the original one. The log shows “close failed” and hides the real cause. And manual code needs null checks and has to get the order right, which people forget. So: always try-with-resources.
