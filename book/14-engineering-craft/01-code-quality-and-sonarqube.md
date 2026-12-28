---
id: 14.code-quality-and-sonarqube
title: Code Quality, Static Analysis, and SonarQube
part: 14-engineering-craft
chapter: 1
level: middle
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  gradle: "9.9.4"
  spring-boot: "4.2.1"
  sonarqube: "2026.6"
sources:
  - id: sonar-quality-gates
    type: official
    locator: "SonarQube Server 2026.6: Understanding quality gates"
    url: "https://docs.sonarsource.com/sonarqube-server/quality-standards-administration/managing-quality-gates/introduction-to-quality-gates"
  - id: sonar-new-code
    type: official
    locator: "SonarQube Server: Quality standards and new code"
    url: "https://docs.sonarsource.com/sonarqube-server/user-guide/about-new-code"
  - id: sonar-metrics
    type: official
    locator: "SonarQube Server: Understanding measures and metrics"
    url: "https://docs.sonarsource.com/sonarqube-server/user-guide/code-metrics/metrics-definition"
  - id: sonar-fudge-factor
    type: official
    locator: "SonarQube Server: Managing a project quality gate"
    url: "https://docs.sonarsource.com/sonarqube-server/project-administration/adjusting-analysis/changing-quality-gate-and-fudge-factor"
  - id: error-prone
    type: official
    locator: "Error Prone documentation"
    url: "https://errorprone.info/"
  - id: spotbugs
    type: official
    locator: "SpotBugs documentation"
    url: "https://spotbugs.github.io/"
  - id: spotless
    type: official
    locator: "Spotless documentation"
    url: "https://github.com/diffplug/spotless"
  - id: jacoco
    type: official
    locator: "JaCoCo documentation"
    url: "https://www.jacoco.org/jacoco/trunk/doc/"
  - id: pitest
    type: official
    locator: "PIT mutation testing documentation"
    url: "https://pitest.org/"
  - id: archunit-userguide
    type: official
    locator: "ArchUnit User Guide"
    url: "https://www.archunit.org/userguide/html/000_Index.html"
  - id: packet-14-code-quality
    type: internal
    locator: "sources/excerpts/14-code-quality-and-sonarqube.md"
prerequisites: []
related:
  - 14.code-review-and-git-workflow
  - 14.refactoring-brownfield-codebases
tags:
  - quality
  - sonarqube
  - static-analysis
---

# Code Quality, Static Analysis, and SonarQube

> **TL;DR.** Gate **new code**, not the historical baseline. SonarQube Server 2026.6's built-in Sonar way gate fails on any new issue, unreviewed security hotspots, new-code coverage below 80%, or new-code duplication above 3% [SonarQube quality gates](https://docs.sonarsource.com/sonarqube-server/quality-standards-administration/managing-quality-gates/introduction-to-quality-gates). Static analyzers find candidates; engineers triage them, fix root causes, and suppress only with justification, owner, and expiry. The lab `code/java-engineering-craft/` models the gate, suppression register, scanner config, and complexity measurement on Java 27 / Spring Boot 4.2.1 with 51 deterministic tests.

## 1. Why it matters / mental model

A growing codebase does not fail because one large mistake lands. It fails because many small shortcuts accumulate: a swallowed exception here, a copied block there, a method with eleven branches, a dependency nobody reviewed. Static analysis and quality gates make those shortcuts visible while the change is still small.

The mental model is a closed loop:

