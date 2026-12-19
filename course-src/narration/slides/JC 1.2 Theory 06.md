Let's move to immutability: objects whose state never changes after construction. Why does every senior engineer push for them?

They're thread-safe for free. If nothing ever changes, there's no race condition and no need for a lock. You can share one instance across any number of threads.

They're safe as keys. The hash code can never change, so you can't lose an entry the way we just saw. String goes further and caches its hash code after the first call.

They're easy to reason about. When you pass one to a method, you know it comes back unchanged, which removes a whole class of debugging sessions.

They can be shared and cached: Integer dot valueOf returns cached instances for small numbers, and List dot of with no arguments can return the same empty list every time.

And they give failure atomicity: an operation either produces a new object or fails, but never leaves the old object half-updated.

The cost is allocation: every change creates a new object. In practice, short-lived objects are very cheap in a generational garbage collector. For large structures that change in a hot loop, use a builder or a mutable working copy, then freeze it.
