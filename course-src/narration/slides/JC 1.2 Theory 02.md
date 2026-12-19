To understand the contracts, look at how a HashMap finds a key, because that's where they matter most. A lookup is two steps. First, the map calls hashCode on your key and uses the result to pick one bucket out of an array. Second, inside that bucket, it calls equals on the few entries there until one matches.

Now imagine two objects that are equal, but return different hash codes. You put one in the map. Later you look up with the other. Its hash code points to a different bucket, and equals is never even called on the right entry. The map says “not found”, although an equal key is sitting right there.

That's why the contract links the two methods: if two objects are equal, they must have the same hash code. The reverse isn't required. Two different objects can share a hash code; that's a collision, and it only costs a bit of speed because equals sorts it out inside the bucket.
