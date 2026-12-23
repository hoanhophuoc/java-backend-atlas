---
id: 01.jvm-memory-and-gc
title: JVM Memory Model and Garbage Collection
part: 01-java-27
chapter: 6
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
sources:
  - id: openjdk-jep523
    type: official
    locator: "G1 default in all environments; Goals"
    url: "https://openjdk.org/jeps/523"
  - id: openjdk-jep522
    type: official
    locator: "G1 throughput; Summary, Goals"
    url: "https://openjdk.org/jeps/522"
  - id: openjdk-jep248
    type: official
    locator: "Summary"
    url: "https://openjdk.org/jeps/248"
  - id: openjdk-jep333
    type: official
    locator: "Summary"
    url: "https://openjdk.org/jeps/333"
  - id: openjdk-jep189
    type: official
    locator: "Summary"
    url: "https://openjdk.org/jeps/189"
  - id: openjdk-jep439
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/439"
  - id: openjdk-jep474
    type: official
    locator: "Summary"
    url: "https://openjdk.org/jeps/474"
  - id: openjdk-jep521
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/521"
  - id: openjdk-jep534
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/534"
  - id: openjdk-jep444
    type: official
    locator: "Description (stack chunks)"
    url: "https://openjdk.org/jeps/444"
  - id: jdk25-gc-tuning
    type: official
    locator: "Available Collectors; Ergonomics; Other Considerations (Class Metadata and Compressed Class Pointers); Garbage Collector Implementation (logging)"
    url: "https://docs.oracle.com/en/java/javase/27/gctuning/"
  - id: jdk25-java-man
    type: official
    locator: "-Xms, -Xmx, -XX:InitialRAMPercentage, -XX:MaxRAMPercentage, -Xlog:gc*, -XX:ThreadStackSize"
    url: "https://docs.oracle.com/en/java/javase/27/docs/specs/man/java.html"
  - id: java27-api
    type: official
    locator: "java.lang.ref package summary; SoftReference, WeakReference, PhantomReference, ReferenceQueue, Cleaner; ByteBuffer; MemoryMXBean, MemoryPoolMXBean, MemoryManagerMXBean, GarbageCollectorMXBean"
    url: "https://docs.oracle.com/en/java/javase/27/docs/api/"
  - id: efd0c851797f
    type: book
    locator: "Ch. 5 pp. 121–123, 126–128, 144–145; Ch. 6 pp. 153, 160, 170, 174, 197–198; Ch. 7 p. 203"
  - id: cfe330715204
    type: book
    locator: "Appendix E §E.1 pp. 319–321, §E.4 pp. 329–330; Ch. 11 §11.1 pp. 229–230, §11.4 pp. 241–247"
  - id: fb0b6e76f882
    type: book
    locator: "Items 6–8 (pp. 22–35)"
  - id: 9970b5867fc5
    type: book
    locator: "§13.3 Arenas (pp. 868–870)"
prerequisites:
  - 01.virtual-threads
related:
  - 01.java-27-overview
  - 01.collections-streams-generics
tags:
  - jvm
  - gc
  - memory
  - gc-logs
  - references
---

# JVM Memory Model and Garbage Collection

> **TL;DR** — Java 27 runs on HotSpot with a shared heap, one stack per platform
> thread, class metadata in native metaspace, and compiled code in the code cache.
> Garbage collection is stop-the-world work split into generations; collector choice is
> a pause-time vs throughput trade-off. On Java 27, **G1 is the default collector in
> all environments** (JEP 523), **compact object headers are the default on 64-bit
> JVMs** (JEP 534), and G1 throughput improves through lower synchronization overhead
> (JEP 522). ZGC runs generational only, and Shenandoah remains selectable. Memory
> safety comes from reachability, not manual freeing.

## 1. Why it matters / mental model

Backend services fail in production in a few memory-shaped ways: latency spikes from
long stop-the-world pauses, `OutOfMemoryError` from leaks or undersized heaps, metaspace
errors after class-loader churn, and native-memory growth that hides outside the heap
(Java Performance 2e, Ch. 5, pp. 121–123; Troubleshooting Java 2e, Appendix E, pp.
319–330). To debug or tune any of them, you need a correct map of where memory lives
and which part the collector manages.

Four questions organize the whole topic:

- **Where does the data live?** Heap, per-thread stack, metaspace, code cache, or
  off-heap native memory (Troubleshooting Java 2e, §E.1, pp. 319–321; §E.4, pp.
  329–330; Java Performance 2e, p. 144).
