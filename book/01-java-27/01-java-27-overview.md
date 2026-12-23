---
id: 01.java-27-overview
title: "Java 27: Current Features and Platform Capabilities"
part: 01-java-27
chapter: 1
status: verified
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  gradle: "9.9.4"
tags: [java, java-27, jdk-27, platform, latest-only]
sources:
  - id: openjdk-java-27
    type: official
    locator: "Java SE 27; JDK 27 GA 2026-09-15; JDK 26 GA 2026-03-17"
    url: "https://openjdk.org/projects/jdk/27/"
  - id: openjdk-java-26
    type: official
    locator: "JDK 26 GA 2026-03-17; JEP 516, JEP 517, JEP 522, JEP 500"
    url: "https://openjdk.org/projects/jdk/26/"
  - id: openjdk-jep523
    type: official
    locator: "G1 as the default collector in all environments"
    url: "https://openjdk.org/jeps/523"
  - id: openjdk-jep527
    type: official
    locator: "Hybrid key exchange for TLS 1.3; X25519MLKEM768 default; jdk.tls.namedGroups; SSLParameters::setNamedGroups"
    url: "https://openjdk.org/jeps/527"
  - id: openjdk-jep534
    type: official
    locator: "Compact object headers default; 64-bit headers on 64-bit architectures; -XX:-UseCompactObjectHeaders"
    url: "https://openjdk.org/jeps/534"
  - id: openjdk-jep536
    type: official
    locator: "JFR in-process data redaction; -XX:FlightRecorderOptions redact-argument and redact-key"
    url: "https://openjdk.org/jeps/536"
  - id: openjdk-jep516
    type: official
    locator: "AOT object caching for any GC; GC-agnostic streamable cache"
    url: "https://openjdk.org/jeps/516"
  - id: openjdk-jep517
    type: official
    locator: "HTTP/3 support in HttpClient; HttpClient.Version.HTTP_3"
    url: "https://openjdk.org/jeps/517"
  - id: openjdk-jep522
    type: official
    locator: "G1 throughput improvements; larger heap support and fewer remembered-set updates"
    url: "https://openjdk.org/jeps/522"
  - id: openjdk-jep531
    type: official
    locator: "Lazy constants (preview); JEP 532 primitive patterns (preview); JEP 533 structured concurrency (preview)"
    url: "https://openjdk.org/jeps/531"
  - id: openjdk-jep500
    type: official
    locator: "Final-field reflection warnings; integrity by default"
    url: "https://openjdk.org/jeps/500"
  - id: research-packet-01-java-27-overview
    type: internal
    locator: "sources/excerpts/01-java-27-overview.md"
prerequisites: []
related:
  - 01.language-features
  - 01.virtual-threads
  - 01.jvm-memory-and-gc
---

# Java 27: Current Features and Platform Capabilities

> **TL;DR.** Java 27 is the current non-LTS release from 2026-09-15. Build on Java 27
> with Spring Boot 4.2.1 and Spring Framework 7.1.1. Java 27 makes G1 the default
> collector in all environments, turns compact object headers on by default, adds
> hybrid post-quantum TLS 1.3 key exchange, HTTP/3 in the HTTP Client, any-GC AOT object
> caching, and in-process JFR data redaction. Use Java 27 as the single pinned runtime
> in this repository.

## 1. Overview and why it matters

