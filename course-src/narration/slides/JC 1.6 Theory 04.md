Let's start the core four with switch expressions, final since Java 14.

On the left is the old switch statement. You declare a variable, assign it in every branch, and must remember break in every case, or execution falls through into the next case. Forgetting a break is a classic bug, and the compiler says nothing.

On the right is the switch expression. Arrow cases never fall through. One case can list several labels, Saturday comma Sunday. If a case needs several statements, use a block, and return its value with yield. And because the whole switch is an expression, it produces a value you assign directly.

The most important property is exhaustiveness. A switch expression must cover every possible input, otherwise it doesn't compile. For an enum you either list every constant or add a default. That property becomes powerful in a moment, when we combine switch with sealed types.
