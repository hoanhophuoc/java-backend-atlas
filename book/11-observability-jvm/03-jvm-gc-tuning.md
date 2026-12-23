---
id: 11.jvm-gc-tuning
title: 'Garbage Collection Tuning: G1, ZGC, Generational ZGC'
part: 11-observability-jvm
chapter: 3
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
- gc
- performance
---

# Garbage Collection Tuning: G1, ZGC, Generational ZGC

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** GC pauses/latency and memory footprint drive tail latency/cost; default JVM settings are often good, but wrong heap/GC/container configs cause outages.
- **Mental model:** allocation rate + live set + heap regions determine GC work; pick collector by latency/throughput/footprint constraints; measure before tuning.
- **Learning outcomes:** explain G1/ZGC/Shenandoah/Parallel basics; read GC logs/metrics; size heap/metaspace/containers; tune safely; diagnose pause/latency symptoms.
- **Prerequisites / artifact:** JVM memory model, observability; lab with GC logging, allocation load, G1 vs ZGC comparison, and container memory sizing.

## 2. How it works (deep dive)

- JVM memory: heap (young/old generations/regions), metaspace, thread stacks, code cache, direct buffers/native memory; container awareness/cgroup limits; OOM types (heap/metaspace/native/direct/killed).
- Collectors: Serial/Parallel, G1 (region/remembered sets/humongous), ZGC (generational in JDK 21+), Shenandoah; pause/latency vs throughput vs footprint trade-offs.
- GC mechanics: allocation/escape analysis/TLAB, minor/mixed/full GC, concurrent marking, barriers, reference types/finalization, humongous allocations.
- Sizing/config: `-Xms/-Xmx`, `MaxRAMPercentage`, metaspace/direct limits, container memory headroom, thread count/virtual threads, native libs.
- Diagnostics: `-Xlog:gc*`, JFR GC events, GC metrics via Micrometer/JMX, pause histograms, allocation profiling; distinguishing GC pauses from CPU/contention/IO.
- Tuning process: establish SLO/latency goals, measure baseline, one change at a time, load test, compare p99/p999/pause times/throughput/footprint; avoid cargo-cult flags.
- Virtual threads/structured concurrency effects on thread stacks/pinning and GC/allocation if relevant (verify JDK 27 details).
- Capacity/cost: heap vs pod limits vs replica count; HPA/JVM warmup/readiness; memory leak hunting (heap dump/dominator tree).

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Java 27 with default G1, optional ZGC/Shenandoah flags, Boot 4.2.1 Actuator/Micrometer/JFR; container memory limits; load-test harness.
- **Guided labs:** enable GC logs/JFR; run allocation/latency load with G1 vs ZGC; size heap with MaxRAMPercentage; detect leak/wrong container limit; p99/pause comparison.
- **Best practices:** measure with realistic load; leave native/container headroom; tune only after evidence; monitor GC pause/allocation/old-gen; test under container limits.
- **Code module (planned):** `code/java-jvm-gc/` — not written (config/load artifacts).

## 4. Latest capabilities in the pinned version (current APIs only)

- Java 27 HotSpot collectors: G1 default in all environments (JEP 523), ZGC, Serial, Parallel, and Shenandoah.
- Compact object headers by default (JEP 534), G1 throughput improvements (JEP 522), and JFR-based measurement.

## 5. Alternatives and trade-offs

- **G1 vs ZGC/Shenandoah:** G1 balances throughput/latency/footprint; ZGC/Shenandoah reduce pauses at CPU/memory overhead; measure under real load.
- **Parallel GC vs G1:** Parallel maximizes throughput for batch/offline; G1 better latency for services.
- **Larger heap vs more replicas:** larger heap reduces OOM pressure but pauses/GC work and blast radius; more replicas add scaling complexity/cost.
- **Virtual vs platform threads:** virtual threads simplify blocking concurrency but don't fix CPU/library pinning; test memory/threads.
- **When not to tune GC:** default GC with proper heap/container limits often sufficient; tune only with measured latency/GC issue.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Latency-sensitive service | Measure G1/ZGC and pick by p99/pauses | Blindly adding flags |
| Batch throughput | Parallel or appropriately sized G1 | Low-latency collector without evidence |
| Container deployment | MaxRAMPercentage + headroom + limits | Fixed heap ignoring container limit |
| Suspected memory leak | Heap dump/JFR/native tracking | Increasing heap repeatedly |
| High allocation/GC frequency | Reduce allocations/tune regions | Only resizing heap |

## 7. Production checklist

- [ ] Heap/container/native memory headroom sized and tested.
- [ ] GC logs/JFR/metrics enabled and dashboards/alerts set.
- [ ] Collector/flags justified by load tests with p99/pause data.
- [ ] OOM/leak runbook and heap-dump capture configured safely.
- [ ] Upgrade/JDK flag changes tested in staging.

## 8. Pitfalls

1. **Ignoring container limits** — OOM kill/native pressure; use MaxRAMPercentage and leave off-heap room.
2. **Cargo-cult GC flags** — unmeasured changes hurt throughput/pauses; evidence-based tuning.
3. **Fixed heap too large/small** — waste/OOM/GC thrash; size from live set/allocation.
4. **Tuning without load profile** — synthetic tests mislead; use realistic allocation/concurrency.
5. **No GC visibility** — blind to pauses/old-gen growth; enable logs/metrics/JFR.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** load test with GC logs/JFR; G1 vs ZGC comparison; container-limit sizing demo; pause/latency metrics and tuning report.
- **Evidence required at verification:** reproducible load results, GC logs/JFR excerpts, and JDK 27 official docs.

## 10. Self-check

1. What causes a full GC, and why does live set matter?
2. How do G1, ZGC, and Parallel GC trade off latency/throughput?
3. How should JVM heap be sized in containers?
4. When is GC tuning not the answer?

## 11. Sources

- **Target official sources:** Oracle/OpenJDK JDK 27 GC tuning/JFR docs, JEPs for ZGC generational/virtual threads, Spring Boot 4.2.1 JVM/container docs, Micrometer/JFR docs.
- **Volume books:** Java Performance: The Definitive Guide 2e; Optimizing Java; Site Reliability Engineering.
- **Packet plan:** create `sources/excerpts/11-jvm-gc-tuning.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
