---
id: packet.01-java-25-overview
chapter: 01.java-25-overview
created: 2026-12-17
updated: 2026-12-22
versions: { java: "25", spring_boot: "4.2.1" }
status: complete
---

# Research Packet: Java 25 LTS — What's New and What Changed

## Questions to answer

1. What is JDK 25, when was it released, and why is it the LTS baseline?
2. Which JEPs are final, preview, incubator or experimental in JDK 25?
3. Which three final language libraries matter most for backend services, and how are
   they used correctly?
4. What is removed, deprecated for removal, or behaviorally changed in JDK 25?
5. How does Spring Boot 4.2 relate to Java 25 (supported range, Framework baseline)?

## Official sources (tier 1)

### openjdk-jdk25: JDK 25 project page
- URL: https://openjdk.org/projects/jdk/25/
- Version: JDK 25 GA
- Accessed: 2026-12-17
- Locator: intro, Features, Schedule
- Verbatim excerpt:
  > "JDK 25 reached General Availability on 16 September 2025."
  > "JDK 25 will be a long-term support (LTS) release from most vendors."
  > Features (complete list from the page): 470 PEM Encodings of Cryptographic Objects
  > (Preview); 502 Stable Values (Preview); 503 Remove the 32-bit x86 Port; 505
  > Structured Concurrency (Fifth Preview); 506 Scoped Values; 507 Primitive Types in
  > Patterns, instanceof, and switch (Third Preview); 508 Vector API (Tenth Incubator);
  > 509 JFR CPU-Time Profiling (Experimental); 510 Key Derivation Function API; 511
  > Module Import Declarations; 512 Compact Source Files and Instance Main Methods;
  > 513 Flexible Constructor Bodies; 514 Ahead-of-Time Command-Line Ergonomics; 515
  > Ahead-of-Time Method Profiling; 518 JFR Cooperative Sampling; 519 Compact Object
  > Headers; 520 JFR Method Timing & Tracing; 521 Generational Shenandoah.

### openjdk-jep506: JEP 506 Scoped Values
- URL: https://openjdk.org/jeps/506
- Version: Release 25, Status: Closed / Delivered
- Accessed: 2026-12-17
- Locator: Summary, History, Description
- Verbatim excerpt:
  > "Introduce scoped values, which enable a method to share immutable data both with
  > its callees within a thread, and with child threads. Scoped values are easier to
  > reason about than thread-local variables. They also have lower space and time costs,
  > especially when used together with virtual threads (JEP 444) and structured
  > concurrency (JEP 505)."
  > "We here propose to finalize the scoped values API in JDK 25, with one small
  > change: The ScopedValue.orElse method no longer accepts null as its argument."
  > "A scoped value is written once, and is available only for a bounded period during
  > execution of the thread."
  > "After the run method finishes, the binding is destroyed."
  > "The ScopedValue API ... also provides a call method which returns a value and may
  > also throw an exception."
  > "Additionally, we can bind multiple scoped values at a call site:
  > where(X, v).where(Y, w).run(() -> ... )"
  > Nested example: `bar` reads `X` as "hello", binds "goodbye" for `baz`, then reads
  > "hello" again after `baz` returns; after `foo` exits, `X` reverts to unbound.
  > "Reading a scoped value with get is often as fast as reading a local variable,
  > regardless of the stack distance between caller and callee."

### openjdk-jep512: JEP 512 Compact Source Files and Instance Main Methods
- URL: https://openjdk.org/jeps/512
- Version: Release 25, Status: Closed / Delivered
- Accessed: 2026-12-17
- Locator: Summary, History, Description
- Verbatim excerpt:
  > "We here propose to finalize the feature in JDK 25, renaming simple source files to
  > compact source files..."
  > "The new IO class for basic console I/O is now in the java.lang package rather than
  > the java.io package. Thus it is implicitly imported by every source file."
  > "The static methods of the IO class are no longer implicitly imported into compact
  > source files. Thus invocations of these methods must name the class, e.g.,
  > IO.println("Hello, world!")..."
  > "The implementation of the IO class is now based upon System.out and System.in
  > rather than the java.io.Console class."
  > `void main() { IO.println("Hello, World!"); }`
  > "Every compact source file is considered to import the java.base module
  > automatically, as if the declaration import module java.base; appears at the start
  > of every compact source file."
  > "Allow main to be non-static, and drop the requirements for public and an array
  > parameter."
  > "If the class declares or inherits a main method with a String[] parameter then the
  > launcher chooses that method. Otherwise, if the class declares or inherits a main
  > method with no parameters then the launcher chooses that method."

