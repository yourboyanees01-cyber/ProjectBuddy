# Non-functional and user acceptance test record

| Case | Acceptance check | Status |
|---|---|---|
| TC-31 | At least 4 of 5 first-time users submit a valid request within 120 seconds each without coaching. | Pending |
| TC-32 | Inject failed writes during creation and approval and verify rollback. | Pass |
| TC-33 | Compare committed records before and after restart using the same database. | Partial |
| TC-34 | Seed 500 teams, warm up once, and time ten filter runs. At least nine must finish within two seconds. | Pending |
| TC-35 | Check salted hashes and session, role, ownership, and request visibility rules. | Partial |
| TC-36 | Inspect class responsibilities and run Maven tests from a clean checkout. | Partial |

Record the tested build, environment, and actual outcome. Keep the raw timings with the [test evidence](../evidence/README.md).
