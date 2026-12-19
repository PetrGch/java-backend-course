Two queue implementations to know well.

ArrayDeque is a circular array. It keeps a head index and a tail index, and when either runs off the end of the array it wraps around to the beginning. So adding and removing at both ends is constant time, with no node objects and good cache behaviour. Use it as a queue with offer and poll, and as a stack with push and pop. It replaces both LinkedList and the old synchronized Stack class. One detail: it doesn't accept null, because poll returns null to signal that the deque is empty.

PriorityQueue is a binary heap stored in an array. The smallest element, by natural order or by your comparator, is always at index zero. Peek is constant time; offer and poll are O(log n), because the heap sifts one element up or down. Remove of an arbitrary object and contains are O(n).

Here's a classic trap. Only the order of poll is sorted. If you iterate over a PriorityQueue, or print it, the elements come out in heap order, which looks random. And a classic use is top-K: to find the three most expensive bookings among millions, keep a heap of size three and drop the smallest whenever it grows to four. That's O(n log 3) time and almost no memory.
