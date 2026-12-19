Let's wrap up with the sentences you should be able to say in an interview without notes.

Java compiles to portable bytecode. The JVM interprets it first, then JIT-compiles the hot code with information it collected at runtime.

Java is always pass-by-value. For objects the value is a reference, so a method can mutate a shared object but can't reassign the caller's variable.

Instance methods dispatch on the runtime type. Overloads, fields and static methods are resolved on the declared type.

Prefer composition, because inheritance couples you to the parent's undocumented self-use. That's the fragile base class problem.

Use interfaces to define types and abstract skeleton classes to share code, and make nested classes static unless they need the outer object.

And initialization runs parent first, so never call an overridable method from a constructor.

Now open the lab. You'll reproduce the double-counting bug, fix it with composition, and pin down the initialization order with tests.
