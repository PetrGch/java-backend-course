In the 1.6 lab, adding a Disputed state broke compilation of every payment rule until you decided how to handle it. Error handling has the same weakness: a new kind of failure is easy to forget somewhere. So today our domain exceptions form a sealed hierarchy, and the code that turns them into HTTP responses is checked for completeness too.

You also modeled a failure as data: the Failed state with a reason and a retryable flag. By the end of today you'll know when that approach beats throwing an exception.
