---
chapter: 12.docker-for-java
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Containerizing Java Applications

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Multi-stage builds use multiple `FROM` stages and `COPY --from`; unchanged layers are reused from the build cache | Docker Docs: Multi-stage Builds, Build Cache | yes | Confirmed |
| 2 | OCI image consists of manifest, config, and layers addressed by content digests | OCI Image Format Specification | yes | Confirmed |
| 3 | Spring Boot 4.2 Dockerfiles guide extracts layers with `java -Djarmode=tools -jar application.jar extract --layers --destination extracted`, copies `dependencies`, `spring-boot-loader`, `snapshot-dependencies`, `application`, and starts `ENTRYPOINT ["java", "-jar", "application.jar"]` | Spring Boot 4.2: Dockerfiles | yes, after correction | Verifier found the 4.2 guide uses `java -jar application.jar`; corrected the Dockerfile, audit, tests, packet, and chapter |
| 4 | Temurin tags `27-jdk-resolute` and `27-jre-resolute` exist | docker-library official-images metadata | yes | Java 27.0.1.1_4 tags confirmed |
| 5 | Distroless Java images are java17/java21/java25-debian13, with no Java 27 image at verification | GoogleContainerTools Distroless | yes | Confirmed |
| 6 | Spring Boot graceful shutdown uses `server.shutdown=graceful` and `spring.lifecycle.timeout-per-shutdown-phase`; probes are `/actuator/health/liveness` and `/actuator/health/readiness`; readiness returns 503 `OUT_OF_SERVICE` on `REFUSING_TRAFFIC` | Spring Boot 4.2 reference docs | yes | Graceful shutdown is the default in current Boot; the lab sets it explicitly; probe property name is current |
| 7 | BuildKit generates SBOM and provenance attestations (`sbom: true`, `provenance: mode=max`) | Docker Docs: BuildKit and attestations | yes | Attestations persist when pushed to a registry or with containerd image store; lab workflow pushes |
| 8 | `bootBuildImage` builds an OCI image with Cloud Native Buildpacks; the two 4.2 container-images URLs resolve | Spring Boot 4.2: Cloud Native Buildpacks and Efficient Container Images | yes | Corrected URLs to `reference/packaging/container-images/...` |
| 9 | Spring Boot 4.2 AOT cache is a JVM startup feature separate from native image | Spring Boot 4.2: AOT Cache | yes | Java 25+ AOT cache; distinct from native image |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml`: Java 27, Spring Boot 4.2.1.
- [x] Temurin 27 tags verified; distroless Java 27 absence documented rather than assumed.
- [x] The lab's Temurin 27 runtime is an explicit Java 27 choice; the Boot guide example uses a Liberica JRE 25-cds image, and the chapter does not claim the guide mandates Temurin.

## Code checks

- [x] `code/java-build-delivery/delivery/Dockerfile` is aligned with the corrected Boot 4.2 guide entrypoint: `ENTRYPOINT ["java", "-jar", "application.jar"]`.
- [x] `cd code/java-build-delivery && ./gradlew --no-daemon test build` — 40 tests, 0 failures after the Dockerfile/audit/test correction.
- [x] `DockerfileAuditTest` (5 tests) checks the Dockerfile hardening, `.dockerignore`, insecure Dockerfile findings, and memory plan; `SpringBootProbesIntegrationTest` (3 tests) checks real liveness/readiness behavior.

## Findings

1. [blocking, fixed] The first draft used `JarLauncher` as the entrypoint after layer extraction. The Spring Boot 4.2 Dockerfiles guide documents `ENTRYPOINT ["java", "-jar", "application.jar"]`. Fixed the Dockerfile, `DockerfileAudit`, `DockerfileAuditTest`, packet, and chapter; tests pass again.
2. [minor, fixed] The first draft cited `reference/packaging/efficient-images.html` and `reference/packaging/cloud-native-buildpacks.html`, which returned 404. Updated to `reference/packaging/container-images/efficient-images.html` and `.../cloud-native-buildpacks.html`; both return 200.
3. [minor, noted] The `/4.2/` documentation site displays a 4.2.0-M2 development banner; Spring Boot 4.2.1 pin comes from Maven Central metadata and the lab resolution, not from the banner. The verifier could not confirm 4.2.1 GA from the rendered docs page.
4. [minor, noted] Verifier had web access only and could not read local files; local checks confirm the chapter, packet, and artifacts now match the corrected source claims.

## Verdict

pass — all claim groups match primary Docker, OCI, Temurin, distroless, and Spring Boot 4.2 sources after correcting the entrypoint and container-images URLs. Chapter is verified with `verified_at: 2026-12-26`.
