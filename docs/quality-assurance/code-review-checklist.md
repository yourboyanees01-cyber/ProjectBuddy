# ProjectBuddy code review checklist

Review each item against the PR diff. Quote the affected file or line and describe the expected behavior in any requested change.

## Correctness

- [ ] Capacity 2 is accepted and values below 2 are rejected.
- [ ] Blank input, decimal text, and integer overflow are rejected safely.

## Tests

- [ ] Parameterized unit cases cover the input partitions and the minimum boundary.
- [ ] The full regression suite passes, including SQLite capacity and rollback cases.

## Readability

- [ ] Names describe the parser and the behavior each test verifies.
- [ ] Each test input and expected result can be understood from the fixture and assertions.

## Design

- [ ] The Swing create-team action calls the tested parser.
- [ ] The parser stays independent of Swing and SQLite.

## Risk

- [ ] Existing user-facing validation messages and saved-team behavior are preserved.
- [ ] The diff contains no local database, password, or environment-specific dependency.

Record the review in the PR. If changes are requested, link the correction and verify it before approving. After review, record one finding or lesson for a future PR.