1. **Change:** a developer opens a small pull request against Spring Boot 4.2.1 code on Java 27.
2. **Automated checks:** compiler warnings, formatting, bug-pattern analysis, architecture tests, and coverage run locally and in CI.
3. **Quality gate:** SonarQube compares the pull request with its target branch; only new-code conditions apply to PR analysis [SonarQube new code](https://docs.sonarsource.com/sonarqube-server/user-guide/about-new-code).
4. **Human triage:** reviewers inspect issues and security hotspots, fix the root cause, or record a time-boxed suppression.
5. **Refactor loop:** repeated findings become refactorings and are covered by tests, keeping the baseline from growing.

The most important design choice is **new-code focus**. Blocking every merge on all historical issues freezes a brownfield team. Gating what the change introduces ratchets quality upward without requiring a big-bang cleanup. SonarQube separates overall code from new code in its UI and quality gate results, and its Sonar way gate applies its conditions to new code only [SonarQube new code](https://docs.sonarsource.com/sonarqube-server/user-guide/about-new-code).

Learning outcomes:

- configure a scanner and a documented new-code quality gate for a Gradle + Spring Boot project;
- distinguish formatting, bug-pattern, security, complexity, coverage, mutation, and architecture analysis;
- interpret coverage, duplication, and complexity as proxies rather than targets to game;
- triage issues and security hotspots, and manage suppressions with ownership and expiry;
- keep analysis deterministic in CI and tie findings to small, tested refactors.

Prerequisites: Java/Gradle basics and JUnit tests. The artifacts are under `code/java-engineering-craft/quality/` and the executable policy is `QualityGatePolicy`.

## 2. How it works (deep dive)

### Analysis layers

Static analysis is a stack of complementary checks, not one tool:

| Layer | Typical tools | Finds | Runs |
|---|---|---|---|
| Formatting/style | Spotless, formatter | whitespace, import order, line layout | fast; pre-commit and CI |
| Bug patterns | Error Prone, SpotBugs | likely defects such as bad equals, null derefs, misuse of APIs | compile or bytecode phase |
| Security | SonarQube SAST, dependency scanners | tainted input, injection patterns, vulnerable libraries | CI and scheduled scans |
| Complexity/duplication | SonarQube, PMD | long methods, deep nesting, copied blocks | CI |
| Coverage | JaCoCo | executed lines/branches | test phase |
| Mutation | PIT | tests that fail to detect changed behavior | targeted CI job |
| Architecture | ArchUnit | forbidden package dependencies and cycles | test phase |

Tool documentation describes each layer's role: Error Prone performs Java bug-pattern checks at compile time [Error Prone](https://errorprone.info/), SpotBugs analyzes Java bytecode [SpotBugs](https://spotbugs.github.io/), Spotless enforces formatting [Spotless](https://github.com/diffplug/spotless), JaCoCo measures coverage [JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/), and PIT evaluates test strength through mutation [PIT](https://pitest.org/). ArchUnit lets teams write architecture rules as ordinary tests [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html). Running all layers at maximum strictness creates noise; curate high-value rules and avoid duplicate checks that report the same problem twice.

### SonarQube quality gates and new code

A quality gate is a set of conditions on metrics computed during analysis; each condition applies to new code or overall code, and the gate passes only when all conditions are satisfied [SonarQube quality gates](https://docs.sonarsource.com/sonarqube-server/quality-standards-administration/managing-quality-gates/introduction-to-quality-gates). The built-in Sonar way gate has four conditions:

- no new issues are introduced;
- all new security hotspots are reviewed;
- new-code test coverage is at least 80.0%;
- new-code duplication is at most 3.0%.

For pull requests, **only new-code conditions are applied**, and new code is what changed relative to the target branch. For branch analysis, teams configure a new-code definition: previous version, number of days, specific analysis, or reference branch [SonarQube new code](https://docs.sonarsource.com/sonarqube-server/user-guide/about-new-code). A team using continuous delivery can compare each PR with the target branch; a versioned product can use previous version.

A current nuance matters for latest-only work. SonarQube Server 2026.6 still ships the read-only Sonar way gate (and a separate Sonar way for agentic AI gate), and its documentation still lists "All new Security Hotspots are reviewed" as a Sonar way condition. The same documentation marks the reviewed-hotspot metric as deprecated and states that Security Hotspots are being phased out: rules that previously raised hotspots now raise vulnerabilities (Standard Experience) or security issues (MQR Mode), and existing findings must be converted [SonarQube quality gates](https://docs.sonarsource.com/sonarqube-server/quality-standards-administration/managing-quality-gates/introduction-to-quality-gates). Pin the gate definition to your server version. On instances that no longer emit hotspots, enforce conditions on security issues and ratings instead of leaving a dead metric in the gate. Also note that duplication and security issues are not measured on test code; the gate's test-code impact is limited to maintainability and reliability metrics.

The gate also has a **fudge factor** enabled by default: duplication conditions are ignored until there are at least 20 new lines, and coverage conditions are ignored until there are at least 20 new lines to cover [SonarQube quality gates](https://docs.sonarsource.com/sonarqube-server/quality-standards-administration/managing-quality-gates/introduction-to-quality-gates). The fudge factor is enabled by default globally and project administrators can override it per project; the CI/CD host property is `sonar.qualitygate.ignoreSmallChanges` (and `sonar.qualitygate.timeout` defaults to 300 seconds) [SonarQube fudge factor](https://docs.sonarsource.com/sonarqube-server/project-administration/adjusting-analysis/changing-quality-gate-and-fudge-factor). This avoids failing a two-line documentation change for missing coverage, while new issues and unreviewed hotspots still fail. Remember that Java 27 is the analyzed project's toolchain; the SonarQube Server host and scanner have their own supported JDK requirements.

The lab models this policy in `QualityGatePolicy`:

```java
QualityGatePolicy policy = new QualityGatePolicy();
QualityGatePolicy.QualityReport report =
        new QualityGatePolicy.QualityReport(40, 0, 2, 2, 80.0, 3.0);
QualityGatePolicy.GateResult result = policy.evaluate(report);
// result.passed() == true
```

`QualityReport` rejects inconsistent data such as more reviewed hotspots than new hotspots. `QualityGateTest` asserts the exact 80% and 3% boundaries, failure messages for each condition, the <20-line fudge factor, and a strict constructor variant that disables it.

### Metrics are proxies

Coverage shows which lines executed; it does not prove assertions are strong. A test can execute a method and assert nothing, giving high coverage and no confidence. Mutation testing changes conditionals, returns, and math in the compiled code and checks whether tests fail [PIT](https://pitest.org/); it is slower, so run it on core pricing, security, and policy packages rather than every class.

Duplication density measures copied tokens/lines; SonarQube's metrics page explains the underlying measures used by gates [SonarQube metrics](https://docs.sonarsource.com/sonarqube-server/user-guide/code-metrics/metrics-definition). A little duplication can be cheaper than a bad abstraction; duplicated security checks or pricing rules are usually worth extracting because a fix must apply in several places. Cyclomatic and cognitive complexity estimate how many paths a reader must hold in mind; they flag review risk, not an automatic rewrite order. The lab's `SourceComplexityAnalyzer` illustrates the idea: it counts decision points (`if`, `for`, `while`, `case`, `catch`, `&&`, `||`, `?`) while ignoring comments and string literals. The count is a heuristic, not a compiler-grade metric.

### Suppressions and triage

A suppression hides a finding from the gate. Without governance, suppressions become permanent debt. The lab policy requires every suppression to have a rule id, a concrete justification of at least 12 characters, an owner, and an expiry strictly after the review date (`SuppressionPolicy`). `quality/suppressions.md` is the register; `SuppressionAndSonarConfigTest` rejects expired or empty entries.

For issues and hotspots:

1. **Reproduce and read the data flow.** Do not suppress from the message alone.
2. **Fix the root cause** with a test that fails before and passes after.
3. **If it is a false positive or intentional framework pattern,** suppress narrowly with an expiry and link to evidence.
4. **Security hotspots** need a threat-context decision: is the input attacker-controlled, is the sink dangerous, what mitigation exists? Review is a decision, not a rubber stamp.

### CI integration

The lab's `quality/sonar-project.properties` configures the scanner: project key, sources, test sources, compiled classes, JaCoCo XML report path, and `sonar.qualitygate.wait=true`. The last property makes the CI step wait for the computed gate and fail the build when it fails; `SonarProperties.validateForCi()` enforces it. `quality/sonar-quality-gate.json` records the four thresholds and the small-change rule so the policy is reviewable in version control rather than only clicked in a UI.

Typical Gradle layout:

```kotlin
plugins {
    java
    alias(libs.plugins.spring.boot)
}

java {
    toolchain { languageVersion = JavaLanguageVersion.of(27) }
}

tasks.test { useJUnitPlatform() }
```

In a full pipeline, add JaCoCo to produce `build/reports/jacoco/test/jacocoTestReport.xml`, run Spotless/Error Prone/SpotBugs where they add value, run ArchUnit tests in the test task, then run the Sonar scanner with the gate wait. Keep the same configuration locally and in CI so analysis does not drift.

### Team process and culture

Quality gates work when teams treat findings as review input and debt as owned work. Review new issues in the PR, route security findings to an owner, and budget brownfield debt in small slices. Avoid ranking developers by issue count or coverage; those targets are easy to game and punish honest reporting. Track trends such as new-code pass rate, time-to-fix for security findings, and mutation score on critical packages.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / sonarqube=2026.6)

The working lab is `code/java-engineering-craft/`. Relevant files:

- `src/main/java/atlas/craft/quality/QualityGatePolicy.java` — executable new-code gate model;
- `src/main/java/atlas/craft/quality/SuppressionPolicy.java` — suppression justification/owner/expiry rules;
- `src/main/java/atlas/craft/quality/SourceComplexityAnalyzer.java` — complexity heuristic ignoring comments/literals;
- `src/main/java/atlas/craft/quality/SonarProperties.java` — scanner config loader and CI validation;
- `quality/sonar-project.properties`, `quality/sonar-quality-gate.json`, `quality/quality-policy.md`, `quality/suppressions.md`.

Run the lab:

```bash
cd code/java-engineering-craft
./gradlew --no-daemon clean test build
```

The verified run executes 51 tests with 0 failures. Relevant tests:

- `QualityGateTest` (8 tests) — thresholds, failure conditions, fudge factor, strict mode, invalid reports;
- `SuppressionAndSonarConfigTest` (5 tests) — suppression policy, complexity scanner, scanner properties;
- `CraftArtifactsTest` — gate JSON thresholds, artifact presence, and Markdown link integrity.

The lab does not contact a SonarQube server. It is an offline executable specification of the documented policy plus the scanner configuration a CI job would consume. For a live run, point `sonar.host.url` and credentials at your server or SonarQube Cloud, execute the scanner, and rely on `sonar.qualitygate.wait=true` to fail the pipeline.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current setup | What it gives the team |
|---|---|---|
| New-code gate | SonarQube Server 2026.6 Sonar way / custom gates | 0 new issues, hotspot review, >= 80% coverage, <= 3% duplication [SonarQube quality gates](https://docs.sonarsource.com/sonarqube-server/quality-standards-administration/managing-quality-gates/introduction-to-quality-gates) |
| PR-scoped analysis | Pull request analysis compares with target branch | Only new-code conditions fail the PR [SonarQube new code](https://docs.sonarsource.com/sonarqube-server/user-guide/about-new-code) |
| Small-change fudge factor | Default < 20 new lines | Avoids noisy coverage/duplication failures for tiny changes [SonarQube fudge factor](https://docs.sonarsource.com/sonarqube-server/project-administration/adjusting-analysis/changing-quality-gate-and-fudge-factor) |
| Hotspot transition | Docs note Security Hotspots are being phased out toward vulnerabilities/security issues | Pin gate conditions to your server version and migrate findings |
| Tooling | Error Prone, SpotBugs, Spotless, JaCoCo, PIT, ArchUnit | Layered checks with clear ownership [Error Prone](https://errorprone.info/), [SpotBugs](https://spotbugs.github.io/), [Spotless](https://github.com/diffplug/spotless), [JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/), [PIT](https://pitest.org/), [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html) |
| Pinned build | Java 27, Gradle 9.9.4, Spring Boot 4.2.1 | Reproducible local and CI analysis |

## 5. Alternatives and trade-offs

**SonarQube vs individual linters.** SonarQube centralizes rules, history, PR decoration, quality gates, and dashboards. Individual linters are faster locally and easier to customize. Most teams use both: Spotless/Error Prone/SpotBugs in the build for fast feedback, SonarQube for trend and gate management.

**Coverage gate vs mutation testing.** Coverage is cheap and catches untested paths; mutation testing tests the assertions themselves and costs much more CPU. Gate coverage on new code and run mutation testing on critical packages.

**New-code gate vs whole-codebase gate.** A whole-codebase gate on a legacy project blocks every PR until the entire baseline is clean. A new-code gate stops the bleeding and lets teams pay debt down deliberately; use overall dashboards for trends, not merge blocking.

**Strict zero-warning vs curated thresholds.** Zero warnings feels disciplined but can bury a critical finding in hundreds of style nits. Automate formatting and reserve blocking gates for meaningful issues, security, coverage, and duplication.

**Fix vs suppress.** Fixing is the default. Suppression is acceptable for documented false positives or intentional framework patterns; require a justification, owner, and expiry so debt resurfaces.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Brownfield repository | Gate new code + owned debt backlog | Blocking PRs on old issues |
| Formatting/style | Automated formatter + CI check | Manual style comments in review |
| Bug/security patterns | Error Prone/SpotBugs + Sonar SAST | Relying on compiler warnings alone |
| Critical logic confidence | Mutation testing on core packages | Coverage percentage alone |
| Small PR (< 20 new lines) | Keep issue and security checks; fudge coverage/dup | Accepting new issues “because it is small” |
| Hotspot or finding | Triage context, fix, or time-boxed suppression | Blind suppress or blanket ignore |
| Brownfield cleanup | Small tested refactors with new-code gate protection | Big-bang cleanup PR |

## 7. Production checklist

- [ ] Toolchain (Java 27, Gradle 9.9.4, Boot 4.2.1), rules, profile, and quality gate are versioned in the repository.
- [ ] New-code gate model and `sonar.qualitygate.wait=true` are enforced in CI; PR analysis runs on every pull request.
- [ ] Coverage report path is generated by the build and points at the real JaCoCo XML file.
- [ ] Suppression register requires rule, justification, owner, and future expiry; expired entries fail review.
- [ ] Security findings/hotspots have an owner and time-to-fix target; hotfix path is documented.
- [ ] Formatting is automated; reviewers focus on behavior, edge cases, security, and tests.
- [ ] Mutation testing runs at least on critical packages; complexity/duplication are reviewed as signals.
- [ ] Metrics are reviewed for trends, not used to rank or punish engineers.

## 8. Pitfalls

1. **Gaming coverage or issue counts.** Tests that execute code without assertions raise coverage and prove nothing. Pair coverage with meaningful assertions and mutation testing on core logic.
2. **Uncurated noise.** Enabling every rule and failing on every warning trains the team to ignore the gate. Curate high-value rules and automate formatting.
3. **Blocking on brownfield debt.** A whole-codebase gate stops delivery. Gate new code and track overall debt separately.
4. **Permanent suppressions.** A suppression without an expiry or owner becomes invisible risk. Enforce the register in review and tests.
5. **Reading only PR analysis.** PR gates skip old code; run branch/main analysis with a new-code definition (previous version, days, or reference branch) so the baseline is still visible.
6. **Treating a security hotspot as a style warning.** A hotspot requires threat context and a recorded decision; “not now” is not a triage.
7. **Analysis drift between IDE and CI.** Different rules or tool versions produce different results. Keep configuration in the repo and run the same command in both places.

## 9. Verified example

Path: `code/java-engineering-craft/`.

Verified commands and results (2026-12-26):

- `cd code/java-engineering-craft && ./gradlew --no-daemon clean test build` — 51 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
- `QualityGateTest` proves the Sonar way thresholds, each failure condition, the 20-line fudge factor, strict mode, and invalid-input rejection.
- `SuppressionAndSonarConfigTest` proves suppression ownership/expiry, complexity counting with comments and strings ignored, and scanner CI properties including `sonar.qualitygate.wait=true`.
- `CraftArtifactsTest` parses `quality/sonar-quality-gate.json` with Jackson 3, checks four conditions and thresholds (80 and 3), and confirms the fudge factor flag.
- `quality/quality-policy.md` and `quality/suppressions.md` record the policy and a sample register; `quality/sonar-project.properties` is the scanner config a CI job consumes.

## 10. Self-check

1. Which Sonar way conditions apply to a pull request, and how is new code defined there?
2. Why does a coverage gate need mutation testing or review of assertions to be meaningful?
3. What does the 20-line fudge factor ignore, and what does it still enforce?
4. How should a suppression be recorded so it does not become permanent debt?
5. Why is a new-code gate better than a whole-codebase gate for a brownfield project?

## 11. Sources

- SonarQube Server 2026.6: Understanding quality gates — https://docs.sonarsource.com/sonarqube-server/quality-standards-administration/managing-quality-gates/introduction-to-quality-gates
- SonarQube Server: Quality standards and new code — https://docs.sonarsource.com/sonarqube-server/user-guide/about-new-code
- SonarQube Server: Understanding measures and metrics — https://docs.sonarsource.com/sonarqube-server/user-guide/code-metrics/metrics-definition
- SonarQube Server: Managing a project quality gate — https://docs.sonarsource.com/sonarqube-server/project-administration/adjusting-analysis/changing-quality-gate-and-fudge-factor
- Error Prone — https://errorprone.info/
- SpotBugs — https://spotbugs.github.io/
- Spotless — https://github.com/diffplug/spotless
- JaCoCo — https://www.jacoco.org/jacoco/trunk/doc/
- PIT mutation testing — https://pitest.org/
- ArchUnit User Guide — https://www.archunit.org/userguide/html/000_Index.html
- Internal packet: `sources/excerpts/14-code-quality-and-sonarqube.md`
- Books: *A Philosophy of Software Design* (2e); *Clean Code* (2e); *Refactoring* (2e); *Software Engineering at Google*.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (51 tests), independently verified in `meta/verifications/14-01-code-quality-and-sonarqube.md`.
