The second half of 1.2 was immutability. The five rules: no setters, a final class, private final fields, defensive copies in and out, and never letting this escape from the constructor. You get thread safety without locks, safe map keys and code that's easier to reason about.

And strings: literals are pooled, which is why double-equals can look right in a test; always use equals. Use a StringBuilder inside loops; a single plus expression is already optimized by the compiler.

Today we'll look at the difference between List dot copyOf and Collections dot unmodifiableList from the inside. If your lab is done, you have the booking value objects and 18 passing tests.
