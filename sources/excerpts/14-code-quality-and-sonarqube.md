---
id: packet.14.code-quality-and-sonarqube
chapter: 14.code-quality-and-sonarqube
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", gradle: "9.9.4", spring-boot: "4.2.1", sonarqube: "2026.6" }
status: complete
---

# Research Packet: Code Quality, Static Analysis, and SonarQube

## Official excerpts (accessed 2026-12-26)

- SonarQube Server 2026.6: Understanding quality gates — https://docs.sonarsource.com/sonarqube-server/quality-standards-administration/managing-quality-gates/introduction-to-quality-gates
  - "A quality gate consists of a set of conditions against which the code is measured during analysis. A condition is defined on either new code or overall code. Depending on the result, the code will pass or fail the quality gate, giving developers indications on whether to fix issues or merge the code."
  - "In case of a pull request analysis, only the quality gate conditions applying to new code are used."
  - "The Sonar way quality gate has four conditions: No new issues are introduced; All new Security Hotspots are reviewed; New code test coverage is greater than or equal to 80.0%; Duplication in the new code is less than or equal to 3.0%."
  - "The conditions on duplication are ignored until the number of new lines is at least 20. The conditions on coverage are ignored until the number of new lines to cover is at least 20." The fudge factor is enabled by default globally and project administrators can override it per project; on CI/CD the property is `sonar.qualitygate.ignoreSmallChanges` and `sonar.qualitygate.timeout` defaults to 300 seconds.
  - Current documentation also states: "Security Hotspots are being phased out. Rules that previously raised hotspots now raise vulnerabilities (in Standard Experience) or security issues (in MQR Mode), and the hotspot findings already in your database must be converted to their new issue type."
  - Metrics available for conditions include issue statistics/ratings, test coverage, cyclomatic and cognitive complexity, duplicated lines/blocks, and code size.
- SonarQube Server: Quality standards and new code — https://docs.sonarsource.com/sonarqube-server/user-guide/about-new-code
  - "In a pull request analysis, new code is defined as the code that has changed in the pull request branch compared to the target branch. Only issues on new code are reported."
  - New code definitions include Previous version, Number of days, Specific analysis, and Reference branch. Reference branch compares against another branch instead of a date window.
  - SonarQube Server separates new-code results from overall-code results; the built-in Sonar way gate applies conditions to new code only.
- SonarQube Server: Understanding measures and metrics — https://docs.sonarsource.com/sonarqube-server/user-guide/code-metrics/metrics-definition
  - Defines coverage lines, duplication density, complexity, and issue metrics used by quality gates; metrics are proxies that must be read with the underlying code.
- SonarQube Server: Managing a project quality gate — https://docs.sonarsource.com/sonarqube-server/project-administration/adjusting-analysis/changing-quality-gate-and-fudge-factor
  - `sonar.qualitygate.ignoreSmallChanges` controls the fudge factor on the CI/CD host; project administrators can override the global setting.
- Tool catalog (official project sites):
  - Error Prone — https://errorprone.info/ — compile-time Java bug-pattern checks integrated with javac.
  - SpotBugs — https://spotbugs.github.io/ — bytecode analysis for Java bug patterns.
  - Spotless — https://github.com/diffplug/spotless — automated code formatting and format checks in Gradle/Maven.
  - JaCoCo — https://www.jacoco.org/jacoco/trunk/doc/ — Java code coverage agent and reports.
  - PIT — https://pitest.org/ — mutation testing for Java that measures whether tests detect changed behavior.
  - ArchUnit — https://www.archunit.org/userguide/html/000_Index.html — tests architecture rules as executable unit tests.
- Gradle 9.9.4: Kotlin DSL, version catalogs, and toolchains — https://docs.gradle.org/9.9.4/userguide/kotlin_dsl.html, https://docs.gradle.org/9.9.4/userguide/version_catalogs.html

## Books (in-scope locators)

- *A Philosophy of Software Design* (2e), ch. 2–3: complexity as dependencies and obscurity; deep modules and information hiding; symptoms of complexity.
- *Clean Code* (2e), ch. 1, 3, 10: functions should do one thing; small functions; meaningful names; error handling; code smells as prompts for refactoring.
- *Refactoring* (2e), ch. 2, ch. 5–6: behavior-preserving transformation, named refactorings (Extract Function, Decompose Conditional, Remove Dead Code), tests as the safety net.
- *Software Engineering at Google*, ch. 9: code review as a code-health practice; small changes and automated checks reduce reviewer load.

## Lab evidence (`code/java-engineering-craft/`, 2026-12-26)

- `quality/sonar-project.properties`, `quality/sonar-quality-gate.json`, `quality/quality-policy.md`, and `quality/suppressions.md`.
- `QualityGateTest` (8 tests): pass at exact thresholds; fail on new issue, unreviewed hotspot, low coverage, high duplication; small-change fudge factor; strict policy variant; invalid report rejection.
- `SuppressionAndSonarConfigTest` (5 tests): suppression expiry/justification/owner, complexity scanner ignoring comments/literals, scanner properties require `sonar.qualitygate.wait=true`.
- `CraftArtifactsTest`: validates gate JSON thresholds and that markdown/JSON artifacts exist and have no broken links.
- `./gradlew --no-daemon clean test build`: 51 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1. SonarQube server itself is not run in the lab; the gate policy is a deterministic executable model of the documented thresholds.

## Coverage gaps / open questions

- No SonarQube Server instance or scanner token is used; the lab does not claim a live server analysis. The chapter maps the local policy model to the official scanner properties and CI gate.
- PIT/Error Prone/SpotBugs/Spotless are covered as tool choices and integration points, not as Gradle plugins in this lab, to keep the build offline and deterministic.
