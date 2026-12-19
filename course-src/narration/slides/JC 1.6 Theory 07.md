Record patterns, final in Java 21, go one step further: they deconstruct a record into its components in the pattern itself.

Case Authorized open paren Money amount, String code close paren matches an Authorized state and binds its two components, amount and code, using the record's accessors. You don't call any getters. You can combine this with guards: the Refunded case with when refunded equals amount means “fully refunded”, and the next Refunded case catches the partial refunds.

Patterns also nest. Money is itself a record, so case Captured of Money of var value, var currency, and var at reaches all the way inside in one line. Var in a pattern simply infers each component's type.

This exact label method is in today's lab. Read it top to bottom: it's the business rules for display, one line per situation, and the compiler guarantees that no state is forgotten.
