# 10-Minute Demo Outline: Career Evidence Lab

## Audience

Engineering hiring manager and one senior engineer (interview panel).

## Story arc

1. **Problem (1 minute):** Career advice is prose; proof of work is scattered and hard to verify.
2. **Idea (1 minute):** Turn each career practice into a small policy plus a reviewable artifact
   and test it on Java 27 / Spring Boot 4.2.1.
3. **Walkthrough (5 minutes):** Show one policy from each of the four packages.
4. **Proof (2 minutes):** Run the test suite and show the artifact checks catching a bad README.
5. **Trade-offs and next steps (1 minute):** Offline model, company-specific calibration, human
   review still owns truth.

## Live steps

1. Open [README.md](../README.md) and point to the four folders, the run command, and the 44-test
   suite. State the pinned toolchain: Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
2. Open [PromotionPacket.java](../src/main/java/bible/career/levels/PromotionPacket.java). Explain
   the three-item, four-competency, senior+ scope rule and the STAR validator.
3. Open [CapacityEstimator.java](../src/main/java/bible/career/interview/CapacityEstimator.java).
   Walk through the URL shortener example: 10M DAU -> 231.5 average QPS -> 694.4 peak QPS -> 4.98
   TiB replicated storage.
4. Open [PortfolioValidator.java](../src/main/java/bible/career/portfolio/PortfolioValidator.java).
   Point out the six required README sections, secret patterns, and placeholder checks.
5. Run `./gradlew --no-daemon test` from `code/java-career/` and show the passing report.

## Proof points

- 44 deterministic tests, 0 failures; 19 Markdown artifacts checked for relative links and public-artifact hygiene.
- A promotion packet fails until it has three valid STAR stories, four competencies, and team+ scope.
- The README validator rejects missing sections, credential patterns, and placeholders.
- A 90-day plan is rejected if it exceeds three goals or eight weekly hours.

## Fallback plan

If Gradle or the local JDK fails, open the generated test report or the test source files and walk
through assertions for the same four rules. Do not debug the live environment during a timed demo;
show the committed artifacts and offer to share the run log afterward.

## Q&A topics

- Why not build a full web app with a database? Scope and operational cost; this lab tests rules.
- How would you adapt the level matrix to a company? Replace the reference rows with the calibrated
  rubric and manager expectations; the gap/packet logic still applies.
- How do you stop secret leaks? Validator patterns plus review and history scanning; no single
  regex is sufficient.
- How do you measure whether the career system works? Track evidence quality, review cycle time,
  onboarding tasks completed, and promotion outcomes with calibration review.
