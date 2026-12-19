Let's see exactly how a polymorphic call is chosen, because interviewers like the edge cases. The variable n is declared as Notifier but points to an SmsNotifier.

When you call n dot send, the JVM looks at the runtime class of the object, SmsNotifier, and uses its version. Under the hood each class has a method table, often called a vtable, so this lookup is just an indexed jump. And when the JIT sees that only one implementation is actually used at a call site, it can inline the method completely, so polymorphism is effectively free in hot code.

Overloading is a different mechanism. If you have send with a String and send with an Object, the compiler picks one based on the declared types of the arguments, at compile time. Nothing happens at runtime.

And two things are not polymorphic at all. Fields: SmsNotifier declares its own field called channel, which hides the parent's field rather than overriding it. Reading n dot channel gives “base”, because the declared type is Notifier. Static methods: they belong to the class, not the object, so they're resolved by the declared type too. That's called hiding. Good practice is to never reuse field names in subclasses and to call static methods through the class name.
