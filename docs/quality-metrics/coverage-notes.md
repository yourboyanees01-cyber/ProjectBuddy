# ProjectBuddy automated coverage

Baseline source: `ee8f428` on `master`. Both measurements use the same production sources, JaCoCo 0.8.13, Java 21 javac, the JUnit console launcher, and a temporary SQLite database. The final run adds three headless Swing component tests.

| Run | Tests passed | Line coverage | Branch coverage |
|---|---:|---:|---:|
| Baseline | 9/9 | 193/703 = 27.5% | 63/200 = 31.5% |
| After the three new tests | 12/12 | 359/703 = 51.1% | 94/200 = 47.0% |

## Class gaps and checks

| Target | Baseline lines | Final lines | Behavior asserted |
|---|---:|---:|---|
| MyTeamsPanel.java | 0/39 | 35/39 | Owned and joined teams appear in the correct tabs, the joined member count is correct, the table is read-only, and an empty tab shows its message. |
| DataPanel.java | 0/81 | 63/81 | No action is enabled without selection. Hiding and restoring a selected listing updates the displayed visibility and restores student discovery. |
| CreatorPanel.java | 0/94 | 68/94 | The pending applicant is listed, actions enable and disable with selection, and a student with no teams sees the empty state. |

The baseline also had zero coverage in `Main.java`, which still requires an end-to-end desktop session to exercise the frame, sign-in, and navigation. The new headless checks do not cover every modal dialog or storage-error message.

## Coverage and assertion quality

Opening the listings panel would execute rendering code even if the hide action changed the wrong team. The new test selects the seeded listing, asserts its Hidden and Visible states after the corresponding actions, and verifies the restored listing through the student discovery query. The roster and ownership tests also assert the displayed state rather than only checking that a panel opens.

## Run and thresholds

With JDK 21 and Maven available, run `mvn clean verify`. The JaCoCo HTML report is generated at `target/site/jacoco/index.html`. The Maven configuration sets bundle-wide minimums of **50% line** and **46% branch** coverage, rounded down from the measured results. The recorded measurements use the standalone JaCoCo and JUnit tools. The Maven lifecycle run in this environment could not resolve Maven Central. The measured final run exceeds both configured thresholds. The baseline falls below both.

The 85% example in Lab 11 is a future improvement target for this application. The thresholds count all compiled application classes, including Swing screens. Attach the generated HTML reports or summary screenshots to the project evidence when needed.
