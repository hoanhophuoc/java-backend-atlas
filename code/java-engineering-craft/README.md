# Java Engineering Craft Lab

Owner: platform-engineering

Pinned lab for Volume 14: Java 27, Gradle 9.9.4, Spring Boot 4.2.1. The code is a set of
small policy and refactoring components used by the five chapters.

## Run

```bash
./gradlew --no-daemon test build
```

## Test

```bash
./gradlew --no-daemon test
```

The test suite checks the quality gate thresholds, suppression policy, commit and PR rules,
ADRs, runbooks, links, pricing characterization, strangler routing, dependency policy,
CVE triage, SBOM generation, and Gradle verification metadata rules.

## Architecture

- `quality/` holds SonarQube scanner properties, the new-code quality gate policy, and the suppression register.
- `review/` holds the PR template, review checklist, Git workflow policy, and commit examples.
- `docs/` holds the ADR, runbook, RFC/postmortem templates, and writing checklist.
- `refactor/` holds the characterization golden master, legacy calculator, refactored pricing service, and strangler router.
- `dependencies/` holds the SBOM, triage table, upgrade policy, license policy, and verification metadata example.

## Decisions

- [ADR-0001: Pricing seams and new-code quality gate](docs/adr/0001-pricing-seams-and-quality-gate.md)
- [Quality gate policy](quality/quality-policy.md)
- [Git workflow policy](review/git-workflow-policy.md)
- [Dependency upgrade policy](dependencies/upgrade-policy.md)
