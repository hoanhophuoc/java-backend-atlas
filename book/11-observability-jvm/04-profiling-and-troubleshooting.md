---
id: 11.profiling-and-troubleshooting
title: Profiling and Troubleshooting JVM Applications
part: 11-observability-jvm
chapter: 4
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
sources:
  - id: jdk27-jfr-man
    type: official
    locator: "Java SE 27 jfr Command Reference"
    url: "https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html"
  - id: jdk27-jcmd-man
    type: official
    locator: "Java SE 27 jcmd Command Reference"
    url: "https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html"
  - id: jdk27-jstack-man
    type: official
    locator: "Java SE 27 jstack Command Reference"
    url: "https://docs.oracle.com/en/java/javase/27/docs/specs/man/jstack.html"
  - id: jdk27-troubleshoot
    type: official
    locator: "Java SE 27 Troubleshooting Guide"
    url: "https://docs.oracle.com/en/java/javase/27/troubleshoot/"
  - id: jdk27-diagnostic-tools
    type: official
    locator: "Java SE 27 Troubleshooting Guide: Diagnostic Tools"
    url: "https://docs.oracle.com/en/java/javase/27/troubleshoot/diagnostic-tools.html"
  - id: openjdk-jep328
    type: official
    locator: "JEP 328: Flight Recorder"
    url: "https://openjdk.org/jeps/328"
  - id: openjdk-jep349
    type: official
    locator: "JEP 349: JFR Event Streaming"
    url: "https://openjdk.org/jeps/349"
  - id: openjdk-jep509
    type: official
    locator: "JEP 509: JFR CPU-Time Profiling (Experimental)"
    url: "https://openjdk.org/jeps/509"
  - id: openjdk-jep515
    type: official
    locator: "JEP 515: Ahead-of-Time Method Profiling"
    url: "https://openjdk.org/jeps/515"
  - id: openjdk-jep518
    type: official
    locator: "JEP 518: JFR Cooperative Sampling"
    url: "https://openjdk.org/jeps/518"
  - id: openjdk-jep520
    type: official
    locator: "JEP 520: JFR Method Timing & Tracing"
    url: "https://openjdk.org/jeps/520"
  - id: openjdk-jep536
    type: official
    locator: "JEP 536: JFR In-Process Data Redaction"
    url: "https://openjdk.org/jeps/536"
  - id: async-profiler
    type: official
    locator: "async-profiler: Sampling CPU and HEAP Profiler for Java"
    url: "https://github.com/async-profiler/async-profiler"
  - id: packet-11-profiling-and-troubleshooting
    type: internal
    locator: "sources/excerpts/11-profiling-and-troubleshooting.md"
prerequisites:
  - 11.jvm-gc-tuning
related:
  - 11.jvm-gc-tuning
  - 11.slo-alerting-and-runbooks
tags:
  - java
  - jvm
  - profiling
  - troubleshooting
  - jfr
  - jcmd
---

# Profiling and Troubleshooting JVM Applications

