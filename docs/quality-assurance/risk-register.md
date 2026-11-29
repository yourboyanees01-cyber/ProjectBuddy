# Risk register

| Risk | Impact | Verification |
|---|---|---|
| Approval exceeds team capacity | High | Reject approval at capacity and keep the request Pending. TC-21 |
| Partial database writes | High | Inject write errors and verify rollback. TC-32 |
| Unauthorized decisions or moderation | High | Check ownership and role restrictions. TC-18 and TC-30 |
| Records lost on restart | High | Compare snapshots using the same database. TC-33 |
| Hidden listing visible in student discovery | Medium | Hide and restore a listing. TC-29 |
| First-time users struggle to request a place | Medium | Time five independent trials. TC-31 |
| Filtering is slow | Medium | Time ten runs with 500 teams. TC-34 |
