# GraalVM native image decision for the catalog API

## Decision

Keep the long-running catalog API on the JVM. Build a native image only for the CLI/import worker or for a
scale-to-zero deployment with a strict cold-start budget, and only after a native smoke test and realistic load
comparison.

## Why

Spring Boot 4.2.1 supports GraalVM 25 or above and performs Spring AOT processing to generate bean definitions,
proxy classes, and GraalVM metadata. Native Image applies a closed-world assumption: reachable code is analyzed at
build time, so reflection, resources, proxies, and serialization must be registered as reachability metadata or
through `RuntimeHintsRegistrar`. Native images start faster and use less memory, but JIT peak throughput and
dynamic profiling remain stronger on the JVM.

## Lab evidence

- `DeliveryRuntimeHints` registers `DeliveryStatus`, `delivery/native-config.properties`, and a JDK proxy.
- `NativeImageHintsTest` checks the hints with `RuntimeHintsPredicates`, the same style Spring Boot documents for
  custom hints.
- `NativeImageAdvisor` selects `NATIVE_IMAGE` for cold-start-critical, scale-to-zero, or CLI workloads and `JVM` for
  high-throughput or heavy-reflection workloads.
- Native compilation itself is not part of this lab because the local machine has no GraalVM `native-image`; CI
  adds a native build and `nativeTest` stage when a service chooses native deployment.
