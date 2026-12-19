Quick recap of Section 1.2, because today we open up the collections that rely on those contracts.

Hash-based collections find the bucket with hashCode and then compare with equals inside it, so equal objects must have equal hash codes. Keys must be immutable: if a key's hash changes after you put it in, the entry gets lost, and the map still counts it.

Sorted collections use compareTo, hash collections use equals, which is why BigDecimal one point zero and one point zero zero are two elements in a HashSet but one in a TreeSet.

And records generate equals and hashCode for you, but they're only shallowly immutable, so you copy collection components in the compact constructor.
