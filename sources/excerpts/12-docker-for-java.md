---
id: packet.12.docker-for-java
chapter: 12.docker-for-java
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Containerizing Java Applications

## Official excerpts (accessed 2026-12-26)

- Docker Docs: Multi-stage Builds — https://docs.docker.com/build/building/multi-stage/
  - A multi-stage build uses multiple `FROM` instructions; each stage can copy files from an earlier stage with `COPY --from=<stage>`.
  - Multi-stage builds let the build stage keep compilers and build tools while the final stage contains only the runtime files needed to run the application.
- Docker Docs: Build Cache — https://docs.docker.com/build/cache/
  - Docker builds cache layers and reuses them when the instruction and its inputs are unchanged; cache invalidation follows changed layers and their descendants.
  - BuildKit supports cache export and import, cache mounts, and explicit cache configuration for CI.
- Docker Docs: BuildKit — https://docs.docker.com/build/buildkit/
  - BuildKit is the modern Docker build engine with parallel build steps, better cache management, and support for build checks, SBOM, and provenance attestations.
- Docker Docs: Engine Security — https://docs.docker.com/engine/security/
  - Containers share the host kernel; Docker uses namespaces, cgroups, capabilities, and security profiles to isolate processes.
  - Running as a non-root user, dropping capabilities, and using read-only filesystems reduce the impact of a container compromise.
- OCI Image Format Specification — https://github.com/opencontainers/image-spec/blob/main/spec.md
  - An OCI image is composed of a manifest, an image configuration, and a set of layers; content is addressed by digests.
  - A digest such as `sha256:<hex>` identifies exact image content and is the immutable reference for deployment.
- Spring Boot 4.2: Dockerfiles — https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/dockerfiles.html
  - A multi-stage Dockerfile can extract Spring Boot layers with `java -Djarmode=tools -jar application.jar extract --layers --destination extracted`.
  - The runtime stage copies the extracted `dependencies`, `spring-boot-loader`, `snapshot-dependencies`, and `application` directories, then starts the extracted thin jar with `ENTRYPOINT ["java", "-jar", "application.jar"]`.
- Spring Boot 4.2: Efficient Container Images — https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/efficient-images.html
  - Layered jars separate dependencies and application classes so image rebuilds reuse cached dependency layers; Spring Boot also documents CDS/AOT cache options for faster startup.
- Spring Boot 4.2: Cloud Native Buildpacks — https://docs.spring.io/spring-boot/4.2/reference/packaging/container-images/cloud-native-buildpacks.html
  - The `bootBuildImage` task builds an OCI image with Cloud Native Buildpacks without a Dockerfile; the image can be customized with builder, run image, and environment settings.
- Spring Boot 4.2: AOT Cache — https://docs.spring.io/spring-boot/4.2/reference/packaging/aot-cache.html
  - Spring Boot 4.2 supports an AOT cache that combines AOT processing and CDS to improve startup; it requires a training run and is a packaging option distinct from a native image.
- Spring Boot 4.2: Cloud Deployment — https://docs.spring.io/spring-boot/4.2/how-to/deployment/cloud.html
  - For container platforms, Spring Boot recommends container images, externalized configuration, and Actuator health probes; the graceful shutdown setting `server.shutdown=graceful` is covered in the reference documentation.
- Spring Boot 4.2: SpringApplication — https://docs.spring.io/spring-boot/4.2/reference/features/spring-application.html
  - Spring Boot registers a shutdown hook and supports graceful shutdown; `server.shutdown=graceful` and `spring.lifecycle.timeout-per-shutdown-phase` control the drain of active requests.
- Spring Boot 4.2: Actuator Endpoints — https://docs.spring.io/spring-boot/4.2/reference/actuator/endpoints.html
  - Health groups expose liveness and readiness endpoints when Kubernetes probes are enabled; the readiness endpoint reports `OUT_OF_SERVICE` with HTTP 503 when the application publishes `ReadinessState.REFUSING_TRAFFIC`.
- GoogleContainerTools Distroless — https://github.com/GoogleContainerTools/distroless
  - Distroless images contain only application runtime dependencies and no shell or package manager, reducing the attack surface; Java images are published for selected JDK releases (java17, java21, java25 at verification, with no Java 27 distroless image).
- Eclipse Temurin Docker Official Image — https://hub.docker.com/_/eclipse-temurin
  - Temurin publishes JDK and JRE OCI images by Java release; the lab uses `eclipse-temurin:27-jdk-resolute` for the build stage and `eclipse-temurin:27-jre-resolute` for the runtime stage.

## Books (in-scope locators)

- *Docker Deep Dive*: images, layers, containers, namespaces/cgroups, registries, image security, and multi-stage builds.
- *Continuous Delivery*: packaging artifacts, deployment pipeline, environment consistency, and immutability.
- *Cloud Native Spring in Action*: containerizing Spring Boot services, Kubernetes deployment, configuration, and graceful shutdown.

## Lab evidence (`code/java-build-delivery/`, 2026-12-26)

- `delivery/Dockerfile` is a multi-stage Temurin 27 build: layer extraction in the builder stage, JRE runtime stage, non-root UID/GID `10001:10001`, `java -jar application.jar`, `-XX:MaxRAMPercentage=75`, and `-XX:+ExitOnOutOfMemoryError`.
- `delivery/.dockerignore` excludes `.git`, `.env`, `.gradle`, source and delivery files while keeping the built boot jar.
- `container.DockerfileAudit` and `container.ContainerMemoryPlan` validate Dockerfile hardening and container heap headroom.
- `container.DockerfileAuditTest` (5 tests) validates the lab Dockerfile, `.dockerignore`, insecure Dockerfile findings, and memory-plan validation.
- `SpringBootProbesIntegrationTest` (3 tests) runs the real Boot application and verifies liveness/readiness 200, readiness 503/OUT_OF_SERVICE on `REFUSING_TRAFFIC` followed by recovery, and the delivery status endpoint.
