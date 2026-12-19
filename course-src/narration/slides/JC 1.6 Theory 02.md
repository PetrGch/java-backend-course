First, how Java ships features now, because it explains why “which Java version?” is a real interview question.

Since Java 10 there's a new release every March and every September. Every fourth release is a long-term-support release, LTS: 11, 17, 21 and now 25, released in September 2025. Most companies run an LTS and upgrade from one to the next.

Large features arrive first as previews. A preview feature is complete, but it can still change based on feedback, and you must turn it on with the enable-preview flag. APIs can also arrive as incubator modules. A few releases later they become final. Structured concurrency, for example, is still in preview in Java 25.

The table shows the features you'll use most, by version. Var and the HTTP client in 10 and 11. Switch expressions, text blocks, records and instanceof patterns between 14 and 16. Sealed classes in 17. Pattern matching for switch, record patterns, virtual threads and sequenced collections in 21. Unnamed variables and stream gatherers in 22 to 24. And in 25: flexible constructor bodies, module import declarations, compact source files and scoped values. An interview tip: say which LTS you've run in production and what you rely on from it.
