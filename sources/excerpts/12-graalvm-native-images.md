---
id: packet.12.graalvm-native-images
chapter: 12.graalvm-native-images
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", spring-boot: "4.2.1", graalvm: "25.6.5.1" }
status: complete
---

# Research Packet: GraalVM Native Images with Spring Boot

## Official excerpts (accessed 2026-12-26)

- GraalVM Native Image — https://www.graalvm.org/latest/reference-manual/native-image/
  - Native Image compiles Java bytecode ahead of time into a standalone native executable; it performs static analysis under a closed-world assumption, so only reachable code is included.
  - Dynamic features such as reflection, JNI, dynamic proxies, classpath resources, and serialization require reachability metadata; runtime behavior differs from a JVM (no dynamic class loading, no JIT profiling at runtime).
- GraalVM Reachability Metadata — https://www.graalvm.org/latest/reference-manual/native-image/metadata/
  - Reachability metadata can be declared in configuration files for reflection, JNI, resources, proxies, and serialization, or collected with the native-image agent and supplied at build time.
- GraalVM Downloads — https://www.graalvm.org/downloads/
  - At verification the download page lists GraalVM 25 (25i/25.0 LTS); SDKMAN reports GraalVM `25.6.5.1-graal`. No GraalVM JDK 27 distribution was listed on the download page at verification.
- Spring Boot 4.2: System Requirements — https://docs.spring.io/spring-boot/4.2/system-requirements.html
  - Spring Boot 4.2.1 supports Java 17 through 27; native image builds require GraalVM 25 or above, and the Native Build Tools plugin 1.1.18 or later.
- Spring Framework 7.1: Ahead of Time Optimizations — https://docs.spring.io/spring-framework/reference/7.1/core/aot.html
  - Spring Framework AOT processing contributes bean definitions, proxy classes, and GraalVM hints at build time so the application context can run without runtime classpath scanning.
  - `RuntimeHintsRegistrar` implementations register reflection, resource, proxy, and serialization hints; `@ImportRuntimeHints` can attach registrars to configuration classes.
- Spring Boot 4.2: Introducing GraalVM Native Images — https://docs.spring.io/spring-boot/4.2/reference/packaging/native-image/introducing-graalvm-native-images.html
  - Spring Boot uses Spring AOT processing to generate metadata and source before the native-image build; Gradle builds use the Native Build Tools plugin for `nativeCompile`/`bootBuildImage` workflows as described in the guide.
- Spring Boot 4.2: Native Image Advanced Topics — https://docs.spring.io/spring-boot/4.2/reference/packaging/native-image/advanced-topics.html
  - Native image builds use AOT-generated code; application authors can register runtime hints with `RuntimeHintsRegistrar` and tests can use `RuntimeHintsPredicates`; `@RegisterReflectionForBinding` can register bindings for reflection.
- Spring Boot 4.2: Developing Your First GraalVM Native Application — https://docs.spring.io/spring-boot/4.2/how-to/native-image/developing-your-first-application.html
  - The guide builds a Spring Boot application as a native executable/image with GraalVM and Gradle/Maven Native Build Tools; it notes that native builds require GraalVM and the native-image tool.
- Spring Boot 4.2: Testing Native Applications — https://docs.spring.io/spring-boot/4.2/how-to/native-image/testing-native-applications.html
  - JVM tests should remain the main test suite; native testing runs tests as a native executable through the Native Build Tools `nativeTest` task and helps catch missing hints and closed-world failures.
- Spring Boot 4.2: AOT Processing on the JVM — https://docs.spring.io/spring-boot/4.2/how-to/aot.html
  - Spring Boot's `org.springframework.boot.aot` Gradle plugin provides `processAot` and `processTestAot` tasks; it is applied automatically with the GraalVM Native Image plugin or directly to run AOT on the JVM with the system property `-Dspring.aot.enabled=true`, which allows verifying AOT behavior without building a native image.

## Books (in-scope locators)

- *Optimizing Java*: JIT warmup, startup, memory footprint, and performance measurement.
- *Cloud Native Spring in Action*: native images with Spring Boot, runtime hints, buildpacks, and deployment trade-offs.
- *Java Performance: The Definitive Guide 2e*: benchmarking methodology and JVM performance analysis.

## Lab evidence (`code/java-build-delivery/`, 2026-12-26)

- `DeliveryRuntimeHints` registers reflection for `DeliveryStatus`, the `delivery/native-config.properties` resource, and a JDK proxy for `DeliveryContract`.
- `nativeimage.NativeImageHintsTest` (4 tests) uses `RuntimeHintsPredicates` to verify all three hints, tests `NativeImageAdvisor` choices, and checks `delivery/native/decision.md` records GraalVM 25, closed-world analysis, JVM trade-offs, and the absence of a local native build.
- `delivery/native/decision.md` keeps the long-running catalog API on the JVM and selects native images only for cold-start-critical, scale-to-zero, or CLI workloads.
- Own build evidence: `./gradlew --no-daemon test build` passes 40 JVM tests on Java 27 and Spring Boot 4.2.1; no `native-image` compilation was run in this lab.
