Quick recap of Section 1.1. Java compiles to portable bytecode. The JVM interprets it at first and then JIT-compiles the hot code, using what it learned at runtime, which is why services get faster after warm-up.

Java is always pass-by-value. For objects, the value that gets copied is a reference, so a method can change a shared object but can never re-point the caller's variable.

Instance methods dispatch on the runtime type of the object, while overloads, fields and static methods are resolved on the declared type.

And initialization goes parent first, with a subclass's field initializers running only after super returns. That's why calling an overridable method from a constructor sees null fields.
