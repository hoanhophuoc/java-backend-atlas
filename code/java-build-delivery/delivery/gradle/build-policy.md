# Gradle build policy

- Pin the Gradle wrapper to 9.9.4 and keep `distributionSha256Sum` and `validateDistributionUrl=true`.
- Use Kotlin DSL and `gradle/libs.versions.toml` for plugins and dependency coordinates.
- Configure a Java 27 toolchain in every module; compile, test, and javadoc use the same toolchain.
- Use the Spring Boot 4.2.1 BOM through a platform dependency; do not copy managed versions by hand.
- Enable `org.gradle.caching=true`, `org.gradle.configuration-cache=true`, and `org.gradle.parallel=true`.
- Prefer lazy task configuration (`tasks.register`, providers, `TaskProvider`) and avoid `Project` access at execution time.
- Run `./gradlew --write-verification-metadata sha256` and commit `gradle/verification-metadata.xml` for release builds.
- Use dependency locking for repeatable resolution when the build uses dynamic or changing modules; never use dynamic versions in application modules.
- Publish artifacts with `maven-publish`, attach sources and javadoc jars, and keep snapshot and release repositories separate.
