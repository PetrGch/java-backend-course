Streams let you replace “loop, check, put into a map” code with a declaration of what you want: filter the active bookings, group them by resource, sum the prices. Done well, it's shorter and easier to read. Done badly, it's slower, harder to debug, and sometimes wrong.

We'll go in three parts. Lambdas: what they really are, the functional interfaces you need, variable capture and method references. Pipelines: laziness, how elements flow, short-circuiting, collectors for real reporting questions, and reduce versus collect. And judgment: when parallel streams help or hurt, how to use Optional well, and the stream gatherers added in Java 24.

A lambda isn't a new kind of object; it's a compact implementation of a functional interface, an interface with exactly one abstract method. The compiler decides which interface from the target type: when you assign b arrow not cancelled to a Predicate of BookingRecord, it becomes that predicate's test method.

Here are the interfaces from java dot util dot function you'll use daily. Function, T to R, used by map. Predicate, T to boolean, used by filter. Consumer, takes a T and returns nothing, used by forEach. Supplier, takes nothing and returns a T, for lazy values and factories. UnaryOperator and BinaryOperator are Functions whose input and output types match, used by replaceAll and reduce. And there are primitive versions, like IntPredicate and ToIntFunction, which avoid boxing ints into Integer objects in hot code.

When you write your own functional interface, annotate it with FunctionalInterface, so the compiler rejects a second abstract method. And a detail interviewers sometimes ask: lambdas aren't compiled to anonymous inner classes. They compile to an invokedynamic call that creates the implementation at runtime, which is cheaper, and a lambda that captures nothing is typically a single reused instance.

A lambda can use local variables from the surrounding method, but only if they're effectively final: never reassigned after initialization. Look at the example. Using limit inside removeIf is fine. But if you reassign limit afterwards, the lambda line stops compiling.

Why this rule? A lambda captures the value of a local variable, not the variable itself. Locals live on the stack of the method, and the lambda may run later, or on another thread, after the method has returned. If the variable could still change, the lambda's copy and the variable would silently disagree. So Java simply forbids it.

You'll see people work around it with a one-element array, counter zero plus plus inside forEach. It compiles, but it's a race condition the moment the stream runs in parallel, and it's not functional style. The right answer is to let the stream compute it: count, sum or collect.

Method references are shorthand for lambdas that just call one method. There are four kinds: a static method, like Integer colon colon parseInt; an instance method of whatever object comes in, like BookingRecord colon colon price; a method on a specific object, like validator colon colon check; and a constructor, like TreeMap colon colon new.

Let's see how a pipeline actually runs, because this is where most stream misconceptions come from.

A pipeline has three parts: a source, like list dot stream; zero or more intermediate operations, like filter and map; and exactly one terminal operation, like collect, count or findFirst.

Intermediate operations are lazy. Calling filter and map doesn't process anything; it only builds a recipe. Nothing runs, not even a peek that prints, until a terminal operation asks for results. In the lab you'll prove this with a test.

When it does run, it runs vertically. The first element travels through filter, then map, then the terminal operation, and only then does the second element start. That's called loop fusion: a three-stage pipeline is still one single pass over the data, and no intermediate lists are created between stages. People who imagine that filter produces a full filtered list, then map produces another list, get the performance and the side-effect order wrong.

And a stream can be consumed only once. Calling a second terminal operation throws IllegalStateException. Keep the source collection around, not the stream.

Operations fall into three groups, and knowing them explains performance.

Stateless operations, filter, map, flatMap and peek, look at each element on its own. They stream perfectly with no extra memory.

Stateful operations need to see many or all elements before they can emit anything. Sorted can't output the first element until it has seen every element, and distinct has to remember everything it has already emitted. Both buffer data in memory.

Short-circuiting operations can stop early: limit, findFirst, anyMatch, takeWhile. In the example, findFirst returns 24 after touching only one, five and twelve; seven and thirty are never processed. That's also what makes infinite streams usable: Stream dot iterate starting at one, doubling forever, is fine as long as a limit cuts it off. Without the limit, toList would never finish.

Two practical rules. Put cheap, selective filters first, so fewer elements reach expensive steps. And keep stateful operations as late as possible. A classic mistake is sorted followed by findFirst to get the smallest element: that forces the whole stream into memory and sorts it, while min with a comparator does a single pass.

Collectors are where streams pay off for backend work, because reporting questions are mostly grouping questions.

Take “revenue per resource, sorted by name, excluding cancelled bookings”. Filter out the cancelled ones, then collect with groupingBy. groupingBy takes up to three arguments. The classifier gives each element's key, here the resource. The optional map factory picks the map type, here a TreeMap so the report is sorted. And the downstream collector decides what each group turns into. Without one, each group becomes a list. Here we use reducing, starting from BigDecimal dot ZERO, mapping each booking to its price and adding them up.

Downstream collectors are composable. Counting, summingInt, averagingInt, maxBy, toSet, and mapping, which transforms elements before collecting them, like “which customers used each resource”: group by resource, mapping each booking to its customer, into a set.

partitioningBy is a special case of grouping by a boolean predicate. It always produces exactly two keys, true and false, even when one side is empty, which makes it nicer than groupingBy for yes-or-no splits.

And remember: the default map is a HashMap, with no order. If the report is shown to people or compared in tests, pass TreeMap colon colon new.

