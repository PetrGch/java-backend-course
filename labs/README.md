# java-course-labs — reference solutions, Sections 1.1–1.8

Reference code for the labs in the Senior Java Backend course. Build each lab yourself
from the lab guide first; use this project to compare.

Requirements: JDK 25, Maven 3.9+.

    mvn test        # 74 tests on JDK 25

| Package       | Section                                   |
|---------------|-------------------------------------------|
| course.s1_1   | 1.1 Language model and OOP                |
| course.s1_2   | 1.2 Object contract, immutability, strings|
| course.s1_3   | 1.3 Collections internals                 |
| course.s1_4   | 1.4 Generics                              |
| course.s1_5   | 1.5 Functional Java and Streams           |
| course.s1_6   | 1.6 Modern language features              |
| course.s1_7   | 1.7 Exceptions and error handling         |
| course.s1_8   | 1.8 I/O, NIO.2 and serialization          |

Files named *Jdk25* use Java 24/25 features (stream gatherers, unnamed variables,
flexible constructor bodies).

Big-file benchmark (Section 1.8):

    mvn -q compile
    java -Xmx64m -cp target/classes course.s1_8.ImportBenchmark 10000000
