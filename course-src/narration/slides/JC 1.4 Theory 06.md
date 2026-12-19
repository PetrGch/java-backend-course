Type parameters can have bounds. T extends X restricts which types callers can use, and in exchange, inside the method, you can call X's methods on a T. If T extends Comparable, you can call compareTo.

The most famous signature is the JDK's max: T extends Comparable of question mark super T. Why the super? Take LocalDate. Its compareTo isn't declared on LocalDate itself; LocalDate implements Comparable of ChronoLocalDate, a supertype. With the naive bound, T extends Comparable of T, calling max on a list of LocalDates doesn't compile, because LocalDate isn't Comparable of LocalDate. With question mark super T it compiles, because comparing to a supertype is good enough. The lab proves this with a test.

You can also have multiple bounds, a class first and then interfaces, joined with an ampersand. And recursive bounds, like the JDK's Enum of E extends Enum of E, which lets every enum be comparable only to its own type.

A practical rule for API design: if a type appears only once in the signature, a wildcard is enough. If it links two places, like the input and the output, or two parameters that must match, use a named type parameter.
