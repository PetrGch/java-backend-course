Before we recap Section 1.5, try to answer three questions out loud. Pulling an answer out of your memory, even a rough one, is what makes it stick. Pause the video whenever you need a moment.

One: What does it mean that streams are lazy and vertical?

Two: How do you compute revenue per resource in one stream pipeline?

Three: When does a parallel stream make things worse?

Got your answers? Now compare them with the recap.

Quick recap of streams. Pipelines are lazy and vertical: nothing runs until a terminal operation, elements flow one at a time, short-circuiting operations like findFirst stop early, and a stream can be used once.

Collectors answer reporting questions: groupingBy with a map factory and a downstream collector, partitioningBy for yes-or-no splits, toMap with a merge function, and teeing for two results in one pass.

reduce is for immutable values, collect for containers, and primitive streams avoid boxing. And use judgment: parallel streams only for large, CPU-bound, measured work, and Optional only as a return type.

In the 1.5 lab you treated bookings as plain data, a BookingRecord, and put the logic into functions that transform that data.

Today we push that idea further. We'll model the possible states of a payment, pending, authorized, captured, refunded or failed, as a closed set of records, and let the compiler check that every function handles every state. The Result type from 1.4, with exactly two cases, Ok and Err, is the textbook example of what we'll build.
