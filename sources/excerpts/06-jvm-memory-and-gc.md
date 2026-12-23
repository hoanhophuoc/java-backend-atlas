---
id: packet.06-jvm-memory-and-gc
chapter: 01.jvm-memory-and-gc
created: 2026-12-19
versions: { java: "25" }
status: complete
---

# Research Packet: JVM Memory Model and Garbage Collection

## Questions to answer

1. What memory areas does a Java 27 JVM use (heap, stacks, metaspace, code cache,
   off-heap), and which parts are shared between threads?
2. How does HotSpot garbage collection work at a high level: stop-the-world pauses,
   generations, minor vs full collections, compaction?
3. Which collectors exist in JDK 25, which is the default in which configuration, and
   what changed in recent releases (G1 default, Generational ZGC, non-generational ZGC
   removed, Generational Shenandoah product feature, compact object headers)?
4. What do object headers look like on 64-bit HotSpot in JDK 25, and what does JEP 519
   change (and not change)?
5. How do reachability, weak/soft/phantom references, `ReferenceQueue`, and `Cleaner`
   behave in Java SE 25, and how do they relate to memory leaks?
6. What does the Java 27 GC tuning guide recommend for collector selection, heap sizing,
   metaspace sizing, and GC logging, and which flags are current?
7. What do `MemoryMXBean`, `MemoryPoolMXBean`, and `GarbageCollectorMXBean` expose, and
   what should production code and operations monitor?
8. What are the alternatives, trade-offs, decision points, pitfalls, and production
   checklist items for memory and GC in backend services?

## Official sources (tier 1)

### openjdk-jdk25: JDK 25
- URL: https://openjdk.org/projects/jdk/25/
- Accessed: 2026-12-19
- Locator: Release page, Features
- Excerpt:
  > "JDK 25 reached General Availability on 16 September 2025."
  > "JDK 25 will be a long-term support (LTS) release from most vendors."

### openjdk-jep248: JEP 248 Make G1 the Default Garbage Collector
- URL: https://openjdk.org/jeps/248
- Status: Closed / Delivered, Release 9
- Accessed: 2026-12-19
- Locator: Summary
- Excerpt:
  > "Make G1 the default garbage collector on 32- and 64-bit server configurations."

### openjdk-jep333: JEP 333 ZGC: A Scalable Low-Latency Garbage Collector (Experimental)
- URL: https://openjdk.org/jeps/333
- Status: Closed / Delivered, Release 11 (originally experimental)
- Accessed: 2026-12-19
- Locator: Summary
- Excerpt:
  > "The Z Garbage Collector, also known as ZGC, is a scalable low-latency garbage
  > collector."

### openjdk-jep189: JEP 189 Shenandoah: A Low-Pause-Time Garbage Collector (Experimental)
- URL: https://openjdk.org/jeps/189
- Status: Closed / Delivered, Release 12 (originally experimental)
- Accessed: 2026-12-19
- Locator: Summary
- Excerpt:
  > Shenandoah "reduces GC pause times by doing evacuation work concurrently with the
  > running Java threads."

### openjdk-jep439: JEP 439 Generational ZGC
- URL: https://openjdk.org/jeps/439
- Status: Closed / Delivered, Release 21
- Accessed: 2026-12-19
- Locator: Summary, Description
- Excerpt:
  > Extends ZGC "to maintain separate generations for young and old objects" (summary
  > paraphrase: young objects are collected more frequently than old ones).

### openjdk-jep474: JEP 474 ZGC: Generational Mode by Default
- URL: https://openjdk.org/jeps/474
- Status: Closed / Delivered, Release 23
- Accessed: 2026-12-19
- Locator: Summary
- Excerpt:
  > "Switch the default mode of the Z Garbage Collector (ZGC) to the generational mode."
  > The JEP deprecated the non-generational mode with intent to remove it.

### openjdk-jep490: JEP 490 ZGC: Remove the Non-Generational Mode
- URL: https://openjdk.org/jeps/490
- Status: Closed / Delivered, Release 24
- Accessed: 2026-12-19
- Locator: Summary
- Excerpt:
  > "Remove the non-generational mode of the Z Garbage Collector (ZGC), keeping the
  > generational mode as the default for ZGC."
  > `-XX:+UseZGC` is sufficient on JDK 25; the `ZGenerational` option is obsoleted.