- **When is an object eligible for reclamation?** When it is no longer reachable through
  strong references; soft, weak, and phantom references change the rules (Java SE 27
  `java.lang.ref` package summary).
- **Which collector runs, and what does it optimize?** Pause time, throughput, or
  footprint — each collector makes a different trade-off (Java Performance 2e, Ch. 5,
  pp. 121–123, 126–128; JDK 27 GC Tuning Guide, Available Collectors).
- **How do you see what is happening?** GC logs (`-Xlog:gc*`) and the
  `java.lang.management` MXBeans (Troubleshooting Java 2e, §11.1, pp. 229–230; Java SE
  25 `GarbageCollectorMXBean`, `MemoryMXBean`).

**Version gate.** What is current on Java 27:

| Item | Java 27 status | Notes |
|---|---|---|
| G1 collector | **Default in all environments** (JEP 523) | HotSpot selects G1 when no collector flag is given, including small containers |
| G1 throughput | Improved (JEP 522) | Lower card-table/remembered-set synchronization overhead; same user interface |
| Compact object headers | **Default on 64-bit JVMs** (JEP 534) | 64-bit (8-byte) headers; disable with `-XX:-UseCompactObjectHeaders` |
| ZGC | Product feature, opt-in | Generational mode only; select with `-XX:+UseZGC` |
| Shenandoah | Build-dependent product feature, opt-in | Single-generation default; generational mode is a product feature (JEP 521), selected with `-XX:ShenandoahGCMode=generational` |
| Virtual-thread stacks in the heap | Final (JEP 444) | Stored as stack-chunk objects on the GC heap |

## 2. How it works (deep dive)

### 2.1 Runtime memory areas

| Area | Shared? | Managed by GC? | Main flags / notes |
|---|---|---|---|
| Heap | Yes — all threads use the same heap | Yes | `-Xms`, `-Xmx`, `-XX:InitialRAMPercentage`, `-XX:MaxRAMPercentage` (Java SE 27 `java` command) |
| Stack (platform thread) | No — one per thread | No | Platform-thread stack size is platform-dependent; `-XX:ThreadStackSize` is in KB (Java SE 27 `java` command; Troubleshooting Java 2e, §E.1, pp. 319–321) |
| Virtual-thread stacks | n/a | Yes | Stored in the GC heap as stack-chunk objects that grow and shrink (JEP 444, Description) |
| Metaspace (class metadata) | Yes | Native memory, not Java heap | Replaced permgen in JDK 8; `-XX:MetaspaceSize`, `-XX:MaxMetaspaceSize` (JDK 27 GC Tuning Guide, Class Metadata; Java Performance 2e, p. 144) |
| Code cache | Yes | No | Holds JIT-compiled code; sized through `java` launcher options (Java SE 27 `java` command) |
| Direct buffers | Yes | Partly — contents may live off-heap | "may reside outside of the normal garbage-collected heap" (Java SE 27 `ByteBuffer`) |

Two clarifications that prevent confusion:

- `MemoryMXBean` splits usage into **heap** and **non-heap** memory. Non-heap covers
  class metadata, the code cache, and other JVM structures (Java SE 27 `MemoryMXBean`).
  Pool names and structure are implementation-dependent (Java SE 27
  `MemoryPoolMXBean`, `MemoryManagerMXBean`).
- Metaspace holds class metadata, not the `Class` objects or reflection objects, which
  live in the heap (Java Performance 2e, p. 144). Troubleshooting Java 2e calls metaspace
  the place that stores data types and notes that a full metaspace throws an
  `OutOfMemoryError` that announces the metaspace is full (§E.4, pp. 329–330).

### 2.2 Stop-the-world pauses, generations, compaction

Garbage collection finds unused objects, makes their memory available, and compacts the
heap; collectors differ mainly in how and when they compact (Java Performance 2e,
p. 122). When all application threads are stopped for collection, that is a
**stop-the-world pause**. These pauses dominate application impact and are the main
target of tuning (Java Performance 2e, pp. 122–123).

Most collectors split the heap into generations:

- **Young generation** = eden + survivor spaces. Minor collections clean it; they run
  often and are usually short (Java Performance 2e, pp. 123, 147; Quick Summary box,
  p. 128).
