The newest piece: stream gatherers, final since Java 24, so available on our Java 25 baseline.

Collectors let you customize the end of a pipeline. But until Java 24 you couldn't write your own step in the middle. Things like sliding windows, running totals or grouping consecutive equal elements were awkward, usually solved by collecting everything into a list and looping. Stream dot gather adds custom intermediate operations.

The JDK ships useful ones in the Gatherers class. windowFixed splits the stream into batches of n, perfect for sending records to a database in batches of 500. windowSliding gives overlapping windows, like a seven-day moving average. scan emits every running result, like a running revenue total of ten, thirty, sixty. fold emits only the final result. And mapConcurrent maps elements on virtual threads with at most n in flight, keeping the original order, which is a neat way to call a slow service for each element with bounded concurrency.

You can also write your own Gatherer, with an initializer, an integrator and a finisher. In the lab you'll use windowSliding and scan; those two tests need Java 24 or newer.
