Here are the anti-patterns that interviewers and code reviewers look for, with the fix for each.

The empty catch block: the exception disappears, and the system carries on in a wrong state, often failing much later somewhere unrelated. Either handle the failure for real, or let it propagate.

Log and rethrow: each layer logs the exception and throws it again. One failure produces five log entries, which makes logs noisy and error counts misleading. Log once, at the boundary that actually handles it.

Throwing a new exception with only e dot getMessage: the cause and its stack trace are gone, often the most important part. Always pass the cause.

Catching Exception everywhere: it also catches programming errors like NullPointerException and hides them. Catch the specific types you can handle.

Using exceptions for normal control flow, like throwing NotFound in a loop to check existence: exceptions are slow, mainly because creating one records the whole stack trace, and the code reads badly. Return a value instead: an Optional, a Result or a boolean.

And catching NullPointerException: that treats a bug as if it were a business case. Find and fix the null, and validate input early.
