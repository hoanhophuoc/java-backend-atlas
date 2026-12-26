---
id: 12.docker-for-java
title: Containerizing Java Applications
part: 12-build-delivery
chapter: 2
level: middle
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  spring-boot: "4.2.1"
sources:
  - id: docker-multi-stage
    type: official
    locator: "Docker Docs: Multi-stage Builds"
    url: "https://docs.docker.com/build/building/multi-stage/"
  - id: docker-build-cache
    type: official
    locator: "Docker Docs: Build Cache"
    url: "https://docs.docker.com/build/cache/"
  - id: docker-buildkit
    type: official
    locator: "Docker Docs: BuildKit"
    url: "https://docs.docker.com/build/buildkit/"
  - id: docker-engine-security
    type: official
    locator: "Docker Docs: Engine Security"
    url: "https://docs.docker.com/engine/security/"
  - id: oci-image-spec
    type: official
    locator: "OCI Image Format Specification"
    url: "https://github.com/opencontainers/image-spec/blob/main/spec.md"
  - id: distroless
    type: official
    locator: "GoogleContainerTools Distroless"
    url: "https://github.com/GoogleContainerTools/distroless"
  - id: temurin-docker
    type: official
    locator: "Eclipse Temurin Docker Official Image"
    url: "https://hub.docker.com/_/eclipse-temurin"
  - id: spring-boot-dockerfiles
    type: official
    locator: "Spring Boot 4.2: Dockerfiles"
    url: "https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/dockerfiles.html"
  - id: spring-boot-efficient-images
    type: official
    locator: "Spring Boot 4.2: Efficient Container Images"
    url: "https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/efficient-images.html"
  - id: spring-boot-buildpacks
    type: official
    locator: "Spring Boot 4.2: Cloud Native Buildpacks"
    url: "https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/cloud-native-buildpacks.html"
  - id: spring-boot-aot-cache
    type: official
    locator: "Spring Boot 4.2: AOT Cache"
    url: "https://docs.spring.io/spring-boot/4.2/reference/packaging/aot-cache.html"
  - id: spring-boot-cloud
    type: official
    locator: "Spring Boot 4.2: Cloud Deployment"
    url: "https://docs.spring.io/spring-boot/4.2/how-to/deployment/cloud.html"
  - id: spring-boot-application
    type: official
    locator: "Spring Boot 4.2: SpringApplication"
    url: "https://docs.spring.io/spring-boot/4.2/reference/features/spring-application.html"
  - id: spring-boot-endpoints
    type: official
    locator: "Spring Boot 4.2: Actuator Endpoints"
    url: "https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html"
  - id: packet-12-docker-for-java
    type: internal
    locator: "sources/excerpts/12-docker-for-java.md"
prerequisites:
  - 12.gradle-kotlin-dsl
related:
  - 12.kubernetes-for-backend
  - 12.ci-cd-and-supply-chain
tags:
  - docker
  - containers
  - oci
  - jvm
  - security
---

# Containerizing Java Applications

