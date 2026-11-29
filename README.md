<h1 align="center">🤝 ProjectBuddy</h1>

<h3 align="center">Course Project Team Finder and Join Request Manager</h3>

<p align="center"><em>Find a course team, request a place, and keep track of your membership.</em></p>

<div align="center">

`☕ Java 21` &nbsp; `🖥️ Swing` &nbsp; `🗄️ SQLite` &nbsp; `📦 Maven Wrapper` &nbsp; `🧪 JUnit 5` &nbsp; `📊 JaCoCo`

`Software Quality Engineering` &nbsp; `🎓 Sukkur IBA University` &nbsp; `📅 Fall 2026`

[![Maven verification](https://github.com/yourboyanees01-cyber/ProjectBuddy/actions/workflows/maven-verify.yml/badge.svg?branch=master)](https://github.com/yourboyanees01-cyber/ProjectBuddy/actions/workflows/maven-verify.yml)

**[🚀 Quick Start](#quick-start) · [✨ Features](#features) · [🔄 How It Works](#how-it-works) · [📁 Structure](#structure) · [🧪 Quality Evidence](#quality-evidence) · [👥 Team](#team)**

</div>

---

## Quick Start

### Run the packaged app on Windows

1. Install Java 21 or newer and confirm `java -version` in Command Prompt.
2. Extract the separately distributed ProjectBuddy ZIP. Keep `ProjectBuddy.jar` and `lib/` together.
3. Double-click **Start-ProjectBuddy.cmd**. To create the first administrator, run **Setup-Administrator.cmd** and choose a sign-in ID and password.

From a graphical terminal in the extracted folder, you can also run `java -jar ProjectBuddy.jar`. Use `java -jar ProjectBuddy.jar --setup-admin` for administrator setup. The app creates `projectbuddy.db` on first launch. To reuse existing data, close the app and copy that database into the launch folder.

### Build and test from source

Use JDK 21 and run the wrapper from the repository root. The first run downloads Maven.

| Platform | Command |
|---|---|
| Windows | ` .\mvnw.cmd clean verify` |
| Linux or macOS | `./mvnw clean verify` |

To launch from IntelliJ, import the repository as a Maven project and run `org.example.Main` with the repository root as the working directory. The Maven-built JAR uses the project dependencies when launched from the IDE.

## Features

| Role | What you can do |
|---|---|
| **Student** | Register, browse available teams by course, submit requests, track their status, and view created or joined teams. |
| **Team creator** | Create a listing, see current and pending members, and approve or decline requests. |
| **Administrator** | Search student accounts, change account status, and hide or restore team listings. |

## How It Works

1. A creator publishes a team and occupies its first place.
2. Another student finds the listing and submits a join request. It appears as **Pending** in **My Requests**.
3. The creator approves or declines it. Approval adds the applicant to the team when a place is available.
4. If the team is full, the next approval is blocked and the request stays **Pending**. [See the Windows evidence](docs/evidence/README.md).

## Structure

| Path | Purpose |
|---|---|
| [`src/main/java/`](src/main/java/) | Java Swing screens, application rules, and SQLite access |
| [`src/main/resources/`](src/main/resources/) | Canonical SQLite schema |
| [`src/test/java/`](src/test/java/) | JUnit unit, integration, and Swing component tests |
| [`database/`](database/) | Database setup and local data guide |
| [`docs/`](docs/README.md) | SQE plans, execution evidence, defects, and metrics |
| [`.github/`](.github/) | Verification workflow, issue template, and PR template |
| [`.mvn/wrapper/`](.mvn/wrapper/) | Pinned Maven Wrapper configuration |

## Quality Evidence

| Check | Recorded result |
|---|---|
| Maven verification | [Passed on Windows and Linux](https://github.com/yourboyanees01-cyber/ProjectBuddy/actions/runs/46267802714) |
| Combined standalone run | [23/23 passed, 51.49% line and 48.00% branch coverage](docs/evidence/combined-master/README.md) |
| Formal test case baseline | [18 Pass, 12 Partial, 6 Pending](docs/testing/test-execution-report.md) |
| Requirements traceability | [36 requirements mapped to tests](docs/requirements/rtm.md) |

The timed five-person usability trial and 500-team filter benchmark remain pending. See the [test cases](docs/testing/test-cases.md), [quality metrics](docs/quality-metrics/software-quality-metrics-report.md), [final report](docs/final-product-report.md), and [demo guide](docs/demo-and-viva.md).

## Team

| Team member | GitHub |
|---|---|
| Anees Hussain | [@yourboyanees01-cyber](https://github.com/yourboyanees01-cyber) |
| Pirha Mahar | [@Pirhaa](https://github.com/Pirhaa) |
| Araza Memon | [@ArazaM414](https://github.com/ArazaM414) |

See the [design review and contribution record](https://github.com/yourboyanees01-cyber/ProjectBuddy/issues/3).
