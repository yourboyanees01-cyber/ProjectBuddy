# Unit testing notes

[TeamCapacityTest](../src/test/java/org/example/TeamCapacityTest.java) tests the same parser used by **Create Team**. Its eleven named JUnit cases cover the minimum, values above it, whitespace, empty inputs, below-minimum integers, decimal and nonnumeric inputs, and integer overflow. Each invocation receives its own input and expected outcome. The unit tests need only strings and do not open a database, file, or window.

[ProjectBuddyTest](../src/test/java/org/example/ProjectBuddyTest.java) retains nine SQLite integration cases. Its suite shares a temporary database for schema setup and uses separate accounts and test data for each scenario. The parser tests have no shared mutable fixture.

On a checkout with JDK 21 and Maven, use `mvn test` for the suite or `mvn -Dtest=TeamCapacityTest test` for the parser. The recorded branch verification used Eclipse Java Compiler targeting Java 21 and JUnit Console. Tree output showed every named parameter invocation. Summary output gave the counts below for the full run after integrating the parser.

```text
20 tests found
20 tests started
20 tests successful
0 tests failed
```

The Windows form walkthrough is pending. The blank-field guard in the form still displays its existing required-field message.
