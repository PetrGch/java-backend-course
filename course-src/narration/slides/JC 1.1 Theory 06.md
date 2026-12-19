Now the bug that explains why everyone says “favour composition over inheritance”. This example is from Effective Java, and it's worth knowing by heart.

We want a set that counts how many elements were ever added. The obvious move is to extend HashSet and override add and addAll to increment a counter. We add three elements with addAll, and the counter says six. Why? Because HashSet's addAll is implemented by calling add for each element. Our addAll counts three, then calls super dot addAll, which calls our overridden add three more times.

The real problem isn't this particular bug. It's that our subclass silently depends on an implementation detail of its parent, a detail that's not part of the documented contract and can change in a future JDK. That's the fragile base class problem: a change inside the parent breaks children it has never heard of.

The fix is composition. Instead of extending HashSet, we hold any Set in a private field and forward each method to it. Now our add is only called by our own callers, the count is correct, and as a bonus the wrapper works with any set implementation: a HashSet, a TreeSet, even a concurrent set. In the lab you'll build both versions and prove the difference with tests.

So when is inheritance right? When the child genuinely is a kind of the parent, and the parent was designed for extension and documents how it calls its own methods, or when you own both classes and they change together.
