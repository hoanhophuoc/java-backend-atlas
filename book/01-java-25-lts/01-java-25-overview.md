---
id: 01.java-25-overview
title: "Java 25 LTS: What's New and What Changed"
part: 01-java-25-lts
chapter: 1
level: middle
status: verified
verified_at: "2026-12-22"
versions:
  java: "25"
  spring-boot: "4.2.1"
sources:
  - id: openjdk-jdk25
    type: official
    locator: "Features, Schedule"
    url: "https://openjdk.org/projects/jdk/25/"
  - id: openjdk-jep506
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/506"
  - id: openjdk-jep510
    type: official
    locator: "Summary, Description, Example"
    url: "https://openjdk.org/jeps/510"
  - id: openjdk-jep511
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/511"
  - id: openjdk-jep512
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/512"
  - id: openjdk-jep513
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/513"
  - id: openjdk-jep519
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/519"
  - id: jdk25-release-notes
    type: official
    locator: "Removed Features and Options; Deprecated Features and Options"
    url: "https://www.oracle.com/java/technologies/javase/25all-relnotes.html"
  - id: jdk25-migration-removed-apis
    type: official
    locator: "Section 4 Removed APIs"
    url: "https://docs.oracle.com/en/java/javase/25/migrate/removed-apis.html"
  - id: spring-boot-system-requirements
    type: official
    locator: "Version requirements"
    url: "https://docs.spring.io/spring-boot/system-requirements.html"
  - id: spring-boot-4-2-announcement
    type: official
    locator: "Release post"
    url: "https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now"
  - id: spring-boot-4-2-release-notes
    type: official
    locator: "New and Noteworthy; Deprecations"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes"
  - id: spring-boot-4-2-1-release-notes
    type: official
    locator: "Dependency Upgrades"
    url: "https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1"
prerequisites: []
related: []
tags:
  - java25
  - release-notes
  - lts
---

# Java 25 LTS: What's New and What Changed

> **TL;DR** — Java 25 is the current LTS release from most vendors (GA 16 September
> 2025) and the baseline for this Bible. It finalizes four language/library features you will use in backend
> code — Scoped Values, KDF API, module imports, and compact source files — plus
> flexible constructor bodies. Compact object headers become a product feature (opt-in)
> and the 32-bit x86 port is removed. Structured concurrency, primitive patterns, stable
> values, and PEM encoding remain preview or incubator APIs; do not ship them in
> production yet. Spring Boot 4.2.1 manages Spring Framework 7.1.1, runs on Java 17–27,
> and the 4.2 line requires Spring Framework 7.1.0 or later, so Java 25 is a supported
> LTS baseline, not a hard minimum.

## 1. Why it matters / mental model

