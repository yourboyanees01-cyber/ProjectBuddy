# ProjectBuddy software quality metrics report

## 1. Reporting basis

This Deliverable 7 record draws on [test execution](../testing/test-execution-report.md), the [RTM](../requirements/rtm.md), the [defect log](../testing/defect-report.md), and the [JUnit](../unit-testing-notes.md) and [JaCoCo](coverage-notes.md) runs.

## 2. Formal test pass rates

| Status | Count |
|---|---:|
| Pass | 18 |
| Fail | 0 |
| Partial | 12 |
| Pending | 6 |

Conclusive pass rate is passes divided by Pass plus Fail. **18 ÷ (18 + 0) × 100 = 100%.** Across all planned cases, **18 ÷ 36 × 100 = 50%** fully passed. Cases with at least some evidence total **30 ÷ 36 × 100 = 83.3%**. Complete the outstanding cases before reporting full-plan readiness.

## 3. Requirements mapping

Mapped requirements divided by total requirements is **(30 functional + 6 non-functional) ÷ 36 × 100 = 100%**. Each has a primary case. The formal full-pass share is **18 ÷ 36 = 50%**. Use the RTM to prioritize partial and pending requirements and link their eventual results.

## 4. Defect retesting

Verified fixes divided by logged product defects is **2 ÷ 2 × 100 = 100%**. The two records cover the missing Request to Join action and Joined Teams view. This describes the logged defects. Keep future fixes and retests traceable to their issues.

## 5. Automated execution and coverage

| Run | Passed / executed | Line coverage | Branch coverage |
|---|---:|---:|---:|
| Capacity-validation branch | 20/20 | — | — |
| JaCoCo baseline | 9/9 | 193/703 = 27.5% | 63/200 = 31.5% |
| JaCoCo follow-up | 12/12 | 359/703 = 51.1% | 94/200 = 47.0% |

The follow-up added three headless Swing tests. Line coverage rose by **23.6 percentage points** and branch coverage by **15.5 points**. The counts are from separate runs. The [combined master standalone run](../evidence/combined-master/README.md) passed **23/23**, with **363/705 (51.49%)** line and **96/200 (48.00%)** branch coverage. The local Maven attempt stopped during dependency resolution. The [Maven CI gate](https://github.com/yourboyanees01-cyber/ProjectBuddy/actions/runs/46267154790) subsequently passed on the submission PR. The coverage percentages above come from the earlier standalone run.

## 6. Limitations and actions

Formal usability and application response timing remain pending. Collect the five user task times and ten 500-team filter durations in the [execution record](../testing/non-functional-and-uat-record.md). Defect density requires a verified size measure tied to the same baseline. Update the test record first, then recalculate the metrics and document any denominator changes.
