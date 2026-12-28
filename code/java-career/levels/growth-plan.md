# Growth Plan: Mid to Senior

Date: 2026-12-26
Current level: Mid (feature-scoped)
Target level: Senior (system-scoped)
Manager calibration meeting: 2027-01-08

## Gap analysis

| Competency | Current evidence | Senior expectation | Gap | Stretch action |
|---|---|---|---|---|
| Design | Owns feature APIs | Owns architecture and evolution for a system | Needs system-level trade-off record | Lead one design review and publish an ADR |
| Operations | Instruments features | Owns SLOs and reliability improvements | No owned SLO or incident follow-up | Own one SLO and run a failure drill |
| Communication | Writes scope and options | Communicates trade-offs across teams | Limited cross-team writing | Present one design to two partner teams |

## 90-day plan

1. **Design:** Lead the notification service design review. Write options, assumptions, data model,
   failure analysis, and an ADR. Review with a staff engineer and two partner teams.
2. **Operations:** Define one user-facing SLI/SLO for notification delivery, add a dashboard, and
   run one failure drill with an explicit error budget.
3. **Communication:** Present the design at the engineering forum and collect written feedback from
   at least three reviewers.

## Stretch project

Project: notification retry and dead-letter path for the shared Spring Boot lab.
Sponsor: staff engineer on the platform team.
Success evidence: merged design record, reviewed SLO, and drill notes.
Checkpoint: biweekly on Fridays; formal review after 90 days.

## Feedback loop

- Ask manager for one specific behavior to stop, start, and continue every two weeks.
- Ask a peer reviewer for feedback on the ADR and the forum presentation.
- Update the brag doc after each milestone with a metric and evidence link.

## Progress check

- [ ] ADR reviewed by two partner teams.
- [ ] SLO has a dashboard and an owner.
- [ ] Failure drill notes recorded and action items closed.
- [ ] Brag doc has three senior-scope stories.
- [ ] Manager confirms readiness or names the next gap.

Related: [`LevelMatrix.java`](../src/main/java/atlas/career/levels/LevelMatrix.java)
