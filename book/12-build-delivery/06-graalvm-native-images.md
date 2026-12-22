---
id: 12.graalvm-native-images
title: GraalVM Native Images with Spring Boot
part: 12-build-delivery
chapter: 6
level: senior
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- graalvm
- performance
---

# GraalVM Native Images with Spring Boot

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** native images offer fast startup/low memory (serverless, CLI, scale-to-zero) but build slower and need reflection/resource hints; not every app benefits.
- **Mental model:** AOT closed-world analysis → reachable code/hints → GraalVM native-image compile → lean executable → Spring AOT runtime without dynamic classpath scanning.
- **Learning outcomes:** build Boot native images; supply reflection/proxy/resource hints; run tests/JVM vs native; diagnose native failures; decide when native is worth it.
- **Prerequisites / artifact:** Gradle/Docker, Spring Boot AOT; lab with native image, hints, JVM/native startup/memory comparison, and failure diagnosis.

## 2. How it works (deep dive)

- GraalVM native-image basics: closed-world assumption, static analysis, reachability, build-time initialization, metadata (reflection, resources, proxies, JNI, serialization, dynamic proxies), `native-image` build args.
- Spring Boot AOT: `AotDetector`, `@AotFactories`/RuntimeHints APIs, `RuntimeHintsRegistrar`, bean definition/AOT processing, `processAot`/`processTestAot`, native profile hints.
- Library/Jackson/Hibernate/validation/HTTP clients: reflection/serialization/proxy/resource hints, Jackson 3 hint support, JPA/Hibernate AOT limits, dynamic queries, classpath scanning issues.
- Build: `nativeCompile`/`bootBuildImage` with Paketo/GraalVM builder, Docker build memory/CPU, multi-stage, custom entrypoints, build-time vs runtime env (`spring.aot.enabled`), native profiles.
- Testing: unit/slice on JVM; `nativeTest` where supported; integration smoke for native image; verify hints and dynamic features.
- Runtime trade-offs: startup/memory/throughput vs JIT peak performance; GC/native memory; runtime flags; limited dynamic profiling/agents.
- Troubleshooting: `--report-unsupported-elements-at-runtime`, `-H:+ReportExceptionStackTraces`, missing hint errors, class initialization errors, agent tracing configuration, build logs.
- Decision criteria: serverless/cold-start/CLI/cost vs batch/high-peak throughput/libraries with heavy reflection; hybrid/keep JVM option.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1 AOT/native support, GraalVM for JDK 25 native-image or Boot buildpacks, Gradle plugin; Java 25; verify supported GraalVM version.
- **Guided labs:** build native executable/image; add custom `RuntimeHintsRegistrar`/Jackson serialization hint; compare JVM vs native startup/memory/load; trigger/fix a native reflection failure; test native smoke.
- **Best practices:** keep hints explicit/tested; prefer AOT-friendly patterns; test native path in CI; compare JVM/native under realistic load; use JVM if throughput critical.
- **Code module (planned):** `code/java-graalvm-native/` — not written.

## 4. What changed, deprecated, or removed

- Spring Boot 4.2 native/AOT property/plugin changes, GraalVM JDK 25 version/support, Jackson 3 AOT hint changes, Hibernate native support limits; verify.
- Deprecated GraalVM build args/Paketo builders; update pins.
- Spring Framework 7 AOT/runtime hints API changes.

## 5. Alternatives and trade-offs

- **Native image vs JVM:** native has fast startup/low memory but slower builds/lower peak throughput/reflection constraints; JVM has mature tooling/JIT peak performance but slower startup/higher memory.
- **Buildpacks native vs custom Dockerfile/GraalVM image:** buildpacks simplify; custom Dockerfile gives control over builder/flags.
- **Full native vs selective services:** native fits serverless/CLI/scale-to-zero; keep JVM for CPU-heavy/long-running services.
- **AOT hints vs agent tracing:** hints are maintainable/stable; agent tracing helps discover but needs build-time runs and cleanup.
- **When not to use native:** tight latency/startup needs absent, heavy dynamic/reflection libraries, high-throughput workloads.

## 6. Decision Guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Serverless/cold-start critical | Native image + minimal deps | Heavy reflection/Dynamic libs |
| High-throughput long-lived API | JVM (JIT) + tuned startup | Native unless memory/startup key |
| Reflection/Jackson types | Explicit RuntimeHints + tests | Assuming automatic support |
| Native CI pipeline | Dedicated native build/test stage | Untested native path in production |
| Native build fails | Report stack traces/agent config | Disabling error reporting |

## 7. Production checklist

- [ ] Native build supported/pinned (GraalVM/Boot versions) and reproducible.
- [ ] Runtime hints/serialization/proxies/resources verified by tests/smoke.
- [ ] JVM vs native startup/memory/throughput measured with realistic load.
- [ ] Native CI stage and failure diagnostics configured.
- [ ] Container/JVM flags/runtime constraints documented.

## 8. Pitfalls

1. **Missing reflection/Jackson hints** — runtime failure in production; add hints and native smoke tests.
2. **Assuming native is faster at peak load** — JIT can beat native throughput; benchmark.
3. **Untested native path** — JVM tests pass, native fails; add native CI/smoke.
4. **Build memory/time problems** — native compile heavy; provision build resources/caching.
5. **Libraries unsupported/dynamic** — classpath scanning/bytecode generation breaks; choose AOT-friendly libs.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** native build of small Boot app; JVM vs native startup/memory measurement; missing-hint failure and RuntimeHints fix; native smoke test; decision note.
- **Evidence required at verification:** native build output, run/measurement logs, and Boot/AOT/GraalVM official citations.

## 10. Self-check

1. What is the closed-world assumption in native-image compilation?
2. When are RuntimeHints needed in Spring Boot AOT?
3. Which workloads benefit most from native images?
4. How do you debug a native-image runtime failure?

## 11. Sources

- **Target official sources:** GraalVM native-image docs, Spring Boot 4.2 native image/AOT docs, Spring Framework 7.1 RuntimeHints docs, Paketo/GraalVM builder docs, Jackson 3 docs.
- **Volume books:** Optimizing Java; Cloud Native Spring in Action; Java Performance: The Definitive Guide 2e.
- **Packet plan:** create `sources/excerpts/12-graalvm-native-images.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
