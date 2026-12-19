When you pick a collection, you're really picking a data structure: a resizable array, a chain of linked nodes, a hash table, a balanced tree or a heap. Once you know what's inside, you know the cost of every operation, how much memory it uses, and which bugs it invites. That's exactly what interviewers probe with questions like “how does HashMap work?” or “when would you use a LinkedList?”.

We'll go in three parts. Lists and queues: ArrayList, LinkedList, ArrayDeque and PriorityQueue. Maps and sets, with HashMap in full depth, plus LinkedHashMap and TreeMap. And safe use: immutable copies versus views, the sequenced collections from Java 21, why iterators fail fast, and a Big-O table to remember.

Here's the map of the collections framework. At the top is Iterable: anything you can loop over with for-each. Below it, Collection, which splits into three families. List: an ordered sequence with positions, mainly ArrayList and LinkedList. Set: no duplicates, with HashSet, LinkedHashSet and TreeSet. And Queue and Deque: elements processed from the ends, mainly ArrayDeque and PriorityQueue.

Map stands on its own, because it holds key-value pairs, not single elements. Map isn't a Collection, though it offers collection views like keySet and values. Its main implementations are HashMap, LinkedHashMap, TreeMap, EnumMap for enum keys, and ConcurrentHashMap, which we cover in the concurrency chapter.

The interfaces describe behaviour; the classes choose the data structure. So declare variables with the interface type, List of Booking equals new ArrayList, and you can swap the structure later without touching callers. Since Java 21 there's also a layer called sequenced collections for anything with a defined order; we'll get to it near the end.

ArrayList is a resizable array, and it's the list you should reach for by default. Inside there's an array called elementData. Size is how many elements you have; capacity is the length of the array. In the picture, seven slots are used and three are spare.

Get by index is a single array read, constant time. Add at the end usually just writes into the next free slot. When the array is full, ArrayList allocates a new one about one and a half times bigger and copies everything across with System dot arraycopy. That copy is O(n), but it happens rarely, and spread over all the cheap adds it averages out to constant time. That's what “amortized O(1)” means.

The costs are in the middle. Inserting at index two shifts every later element one slot to the right, so it's O(n). Same for removing. And contains or indexOf scan the whole array.

Its big strength is contiguous memory. Modern CPUs load memory in cache lines, so walking an array is extremely fast. Tips: if you know the final count, pre-size the list, and when you treat it like a stack, remove from the end, never from the front.

Interviewers love asking when you'd use a LinkedList. The honest senior answer is: almost never.

LinkedList is a doubly linked list: every element lives in its own Node object with a reference to the item, the next node and the previous node. The textbook promise is constant-time insert and remove. But to insert at position five thousand you first have to walk five thousand nodes, and those nodes are scattered across the heap, so every step can be a cache miss. In benchmarks an ArrayList that shifts elements with a fast memory copy usually beats it, even for middle inserts.

Memory is worse too. An ArrayList costs roughly four to eight bytes per element for the reference. A LinkedList node costs around twenty-four to thirty-two bytes on a 64-bit JVM, on top of the element itself. Get by index is O(n).

So what do you use instead? As a list, ArrayList. As a queue or a stack, ArrayDeque, which is a circular array with constant-time operations at both ends and no node objects at all. Linked nodes only shine when you already hold a node and need to unlink it in constant time. That's exactly what LinkedHashMap does internally to maintain its LRU order, which we'll see shortly. A plain LinkedList doesn't expose its nodes, so you rarely get that benefit.

Now the most-asked collections question: how does HashMap work? Let's walk through put step by step. You'll implement exactly this in the lab.

Step one: hash and spread. HashMap calls hashCode, then XORs the value with itself shifted right by sixteen bits. Why? The bucket is chosen from the low bits only, so without this mixing, keys whose hash codes differ only in the high bits would all collide.

Step two: the index. The table capacity is always a power of two, so n minus one, ANDed with the hash, gives the same result as hash modulo n, but much faster.

Step three: the bucket. If it's empty, a new node goes in. Otherwise HashMap walks the chain. For each node it compares the stored hash first, a cheap integer check, and only then calls equals. If it finds the key, it replaces the value and returns the old one.

