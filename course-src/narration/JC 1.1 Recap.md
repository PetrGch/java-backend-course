Welcome to the course. The goal is simple: get you interview-ready for senior Java backend roles. That means you can explain how things work on the inside, not just which annotation to put where, and you can back every claim with code you wrote yourself.

Every section has the same four parts. A short recap video that refreshes the previous lesson. The main theory video, where every slide is written so you can read it on its own, with the full transcript underneath. A lab you build on your laptop, written step by step, with the reason for each step. And a self-check: interview questions you answer out loud first, and only then open the model answer.

Labs live in two places. For the first five chapters, everything goes into one Maven project called java-course-labs, with one package per section. Each lab adds production code plus JUnit tests, and the tests are how you know the lab is finished.

From Chapter 6, Spring, the labs start growing one realistic system: a booking and payments platform. It has the problems interviewers love: two people booking the same slot at the same time, a payment that must never run twice, notifications that have to survive failures. By the end you will have your own stories for every one of those topics. Before the first lab, install JDK 25, Maven and IntelliJ IDEA.

Why start with basics if you are preparing for senior roles? Because interviewers use them as a fast filter. Almost every candidate knows the definitions. What separates a senior answer is the mechanism, the trade-off, and a consequence in production.

Take “is Java pass-by-reference?”. A mid-level answer says objects are passed by reference. A senior answer says Java is always pass-by-value, that the value of an object variable is a reference, and shows a method that reassigns its parameter with no effect on the caller. Or take inheritance versus composition: everyone says “prefer composition”. A senior shows the bug that inheritance causes and explains when inheritance is still the right tool. That is the level this chapter aims for.
