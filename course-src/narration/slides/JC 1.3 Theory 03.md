ArrayList is a resizable array, and it's the list you should reach for by default. Inside there's an array called elementData. Size is how many elements you have; capacity is the length of the array. In the picture, seven slots are used and three are spare.

Get by index is a single array read, constant time. Add at the end usually just writes into the next free slot. When the array is full, ArrayList allocates a new one about one and a half times bigger and copies everything across with System dot arraycopy. That copy is O(n), but it happens rarely, and spread over all the cheap adds it averages out to constant time. That's what “amortized O(1)” means.

The costs are in the middle. Inserting at index two shifts every later element one slot to the right, so it's O(n). Same for removing. And contains or indexOf scan the whole array.

Its big strength is contiguous memory. Modern CPUs load memory in cache lines, so walking an array is extremely fast. Tips: if you know the final count, pre-size the list, and when you treat it like a stack, remove from the end, never from the front.
