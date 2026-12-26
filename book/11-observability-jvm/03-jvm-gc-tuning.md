---
id: 11.jvm-gc-tuning
title: 'Garbage Collection Tuning: G1, ZGC, Generational ZGC'
part: 11-observability-jvm
chapter: 3
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
sources:
  - id: jdk27-gctuning
    type: official
    locator: "Oracle HotSpot Garbage Collection Tuning Guide, Java SE 27"
    url: "https://docs.oracle.com/en/java/javase/27/gctuning/"
  - id: jdk27-jcmd-man
    type: official
    locator: "Java SE 27 jcmd Command Reference"
    url: "https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html"
  - id: jdk27-jfr-man
    type: official
    locator: "Java SE 27 jfr Command Reference"
    url: "https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html"
  - id: openjdk-jep522
    type: official
    locator: "JEP 522: G1 GC: Improve Throughput by Reducing Synchronization"
    url: "https://openjdk.org/jeps/522"
  - id: openjdk-jep523
    type: official
    locator: "JEP 523: Make G1 the Default Garbage Collector in All Environments"
    url: "https://openjdk.org/jeps/523"
  - id: openjdk-jep534
    type: official
    locator: "JEP 534: Compact Object Headers by Default"
    url: "https://openjdk.org/jeps/534"
  - id: openjdk-jep439
    type: official
    locator: "JEP 439: Generational ZGC"
    url: "https://openjdk.org/jeps/439"
  - id: openjdk-jep474
    type: official
    locator: "JEP 474: ZGC: Generational Mode by Default"
    url: "https://openjdk.org/jeps/474"
  - id: openjdk-jep490
    type: official
    locator: "JEP 490: ZGC: Remove the Non-Generational Mode"
    url: "https://openjdk.org/jeps/490"
  - id: openjdk-jep189
    type: official
    locator: "JEP 189: Shenandoah: A Low-Pause-Time Garbage Collector"
    url: "https://openjdk.org/jeps/189"
  - id: packet-11-jvm-gc-tuning
    type: internal
    locator: "sources/excerpts/11-jvm-gc-tuning.md"
prerequisites:
  - 11.micrometer-and-opentelemetry
related:
  - 11.profiling-and-troubleshooting
tags:
  - java
  - jvm
  - garbage-collection
  - g1
  - zgc
  - performance
---

# Garbage Collection Tuning: G1, ZGC, Generational ZGC

