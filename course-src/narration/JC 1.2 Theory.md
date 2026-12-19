Every class you write ends up as a map key, a set element or an item in a sorted list sooner or later. When that happens, Java relies on a few methods behaving according to a contract: equals, hashCode and compareTo. If they don't, you get bugs that are very hard to see: elements that are “in” a set but can't be found, maps that lose entries, sorted sets that silently drop items.

So this section has three parts. First, the contracts and the bugs you get when they disagree. Second, immutability: why objects that never change are so valuable, the rules to build one, and what records give you. Third, strings: why they are immutable, how the string pool works, and how to build strings efficiently.

To understand the contracts, look at how a HashMap finds a key, because that's where they matter most. A lookup is two steps. First, the map calls hashCode on your key and uses the result to pick one bucket out of an array. Second, inside that bucket, it calls equals on the few entries there until one matches.

Now imagine two objects that are equal, but return different hash codes. You put one in the map. Later you look up with the other. Its hash code points to a different bucket, and equals is never even called on the right entry. The map says “not found”, although an equal key is sitting right there.

That's why the contract links the two methods: if two objects are equal, they must have the same hash code. The reverse isn't required. Two different objects can share a hash code; that's a collision, and it only costs a bit of speed because equals sorts it out inside the bucket.

The equals method has a contract with five rules. Reflexive: an object equals itself. Symmetric: if x equals y, then y equals x. Transitive: if x equals y and y equals z, then x equals z. Consistent: the answer doesn't change as long as the fields used don't change. And equals with null returns false; it never throws.

On the right is the standard way to write it by hand. First an identity check as a fast path. Then an instanceof pattern, which also handles null, because null is never an instance of anything. Then compare the significant fields. And hashCode uses exactly the same fields, here through Objects dot hash.

A few details. Compare double fields with Double dot compare, because plain double equality treats negative zero and NaN in surprising ways. Compare object fields with Objects dot equals, which is null-safe. And in practice, if the class is a simple data carrier, make it a record: it generates equals, hashCode and toString from its components, correctly, every time.

Here are the three equals bugs you'll actually meet. In the lab you'll reproduce the first two.

First, overriding equals but not hashCode. Equal objects keep the identity-based hash code inherited from Object, so they land in different buckets. You add a point to a HashSet, ask whether it contains an equal point, and get false.

Second, mutable keys. You put an object into a HashMap, then change one of the fields used in hashCode. Its hash is now different, so get searches a different bucket and returns null. The entry is still inside, size still counts it, but you can never reach it again. That's a memory leak in a long-running cache.

Third, equals across subclasses. A ColorPoint extends Point and adds a color. If ColorPoint's equals compares colors and Point's doesn't, then point equals colorPoint, but colorPoint doesn't equal point: symmetry is broken. Every attempted fix breaks transitivity instead. Effective Java proves there's no clean way to add a value field in a subclass and keep the contract. The fix is the one from 1.1: composition. A ColorPoint has a Point. Some code uses getClass instead of instanceof to keep symmetry, but then a subclass that adds nothing is never equal to its parent, which violates the substitution principle.

Ordering has two interfaces. Comparable is the natural order, built into the class itself: Strings sort alphabetically, numbers numerically, dates chronologically. TreeSet, TreeMap and Collections dot sort use it by default.

Comparator is an external strategy, and you can have as many as you like. The modern way is to compose them: Comparator dot comparing by last name, then comparing by first name, reversed if you need. One classic mistake: comparing integers by subtracting them. For large values the subtraction overflows and flips the sign. Use Integer dot compare.

Now the subtle part: “consistent with equals”. It means compareTo returns zero exactly when equals returns true. BigDecimal breaks this on purpose. One point zero and one point zero zero have the same value, so compareTo says zero, but different scales, so equals says false. Put both into a HashSet, which uses equals, and you get two elements. Put them into a TreeSet, which uses compareTo, and you get one. Same data, different answer. In money code, that's exactly why you normalize the scale, and the Money record in today's lab does just that.

Let's move to immutability: objects whose state never changes after construction. Why does every senior engineer push for them?

They're thread-safe for free. If nothing ever changes, there's no race condition and no need for a lock. You can share one instance across any number of threads.

They're safe as keys. The hash code can never change, so you can't lose an entry the way we just saw. String goes further and caches its hash code after the first call.

They're easy to reason about. When you pass one to a method, you know it comes back unchanged, which removes a whole class of debugging sessions.

They can be shared and cached: Integer dot valueOf returns cached instances for small numbers, and List dot of with no arguments can return the same empty list every time.

