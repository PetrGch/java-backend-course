Quick recap of error handling. Domain and infrastructure failures are unchecked by default and handled at the boundary; checked exceptions only when the direct caller can recover.

Adapters translate low-level exceptions like IOException into domain exceptions and always keep the cause, and one central place maps them to API errors without leaking internals.

Try-with-resources closes in reverse order and keeps close failures as suppressed exceptions, and you never return from a finally block. And when you catch InterruptedException, restore the flag or propagate it.
