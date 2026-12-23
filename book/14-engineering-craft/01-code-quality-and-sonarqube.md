---
id: 14.code-quality-and-sonarqube
title: Code Quality, Static Analysis, and SonarQube
part: 14-engineering-craft
chapter: 1
level: middle
status: outline
verified_at: null
versions:
  java: '27'
  gradle: 9.9.4
sources: []
prerequisites: []
related: []
tags:
- quality
- sonarqube
---

# Code Quality, Static Analysis, and SonarQube

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** static analysis and quality gates prevent defects/technical debt from accruing; but unchecked rules/metrics create noise and false security.
- **Mental model:** compiler warnings → static analyzers (SonarQube/SpotBugs/Error Prone/Checkstyle) → quality gate (new code coverage/duplications/issues) → review/refactor loop; metrics inform, not dictate.
- **Learning outcomes:** configure static analysis/quality profiles/gates; interpret issues/metrics; use new-code quality focus; measure coverage/mutation/duplication; integrate in CI.
- **Prerequisites / artifact:** Java/Gradle, testing; lab with analyzer config, quality gate, smells/refactors before/after, and CI integration.

## 2. How it works (deep dive)

- Static analysis types: lint/style/format (Checkstyle/Spotless), bug patterns (SpotBugs/Error Prone), security (SAST/dependency), complexity/duplication (SonarQube/PMD), architecture (ArchUnit).
- SonarQube/SonarCloud concepts: projects/quality profiles/quality gates, new code period vs overall, reliability/security/maintainability ratings, cognitive complexity, duplication, coverage, issues/vulnerabilities/hotspots, PR decoration, scanner config.
- Tool choice/integration: Gradle plugins, compiler `-Werror`/Error Prone, Spotless format, JaCoCo coverage, test reports; avoiding tool overlap/conflicts/noise.
- Quality metrics meaning/limits: cyclomatic/cognitive complexity, method/class size, fan-in/fan-out, coupling/cohesion, coverage/line/branch, mutation testing, duplication tokens; why metrics are proxies.
- New-code quality strategy: ratchet/brownfield baseline, fix-forward, PR gates, suppression policy with justification/expiry, hotspot review workflow.
- Refactoring driven by smells: extract method/class, decompose conditionals, remove duplication, naming, null safety, exceptions, boundary design; behavior-preserving refactors with tests.
- Security hotspots/SAST triage: false positives, threat context, severity, remediation; not just suppress.
- Team process: code review integration, quality culture, debt backlog/prioritization, DORA/quality metrics, avoiding gamification.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Java 27, Gradle, SonarQube/SonarCloud (version/plugin verified), SpotBugs/Error Prone/Spotless/ArchUnit versions verified; Boot 4.2.1 codebase example.
- **Guided labs:** configure analyzer/quality gate/new-code focus; find pre-seeded smells and refactor with tests; triage a hotspot; CI PR decoration/gate output; compare before/after metrics.
- **Best practices:** gate new code; automate formatting; review issues as code review; fix root causes not suppress; keep ruleset curated; track debt with ownership.
- **Code module (planned):** `code/java-code-quality/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Current SonarQube/SonarCloud, SpotBugs, Error Prone, Spotless, and ArchUnit support for Java 27 and Spring Boot 4.2.1.
- Quality profiles, rule configuration, and CI gates.

## 5. Alternatives and trade-offs

- **SonarQube vs individual linters:** SonarQube is centralized/dashboards/quality gates; individual linters are faster/local/lightweight; combine.
- **Coverage vs mutation testing:** coverage shows executed lines; mutation shows assertion strength at higher runtime; use coverage gate + targeted mutation.
- **Quality gate on all code vs new code:** overall gate blocks brownfield progress; new-code gate ratchets without boiling ocean.
- **Strict zero-warning vs pragmatic thresholds:** zero warnings increases discipline but can be noisy; curate high-value rules and triage.
- **Suppress vs fix:** suppression is sometimes necessary for false positives/intentional patterns; require justification/expiry.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Brownfield codebase | Gate new code + targeted debt backlog | Blocking every PR on old issues |
| Formatting/style | Automated formatter/CI check | Reviewing style manually |
| Bug/security patterns | Error Prone/SpotBugs/Sonar SAST | Only compiler warnings |
| Critical logic confidence | Mutation testing on core packages | Coverage percentage alone |
| Hotspot/finding | Triage with context + fix or document | Blind suppression |

## 7. Production checklist

- [ ] Toolchain/rules/profiles/quality gate configured and versioned in repo/CI.
- [ ] New-code gate + PR feedback integrated; brownfield baseline tracked.
- [ ] Suppression policy with justification/owner/expiry.
- [ ] Security hotspots/SAST triaged and tracked to resolution.
- [ ] Metrics reviewed for trends, not gamified; debt ownership exists.

## 8. Pitfalls

1. **Coverage/quality metric gaming** — high scores with bad code; review meaningful issues/assertions.
2. **Noise overload** — uncurated rules ignored; curate/prioritize high-value findings.
3. **Blocking on brownfield debt** — no PRs merge; gate new code and budget debt.
4. **Suppressing security findings** — risk hidden; require justification/review.
5. **Analysis only in IDE** — CI drift; run in pipeline with same config.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** analyzer config + quality gate/new-code setup; seeded code smells refactored with tests; hotspot triage artifact; CI output demonstrating gate and before/after metrics.
- **Evidence required at verification:** analyzer/CI output, refactor tests, and official Sonar/analyzer docs.

## 10. Self-check

1. Which issues should block a merge, and which should not?
2. Why gate new code instead of all existing code?
3. What do coverage, mutation testing, and complexity each tell you?
4. How should security hotspots and suppressions be handled?

## 11. Sources

- **Target official sources:** SonarQube/SonarCloud docs, Error Prone/SpotBugs/Checkstyle/Spotless/ArchUnit docs, JaCoCo/PIT docs, Gradle docs.
- **Volume books:** Clean Code; Refactoring 2e; Working Effectively with Legacy Code; Software Engineering at Google.
- **Packet plan:** create `sources/excerpts/14-code-quality-and-sonarqube.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