And they give failure atomicity: an operation either produces a new object or fails, but never leaves the old object half-updated.

The cost is allocation: every change creates a new object. In practice, short-lived objects are very cheap in a generational garbage collector. For large structures that change in a hot loop, use a builder or a mutable working copy, then freeze it.

Here are the five rules for an immutable class. One: no setters or any other method that changes state. Two: make the class final, otherwise a subclass can add mutable state and break your guarantees. Three: all fields private and final. Four: defensive copies. Copy mutable inputs coming in through the constructor, and never hand out your mutable internals. Five: don't let this escape during construction, for example by registering yourself as a listener in the constructor.

Rule four is the one people forget. Look at the Schedule class. The constructor receives a list. If we just stored it, the caller would still hold a reference to the same list, and could add slots to our “immutable” schedule tomorrow. So we store List dot copyOf, which makes an unmodifiable snapshot. Because the stored list is already unmodifiable, the getter can return it directly. And “changing” a schedule means creating a new one, as the with method shows.

Watch out for one trap: Collections dot unmodifiableList is only a read-only view. It blocks writes through the view, but if someone still holds the original list and changes it, your view changes too. List dot copyOf makes a real copy.

Records, final since Java 16, are the easiest way to get a correct immutable value class. From one line, the compiler generates private final fields for each component, a canonical constructor, accessor methods named after the components, and equals, hashCode and toString over all components.

The compact constructor is where you validate and normalize. It has no parameter list, and you assign to the parameters, not the fields. In this Money record we reject a null currency and normalize the amount's scale to the currency's digits, so ten, ten point zero and ten point zero zero become the same value, and equals works the way a human expects. RoundingMode dot UNNECESSARY means ten point zero zero one dollars throws instead of being rounded silently.

Know the limits. A record is only shallowly immutable: a List component can still be changed through the caller's reference, so copy it in the compact constructor. Records are final and already extend java dot lang dot Record, so they can't extend another class, but they can implement interfaces and have their own methods. And they're perfect for value objects, DTOs, keys, events and query results, but not for JPA entities, which need a no-argument constructor and mutable state.

Strings deserve their own slides because they're the most used objects in any backend.

String is immutable for three reasons. Security: once code has checked a file name or a URL, nobody can change it afterwards. Performance: the hash code is computed once and cached, which makes strings fast map keys. And sharing: because they can't change, identical literals can share one object in the string pool.

Since Java 9, strings are compact: internally a byte array, using one byte per character when all characters fit in Latin-1, and two bytes otherwise. For typical ASCII-heavy backend data, that halves the memory used by strings.

Now the pool and the classic trap. Two identical literals, a and b, point to the same pooled object, so a double-equals b is true. New String always creates a separate object, so a double-equals c is false, while equals compares content and says true. Calling intern returns the pooled instance. That's why “double equals worked in my test” is so dangerous: in the test both values were literals. Strings that come from user input, files, the network or concatenation at runtime are new objects. Always compare strings with equals.

Last topic: building strings. The classic mistake is plus-equals inside a loop. Each iteration creates a new string and copies everything built so far, so the total work grows with the square of the length. For ten thousand bookings that's tens of millions of character copies. A StringBuilder appends into one growing buffer, which is linear, and if you give it a size hint it doesn't even need to grow.

But don't over-correct. A single expression with plus, like “Booking” plus id plus “for” plus guest, is perfectly fine. Since Java 9 the compiler turns it into an invokedynamic call to StringConcatFactory, which computes the final size and builds the string in one go. Rewriting that into a StringBuilder makes the code worse, not faster.

StringBuffer is the old synchronized version of StringBuilder. You don't need it in new code, because a builder is almost always a local variable that only one thread sees.

And for multi-line text, like a JSON or SQL snippet in a test, use a text block with triple quotes, plus the formatted method to insert values.

Here's what to say in an interview. Hash-based collections call hashCode to pick the bucket and equals inside the bucket, so equal objects must have equal hash codes. Override both together over the same fields, and keep keys immutable. Don't add value fields in a subclass; use composition instead.

Comparable is the natural order, a Comparator is any order you compose. And remember consistency with equals: BigDecimal one point zero and one point zero zero give two elements in a HashSet and one in a TreeSet.

Immutable objects are thread-safe, safe as keys and easy to reason about. The rules: final class, private final fields, no setters, defensive copies in and out. Records generate the boilerplate, but they're only shallowly immutable, so copy collection components in the compact constructor.

And for strings: compare with equals, use a StringBuilder in loops, and plain plus in a single expression is fine. Now open the lab. You'll build Money, TimeSlot and Booking as records and reproduce every bug from today with a test.
