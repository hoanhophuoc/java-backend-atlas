# Runbook: new-code quality gate failing on pricing PRs

Owner: platform-engineering
Last reviewed: 2026-12-26

## Alert

The `craft-new-code` quality gate fails on a pull request, or `sonar.qualitygate.wait=true`
makes CI fail after analysis. The merge is blocked until the gate is green or an approved
suppression is recorded.

## Diagnosis

1. Open the failed gate condition and confirm whether it is new issues, hotspots, coverage,
   or duplication.

```bash
./gradlew --no-daemon test
python3 - <<'PY'
import json
gate = json.load(open('quality/sonar-quality-gate.json'))
print(gate['name'], [(c['metric'], c['operator'], c['threshold']) for c in gate['conditions']])
PY
```

2. If the failure is coverage, inspect the JaCoCo report path configured in
   `quality/sonar-project.properties` and add assertions for the changed branch.
3. If the failure is a security hotspot, record the threat context and either fix it or add
   a reviewed suppression with justification, owner, and expiry.

## Mitigation

- Fix the root cause in a small follow-up commit and re-run the gate.
- For a false positive, add a time-boxed entry to `quality/suppressions.md`, then re-run.
- If the gate passes but the change is risky, disable the new pricing path through the
  strangler percentage or revert the PR; do not force-push `main`.

## Escalation

Escalate to the platform-engineering on-call when the scanner cannot run, when the quality
profile changes unexpectedly, or when a security hotspot is rated critical. Include the PR
link, gate condition, and failed analysis ID.
