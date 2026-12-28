# Java Career Lab

Owner: career-development

Pinned lab for Volume 15: Java 27, Gradle 9.9.4, Spring Boot 4.2.1. The code is a set of
small, deterministic policy components for career levels, system design interviews,
portfolio communication, and continuous learning. Company ladders and hiring rubrics
remain company-specific; this lab checks the evidence and consistency rules.

## Run

```bash
./gradlew --no-daemon clean test build
```

## Test

```bash
./gradlew --no-daemon test
```

The 44-test suite checks level expectations, STAR evidence, promotion packets, brag docs,
capacity estimates, design answer completeness, interview scorecards, portfolio README and
public-artifact hygiene, case studies, impact stories, status updates, demo outlines, learning
plans, source evaluation, weekly retros, release watches, artifact-level policy checks,
Markdown links, and the expected 19-file artifact set.

## Architecture

- `levels/` holds the level matrix, brag doc, growth plan, and promotion 1:1 template.
- `interview/` holds the framework, estimation cheat sheet, scorecard, and worked designs.
- `portfolio/` holds the public portfolio README, sanitized case study, impact stories, demo outline, and communication checklist.
- `learning/` holds the 90-day plan, skills map, source checklist, weekly retro, and release watch.

## Decisions

- [Level matrix](levels/level-matrix.md)
- [System design framework](interview/framework.md)
- [Portfolio README](portfolio/README.md)
- [90-day learning plan](learning/90-day-plan.md)
