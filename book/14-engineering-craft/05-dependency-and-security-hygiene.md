---
id: 14.dependency-and-security-hygiene
title: Dependency Hygiene and Supply Chain Security
part: 14-engineering-craft
chapter: 5
level: senior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  gradle: "9.9.4"
  spring-boot: "4.2.1"
  cyclonedx: "1.7"
  slsa: "1.2"
sources:
  - id: owasp-dependency-check
    type: official
    locator: "OWASP Dependency-Check"
    url: "https://owasp.org/www-project-dependency-check/"
  - id: dependency-check-gradle
    type: official
    locator: "OWASP Dependency-Check Gradle Plugin"
    url: "https://dependency-check.github.io/DependencyCheck/dependency-check-gradle/index.html"
  - id: gradle-dependency-verification
    type: official
    locator: "Gradle 9.9.4: Securing Dependencies"
    url: "https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html"
  - id: cyclonedx
    type: official
    locator: "CycloneDX Specification Overview"
    url: "https://cyclonedx.org/specification/overview/"
  - id: spdx
    type: official
    locator: "SPDX specification"
    url: "https://spdx.dev/"
  - id: trivy-sbom
    type: official
    locator: "Trivy: SBOM"
    url: "https://trivy.dev/latest/docs/supply-chain/sbom/"
  - id: syft
    type: official
    locator: "Anchore Syft"
    url: "https://github.com/anchore/syft"
  - id: slsa-v1-2-build
    type: official
    locator: "SLSA v1.2: Build Track Basics"
    url: "https://slsa.dev/spec/v1.2/build-track-basics"
  - id: renovate-docs
    type: official
    locator: "Mend Renovate CLI documentation"
    url: "https://docs.renovatebot.com/"
  - id: cisa-kev
    type: official
    locator: "CISA Known Exploited Vulnerabilities Catalog"
    url: "https://www.cisa.gov/known-exploited-vulnerabilities-catalog"
  - id: first-epss
    type: official
    locator: "FIRST: Exploit Prediction Scoring System (EPSS)"
    url: "https://www.first.org/epss/"
  - id: spring-boot-gradle-plugin
    type: official
    locator: "Spring Boot 4.2: Gradle Plugin"
    url: "https://docs.spring.io/spring-boot/4.2/gradle-plugin/index.html"
  - id: packet-14-dependencies
    type: internal
    locator: "sources/excerpts/14-dependency-and-security-hygiene.md"
prerequisites: []
related:
  - 14.refactoring-brownfield-codebases
  - 14.code-quality-and-sonarqube
tags:
  - dependencies
  - security
  - supply-chain
---

# Dependency Hygiene and Supply Chain Security

> **TL;DR.** Inventory the full dependency and container surface with an SBOM, scan continuously, triage with CVSS + EPSS + KEV + reachability, patch on severity SLAs, and automate updates through CI. Pin versions through the Spring Boot 4.2.1 BOM, verify Gradle artifacts with checksums/signatures, allowlist repositories and licenses, and sign/provenance release artifacts with SLSA. The lab `code/java-engineering-craft/` tests dependency policy, CVE triage, CycloneDX 1.7 SBOM generation, and verification metadata rules with 51 tests.

## 1. Why it matters / mental model

Modern backend services are mostly assembled open-source code plus a thin layer of business logic. That is productive, but it means most of your attack surface arrives through dependencies, transitive libraries, build plugins, and base images. A vulnerable library does not care how clean your own code is. Updating dependencies only during quarterly upgrade projects guarantees large, risky jumps and long exposure windows.

Mental model — a continuous loop:

1. **Inventory:** resolve the runtime classpath, plugins, and container packages; emit CycloneDX or SPDX SBOMs.
2. **Scan:** compare components against vulnerability data (OWASP Dependency-Check, Trivy, advisory feeds).
3. **Triage:** combine CVSS severity, EPSS probability, CISA KEV listing, reachability, and fix availability.
4. **Patch/mitigate:** apply fixes within SLAs; automate routine updates with Renovate/Dependabot and CI tests.
5. **Verify:** lock/verify Gradle artifacts, allowlist repositories/licenses, produce signed provenance.
6. **Respond:** emergency playbook for critical/KEV findings, secret rotation, and post-incident review.

