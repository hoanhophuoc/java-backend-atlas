# Interview Scorecard and Rubric

Use one scorecard per interview. Write notes and ratings independently before the debrief, then
calibrate. Google re:Work recommends standardized rubrics with clear anchors for outstanding,
solid, borderline, and poor answers, plus detailed evidence notes and interviewer calibration
(<https://rework.withgoogle.com/intl/en/guides/a-guide-to-structured-interviewing-for-better-hiring-practices>).

## Dimensions and anchors

| Dimension | Poor (1) | Borderline (2) | Solid (3) | Outstanding (4) |
|---|---|---|---|---|
| Requirements | Jumps to components; ignores users and constraints | Gathers some requirements; misses scale or SLOs | Confirms functional, non-functional, scope, and assumptions | Reframes ambiguity, prioritizes journeys, and identifies hidden constraints |
| Estimation | No numbers or inconsistent units | Rough numbers without peak, split, or storage | Correct QPS, peak, read/write, storage, and headroom with assumptions | Sensitive analysis, growth scenario, and cost/operational implications |
| Design | No coherent diagram or data flow | Partial components; API or data model missing | Clear stateless services, API, data model, partition key, and diagram | Clean decomposition with explicit consistency and partition strategy |
| Depth | Buzzwords only | Names a component without trade-off or failure reasoning | Explains bottleneck, indexing/caching/queue choice, and failure path | Quantifies limits, hot keys, fan-out, idempotency, and operational signals |
| Reliability | Ignores failure and consistency | Mentions retries without duplicate or DLQ handling | Timeouts, retries with backoff, idempotency, consistency, and recovery | Backpressure, load shedding by criticality, error budget, and SLO-driven alerts |
| Communication | Silent or disorganized; overruns time | Partial narration; misses hints | Timeboxed, narrates assumptions, checks in, summarizes | Adapts explanation to interviewer, invites challenge, and makes trade-offs crisp |
| Trade-offs | One option asserted as "best" | Two options with shallow comparison | Compares at least two options against requirements | States what evidence would change the decision and how to evolve later |

## Scoring rules

- Rate all seven dimensions; a missing dimension is not a neutral score.
- Record a concrete evidence note for every dimension; no note means no rating.
- A `POOR` dimension requires `NO_HIRE` or a documented calibration escalation.
- `STRONG_HIRE` requires every dimension at `SOLID` or better.
- All dimensions at `SOLID` or better with `NO_HIRE` is a calibration flag, not a decision.
- A `SOLID` score means the candidate met the bar without prompting beyond normal hints.

## Worked scorecard summary

Candidate: senior backend role. Prompt: URL shortener with analytics.

- Requirements: Solid. Confirmed redirect latency target, 90% reads, custom short codes, abuse.
- Estimation: Outstanding. Correct QPS, peak, headroom, retention, replication, and cache sizing.
- Design: Solid. Stateless redirect, primary/replica database, cache, async click events.
- Depth: Solid. Discussed hot keys, short-code generation, cache invalidation, analytics sampling.
- Reliability: Solid. Timeout, retry with jitter, idempotent writes, queue DLQ, degraded analytics.
- Communication: Solid. Timeboxed phases and summarized assumptions before drawing.
- Trade-offs: Solid. Compared base62 counter vs hash vs preallocated range; chose range allocation.
- Recommendation: HIRE. Rationale: every dimension at least Solid; strong estimation and clear
  failure reasoning; analytics consistency stayed explicitly eventual.

## Debrief questions

1. What exact behavior made the difference between Borderline and Solid?
2. Did the candidate update the design when given a hint?
3. Which assumptions did the candidate state unprompted?
4. Would you trust this candidate with the target level's scope after onboarding?
5. What evidence is missing if the group disagrees?

Related: [`ScorecardValidator.java`](../src/main/java/atlas/career/interview/ScorecardValidator.java)