> **TL;DR.** Build one immutable OCI image from a layered Spring Boot 4.2.1 jar, using a multi-stage Dockerfile with a Temurin 27 JDK build stage and a Temurin 27 JRE runtime stage [Spring Boot 4.2: Dockerfiles](https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/dockerfiles.html), [Eclipse Temurin Docker Official Image](https://hub.docker.com/_/eclipse-temurin). Run as a non-root user, keep secrets out of build arguments and layers, bound the heap with `-XX:MaxRAMPercentage` and fail fast on memory exhaustion, and wire readiness, liveness, and graceful shutdown so deployments drain requests instead of dropping them [Docker Docs: Engine Security](https://docs.docker.com/engine/security/), [Spring Boot 4.2: Actuator Endpoints](https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html), [Spring Boot 4.2: SpringApplication](https://docs.spring.io/spring-boot/4.2/reference/features/spring-application.html).

## 1. Why it matters / mental model

A container image is the deployment unit for most Java backends. It packages the application, its runtime dependencies, a JDK or JRE, certificates, timezone data, and startup configuration into content-addressed layers [OCI Image Format Specification](https://github.com/opencontainers/image-spec/blob/main/spec.md). The image is what CI builds, what a registry stores, what a vulnerability scanner inspects, and what Kubernetes schedules. A Dockerfile bug becomes a production incident: a root process, a baked secret, an unbounded heap that gets OOM-killed, or an image that ignores `SIGTERM` during a rollout.

The mental model is a pipeline with four decisions:

1. **Build stage:** use a JDK image to extract the Spring Boot jar into layers; keep compilers and build tools out of the final image [Docker Docs: Multi-stage Builds](https://docs.docker.com/build/building/multi-stage/).
2. **Runtime stage:** use a JRE image with only what the application needs; copy the extracted layers in dependency-first order for cache reuse [Spring Boot 4.2: Dockerfiles](https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/dockerfiles.html).
3. **Runtime identity and limits:** run as non-root, drop capabilities, use a read-only root filesystem where possible, expose only the application port, and configure JVM memory from the container limit [Docker Docs: Engine Security](https://docs.docker.com/engine/security/).
4. **Lifecycle:** report readiness, report liveness, and handle termination by draining in-flight requests before exit [Spring Boot 4.2: Cloud Deployment](https://docs.spring.io/spring-boot/4.2/how-to/deployment/cloud.html).

Learning outcomes:

- write a multi-stage Dockerfile that extracts and copies Spring Boot layers;
- choose between Temurin JRE, distroless, and Cloud Native Buildpacks;
- harden the runtime: non-root user, read-only root filesystem, no secrets in layers;
- size the JVM heap inside a container memory limit with headroom;
- test readiness, liveness, and graceful shutdown behavior;
- produce SBOM, provenance, and signed digests for the image.

## 2. How it works (deep dive)

### OCI images, layers, and digests

An OCI image consists of a manifest, an image configuration, and a set of layers; content is addressed by digests [OCI Image Format Specification](https://github.com/opencontainers/image-spec/blob/main/spec.md). A tag is a mutable pointer. A digest such as `sha256:<64 hex>` identifies exact content, so production deployment and policy should pin the digest rather than a tag. Tags are convenient for humans and registries, but the digest is the deployment identity.

Layers are cached independently. Docker reuses a cached layer when the instruction and its inputs are unchanged; a changed layer invalidates that layer and layers after it [Docker Docs: Build Cache](https://docs.docker.com/build/cache/). Copying dependencies before application classes makes rebuilds faster: dependency layers rarely change, while the application layer changes on every commit.

### Multi-stage build for Spring Boot

The build stage runs a JDK and uses Spring Boot's tools jarmode to extract the executable jar into layers:

```dockerfile
FROM eclipse-temurin:27-jdk-resolute AS builder
WORKDIR /builder
ARG JAR_FILE=build/libs/java-build-delivery-0.1.0.jar
COPY ${JAR_FILE} application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted
```

Spring Boot's Dockerfile guide documents `java -Djarmode=tools -jar application.jar extract --layers --destination extracted`, copying the `dependencies`, `spring-boot-loader`, `snapshot-dependencies`, and `application` directories, and starting the extracted thin jar with `ENTRYPOINT ["java", "-jar", "application.jar"]` [Spring Boot 4.2: Dockerfiles](https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/dockerfiles.html). The runtime stage therefore does not need the JDK or the original fat jar:

```dockerfile
FROM eclipse-temurin:27-jre-resolute AS runtime
WORKDIR /application
RUN groupadd --system --gid 10001 app && useradd --system --uid 10001 --gid app --home-dir /application --no-create-home app
COPY --from=builder /builder/extracted/dependencies/ ./
COPY --from=builder /builder/extracted/spring-boot-loader/ ./
COPY --from=builder /builder/extracted/snapshot-dependencies/ ./
COPY --from=builder /builder/extracted/application/ ./
USER 10001:10001
EXPOSE 8080
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["java", "-jar", "application.jar"]
```

The `COPY --from=builder` instructions copy from an earlier stage; the final stage keeps only the runtime directories [Docker Docs: Multi-stage Builds](https://docs.docker.com/build/building/multi-stage/). Using the exec-form `ENTRYPOINT` makes the JVM PID 1 in the container, so it receives `SIGTERM` directly and can run Spring Boot's shutdown hook.

### Base image choice: Temurin, distroless, and buildpacks

Temurin publishes JDK and JRE OCI images by Java release; the lab uses `eclipse-temurin:27-jdk-resolute` for the build stage and `eclipse-temurin:27-jre-resolute` for the runtime stage [Eclipse Temurin Docker Official Image](https://hub.docker.com/_/eclipse-temurin). This gives a current Java 27 runtime with standard tooling in the image, which helps diagnosis and certificate handling.

Distroless images contain only application runtime dependencies and no shell or package manager, reducing the attack surface [GoogleContainerTools Distroless](https://github.com/GoogleContainerTools/distroless). At verification, distroless publishes Java images for java17, java21, and java25, not Java 27. For a Java 27 workload, Temurin 27 JRE is the direct runtime path; if an organization requires distroless, it must first verify a Java 27 distroless image exists or build a minimal runtime image on a supported base.

Cloud Native Buildpacks are a third option. Spring Boot's `bootBuildImage` task builds an OCI image from the application artifact using buildpacks, with builder, run image, and environment settings for customization [Spring Boot 4.2: Cloud Native Buildpacks](https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/cloud-native-buildpacks.html). Buildpacks reduce Dockerfile maintenance and apply platform conventions; a Dockerfile gives explicit control over layers, users, and base images. Both can produce images pinned by digest.

### Build context, caches, and BuildKit

The build context is everything sent to the builder. A `.dockerignore` file excludes `.git`, `.env`, IDE files, build reports, and source trees that are not needed by the Dockerfile. The lab keeps `build/libs` so the boot jar is available, and excludes `.git`, `.env`, `.gradle`, `src`, and `delivery`.

BuildKit is the modern Docker build engine with parallel build steps, improved cache management, and support for SBOM and provenance attestations [Docker Docs: BuildKit](https://docs.docker.com/build/buildkit/). BuildKit can import and export cache to a registry or local directory for CI, and cache mounts can keep package manager caches outside layers. In a CI pipeline, pass `sbom: true` and `provenance: mode=max` to the Docker build action so the registry receives attestations alongside the image.

### Runtime hardening

Containers share the host kernel; Docker uses namespaces, cgroups, capabilities, and security profiles for isolation [Docker Docs: Engine Security](https://docs.docker.com/engine/security/). The lab applies several controls:

- **Non-root user:** create UID/GID `10001:10001` and switch to it with `USER 10001:10001`. Kubernetes then confirms `runAsNonRoot` and pins the same UID/GID.
- **Read-only root filesystem:** Spring Boot writes temporary files only to configured paths. The Kubernetes manifests mount an `emptyDir` at `/tmp` and set `readOnlyRootFilesystem: true` on the container.
- **No secrets in build args or environment:** `ARG` values and image history are visible to anyone who can pull or inspect the image. Secret-like values such as `JWT_SECRET` or `DB_PASSWORD` must never be `ARG` or `ENV` in the Dockerfile. Inject secrets at runtime from Kubernetes Secrets, AWS Secrets Manager, or a secret mount.
- **Drop capabilities:** Kubernetes sets `capabilities.drop: [ALL]` and `allowPrivilegeEscalation: false`; the container does not need Linux capabilities to serve HTTP.
- **Minimal runtime:** the Temurin JRE stage omits the JDK compiler and tools; the container exposes only port 8080.

### JVM memory inside a container

A JVM in a container must leave room for non-heap memory: metaspace, code cache, thread stacks, direct buffers, garbage collector structures, and native libraries. Setting a fixed `-Xmx` without reference to the container limit risks either underusing memory or being OOM-killed. The lab sets `-XX:MaxRAMPercentage=75` so the maximum heap follows the container memory limit, and `-XX:+ExitOnOutOfMemoryError` so the JVM exits with a clear failure instead of limping on after heap exhaustion.

`container/ContainerMemoryPlan` models the same policy: for a 768 MiB limit and 75%, the maximum heap is 576 MiB and 192 MiB remains for non-heap memory. The validation requires at least 20% headroom and at least 128 MiB. This is a planning check, not a substitute for measuring RSS under load. In Kubernetes, set memory requests and limits from measured usage; the runtime limit and the JVM percentage must agree.

### Graceful shutdown and probes

Spring Boot registers a shutdown hook and supports graceful shutdown; `server.shutdown=graceful` and `spring.lifecycle.timeout-per-shutdown-phase` control how long active requests may finish [Spring Boot 4.2: SpringApplication](https://docs.spring.io/spring-boot/4.2/reference/features/spring-application.html). The lab sets `server.shutdown: graceful` and a 20-second shutdown phase. When the JVM receives `SIGTERM`, Tomcat stops accepting new requests and waits for active requests up to the timeout before exiting. `SpringBootProbesIntegrationTest` observes the Tomcat graceful shutdown log lines during test context close.

With probes enabled, Spring Boot exposes `/actuator/health/liveness` and `/actuator/health/readiness` [Spring Boot 4.2: Actuator Endpoints](https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html). The lab enables `management.endpoint.health.probes.enabled=true` and exposes `health` and `info`. A readiness endpoint returns `UP` with HTTP 200 when accepting traffic and `OUT_OF_SERVICE` with HTTP 503 when the application publishes `ReadinessState.REFUSING_TRAFFIC`; publishing `ACCEPTING_TRAFFIC` restores readiness. Liveness stays `UP` during a readiness refusal, so Kubernetes stops sending traffic without restarting a healthy process.

Cloud deployment guidance combines container images, externalized configuration, Actuator health probes, and graceful shutdown [Spring Boot 4.2: Cloud Deployment](https://docs.spring.io/spring-boot/4.2/how-to/deployment/cloud.html). The Kubernetes chapter adds the termination sequence: preStop delay, `SIGTERM`, readiness drain, and `terminationGracePeriodSeconds`.

### Image size, startup, and caching options

Layered jars reduce rebuild time and registry transfer when only the application layer changes [Spring Boot 4.2: Efficient Container Images](https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/efficient-images.html). Spring Boot 4.2 also supports an AOT cache that combines AOT processing and CDS to improve startup; it requires a training run and is a packaging option separate from a GraalVM native image [Spring Boot 4.2: AOT Cache](https://docs.spring.io/spring-boot/4.2/reference/packaging/aot-cache.html). Evaluate it with measured startup and memory numbers before adding training-run complexity to the build.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

The container artifacts in `code/java-build-delivery/delivery/` are:

- `Dockerfile`: Temurin 27 JDK builder, layer extraction, Temurin 27 JRE runtime, non-root user, `java -jar application.jar`, heap percentage, OOM exit.
- `.dockerignore`: excludes secrets and build noise while keeping the boot jar.
- `delivery/kubernetes/deployment.yaml`: runs the image with read-only root filesystem, tmp emptyDir, probes, and graceful termination settings.
- `application.yml`: graceful shutdown, readiness probe configuration, and health exposure.
- `delivery/pipeline/ci.yml`: builds the boot jar, builds the image with BuildKit SBOM and provenance, signs and verifies by digest.

Build and verify the Java artifacts:

```bash
cd code/java-build-delivery
./gradlew --no-daemon test build
```

Then build the image with your container engine from the module root, for example:

```bash
docker build -f delivery/Dockerfile -t catalog-api:local .
```

The lab does not require Docker to run tests; `DockerfileAuditTest` validates the Dockerfile statically, and the test suite proves the Boot probes and graceful shutdown configuration. In a full CI run, the container build action produces the image and uses its digest for signing and deployment.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / artifact | What it provides |
|---|---|---|
| Layered Spring Boot extraction | `java -Djarmode=tools -jar application.jar extract --layers --destination extracted` | Splits dependencies, loader, snapshots, and application into cache-friendly layer directories [Spring Boot 4.2: Dockerfiles](https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/dockerfiles.html) |
| Current Temurin 27 images | `eclipse-temurin:27-jdk-resolute`, `eclipse-temurin:27-jre-resolute` | Java 27 build and runtime images [Eclipse Temurin Docker Official Image](https://hub.docker.com/_/eclipse-temurin) |
| Cloud Native Buildpacks | `bootBuildImage` | Builds an OCI image with buildpacks and configurable builder/run image [Spring Boot 4.2: Cloud Native Buildpacks](https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/cloud-native-buildpacks.html) |
| AOT cache | Spring Boot AOT cache | Combines AOT processing and CDS for startup improvement, separate from native image [Spring Boot 4.2: AOT Cache](https://docs.spring.io/spring-boot/4.2/reference/packaging/aot-cache.html) |
| Graceful shutdown | `server.shutdown=graceful`, `spring.lifecycle.timeout-per-shutdown-phase` | Drains active requests on `SIGTERM` [Spring Boot 4.2: SpringApplication](https://docs.spring.io/spring-boot/4.2/reference/features/spring-application.html) |
| Kubernetes probes | `/actuator/health/liveness`, `/actuator/health/readiness` | Liveness/readiness HTTP endpoints with readiness state transitions [Spring Boot 4.2: Actuator Endpoints](https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html) |
| BuildKit attestations | `sbom: true`, `provenance: mode=max` | Generates SBOM and provenance for the image build [Docker Docs: BuildKit](https://docs.docker.com/build/buildkit/) |
| OCI digest pinning | `image@sha256:<digest>` | Immutable image reference for deployment [OCI Image Format Specification](https://github.com/opencontainers/image-spec/blob/main/spec.md) |

## 5. Alternatives and trade-offs

| Approach | Strengths | Costs / trade-offs |
|---|---|---|
| Multi-stage Dockerfile | Explicit control over stages, user, layers, base images | You own base image updates and hardening checks |
| Buildpacks (`bootBuildImage`) | Convention-based, less Dockerfile maintenance, platform-standard layers | Less control over exact filesystem contents and user setup [Spring Boot 4.2: Cloud Native Buildpacks](https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/cloud-native-buildpacks.html) |
| Temurin JRE runtime | Current Java 27 runtime, standard tooling available | Larger than a minimal distroless image; includes shell/tools unless removed |
| Distroless runtime | No shell or package manager, small attack surface | No Java 27 distroless image at verification; debugging needs a sidecar or reproduction [GoogleContainerTools Distroless](https://github.com/GoogleContainerTools/distroless) |
| Layered jar vs fat jar | Better rebuild and pull caching | Slightly more Dockerfile lines; requires the extracted `application.jar` entrypoint and all four layer directories [Spring Boot 4.2: Efficient Container Images](https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/efficient-images.html) |
| AOT cache vs plain JVM | Startup improvement without native image constraints | Training run and class-data archive lifecycle; measure memory and startup [Spring Boot 4.2: AOT Cache](https://docs.spring.io/spring-boot/4.2/reference/packaging/aot-cache.html) |
| Runtime secret mount vs environment variable | Secret not baked into the image | Requires file handling and rotation; environment variables are easier but visible in process inspection |

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Production Spring Boot 4.2.1 image | Multi-stage Dockerfile, layered jar, JRE runtime, non-root | Copying the whole project context, root user, JDK in runtime |
| Minimal runtime requirement | Distroless if a compatible Java image exists; otherwise a minimal JRE image | Assuming a distroless Java 27 image exists without checking the registry |
| Slow rebuilds in CI | Dependency-first layer copy, BuildKit cache import/export, `.dockerignore` | Copying the entire build context on every change |
| Container memory limit | `-XX:MaxRAMPercentage` with measured headroom, `-XX:+ExitOnOutOfMemoryError` | Fixed `-Xmx` unrelated to the container limit |
| Zero-downtime rollout | Readiness probe, graceful shutdown, `preStop` delay, enough grace period | Ignoring `SIGTERM` and relying on `SIGKILL` |
| Secret delivery | Runtime secret mount or secret manager role | `ARG`/`ENV` secrets baked into layers |
| Standardized platform build | `bootBuildImage` buildpacks | Custom Dockerfile if the platform mandates Buildpacks; otherwise choose deliberately |

## 7. Production checklist

- [ ] Base images are pinned by tag or digest and tracked for updates; the runtime stage is a JRE image.
- [ ] The Dockerfile uses multi-stage extraction with `-Djarmode=tools` and starts the extracted thin jar with `java -jar application.jar`.
- [ ] `.dockerignore` excludes `.git`, `.env`, local state, and source trees not needed in the build context.
- [ ] The runtime user is non-root and matches the Kubernetes `runAsUser`/`runAsGroup`.
- [ ] No secret-like `ARG` or `ENV` values exist in the Dockerfile.
- [ ] Heap is set with `-XX:MaxRAMPercentage` and leaves measured headroom; OOM exits are explicit.
- [ ] `server.shutdown=graceful` and a shutdown timeout are configured.
- [ ] `/actuator/health/liveness` and `/actuator/health/readiness` are enabled and tested.
- [ ] The image is built with SBOM and provenance, signed by digest, and scanned before production promotion.
- [ ] Container image digest, not a mutable tag, is what deployment manifests reference.

## 8. Pitfalls

1. **Running as root.** A compromised application gets root inside the container; set `USER 10001:10001` and align Kubernetes security context.
2. **Secrets in `ARG` or `ENV`.** Build arguments and environment variables appear in image metadata and history; inject secrets at runtime.
3. **Skipping an extracted layer directory.** The runtime needs all four directories copied from the builder (`dependencies`, `spring-boot-loader`, `snapshot-dependencies`, `application`); a missing directory causes startup failure. Start the extracted thin jar with `java -jar application.jar` as documented [Spring Boot 4.2: Dockerfiles](https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/dockerfiles.html).
4. **Unbounded heap in a container.** The JVM may exceed the memory limit and get killed. Set `MaxRAMPercentage` and leave room for non-heap memory.
5. **Ignoring `SIGTERM`.** A shell-form entrypoint or a process that ignores signals drops in-flight requests; use exec-form `ENTRYPOINT` and graceful shutdown.
6. **Mutable tags in deployment.** `latest` or a branch tag can point to a different image later; deploy by digest [OCI Image Format Specification](https://github.com/opencontainers/image-spec/blob/main/spec.md).
7. **Read-only root filesystem without writable temp path.** Spring Boot and libraries may need `/tmp`; mount a small `emptyDir` at `/tmp` in Kubernetes.
8. **Distroless without a debugging plan.** No shell means `kubectl exec` cannot run diagnostics; keep logs and metrics observable and use ephemeral debug containers or a reproduction environment.

## 9. Verified example

Path: `code/java-build-delivery/`.

```bash
cd code/java-build-delivery
./gradlew --no-daemon test build
```

Observed result: build successful with 40 tests and 0 failures on Java 27 and Spring Boot 4.2.1. The module produces `build/libs/java-build-delivery-0.1.0.jar`, and the Dockerfile consumes that jar.

Container-specific files and tests:

- `delivery/Dockerfile` implements the multi-stage Temurin 27 build, layer extraction, `java -jar application.jar`, non-root UID/GID, heap percentage, and OOM exit.
- `delivery/.dockerignore` excludes secrets, Git metadata, local Gradle state, and source trees.
- `container/DockerfileAuditTest` (5 tests) verifies the Dockerfile passes hardening checks, `.dockerignore` keeps the boot jar and excludes secrets, insecure Dockerfiles produce findings, and memory planning leaves headroom.
- `ContainerMemoryPlan` behavior is tested inside `DockerfileAuditTest`: 768 MiB at 75% yields 576 MiB heap and 192 MiB headroom; aggressive percentages fail validation.
- `SpringBootProbesIntegrationTest` (3 tests) runs the real application and verifies liveness and readiness return 200/UP, readiness returns 503/OUT_OF_SERVICE on `REFUSING_TRAFFIC` and recovers to 200/UP, and `/api/delivery/status` works.
- The Spring Boot test output includes Tomcat graceful shutdown log lines using `server.shutdown=graceful` and the 20-second shutdown phase.

The lab does not build or push an actual container image during the test run; the CI workflow in `delivery/pipeline/ci.yml` contains the BuildKit build, SBOM/provenance, Cosign sign/verify, and digest promotion steps.

## 10. Self-check

1. Why use a multi-stage build and layer extraction for a Spring Boot jar?
   - The builder needs the JDK and jar; the runtime only needs extracted layers and a JRE. Dependency-first layers reduce rebuild and pull work.
2. What is the difference between a tag and a digest in an OCI image?
   - A tag is a mutable pointer; a digest identifies exact image content. Deploy by digest for immutability.
3. Why can a distroless runtime be a problem for this Java 27 lab?
   - At verification distroless publishes Java 17, 21, and 25 images, not Java 27; using it would require verifying a compatible image or building a minimal runtime.
4. How should the JVM be configured under a container memory limit?
   - Use `-XX:MaxRAMPercentage` tied to the container limit, leave headroom for non-heap memory, and set `-XX:+ExitOnOutOfMemoryError`.
5. What happens to readiness when the application refuses traffic, and why is liveness still up?
   - Readiness returns 503/OUT_OF_SERVICE; liveness stays UP so Kubernetes removes traffic without restarting a healthy process.
6. Which two settings make Spring Boot drain requests during shutdown?
   - `server.shutdown=graceful` and `spring.lifecycle.timeout-per-shutdown-phase`.

## 11. Sources

- Docker Docs: Multi-stage Builds — https://docs.docker.com/build/building/multi-stage/
- Docker Docs: Build Cache — https://docs.docker.com/build/cache/
- Docker Docs: BuildKit — https://docs.docker.com/build/buildkit/
- Docker Docs: Engine Security — https://docs.docker.com/engine/security/
- OCI Image Format Specification — https://github.com/opencontainers/image-spec/blob/main/spec.md
- GoogleContainerTools Distroless — https://github.com/GoogleContainerTools/distroless
- Eclipse Temurin Docker Official Image — https://hub.docker.com/_/eclipse-temurin
- Spring Boot 4.2: Dockerfiles — https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/dockerfiles.html
- Spring Boot 4.2: Efficient Container Images — https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/efficient-images.html
- Spring Boot 4.2: Cloud Native Buildpacks — https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/cloud-native-buildpacks.html
- Spring Boot 4.2: AOT Cache — https://docs.spring.io/spring-boot/4.2/reference/packaging/aot-cache.html
- Spring Boot 4.2: Cloud Deployment — https://docs.spring.io/spring-boot/4.2/how-to/deployment/cloud.html
- Spring Boot 4.2: SpringApplication — https://docs.spring.io/spring-boot/4.2/reference/features/spring-application.html
- Spring Boot 4.2: Actuator Endpoints — https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html
- Research packet — `sources/excerpts/12-docker-for-java.md`

## 12. Changelog

- 2026-12-26: verified against Docker, OCI, Temurin, distroless, and Spring Boot 4.2 official documentation; lab `code/java-build-delivery/` built and tested on Java 27 (40 tests total, 5 Dockerfile tests).
