# Non-functional test procedures and execution record

## 1. Environment record

For each run record the commit and package version, date, Windows version, CPU, RAM, Java version, dataset and reset method, tester or anonymized participant, and evidence link. Use disposable SQLite data and synthetic accounts.

## 2. Current outcomes

| Case | Requirement | Recorded outcome |
|---|---|---|
| TC-31 | NFR-01 | Pending. No timed trial recorded. |
| TC-32 | NFR-02 | Pass (A). Injected failures rolled back, and approval retried successfully. |
| TC-33 | NFR-03 | Partial (W/G/A). Pirha verified that created and joined teams remained visible after restart. A complete snapshot comparison is still pending. |
| TC-34 | NFR-04 | Pending. No demo-computer timings recorded. |
| TC-35 | NFR-05 | Partial (A). Role, ownership, and history covered. Consolidated inspection and session check pending. |
| TC-36 | NFR-06 | Partial (A/G). The architecture review was posted and the combined standalone run passed 23 of 23 invocations. The [clean-checkout Maven CI run](https://github.com/yourboyanees01-cyber/ProjectBuddy/actions/runs/46267154790) passed on the submission PR. Keep the consolidated TC-36 evidence record current. |

## 3. Test procedures

### TC-31 First-time usability

Seed a joinable team. Give five first-time testers individual accounts and present the same task without coaching. Time from task presentation to a valid request. Note incomplete attempts and assistance. Pass if at least four succeed in 120 seconds or less.

| Participant | Seconds | Valid request | Within target | Evidence |
|---|---:|---|---|---|
| U1 | — | — | — | Pending |
| U2 | — | — | — | Pending |
| U3 | — | — | — | Pending |
| U4 | — | — | — | Pending |
| U5 | — | — | — | Pending |

### TC-32 Transaction reliability

On a disposable fixture, inject a membership-insert failure separately during creation and approval. Inspect teams, roster, and request state. Remove the fault and retry. Pass when no partial team persists, approval leaves the request Pending with no roster change, and retry succeeds. [Integration test](../../src/test/java/org/example/ProjectBuddyTest.java).

### TC-33 Persistence

Record account, team, membership, request, and moderation values. Close and reopen the same database through the app and compare each item. Pass when every tracked value matches. [Pirha’s My Teams result](manual-checks/my-teams-restart-check.md) covers the two membership views.

### TC-34 Filtering performance

Verify the fixture has 500 teams. Choose a course filter with known expected rows. Warm up once, then reset to the same starting state for each measured run. Time from applying the filter to visible results. Pass if at least nine runs return correct results within two seconds.

| Run | Seconds | Results correct | Within target |
|---|---:|---|---|
| 1 | — | — | — |
| 2 | — | — | — |
| 3 | — | — | — |
| 4 | — | — | — |
| 5 | — | — | — |
| 6 | — | — | — |
| 7 | — | — | — |
| 8 | — | — | — |
| 9 | — | — | — |
| 10 | — | — | — |

### TC-35 Security

Inspect salted password hashing. With test accounts, verify signed-out restrictions, creator ownership, admin permissions and request-history isolation. Record each expected and actual result. Pass when every boundary holds.

### TC-36 Maintainability

Inspect the Swing, rules and persistence responsibilities. Run Maven tests from a clean checkout and retain output. Run the Maven verify lifecycle for the merged JaCoCo configuration and record the gate result separately.

## 4. Defect and acceptance record

Link failures to GitHub issues with steps, build, actual result, severity and evidence. Record the correction and retest. Use case-based evidence filenames and retain raw timings. The overall non-functional acceptance decision remains open.
