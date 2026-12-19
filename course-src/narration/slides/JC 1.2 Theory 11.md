Here's what to say in an interview. Hash-based collections call hashCode to pick the bucket and equals inside the bucket, so equal objects must have equal hash codes. Override both together over the same fields, and keep keys immutable. Don't add value fields in a subclass; use composition instead.

Comparable is the natural order, a Comparator is any order you compose. And remember consistency with equals: BigDecimal one point zero and one point zero zero give two elements in a HashSet and one in a TreeSet.

Immutable objects are thread-safe, safe as keys and easy to reason about. The rules: final class, private final fields, no setters, defensive copies in and out. Records generate the boilerplate, but they're only shallowly immutable, so copy collection components in the compact constructor.

And for strings: compare with equals, use a StringBuilder in loops, and plain plus in a single expression is fine. Now open the lab. You'll build Money, TimeSlot and Booking as records and reproduce every bug from today with a test.
