---
id: 01.virtual-threads
title: Virtual Threads in Java 25 LTS
part: 01-java-25-lts
chapter: 3
level: middle
status: verified
verified_at: "2026-12-17"
versions:
  java: "25"
sources:
  - id: openjdk-jep444
    type: official
    locator: "Summary, Description, Thread-local variables, Observing virtual threads"
    url: "https://openjdk.org/jeps/444"
  - id: openjdk-jep491
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/491"
  - id: openjdk-jep505
    type: official
    locator: "Summary, Description (preview)"
    url: "https://openjdk.org/jeps/505"
  - id: openjdk-jep506
    type: official
    locator: "Summary, Description, Inheriting scoped values"
    url: "https://openjdk.org/jeps/506"
  - id: java25-api
    type: official
    locator: "Thread, Executors, ScopedValue"
    url: "https://docs.oracle.com/en/java/javase/25/docs/api/"
  - id: core-java-vol1-14e
    type: book
    locator: "§10.3, §10.4.5 (pp. 779-780, 788, 794, 807-808)"
  - id: modern-concurrency-java
    type: book
    locator: "Ch. 2 (pp. 31-60), Ch. 4 (p. 125), Ch. 5 (p. 217)"
prerequisites:
  - 01.language-features
related:
  - 01.java-25-overview
  - 01.structured-concurrency-scoped-values
tags:
  - concurrency
  - virtual-threads
  - java25
  - scoped-values
---

# Virtual Threads in Java 25 LTS

> **TL;DR** — A virtual thread is a JDK-managed `java.lang.Thread` that runs on an OS
> thread only while it is executing, so thousands of blocking tasks can share a few
> carrier threads (JEP 444, final since Java 21). Java 24's JEP 491 removed `synchronized`
> monitor pinning; Java 25 finalized scoped values (JEP 506) while structured concurrency
> (JEP 505) remains **preview**. Use virtual threads for I/O-bound request-per-task work,
> limit scarce resources with semaphores instead of pools, and do not expect CPU-bound
> code to get faster.

## 1. Why it matters / mental model

