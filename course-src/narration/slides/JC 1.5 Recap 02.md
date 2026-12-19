Quick recap of generics. They're checked by the compiler and then erased: T becomes its bound and casts are inserted, which is why you can't write new T or create generic arrays.

Generics are invariant: a list of String isn't a list of Object. Arrays are covariant and fail at runtime with ArrayStoreException.

PECS: read from question mark extends T, write into question mark super T, and keep wildcards in parameters, not in return types.

And type tokens, a Class of T or a TypeReference, carry type information past erasure.
