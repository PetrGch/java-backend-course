Three more collectors you'll use constantly.

toMap builds a map from a key function and a value function. Two traps. If two elements produce the same key, it throws IllegalStateException, because it refuses to guess which value you want. Pass a merge function as the third argument, and it decides. In the example, BigDecimal colon colon add turns toMap into “total spend per customer”. The second trap: toMap throws a NullPointerException on a null value, which HashMap dot put would accept.

teeing, added in Java 12, runs two collectors over the same elements in a single pass and combines their results with a function. Here: minimum and maximum price at once, combined into a PriceRange record.

joining builds a string with a delimiter, and optionally a prefix and suffix, using one StringBuilder internally.

And a frequent interview detail: stream dot toList, from Java 16, returns an unmodifiable list. Collectors dot toList today returns an ArrayList, but its documentation promises nothing about mutability, so don't rely on being able to add to it.
