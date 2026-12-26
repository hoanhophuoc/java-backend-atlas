---
id: packet.12.kubernetes-for-backend
chapter: 12.kubernetes-for-backend
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", spring-boot: "4.2.1", kubernetes: "1.38.0" }
status: complete
---

# Research Packet: Kubernetes for Backend Engineers

## Official excerpts (accessed 2026-12-26)

- Kubernetes: Deployments — https://kubernetes.io/docs/concepts/workloads/controllers/deployment/
  - A Deployment manages ReplicaSets and Pods, supports declarative rolling updates, and keeps a revision history for rollback.
  - `spec.strategy` controls `RollingUpdate` with `maxUnavailable` and `maxSurge`; `replicas` sets the desired Pod count and `selector.matchLabels` must match the Pod template labels.
- Kubernetes: Liveness, Readiness and Startup Probes — https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/
  - A liveness probe determines whether a container must be restarted; a readiness probe controls whether the Pod receives traffic through Services; a startup probe protects slow-starting containers by delaying liveness checks until startup succeeds.
  - Probe failure thresholds, periods, timeouts, and initial delays should match application startup and health behavior.
- Kubernetes: Resource Management for Pods and Containers — https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/
  - Requests are used by the scheduler to place Pods and by the HorizontalPodAutoscaler for utilization; limits constrain runtime resource use.
  - Exceeding a memory limit can cause the container to be OOM-killed; CPU limits can cause throttling. Pods receive QoS classes Guaranteed, Burstable, or BestEffort based on requests and limits.
- Kubernetes: PodDisruptionBudget — https://kubernetes.io/docs/tasks/run-application/configure-pdb/
  - A PodDisruptionBudget limits voluntary disruptions, such as node drains, by specifying `minAvailable` or `maxUnavailable`; it selects Pods with a label selector.
  - PDBs do not prevent rolling updates performed by a Deployment controller; they protect availability during voluntary eviction.
- Kubernetes: Pod Security Standards — https://kubernetes.io/docs/concepts/security/pod-security-standards/
  - The Pod Security Standards define Privileged, Baseline, and Restricted profiles. Restricted requires non-root execution, no privilege escalation, all Linux capabilities dropped, and a RuntimeDefault or Localhost seccomp profile, among other controls.
  - Namespace labels `pod-security.kubernetes.io/enforce` select the enforced profile; the lab adds a read-only root filesystem as extra hardening.
- Kubernetes: Network Policies — https://kubernetes.io/docs/concepts/services-networking/network-policies/
  - A NetworkPolicy selects Pods and controls ingress and egress traffic. A policy selecting all Pods with `policyTypes: [Ingress, Egress]` implements a default-deny posture; separate allow policies permit required flows.
  - NetworkPolicies require a network plugin that implements enforcement.
- Kubernetes: Horizontal Pod Autoscaling — https://kubernetes.io/docs/tasks/run-application/horizontal-pod-autoscale/
  - A HorizontalPodAutoscaler adjusts workload replicas from metrics; `autoscaling/v2` supports resource and custom metrics and a `behavior` block for scale-up and scale-down policies.
  - CPU utilization targets are percentages of requested CPU, so the Deployment must set CPU requests; the HPA needs a metrics pipeline such as Metrics Server.
- Kubernetes: RBAC Good Practices — https://kubernetes.io/docs/concepts/security/rbac-good-practices/
  - Grant the smallest set of verbs and resources, avoid wildcards, and bind ServiceAccounts only to the permissions they need.
  - `automountServiceAccountToken: false` avoids mounting a Kubernetes API token into Pods that do not call the API.
- Kubernetes Releases — https://kubernetes.io/releases/
  - At verification the latest stable release is v1.38.0; the supported minor releases listed are 1.38, 1.37, and 1.36.
- Spring Boot 4.2: Actuator Endpoints — https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html
  - With Kubernetes probes enabled (`management.endpoint.health.probes.enabled=true`), Spring Boot exposes `/actuator/health/liveness` and `/actuator/health/readiness`.
  - `AvailabilityChangeEvent` with `ReadinessState.REFUSING_TRAFFIC` makes readiness report `OUT_OF_SERVICE` with HTTP 503; `ACCEPTING_TRAFFIC` restores `UP`.
- Spring Boot 4.2: Cloud Deployment — https://docs.spring.io/spring-boot/4.2/how-to/deployment/cloud.html
  - On Kubernetes, pair Spring Boot readiness/liveness probes with graceful shutdown and a termination grace period; use `server.shutdown=graceful` and `spring.lifecycle.timeout-per-shutdown-phase` to drain in-flight requests.

## Books (in-scope locators)

- *Kubernetes in Action 2e*: Pods, Deployments, Services, probes, resource management, ConfigMaps/Secrets, RBAC, NetworkPolicies.
- *Cloud Native Spring in Action*: Spring Boot on Kubernetes, probes, configuration, graceful shutdown, and deployment strategy.
- *Site Reliability Engineering*: capacity planning, reliability trade-offs, and change management.

## Lab evidence (`code/java-build-delivery/`, 2026-12-26)

- `delivery/kubernetes/` contains namespace, service account, ConfigMap, secret example, Deployment, Service, Ingress, PDB, HPA, NetworkPolicies, and Kustomization.
- Deployment: 3 replicas, RollingUpdate `maxUnavailable: 0` / `maxSurge: 1`, startup/readiness/liveness probes, requests/limits, restricted security context, read-only root filesystem, tmp emptyDir, `preStop` sleep 10, `terminationGracePeriodSeconds: 45`, image pinned by digest placeholder.
- PDB `minAvailable: 2`; HPA `minReplicas: 3`, `maxReplicas: 10`, CPU utilization 70%, scale-down stabilization 300 seconds.
- `kubernetes.ManifestAudit` and `KubernetesManifestTest` (6 tests) parse every YAML document and assert hardening, selectors, probes, resources, PDB/HPA, RBAC/service account, network policy allow flows, wiring, and negative findings.
- `SpringBootProbesIntegrationTest` (3 tests) proves the Boot readiness/liveness endpoint behavior used by the probes.
