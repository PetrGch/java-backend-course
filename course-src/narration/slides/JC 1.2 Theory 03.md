The equals method has a contract with five rules. Reflexive: an object equals itself. Symmetric: if x equals y, then y equals x. Transitive: if x equals y and y equals z, then x equals z. Consistent: the answer doesn't change as long as the fields used don't change. And equals with null returns false; it never throws.

On the right is the standard way to write it by hand. First an identity check as a fast path. Then an instanceof pattern, which also handles null, because null is never an instance of anything. Then compare the significant fields. And hashCode uses exactly the same fields, here through Objects dot hash.

A few details. Compare double fields with Double dot compare, because plain double equality treats negative zero and NaN in surprising ways. Compare object fields with Objects dot equals, which is null-safe. And in practice, if the class is a simple data carrier, make it a record: it generates equals, hashCode and toString from its components, correctly, every time.
