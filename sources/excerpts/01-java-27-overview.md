---
id: packet.01-java-27-overview
chapter: 01.java-27-overview
created: 2026-12-17
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", spring_framework: "7.1.1" }
status: complete
---

# Research Packet: Java 27: Current Features and Platform Capabilities

## Scope

Latest-only revision for the pinned stack: Java 27 (GA 2026-09-15), Spring Boot 4.2.1,
Spring Framework 7.1.1, Gradle 9.9.4. The chapter covers current Java 27 capabilities
only: language, virtual threads/scoped values/structured concurrency preview, G1 and
compact object headers defaults, hybrid TLS 1.3, HTTP/3, AOT object caching, and JFR
redaction.

## Official sources (tier 1, accessed 2026-12-23)

### openjdk-java-27 / openjdk-java-26
- URLs: https://openjdk.org/projects/jdk/27/ ; https://openjdk.org/projects/jdk/26/
- JDK 27 GA on 2026-09-15; JDK 26 GA on 2026-03-17.
- JDK 27 feature list: 516 AOT Object Caching for Any GC; 517 HTTP/3; 522 G1
  Throughput; 523 G1 as Default Collector in All Environments; 527 Post-Quantum Hybrid
  TLS 1.3; 531 Lazy Constants (Preview); 532 Primitive Types in Patterns (Fifth
  Preview); 533 Structured Concurrency (Seventh Preview); 534 Compact Object Headers
  by Default; 536 JFR In-Process Data Redaction; 537 Vector API (Eleventh Incubator);
  538 PEM Encodings (Preview).
- JDK 26 added JEP 500 Final-Field Reflection Warnings, JEP 504 Applet removal, and
  the same feature JEPs 516, 517, 522 delivered in 26.

### JEP 523: G1 as Default Collector in All Environments
- URL: https://openjdk.org/jeps/523
- Excerpt: "Make the Garbage-First (G1) garbage collector the default collector in all
  environments, rather than just server environments." When no collector is specified,
  HotSpot always selects G1; explicit collector flags override; no existing collector
  is deprecated or removed.

### JEP 527: Post-Quantum Hybrid TLS 1.3 Key Exchange
- URL: https://openjdk.org/jeps/527
- Excerpt: "Implementing hybrid key exchange algorithms for TLS 1.3 ... Applications
  that use the javax.net.ssl APIs will benefit by default."
- Groups: `X25519MLKEM768` (enabled by default), `SecP256r1MLKEM768`,
  `SecP384r1MLKEM1024` (not enabled by default). Configure with system property
  `jdk.tls.namedGroups` or `SSLParameters.setNamedGroups(...)`.

### JEP 534: Compact Object Headers by Default
- URL: https://openjdk.org/jeps/534
- Excerpt: "Make compact object headers the default object header layout in the HotSpot
  JVM. Compact object headers reduce object headers from 96 bits down to 64 bits on
  64-bit architectures."
- Disable with `-XX:-UseCompactObjectHeaders`; no unlock flag is required.

### JEP 536: JFR In-Process Data Redaction
- URL: https://openjdk.org/jeps/536
- Excerpt: "Redact command-line arguments and the initial values of environment
  variables and system properties in recordings ... before it leaves the process."
- Enabled by default. Customize with `-XX:FlightRecorderOptions=redact-argument=...`
  (glob filter for arguments) and `redact-key=...` (glob filter for environment and
  system-property keys, case-insensitive).

### JEP 516: AOT Object Caching for Any GC
- URL: https://openjdk.org/jeps/516
- Excerpt: cache Java objects sequentially from a GC-agnostic format for any garbage
  collector, including ZGC. Training with ZGC, `-XX:-CompressedOops`, or heap > 32 GB
  selects the streamable, GC-agnostic format.

### JEP 517: HTTP/3
- URL: https://openjdk.org/jeps/517
- Excerpt:
  `var client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_3).build();`
  Also per request: `HttpRequest.newBuilder(uri).version(HttpClient.Version.HTTP_3)`.
  Falls back when server does not support HTTP/3; HTTP/2 remains the default.

### JEP 522: G1 Throughput
- URL: https://openjdk.org/jeps/522
- Excerpt: increase application throughput with G1 by reducing synchronization
  between application threads and GC threads and reducing G1 write-barrier code size;
  no user interaction changes.

### Preview JEPs in JDK 27
- JEP 531 Lazy Constants: https://openjdk.org/jeps/531
- JEP 532 Primitive Types in Patterns (Fifth Preview): https://openjdk.org/jeps/532
- JEP 533 Structured Concurrency (Seventh Preview): https://openjdk.org/jeps/533
  - `StructuredTaskScope<T,R,R_X extends Throwable>`; `open()` default returns Void and
    throws `ExecutionException` on failure; `Joiner.allSuccessfulOrThrow()` returns
    `List<T>`; `anySuccessfulOrThrow()` returns `T`; `awaitAllSuccessfulOrThrow()`
    returns Void; `allUntil(predicate)` returns `List<Subtask<T>>`.
  - `join()` throws `ExecutionException` on subtask failure; timeout with
    `withTimeout(...)` cancels the scope and throws `ExecutionException` whose cause is
    `StructuredTaskScope.CancelledByTimeoutException`.
  - `Joiner<T,R,R_X>` has `onFork(Subtask<T>)` and `onComplete(Subtask<T>)` as default
    hooks; a custom joiner must implement `result()` and `timeout()`. The custom
    collecting joiner in the lab overrides `onComplete`, `result()`, and `timeout()`.
  - `awaitAll()` is not part of the Java 27 API.
- JEP 500 Final-Field Reflection Warnings: https://openjdk.org/jeps/500

## Stack baseline (tier 1)

- Spring Boot 4.2.1 release (2026-12-18): Spring Framework 7.1.1 across verified
  chapters and labs. Maven Central metadata verified 2026-12-23.
- Test verification (2026-12-23): all 13 labs build and test on Temurin 27.0.1.1 /
  Gradle 9.9.4; `code/java27-overview` runs 10 tests including a platform test for Java
  27, `HttpClient.Version.HTTP_3`, and default G1.

## Open questions

- None blocking. Compact object headers are a JVM default that the standard management
  API does not expose; the lab does not claim to probe them directly.