### openjdk-jep363: JEP 363 Remove the Concurrent Mark Sweep (CMS) Garbage Collector
- URL: https://openjdk.org/jeps/363
- Status: Closed / Delivered, Release 14
- Accessed: 2026-12-19
- Locator: Summary, Description
- Excerpt:
  > Removes the CMS garbage collector from the JDK. The VM warns "Ignoring option
  > UseConcMarkSweepGC; support was removed" and continues using the default collector.

### openjdk-jep521: JEP 521 Generational Shenandoah
- URL: https://openjdk.org/jeps/521
- Status: Closed / Delivered, Release 25
- Accessed: 2026-12-19
- Locator: Summary, Description
- Excerpt:
  > "Change the generational mode of the Shenandoah garbage collector from an
  > experimental feature to a product feature."
  > "By default, Shenandoah will continue to use a single generation."
  > Collector flag `-XX:+UseShenandoahGC`; generational mode is selected separately
  > with `-XX:ShenandoahGCMode=generational` and needs no experimental unlock flag.

### openjdk-jep519: JEP 519 Compact Object Headers
- URL: https://openjdk.org/jeps/519
- Status: Closed / Delivered, Release 25
- Accessed: 2026-12-19
- Locator: Summary, Description
- Excerpt:
  > Moves compact object headers from an experimental to a product feature. They are
  > **not** the default layout. Enabled with `-XX:+UseCompactObjectHeaders`; JDK 25 no
  > longer requires `-XX:+UnlockExperimentalVMOptions`.
  > When enabled, compact headers reduce the header to 64 bits (8 bytes) on 64-bit
  > HotSpot. JEP 450 describes the previous header as between 96 bits (12 bytes) and
  > 128 bits (16 bytes).

### openjdk-jep444: JEP 444 Virtual Threads
- URL: https://openjdk.org/jeps/444
- Status: Closed / Delivered, Release 21 (final; finalized in JDK 21)
- Accessed: 2026-12-19
- Locator: Description (stack chunks)
- Excerpt:
  > Virtual-thread stacks are stored in the GC heap as stack-chunk objects and grow or
  > shrink as needed.

### jdk25-gc-tuning: Oracle HotSpot Garbage Collection Tuning Guide, Java SE 25
- URL: https://docs.oracle.com/en/java/javase/25/gctuning/
- Accessed: 2026-12-19
- Locator: Available Collectors; Ergonomics; Other Considerations (Class Metadata and
  Compressed Class Pointers); Garbage Collector Implementation (logging)
- Excerpt (Available Collectors / Ergonomics):
  > Oracle's JDK 25 guide documents Serial, Parallel, G1, and ZGC, and says G1 is the
  > default on server-class machines and Serial otherwise.
- Excerpt (Class Metadata):
  > "Starting with JDK 8, the permanent generation was removed and the class metadata is
  > allocated in native memory."
  > `-XX:MaxMetaspaceSize` caps class metadata (metaspace) in native memory.
  > Compressed class pointers are 32-bit offsets in a 64-bit process.
- Excerpt (Logging):
  > `-verbose:gc` is an alias for `-Xlog:gc`; `-Xlog:gc*` includes messages with the
  > `gc` tag and additional tags.

### jdk25-java-man: Java SE 25 `java` Command Reference
- URL: https://docs.oracle.com/en/java/javase/25/docs/specs/man/java.html
- Accessed: 2026-12-19
- Locator: `-Xms`, `-Xmx`, `-XX:InitialRAMPercentage`, `-XX:MaxRAMPercentage`,
  `-Xlog:gc*`, `-XX:ThreadStackSize`
- Excerpt:
  > `-Xms<size>` "Sets the minimum and the initial size ... of the heap."
  > `-Xmx<size>` "Specifies the maximum size ... of the heap."
  > `-XX:InitialRAMPercentage` default 1.5625%; `-XX:MaxRAMPercentage` default 25%.
  > `-XX:ThreadStackSize=` is documented in KB (platform-thread stack size).

