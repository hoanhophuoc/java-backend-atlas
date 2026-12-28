# Case Study: Turning Career Advice into Tested Artifacts

## Context

Career advice is easy to read and hard to apply. Engineers need level expectations, promotion
evidence, design-interview practice, portfolio proof, and a sustainable learning plan. A personal
reading list has no feedback loop: nothing checks whether a promotion packet has quantified results,
whether a README explains how to run tests, or whether a 90-day plan is overloaded. The lab turns
those practices into small policies, templates, and deterministic tests.

## Constraints

- The repository must stay English-only, offline, and buildable with Java 27, Gradle 9.9.4, and
  Spring Boot 4.2.1.
- No company-internal ladder, customer data, credentials, or private URLs may appear in artifacts.
- Every policy needs a happy path, a validation path, and an edge case covered by tests.
- Advice must not present a single company's career framework as universal; pointed external
  references and caveats are required.

## Options

1. **Write a long prose guide only.** Lowest build cost, but no executable checks and no way to
   show that a template works.
2. **Build a workflow web app with a database and UI.** Closer to a product, but adds auth, hosting,
   persistence, and operational scope far beyond a career chapter.
3. **Build deterministic policy components plus reviewable artifacts.** Small Java 27 domain
   classes, an offline Spring Boot context, Markdown templates, and tests that validate the
   artifacts. Chosen.

## Decision

Option 3. Each chapter maps to a package (`levels`, `interview`, `portfolio`, `learning`) and an
artifact folder with the same name. A shared artifact test walks every Markdown file, checks relative
links, and verifies required sections and evidence. The trade-off is deliberate: the lab tests the
consistency of evidence, not the truth of a person's career story.

## Architecture

```text
CareerApplication (Spring Boot 4.2.1)
  levels/    LevelMatrix, EvidenceItem, StarEvidenceValidator, PromotionPacket, BragDoc
  interview/ CapacityEstimator, DesignAnswerValidator, InterviewScorecard, ScorecardValidator
  portfolio/ PortfolioValidator, CaseStudyValidator, ImpactStoryValidator,
             CommunicationValidator, DemoValidator
  learning/  LearningPlanValidator, SourceQualityPolicy, ReviewRhythm,
             WeeklyRetro/RetroValidator, ReleaseWatch
  support/   MarkdownLinkChecker

Artifacts: levels/*.md, interview/*.md, portfolio/*.md, learning/*.md, README.md
Tests:     four package test classes + CareerArtifactsTest + CareerApplicationTest
```

The core design choice is separation of **validation rules** from **artifacts**. A rule such as
"every promotion packet has at least three STAR items covering four competencies and senior+ scope"
lives in Java and is tested directly. The templates then use those rules in realistic examples.

## Evidence

- [PromotionPacket.java](../src/main/java/bible/career/levels/PromotionPacket.java) and
  [`CareerLevelsTest.java`](../src/test/java/bible/career/levels/CareerLevelsTest.java).
- [CapacityEstimator.java](../src/main/java/bible/career/interview/CapacityEstimator.java) and
  [`SystemDesignInterviewTest.java`](../src/test/java/bible/career/interview/SystemDesignInterviewTest.java).
- [PortfolioValidator.java](../src/main/java/bible/career/portfolio/PortfolioValidator.java) and
  [`PortfolioAndCommunicationTest.java`](../src/test/java/bible/career/portfolio/PortfolioAndCommunicationTest.java).
- [SourceQualityPolicy.java](../src/main/java/bible/career/learning/SourceQualityPolicy.java) and
  [`ContinuousLearningTest.java`](../src/test/java/bible/career/learning/ContinuousLearningTest.java).
- [CareerArtifactsTest.java](../src/test/java/bible/career/CareerArtifactsTest.java) verifies the
  artifact set, section coverage, relative links, public-artifact hygiene, and artifact-level policy rules.

## Results

- 44 deterministic tests pass with 0 failures in `./gradlew --no-daemon clean test build`.
- 19 Markdown artifacts are checked for relative links, required sections, and public-artifact hygiene.
- The capacity model reproduces the worked example: 10M DAU at 2 requests/day and 3x peak yields
  231.5 average QPS, 694.4 peak QPS, and 4.98 TiB replicated five-year storage.
- The portfolio validator rejects a README that misses required sections, contains a credential
  pattern, or leaves a placeholder.

## Lessons

Executable career artifacts make review conversations concrete. Instead of asking "is my design
good?", a reviewer can see the assumptions, calculations, and missing sections. Templates are most
useful when they fail loudly on missing evidence and when tests prove the failure path. Keep the
policy model small and honest about what it cannot judge.

## Next steps

- Add a worked cover-letter and outreach template for engineers changing industries.
- Add a salary and offer comparison worksheet that keeps private numbers out of the repository.
- Re-run the artifact checks whenever a chapter or template changes.
