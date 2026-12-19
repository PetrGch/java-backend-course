Finally, the smaller additions from Java 22 to 25 that you'll see in modern code.

Unnamed variables, final in Java 22: an underscore marks something you must declare but won't use, like a record component you don't need in a pattern, or an exception variable in a catch block. It tells the reader, and the compiler, that ignoring it is intentional.

Flexible constructor bodies, final in Java 25: until now, super had to be the very first statement in a constructor, so validating or transforming arguments needed awkward static helper methods. Now you can run statements before super, as long as they don't use the object being constructed. Here we strip the raw name and reject blanks before passing it to the parent.

Module import declarations, also in 25: import module java dot base imports every package exported by that module, handy for scripts and examples.

And compact source files with instance main methods: a file can contain just void main, with no class declaration and no static, and you print with IO dot println. Run it with java Hello dot java. It's aimed at learning and scripting, but it's also great for quick experiments while you study.
