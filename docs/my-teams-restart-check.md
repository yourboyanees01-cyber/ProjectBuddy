# My Teams restart check

Related test cases: TC-12 and TC-33.

## Setup

Use a test student account that owns one team and has an approved
membership in another team. Note the names of both teams.

## Steps

1. Sign in and open My Teams. Confirm the owned team appears under
   Teams I Created and the approved team appears under Joined Teams.
2. Close ProjectBuddy completely and reopen it from the same folder
   so it uses the same database.
3. Sign in with the same account. Open both tabs and compare the
   team names with what you recorded before closing.

## Expected result

Both teams still appear in their respective tabs after restart.
Record the build, actual result, and an evidence link if available.

## Windows retest result

- **Teams I Created:** The created team was still listed after restart.
- **Joined Teams:** The approved team was still listed after restart.
- **Result: Pass** for the My Teams restart check.
- **Evidence:** [Pirha’s Windows retest](https://github.com/yourboyanees01-cyber/ProjectBuddy/issues/3#issuecomment-7246562043)
