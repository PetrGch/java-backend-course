Java 8 code still runs everywhere, and plenty of production code still looks like Java 8. But interviewers for senior roles now expect you to read and write Java 17 to 25 fluently, and to explain why these features exist.

The big change isn't one feature, it's a set that works together. Records give you plain data carriers. Sealed types close a hierarchy. Switch expressions return values. And pattern matching lets you test and take apart data in one step. Combined, they make data-oriented code both short and checked by the compiler.

We'll go in three parts: the release model and var; the core four features; and how to use them, comparing data-oriented design with classic polymorphism, plus the smaller additions from Java 22 to 25.

First, how Java ships features now, because it explains why “which Java version?” is a real interview question.

Since Java 10 there's a new release every March and every September. Every fourth release is a long-term-support release, LTS: 11, 17, 21 and now 25, released in September 2025. Most companies run an LTS and upgrade from one to the next.

Large features arrive first as previews. A preview feature is complete, but it can still change based on feedback, and you must turn it on with the enable-preview flag. APIs can also arrive as incubator modules. A few releases later they become final. Structured concurrency, for example, is still in preview in Java 25.

The table shows the features you'll use most, by version. Var and the HTTP client in 10 and 11. Switch expressions, text blocks, records and instanceof patterns between 14 and 16. Sealed classes in 17. Pattern matching for switch, record patterns, virtual threads and sequenced collections in 21. Unnamed variables and stream gatherers in 22 to 24. And in 25: flexible constructor bodies, module import declarations, compact source files and scoped values. An interview tip: say which LTS you've run in production and what you rely on from it.

Var, from Java 10, asks the compiler to infer a local variable's type from its initializer. It's a common misunderstanding that this makes Java dynamic. It doesn't. The type is inferred once, at compile time, and fixed; var count equals zero is an int forever.

Use it when the type is obvious from the right-hand side, like var bookings equals new ArrayList of BookingRecord, or when the type is long and adds noise, like a TreeMap of String to List of BookingRecord, or a Map dot Entry in a for loop.

Avoid it when the reader can't tell the type, like var result equals service dot process: now you need an IDE to read the code. Watch the diamond trap from 1.4: var list equals new ArrayList with an empty diamond gives an ArrayList of Object. Literals can surprise: var count equals zero is an int, so adding 0.5 later doesn't compile. And var gives you the concrete type, ArrayList, not the List interface.

It's not allowed for fields, parameters or return types, with a null initializer, or with a lambda, because a lambda needs a target type to know which interface it implements.

Let's start the core four with switch expressions, final since Java 14.

On the left is the old switch statement. You declare a variable, assign it in every branch, and must remember break in every case, or execution falls through into the next case. Forgetting a break is a classic bug, and the compiler says nothing.

On the right is the switch expression. Arrow cases never fall through. One case can list several labels, Saturday comma Sunday. If a case needs several statements, use a block, and return its value with yield. And because the whole switch is an expression, it produces a value you assign directly.

The most important property is exhaustiveness. A switch expression must cover every possible input, otherwise it doesn't compile. For an enum you either list every constant or add a default. That property becomes powerful in a moment, when we combine switch with sealed types.

Sealed types, final since Java 17, close a hierarchy. A sealed interface or class lists, in its permits clause, exactly which classes may extend or implement it. Nobody else can.

Here our PaymentState has exactly five states: Pending, Authorized, Captured, Refunded and Failed, each a record holding the data that belongs to that state. A captured payment has an amount and a timestamp; a failed one has a reason and whether it's retryable. Notice there's no shared status field and no nullable fields that only make sense in some states. Each state carries only what it needs.

The rules: every permitted subclass must be final, which records are automatically, or sealed itself, or non-sealed, which deliberately reopens that one branch for extension. And they must live in the same module, or in the same package if you don't use modules. When the subclasses are in the same file, you can even leave out permits.

Why does it matter? Because now the compiler knows every possible case. A switch over PaymentState needs no default branch, and the compiler checks that it's complete. And library authors can expose a type without letting outsiders implement it.