Learning outcomes:

- generate an SBOM for a Java 27 / Spring Boot 4.2.1 service and interpret transitive dependencies;
- choose and configure dependency/container scanning tools;
- triage CVEs beyond a single CVSS number and set patch SLAs;
- design safe patch/minor/major upgrade workflows with automated PRs and tests;
- enable Gradle dependency verification and repository/license policies;
- explain supply-chain provenance (SLSA) and emergency CVE response.

Prerequisites: Gradle and Spring Boot basics, Git workflow, and security fundamentals. Lab artifacts are in `code/java-engineering-craft/dependencies/`.

## 2. How it works (deep dive)

### Inventory and SBOM

You cannot patch what you cannot see. A complete inventory includes direct and transitive libraries, Gradle plugins, the JDK runtime, OS packages, and container base image layers. Spring Boot's BOM aligns compatible library versions; `spring-boot-dependencies` and the Spring Boot Gradle plugin are the starting point for a Boot 4.2.1 service [Spring Boot Gradle Plugin](https://docs.spring.io/spring-boot/4.2/gradle-plugin/index.html). BOM management does not replace inventory: you still need to know what resolved and which transitive versions are on the classpath.

CycloneDX is an international bill-of-materials standard (ECMA-424); the current specification is 1.7 [CycloneDX](https://cyclonedx.org/specification/overview/). SPDX is the other major open SBOM standard [SPDX](https://spdx.dev/). The lab's `dependencies/sbom.json` is a trimmed illustrative CycloneDX 1.7 document listing pinned platform components (`spring-boot-starter-webmvc` 4.2.1, `spring-core` 7.1.1, `junit-jupiter` 6.1.3, `assertj-core` 3.27.7) with Maven purls and licenses. `SbomGenerator` builds deterministic JSON and `SbomGenerator.requiredFields` checks `bomFormat`, `specVersion`, `metadata.component`, components, and Maven purls. In a real pipeline, generate the full SBOM from the resolved classpath and container image during the build, store/version it with the release, and scan it.

Tools that produce or consume SBOMs:

- **Trivy** generates CycloneDX or SPDX SBOMs for images, filesystems, and VMs, for example `trivy fs --format cyclonedx --output result.json /app/myproject`; `--format cyclonedx` disables vulnerability scanning by default, so add `--scanners vuln` when you want vulnerabilities included, and Trivy can scan an existing SBOM with `trivy sbom ./sbom.spdx`. Trivy emits CycloneDX JSON/protobuf and does not currently support CycloneDX XML [Trivy SBOM](https://trivy.dev/latest/docs/supply-chain/sbom/).
- **Syft** generates SBOMs from container images and filesystems in CycloneDX, SPDX, and JSON formats [Syft](https://github.com/anchore/syft).
- **Gradle dependency reports** (`dependencies`, `dependencyInsight`) explain why a transitive version won.

### Vulnerability scanning and triage

OWASP Dependency-Check is a Software Composition Analysis (SCA) tool that detects publicly disclosed vulnerabilities in project dependencies by identifying Common Platform Enumeration (CPE) identifiers and linking associated CVEs; it has a Gradle plugin and other CI integrations and updates from NVD feeds [OWASP Dependency-Check](https://owasp.org/www-project-dependency-check/), [Dependency-Check Gradle](https://dependency-check.github.io/DependencyCheck/dependency-check-gradle/index.html). Its first NVD download can take ten minutes or more, so cache the data in CI. Trivy and Syft cover container/OS packages as well as application dependencies.

A finding is not automatically an incident. Triage with four inputs:

1. **CVSS** — technical severity (0–10).
2. **EPSS** — FIRST's data-driven model estimates the probability that a published CVE will be exploited in the wild in the next 30 days; it publishes a 0–1 score plus percentile daily and should be combined with CVSS and KEV, not used alone [FIRST EPSS](https://www.first.org/epss/).
3. **CISA KEV** — the authoritative catalog of vulnerabilities known to be exploited in the wild; CISA says organizations should use KEV as an input to vulnerability-management prioritization [CISA KEV](https://www.cisa.gov/known-exploited-vulnerabilities-catalog).
4. **Reachability and fix availability** — is the vulnerable code path reachable from our application, and is there a fixed version?

The lab's `CveTriagePolicy` encodes explicit rules with a base date:

| Input condition | Action | Due date |
|---|---|---|
| Listed in KEV | `PATCH_EMERGENCY` | +7 days |
| CVSS >= 9 and reachable | `PATCH_EMERGENCY` | +7 days |
| CVSS >= 9, not reachable | `PATCH_SPRINT` | +30 days |
| CVSS >= 7 and reachable | `PATCH_SPRINT` | +30 days |
| CVSS >= 4 and reachable | `PATCH_PLANNED` | +90 days |
| Reachable low | `PATCH_PLANNED` | +180 days |
| Not reachable | `MONITOR` | +180 days |

`dependencies/triage-table.md` contains five synthetic examples (clearly labeled as training inputs, not real disclosures) with actions and due dates evaluated on 2026-12-26. The policy is intentionally conservative on KEV: a known-exploited vulnerability gets emergency treatment even when CVSS looks moderate. Unreachable findings stay monitored because call paths and frameworks change; re-evaluate when a fixed version ships or new evidence appears.

### Patching and upgrade policy

Upgrade cadence should match risk and change size:

- **Patch/security fix:** automated PR, full test suite and build, emergency SLA for critical/KEV findings.
- **Minor upgrade:** grouped weekly PR with changelog review and tests.
- **Major/Spring Boot minor:** planned migration with release/upgrade notes, compatibility tests, and rollback plan.
- **Java toolchain:** planned change validated on Java 27 in CI.

Renovate creates pull requests to update dependencies and lock files, supports schedules and configuration presets, finds package files across repositories and monorepos, and works with GitHub, GitLab, Bitbucket, Azure DevOps, and other platforms [Renovate](https://docs.renovatebot.com/). Automated PRs keep the update stream visible; a human still reviews breaking changes and release notes. Never merge a red build to clear an alert. For Spring Boot upgrades, follow the Boot migration notes and test the application context, configuration binding, and dependencies.

Emergency CVE playbook:

1. **Detect** via CI scan, advisory feed, or KEV notification.
2. **Assess** CVSS, EPSS, KEV, reachability, and fixed version.
3. **Patch/mitigate** within SLA; add a regression test for the affected path.
4. **Verify** build, tests, regenerated SBOM, and container scan.
5. **Notify** stakeholders and record the decision; rotate any leaked secrets immediately.

### Supply-chain integrity

Dependency scanning addresses known vulnerable code; verification addresses whether the artifact you downloaded is the one the author published. Gradle 9.9.4's securing-dependencies guide describes three practices: screen for known vulnerabilities, verify checksums for integrity, and verify signatures for provenance [Gradle Securing Dependencies](https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html). Dependency verification is enabled automatically when `gradle/verification-metadata.xml` exists at the project root. The lab's `DependencyVerificationPolicy` checks metadata for the root element, a components section, at least one component, and SHA-256 checksums or PGP signatures. `dependencies/verification-metadata-example.xml` is explicitly marked as an example with a zero checksum; generate real metadata with the Gradle command rather than copying it:

```bash
./gradlew --write-verification-metadata sha256 help
```

Other controls:

- **Allowlist repositories:** use Maven Central and Gradle Plugin Portal; configure repository content filters so a dependency cannot be fetched from an untrusted or typo-squatted repository.
- **Reject dynamic versions:** no `+`, `latest`, `SNAPSHOT`, or version ranges in production builds; `DependencyPolicy` rejects them and flags conflicting duplicate versions.
- **Dependency confusion and typosquatting:** verify group IDs and artifact names when adding a library; internal package namespaces should not rely on public repositories, and unapproved repositories are blocked.
- **Provenance/SLSA:** SLSA v1.2 defines Build L0 (no guarantees), L1 (provenance showing how it was built), L2 (signed provenance generated by a hosted build platform), and L3 (hardened build platform preventing tampering during the build) [SLSA v1.2](https://slsa.dev/spec/v1.2/build-track-basics). Version 1.2 also reintroduces a Source track alongside the Build track. Use hosted CI with provenance/attestations for release artifacts where your ecosystem supports it.
- **Plugin verification:** build plugins execute during the build; pin versions and verify them like libraries.

### Licenses and compliance

SBOMs also carry licenses. The lab's `DependencyPolicy` allowlists Apache-2.0, MIT, BSD-2-Clause, BSD-3-Clause, and EPL-2.0. GPL, AGPL, commercial, and unknown licenses require legal/architecture approval; preserve NOTICE files and attribution where required. Re-scan on every dependency change because licenses can change between versions.

### Secrets and runtime hygiene

Minimal dependencies reduce attack surface; remove unused libraries. Secret scanning runs on every push and leak detection rotates credentials, not merely deletes them from the latest commit. Runtime hygiene includes rebuilding base images regularly, pinning image digests, scanning images, and updating the JDK runtime. Ownership and MTTR metrics keep findings from rotting in a backlog.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / cyclonedx=1.7 / slsa=1.2)

The lab is `code/java-engineering-craft/`. Relevant files:

- `src/main/java/atlas/craft/dependencies/DependencyPolicy.java` — version, license, repository, and conflict checks;
- `src/main/java/atlas/craft/dependencies/CveTriagePolicy.java` — KEV/CVSS/reachability SLA rules;
- `src/main/java/atlas/craft/dependencies/SbomGenerator.java` — deterministic CycloneDX 1.7 JSON generator and required-field validator;
- `src/main/java/atlas/craft/dependencies/DependencyVerificationPolicy.java` — Gradle verification metadata rules;
- `dependencies/sbom.json`, `dependencies/triage-table.md`, `dependencies/upgrade-policy.md`, `dependencies/license-policy.md`, `dependencies/verification-metadata-example.xml`.

Run:

```bash
cd code/java-engineering-craft
./gradlew --no-daemon clean test build
```

Verified: 51 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1. `DependencyHygieneTest` (7 tests) proves allowed pinned dependencies, dynamic version/SNAPSHOT/range rejection, license/repository/conflict failures, all CVE triage branches, invalid CVE input, CycloneDX 1.7 generation, and Gradle verification metadata validation. `CraftArtifactsTest` parses `dependencies/sbom.json` with Jackson 3 and checks CycloneDX 1.7, purls, licenses, and metadata; it also checks upgrade/license policy content and all Markdown links.

The lab is offline by design: it does not call NVD/OSV, download vulnerability data, or run Trivy/Syft/Dependency-Check. The triage table is synthetic. In a real pipeline, wire the scanners and SBOM generation into CI. For example (commands from the tools' docs, not executed in this lab):

```bash
# Generate an SBOM and scan it with Trivy
trivy fs --format cyclonedx --output build/sbom.cdx.json .
trivy sbom build/sbom.cdx.json

# Generate SBOM with Syft
syft dir:. -o cyclonedx-json=build/syft.cdx.json
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current setup | What it gives the team |
|---|---|---|
| SBOM standard | CycloneDX 1.7 / ECMA-424; SPDX alternative | Machine-readable inventory with purls and licenses [CycloneDX](https://cyclonedx.org/specification/overview/), [SPDX](https://spdx.dev/) |
| SBOM generation | Trivy, Syft | CycloneDX/SPDX from source, filesystem, or image [Trivy](https://trivy.dev/latest/docs/supply-chain/sbom/), [Syft](https://github.com/anchore/syft) |
| Vulnerability scanning | OWASP Dependency-Check Gradle plugin; Trivy/Syft | Known vulnerable dependency detection [OWASP Dependency-Check](https://owasp.org/www-project-dependency-check/) |
| Prioritization | CVSS + EPSS + CISA KEV + reachability | Risk-based fix order, not just severity [FIRST EPSS](https://www.first.org/epss/), [CISA KEV](https://www.cisa.gov/known-exploited-vulnerabilities-catalog) |
| Automated updates | Renovate (or equivalent bot) + CI | Scheduled dependency/lockfile PRs [Renovate](https://docs.renovatebot.com/) |
| Artifact verification | Gradle 9.9.4 `gradle/verification-metadata.xml` | Checksum/signature verification, repository/content controls [Gradle Securing Dependencies](https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html) |
| Provenance | SLSA v1.2 Build L0–L3 | Incremental build-integrity guarantees [SLSA](https://slsa.dev/spec/v1.2/build-track-basics) |
| Platform pin | Spring Boot 4.2.1 BOM, Spring Framework 7.1.1, Java 27, Gradle 9.9.4 | Aligned versions and reproducible builds [Spring Boot Gradle Plugin](https://docs.spring.io/spring-boot/4.2/gradle-plugin/index.html) |

## 5. Alternatives and trade-offs

**Update bots vs manual upgrades.** Renovate/Dependabot keep cadence and visibility but need CI and grouping to avoid noise. Manual upgrades give control but drift and accumulate risky jumps. Use bots with a human review gate.

**Strict fail-on-any-CVE vs risk-based triage.** Fail-on-any is simple but noisy and ignores reachability/EPSS; risk-based triage uses KEV, severity, reachability, and exploit likelihood but requires expertise and recorded evidence. A common hybrid fails CI on critical/KEV reachable findings and tracks lower-risk items with SLAs.

**Lockfiles/verification vs flexibility.** Verification and pinned versions give reproducibility and integrity; dynamic versions ease updates but risk supply-chain attacks and unreproducible builds. Pin production builds and let the bot open explicit update PRs.

**BOM management vs explicit pins.** A BOM (Spring Boot 4.2.1) aligns compatible versions and reduces conflicts; explicit pins give control but can create classpath mismatches. Prefer the BOM and override only with a documented reason and test.

**Build vs buy/remove.** Fewer dependencies reduce attack surface, but custom code must be maintained and secured. Remove unused libraries; write a small internal implementation only when the dependency cost outweighs the benefit.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| New dependency | Approved license, maintained, pinned/verified, allowlisted repo | Unvetted/typosquatted package |
| Critical/KEV CVE in prod | Emergency patch/mitigation within 7 days + verify + notify | Waiting for quarterly upgrade |
| Routine updates | Automated grouped PRs + CI tests | Manual drift/no cadence |
| Container/base image | Minimal pinned image, rebuilt and scanned regularly | Stale JDK/base images |
| CVE finding | Reachability + CVSS + EPSS + KEV triage | Blind suppression or blind panic |
| Build reproducibility | BOM + pinned versions + `verification-metadata.xml` | Dynamic versions/untrusted repos |
| License unknown | Legal/architecture review before merge | Assuming “open source means permissive” |

## 7. Production checklist

- [ ] SBOM (CycloneDX/SPDX) generated during build for runtime classpath and container, stored with release.
- [ ] Dependency, container, and secret scanning run in CI with an owner and severity SLAs.
- [ ] KEV/EPSS/CVSS/reachability triage recorded; emergency CVE playbook tested.
- [ ] Automated update PRs (Renovate/Dependabot) are grouped and gated by tests.
- [ ] Versions pinned through the Spring Boot 4.2.1 BOM; no dynamic versions/SNAPSHOTs.
- [ ] `gradle/verification-metadata.xml` generated with real checksums/signatures and reviewed on change.
- [ ] Repositories allowlisted; plugin versions verified; dependency confusion/typosquatting considered.
- [ ] License allowlist/approval and NOTICE obligations handled.
- [ ] Release artifacts have provenance/attestation (SLSA target stated) and base images rebuilt regularly.
- [ ] Unused dependencies removed; secrets rotated when leaked.

## 8. Pitfalls

1. **Scanning only direct dependencies.** Transitive libraries and container OS packages contain most vulnerabilities. Scan the resolved classpath, image, and SBOM.
2. **Ignoring or suppressing findings without review.** Risk accumulates silently. Record triage evidence with expiry and owner.
3. **Blind major upgrades without tests.** Breakage lands in production. Upgrade incrementally with CI and rollback.
4. **Unpinned/unverified dependencies and repositories.** Supply-chain attacks and non-reproducible builds. Pin, verify, allowlist.
5. **Stale base/JDK images.** Runtime packages age quickly. Rebuild and scan frequently.
6. **Confusing CVSS with risk.** A high CVSS in unreachable code is not the same as a medium KEV-listed vulnerability on the request path. Combine signals.
7. **Copying placeholder verification metadata.** A zero/example checksum gives false assurance. Generate real metadata and review diffs.

## 9. Verified example

Path: `code/java-engineering-craft/`.

Verified commands and results (2026-12-26):

- `cd code/java-engineering-craft && ./gradlew --no-daemon clean test build` — 51 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
- `DependencyHygieneTest` (7 tests) covers pinned/allowlisted dependency acceptance; SNAPSHOT/range/dynamic version rejection; disallowed license, repository, and conflicting version failures; KEV/critical/reachable and lower-severity/unreachable triage with due dates; invalid CVE input; CycloneDX 1.7 generation; Gradle verification metadata validation.
- `CraftArtifactsTest` parses `dependencies/sbom.json` with Jackson 3 and checks CycloneDX 1.7, application metadata, Maven purls, and licenses; it also checks `dependencies/upgrade-policy.md` and `dependencies/license-policy.md`.
- `dependencies/verification-metadata-example.xml` is labeled example-only; tests validate the policy checker, not a live Gradle verification run.

## 10. Self-check

1. How do you inventory transitive dependencies and container contents, and why is an SBOM not just a build report?
2. How should CVSS, EPSS, KEV, and reachability change the order in which you fix findings?
3. What makes a safe dependency-upgrade process, and what does the emergency CVE playbook require within 7 days?
4. What do Gradle checksum/signature verification and SLSA provenance each protect against?
5. Why is an example checksum in `verification-metadata.xml` dangerous, and how do you generate real metadata?

## 11. Sources

- OWASP Dependency-Check — https://owasp.org/www-project-dependency-check/
- OWASP Dependency-Check Gradle Plugin — https://dependency-check.github.io/DependencyCheck/dependency-check-gradle/index.html
- Gradle 9.9.4: Securing Dependencies — https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html
- CycloneDX Specification Overview — https://cyclonedx.org/specification/overview/
- SPDX specification — https://spdx.dev/
- Trivy: SBOM — https://trivy.dev/latest/docs/supply-chain/sbom/
- Anchore Syft — https://github.com/anchore/syft
- SLSA v1.2: Build Track Basics — https://slsa.dev/spec/v1.2/build-track-basics
- Mend Renovate CLI documentation — https://docs.renovatebot.com/
- CISA Known Exploited Vulnerabilities Catalog — https://www.cisa.gov/known-exploited-vulnerabilities-catalog
- FIRST EPSS — https://www.first.org/epss/
- Spring Boot 4.2: Gradle Plugin — https://docs.spring.io/spring-boot/4.2/gradle-plugin/index.html
- Internal packet: `sources/excerpts/14-dependency-and-security-hygiene.md`
- Books: *Building Secure and Reliable Systems*; *Software Supply Chain Security*; *Software Engineering at Google*; *Accelerate*.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (51 tests), independently verified in `meta/verifications/14-05-dependency-and-security-hygiene.md`.
