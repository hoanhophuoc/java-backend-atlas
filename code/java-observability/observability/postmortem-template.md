# Postmortem: <incident title>

## Summary

One paragraph that states what happened, when it happened, and how it was resolved.

## Impact

List affected services, users, SLO budget consumed, error ratio, and duration.

## Timeline

| Time (UTC) | Event |
| --- | --- |
| 00:00 | Alert fired and on-call acknowledged. |
| 00:05 | Mitigation applied. |
| 00:15 | Service recovered and alerts cleared. |

## Root Cause

Describe the technical and organizational conditions that allowed the failure.
Use traces, metrics, logs, GC logs, thread dumps, and JFR recordings as evidence.

## What Went Well

List detection, response, and communication practices that helped.

## What Went Poorly

List gaps in observability, runbooks, alerts, or coordination.

## Action Items

| Action | Owner | Due date | Tracking issue |
| --- | --- | --- | --- |
| Add a missing alert or dashboard panel. |  |  |  |
| Update the runbook with the verified mitigation. |  |  |  |