Pattern matching lets you test a value's type and pull it apart in one step.

The first form, final in Java 16, is the instanceof pattern. Before, you wrote instanceof Failed, then on the next line declared a variable and cast. Now instanceof Failed f tests, casts and binds the variable f at once, and you can use f immediately in the same condition, like and-and f dot retryable.

The second form, final in Java 21, is the pattern switch. Each case is a type pattern. A case can also have a guard with the keyword when, like case Failed f when f dot retryable. Because PaymentState is sealed and every subtype is covered, there's no default, and the compiler checks completeness.

Two rules to know. Order matters: cases are tried from top to bottom, so the guarded Failed case must come before the plain Failed case. If you put the plain one first, the compiler reports that the guarded case is dominated, unreachable, and refuses to compile. And null: a pattern switch throws NullPointerException on a null input, unless you add an explicit case null.

Record patterns, final in Java 21, go one step further: they deconstruct a record into its components in the pattern itself.

Case Authorized open paren Money amount, String code close paren matches an Authorized state and binds its two components, amount and code, using the record's accessors. You don't call any getters. You can combine this with guards: the Refunded case with when refunded equals amount means “fully refunded”, and the next Refunded case catches the partial refunds.

Patterns also nest. Money is itself a record, so case Captured of Money of var value, var currency, and var at reaches all the way inside in one line. Var in a pattern simply infers each component's type.

This exact label method is in today's lab. Read it top to bottom: it's the business rules for display, one line per situation, and the compiler guarantees that no state is forgotten.

Now the design question that a senior should be able to discuss: when do you put behaviour inside the types, and when do you use data plus exhaustive switches?

Classic polymorphism puts behaviour in the types. Each payment state class overrides label, fee and capture. Adding a new type is easy: one new class with its overrides. But adding a new operation, say a refund policy, means editing every class. That's the right choice for an open set of types, like plugins or strategies, where new types appear often.

Data-oriented programming does the opposite. Records hold only data, and each operation is a function that switches over the sealed type. Adding a new operation is easy: write one new function. Adding a new type is harder, but in a good way: the moment you add a Disputed state, every exhaustive switch stops compiling, and the compiler lists exactly the places where you have to decide what a disputed payment means. That's the right choice for a closed set of cases, like states, events, messages and results.

This trade-off is known as the expression problem. And in older Java, the way to get “add operations without touching the types” was the Visitor pattern, with an accept and a visit method pair for every type. Sealed types with pattern switch give you the same compile-time safety with a fraction of the code.

Finally, the smaller additions from Java 22 to 25 that you'll see in modern code.

Unnamed variables, final in Java 22: an underscore marks something you must declare but won't use, like a record component you don't need in a pattern, or an exception variable in a catch block. It tells the reader, and the compiler, that ignoring it is intentional.

Flexible constructor bodies, final in Java 25: until now, super had to be the very first statement in a constructor, so validating or transforming arguments needed awkward static helper methods. Now you can run statements before super, as long as they don't use the object being constructed. Here we strip the raw name and reject blanks before passing it to the parent.

Module import declarations, also in 25: import module java dot base imports every package exported by that module, handy for scripts and examples.

And compact source files with instance main methods: a file can contain just void main, with no class declaration and no static, and you print with IO dot println. Run it with java Hello dot java. It's aimed at learning and scripting, but it's also great for quick experiments while you study.

Here's what to say in an interview. Java ships every six months, with an LTS every two years, 21 and 25 being the current ones, and big features arrive as previews first.

Var infers a fixed static type; use it when the type is obvious or noisy, never when it hides meaning.

Switch expressions return values, never fall through, and must be exhaustive. Sealed types close a hierarchy, so a switch over them needs no default and is checked for completeness. Type patterns and record patterns test and deconstruct in one step, guards refine cases, and you have to mind case order and null.

And the design rule: for a closed set of cases, use data plus exhaustive switches; for an open set of types, use polymorphism; and the Visitor pattern is the legacy workaround. Now open the lab: you'll model payment states, write the rules as exhaustive switches, and then watch the compiler find every place to update when a new state appears.