### openjdk-jep513: JEP 513 Flexible Constructor Bodies
- URL: https://openjdk.org/jeps/513
- Version: Release 25, Status: Closed / Delivered
- Accessed: 2026-12-17
- Locator: Summary, Description, Syntax
- Verbatim excerpt:
  > "In the body of a constructor, allow statements to appear before an explicit
  > constructor invocation, i.e., super(...) or this(...). Such statements cannot
  > reference the object under construction, but they can initialize its fields and
  > perform other safe computations."
  > "This change allows us to write readable constructors that validate their arguments
  > before invoking superclass constructors."
  > "A constructor body now has two distinct phases: The prologue is the code before
  > the invocation of the next constructor, and the epilogue is the code after that
  > invocation."
  > "A return statement is permitted in the epilogue of a constructor body, but it must
  > not include an expression... It is a compile-time error for a return statement to
  > appear in the prologue."
  > "Throwing an exception in the prologue or epilogue of a constructor body is
  > permitted. Throwing an exception in the prologue will be typical in fail-fast
  > scenarios."

### openjdk-jep511: JEP 511 Module Import Declarations
- URL: https://openjdk.org/jeps/511
- Version: Release 25, Status: Closed / Delivered
- Accessed: 2026-12-17
- Locator: Summary, Description
- Verbatim excerpt:
  > "Enhance the Java programming language with the ability to succinctly import all of
  > the packages exported by a module. This simplifies the reuse of modular libraries,
  > but does not require the importing code to be in a module itself."
  > `import module M;`
  > "import module java.base has the same effect as 54 on-demand package imports, one
  > for each of the packages exported by the java.base module."
  > "Resolving ambiguities is straightforward: Use another import declaration." (a
  > single-type import shadows the ambiguous name)
  > "import module can be used in any source file, whether or not that file is part of
  > the definition of an explicit module."

### openjdk-jep510: JEP 510 Key Derivation Function API
- URL: https://openjdk.org/jeps/510
- Version: Release 25, Status: Closed / Delivered
- Accessed: 2026-12-17
- Locator: Summary, History, Description, Example
- Verbatim excerpt:
  > "Introduce an API for Key Derivation Functions (KDFs), which are cryptographic
  > algorithms for deriving additional keys from a secret key and other data."
  > "We proposed the KDF API as a preview feature in JEP 478 and delivered it in JDK
  > 24. We here propose to finalize the API in JDK 25, without change."
  > "We define a new class, javax.crypto.KDF, to represent key derivation functions."
  > "The HKDF algorithm, which is the only KDF we intend to include at this time, does
  > not require a KDFParameters object."
  > "non-Goals: It is not a goal to make the existing implementations of the
  > Password-Based Key Derivation Functions PBKDF1 and PBKDF2 available via the new KDF
  > API. These implementations will remain available via the existing SecretKeyFactory
  > API."
  > Example:
  > `KDF hkdf = KDF.getInstance("HKDF-SHA256");`
  > `AlgorithmParameterSpec params = HKDFParameterSpec.ofExtract().addIKM(initialKeyMaterial).addSalt(salt).thenExpand(info, 32);`
  > `SecretKey key = hkdf.deriveKey("AES", params);`

### openjdk-jep519: JEP 519 Compact Object Headers
- URL: https://openjdk.org/jeps/519
- Version: Release 25, Status: Closed / Delivered
- Accessed: 2026-12-17
- Locator: Summary, Non-Goals, Motivation, Description
- Verbatim excerpt:
  > "Change compact object headers from an experimental feature to a product feature."
  > "It is not a goal to make compact object headers be the default object-header layout."
  > Motivation reports e.g. "the SPECjbb2015 benchmark uses 22% less heap space and 8%
  > less CPU time" and JSON parser benchmark "runs in 10% less time".
  > "The first option, -XX:+UnlockExperimentalVMOptions, will no longer be needed once
  > they are a product feature."

### Other JDK 25 JEPs (summaries verified from each JEP page)
- JEP 470 (Preview): "an API for encoding objects that represent cryptographic keys,
  certificates, and certificate revocation lists into the widely-used Privacy-Enhanced
  Mail (PEM) transport format, and for decoding from that format back into objects."
- JEP 502 (Preview): "stable values, which are objects that hold immutable data. Stable
  values are treated as constants by the JVM, enabling the same performance
  optimizations that are enabled by declaring a field final. Compared to final fields,
  however, stable values offer greater flexibility as to the timing of their
  initialization."
- JEP 503: "Remove the source code and build support for the 32-bit x86 port. This port
  was deprecated for removal in JDK 24 (JEP 501)..."
- JEP 505 (Fifth Preview): "structured concurrency ... treats groups of related tasks
  running in different threads as single units of work..."
- JEP 507 (Third Preview): "allowing primitive types in all pattern contexts, and extend
  instanceof and switch to work with all primitive types."
- JEP 508 (Tenth Incubator): vector computations compiled at runtime to optimal vector
  instructions.
- JEP 509 (Experimental): JFR CPU-time profiling on Linux.
- JEP 514: simplifies commands for ahead-of-time caches.
- JEP 515: method-execution profiles from a previous run are available at JVM start.
- JEP 518: JFR async stack sampling at safepoints.
- JEP 520: JFR method timing and tracing via bytecode instrumentation.
- JEP 521: Generational mode of Shenandoah becomes a product feature.

