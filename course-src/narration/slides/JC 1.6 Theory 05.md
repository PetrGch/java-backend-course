Sealed types, final since Java 17, close a hierarchy. A sealed interface or class lists, in its permits clause, exactly which classes may extend or implement it. Nobody else can.

Here our PaymentState has exactly five states: Pending, Authorized, Captured, Refunded and Failed, each a record holding the data that belongs to that state. A captured payment has an amount and a timestamp; a failed one has a reason and whether it's retryable. Notice there's no shared status field and no nullable fields that only make sense in some states. Each state carries only what it needs.

The rules: every permitted subclass must be final, which records are automatically, or sealed itself, or non-sealed, which deliberately reopens that one branch for extension. And they must live in the same module, or in the same package if you don't use modules. When the subclasses are in the same file, you can even leave out permits.

Why does it matter? Because now the compiler knows every possible case. A switch over PaymentState needs no default branch, and the compiler checks that it's complete. And library authors can expose a type without letting outsiders implement it.
