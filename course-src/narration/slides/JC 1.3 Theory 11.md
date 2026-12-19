Here's a bug almost everyone writes once. You loop over a list with for-each, and when you find an element you want to drop, you call remove on the list. The next iteration throws ConcurrentModificationException.

Why? The for-each loop uses a hidden iterator. Every structural change to an ArrayList, an add or a remove, increments an internal counter called modCount. The iterator remembered modCount when it started, and on every next call it checks whether the value changed. If it did, it fails fast with that exception, because continuing could skip elements or read garbage.

There are two safe ways. The modern one is removeIf with a predicate, which for an ArrayList also does all the shifting in one pass, so it's O(n) instead of O(n squared). The classic one is an explicit iterator and its own remove method, because then the iterator knows about the change.

Notice that despite its name, this exception usually has nothing to do with threads; it's typically one thread modifying a collection inside its own loop. Fail-fast is a best-effort bug detector, not a thread-safety mechanism. When other threads really are writing while you iterate, use CopyOnWriteArrayList, which iterates over a snapshot, or ConcurrentHashMap, whose iterators are weakly consistent: they never throw, and they may or may not see recent updates.
