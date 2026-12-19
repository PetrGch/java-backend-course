Before we recap Section 1.2, try to answer three questions out loud. Pulling an answer out of your memory, even a rough one, is what makes it stick. Pause the video whenever you need a moment.

One: Why must equal objects return equal hash codes?

Two: What happens to a HashMap entry when you change its key after put?

Three: Why are BigDecimal 1.0 and 1.00 two elements in a HashSet but one in a TreeSet?

Got your answers? Now compare them with the recap.

Quick recap of Section 1.2, because today we open up the collections that rely on those contracts.

Hash-based collections find the bucket with hashCode and then compare with equals inside it, so equal objects must have equal hash codes. Keys must be immutable: if a key's hash changes after you put it in, the entry gets lost, and the map still counts it.

Sorted collections use compareTo, hash collections use equals, which is why BigDecimal one point zero and one point zero zero are two elements in a HashSet but one in a TreeSet.

And records generate equals and hashCode for you, but they're only shallowly immutable, so you copy collection components in the compact constructor.

The second half of 1.2 was immutability. The five rules: no setters, a final class, private final fields, defensive copies in and out, and never letting this escape from the constructor. You get thread safety without locks, safe map keys and code that's easier to reason about.

And strings: literals are pooled, which is why double-equals can look right in a test; always use equals. Use a StringBuilder inside loops; a single plus expression is already optimized by the compiler.

Today we'll look at the difference between List dot copyOf and Collections dot unmodifiableList from the inside. If your lab is done, you have the booking value objects and 18 passing tests.
