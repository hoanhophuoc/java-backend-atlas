---
chapter: 01.jvm-performance-profiling
verifier: Fresh-context reviewer subagent
date: 2026-12-22
result: pass
---

# Verification: JVM Performance and Profiling

All official sources were re-fetched live on 2026-12-22 (openjdk.org JEP pages,
docs.oracle.com Java SE 25 man pages and API docs, OpenJDK JMH project page). Book
citations were checked against the extracted booktexts with printed-page offsets
(Java Performance 2e = PDF − 16; Troubleshooting Java 2e and Optimizing Cloud Native
Java 2e = PDF − 24). The research packet was not trusted blindly; packet quotes were
re-located on the live pages.

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | JEP 328 delivered in JDK 11; thread-local buffers → in-memory circular buffer; `.jfr` format and retention policy; two configuration sets; SPECjbb2015 "At most 1% performance overhead out-of-the-box" | openjdk.org/jeps/328 | yes | Exact quotes located |
| 2 | JEP 349 delivered in JDK 14; streaming overhead goal "less than 1% if possible"; `openRepository` does not start a recording; synchronous callbacks / recursion caveats | openjdk.org/jeps/349 | yes | Confirmed |
| 3 | JEP 509 delivered in JDK 25; `jdk.CPUTimeSample` experimental, Linux-only, not enabled by default; fields `startTime`, `eventThread`, `stacktrace`, `samplingPeriod`, `biased`; `jdk.CPUTimeSamplesLost`; `cpu-time-hot-methods` view; native CPU attributed to Java callers; depends on JEP 518 | openjdk.org/jeps/509 | yes | Confirmed |
| 4 | Throttle semantics: `throttle=10ms` per-platform-thread CPU interval; `throttle=500/s` spread across platform threads; default `500/s`; `profile.jfc` uses `10ms` | openjdk.org/jeps/509 | yes | Chapter wording matches JEP |
| 5 | `jdk.CPUTimeSample` / `jdk.CPUTimeSamplesLost` tagged `@Experimental` but do not need `-XX:+UnlockExperimentalVMOptions` | openjdk.org/jeps/509 | yes | Confirmed |
| 6 | Enabling CPU-time events does not affect execution-time events; both can be collected simultaneously | openjdk.org/jeps/509 | yes | Confirmed |
| 7 | JEP 518 delivered in JDK 25; stack walks at safepoints; removes reliance on asynchronous parsing heuristics; native threads keep existing approach; intrinsics can leave bias | openjdk.org/jeps/518 | yes | Confirmed |
| 8 | JEP 520 delivered in JDK 25; `jdk.MethodTiming` and `jdk.MethodTrace`; filter grammar `filter ::= target (";" target)*`, `class::method`, `::method`, `::<clinit>`, `::<init>`, `@Annotation`; overload names match all overloads; non-goals include arguments/non-static fields, methods without bytecode, many methods; <1% overhead explicitly not a goal | openjdk.org/jeps/520 | yes | Section attributions correct |
| 9 | JEP 520 examples: `java '-XX:StartFlightRecording:method-timing=::<clinit>,filename=clinit.jfr'`; `jfr view method-timing clinit.jfr`; `jdk.MethodTrace#filter=java.util.HashMap::resize` + `jfr print --stack-depth 20`; `jcmd <pid> JFR.start method-timing=@jakarta.ws.rs.GET` | openjdk.org/jeps/520 | yes | All four appear in the JEP |
| 10 | JEP 520 sensitive-data rationale for not recording arguments: confirmed under Alternatives | openjdk.org/jeps/520 | yes | Attribution fixed/accurate |
| 11 | JEP 515 delivered in JDK 25; HelloStreamWarmup 90 ms → 73 ms (19%); profiles add 250 KB, about 2.5% more than profile-less cache; no application/library/framework code change; existing AOT commands reused; online profiling continues | openjdk.org/jeps/515 | yes | Numbers exact |
| 12 | JEP 483 delivered in JDK 24; AOT cache workflow commands `AOTMode=record`/`AOTConfiguration`/`AOTMode=create`/`AOTCache`; "How to train your JVM" guidance | openjdk.org/jeps/483 | yes | Confirmed |
| 13 | Java SE 25 `java` command: `-XX:StartFlightRecording` equivalent to JFR.start; default settings `default.jfc`; event setting syntax; `FlightRecorderOptions`; `-XX:+PrintCompilation`; `-XX:+LogCompilation`; `-XX:+PrintInlining` requires `-XX:+UnlockDiagnosticVMOptions`; `-XX:-TieredCompilation`; `-Xlog` default and `-Xlog:disable`; `-Xlog:jfr+startup=warning` | docs.oracle.com Java SE 25 `java` man page | yes | Compiler flags confirmed in `java(1)` |
| 14 | Java SE 25 `jfr` command: `print`, `view`, `configure`, `metadata`, `summary`, `scrub`, `assemble`, `disassemble`; `--stack-depth` default 5; `--xml`/`--json`; `jfr view all-views <file>` and `jfr view types <file>`; `jfr configure --interactive` | docs.oracle.com Java SE 25 `jfr` man page | yes | Confirmed |
| 15 | Java SE 25 `jcmd` command: `JFR.start` impact Low; `JFR.stop` discards data without a filename; `JFR.view` exists | docs.oracle.com Java SE 25 `jcmd` man page | yes | Confirmed |
| 16 | JDK 25 Tools index lists `jfr` and `jcmd` and does not list `jmc` | docs.oracle.com Java SE 25 Tools index | yes | Confirmed |
| 17 | `jdk.jfr` API: unsupported field types silently ignored; transient fields excluded; String/Thread/Class supported; `Recording.stop()` cannot restart; configure before `start()`; `RecordingFile` and `EventStream` factories; `openRepository()` does not start recording; `setReuse(false)`; `RemoteRecordingStream` exists | docs.oracle.com Java SE 25 API | yes | Confirmed |
| 18 | JMH description quote includes real spellings "analysing" and "targetting" | openjdk.org/projects/code-tools/jmh/ | yes | Verbatim |
| 19 | Java Performance 2e: Ch. 2 p. 16 Fibonacci dead-code/warmup; p. 19 microbenchmark vs production; p. 32; pp. 37–38 JMH | booktexts/efd0c851797f.md | yes | PDF 32, 35, 48, 53 |
| 20 | Java Performance 2e: Ch. 3 pp. 65–66 sampling error/safepoint bias; pp. 74–79 JFR buffer/overhead/history | efd0c851797f.md | yes | PDF 81–82, 90–95 |
| 21 | Java Performance 2e: Ch. 4 pp. 93–94 C1/C2 tiered compilation; p. 97 PrintCompilation format; pp. 101–102 made not entrant/made zombie | efd0c851797f.md | yes | PDF 109–110, 113, 117–118 |
| 22 | Troubleshooting Java 2e Ch. 6 pp. 131–134 sampling-first workflow; pp. 139–142 instrumentation overhead/filtering | cfe330715204.md | yes | PDF 155–158, 163–166 |
| 23 | Optimizing Cloud Native Java 2e Ch. 12 p. 310 JFR/JMC history; pp. 314–316 sampling/safepoint bias; p. 319 AsyncGetCallTrace; p. 321 JFC profiles; pp. 323–324 jfr print/RecordingFile; p. 326 maxage/maxsize; Appendix A pp. 433–438 microbenchmarks/JMH | 15dd5dc4a205.md | yes | PDF 334, 338–340, 343, 345, 347, 350, 457–462 |

