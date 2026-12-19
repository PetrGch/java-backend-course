Before we recap Section 1.4, try to answer three questions out loud. Pulling an answer out of your memory, even a rough one, is what makes it stick. Pause the video whenever you need a moment.

One: What is type erasure, and what can't you write because of it?

Two: When do you use question mark extends T and when question mark super T?

Three: How does Jackson read a a list of Booking if generic types are erased?

Got your answers? Now compare them with the recap.

Quick recap of generics. They're checked by the compiler and then erased: T becomes its bound and casts are inserted, which is why you can't write new T or create generic arrays.

Generics are invariant: a list of String isn't a list of Object. Arrays are covariant and fail at runtime with ArrayStoreException.

PECS: read from question mark extends T, write into question mark super T, and keep wildcards in parameters, not in return types.

And type tokens, a Class of T or a TypeReference, carry type information past erasure.

In the 1.4 lab you already wrote functional code without calling it that. Result dot map took a Function of question mark super T, question mark extends U: it consumes a T and produces a U. That's exactly the signature of Stream dot map. And you chained flatMap, map and orElse instead of writing try-catch blocks.

Today we apply the same style to whole datasets. A stream is a pipeline of such functions, run lazily over many elements. If your lab is done, you have 38 passing tests.
