# Brag Doc

A brag doc is a running log of impact with evidence. Record entries while the details are fresh,
then select the strongest stories for a promotion packet or 1:1. Each entry uses Situation, Task,
Action, Result, Metric, Scope, Competency, and Evidence Link. The `Scope` enum values are `TASK`,
`FEATURE`, `SYSTEM`, `TEAM`, `CROSS_TEAM`, and `ORG`; the template labels below map to `TEAM` and
`CROSS_TEAM`.

## Entry 1: Cut checkout validation failures after a Spring Boot 4.2.1 upgrade

- **Competency:** QUALITY
- **Scope:** Team
- **Situation:** After upgrading a checkout service to Spring Boot 4.2.1 and Java 27, malformed
  requests returned inconsistent error bodies and support tickets increased.
- **Task:** Restore a predictable API contract without slowing the release train.
- **Action:** Added boundary validation tests, mapped validation failures to RFC 9457
  `ProblemDetail` responses, and documented the contract in the service README.
- **Result:** Checkout clients received one error shape and support tickets about validation
  disappeared from the weekly report.
- **Metric:** 38% fewer checkout support tickets over 4 weeks.
- **Evidence:** [CareerArtifactsTest.java](../src/test/java/bible/career/CareerArtifactsTest.java)

## Entry 2: Made capacity assumptions explicit in design reviews

- **Competency:** DESIGN
- **Scope:** Cross-team
- **Situation:** Design reviews argued about databases before anyone wrote down traffic or growth.
- **Task:** Create a shared estimation sheet and require assumptions in every design answer.
- **Action:** Codified the capacity model, ran two review workshops on a checkout and notification
  design, and added a completeness checklist to the team template.
- **Result:** Reviewers compared options against the same assumptions and rejected one design that
  had underestimated storage by a factor of ten.
- **Metric:** 2 of 2 design reviews completed in 45 minutes; one design corrected before build.
- **Evidence:** [CapacityEstimator.java](../src/main/java/bible/career/interview/CapacityEstimator.java)

## Entry 3: Reduced onboarding time for the career lab

- **Competency:** MENTORING
- **Scope:** Team
- **Situation:** New engineers spent time finding how shared labs map to the book chapters.
- **Task:** Make the lab runnable and understandable in one sitting.
- **Action:** Wrote the README run/test commands, linked every artifact from the chapter index,
  and paired with two new engineers to verify the path.
- **Result:** New engineers ran the full test suite and explained one artifact within the first
  session.
- **Metric:** Onboarding checklist completed by 2 of 2 new engineers in 1 session.
- **Evidence:** [README.md](../README.md)

## Maintenance rules

- Add an entry within 48 hours of a shipped outcome.
- Use a number that a reviewer can verify; link the test, dashboard, ticket, or decision record.
- Revisit quarterly, merge duplicates, and drop claims you cannot evidence.
- Never include customer secrets, private URLs, or unreleased company data.
