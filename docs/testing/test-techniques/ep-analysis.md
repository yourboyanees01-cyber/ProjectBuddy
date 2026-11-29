# ProjectBuddy equivalence partitioning

Select a representative from each class of inputs expected to produce the same behavior. Keep every other field valid when varying one input. Use a disposable SQLite database and independent test accounts to keep the results repeatable.

| Input and case | Equivalence class | Representative | Expected behavior | Evidence status |
|---|---|---|---|---|
| Registration · TC-01 / TC-02 | Complete form with unused ID | `student-new` with a name and password | Create one active account | Pass. Registration recorded |
| Registration · TC-02 | Complete form with existing ID | `moderation-student` entered twice | Reject duplicate and preserve account | Pass. Automated |
| Registration · TC-02 | Blank required field | Leave display name blank with a valid ID and password | Reject submission | Pending. Repeat for ID and password to check each field |
| Team capacity · TC-06 / TC-07 | Whole number at least 2 | `3` | Create team with capacity 3 | Pass. Recorded Windows team creation |
| Team capacity · TC-07 | Whole number below minimum | `0` | Reject submission | Pending. Windows form |
| Team capacity · TC-07 | Non-integer number | `2.5` | Reject submission | Pending. Windows form |
| Team capacity · TC-07 | Nonnumeric text | `abc` | Reject submission | Pending. Windows form |
| Team capacity · TC-07 | Blank input | Empty capacity field | Reject submission | Pending. Windows form |
| Join request · TC-13 | Eligible applicant | Nonmember with no pending request and one place available | Save one Pending request | Pass. Automated and Windows |
| Join request · TC-14 | Current member | Previously approved student | Reject without a new request | Pass. Automated |
| Join request · TC-14 | Existing pending request | Applicant repeats an outstanding request | Reject without duplicating the request | Pass. Automated |
| Join request · TC-14 | Full team | Eligible nonmember apart from capacity, requesting a 2-of-2 team | Block submission and preserve request records | Pending. The last-place approval test covers the separate approval operation |

## Boundary follow-up

Equivalence partitioning samples a class. Add boundary-value tests at capacity **1**, **2**, and **3**, and check request behavior with **zero** versus **one** place remaining. Verify rejected submissions leave the database unchanged.

## Evidence

- [Test cases](../test-cases.md) and [requirements traceability matrix](../../requirements/rtm.md)
- [JUnit integration tests](../../../src/test/java/org/example/ProjectBuddyTest.java)
- [Windows capacity approval result](https://github.com/yourboyanees01-cyber/ProjectBuddy/issues/3#issuecomment-7246479128)

The status column uses previously recorded results. It does not represent a new test run.
