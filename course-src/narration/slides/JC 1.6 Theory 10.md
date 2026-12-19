Here's what to say in an interview. Java ships every six months, with an LTS every two years, 21 and 25 being the current ones, and big features arrive as previews first.

Var infers a fixed static type; use it when the type is obvious or noisy, never when it hides meaning.

Switch expressions return values, never fall through, and must be exhaustive. Sealed types close a hierarchy, so a switch over them needs no default and is checked for completeness. Type patterns and record patterns test and deconstruct in one step, guards refine cases, and you have to mind case order and null.

And the design rule: for a closed set of cases, use data plus exhaustive switches; for an open set of types, use polymorphism; and the Visitor pattern is the legacy workaround. Now open the lab: you'll model payment states, write the rules as exhaustive switches, and then watch the compiler find every place to update when a new state appears.
