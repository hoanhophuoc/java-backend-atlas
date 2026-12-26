---
id: 12.gradle-kotlin-dsl
title: Gradle Kotlin DSL and Dependency Management
part: 12-build-delivery
chapter: 1
level: middle
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  gradle: "9.9.4"
  spring-boot: "4.2.1"
sources:
  - id: gradle-kotlin-dsl
    type: official
    locator: "Gradle 9.9.4: Kotlin DSL Primer"
    url: "https://docs.gradle.org/9.9.4/userguide/kotlin_dsl.html"
  - id: gradle-version-catalogs
    type: official
    locator: "Gradle 9.9.4: Version Catalogs"
    url: "https://docs.gradle.org/9.9.4/userguide/version_catalogs.html"
  - id: gradle-toolchains
    type: official
    locator: "Gradle 9.9.4: Toolchains for JVM Projects"
    url: "https://docs.gradle.org/9.9.4/userguide/toolchains.html"
  - id: gradle-configuration-cache
    type: official
    locator: "Gradle 9.9.4: Configuration Cache"
    url: "https://docs.gradle.org/9.9.4/userguide/configuration_cache.html"
  - id: gradle-build-cache
    type: official
    locator: "Gradle 9.9.4: Build Cache"
    url: "https://docs.gradle.org/9.9.4/userguide/build_cache.html"
  - id: gradle-dependency-verification
    type: official
    locator: "Gradle 9.9.4: Securing Dependencies"
    url: "https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html"
  - id: gradle-current
    type: official
    locator: "Gradle: Current Version"
    url: "https://services.gradle.org/versions/current"
  - id: spring-boot-gradle-plugin
    type: official
    locator: "Spring Boot 4.2: Gradle Plugin"
    url: "https://docs.spring.io/spring-boot/4.2/gradle-plugin/index.html"
  - id: spring-boot-managing-dependencies
    type: official
    locator: "Spring Boot 4.2: Managing Dependencies"
    url: "https://docs.spring.io/spring-boot/4.2/gradle-plugin/managing-dependencies.html"
  - id: packet-12-gradle-kotlin-dsl
    type: internal
    locator: "sources/excerpts/12-gradle-kotlin-dsl.md"
prerequisites: []
related:
  - 12.docker-for-java
  - 12.ci-cd-and-supply-chain
tags:
  - gradle
  - kotlin-dsl
  - build
  - dependency-management
  - toolchains
---

# Gradle Kotlin DSL and Dependency Management

