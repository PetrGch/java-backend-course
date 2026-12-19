You know the four pillars by name. In an interview, explain them by what they protect you from.

Encapsulation means state is private and only changes through methods that enforce the rules. If a booking can only be cancelled through its cancel method, and that method also triggers the refund, then no code anywhere can produce a booking that is cancelled but still charged. Encapsulation protects invariants, the rules that must always hold.

Abstraction means exposing what something does and hiding how. Your booking code depends on a payment gateway's charge method, not on a vendor's HTTP calls. When you switch vendors, callers don't change. Abstraction protects you against change.

Inheritance lets a subclass reuse the type and the code of its parent. It's right for a genuine “is-a” relationship, but it ties the child to the parent's internal behaviour, and we'll see the bug that causes in two slides.

Polymorphism means one call, many behaviours. Notifier dot send runs the email, SMS or push version depending on the actual object at runtime. That lets you add a new channel without touching the code that calls send.
