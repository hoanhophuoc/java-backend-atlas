---
chapter: 12.gradle-kotlin-dsl
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Gradle Kotlin DSL and Dependency Management

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Gradle current release is 9.9.4 | services.gradle.org/versions/current | yes | Endpoint returned version 9.9.4 |
| 2 | Kotlin DSL uses `*.gradle.kts`, is statically typed, and provides type-safe accessors | Gradle 9.9.4 Kotlin DSL Primer | yes | Accessors generated for plugins applied via `plugins {}` |
| 3 | Version catalog is `gradle/libs.versions.toml` with `[versions]`, `[libraries]`, `[bundles]`, `[plugins]` and generated `libs` accessors | Gradle 9.9.4 Version Catalogs | yes | Exact sections confirmed |
| 4 | `java.toolchain.languageVersion` selects the JDK independently of the Gradle runtime; auto-download needs a configured toolchain repository | Gradle 9.9.4 Toolchains | yes | Confirmed |
| 5 | Configuration cache stores the task graph/configured state, is enabled by `org.gradle.configuration-cache=true`, and forbids `Project` access at execution | Gradle 9.9.4 Configuration Cache | yes | Hard failure for Project access at execution |
| 6 | Build cache is enabled by `org.gradle.caching=true` | Gradle 9.9.4 Build Cache | yes | Confirmed |
| 7 | Dependency verification uses `gradle/verification-metadata.xml` and checks checksums or signatures | Gradle 9.9.4 Securing Dependencies | yes | Canonical page is `securing_dependencies.html`; command updated to `./gradlew --write-verification-metadata sha256` |
| 8 | Spring Boot 4.2 Gradle plugin provides `bootJar`, `bootWar`, `bootBuildImage`, `bootRun`, and supports dependency management via `io.spring.dependency-management` or a Gradle platform BOM | Spring Boot 4.2 Gradle Plugin and Managing Dependencies | yes | Lab uses the platform BOM; plugin 4.2.1 requires Gradle 8.14+ or 9.x and works with configuration cache |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml`: Gradle 9.9.4, Spring Boot 4.2.1, Java 27.
- [x] Configuration-cache wording reflects Gradle 9.9.4 current behavior; the chapter does not call it experimental.
- [x] Dependency-managed libraries come from the Spring Boot 4.2.1 BOM; no unmanaged version drift in the lab catalog.

## Code checks

- [x] Snippets correspond to `code/java-build-delivery/gradle/libs.versions.toml`, `build.gradle.kts`, `gradle.properties`, and `gradle/wrapper/gradle-wrapper.properties`.
- [x] `cd code/java-build-delivery && ./gradlew --no-daemon test build` — 40 tests, 0 failures; configuration cache entry stored/reused.
- [x] `BuildPolicyTest` (6 tests) covers catalog versions, wrapper checksum/URL validation, cache properties, build script aliases/toolchain, and dynamic-version rejection.

## Findings

1. [minor, applied] The canonical Gradle 9.9.4 page for dependency verification is `userguide/securing_dependencies.html`. Updated the packet, chapter, registry entry, and lab build policy URL to that page. Updated the bootstrap command to `./gradlew --write-verification-metadata sha256`.
2. [minor, noted] The verifier had web access only and did not read local chapter files; it verified the enumerated claims. Local checks confirm the chapter matches the packet and lab.

## Verdict

pass — all eight claim groups match primary Gradle and Spring Boot 4.2 documentation; URL and command precision fixes were applied. Chapter is verified with `verified_at: 2026-12-26`.
