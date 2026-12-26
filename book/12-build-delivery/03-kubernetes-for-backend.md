---
id: 12.kubernetes-for-backend
title: Kubernetes for Backend Engineers
part: 12-build-delivery
chapter: 3
level: senior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  spring-boot: "4.2.1"
  kubernetes: "1.38.0"
sources:
  - id: k8s-deployment
    type: official
    locator: "Kubernetes: Deployments"
    url: "https://kubernetes.io/docs/concepts/workloads/controllers/deployment/"
  - id: k8s-probes
    type: official
    locator: "Kubernetes: Configure Liveness, Readiness and Startup Probes"
    url: "https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/"
  - id: k8s-resources
    type: official
    locator: "Kubernetes: Resource Management for Pods and Containers"
    url: "https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/"
  - id: k8s-pdb
    type: official
    locator: "Kubernetes: Specifying a Disruption Budget for your Application"
    url: "https://kubernetes.io/docs/tasks/run-application/configure-pdb/"
  - id: k8s-pod-security
    type: official
    locator: "Kubernetes: Pod Security Standards"
    url: "https://kubernetes.io/docs/concepts/security/pod-security-standards/"
  - id: k8s-network-policy
    type: official
    locator: "Kubernetes: Network Policies"
    url: "https://kubernetes.io/docs/concepts/services-networking/network-policies/"
  - id: k8s-hpa
    type: official
    locator: "Kubernetes: Horizontal Pod Autoscaling"
    url: "https://kubernetes.io/docs/tasks/run-application/horizontal-pod-autoscale/"
  - id: k8s-rbac
    type: official
    locator: "Kubernetes: RBAC Good Practices"
    url: "https://kubernetes.io/docs/concepts/security/rbac-good-practices/"
  - id: k8s-releases
    type: official
    locator: "Kubernetes Releases"
    url: "https://kubernetes.io/releases/"
  - id: spring-boot-endpoints
    type: official
    locator: "Spring Boot 4.2: Actuator Endpoints"
    url: "https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html"
  - id: spring-boot-cloud
    type: official
    locator: "Spring Boot 4.2: Cloud Deployment"
    url: "https://docs.spring.io/spring-boot/4.2/how-to/deployment/cloud.html"
  - id: spring-boot-application
    type: official
    locator: "Spring Boot 4.2: SpringApplication"
    url: "https://docs.spring.io/spring-boot/4.2/reference/features/spring-application.html"
  - id: packet-12-kubernetes-for-backend
    type: internal
    locator: "sources/excerpts/12-kubernetes-for-backend.md"
prerequisites:
  - 12.docker-for-java
related:
  - 12.ci-cd-and-supply-chain
  - 12.cloud-strategy-aws
tags:
  - kubernetes
  - containers
  - deployments
  - probes
  - deployment
---

# Kubernetes for Backend Engineers

