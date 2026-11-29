# Test execution report

| Formal result | Count |
|---|---:|
| Pass | 18 |
| Fail | 0 |
| Partial | 12 |
| Pending | 6 |

See the [36 case records](test-cases.md). The later [TC-21 Windows screenshot](../evidence/TC-21-full-team-warning.png) supports the existing Pass for a 3-of-3 retest. [Pirha’s restart check](manual-checks/my-teams-restart-check.md) verifies My Teams persistence. The broader TC-33 remains Partial.

The [unit tests](../unit-testing-notes.md) and [coverage run](../quality-metrics/coverage-notes.md) are separate automated runs. The [combined master standalone run](../evidence/combined-master/README.md) passed 23 of 23 JUnit invocations. The earlier local Maven attempt stopped at dependency resolution. The [Maven CI run](https://github.com/yourboyanees01-cyber/ProjectBuddy/actions/runs/46267154790) subsequently passed on the submission PR. These results leave the 36-case execution totals unchanged.
