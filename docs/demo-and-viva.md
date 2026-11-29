# ProjectBuddy demonstration and viva guide

## Prepare the demo

Use a disposable SQLite database with a creator, two applicant accounts, and one administrator. Create a team with capacity two. Open the evidence index before presenting.

| Segment | Demonstration | Expected observation |
|---|---|---|
| 1 | Describe the app and show the team listing. | The creator counts as the first member. |
| 2 | Submit two requests for the one remaining spot. | Both requests start Pending. |
| 3 | Approve one, then attempt the second. | The first is accepted. The full-team warning leaves the second Pending. |
| 4 | Reopen the app with the same database and check My Teams. | The approved team remains listed. |
| 5 | Hide a team as admin and verify student discovery, then restore it. | Students see it only when visible. |
| 6 | Open the RTM and combined build evidence. | Explain planned coverage, recorded outcomes, and one defect retest. |

Use the [cropped Windows screenshot](evidence/TC-21-full-team-warning.png) if the live demo is interrupted.

## Viva preparation

- **Anees:** Explain the last-place boundary and why the second request remains Pending.
- **Pirha:** Explain the membership relation in SQLite and what her restart procedure establishes.
- **Araza:** Prepare to explain decline and resubmission using her own recorded evidence once completed.
- **Everyone:** Explain why 36 mapped requirements, 18 fully passed cases, and 51.49% line coverage measure different things. Describe how the failed-write integration test verifies rollback.
