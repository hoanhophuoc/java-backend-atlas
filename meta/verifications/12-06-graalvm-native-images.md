---
chapter: 12.graalvm-native-images
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: GraalVM Native Images with Spring Boot

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Native Image uses closed-world static analysis; reflection, JNI, resources, proxies, and serialization require reachability metadata; the tracing agent collects metadata | GraalVM Native Image and Reachability Metadata | yes | Confirmed |
| 2 | Spring Framework 7.1 AOT generates Java source, proxy bytecode, and `RuntimeHints`; `RuntimeHintsRegistrar` and `@ImportRuntimeHints` register hints | Spring Framework 7.1 AOT | yes | Confirmed |
| 3 | `org.springframework.boot.aot` Gradle plugin provides `processAot` and `processTestAot`; applying it directly supports JVM AOT; `-Dspring.aot.enabled=true` runs the AOT-processed app on the JVM | Spring Boot AOT documentation | yes, after correction | Updated chapter and packet to name the `org.springframework.boot.aot` plugin and system property |
| 4 | Spring Boot 4.2.1 supports Java 17-27; native image requires GraalVM 25 or above and Native Build Tools 1.1.18 or above | Spring Boot 4.2 system requirements | yes | System requirements table lists NBT 1.1.18; verifier notes 4.2.1 release notes manage 1.1.21 |
| 5 | GraalVM downloads list GraalVM 25 (25i/25.0 LTS) and SDKMAN `25.6.5.1-graal`; no GraalVM JDK 27 distribution was listed at verification | graalvm.org/downloads | yes | Confirmed; GraalVM Community 25.6.5.1 release notes based on OpenJDK 25.0.5.1 |
| 6 | JVM tests remain the main suite; Native Build Tools `nativeTest` runs tests as native code | Spring Boot testing native applications; NBT Gradle plugin | yes | Confirmed |
| 7 | `RuntimeHintsPredicates` supports reflection, resource, serialization, and proxy predicates; `@RegisterReflectionForBinding` is documented | Spring Framework 7.1 AOT/Javadoc | yes | Confirmed |

## Version-specific checks

- [x] GraalVM 25.6.5.1, Spring Boot 4.2.1, and Java 27 recorded in `sources/registry/versions.yaml`; chapter clearly separates the Java 27 JVM baseline from the GraalVM 25 native toolchain.
- [x] Chapter and packet explicitly state that no native-image compilation was run and no GraalVM JDK 27 distribution was listed.
- [x] AOT cache/native-image claims are scoped to Spring Boot 4.2 documentation.

## Code checks

- [x] `DeliveryRuntimeHints`, `DeliveryContract`, `DeliveryStatus`, and `NativeImageHintsTest` match the chapter snippets and hint claims.
- [x] `cd code/java-build-delivery && ./gradlew --no-daemon test build` — 40 JVM tests, 0 failures; no native compile.
- [x] `NativeImageHintsTest` (4 tests) verifies reflection, resource, and proxy hints with `RuntimeHintsPredicates`, advisor choices, and the decision artifact.

## Findings

1. [minor, fixed] The first draft said the Spring Boot Gradle plugin adds `processAot`/`processTestAot` and used `spring.aot.enabled=true`. Updated chapter and packet to identify the `org.springframework.boot.aot` plugin and the `-Dspring.aot.enabled=true` system property, matching current Boot documentation.
2. [minor, noted] Spring Boot 4.2.1 release notes manage Native Build Tools plugin 1.1.21, while the 4.2 system requirements table lists 1.1.18 or above. The chapter states the system requirements baseline. No blocking correction.
3. [minor, noted] Verifier had web access only and could not read local files; local checks confirm chapter, packet, hints, and tests. The verifier confirmed the local lab claim of no native compile was not contradicted by any evidence.

## Verdict

pass — all claim groups match GraalVM, Spring Framework 7.1, and Spring Boot 4.2 documentation after the AOT-plugin precision fix. Chapter is verified with `verified_at: 2026-12-26`.
