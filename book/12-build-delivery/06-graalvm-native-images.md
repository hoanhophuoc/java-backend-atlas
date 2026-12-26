---
id: 12.graalvm-native-images
title: GraalVM Native Images with Spring Boot
part: 12-build-delivery
chapter: 6
level: senior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  spring-boot: "4.2.1"
  graalvm: "25.6.5.1"
sources:
  - id: graalvm-native-image
    type: official
    locator: "GraalVM Native Image"
    url: "https://www.graalvm.org/latest/reference-manual/native-image/"
  - id: graalvm-reachability-metadata
    type: official
    locator: "GraalVM Reachability Metadata"
    url: "https://www.graalvm.org/latest/reference-manual/native-image/metadata/"
  - id: graalvm-downloads
    type: official
    locator: "GraalVM Downloads"
    url: "https://www.graalvm.org/downloads/"
  - id: spring-framework-aot
    type: official
    locator: "Spring Framework 7.1: Ahead of Time Optimizations"
    url: "https://docs.spring.io/spring-framework/reference/7.1/core/aot.html"
  - id: spring-boot-native-intro
    type: official
    locator: "Spring Boot 4.2: Introducing GraalVM Native Images"
    url: "https://docs.spring.io/spring-boot/4.2/reference/packaging/native-image/introducing-graalvm-native-images.html"
  - id: spring-boot-native-advanced
    type: official
    locator: "Spring Boot 4.2: Native Image Advanced Topics"
    url: "https://docs.spring.io/spring-boot/4.2/reference/packaging/native-image/advanced-topics.html"
  - id: spring-boot-native-developing
    type: official
    locator: "Spring Boot 4.2: Developing Your First GraalVM Native Application"
    url: "https://docs.spring.io/spring-boot/4.2/how-to/native-image/developing-your-first-application.html"
  - id: spring-boot-native-testing
    type: official
    locator: "Spring Boot 4.2: Testing Native Applications"
    url: "https://docs.spring.io/spring-boot/4.2/how-to/native-image/testing-native-applications.html"
  - id: spring-boot-aot-howto
    type: official
    locator: "Spring Boot 4.2: AOT Processing on the JVM"
    url: "https://docs.spring.io/spring-boot/4.2/how-to/aot.html"
  - id: spring-boot-system-requirements
    type: official
    locator: "Spring Boot 4.2: System Requirements"
    url: "https://docs.spring.io/spring-boot/4.2/system-requirements.html"
  - id: packet-12-graalvm-native-images
    type: internal
    locator: "sources/excerpts/12-graalvm-native-images.md"
prerequisites:
  - 12.docker-for-java
related:
  - 12.cloud-strategy-aws
  - 12.ci-cd-and-supply-chain
tags:
  - graalvm
  - native-image
  - spring-aot
  - runtime-hints
  - performance
---

# GraalVM Native Images with Spring Boot

