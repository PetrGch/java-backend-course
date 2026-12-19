Last design question: should a failure be an exception or a returned value?

Throw an exception when the failure is exceptional for this operation and the caller usually can't continue: the database is down, the payment provider is unreachable, an invariant is broken, or there's a bug. Exceptions propagate automatically to the boundary and carry a stack trace for debugging, which is exactly what you want there.

Return a value when the outcome is expected and the caller must handle it immediately: validation results, “this slot is already taken” in a booking screen, parsing user input. Use an Optional, the Result type from 1.4, or a sealed result type like yesterday's payment states. Because it's part of the return type, the compiler makes the caller look at it, and nothing gets lost in a generic catch.

A note on cost. Most of the cost of an exception is recording the stack trace when it's created. If you have expected, frequent failures that must still be exceptions, for example in a parser, the Throwable constructor with writableStackTrace set to false makes them cheap. But never do that for real errors, because you'd throw away exactly the trace you need at three in the morning.
