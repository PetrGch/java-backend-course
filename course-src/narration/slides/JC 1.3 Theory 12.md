Here's the cheat sheet to remember. ArrayList: constant-time access by index, amortized constant add at the end, linear for middle inserts, removes and contains. LinkedList: linear to reach a position, constant only at the ends. ArrayDeque: amortized constant at both ends, and that's what it's for.

HashMap and HashSet: constant time on average for get, put, remove and contains, with no order. LinkedHashMap: the same costs, plus insertion or access order. TreeMap and TreeSet: O(log n) for everything, with sorted order and navigation. PriorityQueue: constant-time peek at the minimum, O(log n) to add or poll, and linear for contains.

The asterisk means amortized: an occasional resize costs O(n), averaged out over many cheap operations. And for hash maps, remember the worst case: O(log n) once a bucket becomes a tree, or linear if colliding keys aren't comparable.
