---
id: packet.12.ci-cd-and-supply-chain
chapter: 12.ci-cd-and-supply-chain
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", gradle: "9.9.4", spring-boot: "4.2.1", slsa: "1.2", cyclonedx: "1.7" }
status: complete
---

# Research Packet: CI/CD and Software Supply Chain Security

## Official excerpts (accessed 2026-12-26)

- GitHub Docs: OpenID Connect — https://docs.github.com/en/actions/concepts/security/openid-connect
  - GitHub Actions can request a short-lived OpenID Connect token using the `id-token: write` permission; a cloud provider or secrets manager can trust the GitHub OIDC provider and exchange the token for short-lived credentials scoped to a role.
  - OIDC removes the need to store long-lived cloud access keys as repository secrets and allows claims such as repository, branch, and environment to constrain access.
- GitHub Docs: Security Hardening for GitHub Actions — https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions
  - Pin third-party actions to a full-length commit SHA rather than a mutable tag; set explicit least-privilege `permissions`; avoid passing untrusted input directly into shell interpolation; require review for workflows that use secrets or deploy.
- GitHub Docs: Artifact Attestations — https://docs.github.com/en/actions/how-tos/secure-your-work/use-artifact-attestations/use-artifact-attestations
  - `actions/attest-build-provenance` generates a signed provenance attestation that binds an artifact digest to the workflow, repository, and commit; `push-to-registry: true` publishes the attestation with the container image, and `gh attestation verify` verifies it.
- SLSA v1.2: Build Track Basics — https://slsa.dev/spec/v1.2/build-track-basics
  - SLSA Build levels are L0 (no guarantees), L1 (provenance exists), L2 (hosted build platform and signed provenance), and L3 (hardened build platform).
  - L3 requires build runs to be isolated from each other and provenance signing secrets to be inaccessible to user-defined build steps.
- Sigstore Documentation — https://docs.sigstore.dev/
  - Sigstore provides keyless signing using an OIDC identity, a short-lived signing certificate, and a transparency log; Cosign signs and verifies container images and artifacts by digest, and verification checks the expected identity and issuer.
- CycloneDX Specification Overview — https://cyclonedx.org/specification/overview/
  - CycloneDX is a Bill of Materials standard; version 1.7 is the current specification and is published as ECMA-424. It describes components, dependencies, and related supply-chain metadata.
- DORA: DORA Metrics — https://dora.dev/guides/dora-metrics-four-keys/
  - DORA measures software delivery performance with five current metrics: change lead time, deployment frequency, failed deployment recovery time, change fail rate, and deployment rework rate.
- Argo CD Documentation — https://argo-cd.readthedocs.io/en/stable/
  - Argo CD is a declarative GitOps continuous delivery controller for Kubernetes: the desired application state lives in Git, and the controller syncs cluster state and reports drift and health.

## Books (in-scope locators)

- *Continuous Delivery*: deployment pipeline stages, build/test gates, artifact promotion, and deployment patterns.
- *Accelerate*: delivery metrics, deployment frequency, lead time, change failure, recovery, and pipeline architecture.
- *Site Reliability Engineering*: release engineering, canarying, rollback, and change management.
- *DevOps Handbook 2e*: flow, feedback, continual learning, and deployment pipeline practices.

## Lab evidence (`code/java-build-delivery/`, 2026-12-26)

- `delivery/pipeline/ci.yml` defines `verify`, `image`, and `deploy` jobs. Actions are pinned to full 40-character commit SHAs; top-level permissions are `contents: read`; image job adds `id-token: write`, `packages: write`, `attestations: write`, `metadata` permission; deploy job runs in `environment: production` and assumes an AWS role with OIDC.
- The workflow runs Gradle tests/build, BuildKit with `sbom: true` and `provenance: mode=max`, Cosign keyless `sign` and `verify`, `actions/attest-build-provenance`, and passes `needs.image.outputs.digest` to the deploy job. It contains no long-lived AWS keys or mutable `latest` tag.
- `delivery/pipeline/supply-chain-policy.md` records stages, OIDC rules, immutable digest promotion, scanning gate, rollback, and DORA metrics.
- `pipeline.PipelineAudit`, `pipeline.DoraMetrics`, `pipeline.SlsaAssessment`, and tests `PipelineSecurityTest` (4), `DoraMetricsTest` (2), `SlsaAssessmentTest` (2) validate workflow policy, SHA pinning, least privilege, DORA math, and SLSA level mapping.