Step four: treeify. If one bucket's chain grows beyond eight nodes, and the table has at least sixty-four buckets, the chain turns into a red-black tree. That caps the worst case at O(log n) instead of O(n), which matters when keys have bad hash codes, or when an attacker crafts colliding keys.

Step five: resize. When the number of entries exceeds capacity times the load factor, 0.75 by default, the table doubles. Because capacity is a power of two, each node either stays at its index or moves to index plus the old capacity, so the redistribution is cheap to compute.

Four things matter about HashMap in production.

First, size it up front. Every resize rehashes all entries. If you know you'll store ten thousand entries, use HashMap dot newHashMap of ten thousand, added in Java 19. It takes the load factor into account. The older constructor, new HashMap of n, sets the capacity to n, and it still resizes once you pass three quarters of n.

Second, a bad hashCode turns the map into a list. If every key returns the same hash, all entries share one bucket, and lookups become O(n). Tree bins soften this to O(log n), but only if your keys implement Comparable; otherwise the tree has to search more broadly. In the lab you'll see a chain of one thousand nodes appear from a constant hashCode.

Third, there's no order guarantee. Iteration order depends on hash values and capacity, and it can change completely after a resize. Code and tests that rely on it are bugs waiting to happen. If order matters, use LinkedHashMap or TreeMap.

Fourth, HashMap isn't thread-safe. Concurrent writes lose updates and can even corrupt the internal structure. For shared maps use ConcurrentHashMap, which we cover in Chapter 2, and note that it doesn't allow null keys or values. And remember that a HashSet is just a HashMap with your elements as keys, so all of this applies to sets as well.

LinkedHashMap is a HashMap with one addition: all entries are also threaded on a doubly linked list. Lookups stay constant time, and iteration follows the list instead of the bucket array, so the order is predictable.

By default the order is insertion order: keys come out in the order they were first added. That's ideal for building JSON or reports, and for tests that compare output.

There's a second mode: access order. Pass true as the third constructor argument, and every get or put moves that entry to the end of the list. Now the head of the list is always the least recently used entry. Add the removeEldestEntry hook, which LinkedHashMap calls after every insertion, and return true when the size exceeds your limit. That's a complete LRU cache in about ten lines. Remember the earlier slide: unlinking a node from the middle of the list is constant time here, because the map already holds the node.

Notice that we extend a JDK class here, right after 1.1 warned against extending HashSet. The difference is that removeEldestEntry is an extension hook that LinkedHashMap was designed for and documents. One caution: this cache isn't thread-safe. For caches shared between threads, you'll use Caffeine in Chapter 9.

TreeMap is a red-black tree. That's a binary search tree that rebalances itself on every insert and delete, using rotations and node colours, so its height stays around log base two of n. Get, put and remove are all O(log n), slower than a HashMap's constant time, but iteration is always in key order.

The real reason to pick a TreeMap is the NavigableMap API, which answers “nearest” questions a hash map simply can't. Say you store free slots by hour. Ceiling key of ten gives the first slot at or after ten, which is eleven. Floor key gives the last slot at or before ten, which is nine. Head map and tail map give you a range below or above a key, as live views. First entry and poll first entry give you, or remove, the smallest key. That's the toolkit for time slots, price levels in a trading order book, version ranges, leaderboards and rate-limiting windows.

Remember from 1.2: TreeMap orders and deduplicates keys with compareTo or your Comparator, never with equals. And TreeSet is simply the same tree storing keys only.

Two queue implementations to know well.

ArrayDeque is a circular array. It keeps a head index and a tail index, and when either runs off the end of the array it wraps around to the beginning. So adding and removing at both ends is constant time, with no node objects and good cache behaviour. Use it as a queue with offer and poll, and as a stack with push and pop. It replaces both LinkedList and the old synchronized Stack class. One detail: it doesn't accept null, because poll returns null to signal that the deque is empty.

PriorityQueue is a binary heap stored in an array. The smallest element, by natural order or by your comparator, is always at index zero. Peek is constant time; offer and poll are O(log n), because the heap sifts one element up or down. Remove of an arbitrary object and contains are O(n).

