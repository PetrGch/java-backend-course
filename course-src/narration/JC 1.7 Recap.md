Before we recap Section 1.6, try to answer three questions out loud. Pulling an answer out of your memory, even a rough one, is what makes it stick. Pause the video whenever you need a moment.

One: Why shouldn't an exhaustive switch over a sealed type have a default branch?

Two: What is a record pattern? Give an example.

Three: When do you choose data plus switches over classic polymorphism?

Got your answers? Now compare them with the recap.

Quick recap of modern Java. Switch expressions return a value, never fall through and must be exhaustive. Sealed types close a hierarchy so the compiler knows every case, and a switch over them needs no default. Type patterns and record patterns test and deconstruct in one step, with guards to refine cases. And the design rule: for a closed set of cases, use data plus exhaustive switches; for an open set of types, use polymorphism.

In the 1.6 lab, adding a Disputed state broke compilation of every payment rule until you decided how to handle it. Error handling has the same weakness: a new kind of failure is easy to forget somewhere. So today our domain exceptions form a sealed hierarchy, and the code that turns them into HTTP responses is checked for completeness too.

You also modeled a failure as data: the Failed state with a reason and a retryable flag. By the end of today you'll know when that approach beats throwing an exception.
