Before we recap Section 1.3, try to answer three questions out loud. Pulling an answer out of your memory, even a rough one, is what makes it stick. Pause the video whenever you need a moment.

One: What are the five steps inside HashMap put?

Two: Why does LinkedList almost never beat ArrayList?

Three: How do you build an LRU cache with the JDK?

Got your answers? Now compare them with the recap.

Quick recap of 1.3. For lists, ArrayList is the default: constant-time access, cache-friendly, amortized constant add. LinkedList rarely wins, and for queues and stacks you use ArrayDeque.

HashMap put: spread the hash, pick the bucket with n minus one AND hash, walk the chain comparing hash then equals, turn long chains into trees after eight, and double the table at a 0.75 load. No iteration order, and not thread-safe.

LinkedHashMap adds insertion or access order, and an LRU cache through removeEldestEntry. TreeMap gives sorted keys and floor and ceiling queries in O(log n).

Remember that List dot copyOf is a snapshot while unmodifiableList is a view, and that iterators fail fast through modCount, so you remove with removeIf or the iterator's own remove.

In the 1.3 lab you built your own HashMap with buckets, chains and resizing, and watched a constant hashCode turn a thousand entries into a single chain.

Look at one line in it again. To create the table, we wrote new Node of default capacity, with a cast and an unchecked warning suppression. We couldn't simply write new Node of K comma V, array of sixteen. That restriction comes from type erasure, which is today's first topic: at runtime there is no K and no V, so Java can't create an array that would check them. If your lab is done, you have 30 passing tests.
