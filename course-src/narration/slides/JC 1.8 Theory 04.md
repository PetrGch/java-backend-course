Text doesn't exist in a file; only bytes do. A charset is the rule that maps characters to bytes and back. UTF-8, the standard today, uses one byte for plain ASCII and two to four bytes for everything else. So “zoë” is four bytes: z, o, and two bytes for e with diaeresis.

Now decode those four bytes with the wrong charset, say ISO-8859-1, which treats every byte as one character. You get “zo”, then two strange characters: A with a tilde and a guillemet. That's called mojibake. And if that corrupted text is saved back, the original is gone for good. In the lab, a test reproduces exactly this.

An important history point: before Java 18, the default charset came from the operating system, often Windows-1252 on Windows, so the same code produced different results on a developer's laptop and on a Linux server. Since Java 18, JEP 400, the default is UTF-8 everywhere.

Still, always pass the charset explicitly, to every reader, writer, getBytes and new String from bytes. Files from partners, legacy systems and old spreadsheet exports are often not UTF-8, and an explicit charset documents what you expect.
