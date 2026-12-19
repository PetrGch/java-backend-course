A frequent question: interface or abstract class? Here's the comparison. An interface has no instance state, just constants. Since Java 8 it can have default methods with a body, and static methods; since Java 9, private helper methods too. An abstract class can have fields, constructors and methods of any access level.

The biggest practical difference is that a class can implement many interfaces but extend only one class. So interfaces describe capabilities or contracts, like Comparable or a PaymentGateway, while an abstract class is a partial implementation shared by close relatives.

My recommended default: define your type as an interface. If implementations share real code, add an abstract skeleton class next to it, the way the JDK has the List interface and the AbstractList class. Callers depend on the interface, and implementers can still reuse the skeleton.

And know the diamond rule for default methods. If a class implements two interfaces that both provide the same default method, the compiler forces the class to override it, and the class can call A dot super dot m to choose one. Also, a method inherited from a class always wins over an interface default. That rule keeps old classes working when an interface later gains a default method.
