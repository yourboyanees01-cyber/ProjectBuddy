# Requirements traceability matrix

All 36 SRS requirements have a primary planned test. The recorded statuses are 18 Pass, 12 Partial, and 6 Pending.

| SRS requirement | Primary test case | Verification focus | Recorded status |
| --- | --- | --- | --- |
| FR-01 | [TC-01](test-cases.md#tc-01-to-tc-06) | Student registration | Pass |
| FR-02 | [TC-02](test-cases.md#tc-01-to-tc-06) | Invalid or duplicate registration | Partial |
| FR-03 | [TC-03](test-cases.md#tc-01-to-tc-06) | Student sign-in | Pass |
| FR-04 | [TC-04](test-cases.md#tc-01-to-tc-06) | Protected screens while signed out | Pending |
| FR-05 | [TC-05](test-cases.md#tc-01-to-tc-06) | Sign-out | Partial |
| FR-06 | [TC-06](test-cases.md#tc-01-to-tc-06) | Create a project team | Pass |
| FR-07 | [TC-07](test-cases.md#tc-07-to-tc-12) | Invalid team details | Partial |
| FR-08 | [TC-08](test-cases.md#tc-07-to-tc-12) | Creator membership | Pass |
| FR-09 | [TC-09](test-cases.md#tc-07-to-tc-12) | Team listing details | Pending |
| FR-10 | [TC-10](test-cases.md#tc-07-to-tc-12) | Course and availability filters | Partial |
| FR-11 | [TC-11](test-cases.md#tc-07-to-tc-12) | Empty discovery results | Pending |
| FR-12 | [TC-12](test-cases.md#tc-07-to-tc-12) | Created and joined teams | Pass |
| FR-13 | [TC-13](test-cases.md#tc-13-to-tc-18) | Submit a join request | Pass |
| FR-14 | [TC-14](test-cases.md#tc-13-to-tc-18) | Ineligible join requests | Partial |
| FR-15 | [TC-15](test-cases.md#tc-13-to-tc-18) | Request history isolation | Pass |
| FR-16 | [TC-16](test-cases.md#tc-13-to-tc-18) | Resubmit after a decline | Pass |
| FR-17 | [TC-17](test-cases.md#tc-13-to-tc-18) | Creator roster and pending requests | Partial |
| FR-18 | [TC-18](test-cases.md#tc-13-to-tc-18) | Noncreator cannot decide requests | Pass |
| FR-19 | [TC-19](test-cases.md#tc-19-to-tc-24) | Prevent a second decision | Pass |
| FR-20 | [TC-20](test-cases.md#tc-19-to-tc-24) | Approve with a place available | Pass |
| FR-21 | [TC-21](test-cases.md#tc-19-to-tc-24) | Reject approval when full | Pass |
| FR-22 | [TC-22](test-cases.md#tc-19-to-tc-24) | Decline a pending request | Pass |
| FR-23 | [TC-23](test-cases.md#tc-19-to-tc-24) | Persist operational records | Partial |
| FR-24 | [TC-24](test-cases.md#tc-19-to-tc-24) | Recover from a storage error | Pending |
| FR-25 | [TC-25](test-cases.md#tc-25-to-tc-30) | Administrator sign-in | Pass |
| FR-26 | [TC-26](test-cases.md#tc-25-to-tc-30) | Search student accounts | Partial |
| FR-27 | [TC-27](test-cases.md#tc-25-to-tc-30) | Deactivate and reactivate a student | Pass |
| FR-28 | [TC-28](test-cases.md#tc-25-to-tc-30) | Inspect listings as administrator | Partial |
| FR-29 | [TC-29](test-cases.md#tc-25-to-tc-30) | Hide and restore a team listing | Pass |
| FR-30 | [TC-30](test-cases.md#tc-25-to-tc-30) | Block student moderation | Pass |
| NFR-01 | [TC-31](test-cases.md#tc-31-to-tc-36) | First-time usability | Pending |
| NFR-02 | [TC-32](test-cases.md#tc-31-to-tc-36) | Roll back failed membership writes | Pass |
| NFR-03 | [TC-33](test-cases.md#tc-31-to-tc-36) | Retain committed state | Partial |
| NFR-04 | [TC-34](test-cases.md#tc-31-to-tc-36) | Filter 500 teams | Pending |
| NFR-05 | [TC-35](test-cases.md#tc-31-to-tc-36) | Inspect password and access controls | Partial |
| NFR-06 | [TC-36](test-cases.md#tc-31-to-tc-36) | Clean-checkout build and class review | Partial |
