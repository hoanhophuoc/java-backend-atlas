---
id: packet.12.gradle-kotlin-dsl
chapter: 12.gradle-kotlin-dsl
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", gradle: "9.9.4", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Gradle Kotlin DSL and Dependency Management

## Official excerpts (accessed 2026-12-26)

- Gradle 9.9.4: Kotlin DSL Primer — https://docs.gradle.org/9.9.4/userguide/kotlin_dsl.html
  - Kotlin DSL build scripts are `*.gradle.kts`; the DSL is statically typed and backed by Kotlin, so the IDE can offer completion and navigation for Gradle APIs and accessors.
  - `settings.gradle.kts` configures the build and `build.gradle.kts` configures a project; type-safe accessors are generated for extensions, configurations, and publications declared by plugins.
  - The Kotlin DSL provides `plugins {}`, `dependencies {}`, `tasks` blocks, and lazy task registration with `tasks.register`.
- Gradle 9.9.4: Version Catalogs — https://docs.gradle.org/9.9.4/userguide/version_catalogs.html
  - A version catalog is a file named `libs.versions.toml` under `gradle/`, split into `[versions]`, `[libraries]`, `[bundles]`, and `[plugins]` tables.
  - Gradle declares the catalog automatically for every project, and build scripts reference it through generated type-safe `libs` accessors.
- Gradle 9.9.4: Toolchains for JVM Projects — https://docs.gradle.org/9.9.4/userguide/toolchains.html
  - A toolchain is a set of tools, such as a JDK, used to execute a build or task; the `java` extension lets a build declare `java.toolchain.languageVersion`.
  - Toolchains let one Gradle runtime build with another JDK and let Gradle select an installed matching JDK; auto-provisioning requires a toolchain repository plugin.
- Gradle 9.9.4: Configuration Cache — https://docs.gradle.org/9.9.4/userguide/configuration_cache.html
  - The configuration cache stores the result of the configuration phase and reuses it on subsequent builds when inputs are unchanged; it is enabled with `org.gradle.configuration-cache=true`.
  - Configuration-cache-compatible tasks must not access the `Project` instance or other build-model state at execution time; lazy providers and task references are safe patterns.
- Gradle 9.9.4: Build Cache — https://docs.gradle.org/9.9.4/userguide/build_cache.html
  - The build cache stores task outputs keyed by task inputs and can be local or remote; it is enabled with `org.gradle.caching=true`.
  - Cacheability depends on declared inputs and outputs; tasks that do not declare them can produce incorrect cache hits.
- Gradle 9.9.4: Securing Dependencies — https://docs.gradle.org/9.9.4/userguide/securing_dependencies.html
  - Dependency verification checks downloaded dependencies against checksums or signatures in `gradle/verification-metadata.xml` and fails the build on a mismatch.
  - `./gradlew --write-verification-metadata sha256` bootstraps checksum entries; committed metadata is reviewed and updated with dependency changes.
- Gradle: Current Version — https://services.gradle.org/versions/current
  - Current release is 9.9.4; the wrapper pins `distributionUrl` to `gradle-9.9.4-bin.zip` and the lab also pins `distributionSha256Sum`.
- Spring Boot 4.2: Gradle Plugin — https://docs.spring.io/spring-boot/4.2/gradle-plugin/index.html
  - The Spring Boot Gradle plugin declares executable jar and war tasks such as `bootJar`, `bootWar`, `bootBuildImage`, and `bootRun`.
- Spring Boot 4.2: Managing Dependencies — https://docs.spring.io/spring-boot/4.2/gradle-plugin/managing-dependencies.html
  - The plugin can manage dependency versions with the `io.spring.dependency-management` plugin or with a Gradle `platform` dependency on `spring-boot-dependencies`; the lab uses the platform BOM so versions come from the Boot 4.2.1 BOM.

## Books (in-scope locators)

- *Gradle in Action*: Groovy/Kotlin build model, task graph, dependency configurations, and build lifecycle.
- *Continuous Delivery*: reproducible builds, build automation, dependency management, and artifact promotion.
- *Accelerate*: build speed, trunk-based development, and deployment pipeline feedback loops.

## Lab evidence (`code/java-build-delivery/`, 2026-12-26)

- `build.VersionCatalog` parses `[versions]` and `[plugins]` from `gradle/libs.versions.toml`.
- `build.BuildPolicy` pins Gradle 9.9.4, Spring Boot 4.2.1, Java 27, wrapper checksum, configuration cache, build cache, parallelism, and rejects dynamic dependency versions.
- `build.BuildPolicyTest` (6 tests) verifies catalog versions, plugin alias, wrapper checksum/URL validation, Gradle properties, build script aliases/toolchain, and dynamic-version rejection.
- `delivery/gradle/build-policy.md` documents wrapper, catalog, toolchain, caching, lazy configuration, verification metadata, locking, and publishing rules.
- `./gradlew --no-daemon test build` passes on Java 27 with Spring Boot 4.2.1; build reports indicate the configuration cache entry is stored.
