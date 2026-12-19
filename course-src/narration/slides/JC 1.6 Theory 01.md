Java 8 code still runs everywhere, and plenty of production code still looks like Java 8. But interviewers for senior roles now expect you to read and write Java 17 to 25 fluently, and to explain why these features exist.

The big change isn't one feature, it's a set that works together. Records give you plain data carriers. Sealed types close a hierarchy. Switch expressions return values. And pattern matching lets you test and take apart data in one step. Combined, they make data-oriented code both short and checked by the compiler.

We'll go in three parts: the release model and var; the core four features; and how to use them, comparing data-oriented design with classic polymorphism, plus the smaller additions from Java 22 to 25.
