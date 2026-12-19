Last topic: building strings. The classic mistake is plus-equals inside a loop. Each iteration creates a new string and copies everything built so far, so the total work grows with the square of the length. For ten thousand bookings that's tens of millions of character copies. A StringBuilder appends into one growing buffer, which is linear, and if you give it a size hint it doesn't even need to grow.

But don't over-correct. A single expression with plus, like “Booking” plus id plus “for” plus guest, is perfectly fine. Since Java 9 the compiler turns it into an invokedynamic call to StringConcatFactory, which computes the final size and builds the string in one go. Rewriting that into a StringBuilder makes the code worse, not faster.

StringBuffer is the old synchronized version of StringBuilder. You don't need it in new code, because a builder is almost always a local variable that only one thread sees.

And for multi-line text, like a JSON or SQL snippet in a test, use a text block with triple quotes, plus the formatted method to insert values.
