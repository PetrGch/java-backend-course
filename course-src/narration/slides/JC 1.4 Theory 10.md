Here's what to say in an interview. Generics move type errors from runtime to compile time. They're implemented by erasure: T becomes its bound, casts are inserted, and there's only one class at runtime. That's why you can't write new T, create generic arrays, use instanceof with a type argument, or overload on type arguments alone.

Generics are invariant, while arrays are covariant and checked at runtime with ArrayStoreException.

PECS: read from question mark extends T, write into question mark super T, as in Collections dot copy. Put wildcards in parameters, not in return types. And the bound T extends Comparable of question mark super T accepts types like LocalDate that compare through a supertype.

Finally, avoid raw types, suppress unchecked warnings only after proving the cast safe and on the smallest scope, and use type tokens to carry types past erasure. Now open the lab: you'll write PECS utilities, a Result type and a type-safe event bus.