> **TL;DR.** GraalVM Native Image compiles reachable Java code ahead of time into a standalone executable under a closed-world assumption, so reflection, resources, proxies, and serialization need reachability metadata [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/), [GraalVM Reachability Metadata](https://www.graalvm.org/latest/reference-manual/native-image/metadata/). Spring Boot 4.2.1 performs Spring AOT processing and supports `RuntimeHintsRegistrar` hints tested with `RuntimeHintsPredicates`; its system requirements call for GraalVM 25 or above and Native Build Tools 1.1.18 or later [Spring Boot 4.2: System Requirements](https://docs.spring.io/spring-boot/4.2/system-requirements.html), [Spring Framework 7.1: Ahead of Time Optimizations](https://docs.spring.io/spring-framework/reference/7.1/core/aot.html). Choose native images for cold-start, scale-to-zero, or CLI workloads after measuring; keep high-throughput long-running services on the JVM unless measurements justify the constraints.

## 1. Why it matters / mental model

A JVM starts by loading classes, interpreting bytecode, and warming up the JIT compiler. That model is excellent for long-running, high-throughput services: the JIT profiles real execution and optimizes hot paths, and tooling is mature. It is less ideal when a process must start in milliseconds, serve a short burst, and exit, or when hundreds of short-lived instances pay JVM warmup and memory overhead. GraalVM Native Image compiles a closed set of reachable classes ahead of time into a platform-specific executable. The result can start quickly and use less memory, but it must know at build time what the JVM would otherwise discover dynamically at runtime.

Mental model:

1. **Closed world:** native-image analyzes the application and its dependencies at build time; only reachable code is included [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/).
2. **Reachability metadata:** reflection, JNI, dynamic proxies, classpath resources, and serialization must be declared so the analyzer keeps the needed elements [GraalVM Reachability Metadata](https://www.graalvm.org/latest/reference-manual/native-image/metadata/).
3. **Spring AOT:** Spring Framework AOT processing generates bean definitions, proxy classes, and hints at build time so the context can run without runtime classpath scanning [Spring Framework 7.1: Ahead of Time Optimizations](https://docs.spring.io/spring-framework/reference/7.1/core/aot.html).
4. **Build output:** a native executable or a container image containing it; build time and build memory are higher than a JVM build.
5. **Runtime trade-offs:** fast startup and lower memory versus JIT peak throughput, dynamic class loading limits, and a different debugging/profiling model.

Learning outcomes:

- explain closed-world analysis and why runtime hints are required;
- register reflection, resource, and proxy hints with `RuntimeHintsRegistrar` and test them with `RuntimeHintsPredicates`;
- describe Spring AOT processing, `processAot`/`processTestAot`, and JVM AOT verification;
- plan a native build with GraalVM, Native Build Tools, and a native test/smoke stage;
- decide between native image and JVM with measured trade-offs and honest version checks.

## 2. How it works (deep dive)

### Closed-world analysis and reachability metadata

Native Image compiles Java bytecode ahead of time into a standalone native executable. It uses static analysis to find reachable methods and classes; code that is only reachable through reflection, `Class.forName`, resource loading, dynamic proxies, JNI, or serialization may not be detected and must be described in reachability metadata [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/). The resulting executable runs without a JVM and without dynamic class loading; the runtime image is fixed at build time.

Reachability metadata covers reflection, JNI, resources, proxies, and serialization. It can be supplied as JSON configuration files or generated by running the application with the native-image agent, then reviewed and committed [GraalVM Reachability Metadata](https://www.graalvm.org/latest/reference-manual/native-image/metadata/). Libraries and frameworks often ship metadata; application code that uses reflection or loads resources needs its own. Metadata is a build input, so it must be maintained with the code and covered by tests.

The failure mode is easy to spot when it happens in CI and expensive when it happens in production: a reflective call throws `ClassNotFoundException`, `NoSuchMethodException`, or a Jackson serialization error at runtime, while JVM tests pass. Native image testing exists specifically to catch this gap before release.

### Spring AOT processing

Spring Framework 7.1 AOT processing contributes bean definitions, proxy classes, and GraalVM hints at build time, so the application context can run without runtime classpath scanning [Spring Framework 7.1: Ahead of Time Optimizations](https://docs.spring.io/spring-framework/reference/7.1/core/aot.html). `RuntimeHintsRegistrar` implementations register reflection, resource, proxy, and serialization hints; `@ImportRuntimeHints` attaches registrars to configuration classes. In Spring Boot, the `org.springframework.boot.aot` Gradle plugin provides `processAot` and `processTestAot` tasks that generate classes and metadata for AOT; it is applied automatically when the GraalVM Native Image plugin is applied, or directly to run AOT-processed code on the JVM [Spring Boot 4.2: AOT Processing on the JVM](https://docs.spring.io/spring-boot/4.2/how-to/aot.html).

Native image support in Spring Boot builds on this AOT output [Spring Boot 4.2: Introducing GraalVM Native Images](https://docs.spring.io/spring-boot/4.2/reference/packaging/native-image/introducing-graalvm-native-images.html). The Native Build Tools plugin drives `nativeCompile` and related tasks; `bootBuildImage` can produce a native container image through buildpacks. The exact task set depends on the build tool and native profile. Spring Boot 4.2.1's system requirements specify GraalVM 25 or above and Native Build Tools 1.1.18 or later [Spring Boot 4.2: System Requirements](https://docs.spring.io/spring-boot/4.2/system-requirements.html).

### Version reality: Java 27 and GraalVM 25

The book's JVM baseline is Java 27 with Spring Boot 4.2.1. Native image is a separate toolchain decision. At verification:

- Spring Boot 4.2.1 system requirements state GraalVM 25 or above and Native Build Tools 1.1.18 or later.
- The GraalVM download page lists GraalVM 25 (25i/25.0 LTS); SDKMAN reports `25.6.5.1-graal`.
- No GraalVM JDK 27 distribution was listed on the GraalVM download page at verification.

That gap matters. A Java 27 build must be compiled with a GraalVM release that supports the target class-file version and the Spring Boot 4.2.1 AOT output before a native CI job can be trusted. Do not assume a native image can be produced just because the JVM tests pass on Java 27. The lab therefore registers and tests runtime hints on the JVM and leaves `native-image` compilation out; a production team should verify a compatible GraalVM distribution and Native Build Tools version, add a native smoke build, and record the result.

### Writing and testing runtime hints

The lab's `DeliveryRuntimeHints` registers three kinds of hints used by the delivery status API:

```java
public class DeliveryRuntimeHints implements RuntimeHintsRegistrar {
    @Override
    public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
        hints.reflection().registerType(
                DeliveryStatus.class,
                MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                MemberCategory.INVOKE_DECLARED_METHODS,
                MemberCategory.ACCESS_DECLARED_FIELDS);
        hints.resources().registerPattern("delivery/native-config.properties");
        hints.proxies().registerJdkProxy(DeliveryContract.class);
    }
}
```

`registerType` keeps the record available for reflection (constructors, methods, fields) so JSON or binding code can instantiate and read it; `registerPattern` keeps the native config resource; `registerJdkProxy` keeps the JDK proxy for the delivery contract. Tests use `RuntimeHintsPredicates`:

```java
assertThat(RuntimeHintsPredicates.reflection().onType(DeliveryStatus.class)).accepts(hints);
assertThat(RuntimeHintsPredicates.resource().forResource("delivery/native-config.properties")).accepts(hints);
assertThat(RuntimeHintsPredicates.proxies().forInterfaces(DeliveryContract.class)).accepts(hints);
```

The `RuntimeHints` instance is populated by calling `new DeliveryRuntimeHints().registerHints(hints, classLoader)`, mirroring how Spring AOT invokes registrars. This test runs fast on the JVM and catches a missing hint before a native build. `@RegisterReflectionForBinding` is another Spring Boot advanced-topic option for registering binding types for reflection [Spring Boot 4.2: Native Image Advanced Topics](https://docs.spring.io/spring-boot/4.2/reference/packaging/native-image/advanced-topics.html).

### Building and testing native applications

A native build pipeline has distinct stages [Spring Boot 4.2: Developing Your First GraalVM Native Application](https://docs.spring.io/spring-boot/4.2/how-to/native-image/developing-your-first-application.html):

1. **Compile and run JVM tests** on Java 27 with Spring Boot 4.2.1. This stays the main test suite.
2. **Run AOT processing** (`processAot`, `processTestAot` from `org.springframework.boot.aot`) and optionally run the application with AOT-generated classes on the JVM using the system property `-Dspring.aot.enabled=true` to catch AOT issues early [Spring Boot 4.2: AOT Processing on the JVM](https://docs.spring.io/spring-boot/4.2/how-to/aot.html).
3. **Build the native executable or native container image** with GraalVM and Native Build Tools (`nativeCompile` or `bootBuildImage`), with sufficient CPU, memory, and build cache.
4. **Run native tests or a native smoke test**. JVM tests should remain the main suite; Native Build Tools can run tests as a native executable through `nativeTest`, which catches missing hints and closed-world failures [Spring Boot 4.2: Testing Native Applications](https://docs.spring.io/spring-boot/4.2/how-to/native-image/testing-native-applications.html).
5. **Run a load/startup/memory comparison** against the JVM build before choosing native for production.

Native tests are not a replacement for unit tests: start time, test runtime, and debugging are heavier, and some test features behave differently without a JVM. Use `nativeTest` for a focused set of integration/smoke tests and keep the full suite on the JVM.

### Runtime trade-offs and performance measurement

Native image benefits are workload-specific:

- **Startup:** native executables avoid JVM startup and class loading, so cold start is usually faster.
- **Memory:** no JIT compiler, no JVM runtime metadata, and a smaller reachable code set can reduce footprint.
- **Peak throughput:** the JVM JIT optimizes hot paths using runtime profiles; a native image uses static compilation without runtime JIT, so peak throughput can be lower for CPU-heavy workloads.
- **Build cost:** native-image analysis and compilation are slower and use more memory than a JVM build; CI needs capacity and caching.
- **Runtime flexibility:** dynamic class loading, dynamic proxies created without metadata, bytecode generation, and agents that instrument classes are constrained; check library support.
- **Observability and debugging:** JFR and JVM agents have different availability in native executables; design logs, metrics, and traces for the native runtime.

Measure startup time, RSS memory, and throughput/latency with a realistic load test. Do not claim native is faster without a measurement; do not reject native without measuring a representative workload.

### Agent-based metadata collection

The native-image agent can observe a running application and emit reachability metadata for reflection, JNI, resources, proxies, and serialization [GraalVM Reachability Metadata](https://www.graalvm.org/latest/reference-manual/native-image/metadata/). Use it as a discovery tool: run representative user journeys, inspect the generated configuration, remove unused entries, and commit the minimum metadata. Agent output from a narrow test path can miss production paths; pair it with code review and native smoke tests. Library-provided metadata usually covers framework internals; application-specific reflection and resource loading still need explicit hints.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

The lab in `code/java-build-delivery/` makes the native decision explicit:

- `DeliveryRuntimeHints` registers reflection for `DeliveryStatus`, the `delivery/native-config.properties` resource, and a JDK proxy for `DeliveryContract`.
- `NativeImageHintsTest` (4 tests) verifies the hints with `RuntimeHintsPredicates`, tests `NativeImageAdvisor`, and checks the decision document.
- `delivery/native/decision.md` records the decision: keep the long-running catalog API on the JVM; build native only for cold-start, scale-to-zero, or CLI workloads after a native smoke test and load comparison.
- The build uses Java 27 and Spring Boot 4.2.1 for JVM compilation and tests. It does not apply the Native Build Tools plugin and does not run `native-image`, because no locally installed GraalVM native-image was verified and the GraalVM distribution observed at verification was GraalVM 25, not a JDK 27 distribution.

A team that moves a service to native adds a dedicated native pipeline stage:

```bash
# Once a compatible GraalVM, Native Build Tools, and org.springframework.boot.aot plugin setup is verified:
./gradlew --no-daemon processAot
./gradlew --no-daemon nativeCompile
./gradlew --no-daemon nativeTest
```

Keep JVM `test` and the application integration tests as required gates; add native smoke tests for endpoints that use reflection, serialization, proxies, and configuration resources. Run the native binary with the same container limits and test a real readiness/liveness shutdown sequence.

The lab's decision helper is a small, testable policy:

```java
// NativeImageAdvisor.java (excerpt)
public static RuntimeChoice recommend(NativeWorkload workload) {
    if (workload.heavyDynamicReflection() || workload.highPeakThroughput()) {
        return RuntimeChoice.JVM;
    }
    if (workload.coldStartCritical() || workload.scaleToZero() || workload.cli()) {
        return RuntimeChoice.NATIVE_IMAGE;
    }
    return RuntimeChoice.JVM;
}
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / feature | What it provides |
|---|---|---|
| Native Image closed-world compile | GraalVM `native-image` | Ahead-of-time executable with static reachability analysis [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/) |
| Reachability metadata | Reflection, resource, proxy, JNI, serialization metadata; native-image agent | Declares dynamic elements to the analyzer [GraalVM Reachability Metadata](https://www.graalvm.org/latest/reference-manual/native-image/metadata/) |
| Spring Framework AOT | AOT-generated bean definitions, proxies, hints; `RuntimeHintsRegistrar` | Reduces runtime classpath scanning and supplies native hints [Spring Framework 7.1: AOT](https://docs.spring.io/spring-framework/reference/7.1/core/aot.html) |
| Spring Boot AOT tasks | `org.springframework.boot.aot` plugin: `processAot`, `processTestAot`; `-Dspring.aot.enabled=true` | Generates and verifies AOT output on the JVM [Spring Boot 4.2: AOT on the JVM](https://docs.spring.io/spring-boot/4.2/how-to/aot.html) |
| Native build tasks | Native Build Tools `nativeCompile`, `nativeTest`, `bootBuildImage` | Builds and tests native executables/images [Spring Boot 4.2: First Native Application](https://docs.spring.io/spring-boot/4.2/how-to/native-image/developing-your-first-application.html) |
| Hint predicates | `RuntimeHintsPredicates` reflection/resource/proxy predicates | JVM tests assert registered hints [Spring Boot 4.2: Native Image Advanced Topics](https://docs.spring.io/spring-boot/4.2/reference/packaging/native-image/advanced-topics.html) |
| Native testing | `nativeTest` task with JVM tests as main suite | Catches closed-world and hint failures in a native executable [Spring Boot 4.2: Testing Native Applications](https://docs.spring.io/spring-boot/4.2/how-to/native-image/testing-native-applications.html) |
| Version baseline | Spring Boot 4.2.1: Java 17-27; native requires GraalVM 25+ and NBT 1.1.18+ | Compatibility contract for native builds [Spring Boot 4.2: System Requirements](https://docs.spring.io/spring-boot/4.2/system-requirements.html) |

## 5. Alternatives and trade-offs

| Choice | Strengths | Costs / trade-offs |
|---|---|---|
| Native image vs JVM | Fast startup and potentially lower memory for short-lived/scale-to-zero workloads | Slower, memory-heavy build; static analysis constraints; peak throughput may favor JIT |
| Explicit hints vs agent-collected metadata | Explicit hints are reviewable and stable; agent discovers reflection paths | Agent output can be noisy and incomplete for untested paths; clean and review it [GraalVM Reachability Metadata](https://www.graalvm.org/latest/reference-manual/native-image/metadata/) |
| Native build via Native Build Tools vs buildpacks | NBT gives direct `nativeCompile`/`nativeTest`; buildpacks package a native image with platform conventions | Both need GraalVM/builder support; buildpacks add builder configuration, NBT adds plugin configuration [Spring Boot 4.2: First Native Application](https://docs.spring.io/spring-boot/4.2/how-to/native-image/developing-your-first-application.html) |
| AOT on JVM vs native image | AOT on JVM improves startup/reflection without closed-world constraints | Does not deliver the same startup/footprint as a native executable; still requires AOT-compatible code [Spring Boot 4.2: AOT on the JVM](https://docs.spring.io/spring-boot/4.2/how-to/aot.html) |
| Native for all services vs selective native | Selective native targets cold-start/CLI/scale-to-zero where it pays | All-native increases build cost and limits dynamic libraries; JVM remains stronger for high-throughput services |
| GraalVM distribution choice | GraalVM 25 is the current verified baseline for Boot 4.2.1 native builds | No GraalVM JDK 27 distribution was listed at verification; confirm bytecode support before enabling native CI for Java 27 |

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Event-driven function or scale-to-zero service with a strict cold-start budget | Native image after native smoke test and startup/memory measurement | Assuming native is always better without measuring |
| Long-running, high-throughput API | JVM with tuned startup, memory, and GC | Native image by default when peak throughput matters |
| Reflection, resources, proxies, serialization | Explicit `RuntimeHintsRegistrar` hints and `RuntimeHintsPredicates` tests | Assuming framework defaults cover application types |
| CLI or short-lived batch tool | Native image with minimal dependencies | Heavy Spring context and dynamic libraries if a small CLI would do |
| Native build fails on missing class/method | Add the required hint, run `nativeTest`, inspect agent metadata | Disabling native error reporting or shipping untested |
| Native build environment | GraalVM 25+ / NBT 1.1.18+ verified for the target bytecode and shutdown/observability needs | Assuming the Java 27 JVM toolchain is a native toolchain |
| Native vs JVM decision | Record workload facts and measurements in a decision note | Choosing by hype or resume-driven development |

## 7. Production checklist

- [ ] The workload profile supports native (cold start, scale-to-zero, CLI) or the team accepts JVM.
- [ ] GraalVM and Native Build Tools versions are pinned and verified against the target Java bytecode and Spring Boot 4.2.1 requirements.
- [ ] Runtime hints for reflection, resources, proxies, and serialization are explicit, reviewed, and tested with `RuntimeHintsPredicates`.
- [ ] JVM tests remain the main suite; AOT processing and a native smoke/nativeTest stage run in CI.
- [ ] Native build runs on adequate CPU/memory with caching; build time is monitored.
- [ ] Startup, memory, and throughput are measured against the JVM under realistic load.
- [ ] Logging, metrics, tracing, health, and graceful shutdown are verified in the native executable.
- [ ] The native image is scanned, signed, attested, and deployed by digest like any other artifact.
- [ ] A rollback path to the JVM image exists and is tested.
- [ ] The decision note records rationale, measurements, and review date.

## 8. Pitfalls

1. **Missing reflection or serialization hints.** JVM tests pass, native runtime throws class/method/serialization errors; add hints and run a native smoke/nativeTest stage [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/).
2. **Assuming native improves peak throughput.** Static compilation lacks runtime JIT profiling; CPU-heavy services can be faster on the JVM. Benchmark the real workload.
3. **Untested native path.** A service is marked native-ready but CI only runs JVM tests; add a required native smoke build/test before production [Spring Boot 4.2: Testing Native Applications](https://docs.spring.io/spring-boot/4.2/how-to/native-image/testing-native-applications.html).
4. **GraalVM/Java version mismatch.** Spring Boot 4.2.1 requires GraalVM 25+, and the current GraalVM downloads at verification were GraalVM 25 with no JDK 27 distribution; verify a compatible native toolchain before enabling native CI for Java 27.
5. **Build resource exhaustion.** Native-image compilation uses significant memory and CPU; provision CI runners and cache appropriately.
6. **Dynamic libraries and bytecode generation.** Libraries that generate proxies or classes at runtime need metadata or may not support closed-world native execution; validate early with a spike.
7. **Agent metadata committed blindly.** Agent output from a narrow run includes unused entries and misses other paths; review and pair with explicit hints and tests [GraalVM Reachability Metadata](https://www.graalvm.org/latest/reference-manual/native-image/metadata/).
8. **Debugging expectations from the JVM.** Native executables do not support the full JVM tool ecosystem; plan logging, metrics, and diagnostics before rollout.

## 9. Verified example

Path: `code/java-build-delivery/`.

```bash
cd code/java-build-delivery
./gradlew --no-daemon test build
```

Observed result: build successful with 40 JVM tests and 0 failures on Java 27 and Spring Boot 4.2.1. No native-image compilation was run.

Native-image-specific evidence:

- `DeliveryRuntimeHints.java` registers reflection for `DeliveryStatus` (constructors, methods, fields), the `delivery/native-config.properties` resource, and a JDK proxy for `DeliveryContract`.
- `nativeimage/NativeImageHintsTest` (4 tests) populates `RuntimeHints` with `DeliveryRuntimeHints` and checks:
  - `RuntimeHintsPredicates.reflection().onType(DeliveryStatus.class)` accepts the hints;
  - the resource predicate for `delivery/native-config.properties` and the proxy predicate for `DeliveryContract` accept the hints;
  - `NativeImageAdvisor` chooses `NATIVE_IMAGE` for cold-start/scale-to-zero/CLI workloads and `JVM` for high-throughput or heavy-reflection workloads;
  - `delivery/native/decision.md` records GraalVM 25, closed-world analysis, JVM trade-offs, `nativeTest`, and the absence of a local native build.
- `delivery/native/decision.md` documents the production decision and the CI native stage to add when a service chooses native deployment.
- `nativeimage/NativeImageAdvisor.java` provides the decision policy and readiness checklist.
- The lab's Java 27 build stays on the JVM; a native build requires a verified GraalVM native toolchain as described above.

## 10. Self-check

1. What is the closed-world assumption in native-image compilation?
   - The analyzer includes only code reachable at build time; dynamic usage must be described in reachability metadata.
2. When are runtime hints needed in Spring Boot AOT?
   - When reflection, resources, proxies, or serialization touch application types or resources not already registered by framework/library metadata.
3. Which workloads benefit most from native images, and which usually stay on the JVM?
   - Cold-start-critical, scale-to-zero, CLI, and short-lived workloads benefit; high-throughput long-running services with JIT-friendly hot paths usually stay on the JVM.
4. How do you verify a runtime hint without building a native image?
   - Register it on a `RuntimeHints` instance and assert it with `RuntimeHintsPredicates` in a JVM test.
5. What is the difference between `processAot` on the JVM and `nativeCompile`?
   - `processAot` (from the `org.springframework.boot.aot` plugin) generates AOT classes/metadata and can run on the JVM with `-Dspring.aot.enabled=true`; `nativeCompile` compiles the application into a native executable with GraalVM Native Build Tools.
6. Why does the lab not compile a native image?
   - The verified GraalVM distribution is GraalVM 25 with no GraalVM JDK 27 distribution listed, and no local native-image toolchain was verified; the lab tests hints on the JVM and documents the native stage separately.

## 11. Sources

- GraalVM Native Image — https://www.graalvm.org/latest/reference-manual/native-image/
- GraalVM Reachability Metadata — https://www.graalvm.org/latest/reference-manual/native-image/metadata/
- GraalVM Downloads — https://www.graalvm.org/downloads/
- Spring Framework 7.1: Ahead of Time Optimizations — https://docs.spring.io/spring-framework/reference/7.1/core/aot.html
- Spring Boot 4.2: Introducing GraalVM Native Images — https://docs.spring.io/spring-boot/4.2/reference/packaging/native-image/introducing-graalvm-native-images.html
- Spring Boot 4.2: Native Image Advanced Topics — https://docs.spring.io/spring-boot/4.2/reference/packaging/native-image/advanced-topics.html
- Spring Boot 4.2: Developing Your First GraalVM Native Application — https://docs.spring.io/spring-boot/4.2/how-to/native-image/developing-your-first-application.html
- Spring Boot 4.2: Testing Native Applications — https://docs.spring.io/spring-boot/4.2/how-to/native-image/testing-native-applications.html
- Spring Boot 4.2: AOT Processing on the JVM — https://docs.spring.io/spring-boot/4.2/how-to/aot.html
- Spring Boot 4.2: System Requirements — https://docs.spring.io/spring-boot/4.2/system-requirements.html
- Research packet — `sources/excerpts/12-graalvm-native-images.md`

## 12. Changelog

- 2026-12-26: verified against GraalVM, Spring Framework 7.1 AOT, and Spring Boot 4.2.1 native image documentation; lab `code/java-build-delivery/` built and tested on Java 27 (40 JVM tests total, 4 native-hint/decision tests; no native compile).
