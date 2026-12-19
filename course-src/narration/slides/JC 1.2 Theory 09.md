Strings deserve their own slides because they're the most used objects in any backend.

String is immutable for three reasons. Security: once code has checked a file name or a URL, nobody can change it afterwards. Performance: the hash code is computed once and cached, which makes strings fast map keys. And sharing: because they can't change, identical literals can share one object in the string pool.

Since Java 9, strings are compact: internally a byte array, using one byte per character when all characters fit in Latin-1, and two bytes otherwise. For typical ASCII-heavy backend data, that halves the memory used by strings.

Now the pool and the classic trap. Two identical literals, a and b, point to the same pooled object, so a double-equals b is true. New String always creates a separate object, so a double-equals c is false, while equals compares content and says true. Calling intern returns the pooled instance. That's why “double equals worked in my test” is so dangerous: in the test both values were literals. Strings that come from user input, files, the network or concatenation at runtime are new objects. Always compare strings with equals.
