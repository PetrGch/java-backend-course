Last topic: the exact order of initialization. This looks academic, but it explains real bugs.

Static initialization happens once per class, the first time the class is actively used, for example when you create an instance or call a static method. Parent first: Base's static fields and static blocks, then Derived's, in the order they're written.

Then, every time you create a Derived object, the order is: Base's field initializers and instance blocks, then Base's constructor body, then Derived's field initializers and instance blocks, and only then Derived's constructor body. The reason is that every constructor starts by calling super, explicitly or implicitly, and a subclass's field initializers run right after that super call returns.

Here's the trap. Suppose Base's constructor calls describe, an overridable method, and Derived overrides it to print its name field. Polymorphism works even inside a constructor, so the Derived version runs, but at step four. Derived's field initializer hasn't run yet, so name is null. Even a final field. You get “name equals null”, or a NullPointerException in real code.

The rule: never call overridable methods from a constructor. Make those methods private or final, or do the work in a static factory method after construction. In the lab you'll log every step of this sequence and pin it down with a test.
