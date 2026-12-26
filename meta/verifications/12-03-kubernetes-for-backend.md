---
chapter: 12.kubernetes-for-backend
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Kubernetes for Backend Engineers

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Latest stable Kubernetes is v1.38.0; the releases page lists 1.38, 1.37, and 1.36 as the three supported minors | kubernetes.io/releases | yes | Confirmed; 1.38.0 released 2026-12-16 |
| 2 | Deployment RollingUpdate controls `maxUnavailable`/`maxSurge`; default is 25% each | Kubernetes: Deployments | yes | Confirmed |
| 3 | Startup probe delays liveness/readiness until success; readiness removes Pod from Service endpoints; liveness restarts the container | Kubernetes: Probes | yes | Confirmed |
| 4 | Requests drive scheduling and HPA utilization; limits cap runtime; memory overrun causes OOM kill; CPU limit causes throttling; QoS classes are Guaranteed/Burstable/BestEffort | Kubernetes: Resource Management | yes | Confirmed |
| 5 | PDB limits voluntary disruptions and does not block Deployment rolling updates | Kubernetes: PDB, Disruptions | yes | Confirmed; PDB applies to eviction API |
| 6 | HPA CPU utilization is a percentage of CPU requests and needs a metrics pipeline such as Metrics Server | Kubernetes: HPA | yes | Confirmed |
| 7 | Restricted Pod Security requires non-root, no privilege escalation, drop ALL capabilities, and RuntimeDefault/Localhost seccomp | Kubernetes: Pod Security Standards | yes | Confirmed; read-only root filesystem is extra lab hardening, as chapter states |
| 8 | NetworkPolicy default-deny selects all Pods with `podSelector: {}` and `policyTypes: [Ingress, Egress]`; enforcement requires a supporting CNI | Kubernetes: Network Policies | yes | Confirmed |
| 9 | RBAC recommends least privilege and `automountServiceAccountToken: false` unless the Pod needs API access | Kubernetes: RBAC Good Practices | yes | Confirmed |
| 10 | Spring Boot probes are exposed at `/actuator/health/liveness` and `/actuator/health/readiness`; `REFUSING_TRAFFIC` yields HTTP 503 `OUT_OF_SERVICE`; `management.endpoint.health.probes.enabled` is the current property | Spring Boot 4.2: Actuator Endpoints | yes | Confirmed |
| 11 | Graceful termination combines preStop, SIGTERM, graceful shutdown, and `terminationGracePeriodSeconds` | Kubernetes pod termination; Spring Boot 4.2 cloud deployment | yes | Confirmed |

## Version-specific checks

- [x] Kubernetes 1.38.0 pinned in `sources/registry/versions.yaml`; chapter states the three supported minors per the releases page.
- [x] Java 27 and Spring Boot 4.2.1 pinned; probe property name and endpoint paths match current documentation.
- [x] Chapter states PDB does not protect rolling updates and that read-only root filesystem is additional hardening beyond Restricted PSS.

## Code checks

- [x] Manifests under `code/java-build-delivery/delivery/kubernetes/` match the chapter's described fields.
- [x] `cd code/java-build-delivery && ./gradlew --no-daemon test build` — 40 tests, 0 failures.
- [x] `KubernetesManifestTest` (6 tests) validates all YAML documents, hardening, selectors, PDB/HPA, RBAC/ServiceAccount, NetworkPolicy flows, Kustomization wiring, and negative findings.
- [x] `SpringBootProbesIntegrationTest` (3 tests) validates real readiness/liveness 200/503 behavior.

## Findings

1. [minor, noted] Verifier noted Spring Boot 4 enables liveness/readiness probes by default; the chapter says probes are exposed when enabled and the lab sets `management.endpoint.health.probes.enabled=true` explicitly. This is accurate and explicit; no change required.
2. [minor, noted] Verifier had web access only and could not read local file wording; local checks confirm the chapter, packet, and manifests match the claims.
3. [minor, noted] No live cluster was used; manifest structure and Spring Boot probe behavior were tested in the lab, while PDB/CNI/OOM behavior follows official documentation.

## Verdict

pass — all claim groups match current Kubernetes 1.38, Spring Boot 4.2, and related official documentation; no blocking findings. Chapter is verified with `verified_at: 2026-12-26`.
