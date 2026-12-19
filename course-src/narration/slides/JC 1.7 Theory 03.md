Checked versus unchecked is a real debate, and interviewers like to hear a reasoned position.

The case for checked exceptions: the method signature documents the failure, and the compiler guarantees someone deals with it. That's genuinely useful when the immediate caller can recover: if a file isn't found, ask the user for another file; if a host is down, try the next host.

The case for unchecked: in a backend, most callers can't recover locally. A repository can't fix a database outage, and neither can the service above it. They just pass the failure up. With checked exceptions, every layer then needs a throws clause, they don't work inside lambdas and streams because functional interfaces don't declare them, and they tempt developers into empty catch blocks just to make code compile, which is the worst outcome of all.

So the practical rule most modern teams follow: domain and infrastructure failures are unchecked, and they're handled in one place, at the boundary, like the REST API layer or a message listener. Use checked exceptions only when the direct caller can and should act. Frameworks agree: Spring translates SQLException into its unchecked DataAccessException hierarchy, and Kotlin dropped checked exceptions entirely.
