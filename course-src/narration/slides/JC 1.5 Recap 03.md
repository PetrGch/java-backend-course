In the 1.4 lab you already wrote functional code without calling it that. Result dot map took a Function of question mark super T, question mark extends U: it consumes a T and produces a U. That's exactly the signature of Stream dot map. And you chained flatMap, map and orElse instead of writing try-catch blocks.

Today we apply the same style to whole datasets. A stream is a pipeline of such functions, run lazily over many elements. If your lab is done, you have 38 passing tests.