> **TL;DR.** Treat the build as production code. Pin Gradle 9.9.4 with the wrapper, declare plugins and dependencies in a Kotlin DSL build backed by `gradle/libs.versions.toml`, use the Spring Boot 4.2.1 BOM to align managed versions, compile and test with a Java 27 toolchain, and enable the configuration cache, build cache, and dependency verification [Gradle: Kotlin DSL Primer](https://docs.gradle.org/9.9.4/userguide/kotlin_dsl.html), [Gradle: Version Catalogs](https://docs.gradle.org/9.9.4/userguide/version_catalogs.html), [Spring Boot 4.2: Managing Dependencies](https://docs.spring.io/spring-boot/4.2/gradle-plugin/managing-dependencies.html). The build is a delivery interface: if it is slow, non-reproducible, or untrusted, every downstream stage inherits the problem.

## 1. Why it matters / mental model

A backend build does more than compile Java files. It selects the Gradle runtime, resolves and verifies plugins and libraries, chooses the JDK, defines task inputs and outputs, produces the executable jar or container image, and decides what CI can cache or trust. A build that uses unpinned versions or undeclared inputs gives different results on a laptop, a pull request runner, and a release runner. A build that reads mutable global state at execution time cannot use the configuration cache. A build that trusts every downloaded jar cannot support supply-chain verification.

The mental model has five layers:

1. **Bootstrap:** the Gradle wrapper chooses the exact Gradle distribution and verifies its checksum; `settings.gradle.kts` defines the build.
2. **Model:** plugins extend the project model with extensions, configurations, and tasks; Kotlin DSL gives these APIs static types [Gradle: Kotlin DSL Primer](https://docs.gradle.org/9.9.4/userguide/kotlin_dsl.html).
3. **Resolution:** version catalogs declare coordinates, BOMs and platforms align managed versions, and configurations select which dependencies belong on compile, runtime, and test classpaths [Gradle: Version Catalogs](https://docs.gradle.org/9.9.4/userguide/version_catalogs.html), [Spring Boot 4.2: Managing Dependencies](https://docs.spring.io/spring-boot/4.2/gradle-plugin/managing-dependencies.html).
4. **Execution:** Gradle builds a task graph, runs tasks whose inputs changed, and can reuse task outputs from the local or remote build cache [Gradle: Build Cache](https://docs.gradle.org/9.9.4/userguide/build_cache.html).
5. **Trust:** the wrapper checksum, dependency verification metadata, code review, and CI permissions decide which code and artifacts enter the build [Gradle: Securing Dependencies](https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html).

Learning outcomes:

- write type-safe Kotlin DSL build scripts and keep build logic lazy;
- centralize plugin and library versions in a version catalog and align libraries with a BOM;
- configure a Java 27 toolchain and the Spring Boot 4.2.1 Gradle plugin;
- enable and diagnose the configuration cache and build cache;
- verify dependency checksums and publish artifacts intentionally;
- recognize when build logic should become a convention plugin.

## 2. How it works (deep dive)

### Settings, projects, and the Kotlin DSL

`settings.gradle.kts` is the entry point: it declares the root project, included builds, plugin management, and dependency resolution management. `build.gradle.kts` configures a project through plugins, extensions, configurations, and tasks. In the Kotlin DSL, scripts are statically typed Kotlin code; the IDE can complete Gradle APIs, and Gradle generates type-safe accessors for extensions, configurations, and publications declared by plugins [Gradle 9.9.4: Kotlin DSL Primer](https://docs.gradle.org/9.9.4/userguide/kotlin_dsl.html).

Use the `plugins {}` block for plugin resolution, `dependencies {}` for configurations, and `tasks.register(...)` for lazy task creation. Lazy registration avoids configuring tasks that are not needed for the requested build. Inside task actions, use providers and task outputs instead of reading `project` state; this is the main compatibility rule for the configuration cache [Gradle 9.9.4: Configuration Cache](https://docs.gradle.org/9.9.4/userguide/configuration_cache.html).

### Version catalogs

A version catalog is a `gradle/libs.versions.toml` file with four tables: `[versions]`, `[libraries]`, `[bundles]`, and `[plugins]` [Gradle 9.9.4: Version Catalogs](https://docs.gradle.org/9.9.4/userguide/version_catalogs.html). Gradle imports the catalog automatically and exposes generated type-safe `libs` accessors. The lab catalog pins Java 27, Spring Boot 4.2.1, and the Spring Boot plugin:

```toml
[versions]
java = "27"
spring-boot = "4.2.1"

[libraries]
spring-boot-bom = { module = "org.springframework.boot:spring-boot-dependencies", version.ref = "spring-boot" }
spring-boot-webmvc = { module = "org.springframework.boot:spring-boot-starter-webmvc" }
spring-boot-actuator = { module = "org.springframework.boot:spring-boot-starter-actuator" }
spring-boot-test = { module = "org.springframework.boot:spring-boot-starter-test" }
spring-boot-webmvc-test = { module = "org.springframework.boot:spring-boot-starter-webmvc-test" }

[plugins]
spring-boot = { id = "org.springframework.boot", version.ref = "spring-boot" }
```

The catalog is a declaration source, not a version manager by itself. A library without a version is valid only if a BOM, platform, or constraint supplies it; otherwise resolution fails.

### BOMs, platforms, and configurations

The Spring Boot plugin can manage versions through the `io.spring.dependency-management` plugin or through a Gradle `platform` dependency on `spring-boot-dependencies` [Spring Boot 4.2: Managing Dependencies](https://docs.spring.io/spring-boot/4.2/gradle-plugin/managing-dependencies.html). The lab uses the platform style:

```kotlin
plugins {
    java
    alias(libs.plugins.spring.boot)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get().toInt())
    }
}

dependencies {
    implementation(platform(libs.spring.boot.bom))
    implementation(libs.spring.boot.webmvc)
    implementation(libs.spring.boot.actuator)
    testImplementation(libs.spring.boot.test)
    testImplementation(libs.spring.boot.webmvc.test)
}
```

Configurations separate concerns: `implementation` is internal compile/runtime, `api` is exposed to consumers of a library, `runtimeOnly` is runtime-only, `testImplementation` is test compile/runtime, and `annotationProcessor` is compile-time annotation processing. Prefer `implementation` unless a type from the dependency appears in a public API; that limits recompilation and accidental coupling.

BOMs align a family of libraries so the Spring Boot 4.2.1 BOM chooses compatible Spring Framework, Jackson, Micrometer, and test library versions. Explicit versions are still appropriate when a library is outside the BOM or when a deliberate upgrade is evaluated, but every override is a compatibility decision that needs a test.

### Toolchains and Java 27

A Gradle toolchain is a set of tools, such as a JDK, used to execute tasks. Declaring `java.toolchain.languageVersion = JavaLanguageVersion.of(27)` lets the build select a Java 27 JDK even if the Gradle daemon itself runs on another JDK [Gradle 9.9.4: Toolchains for JVM Projects](https://docs.gradle.org/9.9.4/userguide/toolchains.html). Gradle detects locally installed JDKs; automatic download requires configuring a toolchain repository plugin. In CI, install Temurin 27 and let the toolchain select it, or let Gradle resolve from a configured toolchain repository.

A toolchain keeps compile, test, and Javadoc on the same JDK. Mixing a Java 27 compiler with a Java 25 test runtime can hide or create failures; the toolchain declaration makes the intent explicit and testable.

### Wrapper, caching, and execution performance

The wrapper is the build entry point. The lab pins `distributionUrl` to `gradle-9.9.4-bin.zip`, adds the SHA-256 checksum in `distributionSha256Sum`, and keeps `validateDistributionUrl=true`. Running `./gradlew` then downloads the expected distribution and rejects a mismatched download. This matters for reproducibility and for CI runners that cache Gradle distributions.

Two caches solve different problems:

- **Configuration cache** caches the configuration phase result and the task graph, so later builds skip configuration when inputs are unchanged. Enable it with `org.gradle.configuration-cache=true`; expect configuration-cache problems from tasks that capture `Project`, `Task`, or build listeners in execution actions [Gradle 9.9.4: Configuration Cache](https://docs.gradle.org/9.9.4/userguide/configuration_cache.html).
- **Build cache** caches task outputs keyed by declared inputs and reuses them locally or remotely. Enable it with `org.gradle.caching=true`; it only works correctly when tasks declare inputs and outputs accurately [Gradle 9.9.4: Build Cache](https://docs.gradle.org/9.9.4/userguide/build_cache.html).

The lab also enables `org.gradle.parallel=true`. Parallelism runs independent tasks in separate projects concurrently; it helps multi-module builds but does not replace correct task wiring or caching.

### Dependency verification, locking, and publishing

Dependency verification checks artifacts against checksums or signatures in `gradle/verification-metadata.xml` and fails the build on a mismatch [Gradle 9.9.4: Securing Dependencies](https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html). Generate a starting file with `./gradlew --write-verification-metadata sha256`, review the diff, and commit the metadata. When a dependency changes, update the metadata in the same pull request as the version change.

Dependency locking records resolved versions for configurations that use dynamic or changing versions. In application modules, the stronger rule is to avoid dynamic versions entirely and let the BOM and explicit catalog entries define every version. Verification metadata and the wrapper checksum then form two independent trust checks: one for Gradle itself, one for dependencies.

For library publishing, `maven-publish` declares publications and repositories, and Gradle can attach sources and Javadoc jars. Publish immutable release versions to a release repository, keep snapshots separate, and sign or attest release artifacts in CI rather than on developer machines.

### The Spring Boot Gradle plugin

The Spring Boot Gradle plugin adds tasks such as `bootJar`, `bootWar`, `bootBuildImage`, and `bootRun`, and applies dependency management when configured [Spring Boot 4.2: Gradle Plugin](https://docs.spring.io/spring-boot/4.2/gradle-plugin/index.html). In the lab, `bootJar` produces the executable jar consumed by the container build, and the platform BOM supplies managed dependency versions. Keep the plugin version aligned with the BOM version: both are pinned to 4.2.1 here so plugin behavior and managed libraries come from the same release train.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

The lab at `code/java-build-delivery/` uses the current toolchain without extra build plugins:

- Gradle wrapper 9.9.4 with distribution checksum and URL validation.
- `gradle/libs.versions.toml` for the Java 27, Spring Boot 4.2.1, BOM, starter, and plugin aliases.
- `java.toolchain.languageVersion` set from the catalog version.
- `implementation(platform(libs.spring.boot.bom))` for aligned versions.
- `org.gradle.caching=true`, `org.gradle.configuration-cache=true`, and `org.gradle.parallel=true`.
- Spring Boot plugin `org.springframework.boot` 4.2.1 with `bootJar` and `test`.

Typical local commands:

```bash
cd code/java-build-delivery
./gradlew --no-daemon test build
./gradlew --no-daemon dependencyInsight --dependency spring-boot --configuration runtimeClasspath
```

The first run stores a configuration cache entry; later runs reuse it when the build model and inputs are unchanged. The test command builds the Spring Boot boot jar and runs the full test suite, including a real Spring Boot web server probe test. Keep `--no-daemon` in CI for deterministic process lifecycle and use a daemon locally for iteration.

Modern build hygiene means:

- plugins and libraries are pinned; no `latest`, `+`, or snapshot in application modules;
- toolchain selection is explicit and CI installs the same JDK;
- task actions use lazy providers and declared inputs/outputs;
- caches are enabled and verified on a clean checkout;
- release builds generate and verify dependency metadata;
- build logic that repeats across modules moves into a convention plugin under `build-logic` or an included build, not copy-pasted blocks.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / module | What it provides |
|---|---|---|
| Kotlin DSL | `build.gradle.kts`, `settings.gradle.kts`, `tasks.register` | Statically typed scripts, generated accessors, lazy task registration [Gradle: Kotlin DSL Primer](https://docs.gradle.org/9.9.4/userguide/kotlin_dsl.html) |
| Version catalogs | `gradle/libs.versions.toml`, `libs.*` | Centralized versions, libraries, bundles, and plugin aliases with type-safe accessors [Gradle: Version Catalogs](https://docs.gradle.org/9.9.4/userguide/version_catalogs.html) |
| Toolchains | `java.toolchain.languageVersion` | Build and test with a selected JDK independent of the Gradle runtime [Gradle: Toolchains](https://docs.gradle.org/9.9.4/userguide/toolchains.html) |
| Configuration cache | `org.gradle.configuration-cache=true` | Reuses configuration phase results and task graph [Gradle: Configuration Cache](https://docs.gradle.org/9.9.4/userguide/configuration_cache.html) |
| Build cache | `org.gradle.caching=true` | Reuses task outputs keyed by inputs locally or remotely [Gradle: Build Cache](https://docs.gradle.org/9.9.4/userguide/build_cache.html) |
| Dependency verification | `gradle/verification-metadata.xml` | Checks checksums or signatures before dependencies enter the build [Gradle: Securing Dependencies](https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html) |
| Spring Boot plugin | `org.springframework.boot` 4.2.1, `bootJar`, `bootBuildImage` | Executable jar and container image tasks plus dependency management options [Spring Boot 4.2: Gradle Plugin](https://docs.spring.io/spring-boot/4.2/gradle-plugin/index.html) |
| Platform BOM | `implementation(platform(libs.spring.boot.bom))` | Aligns Spring Boot managed dependency versions [Spring Boot 4.2: Managing Dependencies](https://docs.spring.io/spring-boot/4.2/gradle-plugin/managing-dependencies.html) |

## 5. Alternatives and trade-offs

| Choice | Strengths | Costs / trade-offs |
|---|---|---|
| Kotlin DSL vs Groovy DSL | Static typing, IDE completion, refactoring support | Requires Kotlin syntax knowledge and recompiles script changes; prefer Kotlin DSL for new builds [Gradle: Kotlin DSL Primer](https://docs.gradle.org/9.9.4/userguide/kotlin_dsl.html) |
| Version catalog vs properties | Typed accessors, centralized aliases, plugin support | Extra file and generated accessor names; properties are simpler for one or two values |
| Platform BOM vs explicit versions | One aligned version line for a family | Hides individual version changes; overrides need deliberate review [Spring Boot 4.2: Managing Dependencies](https://docs.spring.io/spring-boot/4.2/gradle-plugin/managing-dependencies.html) |
| Configuration cache on vs off | Large configuration-time savings | Tasks must be compatible; diagnosing incompatible plugins takes work [Gradle: Configuration Cache](https://docs.gradle.org/9.9.4/userguide/configuration_cache.html) |
| Build cache vs clean builds | Skips unchanged task work | Incorrect task input/output declarations create bad cache hits [Gradle: Build Cache](https://docs.gradle.org/9.9.4/userguide/build_cache.html) |
| Gradle vs Maven | Flexible, incremental, Kotlin DSL, strong caching | More build-model choices; Maven is convention-first and simpler for teams that prefer XML [Apache Maven](https://maven.apache.org/download.cgi) |
| Convention plugin vs per-module config | Shared, testable build logic | Noticeable setup cost for small repositories; copy-paste is acceptable for a single module |

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| New Gradle build | Kotlin DSL, wrapper pin, version catalog | Groovy scripts with loose versions |
| Dependency versions | Spring Boot BOM plus catalog aliases | Random explicit versions and dynamic ranges |
| Multi-module shared conventions | Convention plugin in `build-logic` or included build | Copy-pasting the same block into every module |
| Build speed in CI | Configuration cache, build cache, parallel execution, remote cache | Reconfiguring and rebuilding everything on every job |
| Supply-chain safety | Wrapper checksum, dependency verification, code review | Unpinned plugins, untrusted build scripts, unchecked downloads |
| Release artifact | `bootJar` from a clean verified build, immutable version | Rebuilding different artifacts for each environment |
| Publishing a library | `maven-publish` with release repository and staged verification | Overwriting release versions |

## 7. Production checklist

- [ ] Gradle wrapper version, `distributionSha256Sum`, and URL validation are committed and reviewed.
- [ ] `gradle/libs.versions.toml` pins all versions used by the build.
- [ ] Java 27 toolchain is configured and CI installs the same JDK.
- [ ] Spring Boot 4.2.1 plugin and BOM are aligned.
- [ ] Configuration cache, build cache, and parallel execution are enabled and tested on a clean checkout.
- [ ] Task inputs and outputs are declared; no `Project` access in task execution.
- [ ] `gradle/verification-metadata.xml` is committed and updated with dependency changes.
- [ ] No dynamic versions in application modules; release artifacts use immutable versions.
- [ ] Build logic shared by modules lives in convention plugins with tests.
- [ ] CI records build scans or logs and fails on cache or verification problems.

## 8. Pitfalls

1. **Configuration cache incompatibility.** A custom task reads `project.version` in an execution action; the second build fails when the configuration cache is reused. Pass a provider into the task and keep execution logic isolated [Gradle: Configuration Cache](https://docs.gradle.org/9.9.4/userguide/configuration_cache.html).
2. **Dynamic versions.** `1.+`, `latest`, or `SNAPSHOT` dependencies make the same commit resolve differently over time. Pin versions, use the BOM for families, and verify checksums [Gradle: Securing Dependencies](https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html).
3. **Toolchain mismatch.** The compile toolchain is Java 27 but CI runs tests on another JDK. Declare the toolchain and install the matching JDK in every job [Gradle: Toolchains](https://docs.gradle.org/9.9.4/userguide/toolchains.html).
4. **Undeclared task inputs.** A task that reads an external file without declaring it as an input produces stale build-cache hits [Gradle: Build Cache](https://docs.gradle.org/9.9.4/userguide/build_cache.html).
5. **BOM override sprawl.** Several modules override the same managed library to different versions. Centralize the override in the catalog and test the combination.
6. **Unverified plugins.** A plugin is resolved by mutable tag or from an unreviewed repository. Pin plugin versions and apply the same review and verification discipline as application dependencies.
7. **Publishing from a dirty tree.** A release artifact includes uncommitted changes. Publish only from a clean, tagged commit through CI.

## 9. Verified example

Path: `code/java-build-delivery/`.

```bash
cd code/java-build-delivery
./gradlew --no-daemon test build
```

Observed result: build successful with 40 tests and 0 failures on Java 27 and Spring Boot 4.2.1; Gradle 9.9.4 reports that a configuration cache entry was stored. The build produces `build/libs/java-build-delivery-0.1.0.jar`, which the container lab consumes.

Build-specific components and tests:

- `build/BuildPolicy.java` checks catalog versions, wrapper pinning, Gradle properties, and dynamic dependency versions.
- `build/VersionCatalog.java` parses `[versions]` and `[plugins]` from the TOML catalog.
- `build/BuildPolicyTest` (6 tests) verifies Java 27 and Spring Boot 4.2.1 catalog entries, Spring Boot plugin alias, wrapper checksum and URL validation, caching properties, build script aliases and toolchain, and rejection of dynamic versions.
- `gradle/libs.versions.toml`, `build.gradle.kts`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties`, and `delivery/gradle/build-policy.md` are the build artifacts inspected by those tests.
- `SpringBootProbesIntegrationTest` (3 tests) confirms the Spring Boot 4.2.1 plugin and BOM produce a runnable application with working Actuator probe endpoints.

## 10. Self-check

1. What is the difference between the configuration phase and the execution phase, and why does it matter for the configuration cache?
   - Configuration builds the task model; execution runs task actions. The configuration cache reuses the configuration result, so task actions must not depend on live `Project` state.
2. How do a version catalog and a BOM differ?
   - The catalog declares versions, libraries, bundles, and plugin aliases; a BOM/platform supplies aligned versions for managed dependencies. They work together when catalog library entries omit versions supplied by the BOM.
3. Why declare a Java 27 toolchain instead of using whichever JDK runs Gradle?
   - The toolchain pins compile/test/Javadoc to Java 27 regardless of the Gradle runtime, making local and CI behavior consistent.
4. What makes a task safe for the build cache?
   - It declares all inputs and outputs, has no hidden external state, and produces deterministic outputs for the same inputs.
5. How does dependency verification protect a build?
   - It checks downloaded dependencies against committed checksums or signatures and fails the build on mismatch.
6. When should repeated build configuration become a convention plugin?
   - When two or more modules share non-trivial build logic that needs consistency, testing, and a single review point.

## 11. Sources

- Gradle 9.9.4: Kotlin DSL Primer — https://docs.gradle.org/9.9.4/userguide/kotlin_dsl.html
- Gradle 9.9.4: Version Catalogs — https://docs.gradle.org/9.9.4/userguide/version_catalogs.html
- Gradle 9.9.4: Toolchains for JVM Projects — https://docs.gradle.org/9.9.4/userguide/toolchains.html
- Gradle 9.9.4: Configuration Cache — https://docs.gradle.org/9.9.4/userguide/configuration_cache.html
- Gradle 9.9.4: Build Cache — https://docs.gradle.org/9.9.4/userguide/build_cache.html
- Gradle 9.9.4: Securing Dependencies — https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html
- Gradle: Current Version — https://services.gradle.org/versions/current
- Spring Boot 4.2: Gradle Plugin — https://docs.spring.io/spring-boot/4.2/gradle-plugin/index.html
- Spring Boot 4.2: Managing Dependencies — https://docs.spring.io/spring-boot/4.2/gradle-plugin/managing-dependencies.html
- Apache Maven — https://maven.apache.org/download.cgi
- Research packet — `sources/excerpts/12-gradle-kotlin-dsl.md`

## 12. Changelog

- 2026-12-26: verified against Gradle 9.9.4 and Spring Boot 4.2.1 official documentation; lab `code/java-build-delivery/` built and tested on Java 27 (40 tests total, 6 build-policy tests).
