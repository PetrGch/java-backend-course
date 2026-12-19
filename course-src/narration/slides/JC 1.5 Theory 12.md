Here's what to say in an interview. A lambda implements a functional interface chosen by the target type, and captured local variables must be effectively final because the lambda copies their value.

Pipelines are lazy and vertical: nothing runs until a terminal operation, elements flow one at a time, short-circuiting operations stop early, and a stream can be used only once.

groupingBy with downstream collectors answers reporting questions. toMap needs a merge function for duplicate keys, and teeing combines two results in one pass. Use reduce for immutable values with an associative function, collect for mutable containers, and primitive streams to avoid boxing.

Parallel streams only for large, CPU-bound, well-splitting work without shared state, proven by a benchmark, and never for blocking I/O.

Optional is for return values; prefer orElseGet for expensive defaults. And gatherers, since Java 24, add custom intermediate steps like sliding windows. Now open the lab: you'll answer seven reporting questions over a hundred thousand bookings.
