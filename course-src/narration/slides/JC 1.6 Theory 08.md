Now the design question that a senior should be able to discuss: when do you put behaviour inside the types, and when do you use data plus exhaustive switches?

Classic polymorphism puts behaviour in the types. Each payment state class overrides label, fee and capture. Adding a new type is easy: one new class with its overrides. But adding a new operation, say a refund policy, means editing every class. That's the right choice for an open set of types, like plugins or strategies, where new types appear often.

Data-oriented programming does the opposite. Records hold only data, and each operation is a function that switches over the sealed type. Adding a new operation is easy: write one new function. Adding a new type is harder, but in a good way: the moment you add a Disputed state, every exhaustive switch stops compiling, and the compiler lists exactly the places where you have to decide what a disputed payment means. That's the right choice for a closed set of cases, like states, events, messages and results.

This trade-off is known as the expression problem. And in older Java, the way to get “add operations without touching the types” was the Visitor pattern, with an accept and a visit method pair for every type. Sealed types with pattern switch give you the same compile-time safety with a fraction of the code.
