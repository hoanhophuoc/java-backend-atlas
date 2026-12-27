# Vulnerability triage table

Inputs below are synthetic training examples for `CveTriagePolicy`, evaluated on 2026-12-26.
They are not vulnerability disclosures for the versions in this lab.

| Finding | CVSS | EPSS | KEV | Reachable | Fixed version | Action | Due date |
|---|---:|---:|---|---|---|---|---|
| EXAMPLE-001 | 9.8 | 0.42 | no | yes | 2.1.0 | PATCH_EMERGENCY | 2027-01-02 |
| EXAMPLE-002 | 7.5 | 0.08 | no | yes | 4.2.2 | PATCH_SPRINT | 2027-01-25 |
| EXAMPLE-003 | 5.3 | 0.01 | no | yes | 7.1.2 | PATCH_PLANNED | 2027-03-26 |
| EXAMPLE-004 | 6.1 | 0.71 | yes | yes | 2.0.1 | PATCH_EMERGENCY | 2027-01-02 |
| EXAMPLE-005 | 8.8 | 0.03 | no | no | 3.0.0 | MONITOR | 2027-06-24 |

## Triage rules

- KEV listing overrides CVSS and reachability: emergency patch within 7 days.
- Critical reachable findings: patch within 7 days; critical unreachable: sprint (30 days).
- High reachable: 30 days; medium reachable: 90 days; low reachable: 180 days.
- Unreachable findings stay on a 180-day monitor list until an upstream fix is available.
- Record reachability evidence (call path or dependency-excluded class) before marking a finding unreachable.