### java25-api: Java SE 25 API (java.base and java.management)
- URL: https://docs.oracle.com/en/java/javase/25/docs/api/
- Accessed: 2026-12-19
- Locators and excerpts:
  - `java.lang.ref` package summary: reachability levels are strong, soft, weak,
    phantom, then unreachable; "strongly reachable" means reachable "without traversing
    the referent of a `Reference` object".
  - `SoftReference`: cleared "at the discretion of the garbage collector in response to
    memory demand."
  - `PhantomReference`: enqueued after the collector determines the referent "may
    otherwise be reclaimed"; `get()` always returns `null`.
  - `ReferenceQueue`: registered references are appended after the reachability change
    is detected; retrieved with `poll()` or `remove()`.
  - `Cleaner`: cleaning actions run after the cleaner is notified that the object "has
    become phantom reachable"; uses phantom references and a queue.
  - `ByteBuffer`: direct-buffer contents "may reside outside of the normal
    garbage-collected heap."
  - `MemoryMXBean`: `getHeapMemoryUsage()` and `getNonHeapMemoryUsage()`.
  - `MemoryPoolMXBean`: implementation-provided pools; `getMemoryPoolNames()` on
    `MemoryManagerMXBean`; names and pool structure are implementation-dependent.
  - `GarbageCollectorMXBean`: collection count and approximate accumulated elapsed time
    in milliseconds; either may be unavailable and reported as `-1`.

## Books (tier 2)

### efd0c851797f: Java Performance, 2nd Edition (Scott Oaks, 2020)
- Note: written in the Java 8/11 era (its Table 5-1 covers JDK 8, 11, 12); use for GC
  mechanics and tuning approach, not for JDK 25 defaults or flags.
- Locators:
  - Chapter 5 "An Introduction to Garbage Collection", pp. 121–152:
    - p. 122: GC performance is dominated by finding unused objects, making memory
      available, and compacting the heap; different collectors differ in compaction.
      > "The pauses when all application threads are stopped are called stop-the-world
      > pauses. These pauses generally have the greatest impact on the performance of an
      > application, and minimizing those pauses is one important consideration when
      > tuning GC."
    - p. 123: generational collectors split the heap into old (tenured) and young
      generations; young generation = eden + survivor spaces.
    - pp. 126–128: serial collector (single thread, stop-the-world, `-XX:+UseSerialGC`);
      throughput/parallel collector (multiple threads, stop-the-world, `-XX:+UseParallelGC`,
      default in JDK 8 on 64-bit machines with 2+ CPUs; `UseParallelOldGC` obsolete);
      CMS collector ("the first concurrent collector", deprecated in JDK 11/12).
    - p. 144: "Sizing Metaspace". Metaspace holds class metadata, replaced permgen; it
      does not hold the `Class` objects or reflection objects, which live in the heap.
      Default 64-bit JVM: initial 20.75 MB, maximum unlimited
      (`-XX:MetaspaceSize`, `-XX:MaxMetaspaceSize`).
  - Chapter 6 "Garbage Collection Algorithms", pp. 153–202:
    - p. 153: "Understanding the Throughput Collector".
    - p. 160: "Understanding the G1 Garbage Collector".
    - p. 170: "Tuning G1 GC".
    - p. 174: "Understanding the CMS Collector" (historical; CMS removed from modern
      JDKs).
    - p. 197: "Concurrent Compaction: ZGC and Shenandoah". In this book ZGC and
      Shenandoah are experimental and need `-XX:+UnlockExperimentalVMOptions`; on JDK 25
      that is obsolete (see JEP 521 and JEP 490: ZGC and generational Shenandoah are
      product features, non-generational ZGC is removed).
    - p. 197–198: "both collectors allow concurrent compaction of the heap, meaning that
      objects in the heap can be moved without stopping all" application threads.
  - Chapter 7 "Heap Memory Best Practices", pp. 203+:
    - p. 203: two conflicting goals — create objects sparingly and discard them
      quickly, and reuse expensive objects; reusing objects makes them long-lived and
      affects the garbage collector.

### cfe330715204: Troubleshooting Java, 2nd Edition (Laurențiu Spilcă, 2026)
- Locators:
  - Appendix E "Memory management in Java apps", pp. 319–330:
    - §E.1 pp. 319–321: stack vs heap; "The heap is a singular memory location, and all
      the app's threads use it. However, each thread has its own memory location, called
      a stack."
    - §E.4 pp. 329–330: metaspace holds data types (class metadata descriptors); a full
      metaspace throws an `OutOfMemoryError` announcing that the metaspace is full.
  - Chapter 11 "Analyzing potential JVM problems with GC logs", pp. 228–247:
    - §11.1 pp. 229–230: GC logging is off by default; enable with `-Xlog:gc*`;
      GC logs record every GC event from minor collections to full cleanups.
    - §11.4 pp. 241–247: reading pause times, heap-usage trends, and full-GC events.

