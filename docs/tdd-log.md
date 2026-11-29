# Team capacity test-driven development log

| Phase | Commit | Check and result |
|---|---|---|
| Red | [`f90f03b`](https://github.com/yourboyanees01-cyber/ProjectBuddy/commit/f90f03b45cb6f4c61efea555e6a7b6d2392290ad) | Added the parameterized specification first. Compilation failed with `TeamCapacity cannot be resolved` because the unit under test had not been introduced. |
| Green | [`20a97cd`](https://github.com/yourboyanees01-cyber/ProjectBuddy/commit/20a97cdb35c5a766cb0e6e88408a06e03a5256a8) | Added the smallest parser that strips input, parses an integer, and rejects values below two. All 20 test invocations passed. |
| Refactor | Final branch change | Routed the existing Swing create-team flow through the parser and removed its duplicate parsing rule. The full suite passed again with 20 tests. |

The test-first change defines the input rule without opening Swing or SQLite. Keeping the existing form error paths avoids replacing the required-field message for a blank capacity. The SQLite tests remain responsible for stored capacity, membership, and transaction behavior.
