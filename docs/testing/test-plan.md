# ProjectBuddy test plan

## Introduction and test items

This plan applies to ProjectBuddy's Java Swing Windows desktop release with a local SQLite database. The recorded test baseline is [ba47a46](https://github.com/yourboyanees01-cyber/ProjectBuddy/commit/ba47a463ebae7176eb0c50c7faa649c75595f296). See the [36 test cases](test-cases.md) and [requirements traceability matrix](../requirements/rtm.md).

## Features in scope

Student accounts and sessions, team creation and discovery, join requests and membership, administrator moderation, data persistence, error recovery, and the six SRS quality attributes.

## Scope exclusions

Browser, mobile, and multi-computer synchronization are outside the standalone desktop release.

## Approach

Use positive, negative, equivalence-partitioning, and boundary tests. Use Windows manual checks for end-to-end workflows and Java/SQLite integration tests for data rules and transaction rollback. For regression testing, rerun the original failing case and related cases after each fix. Use the demo computer for the user trial and filtering benchmark.

## Environment and resources

Use the packaged Windows build, Java 21 or newer, and a disposable SQLite database. Prepare an administrator, a creator, and two separate applicants. Use JDK 21 and Maven for a clean-checkout test run, and seed 500 teams for the filtering measurements.

## Acceptance criteria

- Unresolved confirmed critical defects at release review: **0**. This is a proposed release gate.
- Usability: at least **4 of 5** first-time users find a seeded team and submit a valid request within **2 minutes each**, without coaching.
- Performance: at least **9 of 10** measured filter runs complete within **2 seconds**, after one warm-up on a 500-team dataset.
- Automated suite: **0 failures** in a clean-checkout `mvn test` run. Preserve data after restart and verify rollback of both transactional workflows.

## Responsibilities and schedule

Anees consolidates Windows execution evidence. Pirha records My Teams and persistence checks. Araza's individual decline and resubmission check remains pending. See [Issue #3](https://github.com/yourboyanees01-cyber/ProjectBuddy/issues/3). Before submission, complete remaining cases, record the demo measurements, and retest any confirmed failures after correction.

## Test deliverables and risks

Retain the case results, the traceability matrix, test logs, screenshots, timings, and defect links. Record the tester, build, and date for each run. Use isolated fixtures to avoid modifying live data or confusing results across accounts. Where a check is incomplete, keep its status Partial or Pending and state what evidence is missing.