- **Old (tenured) generation** holds objects that survived young collections. Full
  collections that reclaim the old generation are where long pauses come from (Java
  Performance 2e, pp. 123, 128).

Moving objects during compaction requires stopping application threads, because every
reference to a moved object must be updated before threads can access it. Collectors
that compact concurrently exist to remove that pause (Java Performance 2e, pp. 197–198).

### 2.3 Collectors on JDK 27

| Collector | Flag | Pause behavior | Default? |
|---|---|---|---|
| G1 | `-XX:+UseG1GC` | Region-based; stop-the-world young phases, concurrent old-generation work | **Default in all environments** (JEP 523); no flag needed |
| Serial | `-XX:+UseSerialGC` | Single thread, stop-the-world for minor and full GC | Opt-in; useful for tiny heaps or single-core batch jobs |
| Parallel (throughput) | `-XX:+UseParallelGC` | Multi-threaded, stop-the-world for minor and full GC | Opt-in; maximizes raw throughput (Java Performance 2e, pp. 126–127) |
| ZGC | `-XX:+UseZGC` | Concurrent compaction; generational only | Opt-in; `-XX:+UseZGC` selects generational mode (JEP 474, JEP 490) |
| Shenandoah | `-XX:+UseShenandoahGC` | Concurrent evacuation; single-generation by default | Opt-in; availability depends on the build; add `-XX:ShenandoahGCMode=generational` for generational mode (JEP 521) |

When no collector option is present, HotSpot selects G1 regardless of CPU count or
container size (JEP 523). Explicit flags always override the default. G1 throughput in
Java 27 improves by reducing synchronization between application threads and GC threads
and shrinking G1 write-barrier injected code, with no user-visible behavior change
(JEP 522).

### 2.4 Object layout and compact object headers (JEP 534)

On 64-bit HotSpot, an object header with compact object headers is 64 bits (8 bytes),
down from 96 bits (12 bytes) with compressed class pointers. In Java 27, compact object
headers are the **default layout** on 64-bit JVMs (JEP 534). They reduce heap size,
increase deployment density, and improve data locality. This is HotSpot
implementation detail, not a Java SE guarantee.

Disable compact headers only when a diagnostic or native tool requires the larger
layout:

```bash
java -XX:-UseCompactObjectHeaders -jar app.jar
```

Validate heap sizing, GC logs, and profilers with the default layout enabled before
changing production heap limits (JEP 534, Summary and Description).

### 2.5 Reachability, references, and cleaners

Java's reachability levels, in order, are **strongly**, **softly**, **weakly**,
**phantom** reachable, then **unreachable** (Java SE 27 `java.lang.ref` package
summary). An object is strongly reachable when it can be reached without traversing the
referent of a `Reference` object. The reference types encode weaker claims:

- **`SoftReference`** — cleared "at the discretion of the garbage collector in response
  to memory demand" (Java SE 27 `SoftReference`). Good for memory-sensitive caches;
  bad as a correctness guarantee, because the GC may clear it at any time under
  pressure.
- **`WeakReference`** — does not keep the referent alive; once weak references are
  cleared the object becomes eligible for reclamation (Java SE 27 `java.lang.ref`
  package summary). Use it for canonical maps and observer registrations that must not
  leak keys or listeners.
- **`PhantomReference`** — enqueued after the collector determines that the referent
  "may otherwise be reclaimed"; `get()` always returns `null`, so it cannot resurrect
  the object (Java SE 27 `PhantomReference`).
- **`ReferenceQueue`** — a registered reference is appended after the reachability
  change is detected; the program polls it with `poll()` or `remove()` (Java SE 27
  `ReferenceQueue`).
- **`Cleaner`** — runs a cleaning action after the cleaner knows the object "has
  become phantom reachable"; it uses phantom references and a queue internally (Java SE
  25 `Cleaner`). Cleaners are a safety net for native resources, not a replacement for
  deterministic closing.

Effective Java 3e is blunt about the boundary: finalizers are "unpredictable, often
dangerous, and generally unnecessary", and cleaners are "less
dangerous than finalizers, but still unpredictable, slow, and generally unnecessary"
(Item 8, pp. 29–35). The reliable pattern is explicit ownership: `try`-with-resources,
`AutoCloseable`, arenas, and closing pools. Reachability does not mean "no leaks":
obsolete references in long-lived collections, caches, or listeners keep objects
strongly reachable forever (Effective Java 3e, Item 7, pp. 26–28).

