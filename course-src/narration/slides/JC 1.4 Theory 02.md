Why do generics exist? Look at the code before Java 5. A list held plain Objects. You could add a Booking and then, by mistake, a String, and it compiled fine. The error appeared only when someone read the element and cast it to Booking: a ClassCastException at runtime, possibly in production, and far from the line that actually caused it.

With generics, you declare a list of Booking. Adding a String is now a compile error on the exact line that's wrong, and reading needs no cast.

So generics give you three things. Safety: wrong types are rejected where they're written, not where they're read. Clarity: a signature like a Map from BookingId to Booking documents exactly what goes in. And reuse: one SimpleHashMap of K and V, like the one you wrote yesterday, works for any key and value types.
