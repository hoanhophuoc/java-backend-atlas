---
id: 12.gradle-kotlin-dsl
title: Gradle Kotlin DSL and Dependency Management
part: 12-build-delivery
chapter: 1
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  gradle: 9.9.4
sources: []
prerequisites: []
related: []
tags:
- gradle
- build
---

# Gradle Kotlin DSL and Dependency Management

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** the build defines reproducibility, dependency safety, and developer feedback; ad-hoc Groovy builds and version sprawl cause slow, flaky CI and supply-chain risk.
- **Mental model:** Gradle build = settings/plugins → project model (extensions/tasks) → dependency resolution (BOM/platforms/configurations) → task graph/inputs/outputs → build cache/CI.
- **Learning outcomes:** write Kotlin DSL builds; use version catalogs/BOM/plugin management; configure toolchains/Java 25; optimize caching/parallelism; publish/verify artifacts.
- **Prerequisites / artifact:** Java/Gradle basics; lab with multi-module Kotlin DSL build, version catalog, toolchain, and CI build scan/cache.

## 2. How it works (deep dive)

- Gradle model: settings.gradle.kts, build.gradle.kts, plugins, extensions, tasks/inputs/outputs, configuration vs execution phase, configuration cache, task graph.
- Kotlin DSL: type-safe accessors, `plugins {}`/`dependencies {}`/tasks registration, lazy providers, convention plugins in `buildSrc`/included builds, Gradle version alignment.
- Dependency management: configurations (`implementation`/`api`/`runtimeOnly`/`testImplementation`/`annotationProcessor`), BOMs/Spring Boot dependency management plugin, version catalogs (`libs.versions.toml`), constraints/exclusions, conflict resolution, rich versions.
- Toolchains/Java 25/Spring Boot 4.2 plugin: `java.toolchain`, Kotlin/JVM target alignment, compiler args, `bootJar`/`bootBuildImage`, layered jars, native/AOT hooks.
- Multi-module builds: project structure, common conventions, avoiding circular deps, build ordering, parallel/isolated projects.
- Performance: build cache, configuration cache, incremental builds, parallel execution, remote cache, avoidance of unnecessary tasks; Gradle daemon/JVM memory CI.
- Reproducibility/verification: dependency locking, checksums/signatures, dependency verification, scanning/licenses, reproducible archives, wrapper + CI pinned Gradle version.
- Publishing/consuming: `maven-publish`, metadata, sources/javadoc jars, repositories/credentials, snapshot/immutable tags.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Gradle wrapper pinned, Kotlin DSL, Spring Boot Gradle plugin 4.2.1, Java toolchain 25, `libs.versions.toml`; configuration/build cache.
- **Guided labs:** multi-module build with catalog; shared convention plugin; toolchain 25 + Boot plugin; build cache/config cache timing comparison; dependency verification/lock demo.
- **Best practices:** pin wrapper/plugins/toolchains; use catalogs/BOM; lazy task inputs; caching/CI; lock/verify dependencies; keep build logic small and tested.
- **Code module (planned):** `code/java-gradle-kotlin-dsl/` — not written.

## 4. What changed, deprecated, or removed

- Gradle version features/deprecations (configuration cache/isolated projects), Spring Boot 4.2 Gradle plugin changes, Java 25 toolchain support; verify docs.
- Deprecated Gradle DSL/APIs and Boot plugin tasks; verify migration.
- Kotlin DSL/version catalog syntax changes relevant to pinned Gradle.

## 5. Alternatives and trade-offs

- **Kotlin DSL vs Groovy DSL:** Kotlin gives type safety/IDE support; Groovy is terse/dynamic/legacy; prefer Kotlin for new builds.
- **Gradle vs Maven:** Gradle is flexible/fast/incremental; Maven is convention-driven/simple; pick by team/ecosystem.
- **BOM/platform vs explicit versions:** BOM aligns versions centrally; explicit versions give control but risk conflicts.
- **Version catalog vs properties/extra:** catalog has IDE completion/centralized types; properties are simpler but untyped.
- **Convention plugins vs copy-paste build logic:** plugins reduce drift/testable; copy-paste is faster for tiny repos.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| New build logic | Kotlin DSL + version catalog | Groovy copy-paste/loose versions |
| Version alignment | Spring Boot BOM/platform | Random pinned versions |
| Multi-module conventions | Convention plugin/build-logic | Copy-pasted config per module |
| CI speed | Config/build cache + parallel + caching | Rebuilding everything every job |
| Supply-chain safety | Wrapper pin + dependency verification/lock | Unpinned dynamic versions |

## 7. Production checklist

- [ ] Gradle wrapper/plugins/toolchains pinned; Java 25 configured.
- [ ] Dependencies via BOM/catalog/constraints; locks/verification where needed.
- [ ] Build cache/config cache/CI parallelization tested.
- [ ] Reproducible archive/JAR metadata and publishing rules configured.
- [ ] Build scans/logs and failure diagnostics available in CI.

## 8. Pitfalls

1. **Configuration cache incompatibility** — custom code uses `project` at execution; use providers/lazy APIs.
2. **Dynamic versions/unpinned plugins** — non-reproducible/supply-chain risk; pin versions/checksums.
3. **Toolchain mismatch** — compiling/tests on different JDK; configure toolchains and CI JDK.
4. **Slow CI from cache misconfig** — no remote cache/build cache; fix inputs and cache.
5. **Build logic sprawl** — duplicated per-module config; use convention plugins.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** multi-module Kotlin DSL build with catalog/convention plugin/toolchain 25; successful build/test; caching timing; dependency verification/lock evidence.
- **Evidence required at verification:** Gradle build/test output, cache/scan evidence, and pinned Gradle/Boot docs.

## 10. Self-check

1. What happens in Gradle configuration vs execution phase?
2. How do BOMs and version catalogs differ?
3. How do you share build logic across modules?
4. Which settings make a Gradle build reproducible and cacheable?

## 11. Sources

- **Target official sources:** Gradle user guide/release notes (Kotlin DSL, catalogs, toolchains, caching), Spring Boot 4.2 Gradle plugin docs, Java 25 toolchain docs.
- **Volume books:** Gradle in Action; Building and Testing with Gradle; Continuous Delivery.
- **Packet plan:** create `sources/excerpts/12-gradle-kotlin-dsl.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
