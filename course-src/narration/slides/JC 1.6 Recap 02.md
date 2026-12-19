Quick recap of streams. Pipelines are lazy and vertical: nothing runs until a terminal operation, elements flow one at a time, short-circuiting operations like findFirst stop early, and a stream can be used once.

Collectors answer reporting questions: groupingBy with a map factory and a downstream collector, partitioningBy for yes-or-no splits, toMap with a merge function, and teeing for two results in one pass.

reduce is for immutable values, collect for containers, and primitive streams avoid boxing. And use judgment: parallel streams only for large, CPU-bound, measured work, and Optional only as a return type.
