A lambda can use local variables from the surrounding method, but only if they're effectively final: never reassigned after initialization. Look at the example. Using limit inside removeIf is fine. But if you reassign limit afterwards, the lambda line stops compiling.

Why this rule? A lambda captures the value of a local variable, not the variable itself. Locals live on the stack of the method, and the lambda may run later, or on another thread, after the method has returned. If the variable could still change, the lambda's copy and the variable would silently disagree. So Java simply forbids it.

You'll see people work around it with a one-element array, counter zero plus plus inside forEach. It compiles, but it's a race condition the moment the stream runs in parallel, and it's not functional style. The right answer is to let the stream compute it: count, sum or collect.

Method references are shorthand for lambdas that just call one method. There are four kinds: a static method, like Integer colon colon parseInt; an instance method of whatever object comes in, like BookingRecord colon colon price; a method on a specific object, like validator colon colon check; and a constructor, like TreeMap colon colon new.
