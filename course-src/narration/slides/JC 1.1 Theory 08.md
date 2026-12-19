Java has four kinds of nested classes, and the differences have real consequences.

A static nested class is simply a class declared inside another one. It has no connection to any outer object. This is the one you want most of the time, for example a Builder, or a small helper type like Map dot Entry.

An inner class, a non-static nested class, is different: every instance secretly holds a reference to the outer object that created it. That's useful for an iterator that walks the outer object's data. But it's also a classic memory leak: if you hand an inner object to something long-lived, like a cache or a listener registry, it keeps the whole outer object alive, with everything it references.

A local class is declared inside a method and can use the method's effectively final local variables. You'll rarely need it.

An anonymous class is an unnamed one-off implementation. Since Java 8, lambdas replaced most of them. One subtle difference interviewers ask about: inside a lambda, this means the enclosing object; inside an anonymous class, this means the anonymous object itself.

So the rule of thumb is: make nested classes static unless they really need the outer instance.