Three more collectors you'll use constantly.

toMap builds a map from a key function and a value function. Two traps. If two elements produce the same key, it throws IllegalStateException, because it refuses to guess which value you want. Pass a merge function as the third argument, and it decides. In the example, BigDecimal colon colon add turns toMap into “total spend per customer”. The second trap: toMap throws a NullPointerException on a null value, which HashMap dot put would accept.

teeing, added in Java 12, runs two collectors over the same elements in a single pass and combines their results with a function. Here: minimum and maximum price at once, combined into a PriceRange record.

joining builds a string with a delimiter, and optionally a prefix and suffix, using one StringBuilder internally.

And a frequent interview detail: stream dot toList, from Java 16, returns an unmodifiable list. Collectors dot toList today returns an ArrayList, but its documentation promises nothing about mutability, so don't rely on being able to add to it.

A few more tools. flatMap flattens nested structures: each order maps to a stream of its items, and flatMap concatenates them into one stream of items.

reduce and collect are both terminal operations that combine elements, and choosing the right one matters. reduce is for immutable values, where combining two values creates a new value: sums, maximums, BigDecimal totals. Its identity must be neutral, zero for addition, and its function must be associative, or a parallel stream gives a different answer than a sequential one.

A classic anti-pattern is using reduce to build a list, where each step copies the list and adds one element. That's O(n squared) copying. Mutable results belong in collect, which gives each thread its own container and merges them at the end. That's what toList and groupingBy do under the hood.

And avoid boxing in numeric work. A Stream of Integer allocates an object per number. mapToInt switches to an IntStream of raw ints, where sum, average and summaryStatistics work without allocation. summaryStatistics gives you count, min, max, average and sum in one pass.

Adding parallel to a stream is one word, which makes it tempting. Here's when it actually helps. All of these should be true: many elements, at least tens of thousands; real CPU work per element; a source that splits evenly, like an ArrayList, an array or IntStream dot range; no shared mutable state; and a cheap way to merge partial results.

And here's when it hurts. Parallel streams run on the common ForkJoinPool, one shared pool for the whole JVM, sized to the number of CPU cores. If your lambdas do I/O, like calling a service or a database, they block those few threads, and every other part of the application that uses the common pool stalls too. Sources that split badly, like LinkedList, Stream dot iterate or lines read from a file, give little parallelism. Order-sensitive operations like findFirst and limit on ordered data have to coordinate between threads, which costs extra. And side effects into shared collections from forEach become race conditions.

So the rule: parallel streams are a performance optimization. Keep streams sequential until a proper benchmark on production-like data proves a gain; we'll do that with JMH in Section 3.6. For I/O fan-out, like calling five services at once, use executors or virtual threads, which we cover in Chapter 2.

Optional was designed for one job: a return type for methods that may legitimately have no result, like findById. It forces the caller to decide what happens when nothing is found, instead of getting a surprise NullPointerException later.

Use it by chaining: map the booking to its customer, filter out blank names, and fall back to “guest”. Or orElseThrow with your own exception when absence is an error.

One subtle difference interviewers like. orElse with a method call always evaluates that call, even when the Optional has a value. orElseGet takes a supplier and only calls it when the Optional is empty. If the default is expensive, like a database query or creating a big object, use orElseGet.

And the don'ts. Don't use Optional for fields, method parameters or collection elements: it adds an allocation and complexity, and the JDK designers explicitly advise against it. Don't return an Optional of a list; return an empty list. Don't call get without checking; use orElseThrow, which says what it does. And never write Optional dot of with something that might be null, because that throws; use ofNullable.

The newest piece: stream gatherers, final since Java 24, so available on our Java 25 baseline.

Collectors let you customize the end of a pipeline. But until Java 24 you couldn't write your own step in the middle. Things like sliding windows, running totals or grouping consecutive equal elements were awkward, usually solved by collecting everything into a list and looping. Stream dot gather adds custom intermediate operations.

The JDK ships useful ones in the Gatherers class. windowFixed splits the stream into batches of n, perfect for sending records to a database in batches of 500. windowSliding gives overlapping windows, like a seven-day moving average. scan emits every running result, like a running revenue total of ten, thirty, sixty. fold emits only the final result. And mapConcurrent maps elements on virtual threads with at most n in flight, keeping the original order, which is a neat way to call a slow service for each element with bounded concurrency.

You can also write your own Gatherer, with an initializer, an integrator and a finisher. In the lab you'll use windowSliding and scan; those two tests need Java 24 or newer.

Here's what to say in an interview. A lambda implements a functional interface chosen by the target type, and captured local variables must be effectively final because the lambda copies their value.

Pipelines are lazy and vertical: nothing runs until a terminal operation, elements flow one at a time, short-circuiting operations stop early, and a stream can be used only once.

groupingBy with downstream collectors answers reporting questions. toMap needs a merge function for duplicate keys, and teeing combines two results in one pass. Use reduce for immutable values with an associative function, collect for mutable containers, and primitive streams to avoid boxing.

Parallel streams only for large, CPU-bound, well-splitting work without shared state, proven by a benchmark, and never for blocking I/O.

Optional is for return values; prefer orElseGet for expensive defaults. And gatherers, since Java 24, add custom intermediate steps like sliding windows. Now open the lab: you'll answer seven reporting questions over a hundred thousand bookings.
