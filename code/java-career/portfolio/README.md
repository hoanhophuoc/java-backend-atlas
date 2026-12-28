# Career Evidence Lab: Java 27 / Spring Boot 4.2.1

A small, deterministic backend lab that turns career practices into reviewable artifacts:
level expectations, STAR evidence, system design estimation, interview scorecards, portfolio
communication, and a 90-day learning plan.

## What it does

The lab exposes Java 27 policy components and runnable checks for four career workflows:

- **Levels and promotion:** maps expectations, finds competency gaps, validates STAR evidence, and
  checks whether a promotion packet covers enough competencies and scope.
- **System design interviews:** computes QPS, peak, read/write split, retention, replication, and
  storage; checks design-answer completeness and scorecard consistency.
- **Portfolio and communication:** validates a public README, scans for accidental credentials and
  placeholders, checks case studies, impact stories, status updates, and demo outlines.
- **Continuous learning:** validates a 90-day plan, skill gaps, source quality, weekly retros, and
  a low-noise release watch.

The artifacts are the main output: see the [sanitized case study](case-study.md),
[impact stories](impact-stories.md), [demo outline](demo-outline.md), and
[communication checklist](communication-checklist.md).

## Why it matters

Hiring managers spend only a few minutes on a profile or repository. GitHub's own guidance says a
helpful README includes key features, setup and run steps, a demo, and testing instructions
(<https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes>).
This repository shows the same structure with evidence a reviewer can run, not claims they must
take on trust.

## How to run

From the lab root (`code/java-career/`):

```bash
./gradlew --no-daemon clean test build
```

The build uses Java 27, Gradle 9.9.4, and Spring Boot 4.2.1. It runs offline for the policy checks
and does not call external services.

## How to test

```bash
./gradlew --no-daemon test
```

The 44 deterministic tests cover level matrices, STAR evidence, promotion packets, capacity
estimates, design completeness, scorecard rules, README and public-artifact hygiene, artifact-level
policy validation, case studies, impact stories, status updates, demo outlines, learning plans,
source policy, retros, release watches, artifact links, and Spring Boot context startup.

## Trade-offs

- **Deterministic policy models vs live services:** the lab does not call a company HR system,
  ATS, LMS, or GitHub API. It models review rules and artifact hygiene locally, which keeps tests
  fast and reproducible; live integrations would add credentials, network failures, and changing
  vendor APIs.
- **Illustrative ladder vs company rubric:** the level matrix is a worked example. GitLab and
  Dropbox publish frameworks, but scope and calibration are company-specific; always replace the
  reference rows with the employer's current rubric.
- **Small focused classes vs one workflow engine:** each policy is independent and easy to test.
  A single workflow engine would reduce duplication at larger scale but add coupling this small
  lab does not need.
- **Artifact checks vs human judgment:** automated checks catch missing sections, missing metrics,
  and accidental credentials. They cannot judge whether a story is truthful or a design choice is
  wise; a peer or manager must review meaning.

## Evidence

- Test suite: [`CareerArtifactsTest.java`](../src/test/java/bible/career/CareerArtifactsTest.java)
  and the four package test classes under `src/test/java/bible/career/`.
- Capacity model: [`CapacityEstimator.java`](../src/main/java/bible/career/interview/CapacityEstimator.java).
- Promotion model: [`PromotionPacket.java`](../src/main/java/bible/career/levels/PromotionPacket.java).
- Sanitized experiment: [case study](case-study.md) and [worked designs](../interview/worked-designs.md).
- Build configuration: [`build.gradle.kts`](../build.gradle.kts).
