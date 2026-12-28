# 90-Day Learning Plan

Start: 2027-01-04
End: 2027-04-04
Weekly budget: 7 hours (3 + 2 + 2)
Review rhythm: Friday retro for 30 minutes; quarterly plan review on 2027-04-02.

## Goal 1: System design clarity (3 hours/week)

- **Skill and gap:** System design — I can solve components but state assumptions and failure modes
  too late in an interview or review.
- **Action:** Practice two timed 45-minute designs each week, write the answer in the framework, and
  ask a peer to score it with the rubric.
- **Project:** Write a notification fan-out design using
  [`worked-designs.md`](../interview/worked-designs.md) and the capacity sheet.
- **Evidence of completion:** Three scored design answers with at least two SOLID-or-better rounds
  on reliability and trade-offs; one review note from a senior engineer.
- **Review date:** 2027-01-30

## Goal 2: PostgreSQL 19 query and indexing depth (2 hours/week)

- **Skill and gap:** PostgreSQL 19 — I can write SQL but do not consistently read query plans or
  choose indexes from access patterns.
- **Action:** Read the PostgreSQL 19 documentation on indexing and `EXPLAIN`, build a small schema
  with 1 million rows, and compare plans before and after each index change.
- **Project:** Add an index experiment and an `EXPLAIN (ANALYZE, BUFFERS)` write-up for a catalog
  search query; link the primary documentation (<https://www.postgresql.org/docs/19/index.html>).
- **Evidence of completion:** A one-page experiment note with before/after plans, latency numbers,
  and a decision about the index.
- **Review date:** 2027-02-20

## Goal 3: Technical writing for decision records (2 hours/week)

- **Skill and gap:** Communication — my writing explains what we built but not always the options,
  trade-offs, and decision.
- **Action:** Take Google Technical Writing One lessons, rewrite one design decision as an ADR, and
  ask two reviewers if the decision is obvious in 60 seconds.
- **Project:** Publish an architecture decision record for the PostgreSQL index experiment and a
  demo outline for the team forum.
- **Evidence of completion:** One reviewed ADR and one 10-minute demo delivery with feedback notes.
- **Review date:** 2027-03-10

## Weekly rhythm

| Day | Time | Activity |
|---|---|---|
| Tuesday | 60 min | Read primary documentation; write notes with active recall |
| Thursday | 90 min | Build the experiment or practice a timed design |
| Saturday | 60 min | Write the artifact; review questions with a peer |
| Friday | 30 min | Weekly retro: learned, built, blocked, next experiment |

## Guardrails

- Maximum three goals and eight hours per week; protect sleep and work commitments.
- Every goal needs a build artifact and a teaching or feedback step.
- If a week is missed, adjust the plan instead of doubling the next week.
- At the 90-day review, keep one goal, archive one, and replace one with a new gap.

The executable rule is `LearningPlanValidator.balanced(...)` in
[`LearningPlanValidator.java`](../src/main/java/atlas/career/learning/LearningPlanValidator.java).
