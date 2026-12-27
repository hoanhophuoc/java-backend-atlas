# Weekly Retro Template

Run this retro on Friday for 30 minutes. Keep it short and make the next experiment small enough to
finish in one week. The executable check is `RetroValidator.actionable(...)` in
[`RetroValidator.java`](../src/main/java/bible/career/learning/RetroValidator.java).

## Week of 2026-12-21

- **What I learned:** The capacity model makes peak and retention assumptions visible; without
  replication and retention, the URL shortener storage estimate was off by 15x.
- **What I built:** Implemented `CapacityEstimator` and added a worked URL shortener example with
  231.5 average QPS and 4.98 TiB five-year storage.
- **What blocked me:** I kept reading additional design articles instead of writing my own answer
  and asking for a score.
- **Next experiment:** Complete one 45-minute design answer with the scorecard, record assumptions
  first, and ask a peer to rate reliability and trade-offs.
- **Evidence link:** [estimation-cheatsheet.md](../interview/estimation-cheatsheet.md)

## Retro questions

1. What did I learn that changed a decision or explanation?
2. What did I actually build, write, or teach this week?
3. What blocked progress, and was it knowledge, scope, or energy?
4. What is the smallest testable experiment for next week?
5. Where is the evidence, and who can review it?

## Rules

- Write a concrete insight, not "read about Kafka".
- Link the artifact or note; if there is no link, the week is a lead, not a result.
- If a goal is stalled for three weeks, shrink it or drop it.
- Celebrate a finished small artifact more than a long reading list.
- Keep private reflections out of the public repository.
