In this section we cover the language model: how your Java code turns into a running program, how arguments actually travel into methods, and how to use objects and inheritance without falling into the traps that show up both in production code and in interviews.

We go in three blocks. First the platform: the JDK, the JRE and the JVM, bytecode and the JIT compiler, and pass-by-value. Then objects: the four pillars of object-oriented programming, explained by what they protect you from, how polymorphism really dispatches a call, composition versus inheritance, and interfaces versus abstract classes. Finally the details that interviewers like to probe: nested classes, static and final, access levels, and the exact order in which a class and an object get initialized.

Let's start with what actually happens to your code. You write Booking dot java. The javac compiler turns it into Booking dot class, which holds bytecode: instructions for a virtual machine, not for your real CPU. That is why the same class file runs on Windows, macOS and Linux.

The JVM takes it from there. The class loader finds the class file, verifies that the bytecode is safe and well-formed, and links it. Then the interpreter starts executing immediately, so startup is fast. While it runs, the JVM counts how often each method and loop executes. Code that gets hot is handed to the JIT, the just-in-time compiler, which turns it into optimized machine code, using what it observed at runtime, for example which implementation of an interface is actually called. That is why Java services get faster after warm-up. All of this runs on top of memory the JVM manages for you: the heap for objects, a stack per thread, metaspace for class metadata, and the garbage collector that frees objects nothing can reach anymore.

Now the three names people mix up. The JDK is the development kit: the compiler, tools like jshell, jcmd and jlink, plus a runtime. The JRE is just a runtime. Since Java 11 you do not download a separate JRE; if you need a small runtime for a container, you build one with jlink. The JVM is the engine itself. There is one specification and several implementations, such as HotSpot, which is what OpenJDK builds use, and OpenJ9.

Here is a classic interview question: is Java pass-by-value or pass-by-reference? The precise answer is: always pass-by-value. When you call a method, it gets a copy of each argument. For an int, the copy is the number itself. For an object, your variable does not hold the object; it holds a reference, a kind of address. The method receives a copy of that reference.

Look at the picture. The caller's variable a holds reference number seven, pointing to a Point on the heap. Inside the method, the parameter p holds another copy of the same reference. If the method writes p dot x equals 99, it changes the one shared object, and the caller sees 99. But if the method writes p equals new Point, it only moves its own copy to object number nine. The caller's a still points to number seven.

Why does this matter beyond the interview? It explains why a method can't “swap” two objects for its caller, why returning a new object is the clean way to produce a changed value, and why passing a mutable object into a method is a form of shared state you should be deliberate about.

You know the four pillars by name. In an interview, explain them by what they protect you from.

Encapsulation means state is private and only changes through methods that enforce the rules. If a booking can only be cancelled through its cancel method, and that method also triggers the refund, then no code anywhere can produce a booking that is cancelled but still charged. Encapsulation protects invariants, the rules that must always hold.

Abstraction means exposing what something does and hiding how. Your booking code depends on a payment gateway's charge method, not on a vendor's HTTP calls. When you switch vendors, callers don't change. Abstraction protects you against change.

Inheritance lets a subclass reuse the type and the code of its parent. It's right for a genuine “is-a” relationship, but it ties the child to the parent's internal behaviour, and we'll see the bug that causes in two slides.

Polymorphism means one call, many behaviours. Notifier dot send runs the email, SMS or push version depending on the actual object at runtime. That lets you add a new channel without touching the code that calls send.

Let's see exactly how a polymorphic call is chosen, because interviewers like the edge cases. The variable n is declared as Notifier but points to an SmsNotifier.

When you call n dot send, the JVM looks at the runtime class of the object, SmsNotifier, and uses its version. Under the hood each class has a method table, often called a vtable, so this lookup is just an indexed jump. And when the JIT sees that only one implementation is actually used at a call site, it can inline the method completely, so polymorphism is effectively free in hot code.

Overloading is a different mechanism. If you have send with a String and send with an Object, the compiler picks one based on the declared types of the arguments, at compile time. Nothing happens at runtime.

And two things are not polymorphic at all. Fields: SmsNotifier declares its own field called channel, which hides the parent's field rather than overriding it. Reading n dot channel gives “base”, because the declared type is Notifier. Static methods: they belong to the class, not the object, so they're resolved by the declared type too. That's called hiding. Good practice is to never reuse field names in subclasses and to call static methods through the class name.

Now the bug that explains why everyone says “favour composition over inheritance”. This example is from Effective Java, and it's worth knowing by heart.

We want a set that counts how many elements were ever added. The obvious move is to extend HashSet and override add and addAll to increment a counter. We add three elements with addAll, and the counter says six. Why? Because HashSet's addAll is implemented by calling add for each element. Our addAll counts three, then calls super dot addAll, which calls our overridden add three more times.

The real problem isn't this particular bug. It's that our subclass silently depends on an implementation detail of its parent, a detail that's not part of the documented contract and can change in a future JDK. That's the fragile base class problem: a change inside the parent breaks children it has never heard of.

