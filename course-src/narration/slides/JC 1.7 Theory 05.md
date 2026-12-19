The finally block always runs when the try block exits, which makes it great for cleanup and dangerous for anything else.

Look at this method. The try block throws an IllegalStateException, the finally block returns a string, and the caller gets the string. The exception is silently discarded; no log, nothing. The compiler only gives a warning. In the lab you'll prove it with a test.

Three traps to remember. A return in finally discards any exception from try or catch. An exception thrown in finally replaces the original one. And if try returns a value, finally still runs before the method actually returns, and a return in finally overrides that value.

Also know when finally doesn't run: on System dot exit, when the process is killed with kill dash nine or by the container's out-of-memory killer, on power loss, or if the thread never leaves the try block. So never rely on finally for anything that must survive a crash, like committing data; that's what transactions are for.

The rule: finally is for cleanup only, like releasing a lock, clearing a logging context or restoring a flag. No returns and no business logic.
