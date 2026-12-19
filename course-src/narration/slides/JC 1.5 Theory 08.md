A few more tools. flatMap flattens nested structures: each order maps to a stream of its items, and flatMap concatenates them into one stream of items.

reduce and collect are both terminal operations that combine elements, and choosing the right one matters. reduce is for immutable values, where combining two values creates a new value: sums, maximums, BigDecimal totals. Its identity must be neutral, zero for addition, and its function must be associative, or a parallel stream gives a different answer than a sequential one.

A classic anti-pattern is using reduce to build a list, where each step copies the list and adds one element. That's O(n squared) copying. Mutable results belong in collect, which gives each thread its own container and merges them at the end. That's what toList and groupingBy do under the hood.

And avoid boxing in numeric work. A Stream of Integer allocates an object per number. mapToInt switches to an IntStream of raw ints, where sum, average and summaryStatistics work without allocation. summaryStatistics gives you count, min, max, average and sum in one pass.
