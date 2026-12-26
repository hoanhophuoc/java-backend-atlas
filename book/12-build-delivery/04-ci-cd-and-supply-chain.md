---
id: 12.ci-cd-and-supply-chain
title: CI/CD and Software Supply Chain Security
part: 12-build-delivery
chapter: 4
level: senior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  gradle: "9.9.4"
  spring-boot: "4.2.1"
  slsa: "1.2"
  cyclonedx: "1.7"
sources:
  - id: github-oidc
    type: official
    locator: "GitHub Docs: OpenID Connect"
    url: "https://docs.github.com/en/actions/concepts/security/openid-connect"
  - id: github-security-hardening
    type: official
    locator: "GitHub Docs: Security Hardening for GitHub Actions"
    url: "https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions"
  - id: github-artifact-attestations
    type: official
    locator: "GitHub Docs: Artifact Attestations"
    url: "https://docs.github.com/en/actions/how-tos/secure-your-work/use-artifact-attestations/use-artifact-attestations"
  - id: slsa-v1-2-build
    type: official
    locator: "SLSA v1.2: Build Track Basics"
    url: "https://slsa.dev/spec/v1.2/build-track-basics"
  - id: sigstore
    type: official
    locator: "Sigstore Documentation"
    url: "https://docs.sigstore.dev/"
  - id: cyclonedx
    type: official
    locator: "CycloneDX Specification Overview"
    url: "https://cyclonedx.org/specification/overview/"
  - id: dora-metrics
    type: official
    locator: "DORA: DORA Metrics"
    url: "https://dora.dev/guides/dora-metrics-four-keys/"
  - id: argocd
    type: official
    locator: "Argo CD Documentation"
    url: "https://argo-cd.readthedocs.io/en/stable/"
  - id: docker-buildkit
    type: official
    locator: "Docker Docs: BuildKit"
    url: "https://docs.docker.com/build/buildkit/"
  - id: oci-image-spec
    type: official
    locator: "OCI Image Format Specification"
    url: "https://github.com/opencontainers/image-spec/blob/main/spec.md"
  - id: packet-12-ci-cd-and-supply-chain
    type: internal
    locator: "sources/excerpts/12-ci-cd-and-supply-chain.md"
prerequisites:
  - 12.gradle-kotlin-dsl
  - 12.docker-for-java
related:
  - 12.kubernetes-for-backend
  - 12.cloud-strategy-aws
tags:
  - ci-cd
  - supply-chain
  - slsa
  - sigstore
  - sbom
  - dora
---

# CI/CD and Software Supply Chain Security

