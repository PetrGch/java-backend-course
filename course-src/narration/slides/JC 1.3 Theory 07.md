LinkedHashMap is a HashMap with one addition: all entries are also threaded on a doubly linked list. Lookups stay constant time, and iteration follows the list instead of the bucket array, so the order is predictable.

By default the order is insertion order: keys come out in the order they were first added. That's ideal for building JSON or reports, and for tests that compare output.

There's a second mode: access order. Pass true as the third constructor argument, and every get or put moves that entry to the end of the list. Now the head of the list is always the least recently used entry. Add the removeEldestEntry hook, which LinkedHashMap calls after every insertion, and return true when the size exceeds your limit. That's a complete LRU cache in about ten lines. Remember the earlier slide: unlinking a node from the middle of the list is constant time here, because the map already holds the node.

Notice that we extend a JDK class here, right after 1.1 warned against extending HashSet. The difference is that removeEldestEntry is an extension hook that LinkedHashMap was designed for and documents. One caution: this cache isn't thread-safe. For caches shared between threads, you'll use Caffeine in Chapter 9.
