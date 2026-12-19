In the 1.3 lab you built your own HashMap with buckets, chains and resizing, and watched a constant hashCode turn a thousand entries into a single chain.

Look at one line in it again. To create the table, we wrote new Node of default capacity, with a cast and an unchecked warning suppression. We couldn't simply write new Node of K comma V, array of sixteen. That restriction comes from type erasure, which is today's first topic: at runtime there is no K and no V, so Java can't create an array that would check them. If your lab is done, you have 30 passing tests.
