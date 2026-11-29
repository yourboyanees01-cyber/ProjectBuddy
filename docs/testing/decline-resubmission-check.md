# Decline and resubmission regression

Related cases: TC-15, TC-16 and TC-22. Tracking: #15.

## Setup
Use a disposable database, one creator, one applicant, and another student. Publish a visible team with at least one open place and record its roster size.

## Steps and expected results

1. As the applicant, submit a request. My Requests shows Pending.
2. As the creator, decline it. The roster size stays unchanged.
3. As the same applicant, verify Declined in My Requests. Submit a new request while the team is still eligible.
4. Refresh My Requests. The original entry stays Declined and the new entry shows Pending.
5. Sign in as the unrelated student and open My Requests. The other applicant’s requests are absent.

Record the build, date, tester, roster size, actual statuses, and Pass or Fail. Use screenshots without visible account identifiers. Link any issue and retest in the tracker.
