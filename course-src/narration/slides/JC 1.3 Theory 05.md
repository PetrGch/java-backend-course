Now the most-asked collections question: how does HashMap work? Let's walk through put step by step. You'll implement exactly this in the lab.

Step one: hash and spread. HashMap calls hashCode, then XORs the value with itself shifted right by sixteen bits. Why? The bucket is chosen from the low bits only, so without this mixing, keys whose hash codes differ only in the high bits would all collide.

Step two: the index. The table capacity is always a power of two, so n minus one, ANDed with the hash, gives the same result as hash modulo n, but much faster.

Step three: the bucket. If it's empty, a new node goes in. Otherwise HashMap walks the chain. For each node it compares the stored hash first, a cheap integer check, and only then calls equals. If it finds the key, it replaces the value and returns the old one.

Step four: treeify. If one bucket's chain grows beyond eight nodes, and the table has at least sixty-four buckets, the chain turns into a red-black tree. That caps the worst case at O(log n) instead of O(n), which matters when keys have bad hash codes, or when an attacker crafts colliding keys.

Step five: resize. When the number of entries exceeds capacity times the load factor, 0.75 by default, the table doubles. Because capacity is a power of two, each node either stays at its index or moves to index plus the old capacity, so the redistribution is cheap to compute.
