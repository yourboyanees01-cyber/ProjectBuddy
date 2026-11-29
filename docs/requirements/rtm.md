# ProjectBuddy requirements traceability matrix

All 30 functional and six non-functional requirements have a primary case in the [test case register](../testing/test-cases.md). The baseline records 18 Pass, 12 Partial, and 6 Pending. The observation column describes the evidence and remaining work for each case.

## Functional requirements

| SRS ID | Primary case | Verification focus | Status | Observed result and remaining checks | Evidence |
|---|---|---|---|---|---|
| FR-01 | [TC-01](../testing/test-cases.md#tc-01-to-tc-06) | Student registration | Pass | Pass (W/A). Test registration and sign-in succeeded. | — |
| FR-02 | [TC-02](../testing/test-cases.md#tc-01-to-tc-06) | Invalid or duplicate registration | Partial | Partial (A). Duplicate rejected. Blank-field walkthrough pending. | — |
| FR-03 | [TC-03](../testing/test-cases.md#tc-01-to-tc-06) | Student sign-in | Pass | Pass (A). Matching credentials accepted and both invalid partitions rejected. | — |
| FR-04 | [TC-04](../testing/test-cases.md#tc-01-to-tc-06) | Protected screens while signed out | Pending | Pending. | — |
| FR-05 | [TC-05](../testing/test-cases.md#tc-01-to-tc-06) | Sign-out | Partial | Partial (W). Account switching worked. Record the explicit signed-out screen check. | — |
| FR-06 | [TC-06](../testing/test-cases.md#tc-01-to-tc-06) | Create a project team | Pass | Pass (W). Creator’s team was visible. | — |
| FR-07 | [TC-07](../testing/test-cases.md#tc-07-to-tc-12) | Invalid team details | Partial | Partial (A/W). Capacity 2 accepted. Invalid input cases pending. | — |
| FR-08 | [TC-08](../testing/test-cases.md#tc-07-to-tc-12) | Creator membership | Pass | Pass (A). The new two-place team had one member. | — |
| FR-09 | [TC-09](../testing/test-cases.md#tc-07-to-tc-12) | Team listing details | Pending | Pending. | — |
| FR-10 | [TC-10](../testing/test-cases.md#tc-07-to-tc-12) | Course and availability filters | Partial | Partial (A). Combined course and availability excluded a full WEB team. Full fixture run pending. | — |
| FR-11 | [TC-11](../testing/test-cases.md#tc-07-to-tc-12) | Empty discovery results | Pending | Pending. | — |
| FR-12 | [TC-12](../testing/test-cases.md#tc-07-to-tc-12) | Created and joined teams | Pass | Pass (W/G). After restarting ProjectBuddy, the created team still appeared under Teams I Created, and the approved team still appeared under Joined Teams. Ownership and membership views verified. Pirha posted the persistence check. | [#5](https://github.com/yourboyanees01-cyber/ProjectBuddy/issues/5) |
| FR-13 | [TC-13](../testing/test-cases.md#tc-13-to-tc-18) | Submit a join request | Pass | Pass (W/A). Pending request confirmed. | [#4](https://github.com/yourboyanees01-cyber/ProjectBuddy/issues/4) |
| FR-14 | [TC-14](../testing/test-cases.md#tc-13-to-tc-18) | Ineligible join requests | Partial | Partial (A). Member and duplicate blocked. Direct request attempt against a full team pending. | — |
| FR-15 | [TC-15](../testing/test-cases.md#tc-13-to-tc-18) | Request history isolation | Pass | Pass (A). The second applicant’s history was empty. | — |
| FR-16 | [TC-16](../testing/test-cases.md#tc-13-to-tc-18) | Resubmit after a decline | Pass | Pass (A). Declined record observed and a new request accepted for processing. Araza’s manual review remains pending. | — |
| FR-17 | [TC-17](../testing/test-cases.md#tc-13-to-tc-18) | Creator roster and pending requests | Partial | Partial (A/W). Roster and pending records tested in integration. Joint screen comparison pending. | — |
| FR-18 | [TC-18](../testing/test-cases.md#tc-13-to-tc-18) | Noncreator cannot decide requests | Pass | Pass (A). Unauthorized decisions were rejected. | — |
| FR-19 | [TC-19](../testing/test-cases.md#tc-19-to-tc-24) | Prevent a second decision | Pass | Pass (A). Both repeat decisions were rejected. | — |
| FR-20 | [TC-20](../testing/test-cases.md#tc-19-to-tc-24) | Approve with a place available | Pass | Pass (W/A). Approval and membership confirmed. | [#4](https://github.com/yourboyanees01-cyber/ProjectBuddy/issues/4) |
| FR-21 | [TC-21](../testing/test-cases.md#tc-19-to-tc-24) | Reject approval when full | Pass | Pass (A/G). Automated and manual Windows results posted. | [Windows evidence](../evidence/README.md) |
| FR-22 | [TC-22](../testing/test-cases.md#tc-19-to-tc-24) | Decline a pending request | Pass | Pass (W/A). Decline and unchanged roster reported in the Windows walkthrough. | — |
| FR-23 | [TC-23](../testing/test-cases.md#tc-19-to-tc-24) | Persist operational records | Partial | Partial (W/A). Main records and statuses survived. Full moderation-state comparison pending. | — |
| FR-24 | [TC-24](../testing/test-cases.md#tc-19-to-tc-24) | Recover from a storage error | Pending | Pending. Automated rollback is recorded separately under TC-32. | — |
| FR-25 | [TC-25](../testing/test-cases.md#tc-25-to-tc-30) | Administrator sign-in | Pass | Pass (W/A). Admin sign-in and dashboard confirmed. | — |
| FR-26 | [TC-26](../testing/test-cases.md#tc-25-to-tc-30) | Search student accounts | Partial | Partial (A). Name and ID searches covered. No-match case pending. | — |
| FR-27 | [TC-27](../testing/test-cases.md#tc-25-to-tc-30) | Deactivate and reactivate a student | Pass | Pass (W/A). Both outcomes verified. | — |
| FR-28 | [TC-28](../testing/test-cases.md#tc-25-to-tc-30) | Inspect listings as administrator | Partial | Partial (W/A). Listings displayed and hidden status, members, and capacity checked. Full field comparison pending. | — |
| FR-29 | [TC-29](../testing/test-cases.md#tc-25-to-tc-30) | Hide and restore a team listing | Pass | Pass (W/A). Hide and restore verified. | — |
| FR-30 | [TC-30](../testing/test-cases.md#tc-25-to-tc-30) | Block student moderation | Pass | Pass (A). Access and updates were blocked. | — |

## Non-functional requirements

| SRS ID | Primary case | Verification focus | Status | Observed result and remaining checks | Evidence |
|---|---|---|---|---|---|
| NFR-01 | [TC-31](../testing/test-cases.md#tc-31-to-tc-36) | First-time usability | Pending | Pending. No timed trial recorded. | — |
| NFR-02 | [TC-32](../testing/test-cases.md#tc-31-to-tc-36) | Roll back failed membership writes | Pass | Pass (A). Injected failures rolled back, and approval retried successfully. | — |
| NFR-03 | [TC-33](../testing/test-cases.md#tc-31-to-tc-36) | Retain committed state | Partial | Partial (W/G/A). Pirha verified that created and joined teams remained visible after restart. A complete snapshot comparison is still pending. | [Pirha’s persistence check](https://github.com/yourboyanees01-cyber/ProjectBuddy/issues/3#issuecomment-7246562043) |
| NFR-04 | [TC-34](../testing/test-cases.md#tc-31-to-tc-36) | Filter 500 teams | Pending | Pending. No demo-computer timings recorded. | — |
| NFR-05 | [TC-35](../testing/test-cases.md#tc-31-to-tc-36) | Inspect password and access controls | Partial | Partial (A). Role, ownership, and history covered. Consolidated inspection and session check pending. | — |
| NFR-06 | [TC-36](../testing/test-cases.md#tc-31-to-tc-36) | Clean-checkout build and class review | Partial | Partial (A/G). Three integration tests passed and architecture review posted. Clean-checkout Maven run pending. | — |

## Verification layers and maintenance

[JUnit unit tests](../unit-testing-notes.md) cover capacity parsing. [SQLite and Swing checks](../quality-metrics/coverage-notes.md) cover selected persistence and panel behavior. The [Windows evidence index](../evidence/README.md) records manual outcomes. [Formal UAT and filtering procedures](../testing/non-functional-and-uat-record.md) cover the outstanding timing targets.

Update the case result and this matrix together when evidence changes. For any reproduced failure, link its entry in the [defect report](../testing/defect-report.md) and record a retest.