Here's a classic trap. Only the order of poll is sorted. If you iterate over a PriorityQueue, or print it, the elements come out in heap order, which looks random. And a classic use is top-K: to find the three most expensive bookings among millions, keep a heap of size three and drop the smallest whenever it grows to four. That's O(n log 3) time and almost no memory.

Now safe use. There are several ways to get a list you can't modify, and they behave differently.

List dot of creates a truly immutable list and rejects null elements. List dot copyOf makes an immutable snapshot: if the source changes later, the copy doesn't. Collections dot unmodifiableList is only a read-only view: you can't modify through it, but changes to the source still show through, so it's not a defensive copy. Stream dot toList, from Java 16, returns an unmodifiable list that does allow nulls. And Arrays dot asList is a fixed-size view over the array: set works and writes into the array, but add and remove throw. You'll prove the view-versus-copy difference in the lab.

Java 21 added sequenced collections: one common API for every collection with a defined order, which covers lists, deques, LinkedHashSet, sorted sets, LinkedHashMap and sorted maps. You get getFirst and getLast, addFirst and removeLast, a reversed view, and for maps firstEntry and pollLastEntry. Before Java 21, getting the last element of a list meant list dot get of size minus one, and getting the last entry of a LinkedHashMap meant iterating through the whole map.

Here's a bug almost everyone writes once. You loop over a list with for-each, and when you find an element you want to drop, you call remove on the list. The next iteration throws ConcurrentModificationException.

Why? The for-each loop uses a hidden iterator. Every structural change to an ArrayList, an add or a remove, increments an internal counter called modCount. The iterator remembered modCount when it started, and on every next call it checks whether the value changed. If it did, it fails fast with that exception, because continuing could skip elements or read garbage.

There are two safe ways. The modern one is removeIf with a predicate, which for an ArrayList also does all the shifting in one pass, so it's O(n) instead of O(n squared). The classic one is an explicit iterator and its own remove method, because then the iterator knows about the change.

Notice that despite its name, this exception usually has nothing to do with threads; it's typically one thread modifying a collection inside its own loop. Fail-fast is a best-effort bug detector, not a thread-safety mechanism. When other threads really are writing while you iterate, use CopyOnWriteArrayList, which iterates over a snapshot, or ConcurrentHashMap, whose iterators are weakly consistent: they never throw, and they may or may not see recent updates.

Here's the cheat sheet to remember. ArrayList: constant-time access by index, amortized constant add at the end, linear for middle inserts, removes and contains. LinkedList: linear to reach a position, constant only at the ends. ArrayDeque: amortized constant at both ends, and that's what it's for.

HashMap and HashSet: constant time on average for get, put, remove and contains, with no order. LinkedHashMap: the same costs, plus insertion or access order. TreeMap and TreeSet: O(log n) for everything, with sorted order and navigation. PriorityQueue: constant-time peek at the minimum, O(log n) to add or poll, and linear for contains.

The asterisk means amortized: an occasional resize costs O(n), averaged out over many cheap operations. And for hash maps, remember the worst case: O(log n) once a bucket becomes a tree, or linear if colliding keys aren't comparable.

Here's what to say in an interview. ArrayList is the default list: constant-time access and cache-friendly. LinkedList rarely wins, and for queues and stacks you use ArrayDeque.

HashMap put: spread the hash, index with n minus one AND hash, walk the chain comparing hash then equals, turn long chains into trees past eight, and double the table at a 0.75 load. In production, size maps up front, never rely on HashMap iteration order, and never share one between threads.

LinkedHashMap gives you predictable order, and with access order plus removeEldestEntry an LRU cache. TreeMap gives you sorted keys and floor and ceiling queries in O(log n).

List dot copyOf is a snapshot, unmodifiableList is a view, and Java 21 adds getFirst, getLast and reversed to every ordered collection. Fail-fast iterators detect modification through modCount, so remove with removeIf or Iterator dot remove.

Now open the lab: you'll build your own HashMap, watch it resize and degrade, and build an LRU cache.
