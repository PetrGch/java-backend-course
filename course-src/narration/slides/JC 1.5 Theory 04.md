Let's see how a pipeline actually runs, because this is where most stream misconceptions come from.

A pipeline has three parts: a source, like list dot stream; zero or more intermediate operations, like filter and map; and exactly one terminal operation, like collect, count or findFirst.

Intermediate operations are lazy. Calling filter and map doesn't process anything; it only builds a recipe. Nothing runs, not even a peek that prints, until a terminal operation asks for results. In the lab you'll prove this with a test.

When it does run, it runs vertically. The first element travels through filter, then map, then the terminal operation, and only then does the second element start. That's called loop fusion: a three-stage pipeline is still one single pass over the data, and no intermediate lists are created between stages. People who imagine that filter produces a full filtered list, then map produces another list, get the performance and the side-effect order wrong.

And a stream can be consumed only once. Calling a second terminal operation throws IllegalStateException. Keep the source collection around, not the stream.
