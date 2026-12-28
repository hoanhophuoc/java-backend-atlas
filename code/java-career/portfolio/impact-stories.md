# Impact Stories

Use these two stories as models for a promotion packet, interview, or performance review. Replace the
details with your own verified outcomes and link the real evidence. The pattern is Situation, Task,
Action, Result, Metric, Audience.

## Story 1: Checkout validation after the Spring Boot 4.2.1 upgrade

- **Audience:** Manager and promotion committee.
- **Situation:** Checkout validation errors changed shape during the Java 27 / Spring Boot 4.2.1
  upgrade. Support tickets rose and mobile clients had to special-case responses.
- **Task:** Restore a stable API contract before the busy season without delaying the platform migration.
- **Action:** I mapped all controller validation paths, introduced `ProblemDetail` responses for
  malformed requests, added contract tests for each error path, and published a migration note for
  client teams.
- **Result:** Mobile and web clients consumed one error contract; validation-related tickets dropped
  and the platform team reused the tests for two other services.
- **Metric:** 38% fewer checkout support tickets over 4 weeks; 2 additional services adopted the
  same error contract.
- **Evidence:** [CareerArtifactsTest.java](../src/test/java/atlas/career/CareerArtifactsTest.java)

## Story 2: A shared estimation sheet for design reviews

- **Audience:** Cross-team engineering forum.
- **Situation:** Design reviews opened with database choices before anyone agreed on traffic,
  retention, or availability targets. One proposal had silently ignored replication and five-year
  retention.
- **Task:** Give reviewers a simple, consistent way to compare assumptions and expose expensive
  mistakes early.
- **Action:** I built a small capacity model, wrote worked examples for a URL shortener and a
  notification fan-out, and ran two 45-minute practice reviews. During the checkout review I asked
  the team to show peak QPS, read/write split, and storage before choosing a database.
- **Result:** Reviewers compared proposals on the same numbers. The checkout design corrected a
  tenfold storage underestimate before implementation, and the review template now asks for explicit
  assumptions.
- **Metric:** 2 reviews completed in 45 minutes; 1 design corrected before build; 10x storage error
  caught before implementation.
- **Evidence:** [CapacityEstimator.java](../src/main/java/atlas/career/interview/CapacityEstimator.java)

## Writing rules

- Lead with the outcome and the scope; keep the situation short.
- Describe what you personally decided or did, not only what the team shipped.
- Use a number a reviewer can check; name the measurement window.
- Link evidence and credit collaborators.
- Keep the story under 250 words for interviews; keep a longer version in the brag doc.
