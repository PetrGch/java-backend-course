Pattern matching lets you test a value's type and pull it apart in one step.

The first form, final in Java 16, is the instanceof pattern. Before, you wrote instanceof Failed, then on the next line declared a variable and cast. Now instanceof Failed f tests, casts and binds the variable f at once, and you can use f immediately in the same condition, like and-and f dot retryable.

The second form, final in Java 21, is the pattern switch. Each case is a type pattern. A case can also have a guard with the keyword when, like case Failed f when f dot retryable. Because PaymentState is sealed and every subtype is covered, there's no default, and the compiler checks completeness.

Two rules to know. Order matters: cases are tried from top to bottom, so the guarded Failed case must come before the plain Failed case. If you put the plain one first, the compiler reports that the guarded case is dominated, unreachable, and refuses to compile. And null: a pattern switch throws NullPointerException on a null input, unless you add an explicit case null.