> **TL;DR.** A delivery pipeline turns a commit into a verified, immutable artifact and only then into a deployment. Pin every action to a full commit SHA, run with least-privilege permissions, authenticate to cloud and registry with GitHub OIDC instead of stored keys, generate an SBOM and provenance, sign and verify the image by digest with Cosign keyless signing, and promote the exact digest through a protected production environment [GitHub Docs: Security Hardening](https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions), [GitHub Docs: OpenID Connect](https://docs.github.com/en/actions/concepts/security/openid-connect), [Sigstore Documentation](https://docs.sigstore.dev/). Measure the pipeline with DORA's five current delivery metrics: change lead time, deployment frequency, failed deployment recovery time, change fail rate, and deployment rework rate [DORA: DORA Metrics](https://dora.dev/guides/dora-metrics-four-keys/).

## 1. Why it matters / mental model

CI/CD is a trust boundary. A pull request runs untrusted code; a release job has credentials and can publish artifacts or change production. A weak pipeline gives an attacker a direct path from a dependency or pull request to production, or makes a release impossible to reproduce and audit. Supply-chain security makes explicit what was built, from which commit, by which workflow, and whether the artifact is the exact one that was tested.

The mental model is a chain of custody:

1. **Source:** reviewed commit on a protected branch.
2. **Verify:** build and test in an isolated job with pinned tools and read-only repository permission.
3. **Package:** build one image from a deterministic jar build, with SBOM and provenance.
4. **Sign and attest:** sign the image digest with an OIDC-backed identity and attach provenance; verify before trusting.
5. **Promote:** deploy the signed digest to an environment with approval and OIDC cloud credentials.
6. **Observe and learn:** record deployment events, measure DORA metrics, and roll back to a previous signed digest when health checks fail.

Learning outcomes:

- design fast pull-request checks and gated release jobs;
- apply GitHub Actions hardening: SHA pinning, least privilege, OIDC, and protected environments;
- explain SBOM, provenance, keyless signing, and SLSA build levels;
- promote immutable digests instead of mutable tags;
- use deployment strategies, expand-contract migrations, and rollback;
- compute and interpret the five DORA delivery metrics.

## 2. How it works (deep dive)

### Pipeline stages and feedback speed

Separate **verification** from **release**. Pull-request verification should run the fast, deterministic checks: compile, unit tests, static analysis, dependency verification, and a boot jar build. Release work runs after merge: build the image, generate SBOM and provenance, sign, verify, and promote. This keeps pull-request feedback fast while every artifact still passes the same verification job before release [Continuous Delivery].

A pipeline is fail-fast but not fail-blind. If one stage fails, downstream stages do not run. If a non-blocking report fails, publish it visibly without pretending the release passed. Cache Gradle dependencies and container layers so a typical pull request does not download the world.

### GitHub OIDC: short-lived cloud credentials

GitHub Actions can request a short-lived OpenID Connect token when a workflow has `id-token: write`. A cloud provider trusts the GitHub OIDC provider and exchanges the token for credentials scoped to a role; claims such as repository, branch, and environment constrain access [GitHub Docs: OpenID Connect](https://docs.github.com/en/actions/concepts/security/openid-connect). The workflow never stores a long-lived AWS access key.

The lab workflow uses this pattern in the deploy job:

```yaml
deploy:
  needs: image
  runs-on: ubuntu-24.04
  environment: production
  permissions:
    contents: read
    id-token: write
  steps:
    - uses: aws-actions/configure-aws-credentials@789683517d297d8e6dae7a179e3ab5483a61a739 # v6.3.3
      with:
        role-to-assume: arn:aws:iam::111122223333:role/github-deploy
        aws-region: eu-west-1
```

The trust policy on the role must restrict the `sub` claim to the intended repository, branch, and environment. Without a subject condition, any repository or workflow that can request an OIDC token may be able to assume the role. The environment adds an approval gate and scopes secrets and OIDC subject claims.

### Hardening GitHub Actions workflows

GitHub recommends pinning third-party actions to a full-length commit SHA, setting explicit least-privilege `permissions`, avoiding untrusted input in shell interpolation, and reviewing workflows that use secrets or deploy [GitHub Docs: Security Hardening](https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions).

The lab workflow follows these rules:

- top-level `permissions: contents: read`;
- the image job adds only `packages: write`, `id-token: write`, `attestations: write`, and `artifact-metadata: write`;
- every action is pinned to a 40-character commit SHA, for example `actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1` and `docker/build-push-action@c3c9e263c25d99ce0380d002d59b67737d91b0dc # v7.4.0`;
- `role-to-assume` replaces stored cloud keys; the workflow contains no `AWS_SECRET_ACCESS_KEY` or `AWS_ACCESS_KEY_ID`;
- `environment: production` gates deployment and provides a deployment record;
- the deploy job uses `needs: image` and receives the image digest as a job output.

Pinning to a commit SHA prevents a tag move from changing the code that runs with your token. Pinning is not enough by itself: audit new SHAs, review action inputs, avoid `pull_request_target` with untrusted code, and treat workflow changes as security-sensitive changes.

### SBOM, provenance, and keyless signing

A **Software Bill of Materials (SBOM)** lists the components and dependencies in an artifact. CycloneDX 1.7 is the current specification and is published as ECMA-424; it describes components, dependencies, and supply-chain metadata [CycloneDX Specification Overview](https://cyclonedx.org/specification/overview/). BuildKit can generate an SBOM attestation when the build action sets `sbom: true` [Docker Docs: BuildKit](https://docs.docker.com/build/buildkit/).

**Provenance** records how an artifact was built: source repository, commit, workflow, builder identity, and inputs. GitHub artifact attestations use `actions/attest-build-provenance` to generate a signed provenance attestation bound to an artifact digest; `push-to-registry: true` publishes it alongside the container image, and `gh attestation verify` verifies it [GitHub Docs: Artifact Attestations](https://docs.github.com/en/actions/how-tos/secure-your-work/use-artifact-attestations/use-artifact-attestations). The lab image job builds with `provenance: mode=max` and runs the attestation action with the digest output.

**Sigstore** provides keyless signing: an OIDC identity obtains a short-lived signing certificate, the signature and certificate are recorded in a transparency log, and verification checks the expected identity and issuer [Sigstore Documentation](https://docs.sigstore.dev/). Cosign signs a container image by digest:

```yaml
- uses: sigstore/cosign-installer@881c63bd87e38389154debd8331404ce7ca8a3ab # v4.1.4
- name: Sign image by digest
  run: |
    cosign sign --yes ghcr.io/${{ github.repository }}@${{ steps.build.outputs.digest }}
    cosign verify ghcr.io/${{ github.repository }}@${{ steps.build.outputs.digest }} \
      --certificate-identity-regexp "https://github.com/${{ github.repository }}/.*" \
      --certificate-oidc-issuer https://token.actions.githubusercontent.com
```

Keyless signing avoids a long-lived private key in CI. Verification must check the identity and issuer; a valid signature from an unexpected workflow or repository is not a trust decision. Pin the image by digest and preserve the signature and attestation in the registry.

### SLSA build levels

SLSA v1.2 defines build levels L0 through L3 [SLSA v1.2: Build Track Basics](https://slsa.dev/spec/v1.2/build-track-basics):

| Level | Requirement | What it proves |
|---|---|---|
| L0 | No guarantees | Nothing about how the artifact was built |
| L1 | Provenance exists | The build records how the artifact was produced |
| L2 | Hosted build platform and signed provenance | The provenance comes from a hosted service and is tamper-evident |
| L3 | Hardened build platform | Build runs are isolated from each other and provenance signing secrets are inaccessible to user-defined build steps |

The lab's `SlsaAssessment` maps booleans for provenance, hosted platform, signed provenance, hardened isolation, and isolated signing secrets to a level and reports gaps. The sample workflow generates signed provenance on a hosted runner (L2 capabilities), but it shares a job with user-defined build steps and signs after the build; it does not claim L3. Reaching L3 requires a platform and workflow design where build steps cannot access signing material and build runs are strongly isolated.

### DORA metrics and delivery performance

DORA's current model uses five metrics [DORA: DORA Metrics](https://dora.dev/guides/dora-metrics-four-keys/):

- **Change lead time:** time from commit to production deployment.
- **Deployment frequency:** deployments per day in the measurement window.
- **Failed deployment recovery time:** time from a failed deployment to recovery.
- **Change fail rate:** share of deployments that fail or require remediation.
- **Deployment rework rate:** share of deployments that are unplanned rework rather than planned change.

The lab's `DoraMetrics` computes all five from deployment records. For four deployments over ten days with lead times of 2, 4, 6, and 4 hours, one failed deployment recovered after 18 hours, and one unplanned rework deployment, the summary is: 4.0 hours change lead time, 0.4 deployments per day, 18.0 hours failed deployment recovery time, 0.25 change fail rate, and 0.25 deployment rework rate (`DoraMetricsTest`).

Metrics shape decisions. Speeding up lead time by skipping tests raises change fail rate. Increasing deployment frequency without health checks and rollback raises recovery time. Track the set together, with a real deployment event source, not as a vanity dashboard.

### Deployment strategies, migrations, and rollback

Deployment risk is controlled in stages:

- **Rolling:** replace instances gradually; requires readiness and enough replicas.
- **Canary:** send a small share of traffic to the new version, compare error rate and latency, then ramp or roll back.
- **Blue-green:** run two environments and switch traffic; rollback is a switch back, but both environments and the database compatibility need care.
- **Feature flags:** separate deployment from release; a bad feature can be disabled without redeploying.

Database migrations use **expand-contract**: first add the new column or table and deploy code that writes both or reads compatibly; then backfill and verify; then switch reads and stop writes to the old shape; finally drop the old shape after the rollback window. A destructive migration in the same deploy as application code makes rollback unsafe.

Rollback uses the previous signed image digest. The production job must have the previous digest recorded, and the rollback procedure must be rehearsed in a non-production environment.

### GitOps with Argo CD

Push deployment is simple: CI calls `kubectl set image` or a cloud API. GitOps pull deployment stores the desired Kubernetes state in Git and runs a controller that continuously reconciles the cluster to Git [Argo CD Documentation](https://argo-cd.readthedocs.io/en/stable/). Argo CD reports sync status, drift, and health. The trade-off is operational: a GitOps controller must be installed, secured, and monitored, and secrets need a separate delivery mechanism.

A strong pattern combines both: CI builds, tests, signs, and attests the image, then updates an environment repository with the new digest; Argo CD reconciles that repository to the cluster. Production approval can be a pull-request review plus a protected environment. The lab demonstrates the digest promotion contract in the workflow but does not deploy a live cluster.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

The lab pipeline is `code/java-build-delivery/delivery/pipeline/ci.yml`:

- `verify` runs `./gradlew --no-daemon test build` and a dependency insight check on Java 27 / Spring Boot 4.2.1.
- `image` builds `bootJar`, builds the image with BuildKit `sbom: true` and `provenance: mode=max`, signs the digest with Cosign keyless signing, verifies identity and issuer, and generates a build-provenance attestation.
- `deploy` runs on `main` in `environment: production`, assumes an AWS role through OIDC, and constructs the digest-pinned promotion command from `needs.image.outputs.digest`.
- `delivery/pipeline/supply-chain-policy.md` documents stages, least privilege, scanning gate, rollback, and DORA metrics.

The sample workflow validates the mechanics and policy; it contains an `echo` placeholder for the `kubectl set image` promotion, so it does not change a live cluster. In a real environment, replace the echo with a `kubectl` command or GitOps repository update and restrict the role to the target namespace.

Modern pipeline rules:

- every action pinned to a full commit SHA;
- no long-lived cloud keys; OIDC only;
- permissions widened per job, never globally;
- one image built once, promoted by digest to every environment;
- SBOM, provenance, signature, and scan result attached to the release;
- registry or admission scanning policy enforced before production;
- production approvals and deployment records tied to the environment;
- rollback and migration plan in the pull request for risky changes.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / feature | What it provides |
|---|---|---|
| GitHub OIDC | `id-token: write`, `role-to-assume` | Short-lived cloud credentials without stored keys [GitHub Docs: OpenID Connect](https://docs.github.com/en/actions/concepts/security/openid-connect) |
| Action SHA pinning | `uses: owner/action@<40-char-sha>` | Immutable action code for the workflow [GitHub Docs: Security Hardening](https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions) |
| Build provenance attestation | `actions/attest-build-provenance` with `push-to-registry` | Signed provenance bound to the artifact digest [GitHub Docs: Artifact Attestations](https://docs.github.com/en/actions/how-tos/secure-your-work/use-artifact-attestations/use-artifact-attestations) |
| SLSA v1.2 | Build track L0-L3 | Common vocabulary for build provenance and hardening [SLSA v1.2](https://slsa.dev/spec/v1.2/build-track-basics) |
| Sigstore/Cosign keyless | `cosign sign`, `cosign verify` with certificate identity and OIDC issuer | OIDC-based signing with transparency log and identity verification [Sigstore Documentation](https://docs.sigstore.dev/) |
| CycloneDX 1.7 | CycloneDX SBOM, ECMA-424 | Standard component and dependency inventory [CycloneDX Specification Overview](https://cyclonedx.org/specification/overview/) |
| BuildKit attestations | `sbom: true`, `provenance: mode=max` | SBOM and provenance generated by the image build [Docker Docs: BuildKit](https://docs.docker.com/build/buildkit/) |
| DORA five metrics | Change lead time, deployment frequency, failed deployment recovery time, change fail rate, deployment rework rate | Delivery performance measurement [DORA: DORA Metrics](https://dora.dev/guides/dora-metrics-four-keys/) |
| GitOps delivery | Argo CD desired-state Git sync, drift and health reporting | Continuous reconciliation and audit trail [Argo CD Documentation](https://argo-cd.readthedocs.io/en/stable/) |

## 5. Alternatives and trade-offs

| Choice | Strengths | Costs / trade-offs |
|---|---|---|
| GitHub Actions vs GitLab CI vs Jenkins | Integrated SaaS, marketplace, OIDC support; Jenkins is self-hosted and flexible | SaaS depends on provider trust and availability; Jenkins needs patching, plugins, and credential operations |
| OIDC vs stored cloud keys | Short-lived credentials, no long-lived secret to leak | Role trust policy and claim scoping must be correct |
| Push deploy vs GitOps pull | Push is direct and simple; GitOps gives audit, reconciliation, drift detection | GitOps adds a controller, repository, and secret delivery design [Argo CD Documentation](https://argo-cd.readthedocs.io/en/stable/) |
| Single job sign + verify vs hardened L3 platform | Simpler workflow for small teams | Signing material in the same job as user steps does not meet SLSA L3 isolation [SLSA v1.2](https://slsa.dev/spec/v1.2/build-track-basics) |
| Rolling vs canary vs blue-green | Rolling is simple; canary limits blast radius; blue-green switches quickly | Canary needs traffic splitting and metrics; blue-green doubles infrastructure and needs DB compatibility |
| Keyless signing vs managed key | No long-lived key; identity-based verification | Requires OIDC identity, transparency log, and correct identity/issuer verification [Sigstore Documentation](https://docs.sigstore.dev/) |
| Build scanner vs registry/admission scanner | Build-time feedback is early; registry/admission enforces centrally | Build scanner can be bypassed by other build paths; admission can block rollout if misconfigured |

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Pull request feedback | Compile, unit tests, dependency verification, fast static checks | Full release signing or production deployment from pull requests |
| Cloud authentication in CI | OIDC role assumption with subject conditions | Long-lived access keys in repository secrets |
| Third-party action | Full commit SHA pin with review | Mutable tag or branch reference |
| Production artifact | Signed digest, SBOM, provenance, scan result | Mutable `latest` tag or artifact rebuilt per environment |
| Release approval | Protected environment and review | Any branch able to deploy to production |
| Risky feature | Canary or feature flag with health checks | Big-bang rollout without rollback |
| Database change | Expand-contract migration with rollback window | Dropping columns or tables in the same deploy as code |
| Release provenance | SLSA L2 signed provenance on hosted CI; plan L3 isolation where required | Claiming L3 while signing runs inside user-defined steps |

## 7. Production checklist

- [ ] Branch protection requires review and passing verification checks.
- [ ] Every workflow action is pinned to a full commit SHA and reviewed on update.
- [ ] Workflow permissions are least privilege and widened only in the job that needs them.
- [ ] Cloud and registry authentication uses OIDC; no long-lived cloud keys are stored.
- [ ] Production deployment runs in a protected environment with required reviewers.
- [ ] The image is built once, scanned, signed by digest, verified, and attested with provenance/SBOM.
- [ ] Deployment promotes the exact digest that was verified; rollback uses a previous signed digest.
- [ ] Database migrations follow expand-contract and are tested for rollback.
- [ ] Deployment events feed DORA metrics for lead time, frequency, recovery time, change fail rate, and rework rate.
- [ ] Pipeline failures, flaky tests, and slow stages are reviewed and improved.

## 8. Pitfalls

1. **Long-lived cloud keys in CI.** A leaked secret gives persistent access; use OIDC and scoped role trust policies [GitHub Docs: OpenID Connect](https://docs.github.com/en/actions/concepts/security/openid-connect).
2. **Actions pinned to tags.** A moved tag changes code executed with repository and cloud permissions; pin to full commit SHAs [GitHub Docs: Security Hardening](https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions).
3. **Global write permissions.** A compromised dependency or script can push packages or modify releases; start with `contents: read` and widen per job.
4. **Deploying a mutable tag.** `latest` or a branch tag can resolve to different content; promote the verified digest [OCI Image Format Specification](https://github.com/opencontainers/image-spec/blob/main/spec.md).
5. **Signing without verifying identity.** Any valid signature is not enough; verification must check the expected certificate identity and OIDC issuer [Sigstore Documentation](https://docs.sigstore.dev/).
6. **Claiming SLSA L3 without isolation.** Signing in a job that also runs user build steps does not isolate signing material; scope the claim to the actual level [SLSA v1.2](https://slsa.dev/spec/v1.2/build-track-basics).
7. **No rollback path.** A failed deploy requires rebuilding or manual fixes; record the previous digest and rehearse rollback.
8. **Destructive database migration.** Rollback becomes impossible when the old schema is dropped with the new code; use expand-contract.
9. **Heavy gates on every pull request.** Slow end-to-end and security scans on every commit erode feedback; tier checks by stage while keeping release gates mandatory.
10. **Unverified script input.** Interpolating issue titles, branch names, or PR text into `run:` scripts allows command injection; pass untrusted values through environment variables and quote them [GitHub Docs: Security Hardening](https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions).

## 9. Verified example

Path: `code/java-build-delivery/`.

```bash
cd code/java-build-delivery
./gradlew --no-daemon test build
```

Observed result: build successful with 40 tests and 0 failures on Java 27 and Spring Boot 4.2.1.

Supply-chain and delivery evidence:

- `delivery/pipeline/ci.yml` defines `verify`, `image`, and `deploy` jobs with SHA-pinned actions, least-privilege permissions, OIDC role assumption, `environment: production`, `sbom: true`, `provenance: mode=max`, `cosign sign --yes`, `cosign verify`, `actions/attest-build-provenance`, and `needs.image.outputs.digest`.
- `delivery/pipeline/supply-chain-policy.md` records the four stages, OIDC and action-pinning rules, scanning gate, digest rollback, expand-contract, and DORA metrics.
- `pipeline/PipelineSecurityTest` (4 tests) runs `PipelineAudit`, checks all `uses:` references are full 40-character commit SHAs, confirms eight current action families are present and no AWS key secrets or `latest` appear, checks job dependencies and the production environment, and verifies the audit reports insecure patterns.
- `pipeline/DoraMetricsTest` (2 tests) verifies all five DORA metrics on a mixed deployment history: 4.0 hours lead time, 0.4 deployments/day, 18.0 hours recovery, 0.25 fail rate, 0.25 rework rate; it also checks window filtering and empty history.
- `pipeline/SlsaAssessmentTest` (2 tests) verifies L0-L3 mapping and the gaps reported for each missing SLSA capability.
- `pipeline/PipelineAudit`, `pipeline/DoraMetrics`, and `pipeline/SlsaAssessment` implement the policy checks and calculations.
- The workflow does not run a live deployment in this lab; the deploy step is a digest promotion placeholder.

## 10. Self-check

1. Which jobs belong in pull-request verification, and which belong in release promotion?
   - Pull requests run compile, unit tests, dependency verification, and fast static checks. Release promotion builds one image, scans/SBOM/provenance, signs, verifies, and deploys the digest through an approval gate.
2. How does GitHub OIDC replace long-lived cloud credentials?
   - The workflow requests a short-lived OIDC token with `id-token: write`; the cloud provider trusts the GitHub OIDC provider and exchanges the token for role credentials constrained by claims.
3. What do SBOM, provenance, and signing each contribute?
   - SBOM lists components; provenance records how and from which source the artifact was built; signing binds an identity to the artifact digest so verification can check both integrity and identity.
4. What are the SLSA Build levels L1, L2, and L3?
   - L1 provenance exists; L2 hosted build platform with signed provenance; L3 hardened build platform with isolated builds and signing secrets inaccessible to user steps.
5. What are DORA's five current delivery metrics?
   - Change lead time, deployment frequency, failed deployment recovery time, change fail rate, and deployment rework rate.
6. Why is a mutable tag unsafe for production deployment?
   - It can point to different content over time; a digest identifies exact image content and matches what was verified and signed.
7. What is expand-contract migration?
   - Add the new schema compatibly, backfill and verify, switch reads/writes, then remove the old schema after the rollback window.

## 11. Sources

- GitHub Docs: OpenID Connect — https://docs.github.com/en/actions/concepts/security/openid-connect
- GitHub Docs: Security Hardening for GitHub Actions — https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions
- GitHub Docs: Artifact Attestations — https://docs.github.com/en/actions/how-tos/secure-your-work/use-artifact-attestations/use-artifact-attestations
- SLSA v1.2: Build Track Basics — https://slsa.dev/spec/v1.2/build-track-basics
- Sigstore Documentation — https://docs.sigstore.dev/
- CycloneDX Specification Overview — https://cyclonedx.org/specification/overview/
- DORA: DORA Metrics — https://dora.dev/guides/dora-metrics-four-keys/
- Argo CD Documentation — https://argo-cd.readthedocs.io/en/stable/
- Docker Docs: BuildKit — https://docs.docker.com/build/buildkit/
- OCI Image Format Specification — https://github.com/opencontainers/image-spec/blob/main/spec.md
- Research packet — `sources/excerpts/12-ci-cd-and-supply-chain.md`

## 12. Changelog

- 2026-12-26: verified against GitHub Actions, SLSA v1.2, Sigstore, CycloneDX 1.7, DORA, and Argo CD documentation; lab `code/java-build-delivery/` built and tested on Java 27 (40 tests total, 8 delivery-policy tests).
