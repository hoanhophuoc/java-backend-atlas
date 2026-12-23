---
id: 11.profiling-and-troubleshooting
title: Profiling and Troubleshooting JVM Applications
part: 11-observability-jvm
chapter: 4
level: senior
status: outline
verified_at: null
versions:
  java: '27'
sources: []
prerequisites: []
related: []
tags:
- jvm
- profiling
---

# Profiling and Troubleshooting JVM Applications

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** production incidents require finding root cause fast under pressure; profiling and systematic troubleshooting turn guesswork into evidence.
- **Mental model:** symptom → scope/impact → signals (metrics/logs/traces/GC/profiles) → hypotheses → targeted diagnosis → fix/mitigate → verify/postmortem.
- **Learning outcomes:** run safe production diagnostics; capture JFR/heap dumps/thread dumps; find CPU/latency/memory/lock bottlenecks; write incident timelines and postmortems.
- **Prerequisites / artifact:** observability pillars, GC basics, JVM tools; lab with slow/leaky/deadlocked app and reproductions plus profiles.

## 2. How it works (deep dive)

- Troubleshooting method: define impact/scope/timeline, check recent changes/dependencies, usered metrics/logs/traces, isolate layer (edge/app/JVM/DB/external), falsify hypotheses, mitigate then root-cause.
- JVM diagnostics: `jcmd` (VM.info, GC.class_histogram, Thread.print, JFR.start/dump, GC.heap_dump), `jstack`, `jmap`, `jstat` where available; JFR continuous recording/low overhead; async-profiler/perf (flame graphs).
- CPU/latency diagnosis: CPU profile vs off-CPU/IO wait, lock contention/deadlocks, thread pool starvation, GC/alloc hot spots, syscall/DB/network waits; flame graphs.
- Memory diagnosis: leak patterns (growing heap/old gen/metaspace/threads/direct buffers), heap dump analysis/dominators/retained size, class histogram, OOM types; safe dump capture/disk limits.
- Database/query issues: slow query logs, pool saturation, N+1/lock waits, connection leaks; evidence vs guessing.
- Threads/concurrency: deadlocks (`Thread.print`), virtual thread pinning/blocking (JDK 27), common fork-join/starvation; thread dumps correlation.
- Production safety: minimal overhead, time-boxed recording, avoiding stop-the-world-heavy dumps in critical load, ephemeral debug containers, runbook/access controls; redact secrets in dumps.
- Incident/postmortem: timeline/impact/metrics, mitigation vs fix, blameless RCA, action items; observability gaps discovered.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** JDK 27 diagnostic tools/JFR, Boot 4.2.1 Actuator/Micrometer/Tracing, async-profiler (version verified), container-friendly `jcmd`/ephemeral diagnostics; lab app with reproducible incident.
- **Guided labs:** reproduce 500/high-latency incident; use metrics/traces/logs to localize; capture JFR/thread dump/heap dump; identify CPU/memory/lock/DB cause; write timeline/postmortem.
- **Best practices:** verify symptom/scope first; use low-overhead recordings; correlate timestamps/contexts; mitigate customer impact before deep RCA; add regression signal/alert; document runbooks.
- **Code module (planned):** `code/java-profiling-troubleshooting/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Java 27 JFR features: in-process data redaction (JEP 536), method timing/tracing, CPU-time profiling, and cooperative sampling.
- JFR streaming, async-profiler, heap/thread dumps, and Spring Boot 4.2.1 Actuator diagnosis.

## 5. Alternatives and trade-offs

- **JFR vs async-profiler vs sampling profiler:** JFR is low-overhead/built-in with broad events; async-profiler/Java Flight Recorder profilers give deep CPU/alloc/lock flame graphs; choose by question and prod safety.
- **Continuous JFR vs on-demand:** continuous catches rare incidents but uses overhead/retention; on-demand is focused but may miss occurrence.
- **Heap dump vs class histogram:** histogram is light/predictive; heap dump is heavy but details retained sizes/references.
- **Mitigation vs root-cause during incident:** mitigate first for severe impact; gather evidence before/after for RCA.
- **When not to profile:** obvious config/deploy regression or known dependency outage; check cheap signals first.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| High CPU/latency | Low-overhead JFR/profile + traces/metrics | Restarting blindly without evidence |
| Suspected deadlock | Thread dump (`jcmd Thread.print`) | Guessing from logs only |
| Memory growth/OOM | Heap histogram then controlled heap dump | Heap dump on overloaded prod without limits |
| Slow dependency | Trace spans/DB slow logs | App CPU profile only |
| Recurring incident | Continuous JFR/observability + runbook | Ad-hoc debugging every time |

## 7. Production checklist

- [ ] Diagnostic access/runbook exists (JFR, dumps, thread dumps) and is rehearsed.
- [ ] Heap-dump/disk/memory safeguards and sensitive-data handling defined.
- [ ] Observability covers required signals; gaps tracked.
- [ ] Incidents produce timeline/postmortem/action items.
- [ ] Regression alerts/tests added after fixes.

## 8. Pitfalls

1. **Restarting first and losing evidence** — root cause remains; capture diagnostics/mitigate carefully.
2. **Heavy dumps in production** — latency/disk/OOM risk; use time-boxed low-overhead tools.
3. **Ignoring off-CPU/IO/DB waits** — CPU profile shows nothing; include traces/slow queries/blocked threads.
4. **Guessing without timeline/correlation** — misdiagnosis; align timestamps/contexts.
5. **No postmortem/blameless follow-through** — incident repeats; document actions and verify.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** reproducible slow/leaky/deadlocked app; JFR/thread dump/heap histogram/profile evidence; incident timeline and postmortem artifact; fix + regression signal.
- **Evidence required at verification:** captured diagnostics/artifacts, before/after reproduction, and official JDK/Spring docs.

## 10. Self-check

1. What is a systematic first 15 minutes of backend troubleshooting?
2. How do JFR, profilers, and heap dumps differ in overhead and use?
3. How do you diagnose a deadlock or virtual-thread pinning?
4. What belongs in a blameless postmortem?

## 11. Sources

- **Target official sources:** OpenJDK/JDK 27 diagnostic tools and JFR docs, Spring Boot 4.2.1 actuator/observability docs, async-profiler docs, SRE workbook postmortem guidance.
- **Volume books:** Java Performance: The Definitive Guide 2e; Optimizing Java; Site Reliability Engineering; Systems Performance.
- **Packet plan:** create `sources/excerpts/11-profiling-and-troubleshooting.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
