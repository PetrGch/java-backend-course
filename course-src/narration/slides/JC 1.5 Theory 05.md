Operations fall into three groups, and knowing them explains performance.

Stateless operations, filter, map, flatMap and peek, look at each element on its own. They stream perfectly with no extra memory.

Stateful operations need to see many or all elements before they can emit anything. Sorted can't output the first element until it has seen every element, and distinct has to remember everything it has already emitted. Both buffer data in memory.

Short-circuiting operations can stop early: limit, findFirst, anyMatch, takeWhile. In the example, findFirst returns 24 after touching only one, five and twelve; seven and thirty are never processed. That's also what makes infinite streams usable: Stream dot iterate starting at one, doubling forever, is fine as long as a limit cuts it off. Without the limit, toList would never finish.

Two practical rules. Put cheap, selective filters first, so fewer elements reach expensive steps. And keep stateful operations as late as possible. A classic mistake is sorted followed by findFirst to get the smallest element: that forces the whole stream into memory and sorts it, while min with a comparator does a single pass.
