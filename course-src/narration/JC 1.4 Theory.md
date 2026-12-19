Generics let the compiler check types that, before Java 5, were only checked at runtime through casts. That sounds simple, but generics are one of the areas where senior interviews go deep: what exactly the compiler checks, what disappears at runtime, and how to design an API that is both safe and flexible.

We'll go in three parts. The model: why generics exist, what type erasure is, and what it forbids. Variance: why a list of strings isn't a list of objects, why arrays behave differently, and how wildcards and bounds fix the inflexibility, with the PECS rule. And in practice: generic methods and type inference, raw types and heap pollution, and type tokens, the trick that libraries like Jackson and Spring use to carry types past erasure.

Why do generics exist? Look at the code before Java 5. A list held plain Objects. You could add a Booking and then, by mistake, a String, and it compiled fine. The error appeared only when someone read the element and cast it to Booking: a ClassCastException at runtime, possibly in production, and far from the line that actually caused it.

With generics, you declare a list of Booking. Adding a String is now a compile error on the exact line that's wrong, and reading needs no cast.

So generics give you three things. Safety: wrong types are rejected where they're written, not where they're read. Clarity: a signature like a Map from BookingId to Booking documents exactly what goes in. And reuse: one SimpleHashMap of K and V, like the one you wrote yesterday, works for any key and value types.

Here's the key fact about Java generics: they exist only for the compiler. The compiler checks your generic types, then erases them. A type parameter T becomes its bound, which is Object if you didn't declare one, and the compiler inserts casts wherever values come out. So a list of String compiles to a plain List, and get becomes get plus a cast to String. The bytecode looks just like code written before Java 5, which was the whole point: old libraries kept working with new code.

One consequence: an ArrayList of String and an ArrayList of Integer are the same class at runtime.

And here's what erasure forbids, with the workarounds. You can't write new T, because there's no T at runtime; pass a Supplier of T instead. You can't create an array of T or an array of a generic type, because arrays check their element type at runtime and would need the real type; use a List, or cast an Object array as we did in SimpleHashMap. You can't use instanceof with a concrete type argument; only list of question mark can be checked. You can't overload two methods that differ only in type arguments, because after erasure they have the same signature. And a static field can't use T, because there's only one static per class, shared by every parameterization.

Now variance, the part that confuses most people. A String is an Object. So is a list of String a list of Object? No. Look why. If it were, line two would compile: we'd assign our list of names to a variable of type list of Object. Then we could add the integer 42 through that variable. Now a list that promises to hold only strings contains an integer, and the next get blows up with a ClassCastException. So the compiler rejects line two. Generic types are invariant: list of A and list of B are unrelated types, no matter how A and B are related.

Arrays are different, for historical reasons. Arrays existed long before generics and are covariant: a String array is an Object array. To stay safe, the JVM checks every single store into an array at runtime. Assigning 42 into an Object array that's really a String array throws ArrayStoreException.

So generics catch this mistake at compile time, arrays catch it at runtime. Mixing the two models is why generic arrays are forbidden, and it's one more reason APIs prefer lists over arrays.

Invariance is safe, but too strict. A method that sums a list of Number should also accept a list of Integer. Wildcards solve that.

Question mark extends T means: a list of some subtype of T, I don't know which. You can read elements and treat them as T, because whatever the real type is, it's a T. But you can't add anything except null, because the compiler doesn't know whether the list really holds Integers or BigDecimals. So extends is for producers, things you read from. The sum method takes a list of question mark extends Number and accepts lists of Integer, BigDecimal, anything numeric.

Question mark super T means: a list of T or some supertype of T. Now adding a T is always safe, because the list can hold T. But reading gives you only Object. So super is for consumers, things you write into. A fill method with a list of question mark super Integer accepts lists of Integer, Number and Object.

Joshua Bloch's mnemonic is PECS: producer extends, consumer super. The JDK's Collections dot copy is the textbook example: the source is a producer of T, so extends; the destination is a consumer of T, so super.

Two practical rules. Put wildcards in method parameters of public APIs, where they make callers' lives easier. Don't return wildcard types, because then every caller has to deal with them. And a plain question mark means any type, where you only use Object's methods.

Type parameters can have bounds. T extends X restricts which types callers can use, and in exchange, inside the method, you can call X's methods on a T. If T extends Comparable, you can call compareTo.

