---
chapter: 14.code-quality-and-sonarqube
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Code Quality, Static Analysis, and SonarQube

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Sonar way has four conditions: 0 new issues, all new Security Hotspots reviewed, new-code coverage >= 80%, new-code duplication <= 3% | SonarQube Server 2026.6 Understanding quality gates | yes | Verbatim conditions; read-only default gate; separate Sonar way for agentic AI gate also exists. |
| 2 | PR analysis applies only new-code conditions; new code is relative to target branch; definitions include Previous version, Number of days, Specific analysis, Reference branch | Understanding quality gates; Quality standards and new code | yes | Confirmed. |
| 3 | Fudge factor ignores duplication until >= 20 new lines and coverage until >= 20 new lines to cover; enabled by default; property `sonar.qualitygate.ignoreSmallChanges` | Understanding quality gates; Managing project quality gate | yes | Chapter and packet now attribute the split thresholds to the quality-gates page and note the default/timeout. |
| 4 | Current docs list the hotspot condition while marking reviewed hotspots deprecated and phasing them out toward vulnerabilities/security issues; duplication/security not measured on test code | Understanding quality gates | yes | Nuance confirmed; chapter avoids claiming the whole stack runs on Java 27 (server/scanner have their own JDK requirements). |
| 5 | Tool roles: Error Prone compile-time, SpotBugs bytecode, Spotless format, JaCoCo coverage, PIT mutation, ArchUnit architecture tests | Official tool sites | yes | All six descriptions accurate; lab does not add these plugins. |
| 6 | Lab: 51 tests; QualityGateTest 8, SuppressionAndSonarConfigTest 5; policy model and scanner `sonar.qualitygate.wait=true` | Local run `./gradlew --no-daemon clean test build` | yes (local) | Verifier could not access repository files; local build gate confirms 51 tests / 0 failures. |

## Version-specific checks

- [x] Pinned versions exist and are current: Java 27, Gradle 9.9.4, Spring Boot 4.2.1, SonarQube Server 2026.6 documentation.
- [x] Current Sonar way gate modeled; hotspot phase-out nuance recorded instead of teaching deprecated behavior as best practice.
- [x] No legacy/deprecated/removed API used in the lab.

## Code checks

- [x] `QualityGatePolicy` implements zero new issues, hotspot review, 80% coverage, 3% duplication, and the 20-line fudge factor.
- [x] `quality/sonar-project.properties`, `quality/sonar-quality-gate.json`, `quality/quality-policy.md`, `quality/suppressions.md` exist and are checked by `CraftArtifactsTest`.
- [x] `cd code/java-engineering-craft && ./gradlew --no-daemon clean test build` — 51 tests, 0 failures.

## Findings

1. [minor, applied] Split the fudge-factor citation: duplication ignores <20 new lines and coverage ignores <20 new lines to cover (quality-gates page), while the project override/default behavior is on the fudge-factor page. Chapter now states both and mentions `sonar.qualitygate.timeout`.
2. [minor, applied] Added the current hotspot deprecation nuance (metric deprecated, rules now raise vulnerabilities/security issues; Sonar way still lists the condition), and clarified that Java 27 is the analyzed project toolchain, not the SonarQube Server host JDK requirement.
3. [minor, applied] Added test-code caveat (duplication and security issues not measured on test code) and the separate agentic-AI gate to the deep dive.
4. [minor, noted] Tool version pins (Error Prone 2.43.0+ requires JDK 21+, JaCoCo 0.8.16 for Java 27, PIT/SpotBugs/ArchUnit versions) are not added because the lab does not apply those plugins; the chapter describes tool roles without version claims.

## Verdict

pass — all externally checkable claims match official SonarQube Server 2026.6 and tool documentation; minor precision corrections were applied; the lab passes 51 tests.
