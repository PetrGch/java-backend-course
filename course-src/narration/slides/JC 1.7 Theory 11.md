Here's what to say in an interview. Errors mean the JVM itself is failing. Checked exceptions force callers to handle them. Unchecked exceptions are for bugs and, in modern code, most domain failures. Default to unchecked and handle failures at the boundary, using checked exceptions only when the direct caller can recover.

Try-with-resources closes resources in reverse order and attaches close failures as suppressed exceptions, while a return in finally silently swallows errors.

Design one sealed domain exception hierarchy with stable codes, translate at each boundary, and always keep the cause. Log once, where the failure is handled, never swallow exceptions, and never leak internals to clients.

Restore the interrupt flag when you catch InterruptedException. And treat expected outcomes as values and exceptional failures as exceptions. Now open the lab: you'll build the booking exception hierarchy, translate a gateway failure, and prove every rule from today with a test.
