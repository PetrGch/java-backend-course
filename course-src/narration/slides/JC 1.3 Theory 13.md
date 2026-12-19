Here's what to say in an interview. ArrayList is the default list: constant-time access and cache-friendly. LinkedList rarely wins, and for queues and stacks you use ArrayDeque.

HashMap put: spread the hash, index with n minus one AND hash, walk the chain comparing hash then equals, turn long chains into trees past eight, and double the table at a 0.75 load. In production, size maps up front, never rely on HashMap iteration order, and never share one between threads.

LinkedHashMap gives you predictable order, and with access order plus removeEldestEntry an LRU cache. TreeMap gives you sorted keys and floor and ceiling queries in O(log n).

List dot copyOf is a snapshot, unmodifiableList is a view, and Java 21 adds getFirst, getLast and reversed to every ordered collection. Fail-fast iterators detect modification through modCount, so remove with removeIf or Iterator dot remove.

Now open the lab: you'll build your own HashMap, watch it resize and degrade, and build an LRU cache.
