# Session: Volume 12 Build & Delivery verification batch

Date: 2026-12-26
Branch: `phase-0-foundation`
Scope: Volume 12 Build & Delivery chapters 01–06, lab, packets, independent verification, bookkeeping, local commit.

## Completed

- Lab: new `code/java-build-delivery/` Gradle module on Java 27 and Spring Boot 4.2.1 with Spring Web MVC, Actuator, GraalVM runtime hints, and SnakeYAML for Kubernetes manifest parsing.
  - `build`: `VersionCatalog` parses `gradle/libs.versions.toml`; `BuildPolicy` validates Java 27, Spring Boot 4.2.1, Gradle wrapper 9.9.4 checksum/URL validation, configuration cache, build cache, parallelism, and rejects dynamic dependency versions.
  - `container`: `DockerfileAudit` validates multi-stage extraction, `java -jar application.jar` entrypoint, non-root user, pinned base images, exec-form entrypoint, heap percentage, OOM exit, and secret-like `ARG`/`ENV`; `ContainerMemoryPlan` checks heap headroom.
  - `kubernetes`: `ManifestAudit` validates Deployment hardening, probes, resources, rolling update, PDB/HPA selector alignment, and NetworkPolicy allow flows.
  - `pipeline`: `PipelineAudit` validates SHA-pinned actions, least privilege, OIDC, SBOM/provenance, digest promotion, production environment, and no long-lived AWS keys; `DoraMetrics` computes five DORA metrics; `SlsaAssessment` maps SLSA Build L0–L3.
  - `aws`: `AwsComputeAdvisor`, `IamPolicyAudit`, `AwsCostModel`, `AdrDocument`.
  - `nativeimage`: `NativeImageAdvisor`; `DeliveryRuntimeHints` registers reflection, resource, and JDK proxy hints.
  - Artifacts: `delivery/Dockerfile`, `delivery/.dockerignore`, 11 Kubernetes YAML files, `delivery/pipeline/ci.yml`, `supply-chain-policy.md`, `delivery/gradle/build-policy.md`, `delivery/aws/{architecture.md,iam-policy.json,cost-model.md,portability-adr.md}`, `delivery/native/decision.md`.
  - Tests (40 total): `BuildPolicyTest` (6), `DockerfileAuditTest` (5), `KubernetesManifestTest` (6), `SpringBootProbesIntegrationTest` (3), `PipelineSecurityTest` (4), `DoraMetricsTest` (2), `SlsaAssessmentTest` (2), `AwsArtifactsTest` (4), `AwsLogicTest` (4), `NativeImageHintsTest` (4).
  - `./gradlew --no-daemon test build` passed (40 tests, 0 failures); configuration cache entry reused.
- Packets: `sources/excerpts/12-gradle-kotlin-dsl.md`, `12-docker-for-java.md`, `12-kubernetes-for-backend.md`, `12-ci-cd-and-supply-chain.md`, `12-cloud-strategy-aws.md`, `12-graalvm-native-images.md`.
- Chapters verified (2026-12-26): `book/12-build-delivery/01`–`06`.
- Verification records: `meta/verifications/12-*.md`.
- Independent fresh-context `researcher-web` checks returned PASS for all six chapters. Applied corrections:
  - Docker chapter: changed entrypoint to `java -jar application.jar` per Spring Boot 4.2 Dockerfiles guide (removed `JarLauncher`), and corrected two Boot `container-images` doc URLs.
  - Gradle chapter: corrected dependency-verification doc URL to `userguide/securing_dependencies.html` and bootstrap command to `./gradlew --write-verification-metadata sha256`.
  - GraalVM chapter: named the `org.springframework.boot.aot` plugin for `processAot`/`processTestAot` and used the `-Dspring.aot.enabled=true` system property.
  - Verifier noted Boot 4.2 `/4.2/` docs show a 4.2.0-M2 banner; Spring Boot 4.2.1 is pinned from Maven Central metadata and resolved by the lab.
- Versions registry extended to 52 rows: refreshed `gradle` 9.9.4; added `kubernetes` 1.38.0, `slsa` 1.2, `cyclonedx` 1.7, and `graalvm` 25.6.5.1. Official sources extended to 419 entries with 64 Volume 12 build/delivery entries.
- Script test fixture: `tests/test_verify_kb.py` frozen `TODAY` moved from 2026-12-23 to 2026-12-26 so the real KB passes with current verification dates; the future-date fixture moved to 2026-12-28. Assertions are unchanged.
- Bookkeeping: `book/index.md` (71 verified / 14 outline), `book/12-build-delivery/README.md`, `book/12-build-delivery/index.md`, `meta/coverage-matrix.md`, `meta/STATE.md`, `meta/sessions/NEXT-SESSION.md`, `README.md`.

## Gates observed

- `python3 scripts/verify_kb.py`: 85 chapters, 71 verified / 14 outline, 0 errors.
- `python3 scripts/verify_sources.py`: 52 version rows, 419 official sources valid.
- `python3 -m unittest discover -s tests -v`: 70 tests OK.
- `.venv/bin/zensical build`: OK.
- `cd code/java-build-delivery && ./gradlew --no-daemon test build`: 40 tests, 0 failures.
- `git diff --check`: OK.

## Notes

- Lab runs without Docker, Kubernetes, AWS, or GraalVM native-image. It statically audits Dockerfile/CI/Kubernetes/cloud artifacts, runs a real Spring Boot server for probes/readiness/graceful shutdown, and tests runtime hints on the JVM.
- No AWS resources were created and no cloud spend occurred.
- No native image was compiled; GraalVM 25 is the current verified distribution and no GraalVM JDK 27 distribution was listed at verification.
- The sample CI deploy step uses an `echo` digest-promotion placeholder and does not mutate a cluster.
- Next batch: remaining 14 outlines.
