---
id: 01.jvm-memory-and-gc
title: JVM Memory Model and Garbage Collection
part: 01-java-25-lts
chapter: 6
level: senior
status: verified
verified_at: "2026-12-19"
versions:
  java: "25"
sources:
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
  - id: openjdk-jep490
    type: official
    locator: "Summary"
    url: "https://openjdk.org/jeps/490"
  - id: openjdk-jep521
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/521"
  - id: openjdk-jep519
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/519"
  - id: openjdk-jep444
    type: official
    locator: "Description (stack chunks)"
    url: "https://openjdk.org/jeps/444"
  - id: openjdk-jep363
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/363"
  - id: jdk25-gc-tuning
    type: official
    locator: "Available Collectors; Ergonomics; Other Considerations (Class Metadata and Compressed Class Pointers); Garbage Collector Implementation (logging)"
    url: "https://docs.oracle.com/en/java/javase/25/gctuning/"
  - id: jdk25-java-man
    type: official
    locator: "-Xms, -Xmx, -XX:InitialRAMPercentage, -XX:MaxRAMPercentage, -Xlog:gc*, -XX:ThreadStackSize"
    url: "https://docs.oracle.com/en/java/javase/25/docs/specs/man/java.html"
  - id: java25-api
    type: official
    locator: "java.lang.ref package summary; SoftReference, WeakReference, PhantomReference, ReferenceQueue, Cleaner; ByteBuffer; MemoryMXBean, MemoryPoolMXBean, MemoryManagerMXBean, GarbageCollectorMXBean"
    url: "https://docs.oracle.com/en/java/javase/25/docs/api/"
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
  - 01.java-25-overview
  - 01.collections-streams-generics
tags:
  - jvm
  - gc
  - memory
  - gc-logs
  - references
---

# JVM Memory Model and Garbage Collection

