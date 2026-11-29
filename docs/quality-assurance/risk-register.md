# ProjectBuddy risk register

## 1. Assessment method

Likelihood is low for uncommon conditions, medium for plausible routine conditions, and high when recurring evidence indicates likely occurrence. Impact is low for inconvenience, medium for task disruption, and high for an access or data-integrity failure. Review high-impact risks first. Ratings and owner roles are proposed.

## 2. Risks and responses

| ID | Risk | Likelihood | Impact | Owner role | Mitigation and evidence | Status |
|---|---|---|---|---|---|---|
| R01 | Approvals exceed capacity | Medium | High | Request tester | Block approval at capacity. [TC-21](../evidence/README.md) | Verified for tested scenario |
| R02 | Failed write leaves inconsistent records | Medium | High | Integration tester | Inject failed membership writes in both transactions. TC-32 | Verified in integration |
| R03 | Unauthorized decisions or moderation | Medium | High | Security reviewer | Check signed-out access, role, and ownership. TC-18, TC-30, TC-35 | Monitoring |
| R04 | Records disappear after restart | Medium | High | Persistence reviewer | Reopen the same database and compare all records. [My Teams retest](../testing/manual-checks/my-teams-restart-check.md) | Full comparison open |
| R05 | Hidden listings appear to students | Medium | Medium | Admin tester | Check discovery after hide and restore. TC-29 | Verified for tested case |
| R06 | First-time users struggle with join requests | Medium | Medium | UAT coordinator | Time five uncoached users. TC-31 | Open |
| R07 | Filtering slows with 500 teams | Medium | Medium | Performance tester | Record ten filter timings after warm-up. TC-34 | Open |
| R08 | Combined branch regressions | Medium | High | Build reviewer | Run clean Maven verification on a pinned master revision. TC-36 | Open |

## 3. Review record

The Windows last-place check blocked excess approval. The integration failure injection preserved prior state. The restart report verifies created and joined views. Full persistence, timing, and combined Maven checks still need evidence.

## 4. Status and update rules

Open risks need work or evidence. Monitoring indicates some evidence and an unresolved gap. Verified mitigation applies to the tested scenario. Record changes with the reviewer, date, evidence, reason and next action. If a risk materializes, link the GitHub defect and the retest.
