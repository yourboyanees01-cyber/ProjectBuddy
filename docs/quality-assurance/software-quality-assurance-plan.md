# ProjectBuddy software quality assurance plan

## 1. Purpose and scope

Deliverable 4 defines how the team verifies its single-computer Java Swing and SQLite application. It covers accounts, team discovery, join decisions, moderation, and restart persistence.

## 2. Objectives and acceptance

| Attribute | Acceptance target | Case |
|---|---|---|
| Usability | Four of five first-time testers complete a valid join request within 120 seconds each, without coaching. | TC-31 |
| Reliability | Team creation and approval commit with membership. Failed writes preserve prior state. | TC-32 |
| Persistence | Accounts, teams, memberships, requests, and moderation statuses survive restart. | TC-33 |
| Performance | With 500 teams, nine of ten measured filters complete within two seconds after one warm-up. | TC-34 |
| Security | Salted hashes, signed-in access, role boundaries, creator ownership, and request privacy. | TC-35 |
| Maintainability | Clear class responsibilities and a passing clean-checkout Maven suite. | TC-36 |

Before acceptance, record the actual outcome for each required check and assess unresolved defects against the affected workflow.

## 3. Engineering standards

Use Java 21-compatible source, descriptive names and focused methods. Keep Swing presentation, rules and persistence roles clear. Validate inputs, bind SQL parameters and use transactions for related writes. Use synthetic accounts and disposable test data. Review public evidence for private identifiers and credentials.

Use focused branches and PRs. Link affected cases or issues and retain the tested revision and observed outcome.

## 4. Review process

| Review | Checklist |
|---|---|
| Requirements | Check IDs, acceptance criteria, scope and complete test mapping using the [RTM](../testing/rtm.md). |
| Design | Compare Swing responsibilities and SQLite relationships with the design. Check ownership, transactions, and restart behavior. |
| Code | Use the [review checklist](code-review-checklist.md) to assess correctness, readability, tests, design, and risk. |
| Execution evidence | Verify the build, steps, actual outcome, status, and evidence in the [execution report](../testing/test-execution-report.md). |

Record findings on the PR or issue. Verify corrections against the original failing case before closure.

## 5. Risks and defects

Review the [risk register](risk-register.md) after design changes or test failures. File defects with reproduction steps, expected and actual results, severity, priority, build, and evidence. Link the fix and successful retest in the [defect report](../testing/defect-report.md).

## 6. Testing strategy and responsibilities

Run parameterized unit checks for capacity, SQLite integration checks for ownership and rollback, headless Swing tests for selected panels, and Windows walkthroughs for complete user flows. Include positive, negative, equivalence and boundary cases. Use the [non-functional procedures](../testing/non-functional-and-uat-record.md) for timed checks.

Anees coordinates Windows execution and evidence. Pirha recorded the ERD and My Teams restart checks. Araza’s separate decline and resubmission evidence remains pending.

| Phase | Activity |
|---|---|
| Before implementation | Review scope, requirements, risks and targets. |
| During implementation | Run focused cases and record findings. |
| Before merging | Review changes and check relevant regressions. |
| Before submission | Run combined Maven verification, execute outstanding measurements and review residual risks. |

## 7. Reporting and maintenance

Keep the case register, RTM, defect log, and [metrics](../quality-metrics/software-quality-metrics-report.md) aligned. Record who reviewed each revision, the evidence used, and the decision. This expanded GitHub revision awaits team review.
