Two terms interviewers use: raw types and heap pollution.

A raw type is a generic type used without type arguments: just List. It exists only so pre-Java-5 code still compiles. Look at the example. We assign our list of names to a raw List variable. Adding 42 through it produces only a warning. Then reading from names fails with a ClassCastException, far from the line that caused it, which is exactly the problem generics were invented to fix.

The state we've created is called heap pollution: a variable of a generic type, list of String, refers to an object that holds something else.

A legitimate source of this warning is generic varargs. A method that takes T dot dot dot items creates an array of T behind the scenes, and generic arrays are unsafe, so the compiler warns at every call. If your method only reads the array and never stores it or exposes it, mark it with SafeVarargs. List dot of is annotated exactly that way.

The senior habit for unchecked warnings: treat every one as a possible ClassCastException. Prove that the cast is safe, then suppress it on the smallest possible scope, a single local variable, with a comment explaining why it's safe. Never suppress a whole class.
