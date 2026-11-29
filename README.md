# ProjectBuddy

ProjectBuddy is a Java Swing desktop application backed by SQLite. Students can register, create or browse teams, send join requests, check their request history, and view created and joined teams. Creators can review their roster and approve or decline pending requests. Administrators can search and moderate student accounts and hide or restore team listings.

## Run on Windows

1. Install Java 21 or newer and confirm `java -version` in Command Prompt.
2. Extract the ZIP. Keep `ProjectBuddy.jar` and the `lib` folder together.
3. Double-click **Start-ProjectBuddy.cmd** to open the application.
4. To set up the administrator, run **Setup-Administrator.cmd** once. Enter a unique sign-in ID and your own password at the prompts. Use those credentials on the normal sign-in screen.

To reuse your working data, close the old application and copy its `projectbuddy.db` into the extracted ProjectBuddy folder before launching the new app. The application initializes missing tables and indexes while keeping existing rows. If you start without an existing database, ProjectBuddy creates a new one.

On macOS or Linux, open a graphical desktop terminal in this folder and run `java -jar ProjectBuddy.jar`. Run `java -jar ProjectBuddy.jar --setup-admin` from that terminal to set up the administrator. Both commands use the database in the terminal's current folder.

## Build from source

Use JDK 21 and the included Maven Wrapper. From the folder containing `pom.xml`, run `.\mvnw.cmd clean verify` on Windows or `./mvnw clean verify` on Linux and macOS. The wrapper downloads the pinned Maven version on its first run. This compiles the source and runs the integration tests against a separate temporary database. To run source changes from IntelliJ, import the folder as a Maven project and run `org.example.Main`. Use the ProjectBuddy folder as the working directory.

The separately distributed Windows ZIP contains the prebuilt JAR, launch scripts, and runtime dependencies. The Maven-built JAR is a standard project artifact and uses Maven dependencies when launched from the IDE.

## Acceptance checks

| SRS area | Check in the running app |
|---|---|
| Accounts and sessions (TC-01–05) | Register a new student. Try blank and duplicate details, an incorrect password, and sign-out. A signed-out window should show the sign-in screen. |
| Teams and discovery (TC-06–12) | Create a team, verify that the creator is its first member, try invalid capacities, then browse with course and availability filters. Verify both tabs in My Teams with a team you created and one you joined. |
| Join requests (TC-13–16) | Submit a request from a second student account. Verify Pending in My Requests, confirm a duplicate is blocked, and verify that another student's history is separate. Decline the request and confirm that the applicant can request again when space is available. |
| Creator decisions (TC-17–22) | Check the roster and pending list. Verify that only the creator can decide the request. Approve one request for the final opening, then confirm a second approval is blocked and stays Pending. Check that the approved team appears under Joined Teams. |
| Persistence and errors (TC-23–24, TC-32–33) | Restart with the same database and verify that saved changes persist. The integration suite also injects a membership write failure and checks that approval and team creation roll back. |
| Administrator (TC-25–30) | Set up one administrator. Search by student name and sign-in ID, deactivate and reactivate a student, and hide and restore a team. Verify that student accounts have no administrator controls. |
| Usability and performance (TC-31, TC-34) | Time five first-time users without coaching. At least four must submit a valid request within two minutes. On the demo computer, use 500 seeded teams, do one warm-up, and record ten course-filter runs. At least nine must finish within two seconds. |
| Security and maintainability (TC-35–36) | Verify salted hashes, account and role restrictions, separate UI and data classes, and a passing `mvn test` run on a clean checkout. |

## Recorded verification

- Windows manual checks passed for registration, sign-in, team creation and ownership, request submission, approval and decline, Joined Teams, administrator sign-in, listing hide and restore, student deactivation and reactivation, and persistence after restart.
- All three Java/SQLite integration tests passed. They cover account and listing moderation, request history and capacity, and rollback after a membership write failure.
- The formal five-person usability test and 500-team performance test remain pending.

## Software quality documentation

[![Maven verification](https://github.com/yourboyanees01-cyber/ProjectBuddy/actions/workflows/maven-verify.yml/badge.svg?branch=master)](https://github.com/yourboyanees01-cyber/ProjectBuddy/actions/workflows/maven-verify.yml)

See the [SQE documentation index](docs/README.md) for QA, test evidence, and metrics.

## Submission and demonstration

- [Final product and SQE report](docs/final-product-report.md)
- [Live demonstration and viva guide](docs/demo-and-viva.md)
- [Combined-master test and coverage evidence](docs/evidence/combined-master/README.md)

See the [SQLite database guide](database/README.md) for the schema, runtime data, and test database setup.
