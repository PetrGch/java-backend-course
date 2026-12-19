Quick recap of 1.3. For lists, ArrayList is the default: constant-time access, cache-friendly, amortized constant add. LinkedList rarely wins, and for queues and stacks you use ArrayDeque.

HashMap put: spread the hash, pick the bucket with n minus one AND hash, walk the chain comparing hash then equals, turn long chains into trees after eight, and double the table at a 0.75 load. No iteration order, and not thread-safe.

LinkedHashMap adds insertion or access order, and an LRU cache through removeEldestEntry. TreeMap gives sorted keys and floor and ceiling queries in O(log n).

Remember that List dot copyOf is a snapshot while unmodifiableList is a view, and that iterators fail fast through modCount, so you remove with removeIf or the iterator's own remove.
