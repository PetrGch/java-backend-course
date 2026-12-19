When something breaks in production, you usually start from an exception and its stack trace in the logs. So the way a codebase throws, wraps and reports failures decides whether you find the cause in five minutes or in five hours. That's why interviewers ask about error handling: they want to see design, not just try and catch.

We'll go in three parts. The model: the Throwable hierarchy, checked versus unchecked exceptions, try-with-resources and the traps in finally. Design: a domain exception hierarchy, translating exceptions across layers, and turning them into API error responses. And judgment: the common anti-patterns, handling interruption, when errors as values are better, and what exceptions cost.

Everything you can throw extends Throwable, which splits into two branches.

Error means the JVM itself is in trouble: OutOfMemoryError, StackOverflowError. Business code shouldn't catch these, because there's usually nothing sensible to do, and the JVM may be in a broken state. Let them propagate; at most, log them at the very top of the application.

Exception splits again. Checked exceptions are every Exception that isn't a RuntimeException: IOException, SQLException, InterruptedException. The compiler forces every caller to either catch them or declare them with throws. They were designed for recoverable conditions outside the program, like a missing file or a network failure.

RuntimeException and its subclasses are unchecked: the compiler doesn't enforce anything. They're used for programming errors, like IllegalArgumentException, IllegalStateException and NullPointerException, and in modern code for most domain failures too. Let's look at why.

Checked versus unchecked is a real debate, and interviewers like to hear a reasoned position.

The case for checked exceptions: the method signature documents the failure, and the compiler guarantees someone deals with it. That's genuinely useful when the immediate caller can recover: if a file isn't found, ask the user for another file; if a host is down, try the next host.

The case for unchecked: in a backend, most callers can't recover locally. A repository can't fix a database outage, and neither can the service above it. They just pass the failure up. With checked exceptions, every layer then needs a throws clause, they don't work inside lambdas and streams because functional interfaces don't declare them, and they tempt developers into empty catch blocks just to make code compile, which is the worst outcome of all.

So the practical rule most modern teams follow: domain and infrastructure failures are unchecked, and they're handled in one place, at the boundary, like the REST API layer or a message listener. Use checked exceptions only when the direct caller can and should act. Frameworks agree: Spring translates SQLException into its unchecked DataAccessException hierarchy, and Kotlin dropped checked exceptions entirely.

Try-with-resources, since Java 7, is the right way to handle anything you must close: database connections, files, streams, locks wrapped in an AutoCloseable.

Everything declared in the parentheses is closed automatically when the block ends, whether it ends normally or by an exception. And resources are closed in reverse order of opening, file first, then db, because later resources often depend on earlier ones. In the lab you'll log the exact sequence.

The subtle part is what happens when both the body and close throw. The exception from the body is the one that propagates, because it's the real cause. The exception from close is attached to it as a suppressed exception; you get it with getSuppressed, and it appears in the stack trace under “Suppressed”. Nothing is lost.

Compare that with the old manual style: try, then finally with close. If close throws in finally, its exception replaces the original one. The log shows “close failed” and hides the real cause. And manual code needs null checks and has to get the order right, which people forget. So: always try-with-resources.

The finally block always runs when the try block exits, which makes it great for cleanup and dangerous for anything else.

Look at this method. The try block throws an IllegalStateException, the finally block returns a string, and the caller gets the string. The exception is silently discarded; no log, nothing. The compiler only gives a warning. In the lab you'll prove it with a test.

Three traps to remember. A return in finally discards any exception from try or catch. An exception thrown in finally replaces the original one. And if try returns a value, finally still runs before the method actually returns, and a return in finally overrides that value.

Also know when finally doesn't run: on System dot exit, when the process is killed with kill dash nine or by the container's out-of-memory killer, on power loss, or if the thread never leaves the try block. So never rely on finally for anything that must survive a crash, like committing data; that's what transactions are for.

The rule: finally is for cleanup only, like releasing a lock, clearing a logging context or restoring a flag. No returns and no business logic.

Now design. A good codebase has a small domain exception hierarchy per area, here for bookings.

There's one root, BookingException, which extends RuntimeException, so it's unchecked. Callers can catch the whole family or one specific case. Making the root sealed, as we learned yesterday, makes the set of cases explicit, so the code that maps them to HTTP responses is checked for completeness.

Each exception carries two things. The message is for humans: it may be reworded or translated at any time. The code, like SLOT underscore UNAVAILABLE, is a stable, machine-readable contract that API clients and front ends can switch on. Never make clients parse your message text.

Always pass the cause to the super constructor when you wrap another exception, because the cause's stack trace is often where the real answer is.