### jdk25-release-notes and jdk25-migration-guide
- URL: https://www.oracle.com/java/technologies/javase/25all-relnotes.html ;
  https://docs.oracle.com/en/java/javase/25/migrate/index.html ;
  https://docs.oracle.com/en/java/javase/25/migrate/removed-apis.html
- Accessed: 2026-12-17
- Verbatim excerpt:
  > Release notes: "Removed Features and Options", "Deprecated Features and Options".
  > Migration guide (Removed APIs, section 4): "Run jdeprscan --release 25 -l
  > --for-removal to get the list of APIs that are marked for removal in JDK 25."
  > APIs removed in Java SE 25: method `javax.swing.plaf.synth.SynthLookAndFeel.load`
  > (the `load(URL)` overload; the `load(InputStream, Class)` overload remains);
  > constructor `javax.swing.plaf.basic.BasicSliderUI.<init>()`.
  > Deprecated for removal in JDK 25: XML Interchange in JMX DescriptorSupport; various
  > permission classes; `java.locale.useOldISOCodes` property deprecated (no effect when
  > set to true, warning shown); `-XX:UseCompressedClassPointers` option deprecated.

### spring-boot-system-requirements
- URL: https://docs.spring.io/spring-boot/system-requirements.html
- Version: Spring Boot 4.2.0
- Accessed: 2026-12-17
- Verbatim excerpt:
  > "Spring Boot 4.2.0 requires at least Java 17 and is compatible with versions up to
  > and including Java 27. Spring Framework 7.1.0 or above is also required."
  > Gradle: "Gradle 8.x (8.14 or later) and 9.x"; Maven: "3.6.3 or later".
  > Servlet containers: Tomcat 11.0.x, Jetty 12.1.x (Servlet 6.1). GraalVM 25 or above.

### spring-boot-4-2-announcement / spring-boot-4-2-release-notes
- URL: https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now ;
  https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes
- Accessed: 2026-12-17
- Verbatim excerpt:
  > "Spring Boot 4.2.0 released ... November 19, 2026".
  > Highlights: AMQP 1.0 support; opt-in OpenTelemetry semantic conventions;
  > SSL bundle support for LDAP; buildpack image-based build caches; Ubuntu 26.04
  > default builder; faster startup of executable jars.
  > "This release also deprecates RestTemplate and TestRestTemplate support, in favor
  > of RestClient and RestTestClient, and Apache Pulsar support."

## Books (tier 2)

No book in the library covers Java 25 final features in detail (Core Java 14e 2026 and
Modern Concurrency in Java 2025 cover Java 21-24 era features). Java 25 content is
sourced from official JEPs/API docs only. Book locators are added in later chapters
(virtual threads, language features, JVM performance).

## Supplementary sources (tier 3)

None used for this chapter. Official JEPs and release pages cover every claim.

## Open questions / contradictions

- JEP 519 says compact object headers are a product feature but explicitly not the
  default layout; the flag `-XX:+UseCompactObjectHeaders` is required. Do not claim it
  is on by default.
- Local runtime is Temurin `25.0.5.1` (2026-11-17) while the JDK 25 project page shows GA
  on 2025-09-16; both refer to the same feature release 25, patched.

## 2026-12-22 refresh (Spring Boot 4.2.1)

### spring-boot-4-2-1-release-notes: GitHub release v4.2.1
- URL: https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1
- Version: Spring Boot 4.2.1
- Published: 2026-12-18T09:49:46Z
- Accessed: 2026-12-22
- Locator: Attention Required; Dependency Upgrades
- Verbatim excerpt:
  > "Spring Boot no longer enables gRPC reflection by default. If you're upgrading an
  > application that uses gRPC reflection you now need to set
  > `spring.grpc.server.reflection.enabled` to `true`."
  > Dependency upgrades include "Spring Framework 7.1.1", "Spring Security 7.2.1",
  > "Spring Kafka 4.2.1", "Spring Data Bom 2026.1.1", "Hibernate 7.4.18.Final",
  > "Jackson Bom 3.1.9", and "Tomcat 11.0.30".

### Maven Central metadata
- URLs: https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-starter-parent/maven-metadata.xml ;
  https://repo1.maven.org/maven2/org/springframework/spring-core/maven-metadata.xml
- Accessed: 2026-12-22
- Excerpt: `spring-boot-starter-parent` lists `<release>4.2.1</release>`; `spring-core`
  lists `<release>7.1.1</release>`.

### spring-boot-system-requirements (re-checked 2026-12-22)
- URL: https://docs.spring.io/spring-boot/system-requirements.html
- Accessed: 2026-12-22
- Note: page still labels "Spring Boot 4.2.0" and states Java 17+, compatible up to and
  including Java 27; Spring Framework 7.1.0 or above required; Gradle 8.14+ / 9.x; Maven
  3.6.3+; Tomcat 11.0.x / Jetty 12.1.x (Servlet 6.1); GraalVM 25 or above. The 4.2.1
  patch release upgrades to Spring Framework 7.1.1; the 4.2 line requirements stand.
