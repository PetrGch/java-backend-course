A generic method declares its own type parameter, in angle brackets before the return type, like this repeat method. You rarely have to write the type argument when calling it, because the compiler infers it.

Inference looks at two places. First the arguments: repeat of “x” infers T as String. Then the target type: the variable, return type or parameter that receives the result. That's how Collections dot emptyList knows to return a list of Booking when assigned to one, and how the diamond operator works on new HashMap. Lambdas get their types the same way, from the target.

Sometimes inference can't decide, for example when the result is passed into an overloaded method. Then you give an explicit type witness: Collections dot, angle brackets Booking, emptyList.

One trap with var. If you write var list equals new ArrayList with a diamond, there's no target type to infer from, so you get an ArrayList of Object. With var, always put the type argument on the right-hand side.
