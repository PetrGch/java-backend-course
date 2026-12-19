Invariance is safe, but too strict. A method that sums a list of Number should also accept a list of Integer. Wildcards solve that.

Question mark extends T means: a list of some subtype of T, I don't know which. You can read elements and treat them as T, because whatever the real type is, it's a T. But you can't add anything except null, because the compiler doesn't know whether the list really holds Integers or BigDecimals. So extends is for producers, things you read from. The sum method takes a list of question mark extends Number and accepts lists of Integer, BigDecimal, anything numeric.

Question mark super T means: a list of T or some supertype of T. Now adding a T is always safe, because the list can hold T. But reading gives you only Object. So super is for consumers, things you write into. A fill method with a list of question mark super Integer accepts lists of Integer, Number and Object.

Joshua Bloch's mnemonic is PECS: producer extends, consumer super. The JDK's Collections dot copy is the textbook example: the source is a producer of T, so extends; the destination is a consumer of T, so super.

Two practical rules. Put wildcards in method parameters of public APIs, where they make callers' lives easier. Don't return wildcard types, because then every caller has to deal with them. And a plain question mark means any type, where you only use Object's methods.
