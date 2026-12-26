---
chapter: 11.profiling-and-troubleshooting
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Profiling and Troubleshooting JVM Applications

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | `jfr` prints, views aggregated data, summarizes, prints metadata, configures `.jfc`, scrubs, and assembles recordings. | Java SE 27 jfr Command Reference | yes |
| 2 | `jcmd Thread.print` prints all platform threads and mounted virtual threads with stack traces; `Thread.dump_to_file` writes all threads to a file. | Java SE 27 jcmd Command Reference | yes |
| 3 | `jcmd VM.info` prints JVM information; `GC.heap_dump` generates HPROF and is high-impact with a full GC unless `-all`; `GC.class_histogram` prints a class histogram; `JFR.start` starts a recording. | Java SE 27 jcmd Command Reference | yes |
| 4 | `jstack` prints Java thread stack traces for a Java process, core file, or remote debug server. | Java SE 27 jstack Command Reference | yes |
| 5 | JFR is a low-overhead HotSpot diagnostics framework (JEP 328); event streaming exposes data through a streaming API (JEP 349). | JEP 328; JEP 349 | yes |
| 6 | JEP 509 CPU-time profiling is experimental; JEP 515 adds ahead-of-time method profiling; JEP 518 adds cooperative sampling; JEP 520 adds method timing and tracing. | JEP 509; JEP 515; JEP 518; JEP 520 | yes |
| 7 | JEP 536 (Release 27) redacts sensitive command-line arguments and initial values of environment variables and system properties by default before a recording leaves the process; `-XX:FlightRecorderOptions` provides `redact-argument` and `redact-key`. | JEP 536 | yes |
| 8 | async-profiler is a sampling CPU and heap profiler using `AsyncGetCallTrace` and `perf_events`; it monitors non-Java threads such as GC and JIT compiler threads. | async-profiler GitHub | yes |
| 9 | Lab `JfrRecorderTest` (3) verifies custom event metadata, recording/reading marker and diagnostic events, and default redaction of a secret system property; `DeadlockDetectorTest` (2) detects and clears a real `ReentrantLock` deadlock; `SloArtifactsTest` validates runbook and postmortem sections. | Local `code/java-observability/` build | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-observability` — 41 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS on the JFR, JEP, jcmd, async-profiler, and heap-dump claims it checked; it did not independently read the JDK 27 jstack page or SRE SLO/postmortem pages in that run, and those claims were checked from the fetched official pages in the research packet. Chapter wording keeps JEP 509 marked experimental and attributes deadlock detection to the lab's `ThreadMXBean` test.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
