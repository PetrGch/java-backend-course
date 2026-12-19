Var, from Java 10, asks the compiler to infer a local variable's type from its initializer. It's a common misunderstanding that this makes Java dynamic. It doesn't. The type is inferred once, at compile time, and fixed; var count equals zero is an int forever.

Use it when the type is obvious from the right-hand side, like var bookings equals new ArrayList of BookingRecord, or when the type is long and adds noise, like a TreeMap of String to List of BookingRecord, or a Map dot Entry in a for loop.

Avoid it when the reader can't tell the type, like var result equals service dot process: now you need an IDE to read the code. Watch the diamond trap from 1.4: var list equals new ArrayList with an empty diamond gives an ArrayList of Object. Literals can surprise: var count equals zero is an int, so adding 0.5 later doesn't compile. And var gives you the concrete type, ArrayList, not the List interface.

It's not allowed for fields, parameters or return types, with a null initializer, or with a lambda, because a lambda needs a target type to know which interface it implements.