And two more habits. Put the facts needed for debugging into the message and fields, like which slot and which booking. And prefer a handful of meaningful exception types over one class for every if statement. The test is: would a caller or the API layer handle this case differently? If not, it doesn't need its own type.

Exceptions should be translated at each boundary, so that every layer speaks its own language.

Follow the picture. The payment vendor's library throws an IOException: a low-level, technical failure. Our gateway client is an adapter, so it catches that and throws our domain exception, PaymentDeclined, passing the IOException as the cause. The booking service above doesn't know or care about sockets; it just lets PaymentDeclined pass. And the API layer, in one central place, turns it into an HTTP 402 response in the problem details format standardized by RFC 9457, with a status, a title, a detail and our stable code. In Spring you'll do that central mapping with a ControllerAdvice in Chapter 6.

Two rules make this work. First, always keep the cause, so the log still shows the original IOException with its stack trace. Second, the client gets a clean, safe message. Stack traces, SQL, class names and internal hostnames go to the log, never into a response, because they help attackers and confuse users. In the lab, an unknown NullPointerException becomes a generic 500 response, and a test checks that no internal detail leaks.

Here are the anti-patterns that interviewers and code reviewers look for, with the fix for each.

The empty catch block: the exception disappears, and the system carries on in a wrong state, often failing much later somewhere unrelated. Either handle the failure for real, or let it propagate.

Log and rethrow: each layer logs the exception and throws it again. One failure produces five log entries, which makes logs noisy and error counts misleading. Log once, at the boundary that actually handles it.

Throwing a new exception with only e dot getMessage: the cause and its stack trace are gone, often the most important part. Always pass the cause.

Catching Exception everywhere: it also catches programming errors like NullPointerException and hides them. Catch the specific types you can handle.

Using exceptions for normal control flow, like throwing NotFound in a loop to check existence: exceptions are slow, mainly because creating one records the whole stack trace, and the code reads badly. Return a value instead: an Optional, a Result or a boolean.

And catching NullPointerException: that treats a bug as if it were a business case. Find and fix the null, and validate input early.

One checked exception deserves special attention: InterruptedException. It's not an error. Interruption is Java's cooperative way of asking a thread to stop. Every thread has an interrupted flag. Blocking methods like sleep, wait, join or BlockingQueue dot take check it; when it's set, they clear the flag and throw InterruptedException.

Notice that: the flag is cleared when the exception is thrown. So if you catch it and do nothing, the stop request is lost forever. An executor that is shutting down, a cancelled web request, or Future dot cancel with true can no longer stop that thread. The classic symptom is an application that hangs on shutdown.

There are two correct options. Either declare throws InterruptedException and let the caller decide. Or, if you can't, for example inside a Runnable, catch it, restore the flag by calling Thread dot currentThread dot interrupt, and finish your work quickly. In the lab, a test interrupts the current thread, calls a sleeping method, and checks that the flag is still set afterwards. We'll build on this a lot in Chapter 2.

Last design question: should a failure be an exception or a returned value?

Throw an exception when the failure is exceptional for this operation and the caller usually can't continue: the database is down, the payment provider is unreachable, an invariant is broken, or there's a bug. Exceptions propagate automatically to the boundary and carry a stack trace for debugging, which is exactly what you want there.

Return a value when the outcome is expected and the caller must handle it immediately: validation results, “this slot is already taken” in a booking screen, parsing user input. Use an Optional, the Result type from 1.4, or a sealed result type like yesterday's payment states. Because it's part of the return type, the compiler makes the caller look at it, and nothing gets lost in a generic catch.

A note on cost. Most of the cost of an exception is recording the stack trace when it's created. If you have expected, frequent failures that must still be exceptions, for example in a parser, the Throwable constructor with writableStackTrace set to false makes them cheap. But never do that for real errors, because you'd throw away exactly the trace you need at three in the morning.

Here's what to say in an interview. Errors mean the JVM itself is failing. Checked exceptions force callers to handle them. Unchecked exceptions are for bugs and, in modern code, most domain failures. Default to unchecked and handle failures at the boundary, using checked exceptions only when the direct caller can recover.

Try-with-resources closes resources in reverse order and attaches close failures as suppressed exceptions, while a return in finally silently swallows errors.

Design one sealed domain exception hierarchy with stable codes, translate at each boundary, and always keep the cause. Log once, where the failure is handled, never swallow exceptions, and never leak internals to clients.

Restore the interrupt flag when you catch InterruptedException. And treat expected outcomes as values and exceptional failures as exceptions. Now open the lab: you'll build the booking exception hierarchy, translate a gateway failure, and prove every rule from today with a test.
