---
id: 12.ci-cd-and-supply-chain
title: CI/CD and Software Supply Chain Security
part: 12-build-delivery
chapter: 4
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  gradle: 9.9.4
sources: []
prerequisites: []
related: []
tags:
- ci-cd
- security
---

# CI/CD and Software Supply Chain Security

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** CI/CD is the path from commit to production; weak pipelines mean slow feedback, unreproducible releases, and supply-chain risk.
- **Mental model:** pipeline stages (verify/test/scan/build/sign/attest/deploy/verify) → immutable artifacts by digest → environment promotion/approval → automated rollback/observability.
- **Learning outcomes:** design CI/CD stages/gates; implement build/test/cache; secure pipelines (secrets/OIDC); sign/SBOM artifacts; deploy progressively with rollback.
- **Prerequisites / artifact:** Gradle/Docker/K8s chapters, testing; lab with a pipeline definition (GitHub Actions or equivalent), artifact provenance/signing, and deployment verification.

## 2. How it works (deep dive)

- Pipeline design: fast PR checks vs main/nightly/deploy; stage ordering/fail-fast; parallelism/test splitting; reproducible builds/caches; artifact promotion by digest.
- Gates: formatting/static analysis, unit/slice/integration/contract tests, SAST/dependency/container scans, license/SBOM checks, migration checks, security approvals; policy-as-code.
- CI security: least-privilege tokens, OIDC federation (no long-lived cloud keys), environments/approvals, secret management, protected branches, pinned actions/tools, dependency/plugin verification.
- Supply chain: SLSA levels/provenance, Sigstore/cosign signing, SBOM (CycloneDX/SPDX), reproducibility, artifact registries/immutable tags, attestations; verify signatures before deploy.
- CD/deployment: environment promotion, blue-green/canary/rolling, feature flags, DB migrations expand-contract, smoke/health verification, rollback strategy, manual approval/change management.
- IaC/GitOps: infrastructure/config in git, drift detection, Argo CD/Flux or equivalent concepts, environment overlays/secrets.
- Observability of deploys: deployment events/annotations, DORA metrics (lead time/deploy frequency/change failure/MTTR), pipeline metrics/alerts.
- Testing the pipeline: dry runs, ephemeral preview envs, replay/rollback drills, pipeline as code review.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Gradle/Java 27, GitHub Actions (or equivalent) pinned versions, OIDC to cloud/registry, Docker buildx, cosign/Syft/Grype or equivalents, Kubernetes/Helm (verified versions).
- **Guided labs:** pipeline with test/scan/build/sign/SBOM; OIDC auth/no stored keys; digest promotion; deployment smoke/rollback; DORA metrics dashboard or artifact.
- **Best practices:** immutable signed artifacts; OIDC short-lived creds; least privilege; fast PR feedback; expand-contract migrations; progressive delivery + rollback; audit pipeline changes.
- **Code module (planned):** `code/java-ci-cd/` — not written (workflow/config artifacts).

## 4. Latest capabilities in the pinned version (current APIs only)

- Current CI/CD, SBOM, signing, and supply-chain security with Gradle 9.9.4 and Spring Boot 4.2.1.
- Test, build, and release pipelines with reproducibility and provenance.

## 5. Alternatives and trade-offs

- **GitHub Actions vs GitLab CI/Jenkins:** GitHub/GitLab are integrated/SaaS; Jenkins is self-hosted/flexible but maintenance-heavy; choose by platform/security needs.
- **Push CD vs GitOps pull:** push is simple; GitOps gives audit/reconciliation/drift control but needs controller/ops.
- **Blue-green vs canary vs rolling:** blue-green switches all at once/easy rollback; canary limits blast radius; rolling is simple but mixed-version exposure.
- **Managed signing/provenance vs custom scripts:** managed/hosted attestations simpler; custom scripts flexible but risk gaps.
- **When to add gates:** critical/production artifacts; very fast inner loops may defer heavy scans but never skip release gates.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| PR feedback | Fast unit/slice checks/cache | Full E2E/scan blocking every tiny commit |
| Cloud/registry auth | OIDC short-lived credentials | Long-lived access keys in CI secrets |
| Production artifact | Signed immutable digest + SBOM/provenance | Mutable `latest` tag deploy |
| Risky deployment | Canary/blue-green + smoke + rollback | Big-bang unverified deploy |
| DB migration | Expand-contract + backward-compatible steps | Destructive migration in same deploy |

## 7. Production checklist

- [ ] Pipeline stages/gates/owners documented; branch protection enforced.
- [ ] Secrets/OIDC least privilege; actions/tools pinned.
- [ ] Artifacts signed, SBOM/provenance generated, verified before deploy.
- [ ] Progressive delivery/smoke/rollback rehearsed; deployment events observable.
- [ ] Migrations expand-contract; DORA metrics/flaky pipeline monitored.

## 8. Pitfalls

1. **Long-lived cloud keys in CI** — leak/blast radius; use OIDC/workload identity.
2. **Mutable tags (`latest`)** — non-reproducible/different deploy; deploy by digest.
3. **Unsigned/unverified artifacts** — supply-chain tampering; sign/verify/SBOM.
4. **Heavy gates on every PR** — slow feedback; tier pipeline stages.
5. **No rollback/smoke test** — deploy breaks silently/rollback hard; automate verification and known-good rollback.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** workflow config with test/build/scan/sign/SBOM/digest promotion; OIDC example; smoke/rollback step; DORA metrics artifact; verification with checksum/signature inspection.
- **Evidence required at verification:** pipeline config artifacts, signature/SBOM inspection output, and official provider/supply-chain docs.

## 10. Self-check

1. Which stages belong in PR vs main vs deploy pipelines?
2. How does OIDC replace long-lived cloud credentials in CI?
3. What are SBOM, provenance, and signing used for?
4. How do canary and blue-green deployments differ in rollback risk?

## 11. Sources

- **Target official sources:** GitHub Actions/other CI docs, SLSA/Sigstore/cosign/SBOM specs/docs, Kubernetes/Helm/Argo CD docs, Spring Boot 4.2.1 deployment docs, DORA research.
- **Volume books:** Continuous Delivery; Accelerate; Site Reliability Engineering; Building Secure and Reliable Systems.
- **Packet plan:** create `sources/excerpts/12-ci-cd-and-supply-chain.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