Every Java release ships in two kinds of change. **Language and library features** change
what you can write. **Runtime and JVM features** change cost, startup, and profiling.
Java 25 is an LTS release, so vendors support it for years and Spring Boot 4.2 explicitly
supports it ([JDK 25 project page](https://openjdk.org/projects/jdk/25/);
[Spring Boot system requirements](https://docs.spring.io/spring-boot/system-requirements.html);
[Spring Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1)).

What matters for backend services on Java 25:

| Area | Final feature | Backend use |
|---|---|---|
| Request context | `ScopedValue` (JEP 506) | Tenant, request id, trace context without passing parameters |
| Constructor safety | Flexible constructor bodies (JEP 513) | Validate before `super(...)`; fail fast on bad input |
| Crypto | `javax.crypto.KDF` (JEP 510) | Derive separate encryption/MAC keys from one master secret |
| Imports | `import module M;` (JEP 511) | Replace many wildcard imports with one module import |
| Small programs and scripts | Compact source files + instance `main` (JEP 512) | CLI checks, examples, migration scripts |
| Memory | Compact object headers (JEP 519) | Lower heap use when enabled with the flag |
| Profiling | JFR CPU-time profiling, method timing/tracing, cooperative sampling (JEP 509, 520, 518) | Diagnose latency on Linux |

Everything else in JDK 25 is either preview, incubator, experimental, or a removal. The
mental model: **use final features now, understand preview features, and ignore removed
platforms.**

## 2. How it works (deep dive)

### 2.1 Complete JDK 25 feature list

The JDK 25 project page lists 18 JEPs
([source](https://openjdk.org/projects/jdk/25/)):

| JEP | Title | Status in JDK 25 | Ship in production? |
|---|---|---|---|
| 470 | PEM Encodings of Cryptographic Objects | Preview API | No |
| 502 | Stable Values | Preview API | No |
| 503 | Remove the 32-bit x86 Port | Removed | n/a |
| 505 | Structured Concurrency | Fifth Preview API | No |
| 506 | Scoped Values | **Final** | Yes |
| 507 | Primitive Types in Patterns, isinstance, and switch | Third Preview | No |
| 508 | Vector API | Tenth Incubator | No |
| 509 | JFR CPU-Time Profiling | Experimental | Lab only |
| 510 | Key Derivation Function API | **Final** | Yes |
| 511 | Module Import Declarations | **Final** | Yes |
| 512 | Compact Source Files and Instance Main Methods | **Final** | Yes |
| 513 | Flexible Constructor Bodies | **Final** | Yes |
| 514 | Ahead-of-Time Command-Line Ergonomics | Final | Yes (ops) |
| 515 | Ahead-of-Time Method Profiling | Final | Yes (ops) |
| 518 | JFR Cooperative Sampling | Final | Yes (ops) |
| 519 | Compact Object Headers | **Product** (opt-in) | Yes, with flag |
| 520 | JFR Method Timing & Tracing | Final | Yes (ops) |
| 521 | Generational Shenandoah | Product | Yes (GC choice) |

### 2.2 Scoped Values (JEP 506, final)

A scoped value is a `ScopedValue<T>` container that shares immutable data with callees in
the same thread and with child threads. Unlike `ThreadLocal`, it has no `set`. You bind
it with `ScopedValue.where(name, value).run(...)` or `.call(...)`, and the binding exists
only for the lifetime of that call. When `run` finishes, the binding is destroyed
([JEP 506](https://openjdk.org/jeps/506)).

Key mechanics from JEP 506:

- **Bounded lifetime.** The value is visible only while the lambda executes, directly or
  through called methods. Reading it after the scope throws because it is unbound.
- **Nested rebinding.** An inner `where(X, "inner")` is visible only inside its nested
  scope. The outer method still sees the outer value after the inner scope returns.
- **Multiple bindings.** `where(X, v).where(Y, w).run(...)` binds both at one call site.
- **Return values.** `call(...)` returns a value and may throw; `orElse(fallback)` reads
  with a default and no longer accepts `null` in JDK 25.
- **Cheap reads.** JEP 506 states that `get` is often as fast as reading a local
  variable, regardless of stack distance.
- **Thread-local replacement for frameworks.** JEP 506's web framework example keeps one
  `ScopedValue<FrameworkContext>` and binds it around the request handler.

Use scoped values for request-scoped, read-only context: tenant id, authenticated user,
trace id, transaction metadata. Do not use them for mutable counters or caches; that is
not their contract.

### 2.3 Flexible Constructor Bodies (JEP 513, final)

Before Java 25, a constructor body had to start with `super(...)` or `this(...)`. That
forced validation after the superclass constructor ran, and made it possible for a
superclass constructor to observe uninitialized subclass fields
([JEP 513](https://openjdk.org/jeps/513)).

Java 25 splits a constructor body into two phases:

1. **Prologue** — code before the explicit invocation. It can validate arguments and
   compute values. It cannot reference the instance under construction, except to
   assign fields declared in the same class that have no initializer, with simple
   assignment.
2. **Epilogue** — code after the invocation.

Rules verified from the JEP: `return` must be empty and is legal only in the epilogue;
throwing an exception in the prologue is legal and typical for fail-fast validation;
prologues run bottom-up and epilogues top-down; an explicit constructor invocation may
not appear inside a `try` block.

### 2.4 Key Derivation Function API (JEP 510, final)

`javax.crypto.KDF` is a new final API for deriving keys from a secret and other data.
JDK 25 ships an HKDF implementation with `HKDFParameterSpec`
(`Extract`, `Expand`, `ExtractThenExpand`) ([JEP 510](https://openjdk.org/jeps/510)).

Create one `KDF` per algorithm, then derive as many keys as needed:

```java
KDF hkdf = KDF.getInstance("HKDF-SHA256");
AlgorithmParameterSpec params = HKDFParameterSpec.ofExtract()
        .addIKM(initialKeyMaterial)
        .addSalt(salt)
        .thenExpand(info, 32);
SecretKey key = hkdf.deriveKey("AES", params);
```

JEP 510 explicitly keeps PBKDF2 on `SecretKeyFactory`; the KDF API does not expose it.
Use HKDF to derive separate keys for separate purposes (for example encryption key and
MAC key) from one master secret with different `info` labels. That way one leaked
derived key does not expose the other.

### 2.5 Module Import Declarations (JEP 511, final)

`import module M;` imports on demand all public top-level classes and interfaces in the
packages exported by module `M` and by modules `M` reads transitively
([JEP 511](https://openjdk.org/jeps/511)). It works in any source file, including code on
the classpath that is not part of an explicit module. `import module java.base;` equals 54
package wildcard imports. If two module imports expose the same simple name (for example
`java.util.Date` and `java.sql.Date`), the compiler reports an ambiguous name; a single
type import resolves it by shadowing.

### 2.6 Compact Source Files and Instance `main` (JEP 512, final)

JDK 25 finalizes compact source files, instance `main` methods, and the `java.lang.IO`
class ([JEP 512](https://openjdk.org/jeps/512)):

- A file with top-level fields and methods implicitly declares a final class in the unnamed
  package.
- `main` may be non-static, need not be `public`, and may take no `String[]` parameter.
  The launcher prefers `main(String[])` if present, then `main()`.
- `IO` is in `java.lang` and is based on `System.out`/`System.in`. Its static methods are
  not auto-imported, so write `IO.println(...)`.
- Every compact source file implicitly does `import module java.base;`.

This is useful for scripts and examples, not for production service classes. Keep real
services as explicit classes in packages.

### 2.7 Runtime and JVM changes

- **Compact object headers (JEP 519)** move from experimental to a product feature, but
  the JEP explicitly does not make them the default layout. The flag is still required;
  `-XX:+UnlockExperimentalVMOptions` is no longer needed. JEP 519 cites benchmark results
  such as 22% less heap and 8% less CPU in SPECjbb2015, and 15% fewer GCs in another
  setting.
- **Generational Shenandoah (JEP 521)** becomes a product feature; it is not made the
  default mode.
- **AOT command-line ergonomics (JEP 514)** and **AOT method profiling (JEP 515)** reduce
  startup and warmup cost. JEP 515 makes method profiles from a previous run available at
  JVM start, so the JIT can generate native code sooner.
- **JFR improvements:** CPU-time profiling on Linux (JEP 509, experimental), cooperative
  stack sampling at safepoints (JEP 518), and method timing/tracing via bytecode
  instrumentation (JEP 520).

### 2.8 Preview, incubator, and experimental features

Do not depend on these in production APIs:

- **Structured concurrency (JEP 505, fifth preview)** — treat groups of tasks in different
  threads as one unit of work.
- **Primitive types in patterns (JEP 507, third preview)** — pattern matching over
  `int`, `long`, and other primitives in `instanceof` and `switch`.
- **Stable values (JEP 502, preview)** — immutable holders the JVM treats as constants,
  with flexible initialization timing.
- **PEM encodings (JEP 470, preview)** — encode/decode keys, certificates, and CRLs in
  PEM format.
- **Vector API (JEP 508, tenth incubator)** — runtime-compiled vector computations.

## 3. Modern usage (Java 25 LTS / Spring Boot 4.2)

Spring Boot 4.2 (current patch 4.2.1, managing Spring Framework 7.1.1) requires at least
Java 17, supports up to and including Java 27, and requires Spring Framework 7.1.0 or
later ([System Requirements](https://docs.spring.io/spring-boot/system-requirements.html);
[Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1)).
Recommended build setup: Gradle 9.x (supported range 8.14+ and 9.x), Maven 3.6.3+.

### 3.1 A request scope with Scoped Values

```java
public final class RequestContext {
    public static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

    public static void handle(String requestId, Runnable handler) {
        ScopedValue.where(REQUEST_ID, requestId).run(handler);
    }

    public static String currentRequestId() {
        return REQUEST_ID.orElse("no-request");
    }
}
```

Bind the value once at the boundary (HTTP filter, message listener, scheduled job). The
service and repository read it with `REQUEST_ID.get()` or `orElse(...)`, and nothing
can reset it behind your back.

### 3.2 Validate before `super` with flexible constructor bodies

```java
public AccountIdWithPrefix(String prefix, String raw) {
    if (prefix == null || prefix.isBlank()) {
        throw new IllegalArgumentException("prefix must not be blank");
    }
    if (raw == null || !raw.startsWith(prefix + ":")) {
        throw new IllegalArgumentException("raw must start with prefix");
    }
    super(raw.substring(prefix.length() + 1));
    this.prefix = prefix;
}
```

### 3.3 Derive separate keys with HKDF

```java
KDF hkdf = KDF.getInstance("HKDF-SHA256");
SecretKey encryptionKey = hkdf.deriveKey("AES", HKDFParameterSpec.ofExtract()
        .addIKM(masterSecret).addSalt(salt).thenExpand("encryption".getBytes(), 32));
SecretKey macKey = hkdf.deriveKey("AES", HKDFParameterSpec.ofExtract()
        .addIKM(masterSecret).addSalt(salt).thenExpand("mac".getBytes(), 32));
```

### 3.4 Compact scripts and module imports

```java
// examples/CompactHello.java — run with: java examples/CompactHello.java
void main() {
    IO.println("Java 25 compact source file: " + greeting());
}

String greeting() {
    return "hello from Java 25";
}
```

```java
import module java.base;   // replaces many wildcard imports
```

## 4. What changed, deprecated, or removed

| Feature / API | Status | Since | Replacement / notes |
|---|---|---|---|
| 32-bit x86 port | Removed | 25 (JEP 503) | Deprecated in 24 by JEP 501; use 64-bit platforms |
| `ScopedValue` | Final | 25 (JEP 506) | Finalized API; `orElse` no longer accepts `null` |
| `javax.crypto.KDF`, HKDF | Final | 25 (JEP 510) | Finalized without change from JDK 24 preview |
| `import module M;` | Final | 25 (JEP 511) | New import form |
| Compact source files, instance `main`, `java.lang.IO` | Final | 25 (JEP 512) | `IO` is in `java.lang`; static methods must be qualified |
| Flexible constructor bodies | Final | 25 (JEP 513) | Statements before `super(...)`/`this(...)` |
| Compact object headers | Product (opt-in) | 25 (JEP 519) | Requires the flag; not default; drop `-XX:+UnlockExperimentalVMOptions` |
| Generational Shenandoah | Product | 25 (JEP 521) | GC option |
| `SynthLookAndFeel.load(URL)` overload, no-arg `BasicSliderUI.<init>()` | Removed | 25 | Listed in JDK 25 Migration Guide removed APIs; the `load(InputStream, Class)` overload remains |
| `java.locale.useOldISOCodes` | Deprecated | 25 | Setting `true` has no effect; warning at runtime |
| JMX `DescriptorSupport` XML interchange | Deprecated for removal | 25 | JDK-8347433 |
| Various permission classes | Deprecated for removal | 25 | JDK-8348967 |
| `-XX:UseCompressedClassPointers` | Deprecated | 25 | JDK-8350753 |
| `RestTemplate`, `TestRestTemplate` support (Spring Boot) | Deprecated | Spring Boot 4.2.0 | Use `RestClient` / `RestTestClient` |
| Apache Pulsar support (Spring Boot) | Deprecated | Spring Boot 4.2.0 | Moved to Apache Pulsar Spring project |

Sources: [JDK 25 release notes](https://www.oracle.com/java/technologies/javase/25all-relnotes.html),
[JDK 25 migration guide — removed APIs](https://docs.oracle.com/en/java/javase/25/migrate/removed-apis.html),
[Spring Boot 4.2 release notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes).

Run this on your own codebase before upgrading:

```bash
jdeprscan --release 25 -l --for-removal your-lib.jar
```

The migration guide documents this command to list APIs marked for removal in JDK 25.

## 5. Alternatives and trade-offs

| Need | Option A | Option B | Choose |
|---|---|---|---|
| Request context | `ScopedValue` (final, Java 25) | `ThreadLocal` | Scoped value for read-only request data; it has bounded lifetime and no hidden mutation. `ThreadLocal` remains when you need a mutable per-thread cache. |
| Argument validation before super | Flexible constructor bodies (Java 25) | Static factory method that validates, then calls constructor | Flexible constructor bodies when a public constructor must stay; static factory when you can hide constructors. |
| Key derivation | `javax.crypto.KDF` HKDF (Java 25) | `SecretKeyFactory` PBKDF2 | HKDF for deriving keys from a high-entropy secret; PBKDF2 stays on `SecretKeyFactory` for password hashing-style use, as JEP 510 states. |
| Imports | `import module java.base;` | Individual/wildcard imports | Module import for scripts and small files; explicit imports in shared code reduce ambiguity. |
| Small programs | Compact source file (Java 25) | Explicit class | Compact for one-file tools; explicit class for anything packaged or tested. |

## 6. Decision guide

- **New backend service on Java 25 + Spring Boot 4.2:** use `ScopedValue` for request
  context, HKDF for key separation, flexible constructors for fail-fast validation. Keep
  production code on final features only.
- **Migrating from Java 21 LTS:** check `jdeprscan --release 25 -l --for-removal`, remove
  32-bit x86 build targets, then adopt the four final features incrementally.
- **Evaluating compact object headers:** test with `-XX:+UseCompactObjectHeaders` against
  your own heap and latency metrics. JEP 519 numbers are from benchmarks, not your
  service.
- **Need structured concurrency today:** it is still preview in JDK 25 (JEP 505). Do not
  put preview APIs in shared libraries; wait for finalization or isolate with feature
  flags in experiments.
- **Targeting Spring Boot 4.2:** Java 17 is the minimum and Java 27 is the maximum
  supported version. Pin Java 25 LTS for production.

## 7. Production checklist

- [ ] Build and run on a 64-bit JDK 25 LTS distribution; the 32-bit x86 port is gone.
- [ ] Add `jdeprscan --release 25 -l --for-removal` to CI or run it once on all jars.
- [ ] Use only final Java 25 features in production code; no preview/incubator APIs.
- [ ] Replace `ThreadLocal` request context with `ScopedValue` where the data is
      read-only and scope-bounded.
- [ ] Validate constructor arguments in the prologue before `super(...)`.
- [ ] Derive purpose-specific keys with distinct HKDF `info` values.
- [ ] Do not expect compact object headers by default; enable the flag explicitly and
      measure.
- [ ] On Spring Boot 4.2, replace `RestTemplate` and `TestRestTemplate` with `RestClient`
      and `RestTestClient`.
- [ ] Use Gradle 8.14+ or 9.x, or Maven 3.6.3+, as required by the Spring Boot 4.2 line.
- [ ] Keep `versions.yaml` updated when the next patch or LTS ships.

## 8. Pitfalls

- **Reading a scoped value outside its scope.** It throws because the binding is
  destroyed; use `orElse(...)` at boundaries.
- **Expecting `ScopedValue` to be mutable.** It has no `set`; rebinding is lexical and
  nested, not global.
- **Referencing `this` in a constructor prologue.** Not allowed except simple
  assignment to uninitialized fields declared in the same class; the instance is not
  constructed yet.
- **Putting a `super(...)`/`this(...)` call inside `try`.** JEP 513 forbids explicit
  constructor invocations inside a `try` block.
- **Assuming `IO` static methods are auto-imported in compact files.** JEP 512 removed
  implicit static import; write `IO.println(...)`.
- **Assuming compact object headers are on by default.** JEP 519 says they are not.
- **Using preview features in libraries.** Bytecode compiled for preview features is tied
  to the release and requires flags; keep it out of production artifacts.
- **Confusing `KDF` with password hashing.** PBKDF2 stays on `SecretKeyFactory` per
  JEP 510.

## 9. Verified example

Path: `code/java25-overview/`

- `ScopedPipeline.java`, `RequestContext.java` — `ScopedValue.bind`, `call`, nested
  rebinding, multiple bindings.
- `AccountId.java`, `AccountIdWithPrefix.java` — validation in constructor prologue.
- `HkdfKeys.java` — HKDF-SHA256 key derivation with `javax.crypto.KDF`.
- `ModuleImportDemo.java` — `import module java.base;`.
- `examples/CompactHello.java` — compact source file + instance `main` + `IO.println`.

Build and test (run on 2026-12-17 with Temurin 25.0.5.1 and Gradle 9.9.4;
re-checked 2026-12-22):

```bash
cd code/java25-overview
./gradlew build      # BUILD SUCCESSFUL — compile + 6 JUnit 6.1.3 tests pass
java examples/CompactHello.java
# Java 25 compact source file: hello from Java 25
```

## 10. Self-check

1. Why does `ScopedValue` have no `set`, and what does that buy you compared with
   `ThreadLocal`?
2. When does a scoped value binding end, and what happens if you call `get()` after that?
3. What two phases does a constructor body have in Java 25, and what is allowed in the
   prologue?
4. Which Java 25 JEP finalizes the HKDF API, and which API still handles PBKDF2?
5. What is the difference between `import module java.base;` and `import java.util.*;`?
6. When does the launcher choose an instance `main()` over `main(String[])`?
7. Is compact object headers enabled by default in JDK 25?
8. Which Java versions does Spring Boot 4.2 support?
9. Name two APIs removed or deprecated for removal in JDK 25.
10. Which JDK 25 features are preview, incubator, or experimental?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [JDK 25 project page](https://openjdk.org/projects/jdk/25/) | official | Features, Schedule | 2026-12-17 |
| 2 | [JEP 506 Scoped Values](https://openjdk.org/jeps/506) | official | Summary, Description | 2026-12-17 |
| 3 | [JEP 510 Key Derivation Function API](https://openjdk.org/jeps/510) | official | Summary, Description, Example | 2026-12-17 |
| 4 | [JEP 511 Module Import Declarations](https://openjdk.org/jeps/511) | official | Summary, Description | 2026-12-17 |
| 5 | [JEP 512 Compact Source Files and Instance Main Methods](https://openjdk.org/jeps/512) | official | Summary, Description | 2026-12-17 |
| 6 | [JEP 513 Flexible Constructor Bodies](https://openjdk.org/jeps/513) | official | Summary, Description | 2026-12-17 |
| 7 | [JEP 519 Compact Object Headers](https://openjdk.org/jeps/519) | official | Summary, Description | 2026-12-17 |
| 8 | [Consolidated JDK 25 Release Notes](https://www.oracle.com/java/technologies/javase/25all-relnotes.html) | official | Removed / Deprecated | 2026-12-17 |
| 9 | [Oracle JDK 25 Migration Guide — Removed APIs](https://docs.oracle.com/en/java/javase/25/migrate/removed-apis.html) | official | Section 4 | 2026-12-17 |
| 10 | [Spring Boot System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) | official | Version requirements | 2026-12-22 |
| 11 | [Spring Boot 4.2.0 announcement](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now) | official | Release post | 2026-12-17 |
| 11a | [Spring Boot 4.2.1 release](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1) | official | Dependency Upgrades | 2026-12-22 |
| 12 | [Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes) | official | New and Noteworthy; Deprecations | 2026-12-17 |
| 13 | Research packet `sources/excerpts/01-java-25-overview.md` | internal | full excerpts (updated 2026-12-22) | 2026-12-22 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-17: research packet and draft authored; verified example built and tested.
- 2026-12-17: independent verification passed (see
  `meta/verifications/01-java-25-overview.md`); status set to verified.
- 2026-12-22: refreshed Spring Boot pin to 4.2.1 (manages Spring Framework 7.1.1),
  re-verified requirements, and rebuilt the Java example.