> **TL;DR.** Java 27 makes G1 the default garbage collector in all environments, not only server environments (JEP 523), and enables compact object headers by default, reducing object headers from 96 bits to 64 bits on 64-bit architectures (JEP 534) [JEP 523](https://openjdk.org/jeps/523), [JEP 534](https://openjdk.org/jeps/534). G1 also includes throughput improvements from JEP 522 by reducing synchronization overhead between application and GC threads [JEP 522](https://openjdk.org/jeps/522). ZGC is generational: generational mode became default in JEP 474 and non-generational mode was removed in JEP 490 [JEP 474](https://openjdk.org/jeps/474), [JEP 490](https://openjdk.org/jeps/490). Tune from measured pauses, allocation rate, and heap headroom, not from folklore.

## 1. Why it matters / mental model

Garbage collection is part of application performance. It controls how memory is reclaimed and contributes pauses, CPU overhead, and footprint. A tuning mistake can look like a database outage, a slow endpoint, or a container restart; conversely, a good collector choice and heap policy can absorb traffic spikes without latency spikes. The Java SE 27 HotSpot Garbage Collection Tuning Guide covers garbage collection performance and tuning for this release [Oracle HotSpot Garbage Collection Tuning Guide, Java SE 27](https://docs.oracle.com/en/java/javase/27/gctuning/).

Mental model:

- **Allocation rate** drives how often collection runs; reducing allocations or extending object lifetime changes the cost profile.
- **Pause time** is the stop-the-world time; **throughput** is application time divided by total time; **footprint** is heap and native memory usage.
- **Collector choice** trades latency, throughput, and memory: G1 is the balanced default, ZGC targets low pauses with generational collection, and Shenandoah is another low-pause option [JEP 189](https://openjdk.org/jeps/189).
- **Container awareness** means the JVM must fit heap plus native overhead inside the container limit; a heap that consumes the entire limit invites OOM kills.

Learning outcomes:

- explain Java 27 default collector behavior and compact object headers;
- select between G1 and generational ZGC based on latency and throughput goals;
- size heap inside a container with explicit native headroom;
- parse GC logs and inspect runtime GC state with `jcmd` and `jfr`;
- avoid tuning flags that trade away stability without measurement.

## 2. How it works (deep dive)

**G1 is the default everywhere in Java 27.** When no collector is specified on the command line, HotSpot always selects G1; previously it selected G1 only in server-class environments (JEP 523). An explicitly chosen collector always overrides the JVM selection, and the JEP does not prevent future changes to the default [JEP 523](https://openjdk.org/jeps/523). This makes worker, desktop, and containerized services share one default policy. G1 maintains the same architecture while JEP 522 reduces synchronization between application threads and GC threads and shrinks injected write-barrier code; JEP 522 was delivered in JDK 26 and is included in JDK 27 [JEP 522](https://openjdk.org/jeps/522).

**Compact object headers by default.** HotSpot now uses compact object headers as the default layout: object headers drop from 96 bits to 64 bits on 64-bit architectures, reducing heap size, improving deployment density, and increasing data locality [JEP 534](https://openjdk.org/jeps/534). The old 96-bit layout remains available, and compact headers build on the alternative layout introduced by JEP 450 and the product feature JEP 519. A smaller header benefits allocation-heavy services and increases effective heap capacity without changing object semantics.

**Generational ZGC.** Generational ZGC separates young and old generations so young objects are collected more often [JEP 439](https://openjdk.org/jeps/439). Generational mode became the default in JDK 23 (JEP 474), and non-generational mode was removed in JDK 24 (JEP 490) [JEP 474](https://openjdk.org/jeps/474), [JEP 490](https://openjdk.org/jeps/490). On Java 27, ZGC runs in generational mode; choose it when low pause latency matters more than raw throughput or footprint, and validate with a real workload because concurrent GC threads consume CPU.

**Shenandoah and explicit choices.** Shenandoah is a low-pause-time collector available in HotSpot alongside G1, ZGC, Parallel, and Serial [JEP 189](https://openjdk.org/jeps/189). Explicit collector selection remains valid; make it an intentional deployment decision with benchmarks and rollback criteria.

**Container heap sizing.** The JVM uses container memory limits for ergonomics, but the heap is only one part of the process: metaspace, code cache, thread stacks, direct buffers, GC structures, and native libraries need headroom. The lab models explicit sizing with `-XX:MaxRAMPercentage` and checks that heap plus native headroom fits the container limit. A 1024 MB container with 60% max RAM gives a 614 MB heap ceiling and 410 MB headroom; 75% gives 768 MB heap and 256 MB headroom. Prefer a measured percentage plus headroom over an unbounded heap.

**Reading GC evidence.** GC logs show pause phases, durations, and heap changes. Representative lines from `-Xlog:gc` look like:

```text
[0.123s][info][gc] GC(0) Pause Young (Normal) (G1 Evacuation Pause) 24M->4M(128M) 2.345ms
[1.234s][info][gc] GC(1) Pause Full (G1 Compaction Pause) 120M->80M(128M) 45.678ms
```

The lab's `GcLogParser` extracts phase and duration, counts Young and Full pauses, and computes total and longest pause. Use `jfr` to record lower-level events and `jcmd` for on-demand state: `jcmd <pid> VM.info` prints JVM information, `GC.class_histogram` prints a class histogram for suspected leaks, `GC.heap_dump` generates an HPROF heap dump, and `Thread.print` prints platform and mounted virtual threads [Java SE 27 jcmd Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html). `jfr summary`, `jfr view`, `jfr print`, `jfr metadata`, `jfr configure`, `jfr scrub`, and `jfr assemble` inspect and manage recording files [Java SE 27 jfr Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html).

**Tuning method.** Start with user-facing latency and throughput SLOs; capture baseline pauses, GC CPU, allocation rate, and heap after collection; change one variable at a time; reproduce with production-like load; and keep a rollback. Avoid increasing heap merely to hide a leak, and avoid choosing a collector based on a microbenchmark that does not allocate like the service.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- Run Java 27 with default G1 for general services; set explicit container heap limits and verify native headroom.
- Consider generational ZGC when pause latency is the dominant SLO and enough CPU is available for concurrent GC threads.
- Record a JFR profile and GC logs during load tests before changing collector or heap settings.
- Inspect JVM state with `jcmd <pid> VM.info`, `jcmd <pid> GC.class_histogram`, and `jcmd <pid> Thread.print`; collect a heap dump only when needed because `GC.heap_dump` is high-impact and requests a full GC unless `-all` is specified [Java SE 27 jcmd Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html).
- In the Spring Boot lab, `GcDiagnostics` reads `GarbageCollectorMXBean` and `MemoryMXBean`, `HeapSizing` validates container limits and percentages, and `GcLogParser` summarizes representative GC pause logs.

## 4. Latest capabilities in the pinned version (current APIs only)

- **JEP 523 (Java 27):** G1 is the default garbage collector in all environments when no collector is specified [JEP 523](https://openjdk.org/jeps/523).
- **JEP 534 (Java 27):** Compact object headers are the default object header layout; headers shrink from 96 bits to 64 bits on 64-bit architectures [JEP 534](https://openjdk.org/jeps/534).
- **JEP 522 (delivered in JDK 26, included in JDK 27):** G1 throughput improves by reducing synchronization between application and GC threads and shrinking write-barrier code [JEP 522](https://openjdk.org/jeps/522).
- **Generational ZGC:** JEP 474 made generational mode default and JEP 490 removed non-generational mode, so Java 27 ZGC is generational [JEP 474](https://openjdk.org/jeps/474), [JEP 490](https://openjdk.org/jeps/490).
- **JFR and redaction:** Java 27 JFR redacts sensitive initial command-line, environment, and system property values by default (JEP 536); recordings remain usable with `jfr` tooling [JEP 536](https://openjdk.org/jeps/536), [Java SE 27 jfr Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html).

## 5. Alternatives and trade-offs

| Collector / choice | Best for | Watch out for |
|---|---|---|
| G1 (default in Java 27) | General services balancing pause, throughput, and footprint; compact headers reduce footprint | Full collections still pause; verify heap headroom and allocation rate |
| Generational ZGC | Low-pause latency SLOs with available CPU | Concurrent threads compete for CPU; throughput and footprint differ from G1 |
| Shenandoah | Low-pause workloads needing another collector option | Validate pause and throughput behavior on your workload |
| Parallel / Serial | Throughput-oriented or small-footprint workloads where pause trade-offs are acceptable | Explicit selection required; measure against G1 |
| Larger heap | Short-term headroom for burst allocation | Long GC pauses can grow with heap; masks leaks and raises restart cost |
| Smaller heap with more replicas | Limits per-process pause and blast radius | More replicas, coordination cost, and memory overhead per JVM |

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| New Java 27 service with no special latency need | Default G1 with explicit container heap policy | Copying heap flags from another workload |
| P99.9 pause must stay very low | Benchmark generational ZGC against G1 | Choosing ZGC without CPU headroom measurement |
| Heap after GC keeps rising | Heap dump and histogram, then fix retention | Raising `-Xmx` repeatedly |
| Long Full GC pauses with G1 | Inspect humongous allocations, heap sizing, and allocation rate | Assuming a larger heap solves everything |
| Container memory near limit | Lower `-XX:MaxRAMPercentage` or raise limit to restore native headroom | Letting heap plus native memory exceed the cgroup limit |
| Need pause evidence under load | JFR plus GC log capture and `jfr view`/`summary` | Tuning from a single production log line |

## 7. Production checklist

- [ ] Java 27 runtime with a documented collector choice; default G1 unless measurement justifies another.
- [ ] Container memory limit, `-XX:MaxRAMPercentage`, and native headroom are reviewed.
- [ ] Heap, GC pause, allocation, and restart metrics are on dashboards with alerts.
- [ ] GC logging or JFR capture is available on demand with low overhead.
- [ ] Heap dumps are stored securely and redaction rules protect secrets.
- [ ] Load tests compare pause percentiles, throughput, CPU, and footprint before and after tuning.
- [ ] Rollback path exists for collector or heap changes.

## 8. Pitfalls

1. **Treating default G1 as "no tuning needed".** G1 selects itself by default, but heap sizing, allocation, and container headroom still need measurement [JEP 523](https://openjdk.org/jeps/523).
2. **Setting heap equal to the container limit.** Native memory, stacks, and GC structures trigger container OOM kills; leave measured headroom.
3. **Ignoring humongous allocations in G1.** Large arrays can force expensive collection behavior; profile allocations before resizing heap.
4. **Assuming ZGC has no cost.** Concurrent GC threads use CPU; low pauses can reduce throughput under CPU saturation.
5. **Collecting heap dumps casually.** `GC.heap_dump` is high-impact and can pause or fill disk [Java SE 27 jcmd Command Reference](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html).
6. **Tuning by folklore.** Copying flags without baseline pauses and allocation data hides the real bottleneck.
7. **Exposing GC-derived secrets in recordings.** Even with Java 27 default redaction, review captured data and redaction filter options before sharing recordings [JEP 536](https://openjdk.org/jeps/536).

## 9. Verified example

Path: `code/java-observability/`.

- `jvm/GcDiagnostics.java` and `GcDiagnosticsTest` (4 tests) verify that Java 27 runs with `G1 Young Generation` and `G1 Old Generation` by default, report heap and collection totals, compute container heap sizing (`1024 MB` at `60%` gives `614 MB` heap and `410 MB` headroom; `2048 MB` at `75%` gives `1536 MB` heap and `512 MB` headroom), and reject invalid sizing inputs.
- `jvm/GcLogParser.java` and `GcLogParserTest` (3 tests) parse Young, Full, and Remark pause lines, summarize total pause `49.623 ms`, longest pause `45.678 ms`, two Young pauses, and one Full pause, and ignore phase-start and unrelated lines.
- `jvm/JfrRecorderTest` (3 tests) records JFR events and verifies default in-process redaction hides a test system-property secret.
- `jvm/DeadlockDetectorTest` (2 tests) detects a real lock deadlock through `ThreadMXBean.findDeadlockedThreads` and clears after interruption.

```bash
cd code/java-observability
./gradlew --no-daemon test build
```

The module passes 41 tests on Java 27 and Spring Boot 4.2.1.

## 10. Self-check

1. What changed for G1 defaults in Java 27?
   - G1 is selected by default in all environments when no collector is specified (JEP 523); an explicit collector still overrides it.
2. What does JEP 534 change about object headers?
   - Compact object headers become the default layout, shrinking headers from 96 bits to 64 bits on 64-bit architectures.
3. Why is ZGC described as generational in Java 27?
   - Generational mode became default in JEP 474 and non-generational mode was removed in JEP 490, leaving only generational mode.
4. How do you inspect a running JVM's collectors and collection totals from the lab?
   - `GcDiagnostics.snapshot()` reads `GarbageCollectorMXBean` and `MemoryMXBean`; operationally `jcmd <pid> VM.info` and `jcmd <pid> GC.class_histogram` provide JVM and heap evidence.
5. Why leave native headroom when sizing heap in a container?
   - Metaspace, threads, code cache, direct buffers, and GC structures need memory outside the Java heap.

## 11. Sources

- Oracle HotSpot Garbage Collection Tuning Guide, Java SE 27 — https://docs.oracle.com/en/java/javase/27/gctuning/
- Java SE 27 jcmd Command Reference — https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html
- Java SE 27 jfr Command Reference — https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html
- JEP 522: G1 GC: Improve Throughput by Reducing Synchronization — https://openjdk.org/jeps/522
- JEP 523: Make G1 the Default Garbage Collector in All Environments — https://openjdk.org/jeps/523
- JEP 534: Compact Object Headers by Default — https://openjdk.org/jeps/534
- JEP 439: Generational ZGC — https://openjdk.org/jeps/439
- JEP 474: ZGC: Generational Mode by Default — https://openjdk.org/jeps/474
- JEP 490: ZGC: Remove the Non-Generational Mode — https://openjdk.org/jeps/490
- JEP 189: Shenandoah: A Low-Pause-Time Garbage Collector — https://openjdk.org/jeps/189
- Research packet — `sources/excerpts/11-jvm-gc-tuning.md`

## 12. Changelog

- 2026-12-23: verified against Java SE 27 documentation, OpenJDK JEPs 522/523/534/439/474/490/189, and the `code/java-observability/` lab (41 tests total).
