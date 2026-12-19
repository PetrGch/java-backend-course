Optional was designed for one job: a return type for methods that may legitimately have no result, like findById. It forces the caller to decide what happens when nothing is found, instead of getting a surprise NullPointerException later.

Use it by chaining: map the booking to its customer, filter out blank names, and fall back to “guest”. Or orElseThrow with your own exception when absence is an error.

One subtle difference interviewers like. orElse with a method call always evaluates that call, even when the Optional has a value. orElseGet takes a supplier and only calls it when the Optional is empty. If the default is expensive, like a database query or creating a big object, use orElseGet.

And the don'ts. Don't use Optional for fields, method parameters or collection elements: it adds an allocation and complexity, and the JDK designers explicitly advise against it. Don't return an Optional of a list; return an empty list. Don't call get without checking; use orElseThrow, which says what it does. And never write Optional dot of with something that might be null, because that throws; use ofNullable.
