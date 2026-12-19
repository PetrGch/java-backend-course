Interviewers love asking when you'd use a LinkedList. The honest senior answer is: almost never.

LinkedList is a doubly linked list: every element lives in its own Node object with a reference to the item, the next node and the previous node. The textbook promise is constant-time insert and remove. But to insert at position five thousand you first have to walk five thousand nodes, and those nodes are scattered across the heap, so every step can be a cache miss. In benchmarks an ArrayList that shifts elements with a fast memory copy usually beats it, even for middle inserts.

Memory is worse too. An ArrayList costs roughly four to eight bytes per element for the reference. A LinkedList node costs around twenty-four to thirty-two bytes on a 64-bit JVM, on top of the element itself. Get by index is O(n).

So what do you use instead? As a list, ArrayList. As a queue or a stack, ArrayDeque, which is a circular array with constant-time operations at both ends and no node objects at all. Linked nodes only shine when you already hold a node and need to unlink it in constant time. That's exactly what LinkedHashMap does internally to maintain its LRU order, which we'll see shortly. A plain LinkedList doesn't expose its nodes, so you rarely get that benefit.