A platform thread wraps an OS thread and holds it for its whole life. That makes
thread-per-request servers easy to write but limits concurrency to the number of OS
threads (JEP 444). A virtual thread runs Java code on an underlying OS thread but does
**not** capture that thread for its entire lifetime: when the virtual thread blocks, the
JDK can mount another virtual thread on the same carrier. This is M:N scheduling — M
virtual threads on N platform threads ([JEP 444](https://openjdk.org/jeps/444)).

The mental model is **concurrency for blocking code, not faster code**. JEP 444 puts it
plainly: "Virtual threads are not faster threads — they do not run code any faster than
platform threads. They exist to provide scale (higher throughput), not speed (lower
latency)." They help when many concurrent tasks are mostly waiting on I/O or locks, not
when tasks burn CPU (JEP 444; Core Java Vol I 14e, §10.3, p. 780).

## 2. How it works (deep dive)

### 2.1 Carrier threads and the scheduler

The JDK scheduler assigns virtual threads to platform threads (carrier threads) using a
work-stealing `ForkJoinPool` in FIFO mode. By default the scheduler's parallelism equals
the number of available processors; tune it with
`jdk.virtualThreadScheduler.parallelism` ([JEP 444](https://openjdk.org/jeps/444);
Core Java Vol I 14e, §10.3, p. 780). This scheduler pool is distinct from the common
pool used by parallel streams.

When a virtual thread parks (sleep, lock support, blocking queues, and other JDK
blocking APIs that use `LockSupport`), it releases its carrier and unparking schedules it
again (JEP 444). The `Thread` API stays the same, with these differences:

- `Thread` constructors still create platform threads; virtual threads come from
  `Thread.ofVirtual()`, `Thread.startVirtualThread(...)`, or executors (JEP 444).
- Virtual threads are always **daemon** threads; `setDaemon` cannot change that (JEP 444).
- They have a fixed priority of `Thread.NORM_PRIORITY`; `setPriority` has no effect
  (JEP 444; Core Java Vol I 14e, p. 788).
- `Thread.isVirtual()` tells the two kinds apart; `Thread.getAllStackTraces()` returns
  only platform threads (JEP 444).

### 2.2 Creating and running virtual threads

Java 25 offers final, production-ready APIs ([JEP 444](https://openjdk.org/jeps/444);
Core Java Vol I 14e, §10.3, p. 780):

```java
// One virtual thread, started immediately:
Thread worker = Thread.ofVirtual().name("worker-0").start(task);

// Or a builder/factory:
ThreadFactory factory = Thread.ofVirtual().name("worker-", 0).factory();

// One new virtual thread per task, closed when the try block exits:
try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
    Future<String> result = executor.submit(() -> fetch("https://example.test"));
    // executor.close() waits for submitted tasks
}
```

`Executors.newVirtualThreadPerTaskExecutor()` does not pool threads: it starts a new
virtual thread for every task, with an unbounded number of threads (Core Java Vol I 14e,
p. 794; Java SE 25 `Executors`). `ExecutorService` is `AutoCloseable`; `close()` initiates
orderly shutdown, rejects new tasks, and waits for submitted tasks to finish (Java SE 25
`ExecutorService`; JEP 444 example comment). Because virtual threads are daemon threads,
code that starts them without waiting may exit before they finish — always join,
`Future.get()`, or close the executor.

### 2.3 Limiting concurrency: semaphores, not pools

Do not pool virtual threads to cap concurrency. JEP 444 is explicit: use constructs
designed for limiting concurrency, "such as semaphores". A semaphore lets you keep one
virtual thread per request while limiting access to a scarce resource such as a database
connection pool. Core Java's advice matches: move the blocking to the point of pressure
rather than using a small platform-thread pool (Core Java Vol I 14e, §10.3/§10.4,
pp. 794–796; [JEP 444](https://openjdk.org/jeps/444)).

### 2.4 Pinning: what changed in Java 24 and what remains in Java 25

When a virtual thread is **pinned**, it blocks while still holding its carrier, so the
scheduler cannot use that carrier for another virtual thread. In the original Java 21
design (JEP 444), a virtual thread was pinned inside a `synchronized` block or method,
or while executing a native method or foreign function.

[JEP 491](https://openjdk.org/jeps/491) (delivered in Java 24) changes the JVM so that
virtual threads that block while acquiring a monitor, inside a `synchronized` method or
statement, or in `Object.wait()` **unmount and release their carrier**. Mounting and
unmounting do the bookkeeping, so blocking in `synchronized` no longer pins a virtual
thread. The system property `jdk.tracePinnedThreads` was removed; setting it has no
effect (JEP 491).

Pinning can still occur when a virtual thread calls native code (through a native method
or the Foreign Function & Memory API) and that native code calls back into Java code
that blocks or blocks on a monitor, and in a few other rare cases such as class
loading/initialization (JEP 491). The JFR event `jdk.VirtualThreadPinned` is retained for
these situations and enhanced to report the reason and the carrier thread (JEP 491). The
event is enabled by default with a 20ms threshold (JEP 444). For new code, you can choose
`synchronized` or `java.util.concurrent.locks` based on which solves the problem better
(JEP 491); `ReentrantLock` remains useful for timed, interruptible, or
multiple-condition locking.

### 2.5 Thread-local variables and scoped values

Virtual threads support `ThreadLocal` and `InheritableThreadLocal`, but JEP 444 warns
that virtual threads can be very numerous: use thread locals only after careful
consideration, and do not use them to pool costly resources across tasks sharing a
thread. Every thread-local value is mutable, can live until the thread exits, and can be
inherited with copies into child threads (JEP 444; [JEP 506](https://openjdk.org/jeps/506)).

Scoped values (JEP 506, **final in Java 25**) are immutable, read-only values with a
bounded lifetime tied to `where(...).run(...)` or `where(...).call(...)`. The caller
binds a value; callees read it with `get()`; after `run`/`call` finishes the binding is
destroyed ([JEP 506](https://openjdk.org/jeps/506)). `call` returns a value and throws,
`orElse(T)` supplies a fallback and no longer accepts `null` (changed in Java 25; a
binding itself may still be `null` with `where`), and `isBound()` tests whether a binding
exists. `get()` throws `NoSuchElementException` when unbound (Java SE 25 `ScopedValue`).
A nested `where` rebinds the value for its dynamic scope and restores the outer value
afterwards (JEP 506; Core Java Vol I 14e, §10.4.5, pp. 807–808).

### 2.6 Structured concurrency and inheritance (preview in Java 25)

[JEP 505](https://openjdk.org/jeps/505) is the **fifth preview** of structured
concurrency in Java 25; it is not final. It is opened with static factory methods:
`StructuredTaskScope.open()` (wait for all subtasks to succeed or any to fail) or
`open(Joiner)` / `open(Joiner, configuration)` for other joining policies. `fork(...)`
returns a `Subtask`, `join()` waits, and `close()` cancels unfinished subtasks and
waits for them. Using it requires `--enable-preview` on both compile and run (JEP 505).

The documented supported cross-thread inheritance in Java 25 is through this preview
API: child threads created with `StructuredTaskScope` inherit the parent's bindings (JEP
505; JEP 506). A virtual thread started directly with `Thread.ofVirtual().start(...)`
inside a binding does **not** inherit it, as the verified example shows; legacy pools
such as `ForkJoinPool` also do not support scoped-value inheritance (JEP 506). Because
`StructuredTaskScope` guarantees child threads finish before the scope closes,
inheritance cannot outlive the binding.

### 2.7 Observability

Traditional thread dumps (`jstack`) are flat lists suited to hundreds of platform
threads, so JEP 444 adds a new thread dump for virtual threads:
`jcmd <pid> Thread.dump_to_file -format=json <file>`. JFR provides
`jdk.VirtualThreadStart` and `jdk.VirtualThreadEnd` (disabled by default),
`jdk.VirtualThreadPinned` (enabled, 20ms threshold), and
`jdk.VirtualThreadSubmitFailed` (JEP 444). Virtual threads are also observable via
`Thread.isVirtual()` and their names; always name request threads or carry a request id
in a scoped value for logs ([JEP 444](https://openjdk.org/jeps/444);
[JEP 506](https://openjdk.org/jeps/506)).

## 3. Modern usage (Java 25 LTS)

The verified example in `code/java-virtual-threads/` uses only final Java 25 APIs:

- `VirtualThreadService.runAll(...)` starts one virtual thread per task through
  `Executors.newVirtualThreadPerTaskExecutor()` and collects results in submission order.
- `VirtualThreadService.runLimited(...)` gates tasks with a `Semaphore` instead of a
  thread pool.
- `VirtualThreadService.startVirtual(...)` starts a named virtual thread.
- `RequestContext` and `RequestContext.currentRequestId()` use a `ScopedValue<String>`
  with `ScopedValue.where(...).call(...)`, `isBound()`, `orElse(...)`, and `get()`.

```java
public static <T> List<T> runLimited(List<? extends Callable<T>> tasks, int maxConcurrent)
        throws Exception {
    Semaphore permits = new Semaphore(maxConcurrent);
    List<Callable<T>> gated = new ArrayList<>();
    for (Callable<T> task : tasks) {
        gated.add(() -> {
            permits.acquire();
            try {
                return task.call();
            } finally {
                permits.release();
            }
        });
    }
    return runAll(gated);   // one virtual thread per gated task
}

public static <T> T withRequestId(String requestId, Callable<T> task) throws Exception {
    return ScopedValue.where(RequestContext.REQUEST_ID, requestId).call(task::call);
}
```

`StructuredTaskScope` is not used in the compiled example because it is preview in
Java 25; production builds must not require `--enable-preview`.

## 4. What changed, deprecated, or removed

| Feature | Status in Java 25 | Since | Notes |
|---|---|---|---|
| Virtual threads (JEP 444) | Final | Java 21 | `Thread.ofVirtual()`, `startVirtualThread`, `newVirtualThreadPerTaskExecutor()` |
| `synchronized` pinning removed (JEP 491) | Final | Java 24 | Blocking on monitors / `Object.wait()` unmounts virtual threads |
| `jdk.tracePinnedThreads` | Removed | Java 24 | Setting it has no effect; use JFR `jdk.VirtualThreadPinned` for remaining native pinning |
| Scoped values (JEP 506) | Final | Java 25 | `orElse` no longer accepts `null` |
| Structured concurrency (JEP 505) | Preview (5th) | Java 25 | Opened via `StructuredTaskScope.open(...)`; requires `--enable-preview` |

Sources: [JEP 444](https://openjdk.org/jeps/444), [JEP 491](https://openjdk.org/jeps/491),
[JEP 505](https://openjdk.org/jeps/505), [JEP 506](https://openjdk.org/jeps/506).

## 5. Alternatives and trade-offs

- **Platform-thread pool / classic thread-per-request** — Simple and still correct; pool
  size caps concurrency at OS threads and queues requests. Fine for low concurrency or
  CPU-bound work (JEP 444; Core Java Vol I 14e, p. 794).
- **Virtual threads** — Keep straightforward blocking code and scale to many waiting
  tasks. Not for CPU-bound work; must avoid unbounded concurrency on scarce resources
  (use semaphores) and be careful with `ThreadLocal` (JEP 444).
- **Reactive / non-blocking (callbacks, reactive streams)** — Scales without blocking
  threads, but changes programming style and debugging; JEP 444 presents virtual threads
  as a way to get high throughput while keeping synchronous-style code
  ([JEP 444](https://openjdk.org/jeps/444); Core Java Vol I 14e, p. 779).

## 6. Decision guide

1. Is the work mostly waiting on I/O or locks? If no (CPU-bound), use a bounded
   platform-thread pool sized to cores (JEP 444; Core Java Vol I 14e, p. 780).
2. Need thread-per-request concurrency beyond OS thread limits? Use virtual threads via
   `Executors.newVirtualThreadPerTaskExecutor()` (JEP 444).
3. Is there a scarce downstream resource (DB connections, API quota)? Add a `Semaphore`
   around it — do not pool virtual threads (JEP 444).
4. Passing request context through nested calls? Prefer `ScopedValue` over
   `ThreadLocal`; it is immutable, bounded, and cheap to inherit under structured
   concurrency (JEP 506).
5. Need coordinated concurrent subtasks with cancellation on failure? `StructuredTaskScope`
   is the intended API, but it is **preview** in Java 25 — use it only where preview
   features are acceptable, otherwise use `ExecutorService` plus explicit cancellation
   (JEP 505).
6. Blocking inside `synchronized`? Fine on Java 24+; watch for native callbacks that
   still pin, and check JFR `jdk.VirtualThreadPinned` (JEP 491).

## 7. Production checklist

- [ ] Virtual threads are used for blocking I/O, not heavy CPU work.
- [ ] Every started virtual thread is awaited (`join`, `Future.get`, executor close) or
      owns a defined lifecycle; remember virtual threads are daemon threads.
- [ ] Downstream resources are limited with semaphores or service-specific permits, not
      by pooling virtual threads.
- [ ] Request context uses `ScopedValue` where practical, with no reliance on inheritance
      into threads started outside `StructuredTaskScope`.
- [ ] Logs carry a request id from a scoped value; threads are named for diagnostics.
- [ ] JFR/thread-dump tooling is known: `jcmd Thread.dump_to_file -format=json`, JFR
      `jdk.VirtualThreadPinned`.
- [ ] No preview APIs (`StructuredTaskScope` in Java 25) in production builds unless the
      deployment explicitly enables preview and accepts the compatibility risk.
- [ ] Sensitive request data is not put in `ThreadLocal` on virtual threads or leaked to
      child threads via `InheritableThreadLocal`.

## 8. Pitfalls

- **Expecting speed.** Virtual threads increase throughput for blocking workloads; they
  do not make CPU work faster (JEP 444).
- **Pooling virtual threads.** `newFixedThreadPool(n)` over virtual threads defeats the
  model; use a semaphore to cap concurrency (JEP 444).
- **Fire-and-forget tasks.** Virtual threads are daemon; an unjoined task may die when
  the executor/JVM exits (JEP 444).
- **ThreadLocal leaks and footprint.** Values live until the thread exits or `remove()`
  is called; millions of virtual threads make careless `ThreadLocal` use expensive (JEP
  444; JEP 506).
- **Assuming scoped values follow every child thread.** The supported inheritance path in
  Java 25 is `StructuredTaskScope`; a directly started virtual thread sees the value as
  unbound (JEP 506; verified example).
- **Holding limited resources while queued.** A semaphore permit must be acquired after
  the task starts and released in `finally`, otherwise tasks queue while holding
  resources.
- **Assuming `synchronized` always pins.** It no longer pins on Java 24+; native/FFM
  callbacks and a few rare cases can still pin (JEP 491).
- **Unbounded fan-out.** Virtual threads remove the thread cost of high concurrency but
  not database, network, or memory limits; apply backpressure (JEP 444).
- **Preview leaking into production.** `StructuredTaskScope.open(...)` (JEP 505) requires
  `--enable-preview`; artifacts compiled with it must run with `--enable-preview` on the
  same Java release (JEP 505).

## 9. Verified example

Path: `code/java-virtual-threads/` (Gradle 9.9.4 wrapper, Java toolchain 25, JUnit
6.1.3).

- `src/main/java/bible/java25/vthreads/RequestContext.java` — `ScopedValue<String>`
  definition and safe accessor.
- `src/main/java/bible/java25/vthreads/VirtualThreadService.java` — virtual-thread
  fan-out, semaphore-limited concurrency, scoped-value binding, named virtual thread.
- `src/test/java/bible/java25/vthreads/VirtualThreadServiceTest.java` — 6 tests:
  1. `runsManyBlockingTasksOnVirtualThreads`
  2. `startedVirtualThreadIsNamedVirtualAndDaemon`
  3. `scopedValueIsBoundOnlyInsideTheCall`
  4. `nestedScopedValueBindingRestoresOuterValue`
  5. `plainVirtualThreadDoesNotInheritScopedValue`
  6. `semaphoreLimitsConcurrencyWithoutPoolingVirtualThreads`

Build (run on 2026-12-17 with Temurin 25.0.5.1 and Gradle 9.9.4):

```bash
cd code/java-virtual-threads
./gradlew test      # BUILD SUCCESSFUL — 6 tests pass
```

Observation: the test for direct virtual-thread creation inside a binding confirms
`isBound()` is `false` in the child thread; inheritance for production code in Java 25
must not be assumed outside preview `StructuredTaskScope`.

## 10. Self-check

1. How does a virtual thread differ from a platform thread in its use of an OS thread?
2. What does `Thread.isVirtual()` return, and can virtual threads be non-daemon?
3. Why should you not pool virtual threads to limit concurrency, and what should you use?
4. What did JEP 491 change about `synchronized`, and what pinning case remains?
5. Which Java 25 APIs for scoped values are final? How do `get()` and `orElse()` differ
   when a value is unbound?
6. What is the status of `StructuredTaskScope` in Java 25, and what must you pass to use
   it?
7. Which child threads inherit scoped-value bindings in Java 25?
8. How do you dump and diagnose virtual threads in production?
9. When are virtual threads a bad fit?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [JEP 444 Virtual Threads](https://openjdk.org/jeps/444) | official | Summary, Description, Thread-local variables, Observing virtual threads | 2026-12-17 |
| 2 | [JEP 491 Synchronize Virtual Threads without Pinning](https://openjdk.org/jeps/491) | official | Summary, Description | 2026-12-17 |
| 3 | [JEP 505 Structured Concurrency (Fifth Preview)](https://openjdk.org/jeps/505) | official | Summary, Description (preview) | 2026-12-17 |
| 4 | [JEP 506 Scoped Values](https://openjdk.org/jeps/506) | official | Summary, Description, Inheriting scoped values | 2026-12-17 |
| 5 | [Java SE 25 API](https://docs.oracle.com/en/java/javase/25/docs/api/) | official | `Thread`, `Executors`, `ScopedValue` | 2026-12-17 |
| 6 | Core Java, Volume I, 14th Edition (Horstmann, published 2025, (c)2026) | book | §10.3, §10.4.5 (pp. 779–780, 788, 794, 807–808) | 2026-12-17 |
| 7 | Modern Concurrency in Java (Rahman, 2025) | book | Ch. 2 p. 31, Ch. 4 p. 125, Ch. 5 p. 217 | 2026-12-17 |
| 8 | Research packet `sources/excerpts/03-virtual-threads.md` | internal | full excerpts | 2026-12-17 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-17: research packet, Gradle example, and draft authored; example built and
  6 tests pass.
- 2026-12-17: independent fact-check recorded in
  `meta/verifications/03-virtual-threads.md`; chapter marked verified.