### fb0b6e76f882: Effective Java, 3rd Edition (Joshua Bloch, 2018)
- Note: covers Java 9; memory-management items remain applicable.
- Locators:
  - Item 6 "Avoid creating unnecessary objects", pp. 22–25: reuse immutable objects;
    `new String("bikini")` is the canonical bad example.
  - Item 7 "Eliminate obsolete object references", pp. 26–28: a garbage-collected
    language does not remove the need to think about memory; null out references in
    custom containers (the `Stack` example).
  - Item 8 "Avoid finalizers and cleaners", pp. 29–35: "Finalizers are unpredictable,
    often dangerous, and generally unnecessary." Deprecated as of Java 9; "Cleaners are
    less dangerous than finalizers, but still unpredictable, slow, and generally
    unnecessary."

### 9970b5867fc5: Core Java, Volume II — Advanced Features, 14th Edition (Cay S. Horstmann, 2025, (c)2026)
- Locator: §13.3 "Arenas", pp. 868–870.
- Excerpt:
  > "An arena manages the lifetime of off-heap memory segments." Confined arenas are
  > single-thread and closed by `close()`; shared arenas are multi-thread and closed by
  > `close()`; "the garbage collector will eventually deallocate memory segments" for
  > automatic arenas (`Arena.ofAuto()`), "less predictable"; the global arena is never
  > closed and its memory is never deallocated.

## Verified example observations

- Module: `code/java-jvm-memory-and-gc/` (Gradle wrapper 9.9.4 copied from
  `code/java-collections-streams/`, Java 27 toolchain, JUnit Jupiter 6.1.3, no preview
  flags, compiler args `-Xlint:unchecked -Werror`).
- Build run: `(cd code/java-jvm-memory-and-gc && ./gradlew build)` -> BUILD SUCCESSFUL
  on Temurin 25.0.5.1 — 4 tests pass, 0 failures/errors/skipped (`MemoryFactsTest` 4).
- The tests check deterministic facts only: `GarbageCollectorMXBean` names are non-empty
  and non-blank; the heap snapshot has committed > 0, used >= 0, used and committed
  <= max when max >= 0, else max == -1; memory pools are non-empty and heap pools are a
  proper subset of all pools (non-heap pools exist); `Runtime.version().feature()` is 25.
- No test forces `System.gc()` and no test asserts timing or weak-reference clearing, so
  the suite does not depend on GC scheduling. Reference-type behavior is cited from the
  Java SE 25 API contract, not asserted by a test.

## Open questions / contradictions

- **Defaults differ by configuration:** G1 is default on server-class machines (JEP 248;
  Oracle JDK 25 ergonomics), Serial otherwise. Do not state "G1 is always the default".
- **Book drift:** Java Performance 2e says ZGC/Shenandoah need
  `-XX:+UnlockExperimentalVMOptions` and that CMS is an option; on JDK 25 that is stale
  (JEP 490 removed non-generational ZGC, JEP 521 made generational Shenandoah a product
  feature, JEP 363 removed CMS in JDK 14 and the JDK 25 tuning guide does not offer
  CMS). The chapter must mark this drift in §4.
- **Object header sizes:** 8-byte compact header (JEP 519, opt-in via
  `-XX:+UseCompactObjectHeaders`, not default); non-compact 64-bit HotSpot header is
  typically 12 bytes with compressed class pointers and 16 bytes without. This is
  HotSpot implementation detail, not a Java SE guarantee — label it as such.
- **ZGC/Shenandoah smoke test:** `-XX:+UseZGC`/`-XX:+UseShenandoahGC` availability
  depends on the build; Shenandoah is not in every vendor build.

## 2026-12-23 latest-only revision

- Chapter updated to Java 27 pinned stack and current APIs only; checked against
  JEP 523 G1 default all environments, JEP 534 compact object headers default, JEP 522 G1 throughput, JEP 521 generational Shenandoah product feature, JEP 444 stack chunks (official OpenJDK JEP pages, accessed 2026-12-23).
- Current capability table, checklist, sources, and code/toolchain updated for
  re-verification; lab builds and passes on Temurin 27.0.1.1.
