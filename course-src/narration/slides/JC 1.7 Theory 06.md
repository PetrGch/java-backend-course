Now design. A good codebase has a small domain exception hierarchy per area, here for bookings.

There's one root, BookingException, which extends RuntimeException, so it's unchecked. Callers can catch the whole family or one specific case. Making the root sealed, as we learned yesterday, makes the set of cases explicit, so the code that maps them to HTTP responses is checked for completeness.

Each exception carries two things. The message is for humans: it may be reworded or translated at any time. The code, like SLOT underscore UNAVAILABLE, is a stable, machine-readable contract that API clients and front ends can switch on. Never make clients parse your message text.

Always pass the cause to the super constructor when you wrap another exception, because the cause's stack trace is often where the real answer is.

And two more habits. Put the facts needed for debugging into the message and fields, like which slot and which booking. And prefer a handful of meaningful exception types over one class for every if statement. The test is: would a caller or the API layer handle this case differently? If not, it doesn't need its own type.
