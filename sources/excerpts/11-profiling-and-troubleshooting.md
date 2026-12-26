---
id: packet.11.profiling-and-troubleshooting
chapter: 11.profiling-and-troubleshooting
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Profiling and Troubleshooting JVM Applications

## Official excerpts (accessed 2026-12-23)

- Java SE 27 jfr Command Reference — https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html
  - `jfr print` prints a recording; `jfr view` displays aggregated event data; `jfr summary` prints summary statistics; `jfr metadata` prints event metadata; `jfr configure` configures a `.jfc` settings file; `jfr scrub` removes events; `jfr assemble` combines chunk files.
- Java SE 27 jcmd Command Reference — https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html
  - `Thread.print` prints all platform threads and mounted virtual threads with stack traces; `Thread.dump_to_file` prints all threads to a file.
  - `JFR.start` starts a flight recording; `GC.heap_dump` generates an HPROF heap dump; `GC.class_histogram` prints a class histogram; `VM.info` prints JVM information.
  - The reference marks `GC.heap_dump` as high-impact because its impact depends on heap size and content and it requests a full GC unless `-all` is specified.
- Java SE 27 jstack Command Reference — https://docs.oracle.com/en/java/javase/27/docs/specs/man/jstack.html
  - `jstack` prints Java thread stack traces for a Java process, core file, or remote debug server.
- JEP 328: Flight Recorder — https://openjdk.org/jeps/328
  - Flight Recorder is a low-overhead diagnostics framework integrated into HotSpot for recording runtime and application events.
- JEP 349: JFR Event Streaming — https://openjdk.org/jeps/349
  - JFR event streaming exposes recording data through a streaming API so tools and applications can consume events continuously.
- JEP 509: JFR CPU-Time Profiling (Experimental) — https://openjdk.org/jeps/509
  - JEP 509 adds experimental JFR CPU-time profiling; JFR CPU-time profiling is marked experimental in JDK 27 documentation.
- JEP 515: Ahead-of-Time Method Profiling — https://openjdk.org/jeps/515
  - JEP 515 provides ahead-of-time method profiling data to improve startup and warmup for AOT configurations.
- JEP 518: JFR Cooperative Sampling — https://openjdk.org/jeps/518
  - JEP 518 improves JFR sampling by making sampling more cooperative with application threads.
- JEP 520: JFR Method Timing & Tracing — https://openjdk.org/jeps/520
  - JEP 520 adds JFR method timing and tracing events.
- JEP 536: JFR In-Process Data Redaction — https://openjdk.org/jeps/536
  - Status: Closed / Delivered, Release 27. JFR redacts many kinds of sensitive information by default, including command-line arguments and initial values of environment variables and system properties, before the recording leaves the process.
  - Filters can be configured with `-XX:FlightRecorderOptions` sub-options `redact-argument` and `redact-key`.
- Java SE 27 Troubleshooting Guide — https://docs.oracle.com/en/java/javase/27/troubleshoot/
  - Oracle publishes the Java SE 27 Troubleshooting Guide covering JVM diagnostics and troubleshooting.
- Java SE 27 Troubleshooting Guide: Diagnostic Tools — https://docs.oracle.com/en/java/javase/27/troubleshoot/diagnostic-tools.html
  - The troubleshooting guide has a diagnostic tools chapter for collecting JVM evidence.
- async-profiler — https://github.com/async-profiler/async-profiler
  - async-profiler is a sampling CPU and heap profiler for Java using AsyncGetCallTrace and perf_events; it also monitors non-Java threads such as GC and JIT compiler threads.

## Books (in-scope locators)

- *Troubleshooting Java* 2e: reading thread dumps, heap dumps, GC logs, and profilers.
- *Java Performance* 2e: profiling methodology, JMH, JFR, and performance analysis.
- *Release It!* 2e: diagnosing instability, resource pools, and slow dependencies.

## Lab evidence (`code/java-observability/`, 2026-12-23)

- `jvm.JfrRecorderTest` (3 tests): registers a custom JFR event type with metadata; records `IncidentMarker`, `jdk.GarbageCollection`, and `jdk.InitialSystemProperty` events into a `.jfr` file and reads them through `RecordingFile`; verifies default in-process redaction hides a test system-property secret value.
- `jvm.DeadlockDetectorTest` (2 tests): reports no deadlock for healthy threads; creates two virtual-thread-safe platform daemon threads holding two `ReentrantLock`s in opposite order, detects both deadlocked thread IDs and names through `ThreadMXBean.findDeadlockedThreads`, then interrupts and verifies deadlock detection clears.
- `jvm.GcDiagnosticsTest` (4 tests) and `jvm.GcLogParserTest` (3 tests) provide GC snapshot and GC-log evidence used in incident triage.
- Lab artifacts under `observability/` include a runbook and postmortem template with section validation (`slo.SloArtifactsTest`, 4 tests).
- Lab totals: 41 tests on Java 27 and Spring Boot 4.2.1.
