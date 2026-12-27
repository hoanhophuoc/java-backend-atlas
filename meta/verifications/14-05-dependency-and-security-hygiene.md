---
chapter: 14.dependency-and-security-hygiene
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Dependency Hygiene and Supply Chain Security

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | OWASP Dependency-Check is SCA detecting disclosed vulns via CPE and reporting CVEs; CLI/Maven/Gradle/Ant/CI; NVD feed updates with slow first download | OWASP Dependency-Check; Gradle plugin docs | yes | Confirmed; chapter notes caching data in CI. |
| 2 | Gradle 9.9.4 securing dependencies: screen vulnerabilities, verify checksums for integrity, verify signatures for provenance; metadata auto-detected at `gradle/verification-metadata.xml` | Gradle 9.9.4 Securing Dependencies | yes | Confirmed; example metadata explicitly marked illustrative. |
| 3 | CycloneDX 1.7 / ECMA-424; SPDX alternative | CycloneDX; SPDX | yes | Confirmed; SPDX 3.x current branding noted by verifier, chapter stays general. |
| 4 | Trivy generates CycloneDX/SPDX for images/fs/VMs; `trivy fs --format cyclonedx`; `--format cyclonedx` disables vuln scanning unless `--scanners vuln`; `trivy sbom`; no CycloneDX XML | Trivy SBOM docs | yes | All commands/behavior confirmed; chapter now notes CycloneDX JSON/protobuf only (no XML). |
| 5 | Syft generates SBOM from images/filesystems in CycloneDX/SPDX/JSON | Anchore Syft | yes | Confirmed. |
| 6 | SLSA v1.2 Build L0-L3: none, provenance, signed provenance hosted platform, hardened platform; Source track reintroduced in 1.2 | SLSA v1.2 Build Track Basics | yes | Confirmed; chapter now mentions Source track. |
| 7 | Renovate creates dependency/lockfile PRs, supports schedules/presets and GitHub/GitLab/Bitbucket/Azure DevOps | Mend Renovate docs | yes | Confirmed; docs headed Mend Renovate CLI. |
| 8 | CISA KEV is authoritative source of exploited-in-wild vulns and input to prioritization | CISA KEV | yes | Confirmed. |
| 9 | FIRST EPSS ML model estimates probability published CVE exploited in wild in next 30 days; 0-1 score/percentile daily; combine with CVSS/KEV | FIRST EPSS | yes | Confirmed. |
| 10 | Lab: 51 tests; DependencyHygieneTest 7 tests; license/repo allowlists; triage SHA rules; CycloneDX 1.7 generator; verification metadata checker; synthetic triage examples | Local run and source inspection | yes (local) | Verifier could not access repository; local build confirms 51 tests / 0 failures; source review confirms rules. |

## Version-specific checks

- [x] Java 27, Gradle 9.9.4, Spring Boot 4.2.1, CycloneDX 1.7, SLSA 1.2.
- [x] No live vulnerability feeds or scanners run; synthetic triage clearly labeled; example verification checksum marked example-only.
- [x] Gradle verification command documented; no dynamic version or unverified artifact promoted.

## Code checks

- [x] `DependencyPolicy` validates pinned versions, allowlisted licenses/repositories, duplicates/conflicts.
- [x] `CveTriagePolicy` implements KEV/emergency/sprint/planned/monitor SLA matrix.
- [x] `SbomGenerator` outputs CycloneDX 1.7 JSON with Maven purls; `DependencyVerificationPolicy` validates metadata structure/checksum-or-PGP.
- [x] `cd code/java-engineering-craft && ./gradlew --no-daemon clean test build` — 51 tests, 0 failures.

## Findings

1. [minor, applied] Added Trivy caveat: CycloneDX output is JSON/protobuf only; CycloneDX XML is not supported.
2. [minor, applied] Added SLSA v1.2 Source track note alongside the Build track.
3. [minor, noted] Trivy doc examples show older CycloneDX spec versions in sample output; the chapter claims 1.7 from CycloneDX itself and does not claim Trivy emits 1.7. Dependency-Check first download is described as ten minutes or more (plugin page says 5–20 minutes); chapter says cache data in CI and does not pin NVD duration beyond the project page wording.

## Verdict

pass — externally checkable claims match official sources; Trivy/SLSA precision notes applied; lab passes 51 tests.
