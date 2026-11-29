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

- Teams I Created before and after restart: [team name or change observed]
- Joined Teams before and after restart: [team name or change observed]
- Result: [Pass if both teams stayed in their tabs, otherwise Fail]