The most famous signature is the JDK's max: T extends Comparable of question mark super T. Why the super? Take LocalDate. Its compareTo isn't declared on LocalDate itself; LocalDate implements Comparable of ChronoLocalDate, a supertype. With the naive bound, T extends Comparable of T, calling max on a list of LocalDates doesn't compile, because LocalDate isn't Comparable of LocalDate. With question mark super T it compiles, because comparing to a supertype is good enough. The lab proves this with a test.

You can also have multiple bounds, a class first and then interfaces, joined with an ampersand. And recursive bounds, like the JDK's Enum of E extends Enum of E, which lets every enum be comparable only to its own type.

A practical rule for API design: if a type appears only once in the signature, a wildcard is enough. If it links two places, like the input and the output, or two parameters that must match, use a named type parameter.

A generic method declares its own type parameter, in angle brackets before the return type, like this repeat method. You rarely have to write the type argument when calling it, because the compiler infers it.

Inference looks at two places. First the arguments: repeat of “x” infers T as String. Then the target type: the variable, return type or parameter that receives the result. That's how Collections dot emptyList knows to return a list of Booking when assigned to one, and how the diamond operator works on new HashMap. Lambdas get their types the same way, from the target.

Sometimes inference can't decide, for example when the result is passed into an overloaded method. Then you give an explicit type witness: Collections dot, angle brackets Booking, emptyList.

One trap with var. If you write var list equals new ArrayList with a diamond, there's no target type to infer from, so you get an ArrayList of Object. With var, always put the type argument on the right-hand side.

Two terms interviewers use: raw types and heap pollution.

A raw type is a generic type used without type arguments: just List. It exists only so pre-Java-5 code still compiles. Look at the example. We assign our list of names to a raw List variable. Adding 42 through it produces only a warning. Then reading from names fails with a ClassCastException, far from the line that caused it, which is exactly the problem generics were invented to fix.

The state we've created is called heap pollution: a variable of a generic type, list of String, refers to an object that holds something else.

A legitimate source of this warning is generic varargs. A method that takes T dot dot dot items creates an array of T behind the scenes, and generic arrays are unsafe, so the compiler warns at every call. If your method only reads the array and never stores it or exposes it, mark it with SafeVarargs. List dot of is annotated exactly that way.

The senior habit for unchecked warnings: treat every one as a possible ClassCastException. Prove that the cast is safe, then suppress it on the smallest possible scope, a single local variable, with a comment explaining why it's safe. Never suppress a whole class.

Last topic: type tokens, the trick for carrying a type past erasure. A Class object, like BookingCreated dot class, is available at runtime and is typed as Class of T. So if a method takes a Class of T, it knows T at runtime, and it can use type dot cast to perform a checked cast.

In the lab you'll build an event bus with this. Subscribe takes the event class and a consumer of question mark super T. Publish looks up handlers for that class and calls them with type dot cast of the event. One map holds handlers for many unrelated event types, yet every call is type-safe. Effective Java calls this a type-safe heterogeneous container.

Class tokens have a limit: they can't express a parameterized type. There's no such thing as List of Booking dot class. Libraries solve this with super type tokens. When you create an anonymous subclass, like new TypeReference of List of Booking with empty braces, the class file of that anonymous subclass records its generic superclass, and reflection can read it back. That's why you write exactly this in Jackson with TypeReference and in Spring with ParameterizedTypeReference when you deserialize a list of bookings from JSON.

Here's what to say in an interview. Generics move type errors from runtime to compile time. They're implemented by erasure: T becomes its bound, casts are inserted, and there's only one class at runtime. That's why you can't write new T, create generic arrays, use instanceof with a type argument, or overload on type arguments alone.

Generics are invariant, while arrays are covariant and checked at runtime with ArrayStoreException.

PECS: read from question mark extends T, write into question mark super T, as in Collections dot copy. Put wildcards in parameters, not in return types. And the bound T extends Comparable of question mark super T accepts types like LocalDate that compare through a supertype.

Finally, avoid raw types, suppress unchecked warnings only after proving the cast safe and on the smallest scope, and use type tokens to carry types past erasure. Now open the lab: you'll write PECS utilities, a Result type and a type-safe event bus.