> **TL;DR.** Troubleshooting starts with a precise symptom and a narrow evidence set: metrics localize the time window, traces localize the request path, logs localize the event, and JVM tools explain CPU, allocation, locks, and GC. Java 27 provides `jfr` for recording analysis, `jcmd` for on-demand JVM diagnostics, and `jstack` for thread stack traces [Java SE 27 jfr Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html), [Java SE 27 jcmd Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html), [Java SE 27 jstack Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jstack.html). JFR in-process redaction is on by default in Java 27 (JEP 536) [JEP 536](https://openjdk.org/jeps/536).

## 1. Why it matters / mental model

Production incidents are ambiguous under stress: every dependency looks slow, every dashboard is red, and logs are noisy. A repeatable diagnostic method prevents random flag changes. The Oracle Java SE 27 Troubleshooting Guide and its diagnostic tools chapter describe collecting JVM evidence for these situations [Java SE 27 Troubleshooting Guide](https://docs.oracle.com/en/java/javase/27/troubleshoot/), [Java SE 27 Troubleshooting Guide: Diagnostic Tools](https://docs.oracle.com/en/java/javase/27/troubleshoot/diagnostic-tools.html).

A practical mental model:

1. **Define the symptom** with a time window, endpoint, and impact (for example, "p99 catalog lookup exceeds 1 s since 14:02 UTC").
2. **Localize** with metrics, traces, and logs; identify the service, pod, dependency, or deployment.
3. **Collect JVM evidence** with low-overhead tools first (`jcmd VM.info`, `Thread.print`, a short JFR recording), then heavier tools only if needed (`GC.heap_dump`).
4. **Compare with a baseline** and test one hypothesis at a time.
5. **Record the timeline and follow-up actions** in a postmortem.

Learning outcomes:

- build a JFR recording with built-in and custom events;
- use `jcmd` and `jstack` safely for thread, heap, and VM state;
- detect deadlocks programmatically and from diagnostics;
- choose between JFR, async-profiler, and heap dumps;
- protect secrets while collecting and sharing diagnostic files.

## 2. How it works (deep dive)

**JFR: low-overhead event recording.** Flight Recorder is a low-overhead diagnostics framework integrated into HotSpot that records runtime and application events [JEP 328](https://openjdk.org/jeps/328). Events are read from a recording file with `jfr print`, aggregated with `jfr view`, summarized with `jfr summary`, inspected with `jfr metadata`, configured with `jfr configure`, scrubbed, or assembled from chunks [Java SE 27 jfr Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html). JFR event streaming exposes recording data through a streaming API for continuous consumers [JEP 349](https://openjdk.org/jeps/349).

**Current JFR capabilities.** Java 27 JFR includes cooperative sampling improvements for sampling alongside application threads (JEP 518), method timing and tracing events (JEP 520), experimental CPU-time profiling (JEP 509), and ahead-of-time method profiling data to improve startup and warmup for AOT configurations (JEP 515) [JEP 518](https://openjdk.org/jeps/518), [JEP 520](https://openjdk.org/jeps/520), [JEP 509](https://openjdk.org/jeps/509), [JEP 515](https://openjdk.org/jeps/515). JFR supports custom events: a subclass of `jdk.jfr.Event` annotated with `@Name`, `@Label`, `@Description`, and `@Category` can mark application incidents; the lab's `IncidentMarker` records an incident name and step and reads it back through `RecordingFile`.

**Redaction in Java 27.** JFR redacts many kinds of sensitive information by default, including command-line arguments and initial values of environment variables and system properties, before the recording leaves the process; `-XX:FlightRecorderOptions` sub-options `redact-argument` and `redact-key` explicitly select information to redact [JEP 536](https://openjdk.org/jeps/536). This protects recordings shared across teams, but you still review recordings and configure filters for application-specific secrets.

**`jcmd` and `jstack` diagnostics.**

- `jcmd <pid> VM.info` prints JVM information.
- `jcmd <pid> Thread.print` prints all platform threads and mounted virtual threads with stack traces; `Thread.dump_to_file` writes all threads to a file [Java SE 27 jcmd Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html).
- `jcmd <pid> GC.class_histogram` prints a class histogram for suspected memory leaks.
- `jcmd <pid> GC.heap_dump filename` generates an HPROF heap dump; it is high-impact and requests a full GC unless `-all` is specified [Java SE 27 jcmd Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html).
- `jcmd <pid> JFR.start` starts a flight recording.
- `jstack` prints Java thread stack traces for a Java process, core file, or remote debug server [Java SE 27 jstack Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jstack.html).

**Deadlock detection.** `ThreadMXBean.findDeadlockedThreads()` detects cycles among monitors and ownable synchronizers such as `ReentrantLock`. The lab creates two daemon platform threads that acquire two `ReentrantLock`s in opposite order with `lockInterruptibly()`, waits until both hold their first lock, detects the deadlock with `ThreadMXBean`, then interrupts both threads and verifies the detector reports none. Interruptible locking makes the test deterministic and cleans up its threads.

**Sampling profilers.** JFR is built into the JDK and safe for production evidence collection. async-profiler is a sampling CPU and heap profiler for Java using `AsyncGetCallTrace` and `perf_events`; it also monitors non-Java threads such as GC and JIT compiler threads [async-profiler](https://github.com/async-profiler/async-profiler). Use async-profiler when you need detailed CPU or allocation flame graphs and can install the agent; use JFR when you want JDK-native, low-overhead recording with custom application events.

**Safety.** Thread dumps and JFR are usually lightweight; heap dumps are not. A heap dump can pause the process, consume disk, and contain user data. Capture to a secure path, restrict access, and delete when the analysis is done. JFR redaction reduces secret leakage but does not remove business data recorded by application events.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- Start evidence collection with `jcmd <pid> VM.info` and `jcmd <pid> Thread.print`; for CPU or allocation symptoms, record 30-60 seconds with `JFR.start` or programmatic `Recording`.
- Use `jcmd <pid> GC.class_histogram` to check for a dominant class before taking a heap dump; take `GC.heap_dump` only when the histogram is insufficient.
- Keep custom JFR events small and free of secrets; mark incident boundaries with an event such as `IncidentMarker`.
- In Spring Boot tests, disable external OTLP exports and assert trace/metric/log behavior locally; the lab does this so JVM diagnostics run without external infrastructure.
- Record a runbook entry for every alert and link the postmortem template; the lab includes `observability/runbooks/catalog-api.md` and `observability/postmortem-template.md`.

## 4. Latest capabilities in the pinned version (current APIs only)

- **JFR tooling:** `jfr print`, `jfr view`, `jfr summary`, `jfr metadata`, `jfr configure`, `jfr scrub`, and `jfr assemble` cover the recording lifecycle [Java SE 27 jfr Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html).
- **JFR event streaming:** the streaming API enables continuous event consumers [JEP 349](https://openjdk.org/jeps/349).
- **JFR sampling and profiling:** JEP 518 cooperative sampling, JEP 520 method timing and tracing, JEP 509 experimental CPU-time profiling, and JEP 515 ahead-of-time method profiling are available in Java 27.
- **In-process redaction:** JFR redacts sensitive command-line arguments and initial environment and system property values by default (JEP 536); `-XX:FlightRecorderOptions` supports `redact-argument` and `redact-key`.
- **Virtual-thread-aware thread dumps:** `jcmd Thread.print` prints platform threads and mounted virtual threads with stack traces [Java SE 27 jcmd Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html).

## 5. Alternatives and trade-offs

| Tool | Evidence | Cost / caution |
|---|---|---|
| JFR recording | CPU samples, GC, threads, custom events, method timing/tracing | Low overhead; file size grows with duration and enabled events |
| `jcmd Thread.print` / `jstack` | Thread states and stacks, lock ownership | Snapshot of an instant; repeat to see progress |
| `GC.class_histogram` | Dominant classes and retained counts | May pause; collect after baseline and before a heavier heap dump |
| `GC.heap_dump` | Full object graph for leak analysis | High impact, bytecode-free but can contain PII/secrets, large files |
| async-profiler | CPU and allocation flame graphs | Requires agent installation and perf permissions in some environments |
| `jfr` CLI | Offline summary, view, print, configure | Post-collection only; depends on captured events |

## 6. Decision guide

| Symptom | First step | Next step if unresolved |
|---|---|---|
| CPU saturated, latency rising | Metrics and traces; short JFR recording or async-profiler CPU profile | Check GC threads and hot methods; compare with deployment |
| Memory growing after GC | Heap usage metrics; `GC.class_histogram` | `GC.heap_dump` and analyze retained object graph |
| Requests hung, no progress | `jcmd Thread.print` or `jstack`; check BLOCKED/WAITING stacks | Deadlock detector and lock-owner analysis |
| Long GC pauses | GC logs and `jfr view` GC events | GC tuning in Chapter 3; heap/allocation review |
| Slow startup or warmup | JFR startup recording and JEP 515 AOT profiling data | Measure with production-like startup path |
| Incident closure | Timeline, evidence files, root cause, action items | Postmortem review and runbook update |

## 7. Production checklist

- [ ] Runbook names exact diagnostic commands, safe file locations, and owners.
- [ ] JFR or async-profiler can be enabled with low overhead during an incident.
- [ ] Heap dump path has disk capacity and restricted access; retention is defined.
- [ ] Thread dumps are captured more than once to distinguish stuck from slow work.
- [ ] JFR redaction is left enabled and application events avoid secrets and personal data.
- [ ] Alerts link to the runbook and postmortem template.
- [ ] Incident evidence and timelines are stored with access controls.

## 8. Pitfalls

1. **Taking a heap dump first.** It is high-impact and large; start with metrics, thread dumps, histogram, and a short JFR recording [Java SE 27 jcmd Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html).
2. **Changing multiple JVM flags at once.** You lose attribution; change one variable and compare against baseline.
3. **Calling a single thread dump conclusive.** Threads move; take several samples and compare stacks.
4. **Ignoring mounted virtual threads.** Java 27 `Thread.print` includes them; read the full output instead of only platform threads.
5. **Sharing raw recordings or heap dumps.** Even with default JFR redaction, review for application data and secrets [JEP 536](https://openjdk.org/jeps/536).
6. **Using experimental features as production defaults.** JEP 509 CPU-time profiling is experimental in Java 27; evaluate it explicitly.
7. **No follow-up action.** A postmortem without owners and due dates repeats the incident; record actions and track them.

## 9. Verified example

Path: `code/java-observability/`.

- `jvm/IncidentMarker.java` defines a custom event `atlas.observability.Incident` with incident and step fields.
- `jvm/JfrRecorderTest` (3 tests) verifies event metadata registration, records a `.jfr` file with marker and diagnostic events, reads it back with `RecordingFile`, and confirms default Java 27 redaction hides a test system-property secret while still recording the `db.password` initial property key.
- `jvm/DeadlockDetector.java` and `DeadlockDetectorTest` (2 tests) detect a real `ReentrantLock` deadlock between two named threads, assert both IDs and names are reported, then interrupt the threads and verify detection clears.
- `jvm/GcDiagnosticsTest` (4 tests) and `jvm/GcLogParserTest` (3 tests) cover GC state and pause-log evidence for troubleshooting.
- `slo/SloArtifactsTest` (4 tests) validates the runbook and postmortem artifacts used during incident response.

```bash
cd code/java-observability
./gradlew --no-daemon test build
```

The module passes 41 tests on Java 27 and Spring Boot 4.2.1.

## 10. Self-check

1. Which JFR command shows aggregated event data from a recording file?
   - `jfr view`; `jfr summary` prints summary statistics and `jfr print` prints events.
2. Why is `jcmd GC.heap_dump` considered high-impact?
   - Its impact depends on heap size and content, and it requests a full GC unless `-all` is specified.
3. How does Java 27 `Thread.print` handle virtual threads?
   - It prints all platform threads and mounted virtual threads with stack traces.
4. What does JFR redaction protect by default in Java 27?
   - Sensitive command-line arguments and initial values of environment variables and system properties, before data leaves the process.
5. How did the lab detect a deadlock deterministically?
   - Two daemon threads acquired two `ReentrantLock`s in opposite order using interruptible locking; `ThreadMXBean.findDeadlockedThreads()` detected the cycle, and interrupts cleaned up the threads.

## 11. Sources

- Java SE 27 jfr Command Reference — https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html
- Java SE 27 jcmd Command Reference — https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html
- Java SE 27 jstack Command Reference — https://docs.oracle.com/en/java/javase/27/docs/specs/man/jstack.html
- Java SE 27 Troubleshooting Guide — https://docs.oracle.com/en/java/javase/27/troubleshoot/
- Java SE 27 Troubleshooting Guide: Diagnostic Tools — https://docs.oracle.com/en/java/javase/27/troubleshoot/diagnostic-tools.html
- JEP 328: Flight Recorder — https://openjdk.org/jeps/328
- JEP 349: JFR Event Streaming — https://openjdk.org/jeps/349
- JEP 509: JFR CPU-Time Profiling (Experimental) — https://openjdk.org/jeps/509
- JEP 515: Ahead-of-Time Method Profiling — https://openjdk.org/jeps/515
- JEP 518: JFR Cooperative Sampling — https://openjdk.org/jeps/518
- JEP 520: JFR Method Timing & Tracing — https://openjdk.org/jeps/520
- JEP 536: JFR In-Process Data Redaction — https://openjdk.org/jeps/536
- async-profiler — https://github.com/async-profiler/async-profiler
- Research packet — `sources/excerpts/11-profiling-and-troubleshooting.md`

## 12. Changelog

- 2026-12-23: verified against Java SE 27 `jfr`, `jcmd`, `jstack`, and troubleshooting documentation, JEPs 328/349/509/515/518/520/536, and the `code/java-observability/` lab (41 tests total).
