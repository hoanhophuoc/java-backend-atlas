---
chapter: 01.jvm-memory-and-gc
verifier: Web Researcher (fresh-context review against live official sources)
date: 2026-12-19
result: pass
---

# Verification: JVM Memory Model and Garbage Collection

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | G1 is default on server-class machines since JDK 9 (JEP 248); Serial is the default otherwise | JEP 248; JDK 25 GC Tuning Guide, Ergonomics | yes | Guide wording: "G1 Collector on server-class machines, Serial Collector otherwise" |
| 2 | ZGC (JEP 333, JDK 11), Generational ZGC (JEP 439, JDK 21), generational mode by default (JEP 474, JDK 23), non-generational mode removed (JEP 490, JDK 24) | JEP 333/439/474/490 | yes | Titles, statuses, releases match; `-XX:+UseZGC` alone selects generational ZGC and `ZGenerational` is obsoleted |
| 3 | Shenandoah (JEP 189, JDK 12); JEP 521 (JDK 25) makes generational mode a product feature; single generation stays the default; `-XX:ShenandoahGCMode=generational` selects generational mode without experimental unlock | JEP 189, JEP 521 | yes | Confirmed exact JEP summary and default sentence |
| 4 | Compact object headers (JEP 519, JDK 25): product feature, not default, `-XX:+UseCompactObjectHeaders`, no experimental unlock; 8-byte header **when enabled**; previous header 96–128 bits (JEP 450) | JEP 519, JEP 450 | yes | Finding 1 fixed the "when enabled" qualification |
| 5 | Virtual-thread stacks live in the GC heap as stack-chunk objects (JEP 444, finalized in JDK 21) | JEP 444 | yes | Finding 2 fixed packet wording ("final in Java 27" -> finalized in JDK 21) |
| 6 | JDK 25 GC Tuning Guide: permgen removed in JDK 8 and class metadata in native memory; compressed class pointers are 32-bit offsets; `-verbose:gc` alias for `-Xlog:gc`; documents Serial, Parallel, G1, ZGC (no CMS) | JDK 25 GC Tuning Guide | yes | Exact quotes confirmed |
| 7 | Java SE 25 `java` command: `-Xms`/`-Xmx` wording; `InitialRAMPercentage` default 1.5625%; `MaxRAMPercentage` default 25%; ThreadStackSize in kilobytes | Java SE 25 `java` command | yes | Confirmed |
| 8 | Reachability levels strongly/softly/weakly/phantom/unreachable; strongly reachable = without traversing the **referent** of a `Reference` object; `SoftReference` cleared at GC discretion in response to memory demand; `PhantomReference` enqueued when referent "may otherwise be reclaimed" and `get()` returns null; `ReferenceQueue` uses `poll()`/`remove()`; `Cleaner` runs when object "has become phantom reachable" | Java SE 25 `java.lang.ref`, `SoftReference`, `PhantomReference`, `ReferenceQueue`, `Cleaner` | yes | Finding 3 fixed the strong-reachability wording |
| 9 | Direct-buffer contents "may reside outside of the normal garbage-collected heap" | Java SE 25 `ByteBuffer` | yes | Confirmed |
| 10 | `MemoryMXBean` heap/non-heap usage; `MemoryPoolMXBean` pools are implementation-dependent; `GarbageCollectorMXBean` reports count and approximate accumulated elapsed time in ms, either may be `-1` | Java SE 25 `java.lang.management` API | yes | Confirmed |
| 11 | CMS removed in JDK 14 (JEP 363); VM warns "Ignoring option UseConcMarkSweepGC; support was removed" and continues with the default collector | JEP 363 | yes | Finding 4 added this claim and source |
| 12 | Non-compact 64-bit HotSpot header is 12 bytes with compressed class pointers and 16 bytes without; `-XX:+UseCompressedOops` does not change the header size | JEP 450, JEP 519, JDK 25 GC Tuning Guide | yes | Confirmed; labelled as HotSpot implementation detail |
| 13 | Metaspace replaced permgen, holds class metadata (not `Class`/reflection objects, which live in heap); `-XX:MetaspaceSize`/`-XX:MaxMetaspaceSize`; 64-bit default initial 20.75 MB, unlimited max | Java Performance 2e, p. 144, Table 5-10; JDK 25 GC Tuning Guide, Class Metadata | yes | Book-specific defaults (2020 book) remain attributed to the book |
| 14 | All four arena types (`Arena.ofConfined`/`ofShared`/`ofAuto`/global) and their close semantics | Core Java Vol II 14e, §13.3, pp. 868–870 | yes | Matches book text |
| 15 | Effective Java Items 6–8 claims (finalizers deprecated since Java 9, unpredictable; cleaners unpredictable/slow; eliminate obsolete references) | Effective Java 3e, pp. 22–35 | yes | Matches book text |
| 16 | All code and flags use final JDK 25 APIs/options; no preview flags; example module has 4 deterministic tests | `code/java-jvm-memory-and-gc/`; build output | yes | `./gradlew build` -> BUILD SUCCESSFUL, 4 tests, 0 failures/errors/skipped |

## Version-specific checks

- [x] Pinned version `java=25` matches `sources/registry/versions.yaml` (row re-verified 2026-12-19 against openjdk.org/projects/jdk/25)
- [x] No deprecated/removed API claimed; all "since" values (9, 11, 12, 14, 21, 23, 24, 25) verified against JEP pages and the JDK 25 GC Tuning Guide
- [x] New features described (JEP 519, JEP 521) match official JEP text; stale book-era flags (CMS, `-XX:+UnlockExperimentalVMOptions` for ZGC/Shenandoah) are marked as stale

## Code checks

- [x] Snippets correspond to files in `code/java-jvm-memory-and-gc/` (`MemoryFacts`, `MemoryFactsTest`)
- [x] Build/test output captured: `(cd code/java-jvm-memory-and-gc && ./gradlew build)` -> BUILD SUCCESSFUL, 4 tests pass (0 failures/errors/skipped) on Temurin 25.0.5.1 / Gradle 9.9.4
- [x] No timing-dependent or forced-GC assertions

## Findings

1. [blocking, fixed] §2.4 and the version-gate prose stated the 8-byte header without saying it applies only when compact headers are enabled; corpus and packet updated to "when enabled".
2. [minor, fixed] Packet described JEP 444 as "final in Java 27"; corrected to "finalized in JDK 21".
3. [blocking, fixed] §2.5 said "without traversing a `Reference` object"; API wording is "without traversing the referent of a `Reference` object".
4. [important, fixed] CMS row only said deprecated; added JEP 363 removal in JDK 14 and the ignored-option warning (new `openjdk-jep363` source in registry, frontmatter, packet, sources table).

## Verdict

pass — after the four fixes, every version-sensitive claim matches live JDK 25 / JEP / Java SE 25 API sources, book claims match the cited book text, and all 4 tests pass with no preview flags. Chapter marked `verified` with `verified_at: 2026-12-19`.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only Java 27 coverage, pinned stack Java 27 / Spring Boot 4.2.1.
- **Sources checked (2026-12-23):** JEP 523 G1 default all environments, JEP 534 compact object headers default, JEP 522 G1 throughput, JEP 521 generational Shenandoah product feature, JEP 444 stack chunks. Independent web verifier
  confirmed the Java 27/JEP facts and the Spring Boot 4.2.1 baseline; verifier wording
  fixes were applied (JEP 533 `onComplete` is a default hook; custom joiners must
  implement `result()` and `timeout()`).
- **Code:** module build and tests pass on Temurin 27.0.1.1 with Gradle 9.9.4.
- **Result:** pass; chapter updated in place for re-verification.
