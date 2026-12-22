---
id: 12.docker-for-java
title: Containerizing Java Applications
part: 12-build-delivery
chapter: 2
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- docker
- containers
---

# Containerizing Java Applications

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** container images are the delivery unit; bad images leak secrets, run as root, bloat registries, and mis-size JVM memory.
- **Mental model:** build artifact → layered OCI image (deps/app/runtime/config) → minimal secure runtime → correct JVM/container memory/CPU settings → reproducible multi-arch push/sign.
- **Learning outcomes:** write multi-stage Dockerfiles; optimize layers/cache; run non-root/minimal/distroless; configure JVM containers/resources/health; scan/sign images.
- **Prerequisites / artifact:** Gradle/JVM basics, Linux/containers; lab with multi-stage Boot image, layer caching, non-root distroless, healthcheck, and image scan.

## 2. How it works (deep dive)

- Docker/OCI basics: images/layers/registries, namespaces/cgroups, build context/.dockerignore, multi-stage builds, cache mounts/BuildKit.
- Java image patterns: JDK build stage vs JRE runtime, `bootJar` layered jars (`layertools`), exploded vs fat jar, distroless/alpine/Ubuntu trade-offs, ca-certificates/timezones/native libs.
- Security: non-root user, read-only rootfs, capabilities, no shell/package manager, secrets not in layers/ARG/ENV, SBOM/provenance, image scanning/signing (cosign), pinned base digests.
- Runtime config: env/config files, Spring profiles, secrets mounts, health/readiness/liveness probes, graceful shutdown/SIGTERM, ports, timeouts.
- JVM in containers: cgroup memory/CPU detection, MaxRAMPercentage, GC selection, native memory/headroom, CPU shares/quotas, virtual threads; avoid fixed heap mismatch.
- Build performance/reproducibility: dependency layer cache, BuildKit cache, Gradle daemon off in CI, deterministic image build, multi-arch buildx, registries/tags/digests.
- Testing/ops: container smoke tests, vulnerability/scanning, image size/layers inspection, log handling, SIGTERM drain test.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Java 25, Gradle `bootBuildImage`/Dockerfile multi-stage, distroless or UBI/JRE runtime (verified current image tags), BuildKit/cosign/Trivy or equivalent.
- **Guided labs:** multi-stage Dockerfile + layered jar cache; non-root distroless image; cgroup-aware JVM run; health/readiness + graceful shutdown test; image scan/sign.
- **Best practices:** reproducible/pinned base; minimal runtime; non-root/read-only; never bake secrets; correct JVM/container limits; expose health; scan/sign/SBOM.
- **Code module (planned):** `code/java-docker/` — not written.

## 4. What changed, deprecated, or removed

- Boot 4.2 `bootBuildImage`/Paketo defaults, JDK 25 container support/virtual threads, image base tag deprecations; verify docs.
- Docker BuildKit/Buildx features and legacy builder deprecations; verify.
- Distroless/alpine/UBI availability/glibc/musl caveats; verify image tags.

## 5. Alternatives and trade-offs

- **Dockerfile vs `bootBuildImage`/Buildpacks:** Dockerfile is explicit/controllable; Buildpacks are convention-based/less config; choose by needs.
- **Distroless vs Alpine vs JRE image:** distroless is minimal/secure but lacks shell/tools; Alpine is small but musl/native issues; standard JRE has tools but larger.
- **Fat jar vs layered jar:** fat jar is simple; layered jar gives better rebuild cache for dependencies.
- **Container secrets mount vs env:** mounted secrets avoid env leaks but need file handling/rotation; env is simpler but visible in inspect/process.
- **When not to containerize:** simple serverless/PaaS apps or local-only tools; weigh ops/ecosystem.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Production Java image | Multi-stage + layered jar + non-root | JDK full image/root/secrets in layers |
| Minimal attack surface | Distroless/read-only/no shell | Package manager and shell in runtime |
| Rebuild speed | Copy dependencies/layers before app jar | Copying whole build context |
| Container memory limits | MaxRAMPercentage + headroom | Fixed heap ignoring cgroup |
| Shutdown correctness | SIGTERM handling/readiness drain | Abrupt kill losing requests |

## 7. Production checklist

- [ ] Base images pinned by digest and scanned/signed; SBOM produced.
- [ ] Runtime non-root, read-only where possible, no secrets in layers/env.
- [ ] JVM heap/GC/threads configured for container limits.
- [ ] Health/readiness/liveness and graceful shutdown tested.
- [ ] Image build reproducible/cached; registry tags/digests promoted consistently.

## 8. Pitfalls

1. **Running as root** — container escape/privilege risk; create non-root user/use distroless.
2. **Secrets baked or in ENV/ARG** — visible in history/inspect; use secret mounts/runtime secret manager.
3. **Heap ignores container limit** — OOM kill/native pressure; MaxRAMPercentage + headroom.
4. **Fat jar re-copying deps** — slow uncached builds; layered jars/dependency cache.
5. **No SIGTERM grace** — requests dropped on deploy; configure graceful shutdown/preStop/readiness drain.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** multi-stage Dockerfile/bootBuildImage; build/cache timing; container run with limits/JVM flags; health/readiness/SIGTERM test; scan/sign evidence.
- **Evidence required at verification:** docker build/run output, scan report, shutdown log evidence, and official Docker/Boot docs.

## 10. Self-check

1. Why use a multi-stage build and layered jar for Java?
2. Which image-size/security trade-offs affect distroless and Alpine?
3. How should the JVM be configured under container limits?
4. How do secrets and graceful shutdown work in containers?

## 11. Sources

- **Target official sources:** Docker docs/BuildKit, OCI image spec, Spring Boot 4.2 container images/`bootBuildImage` docs, JDK 25 container-aware docs, distroless/Docker official image docs, cosign/Trivy docs.
- **Volume books:** Docker Deep Dive; Continuous Delivery; Cloud Native Spring in Action.
- **Packet plan:** create `sources/excerpts/12-docker-for-java.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