Java 27 is a feature release of the Java SE platform. It follows the six-month release
cadence: Java 26 shipped on 2026-03-17, and Java 27 shipped as GA on 2026-09-15
([OpenJDK JDK 27](https://openjdk.org/projects/jdk/27/)). Java 27 is not an LTS
release; Java 27 is the current LTS. This book targets **Java 27** because it is the
latest GA release, and every example, lab, and dependency baseline is pinned to it.

Java 27 matters to backend engineers because the platform now gives production
servers safer and smaller defaults without extra flags:

- **Garbage collection:** G1 is the default collector in every environment, including
  small heaps and single-CPU containers (JEP 523). G1 also gets throughput and
  large-heap improvements (JEP 522).
- **Heap layout:** compact object headers are the default on 64-bit JVMs, reducing
  headers from 96 bits to 64 bits (JEP 534).
- **Network security:** TLS 1.3 clients and servers using `javax.net.ssl` enable the
  hybrid `X25519MLKEM768` key-exchange group by default (JEP 527).
- **HTTP:** the `HttpClient` API supports HTTP/3 through `HttpClient.Version.HTTP_3`
  (JEP 517).
- **Startup and warmup:** the AOT cache works with any garbage collector, including
  ZGC, through a GC-agnostic streamable cache (JEP 516).
- **Diagnostics:** JFR redacts command-line arguments, environment variables, and
  system properties before data leaves the process (JEP 536).

## 2. Current Java 27 capabilities

### 2.1 Language

Java 27 language features used in this book:

- **Records** give compact immutable data carriers with generated constructors,
  accessors, `equals`, `hashCode`, and `toString`.
- **Pattern matching** includes `instanceof` patterns, record patterns, and `switch`
  pattern matching with `case null` and guarded `when` clauses.
- **Sealed types** restrict which classes may extend a type, so exhaustive `switch`
  over a sealed hierarchy is checked at compile time.
- **Primitive patterns (JEP 532, fifth preview)** let `instanceof` and `switch`
  match primitive values and nested primitive record components. They require
  `--enable-preview` at compile time and run time. Do not use them in shared
  production code ([JEP 532](https://openjdk.org/jeps/532)).
- **Lazy constants (JEP 531, preview)** introduce `java.lang.LazyConstant` for
  deferred, thread-safe initialization of immutable values. Preview only; require
  `--enable-preview`.

### 2.2 Virtual threads, scoped values, and structured concurrency

- **Virtual threads (JEP 444)** give cheap, thread-per-task concurrency through
  `Thread.ofVirtual()`, `Thread.startVirtualThread(...)`, and
  `Executors.newVirtualThreadPerTaskExecutor()`. Blocking inside `synchronized` blocks
  and `Object.wait()` unmounts the virtual thread from its carrier (JEP 491).
- **Scoped values (JEP 506, final in Java 27)** provide immutable, inherited,
  bounded-lifetime context through `ScopedValue.where(...).call(...)` and
  `ScopedValue.where(...).run(...)`.
- **Structured concurrency (JEP 533, seventh preview)** uses
  `StructuredTaskScope.open(...)` with `Joiner` policies to fork, join, cancel, and
  await related tasks as one unit. It requires `--enable-preview`.

### 2.3 Garbage collectors and memory

- **G1 is the default collector in all environments** (JEP 523). When no collector
  is selected on the command line, HotSpot chooses G1 even in small containers.
  Explicit collector options still override the default.
- **G1 throughput (JEP 522)** — JDK 27 removes contention in the card table,
  expands heap-size limits for G1 regions, and reduces remembered-set updates.
- **Compact object headers are the default on 64-bit JVMs** (JEP 534). Object headers
  shrink from 96 bits to 64 bits, saving heap and improving locality. Disable them
  only if a diagnostic tool requires the larger layout:
  `-XX:-UseCompactObjectHeaders`.
- **ZGC and Shenandoah** remain selectable collectors. ZGC has a single
  generational mode; Shenandoah defaults to generational mode.

### 2.4 Runtime, security, and tooling

- **Hybrid TLS 1.3 key exchange (JEP 527)** combines ML-KEM with ECDHE. Three groups
  are available: `X25519MLKEM768`, `SecP256r1MLKEM768`, and `SecP384r1MLKEM1024`.
  Only `X25519MLKEM768` is enabled by default. Configure the list with the system
  property `jdk.tls.namedGroups` or `SSLParameters.setNamedGroups(...)`.
- **HTTP/3 in `HttpClient` (JEP 517)** is opt-in per client or request:
  `HttpClient.newBuilder().version(HttpClient.Version.HTTP_3).build()`; requests
  fall back to HTTP/2 or HTTP/1.1 when the server does not support HTTP/3.
- **AOT object caching (JEP 516)** stores cached objects in a GC-agnostic format that
  streams into memory for any collector. Training with ZGC, non-compressed oops, or
  a heap larger than 32 GB selects the streamable format.
- **JFR in-process data redaction (JEP 536)** redacts sensitive command-line
  arguments and the initial values of environment variables and system properties by
  default. Customize with
  `-XX:FlightRecorderOptions=redact-argument=...`, `redact-key=...` using glob
  filters.
- **Final-field reflection warnings (JEP 500)** make deep reflection on `final`
  fields warn by default; prefer normal constructors and accessors.
- **JFR method profiling (JEP 518, 520)**, **AOT method profiling (JEP 515)**, and
  **CPU-time profiling on Linux (JEP 509, experimental)** are available for
  production-safe profiling.

### 2.5 Library and build baseline

The backend stack is pinned as one compatible line:

| Component | Version | Notes |
|---|---|---|
| Java | 27 | GA 2026-09-15; non-LTS; Java 27 is LTS |
| Spring Boot | 4.2.1 | BOM managed |
| Spring Framework | 7.1.1 | Core container, Web MVC, testing |
| JUnit | 6.1.3 | Test platform |
| Testcontainers | 2.0.5 | Integration testing |
| Gradle | 9.9.4 | Wrapper version in all labs |

## 3. Modern usage

The verified lab in `code/java27-overview` builds with the Java 27 toolchain:

```kotlin
// code/java27-overview/build.gradle.kts (excerpt)
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(27))
    }
}
```

Run the lab with the pinned wrapper:

```bash
cd code/java27-overview
./gradlew test
```

The lab runs on Java 27 and tests current APIs, including `ScopedValue`, flexible
constructor bodies, HKDF key derivation, and module imports. A platform test asserts the
Java 27 feature release, `HttpClient.Version.HTTP_3`, and G1 as the default collector
when no collector flag is passed. Compact object headers are a JVM default and are not
observable through the standard management API, so the lab does not probe them
directly.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / JEP | Use it for |
|---|---|---|
| Default collector | G1 in all environments (JEP 523) | Predictable GC in containers and small heaps without flags |
| Compact object headers | Default on 64-bit JVMs (JEP 534) | Smaller heap footprint; no flag needed |
| G1 throughput | JEP 522 | Better G1 performance on large heaps and card-table-heavy workloads |
| Post-quantum TLS 1.3 | `javax.net.ssl`; `X25519MLKEM768` default (JEP 527) | Hybrid key exchange against harvest-now-decrypt-later attacks |
| HTTP/3 | `HttpClient.Version.HTTP_3` (JEP 517) | Opt-in HTTP/3 with fallback |
| AOT object caching | GC-agnostic streamable cache (JEP 516) | Faster startup and warmup with any GC |
| JFR redaction | `-XX:FlightRecorderOptions` `redact-argument`, `redact-key` (JEP 536) | Safe recording sharing |
| Primitive patterns | `--enable-preview` (JEP 532, preview) | Experiments only |
| Lazy constants | `--enable-preview` (JEP 531, preview) | Experiments only |
| Structured concurrency | `StructuredTaskScope` with `--enable-preview` (JEP 533, preview) | Experiments only |

## 5. Alternatives and trade-offs

Java 27 is the latest GA release, and Java 27 is the current LTS. Choose **Java 27**
for this book's stack and for teams that want the newest platform capabilities and
can adopt a non-LTS release on the six-month cadence. Choose **Java 27** when an
organization requires a long support window and cannot update every six months. Do
not mix toolchains: all modules in a build should use the same feature release, and
preview features must not leak into shared production artifacts.

## 6. When to use, and when not to

Use Java 27 when you build or run the Spring Boot 4.2.1 backend in this book. Use the
new defaults (G1, compact headers, hybrid TLS) without extra flags. Use
`HttpClient.Version.HTTP_3` only when the target server and network support HTTP/3;
otherwise keep the default HTTP/2 preference. Use JFR redaction defaults and add
explicit `redact-argument`/`redact-key` filters for application-specific secrets. Do
not use preview features in production libraries.

## 7. Common mistakes and pitfalls

- **Assuming compact headers need a flag.** They are the default in Java 27; use
  `-XX:-UseCompactObjectHeaders` only to diagnose an incompatible tool.
- **Assuming Serial GC in small containers.** Java 27 selects G1 by default in all
  environments (JEP 523); specify a collector explicitly when you want another one.
- **Blocking TLS interoperability with hybrid groups.** If a peer does not support
  `X25519MLKEM768`, adjust `jdk.tls.namedGroups` for that endpoint.
- **Expecting HTTP/3 without opt-in.** Set `HttpClient.Version.HTTP_3` on the client
  or request; default remains HTTP/2.
- **Leaving preview features in production code.** JEP 532 and JEP 533 require
  `--enable-preview` and can change between releases.
- **Treating final fields as mutable through reflection.** Deep reflection on final
  fields emits warnings under JEP 500; use constructors and accessors.

## 8. Decision guide

| Need | Choice |
|---|---|
| Latest GA runtime for this book | Java 27 |
| Long support window | Java 27 |
| Container or small-heap GC | Default G1 (explicit flag only when required) |
| Post-quantum TLS | Default `X25519MLKEM768`; configure named groups when needed |
| Faster startup with ZGC | AOT object cache with GC-agnostic format (JEP 516) |
| Safe JFR sharing | Default redaction plus `redact-argument` / `redact-key` filters |

## 9. Production checklist

- [ ] Toolchain and runtime are Java 27; build and CI use the same feature release.
- [ ] No preview features are enabled in production artifacts.
- [ ] GC choice is explicit only where measurements justify it; otherwise G1 default.
- [ ] Heap sizing is validated with compact object headers enabled.
- [ ] TLS clients and servers interoperate with `X25519MLKEM768`; fallback group list
      is tested for external peers.
- [ ] HTTP/3 is enabled only where the server supports it.
- [ ] JFR recordings never contain unredacted secrets; custom filters are tested.
- [ ] Startup uses AOT cache training with a representative GC and heap.

## 10. Self-check

1. When did Java 27 reach GA, and which Java release is the current LTS?
2. Which garbage collector does HotSpot select by default in Java 27 when no flag is
   given?
3. What is the object-header size with compact object headers enabled, and how do you
   disable them?
4. Which hybrid TLS group is enabled by default, and which two groups are available
   but off by default?
5. How do you request HTTP/3 for a `HttpClient` request?
6. What does JEP 516 change about AOT cache format and GC support?
7. Which JFR data does JEP 536 redact by default, and which options customize it?
8. Which Java 27 features are previews, and what flag do they require?
9. Why does this repository prefer Java 27 over the current LTS?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [OpenJDK JDK 27](https://openjdk.org/projects/jdk/27/) | official | GA date; JEP list | 2026-12-23 |
| 2 | [OpenJDK JDK 26](https://openjdk.org/projects/jdk/26/) | official | GA date; JEP 516, 517, 522, 500 | 2026-12-23 |
| 3 | [JEP 523 G1 Default](https://openjdk.org/jeps/523) | official | G1 default in all environments | 2026-12-23 |
| 4 | [JEP 527 Post-Quantum Hybrid TLS](https://openjdk.org/jeps/527) | official | X25519MLKEM768 default; named groups | 2026-12-23 |
| 5 | [JEP 534 Compact Object Headers Default](https://openjdk.org/jeps/534) | official | 64-bit headers default; disable flag | 2026-12-23 |
| 6 | [JEP 536 JFR In-Process Data Redaction](https://openjdk.org/jeps/536) | official | Redaction defaults and filters | 2026-12-23 |
| 7 | [JEP 516 AOT Object Caching for Any GC](https://openjdk.org/jeps/516) | official | GC-agnostic streamable cache | 2026-12-23 |
| 8 | [JEP 517 HTTP/3](https://openjdk.org/jeps/517) | official | `HttpClient.Version.HTTP_3` | 2026-12-23 |
| 9 | [JEP 522 G1 Throughput](https://openjdk.org/jeps/522) | official | G1 card table, heap, remembered sets | 2026-12-23 |
| 10 | [JEP 531 Lazy Constants](https://openjdk.org/jeps/531) | official | Preview lazy constants | 2026-12-23 |
| 11 | [JEP 532 Primitive Patterns](https://openjdk.org/jeps/532) | official | Fifth preview primitive patterns | 2026-12-23 |
| 12 | [JEP 533 Structured Concurrency](https://openjdk.org/jeps/533) | official | Seventh preview structured concurrency | 2026-12-23 |
| 13 | [JEP 500 Final-Field Reflection Warnings](https://openjdk.org/jeps/500) | official | Integrity by default; final fields | 2026-12-23 |
| 14 | [Spring Boot 4.2.1](https://docs.spring.io/spring-boot/4.2/reference/) | official | Version baseline | 2026-12-23 |
| 15 | Research packet `sources/excerpts/01-java-27-overview.md` | internal | Source and lab notes | 2026-12-23 |

## 12. Changelog

- 2026-12-23: rewrote the chapter for Java 27 and latest-only coverage; added JDK 26
  and JDK 27 capabilities, current API map, and refreshed sources for re-verification.