### 2.6 Metaspace and off-heap memory

- Class metadata lives in native memory called metaspace (JDK 27 GC Tuning Guide, Class Metadata; Java Performance
  2e, p. 144). It grows dynamically from `-XX:MetaspaceSize` up to
  `-XX:MaxMetaspaceSize`; Java Performance 2e lists a 64-bit default initial size of
  20.75 MB and an unlimited maximum (p. 144, Table 5-10). A limit that is too low turns
  class-loading growth into an `OutOfMemoryError: Metaspace` (Java Performance 2e,
  p. 144; Troubleshooting Java 2e, §E.4, pp. 329–330).
- Direct buffers may live outside the garbage-collected heap (Java SE 27 `ByteBuffer`),
  so heap metrics alone can miss native-memory growth.
- The Foreign Function and Memory API manages off-heap segments through arenas (Core
  Java Vol II 14e, §13.3, pp. 868–870): a **confined** arena is single-thread and
  closed explicitly; a **shared** arena is multi-thread and closed explicitly; an
  **automatic** arena (`Arena.ofAuto()`) depends on the garbage collector to free its
  segments ("less predictable"); the **global** arena is never closed and its segments
  are never deallocated.

### 2.7 Heap sizing and GC logging

Sizing flags on Java 27 (Java SE 27 `java` command):

- `-Xms<size>` sets the minimum and initial heap size; `-Xmx<size>` sets the maximum
  heap size.
- `-XX:InitialRAMPercentage` defaults to 1.5625% and `-XX:MaxRAMPercentage` defaults to
  25%, so an unconfigured container heap is a quarter of what the JVM sees as RAM.
  Explicit `-Xmx` (or an explicit percentage) is standard practice for services.

GC logging is off by default. `-Xlog:gc*` enables GC-tagged messages; `-verbose:gc` is
an alias for `-Xlog:gc` (Troubleshooting Java 2e, §11.1, pp. 229–230; JDK 27 GC Tuning
Guide, Garbage Collector Implementation). GC logs record every collection from minor
to full and are the first place to look for long pauses, heap-usage trends, and full-GC
storms (Troubleshooting Java 2e, §11.4, pp. 241–247).

### 2.8 Observing memory with MXBeans

`java.lang.management` exposes the running JVM's own view (Java SE 27 API):

- `MemoryMXBean.getHeapMemoryUsage()` and `getNonHeapMemoryUsage()` return
  `MemoryUsage` (used, committed, max; max is `-1` when undefined).
- `MemoryPoolMXBean` exposes implementation-provided pools; heap pools are the ones
  with type `MemoryType.HEAP`. Names vary by collector and JVM.
- `GarbageCollectorMXBean` reports collection count and approximate accumulated
  elapsed time in milliseconds; either value may be unavailable and reported as `-1`.

These beans back Micrometer and OpenTelemetry JVM metrics, and they are what the
verified example reads for deterministic assertions.

## 3. Modern usage (Java 27)

All snippets below come from the verified module `code/java-jvm-memory-and-gc/`, which
uses only final JDK 27 APIs and no preview flags.

```java
// MemoryFacts — deterministic facts from java.lang.management
List<String> collectors = MemoryFacts.garbageCollectorNames(); // e.g. G1 Young/Old
HeapSnapshot heap = MemoryFacts.heapSnapshot();                // used, committed, max
List<String> pools = MemoryFacts.memoryPoolNames();            // all pools
List<String> heapPools = MemoryFacts.heapPoolNames();          // HEAP-type pools only
```

Current JDK 27 command-line flags (Java SE 27 `java` command; JDK 27 GC Tuning Guide;
JEP 523, JEP 534, JEP 521):