> **TL;DR** — Java 25 runs on HotSpot with a shared heap, one stack per platform
> thread, class metadata in native metaspace, and compiled code in the code cache.
> Garbage collection is stop-the-world work split into generations; which collector runs
> is a pause-time vs throughput choice. On JDK 25, G1 is the default on server-class
> machines, ZGC runs generational only (non-generational mode was removed in JDK 24),
> generational Shenandoah and opt-in compact object headers became product features
> ([JEP 521](https://openjdk.org/jeps/521), [JEP 519](https://openjdk.org/jeps/519)).
> Memory safety comes from reachability, not from manually freeing objects.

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
  strong references; soft, weak, and phantom references change the rules (Java SE 25
  `java.lang.ref` package summary).
- **Which collector runs, and what does it optimize?** Pause time, throughput, or
  footprint — each collector makes a different trade-off (Java Performance 2e, Ch. 5,
  pp. 121–123, 126–128; JDK 25 GC Tuning Guide, Available Collectors).
- **How do you see what is happening?** GC logs (`-Xlog:gc*`) and the
  `java.lang.management` MXBeans (Troubleshooting Java 2e, §11.1, pp. 229–230; Java SE
  25 `GarbageCollectorMXBean`, `MemoryMXBean`).

**Version gate.** What is current on Java 25:

| Item | Since | Java 25 status | Notes |
|---|---|---|---|
| G1 default on server-class machines | JDK 9 (JEP 248) | Default | Serial is the default otherwise (JDK 25 GC Tuning Guide, Ergonomics) |
| ZGC | JDK 11 (JEP 333) | Product feature | Generational mode only |
| Generational ZGC | JDK 21 (JEP 439) | Default ZGC mode since JDK 23 (JEP 474) | Non-generational mode removed in JDK 24 (JEP 490) |
| Shenandoah | JDK 12 (JEP 189) | Build-dependent product feature | Single-generation default; generational mode product feature in JDK 25 (JEP 521) |
| Compact object headers | JDK 25 (JEP 519) | Product feature, **opt-in** | `-XX:+UseCompactObjectHeaders`; not the default layout |
| Virtual-thread stacks in the heap | JDK 21 (JEP 444) | Final | Stored as stack-chunk objects on the GC heap |

## 2. How it works (deep dive)

### 2.1 Runtime memory areas

| Area | Shared? | Managed by GC? | Main flags / notes |
|---|---|---|---|
| Heap | Yes — all threads use the same heap | Yes | `-Xms`, `-Xmx`, `-XX:InitialRAMPercentage`, `-XX:MaxRAMPercentage` (Java SE 25 `java` command) |
| Stack (platform thread) | No — one per thread | No | Platform-thread stack size is platform-dependent; `-XX:ThreadStackSize` is in KB (Java SE 25 `java` command; Troubleshooting Java 2e, §E.1, pp. 319–321) |
| Virtual-thread stacks | n/a | Yes | Stored in the GC heap as stack-chunk objects that grow and shrink (JEP 444, Description) |
| Metaspace (class metadata) | Yes | Native memory, not Java heap | Replaced permgen in JDK 8; `-XX:MetaspaceSize`, `-XX:MaxMetaspaceSize` (JDK 25 GC Tuning Guide, Class Metadata; Java Performance 2e, p. 144) |
| Code cache | Yes | No | Holds JIT-compiled code; sized through `java` launcher options (Java SE 25 `java` command) |
| Direct buffers | Yes | Partly — contents may live off-heap | "may reside outside of the normal garbage-collected heap" (Java SE 25 `ByteBuffer`) |

Two clarifications that prevent confusion:

- `MemoryMXBean` splits usage into **heap** and **non-heap** memory. Non-heap covers
  class metadata, the code cache, and other JVM structures (Java SE 25 `MemoryMXBean`).
  Pool names and structure are implementation-dependent (Java SE 25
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

### 2.3 Collectors on JDK 25

| Collector | Flag | Pause behavior | Default? |
|---|---|---|---|
| Serial | `-XX:+UseSerialGC` | Single thread, stop-the-world for minor and full GC | Default on non-server-class configurations (JDK 25 GC Tuning Guide, Ergonomics) |
| Parallel (throughput) | `-XX:+UseParallelGC` | Multi-threaded, stop-the-world for minor and full GC | Not the default in modern JDKs; maximizes throughput (Java Performance 2e, pp. 126–127, 128) |
| G1 | `-XX:+UseG1GC` | Region-based, low pause; stop-the-world phases for young collections, concurrent work for old-generation reclamation | Default on server-class machines since JDK 9 (JEP 248; JDK 25 GC Tuning Guide, Ergonomics) |
| ZGC | `-XX:+UseZGC` | Concurrent compaction; generational only on JDK 25 | Opt-in; default ZGC mode is generational since JDK 23 (JEP 474); non-generational mode removed in JDK 24 (JEP 490) |
| Shenandoah | `-XX:+UseShenandoahGC` | Concurrent evacuation; single-generation by default | Opt-in; availability depends on the build; generational mode is a product feature in JDK 25 but not the default (JEP 521) |

Historical notes that trip up older material:

- The throughput collector was the default in JDK 8 on 64-bit machines with two or
  more CPUs; `-XX:+UseParallelOldGC` is obsolete (Java Performance 2e, pp. 126–127).
- CMS was removed in JDK 14 (JEP 363). On JDK 25 the VM warns "Ignoring option
  UseConcMarkSweepGC; support was removed" and continues with the default collector.
  The JDK 25 GC Tuning Guide documents Serial, Parallel, G1, and ZGC, not CMS (Java
  Performance 2e, Table 5-1, pp. 126–128, 174).
- Java Performance 2e (2020) says ZGC and Shenandoah need
  `-XX:+UnlockExperimentalVMOptions` (p. 197). On JDK 25 that is stale for ZGC and
  generational Shenandoah: both are product features (JEP 490, JEP 521). For
  Shenandoah, `-XX:ShenandoahGCMode=generational` selects the generational mode;
  `-XX:+UseZGC` alone selects generational ZGC (`ZGenerational` is obsoleted).

The exact default is configuration-dependent: G1 on server-class machines, Serial
otherwise (JDK 25 GC Tuning Guide, Ergonomics; JEP 248). Do not assume "G1 always".

### 2.4 Object layout and compact object headers (JEP 519)

On 64-bit HotSpot without compact headers, an object header is typically 12 bytes (96
bits) with compressed class pointers (8-byte mark word + 4-byte class pointer) and 16
bytes (128 bits) without them. `-XX:+UseCompressedOops` compresses object references, not
the class-pointer part of the header; compressed class pointers are 32-bit offsets in a
64-bit process (JDK 25 GC Tuning Guide, Other Considerations; JEP 450; JEP 519). This
is HotSpot implementation detail, not a Java SE guarantee.

JEP 519 moved **compact object headers** from an experimental feature to a product
feature in JDK 25: when enabled, the header shrinks to 64 bits (8 bytes) on 64-bit
HotSpot. It does **not** turn them on by default — enable them with
`-XX:+UseCompactObjectHeaders`, and JDK 25 no longer needs
`-XX:+UnlockExperimentalVMOptions` (JEP 519, Summary and Description). The smaller header reduces per-object footprint, which matters for
services with hundreds of millions of small objects, but it is an opt-in JVM-wide
change that must be validated against your profilers and native tooling.

### 2.5 Reachability, references, and cleaners

Java's reachability levels, in order, are **strongly**, **softly**, **weakly**,
**phantom** reachable, then **unreachable** (Java SE 25 `java.lang.ref` package
summary). An object is strongly reachable when it can be reached without traversing the
referent of a `Reference` object. The reference types encode weaker claims:

- **`SoftReference`** — cleared "at the discretion of the garbage collector in response
  to memory demand" (Java SE 25 `SoftReference`). Good for memory-sensitive caches;
  bad as a correctness guarantee, because the GC may clear it at any time under
  pressure.
- **`WeakReference`** — does not keep the referent alive; once weak references are
  cleared the object becomes eligible for reclamation (Java SE 25 `java.lang.ref`
  package summary). Use it for canonical maps and observer registrations that must not
  leak keys or listeners.
- **`PhantomReference`** — enqueued after the collector determines that the referent
  "may otherwise be reclaimed"; `get()` always returns `null`, so it cannot resurrect
  the object (Java SE 25 `PhantomReference`).
- **`ReferenceQueue`** — a registered reference is appended after the reachability
  change is detected; the program polls it with `poll()` or `remove()` (Java SE 25
  `ReferenceQueue`).
- **`Cleaner`** — runs a cleaning action after the cleaner knows the object "has
  become phantom reachable"; it uses phantom references and a queue internally (Java SE
  25 `Cleaner`). Cleaners are a safety net for native resources, not a replacement for
  deterministic closing.

Effective Java 3e is blunt about the boundary: finalizers are "unpredictable, often
dangerous, and generally unnecessary", deprecated as of Java 9, and cleaners are "less
dangerous than finalizers, but still unpredictable, slow, and generally unnecessary"
(Item 8, pp. 29–35). The reliable pattern is explicit ownership: `try`-with-resources,
`AutoCloseable`, arenas, and closing pools. Reachability does not mean "no leaks":
obsolete references in long-lived collections, caches, or listeners keep objects
strongly reachable forever (Effective Java 3e, Item 7, pp. 26–28).

### 2.6 Metaspace and off-heap memory

- The permanent generation was removed in JDK 8; class metadata now lives in native
  memory called metaspace (JDK 25 GC Tuning Guide, Class Metadata; Java Performance
  2e, p. 144). It grows dynamically from `-XX:MetaspaceSize` up to
  `-XX:MaxMetaspaceSize`; Java Performance 2e lists a 64-bit default initial size of
  20.75 MB and an unlimited maximum (p. 144, Table 5-10). A limit that is too low turns
  class-loading growth into an `OutOfMemoryError: Metaspace` (Java Performance 2e,
  p. 144; Troubleshooting Java 2e, §E.4, pp. 329–330).
- Direct buffers may live outside the garbage-collected heap (Java SE 25 `ByteBuffer`),
  so heap metrics alone can miss native-memory growth.
- The Foreign Function and Memory API manages off-heap segments through arenas (Core
  Java Vol II 14e, §13.3, pp. 868–870): a **confined** arena is single-thread and
  closed explicitly; a **shared** arena is multi-thread and closed explicitly; an
  **automatic** arena (`Arena.ofAuto()`) depends on the garbage collector to free its
  segments ("less predictable"); the **global** arena is never closed and its segments
  are never deallocated.

### 2.7 Heap sizing and GC logging

Sizing flags on Java 25 (Java SE 25 `java` command):

- `-Xms<size>` sets the minimum and initial heap size; `-Xmx<size>` sets the maximum
  heap size.
- `-XX:InitialRAMPercentage` defaults to 1.5625% and `-XX:MaxRAMPercentage` defaults to
  25%, so an unconfigured container heap is a quarter of what the JVM sees as RAM.
  Explicit `-Xmx` (or an explicit percentage) is standard practice for services.

GC logging is off by default. `-Xlog:gc*` enables GC-tagged messages; `-verbose:gc` is
an alias for `-Xlog:gc` (Troubleshooting Java 2e, §11.1, pp. 229–230; JDK 25 GC Tuning
Guide, Garbage Collector Implementation). GC logs record every collection from minor
to full and are the first place to look for long pauses, heap-usage trends, and full-GC
storms (Troubleshooting Java 2e, §11.4, pp. 241–247).

### 2.8 Observing memory with MXBeans

`java.lang.management` exposes the running JVM's own view (Java SE 25 API):

- `MemoryMXBean.getHeapMemoryUsage()` and `getNonHeapMemoryUsage()` return
  `MemoryUsage` (used, committed, max; max is `-1` when undefined).
- `MemoryPoolMXBean` exposes implementation-provided pools; heap pools are the ones
  with type `MemoryType.HEAP`. Names vary by collector and JVM.
- `GarbageCollectorMXBean` reports collection count and approximate accumulated
  elapsed time in milliseconds; either value may be unavailable and reported as `-1`.

These beans back Micrometer and OpenTelemetry JVM metrics, and they are what the
verified example reads for deterministic assertions.

## 3. Modern usage (Java 25 LTS)

All snippets below come from the verified module `code/java-jvm-memory-and-gc/`, which
uses only final JDK 25 APIs and no preview flags.

```java
// MemoryFacts — deterministic facts from java.lang.management
List<String> collectors = MemoryFacts.garbageCollectorNames(); // e.g. G1 Young/Old
HeapSnapshot heap = MemoryFacts.heapSnapshot();                // used, committed, max
List<String> pools = MemoryFacts.memoryPoolNames();            // all pools
List<String> heapPools = MemoryFacts.heapPoolNames();          // HEAP-type pools only
```

Current JDK 25 command-line flags (Java SE 25 `java` command; JDK 25 GC Tuning Guide;
JEP 519, JEP 521):

```bash
# Heap sizing
java -Xms512m -Xmx512m -XX:MaxMetaspaceSize=256m -jar app.jar
java -XX:InitialRAMPercentage=25 -XX:MaxRAMPercentage=75 -jar app.jar

# Collector selection
java -XX:+UseG1GC -jar app.jar             # default on server-class machines
java -XX:+UseZGC -jar app.jar              # generational ZGC only in JDK 25
java -XX:+UseParallelGC -jar app.jar       # throughput-oriented
java -XX:+UseShenandoahGC -jar app.jar     # where the build includes Shenandoah
java -XX:+UseShenandoahGC -XX:ShenandoahGCMode=generational -jar app.jar

# Opt-in compact object headers (product feature in JDK 25, not default)
java -XX:+UseCompactObjectHeaders -jar app.jar

# GC logging
java -Xlog:gc* -jar app.jar
```

## 4. What changed, deprecated, or removed

| Feature | Status | Since | Replacement / notes |
|---|---|---|---|
| G1 as default GC on server-class machines | Final | JDK 9 (JEP 248) | Serial remains the default on non-server-class configurations (JDK 25 GC Tuning Guide) |
| ZGC | Product feature; generational only | JDK 11 (JEP 333); generational default JDK 23 (JEP 474) | Non-generational mode removed in JDK 24 (JEP 490); no `UnlockExperimentalVMOptions` on JDK 25 |
| Generational Shenandoah | Product feature for generational mode; single-generation remains default | JDK 25 (JEP 521) | `-XX:+UseShenandoahGC` selects the collector; `-XX:ShenandoahGCMode=generational` selects generational mode |
| Compact object headers | Product feature, opt-in (not default) | JDK 25 (JEP 519) | `-XX:+UseCompactObjectHeaders`; 8-byte header when enabled on 64-bit HotSpot |
| CMS collector | Removed | JDK 14 (JEP 363) | Not offered in JDK 25; `-XX:+UseConcMarkSweepGC` is ignored with a warning and the default collector runs |
| `-XX:+UseParallelOldGC` | Obsolete | JDK 8 era | Use `-XX:+UseParallelGC` (Java Performance 2e, p. 127) |
| `-XX:+UnlockExperimentalVMOptions` before ZGC/Shenandoah | Stale for JDK 25 | Needed in 2020 book era | Not needed for ZGC or generational Shenandoah product features (JEP 490, JEP 521) |
| Permgen | Removed | JDK 8 | Metaspace in native memory (JDK 25 GC Tuning Guide, Class Metadata) |
| Finalizers | Deprecated | Java 9 | `Cleaner` as safety net; explicit `close()` preferred (Effective Java 3e, Item 8) |

## 5. Alternatives and trade-offs

- **G1 vs ZGC vs Shenandoah.** G1 is the balanced default: low pauses with region-based
  collection and acceptable throughput on server-class machines (JEP 248; Java
  Performance 2e, pp. 160–170). ZGC and Shenandoah target very short pauses through
  concurrent compaction, trading CPU and throughput for pause time (Java Performance 2e,
  pp. 197–198). Choose ZGC when tail latency under GC dominates and extra CPU is
  acceptable; keep G1 for general services.
- **Serial vs Parallel.** Serial is simple and single-threaded; Parallel uses multiple
  threads for throughput at the cost of stop-the-world pauses (Java Performance 2e,
  pp. 126–127). Both still fit small heaps and batch jobs.
- **Compact object headers on vs off.** On saves header bytes on every object (8 instead
  of 12/16 typical bytes) and is a product feature in JDK 25 (JEP 519); off keeps the
  default layout. Validate heap savings and tooling compatibility before enabling
  fleet-wide.
- **Strong vs soft vs weak vs phantom vs Cleaner.** Strong references are the default
  and leak when obsolete references survive in long-lived containers (Effective Java
  3e, Item 7). Soft references suit memory-sensitive caches but are cleared at GC
  discretion (Java SE 25 `SoftReference`). Weak references suit lookup keys and
  observer lists that must not hold objects alive. Phantom references and
  `ReferenceQueue` support cleanup coordination (Java SE 25 `PhantomReference`,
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

- Need a default collector for a typical backend service? Keep G1 (the server-class
  default); benchmark before changing.
- Tail latency too high and GC pauses are the cause? Measure with GC logs first, then
  try ZGC (generational only on JDK 25) or Shenandoah where available.
- Throughput batch job with a pause-tolerant contract? Parallel collector or Serial for
  tiny heaps.
- Heap grows with many small objects and memory footprint is tight? Evaluate
  `-XX:+UseCompactObjectHeaders` (JEP 519) with the same workload and tooling.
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
- [ ] Collector choice is deliberate; G1 is the default on server-class machines, not
      a universal constant.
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
- [ ] Any opt-in layout change (`-XX:+UseCompactObjectHeaders`) is validated against
      profilers, agents, and heap analysis tools.

## 8. Pitfalls

- **Assuming G1 is always the default.** G1 is default on server-class machines, Serial
  otherwise (JDK 25 GC Tuning Guide, Ergonomics; JEP 248).
- **Copying old GC flags.** `-XX:+UnlockExperimentalVMOptions` before ZGC/Shenandoah and
  CMS tuning flags come from Java 8/11-era material (Java Performance 2e, pp. 126–128,
  197) and are wrong for JDK 25 (JEP 490, JEP 521).
- **Thinking garbage collection means no memory management.** Obsolete references in
  long-lived containers keep objects strongly reachable (Effective Java 3e, Item 7,
  pp. 26–28).
- **Relying on finalizers or cleaners for correctness.** Finalizers are unpredictable
  and dangerous; cleaners are unpredictable and slow (Effective Java 3e, Item 8,
  pp. 29–35).
- **Using `System.gc()` as a strategy.** The runtime is not obliged to collect on
  demand; tests that depend on GC timing are flaky by construction.
- **Soft-reference caches that silently empty.** `SoftReference` is cleared at the
  collector's discretion in response to memory demand (Java SE 25 `SoftReference`).
- **Unlimited metaspace.** Class-loading growth can exhaust native memory; a too-low
  cap instead throws `OutOfMemoryError` for metaspace (Java Performance 2e, p. 144;
  Troubleshooting Java 2e, §E.4, pp. 329–330).
- **Watching only the heap.** Direct buffers may live outside the heap (Java SE 25
  `ByteBuffer`), and metaspace and code cache are native memory.
- **Automatic arenas treated as deterministic.** Their segments are freed by the GC
  eventually, which the book calls "less predictable" (Core Java Vol II 14e, §13.3,
  p. 869).
- **Reading GC logs with no baseline.** GC logging is off by default; enable
  `-Xlog:gc*` before problems, or capture logs during the incident and compare pause
  time and heap trend (Troubleshooting Java 2e, §11.1, pp. 229–230; §11.4, pp.
  241–247).

## 9. Verified example

Path: `code/java-jvm-memory-and-gc/` — Gradle wrapper 9.9.4, Java 25 toolchain, JUnit
6.1.3, no preview flags, compiler args `-Xlint:unchecked -Werror`.

```bash
(cd code/java-jvm-memory-and-gc && ./gradlew build)
```

Observation: BUILD SUCCESSFUL on Temurin 25.0.5.1 — 4 tests pass, 0 failures/errors
(`MemoryFactsTest` 4). The tests assert: `GarbageCollectorMXBean` names are non-empty
and non-blank; the heap snapshot has positive committed size, non-negative used size,
and used/committed within max when max is defined (otherwise max is `-1`); memory pools
are non-empty and heap pools are a proper subset of all pools; `Runtime.version()
.feature()` is 25. No test forces `System.gc()` or asserts timing, so the suite is
deterministic on a slow or busy machine.

## 10. Self-check

1. Name the shared and per-thread memory areas of a Java 25 JVM, and say which ones the
   garbage collector manages.
2. Where are virtual-thread stacks stored (JEP 444), and how does that differ from
   platform-thread stacks?
3. What is a stop-the-world pause, and why does compaction cause one?
4. Which collector is the default on server-class machines, and since which release?
5. Which ZGC mode exists on JDK 25, and which JEP removed the other one?
6. What does JEP 521 change about Shenandoah, and does generational mode become the
   default?
7. What does JEP 519 change about object headers in JDK 25, and how do you enable it?
8. List the five reachability levels and the reference type tied to each weaker claim.
9. When does `SoftReference` clear, and what makes `Cleaner` a safety net rather than a
   resource API?
10. What replaced permgen, what holds class metadata, and which flags size it?
11. Which flag enables GC logging, and what is the alias for `-Xlog:gc`?
12. What do `MemoryMXBean`, `MemoryPoolMXBean`, and `GarbageCollectorMXBean` report?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [JEP 248 Make G1 the Default Garbage Collector](https://openjdk.org/jeps/248) | official | Summary | 2026-12-19 |
| 2 | [JEP 333 ZGC](https://openjdk.org/jeps/333) | official | Summary | 2026-12-19 |
| 3 | [JEP 189 Shenandoah](https://openjdk.org/jeps/189) | official | Summary | 2026-12-19 |
| 4 | [JEP 439 Generational ZGC](https://openjdk.org/jeps/439) | official | Summary, Description | 2026-12-19 |
| 5 | [JEP 474 ZGC Generational Mode by Default](https://openjdk.org/jeps/474) | official | Summary | 2026-12-19 |
| 6 | [JEP 490 ZGC Remove the Non-Generational Mode](https://openjdk.org/jeps/490) | official | Summary | 2026-12-19 |
| 7 | [JEP 521 Generational Shenandoah](https://openjdk.org/jeps/521) | official | Summary, Description | 2026-12-19 |
| 8 | [JEP 519 Compact Object Headers](https://openjdk.org/jeps/519) | official | Summary, Description | 2026-12-19 |
| 9 | [JEP 444 Virtual Threads](https://openjdk.org/jeps/444) | official | Description (stack chunks) | 2026-12-19 |
| 10 | [Oracle HotSpot GC Tuning Guide, Java SE 25](https://docs.oracle.com/en/java/javase/25/gctuning/) | official | Available Collectors; Ergonomics; Other Considerations; Logging | 2026-12-19 |
| 11 | [Java SE 25 `java` Command](https://docs.oracle.com/en/java/javase/25/docs/specs/man/java.html) | official | Heap, stack, logging flags | 2026-12-19 |
| 12 | [Java SE 25 API](https://docs.oracle.com/en/java/javase/25/docs/api/) | official | `java.lang.ref`, `ByteBuffer`, `java.lang.management` | 2026-12-19 |
| 13 | Java Performance, 2nd Edition (Oaks, 2020) | book | Ch. 5 pp. 121–123, 126–128, 144–145; Ch. 6 pp. 153, 160, 170, 174, 197–198; Ch. 7 p. 203 | 2026-12-19 |
| 14 | Troubleshooting Java, 2nd Edition (Spilcă, 2026) | book | Appendix E §E.1 pp. 319–321, §E.4 pp. 329–330; Ch. 11 §11.1 pp. 229–230, §11.4 pp. 241–247 | 2026-12-19 |
| 15 | Effective Java, 3rd Edition (Bloch, 2018) | book | Items 6–8 (pp. 22–35) | 2026-12-19 |
| 16 | Core Java, Volume II, 14th Edition (Horstmann, 2025, (c)2026) | book | §13.3 Arenas (pp. 868–870) | 2026-12-19 |
| 17 | Research packet `sources/excerpts/06-jvm-memory-and-gc.md` | internal | full excerpts and verified observations | 2026-12-19 |
| 18 | [JEP 363 Remove the Concurrent Mark Sweep (CMS) Garbage Collector](https://openjdk.org/jeps/363) | official | Summary, Description | 2026-12-19 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-19: research packet, verified Java 25 code example (4 tests), and draft
  authored; build passes.
- 2026-12-19: independent verification against live official sources; fixed
  compact-header qualification (8-byte header only when enabled), strong-reachability
  wording, added CMS removal (JEP 363) and the Shenandoah generational flag. Status
  set to `verified`.