## Version-specific checks

- [x] Pinned version `java=25` matches `sources/registry/versions.yaml` (verified 2026-12-20).
- [x] JEP releases/status verified live: 328→11, 349→14, 483→24, 509/515/518/520→25.
- [x] Frontmatter source ids valid (13 official + 3 book ids); prerequisites/related ids
      exist (`01.java-27-overview`, `01.virtual-threads`, `01.jvm-memory-and-gc`).
- [x] Deprecated/removed and book-era stale claims are marked as stale where applicable.

## Code checks

- [x] Snippets in chapter §3.4 match `code/java-jvm-performance-profiling/` files
      (`WorkloadEvent.java`, `JfrWorkload.java`).
- [x] `(cd code/java-jvm-performance-profiling && ./gradlew build --console=plain)` ->
      BUILD SUCCESSFUL, 3 tests, 0 failures/errors, 0 skipped.
- [x] `./gradlew test --rerun-tasks` -> BUILD SUCCESSFUL, 3/3 tests pass.
- [x] Toolchain `./gradlew javaToolchains` confirms Eclipse Temurin JDK 25.0.5.1+2-LTS
      is used (`languageVersion = 25`, `options.release = 25`).
- [x] No preview flags or experimental JVM flags needed; tests are deterministic
      (no timing, GC, or sampling-count assertions).

## Findings

1. [minor, resolved] `jfr view types <file>` was suspected invalid; confirmed valid in
   Java SE 25 `jfr(1)`. No change needed.
2. [minor, resolved] Compiler flags attributed to the Java SE 25 `java` command were
   confirmed present in `java(1)`. No change needed.
3. [minor, resolved] Sensitive-data rationale attributed to JEP 520 "Alternatives"
   confirmed under that heading. No change needed.
4. [minor, fixed during verification round] JEP 515 cache-size wording updated from
   "about 2.5% of cache size" to "about 2.5% more than the profile-less cache" to match
   the JEP exactly.

No blocking or important findings remained.

## Verdict

Pass — every version-sensitive claim, command, flag, event/field name, filter-grammar
detail, default/throttle value, overhead wording, and book citation was located in a
live primary source or extracted book text, and the verified code example builds and
passes on the pinned JDK 25 toolchain. Chapter marked `verified` with `verified_at:
2026-12-22`.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only Java 27 coverage, pinned stack Java 27 / Spring Boot 4.2.1.
- **Sources checked (2026-12-23):** JEP 536 JFR in-process redaction, JEP 518 cooperative sampling, JEP 509 CPU-time profiling, JEP 520 method timing/tracing, JEP 515 AOT method profiles, JEP 349 streaming. Independent web verifier
  confirmed the Java 27/JEP facts and the Spring Boot 4.2.1 baseline; verifier wording
  fixes were applied (JEP 533 `onComplete` is a default hook; custom joiners must
  implement `result()` and `timeout()`).
- **Code:** module build and tests pass on Temurin 27.0.1.1 with Gradle 9.9.4.
- **Result:** pass; chapter updated in place for re-verification.
