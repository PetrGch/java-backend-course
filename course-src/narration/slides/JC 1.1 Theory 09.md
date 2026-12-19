Next, static, final and access levels.

Static means the member belongs to the class, not to any object, so there's one copy per class loader. Static fields are global mutable state: every thread shares them and tests can't easily reset them, so use them for constants and stateless helpers, not for data.

Final means different things in different places. A final variable can be assigned only once. A final method can't be overridden. A final class can't be extended; String is the famous example, and that's part of why it can be trusted as immutable. Final fields also come with a guarantee from the Java memory model: once the constructor finishes, other threads see the final fields fully set. We'll use that in Chapter 2. And a common trap: a final list only fixes the reference. You can still add elements. Final doesn't mean immutable.

Finally access levels. Private is the class only. No modifier means package-private: visible inside the same package, which is great for hiding implementation classes. Protected adds subclasses in other packages, and note that protected also includes the package. Public is visible everywhere. The senior habit is to start with the narrowest access and widen it only when you need to.
