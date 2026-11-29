# Combined master verification

Tested commit: [b10e99b](https://github.com/yourboyanees01-cyber/ProjectBuddy/commit/b10e99b2e83abf4105247bb5545f4d344dbe8701).

| Check | Result |
|---|---|
| Standalone Java 21 and JUnit 5 | 23 of 23 passed |
| JaCoCo line coverage | 363 of 705 (51.49%) |
| JaCoCo branch coverage | 96 of 200 (48.00%) |
| Maven clean verify | Blocked during dependency resolution before tests |

The standalone measurements exceed the configured 50% line and 46% branch thresholds. The Maven lifecycle gate remains unverified. See the [JUnit output](junit.txt), [JaCoCo XML](jacoco.xml), and [Maven attempt](maven-attempt.txt).