> **TL;DR.** A Kubernetes Deployment is a controller for desired state, not a fire-and-forget script. Use a rolling update with `maxUnavailable: 0`, a startup probe for slow JVM boot, a readiness probe tied to real traffic acceptance, a liveness probe that detects dead processes only, requests and limits tuned to measured usage, graceful shutdown with a `preStop` delay, a PodDisruptionBudget for voluntary evictions, and a restricted Pod Security context [Kubernetes: Deployments](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/), [Kubernetes: Probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/), [Kubernetes: Resource Management](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/), [Kubernetes: Pod Security Standards](https://kubernetes.io/docs/concepts/security/pod-security-standards/). At verification the current stable Kubernetes release is v1.38.0, with 1.38, 1.37, and 1.36 supported [Kubernetes Releases](https://kubernetes.io/releases/).

## 1. Why it matters / mental model

Kubernetes is a reconciliation system. You declare a desired state; controllers compare it with observed state and take steps to converge. A Deployment owns ReplicaSets, which own Pods. A Service selects Pods by labels and load-balances traffic. Probes, resource requests, disruption budgets, network policies, and security contexts are the rules that make reconciliation safe for real users.

Most production incidents attributed to "Kubernetes" are configuration failures:

- a liveness probe with a short initial delay restarts a healthy JVM while it is still starting;
- readiness returns 200 while the process is shutting down, so clients keep sending requests into a closing server;
- a Deployment rolls with default surge and unavailability and drops capacity during peak load;
- a container has no memory limit, gets evicted, or has a limit without heap headroom and is OOM-killed;
- an HPA cannot scale because the Deployment has no CPU requests;
- a NetworkPolicy is applied but the CNI plugin does not enforce it;
- a ServiceAccount token is auto-mounted into an application that never calls the Kubernetes API.

Mental model:

1. **Workload:** Deployment -> ReplicaSet -> Pods; health and capacity decisions determine availability.
2. **Traffic:** Service -> endpoints -> Pods; readiness controls membership in endpoints.
3. **Capacity:** requests drive scheduling and HPA; limits enforce runtime ceilings; PDB protects voluntary disruptions.
4. **Security:** namespaces, Pod Security admission, ServiceAccounts, RBAC, NetworkPolicies, and image digests define the blast radius.
5. **Configuration:** ConfigMaps carry non-sensitive settings; Secrets carry sensitive values and should come from an external secret manager; both are injected at runtime.
6. **Lifecycle:** readiness removal, `preStop`, `SIGTERM`, graceful shutdown, and `terminationGracePeriodSeconds` form one drain sequence.

Learning outcomes:

- write a hardened Deployment, Service, Ingress, ConfigMap, PDB, HPA, and NetworkPolicy set;
- configure Spring Boot 4.2.1 liveness and readiness endpoints correctly;
- make a rolling update drain requests without 5xx responses;
- choose requests, limits, probes, and autoscaling thresholds from evidence;
- enforce restricted Pod Security and least-privilege ServiceAccounts.

## 2. How it works (deep dive)

### Deployments and rolling updates

A Deployment manages ReplicaSets and Pods, supports declarative rolling updates, and keeps revision history for rollback [Kubernetes: Deployments](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/). The `selector.matchLabels` must match the Pod template labels; an image or template change creates a new ReplicaSet and the controller gradually shifts replicas from the previous ReplicaSet to the new one.

`spec.strategy` controls `RollingUpdate` with `maxUnavailable` and `maxSurge`. Defaults allow 25% unavailable and 25% surge. For a small service of three replicas, `maxUnavailable: 0` and `maxSurge: 1` keeps three ready replicas while one new Pod starts and becomes ready. That choice costs temporary extra capacity but avoids a capacity dip during deployment. `terminationGracePeriodSeconds` sets the upper bound for Pod termination.

Rollback is another rollout: `kubectl rollout undo deployment/catalog-api` returns to a previous ReplicaSet revision. In production, the previous image is a known-good signed digest; rollback must not depend on rebuilding an image.

### Probes: startup, readiness, liveness

Kubernetes supports three probe types [Kubernetes: Liveness, Readiness and Startup Probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/):

| Probe | Question | Failure action | Good signal |
|---|---|---|---|
| Startup | Has the process finished starting? | Restart container after threshold | Slow JVM boot, class loading, warmup |
| Readiness | Can this Pod serve traffic now? | Remove Pod IP from Service endpoints | Dependency availability, drain state, warmup |
| Liveness | Is this process deadlocked or unrecoverable? | Restart container | Event loop stuck, internal deadlock, fatal state |

A startup probe delays liveness and readiness checks until the application starts, which protects a slow JVM from being killed by a liveness threshold that was designed for steady state. A readiness probe should reflect whether the instance should receive traffic; when the database is unavailable or the application is refusing traffic, readiness can fail without restarting the process. A liveness probe should not fail on a downstream dependency outage, because restarting every Pod during a database outage makes recovery harder.

Spring Boot 4.2 exposes `/actuator/health/liveness` and `/actuator/health/readiness` when probes are enabled with `management.endpoint.health.probes.enabled=true` [Spring Boot 4.2: Actuator Endpoints](https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html). `AvailabilityChangeEvent` with `ReadinessState.REFUSING_TRAFFIC` makes readiness return HTTP 503 with status `OUT_OF_SERVICE`; `ACCEPTING_TRAFFIC` restores HTTP 200 with `UP`. The lab's `SpringBootProbesIntegrationTest` proves both transitions against a real Spring Boot server. `management.endpoint.health.show-details: never` keeps internal details out of unauthenticated responses.

Probe tuning is empirical. For the lab, startup has `periodSeconds: 2` and `failureThreshold: 30`, allowing up to 60 seconds for JVM startup; readiness checks every 5 seconds with `failureThreshold: 3`; liveness checks every 10 seconds with `failureThreshold: 3`. These numbers are a starting point for a measured service, not universal constants.

### Resource requests, limits, and QoS

Requests are used by the scheduler to place Pods and by the HorizontalPodAutoscaler to compute utilization; limits constrain runtime resource use [Kubernetes: Resource Management](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/). Memory limits that are exceeded can trigger an OOM kill; CPU limits can cause throttling. The QoS class is Guaranteed when requests equal limits for all containers, Burstable when requests are set below limits, and BestEffort when no requests or limits are set.

The lab Deployment sets requests `250m` CPU and `512Mi` memory, and limits `1` CPU and `768Mi` memory. The JVM runs with `-XX:MaxRAMPercentage=75`, so the maximum heap is about 576 MiB inside a 768 MiB limit, leaving 192 MiB of headroom for metaspace, code cache, thread stacks, direct buffers, and native overhead. The memory request equals the typical working set; the limit caps burst. CPU requests feed the HPA's utilization calculation; CPU limits cap burst while accepting throttling risk.

QoS matters for eviction order under node pressure: BestEffort Pods are evicted before Burstable Pods, and Guaranteed Pods are protected last. For latency-sensitive services, measure whether CPU limits help or hurt; some teams set CPU requests without CPU limits to avoid throttling and rely on node-level capacity, while others keep a limit for isolation. Choose with load-test evidence.

### Availability: PDB, HPA, replicas, and topology

A PodDisruptionBudget limits voluntary disruptions such as node drains by selecting Pods with a label selector and specifying `minAvailable` or `maxUnavailable` [Kubernetes: PodDisruptionBudget](https://kubernetes.io/docs/tasks/run-application/configure-pdb/). The lab PDB selects `app: catalog-api` and requires `minAvailable: 2` across three replicas. During a drain, Kubernetes evicts at most one Pod at a time while maintaining two available. PDBs do not block Deployment rolling updates, because the Deployment controller manages ReplicaSets directly; rolling availability comes from `maxUnavailable` and readiness, not the PDB.

The HorizontalPodAutoscaler adjusts replicas from metrics; `autoscaling/v2` supports resource and custom metrics and a `behavior` block for scale-up and scale-down policies [Kubernetes: Horizontal Pod Autoscaling](https://kubernetes.io/docs/tasks/run-application/horizontal-pod-autoscale/). The lab HPA targets the Deployment between 3 and 10 replicas with a CPU utilization target of 70% of requested CPU. CPU utilization is measured against requests, so the Deployment must set CPU requests, and the cluster needs a metrics pipeline such as Metrics Server. Scale-down uses a 300-second stabilization window and 50% policy to avoid oscillation; scale-up reacts immediately with up to 100% growth per 30 seconds.

Use topology spread constraints or pod anti-affinity in multi-zone clusters when availability requires replicas on separate nodes or zones. Those fields are cluster-specific; the lab focuses on portable deployment settings and documents the decision.

### Security: Pod Security Standards, ServiceAccount, RBAC

The Pod Security Standards define Privileged, Baseline, and Restricted profiles. Restricted requires non-root execution, no privilege escalation, all Linux capabilities dropped, and a RuntimeDefault or Localhost seccomp profile, plus other controls [Kubernetes: Pod Security Standards](https://kubernetes.io/docs/concepts/security/pod-security-standards/). The lab namespace enforces Restricted with `pod-security.kubernetes.io/enforce: restricted` and `pod-security.kubernetes.io/enforce-version: latest`. The Pod and container security contexts set:

- `runAsNonRoot: true`, fixed UID/GID `10001:10001`, `fsGroup: 10001`;
- `seccompProfile.type: RuntimeDefault`;
- `allowPrivilegeEscalation: false`;
- `capabilities.drop: [ALL]`;
- `readOnlyRootFilesystem: true` as extra hardening, with an `emptyDir` mounted at `/tmp`.

RBAC good practices recommend granting the smallest set of verbs and resources, avoiding wildcards, and binding ServiceAccounts only to required permissions [Kubernetes: RBAC Good Practices](https://kubernetes.io/docs/concepts/security/rbac-good-practices/). The catalog API does not call the Kubernetes API, so its ServiceAccount sets `automountServiceAccountToken: false`. If an application needs to list Pods or read ConfigMaps, create a dedicated Role with explicit resources and verbs, bind it to a dedicated ServiceAccount, and consider whether the functionality belongs in a controller instead of the request-serving process.

### Network policies

A NetworkPolicy selects Pods and controls ingress and egress traffic [Kubernetes: Network Policies](https://kubernetes.io/docs/concepts/services-networking/network-policies/). The lab first applies `default-deny`, selecting all Pods in the namespace with `policyTypes: [Ingress, Egress]`, then applies `catalog-api-allow`:

- ingress from the `ingress-nginx` namespace to TCP port 8080;
- egress to `kube-dns` in `kube-system` on UDP/TCP 53;
- egress to PostgreSQL in the `database` namespace on TCP 5432.

NetworkPolicies require a network plugin that enforces them. On a cluster whose CNI ignores NetworkPolicy objects, the YAML is accepted but traffic is not restricted. Verify enforcement with a test: a Pod in a non-allowed namespace must fail to connect to the Service. Also remember that DNS egress is required for service discovery; a default-deny egress policy without a DNS allow rule breaks name resolution.

### Configuration, secrets, and Service/Ingress

A ConfigMap stores non-sensitive key/value settings; a Secret stores sensitive values and is base64-encoded, not encrypted by default in etcd unless encryption at rest is configured. The lab ConfigMap supplies `SPRING_PROFILES_ACTIVE`, graceful shutdown, probe exposure, management endpoint exposure, and log format settings. The Deployment consumes the ConfigMap and a Secret named `catalog-api-secrets` with `envFrom`. The repository contains `secret.example.yaml` with a placeholder value and intentionally excludes it from `kustomization.yaml`; production creates the Secret through an external secret manager or CSI driver.

The Service is `ClusterIP`, selects `app: catalog-api`, and maps port 80 to the container's named `http` port 8080. The Ingress routes `catalog.example.com` to that Service with TLS and an nginx ingress class. Keeping the Service selector and Deployment labels aligned is critical: a mismatch sends traffic to no endpoints. `ManifestAudit.selectorMatches` tests that alignment.

### Graceful termination sequence

A zero-downtime rollout combines several mechanisms [Spring Boot 4.2: Cloud Deployment](https://docs.spring.io/spring-boot/4.2/how-to/deployment/cloud.html):

1. Kubernetes marks the Pod terminating and removes it from Service endpoints asynchronously.
2. The `preStop` hook runs `sleep 10`, giving load balancers and kube-proxy time to stop sending new requests.
3. The kubelet sends `SIGTERM` to the JVM.
4. Spring Boot stops accepting new requests and waits for in-flight requests up to `spring.lifecycle.timeout-per-shutdown-phase` (20 seconds in the lab) because `server.shutdown=graceful` is set [Spring Boot 4.2: SpringApplication](https://docs.spring.io/spring-boot/4.2/reference/features/spring-application.html).
5. The process exits; if it does not exit before `terminationGracePeriodSeconds` (45 seconds in the lab), the kubelet sends `SIGKILL`.

The 45-second grace period covers the 10-second preStop delay plus the 20-second shutdown phase with margin. Setting `preStop` too short risks requests arriving after the server closes; setting the grace period shorter than preStop plus shutdown forces an abrupt kill.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

The lab manifests are in `code/java-build-delivery/delivery/kubernetes/`:

| File | Purpose |
|---|---|
| `namespace.yaml` | `catalog` namespace with Restricted Pod Security enforcement |
| `serviceaccount.yaml` | `catalog-api` ServiceAccount with token auto-mount disabled |
| `configmap.yaml` | Non-sensitive Spring Boot runtime configuration |
| `secret.example.yaml` | Placeholder Secret example, excluded from Kustomize |
| `deployment.yaml` | Three-replica Deployment, rolling update, probes, resources, security context, tmp volume |
| `service.yaml` | ClusterIP Service selecting `app: catalog-api` |
| `ingress.yaml` | TLS Ingress for `catalog.example.com` |
| `pdb.yaml` | `minAvailable: 2` disruption budget |
| `hpa.yaml` | CPU-based HPA from 3 to 10 replicas |
| `networkpolicy.yaml` | Default-deny plus DNS/database/ingress allow rules |
| `kustomization.yaml` | Resource list that excludes the secret example |

Validate manifests without a cluster by parsing every YAML document and running `ManifestAudit` in `KubernetesManifestTest` (6 tests). Validate Spring Boot probe behavior with `SpringBootProbesIntegrationTest` (3 tests), which starts the real application and changes readiness state. The lab does not deploy to a live cluster; in a cluster with Kustomize, apply the directory with `kubectl apply -k delivery/kubernetes/` after creating the real Secret.

A production rollout should proceed as follows:

1. Create or sync the namespace Secret from the secret manager.
2. Apply or sync the Kustomize directory through GitOps or CI with a ServiceAccount that has only the needed namespace permissions.
3. Watch `kubectl rollout status deployment/catalog-api -n catalog` and verify readiness.
4. Confirm the new Pods are ready, the Service has endpoints, and error rate/latency stay within SLO.
5. Roll back with `kubectl rollout undo` or a Git revert of the image digest if the rollout fails.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / object | What it provides |
|---|---|---|
| Deployment rollout controls | `apps/v1` Deployment `strategy.rollingUpdate` | `maxUnavailable: 0`, `maxSurge: 1`, revision history and rollback [Kubernetes: Deployments](https://kubernetes.io/docs/concepts/workloads/controllers/deployment/) |
| Three probe types | `startupProbe`, `readinessProbe`, `livenessProbe` | Separate startup, traffic, and restart decisions [Kubernetes: Probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/) |
| Resource management | `resources.requests`, `resources.limits` | Scheduling, HPA utilization, runtime limits, QoS class [Kubernetes: Resource Management](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/) |
| PodDisruptionBudget | `policy/v1` PDB | Limits voluntary disruptions with `minAvailable` or `maxUnavailable` [Kubernetes: PodDisruptionBudget](https://kubernetes.io/docs/tasks/run-application/configure-pdb/) |
| HPA v2 | `autoscaling/v2` HPA | Resource and custom metrics, scale behavior stabilization [Kubernetes: HPA](https://kubernetes.io/docs/tasks/run-application/horizontal-pod-autoscale/) |
| Pod Security admission | Namespace `pod-security.kubernetes.io/enforce` labels | Enforces Privileged, Baseline, or Restricted profile [Kubernetes: Pod Security Standards](https://kubernetes.io/docs/concepts/security/pod-security-standards/) |
| NetworkPolicy | `networking.k8s.io/v1` NetworkPolicy | Pod-level ingress/egress allow/deny rules [Kubernetes: NetworkPolicy](https://kubernetes.io/docs/concepts/services-networking/network-policies/) |
| Spring Boot probes | `/actuator/health/liveness`, `/actuator/health/readiness` | Liveness and readiness endpoints with `AvailabilityChangeEvent` state change [Spring Boot 4.2: Actuator Endpoints](https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html) |
| Graceful shutdown | `server.shutdown=graceful`, shutdown phase timeout, `preStop` | Drain requests before process exit [Spring Boot 4.2: Cloud Deployment](https://docs.spring.io/spring-boot/4.2/how-to/deployment/cloud.html) |

## 5. Alternatives and trade-offs

| Approach | Strengths | Costs / trade-offs |
|---|---|---|
| Kubernetes Deployment vs managed container service | Full control, ecosystem, portability across clouds | You own cluster upgrades, networking, admission, and add-ons; a managed container service may be simpler for a single service |
| Deployment vs StatefulSet | Stateless services scale and roll easily | StatefulSet adds identity and stable storage but has slower rollout semantics; databases usually live in managed services |
| HPA vs VPA vs manual scaling | HPA handles traffic-driven replica scaling; VPA right-sizes requests | HPA needs requests and metrics; VPA can restart Pods; manual scaling is predictable but slow to react |
| Helm vs Kustomize | Helm packages templates and versions; Kustomize overlays plain YAML | Helm templates can hide behavior; Kustomize has limited templating. Choose by team and environment count |
| Restricted Pod Security vs permissive profiles | Smaller attack surface and admission guardrails | Some images or init containers need extra configuration; test workload compatibility before enforcing |
| NetworkPolicy default-deny vs allow-all | Limits lateral movement | Requires accurate DNS and dependency allow rules and a CNI that enforces policy; misconfiguration breaks traffic |
| PreStop sleep vs no delay | Gives endpoints time to propagate before SIGTERM | Adds shutdown latency; tune with load-balancer and cluster behavior |

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Stateless Spring Boot API | Deployment + Service + readiness/liveness/startup probes | Bare Pods, no probes, or liveness on a dependency |
| Slow JVM startup | Startup probe with generous failure threshold; liveness only after startup | Counting startup time against a tight liveness probe |
| Rolling update without dropped requests | `maxUnavailable: 0`, readiness, preStop delay, graceful shutdown, grace period | Small grace period or shell-form entrypoint |
| Node maintenance | PDB `minAvailable: 2` with at least 3 replicas | PDB relying on a selector that matches no Pods |
| Traffic growth | HPA with CPU requests, metrics pipeline, scale-down stabilization | HPA without requests or metrics |
| Config and secrets | ConfigMap for non-sensitive settings; external secret manager for secrets | Plaintext secrets in Git or ConfigMap |
| Namespace security | Restricted Pod Security, non-root, seccomp, drop ALL, read-only rootfs | Privileged containers or auto-mounted API tokens |
| Multi-zone reliability | Replicas spread across zones with topology constraints | All replicas on one node or zone |

## 7. Production checklist

- [ ] Deployment selector matches Pod template labels; Service selector matches Deployment labels.
- [ ] Startup, readiness, and liveness probes point to the correct Actuator endpoints and are tuned from measurements.
- [ ] Requests and limits are set; heap percentage leaves non-heap headroom; HPA uses CPU requests.
- [ ] Replicas, PDB, and topology spread protect availability during drains and zone failures.
- [ ] `maxUnavailable: 0` and `maxSurge` are deliberate; rollout and rollback are rehearsed.
- [ ] Graceful shutdown, `preStop`, and `terminationGracePeriodSeconds` are aligned.
- [ ] Namespace enforces Restricted Pod Security; securityContext is non-root, seccomp, drop ALL, read-only rootfs.
- [ ] ServiceAccount token auto-mount is disabled unless the app calls the Kubernetes API; RBAC has no wildcards.
- [ ] Default-deny NetworkPolicy plus explicit DNS, database, and ingress allow rules are enforced by the CNI.
- [ ] ConfigMaps hold non-sensitive values; secrets come from an external secret store and are not committed.
- [ ] Image is pinned by digest, signed, and scanned before promotion.
- [ ] Logs, metrics, traces, events, and alerts cover readiness failures, restarts, and rollout health.

## 8. Pitfalls

1. **Liveness kills slow starters.** A short liveness `initialDelaySeconds` restarts a healthy JVM during boot; use a startup probe and a threshold measured against real startup time [Kubernetes: Probes](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/).
2. **Readiness stays green during shutdown.** New requests reach a closing server; integrate readiness with application shutdown state and use `preStop` plus graceful shutdown [Spring Boot 4.2: Actuator Endpoints](https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html).
3. **HPA without requests or metrics.** CPU utilization has no denominator and scaling does not react. Set CPU requests and run a metrics pipeline [Kubernetes: HPA](https://kubernetes.io/docs/tasks/run-application/horizontal-pod-autoscale/).
4. **PDB mismatch or missing selector.** A PDB that matches no Pods protects nothing; a PDB does not stop a rolling update from taking replicas down [Kubernetes: PodDisruptionBudget](https://kubernetes.io/docs/tasks/run-application/configure-pdb/).
5. **Memory limit without headroom.** The JVM's heap fits but native memory pushes RSS over the limit and the container is OOM-killed; keep heap percentage below the limit and measure.
6. **Default-deny egress without DNS allow.** Pods cannot resolve Services or external names; always allow DNS from the application Pods to `kube-dns`.
7. **NetworkPolicy on a CNI that ignores it.** YAML applies but traffic is unrestricted; verify enforcement with a negative connectivity test [Kubernetes: NetworkPolicy](https://kubernetes.io/docs/concepts/services-networking/network-policies/).
8. **Secrets in Git or ConfigMaps.** Base64 is not encryption; use an external secret manager, restrict RBAC, and enable encryption at rest for Secrets.
9. **Overbroad ServiceAccount permissions.** A compromised Pod can read or modify unrelated resources; disable token auto-mount unless needed and scope Roles to exact verbs and resources [Kubernetes: RBAC Good Practices](https://kubernetes.io/docs/concepts/security/rbac-good-practices/).

## 9. Verified example

Path: `code/java-build-delivery/`.

```bash
cd code/java-build-delivery
./gradlew --no-daemon test build
```

Observed result: build successful with 40 tests and 0 failures on Java 27 and Spring Boot 4.2.1.

Kubernetes-specific evidence:

- `delivery/kubernetes/` holds 11 YAML files; `KubernetesManifestTest` (6 tests) loads all documents with SnakeYAML and verifies:
  - Deployment hardening audit is empty, replicas are 3, grace period is 45 seconds, image contains `@sha256:`, preStop hook exists, probes exist, and the tmp volume/mount are present;
  - PDB `minAvailable` is 2 and its selector matches the Deployment Pod labels; HPA targets the Deployment with min 3, max 10, CPU 70%, and scale-down stabilization 300 seconds;
  - Namespace enforces restricted Pod Security, ServiceAccount disables token auto-mount, Pod/container security contexts are non-root, seccomp is RuntimeDefault, privilege escalation is false, root filesystem is read-only, and capabilities drop `ALL`;
  - NetworkPolicies include default-deny and an allow policy with ingress from `ingress-nginx` on 8080 and egress to DNS on 53 and PostgreSQL on 5432;
  - Service selector, Ingress, ConfigMap probe/shutdown settings, envFrom references, and Kustomization resource list are wired correctly and exclude `secret.example.yaml`;
  - A deliberately insecure Deployment produces findings for replicas, probes, resources, digest pinning, and non-root execution.
- `kubernetes/ManifestAudit.java` implements the audit and selector matching.
- `SpringBootProbesIntegrationTest` (3 tests) proves liveness and readiness return 200/UP, readiness switches to 503/OUT_OF_SERVICE and back, and the application serves its API.
- No live Kubernetes cluster was used in this lab.

## 10. Self-check

1. What is the difference between startup, readiness, and liveness probes?
   - Startup protects initialization time; readiness controls whether the Pod receives traffic; liveness restarts an unrecoverable process.
2. Why does the lab use `maxUnavailable: 0` with three replicas?
   - It keeps three ready replicas while one new Pod starts, so a rolling update does not reduce serving capacity.
3. How do resource requests and limits affect scheduling, HPA, and eviction?
   - Requests are used by the scheduler and HPA utilization; limits cap runtime use; requests/limits determine the QoS class and eviction order.
4. Does a PodDisruptionBudget prevent a Deployment rolling update from taking Pods down?
   - No; PDBs restrict voluntary disruptions such as node drains. Rolling update availability comes from strategy and readiness.
5. Which settings make a Spring Boot Pod terminate gracefully?
   - Readiness refusal, `preStop` delay, `server.shutdown=graceful`, `spring.lifecycle.timeout-per-shutdown-phase`, and a sufficient `terminationGracePeriodSeconds`.
6. Why does the lab disable ServiceAccount token auto-mount?
   - The application does not call the Kubernetes API, so it does not need a token; disabling the mount reduces credential exposure and matches least privilege.
7. What is required for NetworkPolicy to work?
   - A CNI/network plugin that enforces NetworkPolicy, plus allow rules for DNS and required dependencies.

## 11. Sources

- Kubernetes: Deployments — https://kubernetes.io/docs/concepts/workloads/controllers/deployment/
- Kubernetes: Configure Liveness, Readiness and Startup Probes — https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/
- Kubernetes: Resource Management for Pods and Containers — https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/
- Kubernetes: Specifying a Disruption Budget for your Application — https://kubernetes.io/docs/tasks/run-application/configure-pdb/
- Kubernetes: Pod Security Standards — https://kubernetes.io/docs/concepts/security/pod-security-standards/
- Kubernetes: Network Policies — https://kubernetes.io/docs/concepts/services-networking/network-policies/
- Kubernetes: Horizontal Pod Autoscaling — https://kubernetes.io/docs/tasks/run-application/horizontal-pod-autoscale/
- Kubernetes: RBAC Good Practices — https://kubernetes.io/docs/concepts/security/rbac-good-practices/
- Kubernetes Releases — https://kubernetes.io/releases/
- Spring Boot 4.2: Actuator Endpoints — https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html
- Spring Boot 4.2: Cloud Deployment — https://docs.spring.io/spring-boot/4.2/how-to/deployment/cloud.html
- Spring Boot 4.2: SpringApplication — https://docs.spring.io/spring-boot/4.2/reference/features/spring-application.html
- Research packet — `sources/excerpts/12-kubernetes-for-backend.md`

## 12. Changelog

- 2026-12-26: verified against Kubernetes 1.38 documentation and Spring Boot 4.2 Actuator/cloud deployment docs; lab `code/java-build-delivery/` built and tested on Java 27 (40 tests total, 6 Kubernetes manifest tests and 3 probe integration tests).
