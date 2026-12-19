Here are the three equals bugs you'll actually meet. In the lab you'll reproduce the first two.

First, overriding equals but not hashCode. Equal objects keep the identity-based hash code inherited from Object, so they land in different buckets. You add a point to a HashSet, ask whether it contains an equal point, and get false.

Second, mutable keys. You put an object into a HashMap, then change one of the fields used in hashCode. Its hash is now different, so get searches a different bucket and returns null. The entry is still inside, size still counts it, but you can never reach it again. That's a memory leak in a long-running cache.

Third, equals across subclasses. A ColorPoint extends Point and adds a color. If ColorPoint's equals compares colors and Point's doesn't, then point equals colorPoint, but colorPoint doesn't equal point: symmetry is broken. Every attempted fix breaks transitivity instead. Effective Java proves there's no clean way to add a value field in a subclass and keep the contract. The fix is the one from 1.1: composition. A ColorPoint has a Point. Some code uses getClass instead of instanceof to keep symmetry, but then a subclass that adds nothing is never equal to its parent, which violates the substitution principle.
