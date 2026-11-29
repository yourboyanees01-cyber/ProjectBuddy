# ProjectBuddy database

ProjectBuddy stores student accounts, teams, memberships, and join requests in a local SQLite file. The application initializes the database at startup using the [canonical schema](../src/main/resources/schema.sql), packaged as a Maven resource.

## Working with local data

- Start the application from a writable directory. The default database is `projectbuddy.db` in that directory.
- Close ProjectBuddy before copying the database for a local backup or before using a copied fixture.
- Use synthetic test accounts for demonstrations. Maven tests create their own temporary SQLite database.
- Commit schema changes under `src/main/resources/`. Keep live database files and account data out of Git.

For data checks and current outcomes, see the [test plan](../docs/test-plan.md).
