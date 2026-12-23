---
id: 12.kubernetes-for-backend
title: Kubernetes for Backend Engineers
part: 12-build-delivery
chapter: 3
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- kubernetes
- containers
---

# Kubernetes for Backend Engineers

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** Kubernetes is powerful but easy to misconfigure; wrong probes/resources/rolling updates cause downtime during deploys and traffic spikes.
- **Mental model:** desired state/controllers reconcile Pods/Deployments/Services; probes and resources define health/capacity; config/secrets/infra supply runtime; GitOps/CI drives rollout.
- **Learning outcomes:** write Deployment/Service/Ingress manifests; configure probes/resources/HPA/PDB; manage config/secrets; diagnose pod failures; design zero-downtime rollout.
- **Prerequisites / artifact:** Docker/containers, Boot probes/actuator; lab with kind/minikube or equivalent running Boot app, probes, rollout/rollback, resources.
- **Code module (planned):** `code/java-k8s/` — not written.

## 2. How it works (deep dive)

- Objects/controllers: Pod/Deployment/ReplicaSet/StatefulSet/Job/CronJob, Service/Ingress/Gateway, ConfigMap/Secret, Namespace/RBAC, ServiceAccount, NetworkPolicy.
- Scheduling/resources: requests/limits CPU/memory, QoS classes, cgroups/eviction, node pressure, affinity/anti-affinity/topology spread, priority/preemption.
- Probes/lifecycle: startup/liveness/readiness, Boot actuator probe groups, initialDelay/period/threshold tuning, preStop/terminationGracePeriod, SIGTERM drain, startup order/dependencies.
- Scaling/availability: HPA metrics/custom metrics, VPA caveats, PDB, rolling update maxSurge/maxUnavailable, minReadySeconds, canary/blue-green concepts.
- Config/secrets: envFrom/configMap/secret, mounted files, immutable configs, secret manager/CSI/external-secrets, rotation/restart triggers, config reload caveats.
- Observability/ops: logs/metrics/tracing standards, events, `kubectl describe/logs/exec`, probes/readiness endpoints, service mesh sidecars.
- Deployments/CI/CD: image digests, GitOps/Helm/Kustomize, migrations/jobs, rollback, deployment strategies, multi-env promotion.
- Security: non-root/securityContext, read-only fs, RBAC least privilege, network policies, image scanning/admission, secret access.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1 Actuator Kubernetes probes/health, Java 27, Kubernetes current supported version, gateway API/Ingress controller (verified), kind/minikube for lab.
- **Guided labs:** deploy Boot app with startup/readiness/liveness; wrong vs right probes; zero-downtime rollout + rollback; resource limits/eviction; PDB/HPA; ConfigMap/Secret mount.
- **Best practices:** probes mapped to real readiness/liveness; resource requests/limits + headroom; graceful shutdown; immutable image digests; least privilege/securityContext; observe events/metrics.
- **Code module (planned):** `code/java-kubernetes/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Current Kubernetes deployment for Spring Boot 4.2.1 with probes, graceful shutdown, resource limits, and configuration.
- Java 27 container awareness, observability, and autoscaling.

## 5. Alternatives and trade-offs

- **Kubernetes vs PaaS/serverless/managed containers:** K8s offers flexibility/ecosystem but high ops complexity; PaaS/serverless simpler but less control/possible lock-in.
- **Deployment vs StatefulSet:** stateless services fit Deployment; databases/ordered state need StatefulSet/operators or managed services.
- **Helm vs Kustomize:** Helm packages/templates/versioning; Kustomize overlays/plain YAML; choose by team/needs.
- **HPA vs VPA vs manual:** HPA scales replicas on load; VPA adjusts requests (restarts); manual is simple/predictable.
- **When not to use K8s:** small apps with few instances; managed container/PaaS may cut cost/time.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Stateless Boot API | Deployment/Service + probes + PDB | Bare Pods/no probes |
| Slow startup | Startup probe + readiness gate | Aggressive liveness killing startup |
| Rolling update without drops | Readiness + preStop/grace + maxUnavailable | No drain/termination grace |
| Config/secret | ConfigMap/Secret + external secret/CSI | Secrets in image/Git plaintext |
| Traffic growth | HPA + resource requests + metrics | HPA without requests/metrics |

## 7. Production checklist

- [ ] Probes/startup/grceful shutdown/terminationGracePeriod tested.
- [ ] Requests/limits, PDB, replica/anti-affinity, HPA validated.
- [ ] Config/secrets externalized with RBAC/least privilege; image digests pinned.
- [ ] Rolling update/rollback + migration job strategy rehearsed.
- [ ] Logs/metrics/traces/events accessible; alerts tied to service health.

## 8. Pitfalls

1. **Liveness probe kills slow starters** — crash loops; use startup/readiness and tune thresholds.
2. **Readiness always OK during shutdown/failure** — traffic to dead pods; tie readiness to dependencies/shutdown.
3. **No resource requests** — scheduler/HPA unreliable, noisy neighbors; set requests/limits.
4. **Ignoring SIGTERM/preStop** — dropped requests on rollout; graceful shutdown and drain.
5. **Secrets in Git/ConfigMap or broad RBAC** — leak risk; external secrets + RBAC + encryption.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** manifests for Boot app with probes/resources/PDB/HPA/ConfigMap/Secret; rollout/rollback/zero-downtime test in kind; probe failure/eviction demonstration; securityContext/RBAC verification.
- **Evidence required at verification:** kubectl apply/rollout/log evidence and official K8s/Boot docs.

## 10. Self-check

1. What is the difference between startup, readiness, and liveness probes?
2. How do resource requests/limits affect scheduling, QoS, and HPA?
3. How do you make a rolling update zero-downtime for a Spring Boot app?
4. Where should configuration and secrets live in Kubernetes?

## 11. Sources

- **Target official sources:** Kubernetes docs (Deployments/probes/resources/config/RBAC/network policy), Spring Boot 4.2.1 Kubernetes/actuator docs, Helm/Kustomize docs, gateway/Ingress docs.
- **Volume books:** Kubernetes Up & Running; Cloud Native Spring in Action; Site Reliability Engineering.
- **Packet plan:** create `sources/excerpts/12-kubernetes-for-backend.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
