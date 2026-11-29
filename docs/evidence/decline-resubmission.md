# Decline and resubmission evidence

The [combined JUnit run](combined-master/README.md) passed 23 of 23 tests. The [request-history integration scenario](../../src/test/java/org/example/ProjectBuddyTest.java) checks request-history isolation, that a creator can decline a pending request, and that the declined applicant can submit again while eligible.

| Evidence | Status |
|---|---|
| Existing automated request-history and resubmission checks | Pass in the recorded integration suite |
| Araza’s manual Windows walkthrough | Pending in #15 |

Use the [Windows procedure](../testing/manual-checks/decline-resubmission-check.md) and record observed results after the run. These notes were prepared with Codex assistance. No new manual execution is claimed.

## Automated Windows and Linux retest

[PR #17](https://github.com/yourboyanees01-cyber/ProjectBuddy/pull/17) added explicit assertions for an unchanged roster and the original Declined and new Pending request records. [GitHub Actions run 46283570662](https://github.com/yourboyanees01-cyber/ProjectBuddy/actions/runs/46283570662) passed Maven verification on Windows and Linux. This run verifies the automated regression. The manual Swing walkthrough remains unverified.
