Four things matter about HashMap in production.

First, size it up front. Every resize rehashes all entries. If you know you'll store ten thousand entries, use HashMap dot newHashMap of ten thousand, added in Java 19. It takes the load factor into account. The older constructor, new HashMap of n, sets the capacity to n, and it still resizes once you pass three quarters of n.

Second, a bad hashCode turns the map into a list. If every key returns the same hash, all entries share one bucket, and lookups become O(n). Tree bins soften this to O(log n), but only if your keys implement Comparable; otherwise the tree has to search more broadly. In the lab you'll see a chain of one thousand nodes appear from a constant hashCode.

Third, there's no order guarantee. Iteration order depends on hash values and capacity, and it can change completely after a resize. Code and tests that rely on it are bugs waiting to happen. If order matters, use LinkedHashMap or TreeMap.

Fourth, HashMap isn't thread-safe. Concurrent writes lose updates and can even corrupt the internal structure. For shared maps use ConcurrentHashMap, which we cover in Chapter 2, and note that it doesn't allow null keys or values. And remember that a HashSet is just a HashMap with your elements as keys, so all of this applies to sets as well.
