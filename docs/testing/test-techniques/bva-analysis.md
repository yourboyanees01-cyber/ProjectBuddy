# Boundary value analysis

This extends the [equivalence partitioning analysis](ep-analysis.md) with the nearest values on either side of each supported transition. Test case IDs refer to the [test case register](../test-cases.md).

| Rule | Values tested | Expected behavior | Verified result |
|---|---|---|---|
| TC-07 · Minimum team capacity | 1, 2, 3 | Reject 1 without saving a team. Accept 2 and 3 with the creator as the first member. | Pass in JUnit for all three values. Windows form validation remains a separate check. |
| TC-14 · Open places at request submission | 0, 1, 2 | Reject an otherwise eligible student at 0 without saving a request. Save a Pending request at 1 or 2. | Pass in JUnit for all three values. |
| TC-21 · Open places at approval | 1, then 0 | Approve the first applicant. Block the second approval, preserve the Pending request, and leave the roster at capacity. | Pass in JUnit and in the [Windows retest](https://github.com/yourboyanees01-cyber/ProjectBuddy/issues/3#issuecomment-7246479128). |

## Execution evidence

[ProjectBuddyTest.java](../../../src/test/java/org/example/ProjectBuddyTest.java) contains the two parameterized tests and the existing approval test. The suite ran with Java 21-compatible compilation and the JUnit console launcher against SQLite.

```text
9 tests found
9 tests started
9 tests successful
0 tests failed
```

The six new boundary cases passed. No boundary defect was observed in this run. The existing manual form checks retain their own status.
