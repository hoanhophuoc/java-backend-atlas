---
id: packet.11.jvm-gc-tuning
chapter: 11.jvm-gc-tuning
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Garbage Collection Tuning: G1, ZGC, Generational ZGC

## Official excerpts (accessed 2026-12-23)

- JEP 523: Make G1 the Default Garbage Collector in All Environments — https://openjdk.org/jeps/523
  - Status: Closed / Delivered, Release 27. When no garbage collector is specified on the command line, the HotSpot JVM always selects G1.
  - A collector chosen explicitly on the command line always overrides the JVM's selection; the JEP does not prohibit explicit collector choice.
- JEP 522: G1 GC: Improve Throughput by Reducing Synchronization — https://openjdk.org/jeps/522
  - Status: Closed / Delivered, Release 26. It increases application throughput when using G1 by reducing synchronization required between application threads and GC threads, and reduces the size of injected code for G1 write barriers.
  - It maintains the overall G1 architecture with no changes to user interaction; JDK 27 includes the delivered change.
- JEP 534: Compact Object Headers by Default — https://openjdk.org/jeps/534
  - Status: Closed / Delivered, Release 27. Compact object headers become the default object header layout in HotSpot and reduce object headers from 96 bits to 64 bits on 64-bit architectures, reducing heap size, improving deployment density, and increasing data locality.
  - The old 96-bit layout is not removed; compact object headers were introduced as an alternative in JEP 450 and became a product feature in JEP 519 before becoming default.
- JEP 439: Generational ZGC — https://openjdk.org/jeps/439
  - Generational ZGC separates young and old generations to collect young objects more often.
- JEP 474: ZGC: Generational Mode by Default — https://openjdk.org/jeps/474
  - Status: Closed / Delivered, Release 23. Generational mode became the default mode of ZGC.
- JEP 490: ZGC: Remove the Non-Generational Mode — https://openjdk.org/jeps/490
  - Status: Closed / Delivered, Release 24. Non-generational ZGC mode is removed; ZGC runs in generational mode.
- JEP 189: Shenandoah: A Low-Pause-Time Garbage Collector — https://openjdk.org/jeps/189
  - Shenandoah is a low-pause-time garbage collector available in HotSpot alongside G1, ZGC, Parallel, and Serial.
- Oracle HotSpot Garbage Collection Tuning Guide, Java SE 27 — https://docs.oracle.com/en/java/javase/27/gctuning/
  - Oracle publishes the HotSpot Garbage Collection Tuning Guide for Java SE 27 (September 2026), covering garbage collection performance and tuning.
- Java SE 27 jcmd Command Reference — https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html
  - `jcmd <pid> VM.info` prints information about the JVM; `jcmd <pid> GC.heap_dump filename` generates an HPROF heap dump; `jcmd <pid> Thread.print` prints all platform threads and mounted virtual threads with stack traces.
  - `jcmd <pid> GC.class_histogram` prints a class histogram useful when investigating suspected memory leaks.
- Java SE 27 jfr Command Reference — https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html
  - The `jfr` tool prints, summarizes, views, configures, and assembles Flight Recorder files; `jfr summary file` prints summary statistics and `jfr view` displays aggregated event data.

## Books (in-scope locators)

- *Java Performance* 2e: garbage collection algorithms, G1, ZGC, JVM ergonomics, and measurement methodology.
- *Troubleshooting Java* 2e: GC logs, heap dumps, and JVM diagnostics.
- *Release It!* 2e: capacity, stability, and resource-exhaustion failure modes.

## Lab evidence (`code/java-observability/`, 2026-12-23)

- `jvm.GcDiagnosticsTest` (4 tests): snapshots runtime GC collectors, heap usage, collection count, and collection time; verifies JDK 27 runs with G1 Young Generation and G1 Old Generation by default (JEP 523); verifies container heap sizing with `-XX:MaxRAMPercentage` leaves native headroom; rejects invalid heap sizing inputs.
- `jvm.GcLogParserTest` (3 tests): parses representative `-Xlog:gc` pause lines for Young, Full, and Remark pauses; computes pause count, total pause time, longest pause, and phase counts; ignores phase-start lines and returns an empty summary for blank or unrelated logs.
- `jvm.JfrRecorderTest` (3 tests): verifies the incident-marker event metadata, records a Flight Recorder file with custom and diagnostic events, and verifies sensitive initial system-property values are redacted in-process by default in JDK 27 (JEP 536).
- Spring Boot 4.2.1 lab runs on Java 27; the build passes with 41 tests.
