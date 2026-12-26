---
chapter: 12.ci-cd-and-supply-chain
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: CI/CD and Software Supply Chain Security

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | GitHub OIDC needs `id-token: write` and exchanges a short-lived token for cloud role credentials without stored long-lived keys | GitHub Docs: OpenID Connect | yes | Confirmed |
| 2 | GitHub security hardening recommends pinning actions to full commit SHA and explicit least-privilege permissions | GitHub Docs: Security Hardening | yes | Verifier notes GitHub's secure-use reference also recommends workflow lockfiles where available; SHA pinning remains required for workflows without a lockfile |
| 3 | `actions/attest-build-provenance` creates signed provenance bound to an artifact digest; `push-to-registry: true` and `gh attestation verify` | GitHub Docs: Artifact Attestations | yes | Confirmed; verifier notes v4 wraps `actions/attest`; existing action remains valid and documented |
| 4 | SLSA v1.2 build levels: L0 none, L1 provenance, L2 hosted build platform + signed provenance, L3 hardened build platform with isolated runs and signing secrets inaccessible to user steps | SLSA v1.2: Build Track Basics | yes | Confirmed |
| 5 | Sigstore/Cosign keyless signing uses OIDC identity, short-lived certificate, transparency log, and verification checks certificate identity and OIDC issuer | Sigstore/Cosign documentation | yes | Confirmed |
| 6 | CycloneDX 1.7 is current and published as ECMA-424 | CycloneDX Specification Overview | yes | Confirmed (1.7 released 2025-10-21) |
| 7 | DORA's current five metrics are change lead time, deployment frequency, failed deployment recovery time, change fail rate, and deployment rework rate | DORA metrics guide | yes | Confirmed; chapter uses the five current names |
| 8 | Argo CD reconciles Kubernetes desired state from Git and reports sync, drift, and health | Argo CD documentation | yes | Confirmed |

## Version-specific checks

- [x] Java 27, Gradle 9.9.4, Spring Boot 4.2.1, SLSA 1.2, CycloneDX 1.7 pinned in `sources/registry/versions.yaml`.
- [x] Workflow uses current action SHAs pinned in `delivery/pipeline/ci.yml`; `attest-build-provenance` v4.2.2 is a valid documented wrapper over `actions/attest`.
- [x] SLSA claim is scoped to L2 capabilities; chapter explicitly does not claim L3 isolation.

## Code checks

- [x] `delivery/pipeline/ci.yml` and `supply-chain-policy.md` match the chapter.
- [x] `cd code/java-build-delivery && ./gradlew --no-daemon test build` — 40 tests, 0 failures.
- [x] `PipelineSecurityTest` (4 tests) covers SHA pinning, least privilege, OIDC, SBOM/provenance, digest outputs, job ordering, production environment, and insecure-pattern findings.
- [x] `DoraMetricsTest` (2 tests) covers all five metrics and window filtering; `SlsaAssessmentTest` (2 tests) covers L0-L3 mapping and gaps.

## Findings

1. [minor, noted] GitHub's current secure-use guidance recommends a workflow dependency lockfile where adopted and full-length SHA pinning otherwise. The chapter's SHA-pinning statement is accurate; no blocking correction.
2. [minor, noted] `actions/attest-build-provenance` v4 is a wrapper over `actions/attest`; existing and new pipelines can use the documented action. The lab uses the documented action with current docs. No blocking correction.
3. [minor, noted] The sample deploy step contains a digest-promotion `echo` placeholder and does not deploy to a live cluster; chapter section 9 states this explicitly.
4. [minor, noted] Verifier had web access only and could not read local files; local checks confirm workflow, policy, and tests.

## Verdict

pass — all claim groups match primary GitHub, SLSA, Sigstore, CycloneDX, DORA, and Argo CD sources. Chapter is verified with `verified_at: 2026-12-26`.