The fix is composition. Instead of extending HashSet, we hold any Set in a private field and forward each method to it. Now our add is only called by our own callers, the count is correct, and as a bonus the wrapper works with any set implementation: a HashSet, a TreeSet, even a concurrent set. In the lab you'll build both versions and prove the difference with tests.

So when is inheritance right? When the child genuinely is a kind of the parent, and the parent was designed for extension and documents how it calls its own methods, or when you own both classes and they change together.

A frequent question: interface or abstract class? Here's the comparison. An interface has no instance state, just constants. Since Java 8 it can have default methods with a body, and static methods; since Java 9, private helper methods too. An abstract class can have fields, constructors and methods of any access level.

The biggest practical difference is that a class can implement many interfaces but extend only one class. So interfaces describe capabilities or contracts, like Comparable or a PaymentGateway, while an abstract class is a partial implementation shared by close relatives.

My recommended default: define your type as an interface. If implementations share real code, add an abstract skeleton class next to it, the way the JDK has the List interface and the AbstractList class. Callers depend on the interface, and implementers can still reuse the skeleton.

And know the diamond rule for default methods. If a class implements two interfaces that both provide the same default method, the compiler forces the class to override it, and the class can call A dot super dot m to choose one. Also, a method inherited from a class always wins over an interface default. That rule keeps old classes working when an interface later gains a default method.

Java has four kinds of nested classes, and the differences have real consequences.

A static nested class is simply a class declared inside another one. It has no connection to any outer object. This is the one you want most of the time, for example a Builder, or a small helper type like Map dot Entry.

An inner class, a non-static nested class, is different: every instance secretly holds a reference to the outer object that created it. That's useful for an iterator that walks the outer object's data. But it's also a classic memory leak: if you hand an inner object to something long-lived, like a cache or a listener registry, it keeps the whole outer object alive, with everything it references.

A local class is declared inside a method and can use the method's effectively final local variables. You'll rarely need it.

An anonymous class is an unnamed one-off implementation. Since Java 8, lambdas replaced most of them. One subtle difference interviewers ask about: inside a lambda, this means the enclosing object; inside an anonymous class, this means the anonymous object itself.

So the rule of thumb is: make nested classes static unless they really need the outer instance.

Next, static, final and access levels.

Static means the member belongs to the class, not to any object, so there's one copy per class loader. Static fields are global mutable state: every thread shares them and tests can't easily reset them, so use them for constants and stateless helpers, not for data.

Final means different things in different places. A final variable can be assigned only once. A final method can't be overridden. A final class can't be extended; String is the famous example, and that's part of why it can be trusted as immutable. Final fields also come with a guarantee from the Java memory model: once the constructor finishes, other threads see the final fields fully set. We'll use that in Chapter 2. And a common trap: a final list only fixes the reference. You can still add elements. Final doesn't mean immutable.

Finally access levels. Private is the class only. No modifier means package-private: visible inside the same package, which is great for hiding implementation classes. Protected adds subclasses in other packages, and note that protected also includes the package. Public is visible everywhere. The senior habit is to start with the narrowest access and widen it only when you need to.

Last topic: the exact order of initialization. This looks academic, but it explains real bugs.

Static initialization happens once per class, the first time the class is actively used, for example when you create an instance or call a static method. Parent first: Base's static fields and static blocks, then Derived's, in the order they're written.

Then, every time you create a Derived object, the order is: Base's field initializers and instance blocks, then Base's constructor body, then Derived's field initializers and instance blocks, and only then Derived's constructor body. The reason is that every constructor starts by calling super, explicitly or implicitly, and a subclass's field initializers run right after that super call returns.

Here's the trap. Suppose Base's constructor calls describe, an overridable method, and Derived overrides it to print its name field. Polymorphism works even inside a constructor, so the Derived version runs, but at step four. Derived's field initializer hasn't run yet, so name is null. Even a final field. You get “name equals null”, or a NullPointerException in real code.

The rule: never call overridable methods from a constructor. Make those methods private or final, or do the work in a static factory method after construction. In the lab you'll log every step of this sequence and pin it down with a test.

Let's wrap up with the sentences you should be able to say in an interview without notes.

Java compiles to portable bytecode. The JVM interprets it first, then JIT-compiles the hot code with information it collected at runtime.

Java is always pass-by-value. For objects the value is a reference, so a method can mutate a shared object but can't reassign the caller's variable.

Instance methods dispatch on the runtime type. Overloads, fields and static methods are resolved on the declared type.

Prefer composition, because inheritance couples you to the parent's undocumented self-use. That's the fragile base class problem.

Use interfaces to define types and abstract skeleton classes to share code, and make nested classes static unless they need the outer object.

And initialization runs parent first, so never call an overridable method from a constructor.

Now open the lab. You'll reproduce the double-counting bug, fix it with composition, and pin down the initialization order with tests.
