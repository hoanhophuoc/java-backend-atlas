---
chapter: 11.jvm-gc-tuning
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Garbage Collection Tuning: G1, ZGC, Generational ZGC

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | JEP 523 (Release 27) makes G1 the default garbage collector in all environments when no collector is specified; an explicit collector overrides the default. | JEP 523 | yes |
| 2 | JEP 522 (Release 26) improves G1 throughput by reducing synchronization between application and GC threads and shrinking write-barrier code; it is included in JDK 27. | JEP 522 | yes |
| 3 | JEP 534 (Release 27) makes compact object headers the default layout, reducing headers from 96 bits to 64 bits on 64-bit architectures; the old layout is not removed. | JEP 534 | yes |
| 4 | Generational ZGC separates young and old generations (JEP 439); generational mode became default (JEP 474, Release 23); non-generational mode was removed (JEP 490, Release 24), leaving generational ZGC in Java 27. | JEP 439; JEP 474; JEP 490 | yes |
| 5 | Shenandoah is available as a low-pause-time HotSpot collector (JEP 189); the chapter does not claim generational Shenandoah is the JDK 27 default. | JEP 189 | yes |
| 6 | `jcmd VM.info`, `GC.class_histogram`, `GC.heap_dump`, and `Thread.print` behave as documented; `GC.heap_dump` is high-impact and requests a full GC unless `-all` is specified; `Thread.print` includes platform and mounted virtual threads. | Java SE 27 jcmd Command Reference | yes |
| 7 | `jfr` supports `print`, `view`, `summary`, `metadata`, `configure`, `scrub`, and `assemble`; `summary` prints statistics and `view` displays aggregated data. | Java SE 27 jfr Command Reference | yes |
| 8 | Lab `GcDiagnosticsTest` (4) verifies G1 collectors by default, heap and collection snapshots, container heap sizing with 614 MB heap and 410 MB headroom for 1024 MB at 60%, and 1536 MB heap and 512 MB headroom for 2048 MB at 75%; `GcLogParserTest` (3) summarizes sampled GC pauses; `JfrRecorderTest` (3) verifies JFR redaction. | Local `code/java-observability/` build | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-observability` — 41 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS and confirmed JEP release numbers, default collector behavior, compact-header details, ZGC mode history, and jcmd/jfr commands. The verifier could not independently re-check the Oracle GC tuning guide publication month or JEP 189's short description; those packet statements were taken from the fetched Oracle Java SE 27 page and OpenJDK JEP title. The chapter avoids claiming generational Shenandoah as a JDK 27 default.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
