Before we recap Section 1.1, try to answer three questions out loud. Pulling an answer out of your memory, even a rough one, is what makes it stick. Pause the video whenever you need a moment.

One: Is Java pass-by-value or pass-by-reference, and how would you prove it?

Two: Why did the HashSet subclass count 6 additions instead of 3?

Three: What does a subclass method see if the parent constructor calls it?

Got your answers? Now compare them with the recap.

Quick recap of Section 1.1. Java compiles to portable bytecode. The JVM interprets it at first and then JIT-compiles the hot code, using what it learned at runtime, which is why services get faster after warm-up.

Java is always pass-by-value. For objects, the value that gets copied is a reference, so a method can change a shared object but can never re-point the caller's variable.

Instance methods dispatch on the runtime type of the object, while overloads, fields and static methods are resolved on the declared type.

And initialization goes parent first, with a subclass's field initializers running only after super returns. That's why calling an overridable method from a constructor sees null fields.

The second big idea from 1.1 was composition over inheritance. When we extended HashSet to count additions, we got six instead of three, because HashSet's inherited addAll calls our overridden add. Our subclass depended on an internal detail of its parent, the fragile base class problem. The fix was a forwarding wrapper that holds any Set and delegates to it.

Keep that in mind today: the equals contract runs into a very similar problem with inheritance, because equals involves two objects that might be of different subclasses. Records and final classes are the clean way out. If your lab is done, you have the package course dot s1 underscore 1 with seven passing tests.