```bash
# Heap sizing
java -Xms512m -Xmx512m -XX:MaxMetaspaceSize=256m -jar app.jar
java -XX:InitialRAMPercentage=25 -XX:MaxRAMPercentage=75 -jar app.jar

# Collector selection
java -XX:+UseG1GC -jar app.jar             # default in all environments (JEP 523)
java -XX:+UseZGC -jar app.jar              # generational ZGC only in JDK 27
java -XX:+UseParallelGC -jar app.jar       # throughput-oriented
java -XX:+UseShenandoahGC -jar app.jar     # where the build includes Shenandoah
java -XX:+UseShenandoahGC -XX:ShenandoahGCMode=generational -jar app.jar

# Compact object headers are the default on 64-bit JVMs (JEP 534); disable only if needed
java -XX:-UseCompactObjectHeaders -jar app.jar

# GC logging
java -Xlog:gc* -jar app.jar
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / JEP | Notes |
|---|---|---|
| G1 default in all environments | HotSpot ergonomics without flags (JEP 523) | G1 runs in small containers and single-CPU environments |
| G1 throughput | JEP 522 | Lower synchronization and write-barrier overhead; same flags and logs |
| Compact object headers | Default on 64-bit JVMs (JEP 534) | 64-bit headers; `-XX:-UseCompactObjectHeaders` disables |
| Generational ZGC | `-XX:+UseZGC` | Generational mode only |
| Generational Shenandoah | `-XX:+UseShenandoahGC -XX:ShenandoahGCMode=generational` | Product feature; single generation remains the Shenandoah default (JEP 521) |
| Virtual-thread stack chunks | Heap-allocated stack chunks (JEP 444) | Final; grow and shrink on demand |
| GC logging and MXBeans | `-Xlog:gc*`, `java.lang.management` | Monitor pauses, heap trends, and pool usage |

Sources: [JEP 523](https://openjdk.org/jeps/523), [JEP 522](https://openjdk.org/jeps/522),
[JEP 534](https://openjdk.org/jeps/534), [JEP 521](https://openjdk.org/jeps/521),
[JEP 444](https://openjdk.org/jeps/444).

## 5. Alternatives and trade-offs

- **G1 vs ZGC vs Shenandoah.** G1 is the balanced default: low pauses with region-based collection
  and acceptable throughput in all environments (JEP 523, JEP 522; Java
  Performance 2e, pp. 160–170). ZGC and Shenandoah target very short pauses through
  concurrent compaction, trading CPU and throughput for pause time (Java Performance 2e,
  pp. 197–198). Choose ZGC when tail latency under GC dominates and extra CPU is
  acceptable; keep G1 for general services.
- **Serial vs Parallel.** Serial is simple and single-threaded; Parallel uses multiple
  threads for throughput at the cost of stop-the-world pauses (Java Performance 2e,
  pp. 126–127). Both still fit small heaps and batch jobs.
- **Compact object headers on vs off.** On is the default on 64-bit JVMs and saves
  header bytes on every object (8 instead of 12/16 typical bytes; JEP 534); off keeps
  the larger layout for tools that need it. Validate heap sizing and tooling
  compatibility before disabling them fleet-wide.
- **Strong vs soft vs weak vs phantom vs Cleaner.** Strong references are the default
  and leak when obsolete references survive in long-lived containers (Effective Java
  3e, Item 7). Soft references suit memory-sensitive caches but are cleared at GC
  discretion (Java SE 27 `SoftReference`). Weak references suit lookup keys and
  observer lists that must not hold objects alive. Phantom references and
  `ReferenceQueue` support cleanup coordination (Java SE 27 `PhantomReference`,
  `ReferenceQueue`). `Cleaner` is a non-deterministic safety net, not a resource
  management API (Effective Java 3e, Item 8).
- **Off-heap arenas.** Use confined arenas for single-thread native memory with a
  deterministic `try`-with-resources close, shared arenas when threads share segments,
  automatic arenas only when GC-timed release is acceptable, and the global arena only
  for process-lifetime memory (Core Java Vol II 14e, §13.3, pp. 868–870).
- **Reuse vs allocate.** Creating objects sparingly lowers GC pressure, while reusing
  expensive immutable objects avoids allocation and copy cost; reused objects become
  long-lived and affect GC, so choose per case (Effective Java 3e, Item 6, pp. 22–25;
  Java Performance 2e, Ch. 7, p. 203).

## 6. Decision guide

- Need a default collector for a typical backend service? Keep G1 (the default in all
  environments, JEP 523); benchmark before changing.
- Tail latency too high and GC pauses are the cause? Measure with GC logs first, then
  try ZGC (generational only) or Shenandoah where available.
- Throughput batch job with a pause-tolerant contract? Parallel collector or Serial for
  tiny heaps.
- Heap grows with many small objects and memory footprint is tight? Compact object
  headers are already on by default (JEP 534); measure heap with the default layout
  and disable only for incompatible tooling.
- Cache or registry holding objects too long? Decide between `SoftReference` (cleared
  under memory demand), `WeakReference` (does not keep the referent alive), or explicit
  eviction.
- Native memory grows while the heap stays flat? Check direct buffers, arenas, and
  metaspace (`-XX:MaxMetaspaceSize`), then take a native-memory profile.
- Collecting classes in dynamic class loaders? Watch metaspace and set a deliberate
  maximum instead of leaving it unlimited.
- Need visibility into GC in production? Enable `-Xlog:gc*` (off by default) and export
  `MemoryMXBean`/`GarbageCollectorMXBean` metrics.

## 7. Production checklist

- [ ] Heap minimum and maximum are explicit (`-Xms`/`-Xmx` or RAM percentages) and match
      container limits.
- [ ] Collector choice is deliberate; G1 is the default in all environments (JEP 523),
      and any override is measured.
- [ ] `-Xlog:gc*` (or equivalent log configuration) is available when diagnosing
      pauses and full-GC events.
- [ ] Metaspace has an explicit `-XX:MaxMetaspaceSize` where class loading is dynamic.
- [ ] Off-heap memory (direct buffers, arenas) has an owner and a close strategy;
      automatic and global arenas are used knowingly.
- [ ] Caches use bounded eviction; soft/weak references are chosen for semantics, not
      hope.
- [ ] No finalizers in new code; `Cleaner` only as a safety net behind explicit
      `close()`.
- [ ] Long-lived collections, listeners, and `ThreadLocal`s are reviewed for obsolete
      references.
- [ ] JVM metrics from `MemoryMXBean` and `GarbageCollectorMXBean` are exported and
      alerted on.
- [ ] Compact object headers are the default (JEP 534); any
      `-XX:-UseCompactObjectHeaders` override is validated against profilers, agents,
      and heap analysis tools.

## 8. Pitfalls

- **Assuming Serial is the default in small containers.** Java 27 selects G1 in all
  environments (JEP 523); pass `-XX:+UseSerialGC` explicitly if you want Serial.
- **Adding unnecessary unlock flags.** ZGC and generational Shenandoah are product
  features on JDK 27; `-XX:+UnlockExperimentalVMOptions` is not required (JEP 521).
- **Thinking garbage collection means no memory management.** Obsolete references in
  long-lived containers keep objects strongly reachable (Effective Java 3e, Item 7,
  pp. 26–28).
- **Relying on finalizers or cleaners for correctness.** Finalizers are unpredictable
  and dangerous; cleaners are unpredictable and slow (Effective Java 3e, Item 8,
  pp. 29–35).
- **Using `System.gc()` as a strategy.** The runtime is not obliged to collect on
  demand; tests that depend on GC timing are flaky by construction.
- **Soft-reference caches that silently empty.** `SoftReference` is cleared at the
  collector's discretion in response to memory demand (Java SE 27 `SoftReference`).
- **Unlimited metaspace.** Class-loading growth can exhaust native memory; a too-low
  cap instead throws `OutOfMemoryError` for metaspace (Java Performance 2e, p. 144;
  Troubleshooting Java 2e, §E.4, pp. 329–330).
- **Watching only the heap.** Direct buffers may live outside the heap (Java SE 27
  `ByteBuffer`), and metaspace and code cache are native memory.
- **Automatic arenas treated as deterministic.** Their segments are freed by the GC
  eventually, which the book calls "less predictable" (Core Java Vol II 14e, §13.3,
  p. 869).
- **Reading GC logs with no baseline.** GC logging is off by default; enable
  `-Xlog:gc*` before problems, or capture logs during the incident and compare pause
  time and heap trend (Troubleshooting Java 2e, §11.1, pp. 229–230; §11.4, pp.
  241–247).

## 9. Verified example

Path: `code/java-jvm-memory-and-gc/` — Gradle wrapper 9.9.4, Java 27 toolchain, JUnit
6.1.3, no preview flags, compiler args `-Xlint:unchecked -Werror`.

```bash
(cd code/java-jvm-memory-and-gc && ./gradlew build)
```

Observation: BUILD SUCCESSFUL on Temurin 27.0.1.1 — 4 tests pass, 0 failures/errors
(`MemoryFactsTest` 4). The tests assert: `GarbageCollectorMXBean` names are non-empty
and non-blank; the heap snapshot has positive committed size, non-negative used size,
and used/committed within max when max is defined (otherwise max is `-1`); memory pools
are non-empty and heap pools are a proper subset of all pools; `Runtime.version()
.feature()` is 25. No test forces `System.gc()` or asserts timing, so the suite is
deterministic on a slow or busy machine.

## 10. Self-check

1. Name the shared and per-thread memory areas of a Java 27 JVM, and say which ones the
   garbage collector manages.
2. Where are virtual-thread stacks stored (JEP 444), and how does that differ from
   platform-thread stacks?
3. What is a stop-the-world pause, and why does compaction cause one?
4. Which collector is the default on Java 27, and for which environments?
5. Which ZGC mode exists on Java 27, and how do you select generational Shenandoah?
6. What does JEP 521 change about Shenandoah, and does generational mode become the
   default?
7. What is the default object-header layout on 64-bit Java 27, and how do you disable it?
8. List the five reachability levels and the reference type tied to each weaker claim.
9. When does `SoftReference` clear, and what makes `Cleaner` a safety net rather than a
   resource API?
10. What replaced permgen, what holds class metadata, and which flags size it?
11. Which flag enables GC logging, and what is the alias for `-Xlog:gc`?
12. What do `MemoryMXBean`, `MemoryPoolMXBean`, and `GarbageCollectorMXBean` report?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [JEP 523 G1 as Default Collector in All Environments](https://openjdk.org/jeps/523) | official | Summary, Goals | 2026-12-23 |
| 2 | [JEP 522 G1 Throughput](https://openjdk.org/jeps/522) | official | Summary, Goals, Description | 2026-12-23 |
| 3 | [JEP 333 ZGC](https://openjdk.org/jeps/333) | official | Summary | 2026-12-19 |
| 4 | [JEP 189 Shenandoah](https://openjdk.org/jeps/189) | official | Summary | 2026-12-19 |
| 5 | [JEP 439 Generational ZGC](https://openjdk.org/jeps/439) | official | Summary, Description | 2026-12-19 |
| 6 | [JEP 474 ZGC Generational Mode by Default](https://openjdk.org/jeps/474) | official | Summary | 2026-12-19 |
| 7 | [JEP 521 Generational Shenandoah](https://openjdk.org/jeps/521) | official | Summary, Description | 2026-12-19 |
| 8 | [JEP 534 Compact Object Headers by Default](https://openjdk.org/jeps/534) | official | Summary, Description | 2026-12-23 |
| 9 | [JEP 444 Virtual Threads](https://openjdk.org/jeps/444) | official | Description (stack chunks) | 2026-12-19 |
| 10 | [Oracle HotSpot GC Tuning Guide, Java SE 27](https://docs.oracle.com/en/java/javase/27/gctuning/) | official | Available Collectors; Ergonomics; Other Considerations; Logging | 2026-12-19 |
| 11 | [Java SE 27 `java` Command](https://docs.oracle.com/en/java/javase/27/docs/specs/man/java.html) | official | Heap, stack, logging flags | 2026-12-19 |
| 12 | [Java SE 27 API](https://docs.oracle.com/en/java/javase/27/docs/api/) | official | `java.lang.ref`, `ByteBuffer`, `java.lang.management` | 2026-12-19 |
| 13 | Java Performance, 2nd Edition (Oaks, 2020) | book | Ch. 5 pp. 121–123, 126–128, 144–145; Ch. 6 pp. 153, 160, 170, 174, 197–198; Ch. 7 p. 203 | 2026-12-19 |
| 14 | Troubleshooting Java, 2nd Edition (Spilcă, 2026) | book | Appendix E §E.1 pp. 319–321, §E.4 pp. 329–330; Ch. 11 §11.1 pp. 229–230, §11.4 pp. 241–247 | 2026-12-19 |
| 15 | Effective Java, 3rd Edition (Bloch, 2018) | book | Items 6–8 (pp. 22–35) | 2026-12-19 |
| 16 | Core Java, Volume II, 14th Edition (Horstmann, 2025, (c)2026) | book | §13.3 Arenas (pp. 868–870) | 2026-12-19 |
| 17 | Research packet `sources/excerpts/06-jvm-memory-and-gc.md` | internal | full excerpts and verified observations | 2026-12-19 |
## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-19: research packet, verified Java 27 code example (4 tests), and draft
  authored; build passes.
- 2026-12-19: independent verification and draft verification completed.
- 2026-12-23: updated to Java 27 latest-only facts: G1 default in all environments (JEP 523), compact object headers default (JEP 534), G1 throughput (JEP 522), and refreshed current capability table and sources.
