---
id: 01.structured-concurrency-scoped-values
title: Structured Concurrency and Scoped Values
part: 01-java-25-lts
chapter: 4
level: senior
status: verified
verified_at: "2026-12-19"
versions:
  java: "25"
sources:
  - id: openjdk-jep505
    type: official
    locator: "Summary, History, Using StructuredTaskScope, Joining Policies, Custom Joiners, Exception handling, Configuration, Preview features"
    url: "https://openjdk.org/jeps/505"
  - id: openjdk-jep506
    type: official
    locator: "Summary, History, Goals, Description"
    url: "https://openjdk.org/jeps/506"
  - id: java25-api
    type: official
    locator: "StructuredTaskScope, Joiner, Subtask, Configuration, FailedException, TimeoutException, ExecutorService, ScopedValue, ScopedValue.Carrier"
    url: "https://docs.oracle.com/en/java/javase/25/docs/api/"
  - id: openjdk-jep444
    type: official
    locator: "Summary, Description (thread-local variables and resource limiting)"
    url: "https://openjdk.org/jeps/444"
  - id: modern-concurrency-java
    type: book
    locator: "Ch. 4 (pp. 125-215), Ch. 5 (pp. 217-247)"
  - id: core-java-vol1-14e
    type: book
    locator: "§10.4.5 (pp. 807-809)"
prerequisites:
  - 01.virtual-threads
  - 01.language-features
related:
  - 01.java-25-overview
tags:
  - concurrency
  - structured-concurrency
  - scoped-values
  - java25
---

# Structured Concurrency and Scoped Values

> **TL;DR** — Structured concurrency groups related tasks into a lexical scope owned by
> one thread: fork subtasks, join under a `Joiner` policy, and close so unfinished tasks
> are cancelled and awaited ([JEP 505](https://openjdk.org/jeps/505)). In Java 25 it is
> the **fifth preview**, with static `open(...)` factories, `Subtask`, `Joiner`,
> `Configuration`, and nested unchecked failure/timeout exceptions; compiling and running
> requires `--enable-preview`. Scoped values are **final** in Java 25
> ([JEP 506](https://openjdk.org/jeps/506)): immutable, bounded-lifetime context read by
> callees and inherited only by threads forked in a `StructuredTaskScope`, not by plain
> threads or executors. Use scopes for fail-fast fan-out, racing, timeouts, and
> cancellation; use scoped values for read-only request context.

## 1. Why it matters / mental model

With an `ExecutorService` or `CompletableFuture`, submitting work is easy but owning
its lifetime is not: if the parent fails, times out, or returns early, children keep
running unless every `Future` is tracked, cancelled, and awaited. JEP 505 puts the goal
plainly: structured concurrency "treats groups of related tasks running in different
threads as single units of work, thereby streamlining error handling and cancellation,
improving reliability, and enhancing observability" ([JEP 505](https://openjdk.org/jeps/505)).

- **A scope is the concurrency analogue of a `try` block.** The owner forks subtasks,
  calls `join()` under a completion policy, and `close()` cancels unfinished subtasks and
  waits for them to terminate before the owner continues (JEP 505; Java SE 25
  `StructuredTaskScope`).
- **A scoped value is a read-only parameter over a bounded dynamic extent.** A caller
  binds an immutable value with `where(key, value).run/call(...)`, callees read it with
  `key.get()`, and the binding is destroyed when the call completes; there is no `set`
  or per-thread map to clean up (JEP 506; Java SE 25 `ScopedValue`).

A scope captures the owner's bindings at construction for its forked subtasks, and
`close()` ensures those threads terminate so context cannot leak beyond the scope (Java
SE 25 `StructuredTaskScope`, `ScopedValue`). The hard part is choosing the policy and
lifetime, and deciding whether a preview API is acceptable in production.

**Version gate.** The APIs have different status in Java 25:

| API | JEP | Java 25 status | Preview flag? |
|---|---|---|---|
| `StructuredTaskScope`, `Joiner`, `Subtask`, `Configuration`, nested exceptions | 505 (fifth preview) | Preview | Yes, compile and runtime |
| `ScopedValue`, `ScopedValue.Carrier` | 506 (final) | Final | No |

JEP 505 requires `--enable-preview` on both compile and runtime; preview class files are
tied to that Java release (JEP 505; Java SE 25 `StructuredTaskScope`). Scoped values
need no flag on Java 25 (JEP 506; Core Java Vol I 14e, §10.4.5, p. 807).

## 2. How it works (deep dive)

### 2.1 Scope lifecycle and ownership

`StructuredTaskScope<T, R>` is a sealed `AutoCloseable` interface: `T` is the subtask
result type and `R` the result of `join()` (JEP 505; Java SE 25 `StructuredTaskScope`).
Java 25 opens scopes through static factories, not public constructors:

```java
try (var scope = StructuredTaskScope.<String>open()) {
    List<Subtask<String>> subtasks = new ArrayList<>();
    for (Callable<String> task : tasks) {
        subtasks.add(scope.fork(task));
    }
    scope.join();
    return subtasks.stream().map(Subtask::get).toList();
}
```

`fork` returns a `Subtask` handle, not a `Future` (changed in the JDK 21 preview; JEP 505
History). Only the owner thread may fork, join, or close the scope; other threads get
`WrongThreadException`, and joining twice or using a closed scope throws
`IllegalStateException` (Java SE 25 `StructuredTaskScope`). By default `fork` starts an
unnamed virtual thread per subtask unless a `ThreadFactory` is configured; `close()`
cancels unfinished subtasks and waits for them to terminate (JEP 505; Java SE 25
`StructuredTaskScope`).

### 2.2 Subtasks and joining policies

A `Subtask<T>` extends `Supplier<T>` with `state()` (`UNAVAILABLE`, `SUCCESS`, `FAILED`),
`get()` for a successful result, and `exception()` for a failure; the getters throw
`IllegalStateException` in the wrong state (Java SE 25 `Subtask`). The owner reads results
after `join()`; a custom joiner's `onComplete` should test `state()` before reading them
(Java SE 25 `Subtask`).

`Joiner<T, R>` drives `join()`: `onFork(Subtask)` and `onComplete(Subtask)` return `true`
to cancel the scope, and `result()` returns the result or throws an exception that becomes
the cause of a `FailedException` (JEP 505; Java SE 25 `Joiner`). Built-in factories cover
most policies:

| Joiner factory | Completion policy | `join()` result | On subtask failure |
|---|---|---|---|
| `open()` (default) | All subtasks must succeed | `null` (`Void`) | Cancels scope; `FailedException` |
| `allSuccessfulOrThrow()` | All subtasks must succeed | `Stream<Subtask<T>>` | Cancels scope; `FailedException` |
| `anySuccessfulResultOrThrow()` | First success wins and cancels the rest | `T` | `FailedException` if all fail |
| `awaitAllSuccessfulOrThrow()` | Wait for all, all must succeed | `null` (`Void`) | Cancels scope; `FailedException` |
| `awaitAll()` | Wait for all regardless of outcome | `null` (`Void`) | Does not cancel or throw |
| `allUntil(Predicate<Subtask<? extends T>>)` | Wait for all or until predicate cancels | `Stream<Subtask<T>>` | Policy is yours |

`awaitAll()` "does not cancel the scope or cause join to throw" and `allUntil(predicate)`
returns all subtasks in fork order, with cancelled ones possibly `UNAVAILABLE` (Java SE 25
`Joiner`). Create a fresh `Joiner` per scope and never share or reuse it (JEP 505; Java SE
25 `Joiner`).

### 2.3 Failures, timeouts, and cancellation

Two nested unchecked preview exceptions can come out of `join()` (Java SE 25
`StructuredTaskScope`; verified with `javap`): `FailedException` wraps the cause (a
failing subtask's exception or one thrown by a custom joiner's `result()`), and
`TimeoutException` is thrown when `withTimeout(...)` expires before or while waiting,
cancelling the scope; it is **not** `java.util.concurrent.TimeoutException` (JEP 505;
Java SE 25 `Joiner`, `Configuration`).

`join()` declares `InterruptedException`; restore the interrupt flag when catching it
(Modern Concurrency in Java, Ch. 4, pp. 166–167). Cancellation is cooperative: code that
ignores interruption keeps running and the owner waits. Use interruptible operations,
check interruption in CPU loops, release resources in try-with-resources, and as chapter
guidance do not hold a lock across `join()` if subtasks need it (JEP 505; Modern
Concurrency in Java, pp. 166–167).

### 2.4 Configuration

`open(Joiner, Function<Configuration, Configuration>)` configures a scope before use
(JEP 505; Java SE 25 `Configuration`): `withName(String)` for monitoring,
`withTimeout(Duration)` to bound waiting, and `withThreadFactory(ThreadFactory)` for
subtask threads. Without a factory, subtasks use unnamed virtual threads (Java SE 25
`StructuredTaskScope`); a named factory such as
`Thread.ofVirtual().name("fanout-", 0).factory()` makes logs and dumps readable (verified
example).

### 2.5 Custom joiners

Implement `Joiner<T, R>` when built-in policies do not fit. `onComplete` may run
concurrently on several subtask threads, so joiners must be thread-safe; create a new
joiner per scope and never share or reuse it (JEP 505; Java SE 25 `Joiner`). The API note
recommends general-purpose joiners and business logic at the call site (Java SE 25
`Joiner`). This policy from the verified example keeps successes and ignores failures:

```java
private static final class CollectingJoiner<T> implements Joiner<T, List<T>> {
    private final Queue<T> results = new ConcurrentLinkedQueue<>();

    @Override
    public boolean onComplete(Subtask<? extends T> subtask) {
        if (subtask.state() == Subtask.State.SUCCESS) {
            results.add(subtask.get());
        }
        return false;
    }

    @Override
    public List<T> result() {
        return List.copyOf(results);
    }
}
```

Because `onComplete` returns `false` even for failed subtasks, `join()` waits for all
tasks and returns successes instead of throwing. Record `subtask.exception()` when
`state() == FAILED` to keep failures as data too.

### 2.6 Scoped values

Scoped values were finalized in Java 25 by JEP 506 after incubation (JEP 429) and
previews (JEP 446, 464, 481, 487):

```java
private static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

public static <T, X extends Throwable> T withRequestId(
        String requestId, ScopedValue.CallableOp<T, X> op) throws X {
    return ScopedValue.where(REQUEST_ID, requestId).call(op);
}
```

- **Key as capability.** A `ScopedValue` is typically `private static final`;
  whoever can name the key can bind or read it (JEP 506; Java SE 25 `ScopedValue`).
- **Binding and rebinding.** `where` returns a `ScopedValue.Carrier`; `run` and `call`
  execute under its bindings, and chained `where` binds several values. Bindings end with
  the call, nested rebinding restores the previous value, and there is no `set` (JEP 506;
  Java SE 25 `ScopedValue.Carrier`; Core Java Vol I 14e, §10.4.5, pp. 807–808).
- **Reading.** `get()` returns the value or throws `NoSuchElementException`; `isBound()`
  tests binding; `orElse` and `orElseThrow` supply fallbacks (Java SE 25 `ScopedValue`).
  Java 25's only final change is that `orElse(null)` throws `NullPointerException` (JEP
  506; verified test). Because `where(key, null)` is a valid binding (`isBound()` true,
  `get()` null), use `isBound()`/`orElseThrow`, not `null`, as the unbound sentinel.
- **Inheritance is structured.** A scope captures bindings at creation; only threads
  forked in it inherit them, not plain threads, pools, executors, or `CompletableFuture`
  callbacks (Java SE 25 `ScopedValue`; Core Java Vol I 14e, p. 808). Shared values must be
  immutable or synchronized. Versus `ThreadLocal`, there is no `set`/`remove()` and
  lifetime is bounded, which matters with many virtual threads (JEP 506; JEP 444).

Bind context before opening and forking; `fetchAllWithRequestContext` does so, forked
subtasks read the request id, and the binding is gone after the call (verified example;
Java SE 25 `ScopedValue`).

## 3. Modern usage (Java 25 LTS)

The verified module [`code/java-structured-concurrency/`](../../code/java-structured-concurrency/)
shows these patterns.

- **Fan-out and racing.** `fetchAll` uses `allSuccessfulOrThrow` and returns
  `scope.join().map(Subtask::get).toList()`; failure interrupts siblings and throws
  `FailedException` with the cause. `fetchAllWithDefaultJoin` uses zero-argument `open()`
  and keeps the `Subtask` handles (see §2.1). `firstSuccess` uses
  `anySuccessfulResultOrThrow`: first success cancels losers; if all fail, `join()` throws
  `FailedException` (JEP 505). Use bounded concurrency and a timeout when racing expensive
  calls (chapter guidance).
- **Partial results and configuration.** `collectSuccesses` uses `CollectingJoiner`;
  `allSuccessfulWithTimeout` configures name `"fanout"`, a named virtual-thread factory,
  and a timeout. Expiry cancels the scope and throws
  `StructuredTaskScope.TimeoutException`; the subtask observes interruption (Java SE 25
  `Configuration`). Name scopes and threads for logs and dumps.
- **Scoped request context.** `RequestContext` uses only final JEP 506 APIs: private keys,
  chained `where`, a `call` helper, and `isBound()`-guarded accessors. Bind at the request
  boundary and read in lower layers; keep values immutable (JEP 506; Core Java Vol I 14e,
  pp. 807–808). `fetchAllWithRequestContext` binds before opening the scope, so forked
  subtasks inherit it; a plain `Thread.ofVirtual().start` child does not (verified test;
  Java SE 25 `ScopedValue`).
- **Preview configuration.** JEP 505 needs `--enable-preview` at compile and runtime. In
  Gradle 9.9.4 with a Java 25 toolchain:

```kotlin
tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.compilerArgs.add("--enable-preview")
}
tasks.test {
    useJUnitPlatform()
    jvmArgs("--enable-preview")
}
```

  Preview classes carry class-file minor version 65535 and require `--enable-preview` at
  runtime; `RequestContext` and its test use only final APIs and compile with plain
  `javac --release 25` to minor version 0 (verified example; JEP 505). Keep preview code
  behind an internal boundary.
- **Boundary handling.** Catch `FailedException` and `TimeoutException` at the service
  boundary, preserve the cause, and separate timeout/cancellation from business failure
  (JEP 505; Modern Concurrency in Java, Ch. 4, pp. 166–167). Catch inside a subtask only
  to return a meaningful default (JEP 505).

## 4. What changed, deprecated, or removed

**Structured concurrency (JEP 505, fifth preview in Java 25).** Java 25 replaces public
constructors with static `open()`, `open(Joiner)`, and
`open(Joiner, Function<Configuration, Configuration>)` factories (JEP 505 History).
`fork` returns `Subtask` (changed in the JDK 21 preview via JEP 453), not `Future`.
`StructuredTaskScope.ShutdownOnFailure` and `StructuredTaskScope.ShutdownOnSuccess` are
absent in Java 25 (verified with `javap`); policies come from `Joiner` factories
`allSuccessfulOrThrow`, `anySuccessfulResultOrThrow`, `awaitAllSuccessfulOrThrow`,
`awaitAll`, and `allUntil` (JEP 505; Java SE 25 `Joiner`). The API remains preview and
requires `--enable-preview` on compile and runtime (JEP 505).

**Scoped values (JEP 506, final in Java 25).** The API moved from incubation (JEP 429,
JDK 20) through previews (JEP 446, 464, 481, 487) to final in JDK 25; the only final
change is that `ScopedValue.orElse` no longer accepts `null` (JEP 506 History). Scoped
values need no preview flag, but cross-thread inheritance still relies on the preview
`StructuredTaskScope.fork` API (Java SE 25 `ScopedValue`; JEP 505).

**Books can lag.** Core Java Vol I 14e correctly calls scoped values Java 25 final and
inherited via `StructuredTaskScope` (Core Java Vol I 14e, §10.4.5, pp. 807–808). Modern
Concurrency in Java (2025) has stale details: its `Joiner` sketch shows an `exception()`
method, it says `awaitAll()` returns `Stream<Subtask>`, p. 226 still shows preview-flag
instructions for scoped values, and pp. 244–245 contradict each other on final status
(Modern Concurrency in Java, Ch. 4, pp. 139–140; Ch. 5, pp. 226, 244–245). Follow JEP
505/506 and Java SE 25: `Joiner` has no `exception()`, `awaitAll()` yields `Void` and
does not throw, and `ScopedValue` is final.

**Unchanged.** `ThreadLocal` and `InheritableThreadLocal` remain available; plain threads
and thread pools still do not inherit scoped values (JEP 506; Java SE 25 `ScopedValue`).
This chapter is pinned to Java 25 (registry row `java`, verified 2026-12-18); JEP 505
preview APIs may change in later releases.

## 5. Alternatives and trade-offs

| Need | Option | Strengths | Costs and limits |
|---|---|---|---|
| Independent blocking calls, stable API | `ExecutorService` + `Future` | Final; simple; try-with-resources waits for submitted tasks (Java SE 25 `ExecutorService`) | Manual cancellation and aggregation; first failure does not cancel siblings; `ExecutionException` wrapping |
| Non-blocking composition | `CompletableFuture`, reactive libraries | Non-blocking chaining, fan-in/fan-out operators | Callback/operator complexity; manual cancellation; context does not follow callbacks |
| Fail-fast, racing, timeout, cancellation | `StructuredTaskScope` (JEP 505 preview) | Readable blocking code; policies in a `Joiner`; sibling cancellation; scoped-value inheritance | Preview and `--enable-preview`; tied to Java 25; subtasks must cooperate with interruption |
| Read-only request context across layers | `ScopedValue` (JEP 506 final) | Immutable, bounded lifetime, no `remove`, inherited by scope subtasks | No `set`; plain threads and pools do not inherit; needs immutable values; child inheritance uses preview `StructuredTaskScope` |
| Mutable per-thread state or legacy fit | `ThreadLocal` / `InheritableThreadLocal` | Familiar, mutable, final API, pervasive | `remove()` bookkeeping, unbounded lifetime, costly inheritance with many threads (JEP 506; JEP 444) |
| A few values between nearby methods | Explicit parameters | Transparent and testable | Verbose across deep layers |

Use scopes when work is a group whose parts live or die together; executors for
fire-and-forget or work outliving the caller; `CompletableFuture`/reactive stacks when the
chain must stay non-blocking. Use scoped values for a few immutable per-request
capabilities (request id, tenant, caller identity, deadline), not mutable business state
or a bridge across arbitrary thread pools. If preview features are banned, final
`ScopedValue` still works, but structured cancellation and inheritance into child tasks
must wait for JEP 505 (JEP 505; JEP 506).

## 6. Decision guide

| Situation | Choose | Reason |
|---|---|---|
| Several required blocking calls | `StructuredTaskScope` with `allSuccessfulOrThrow()` or default `open()` | Fail-fast cancellation and one `FailedException`; keep `Subtask` handles with `open()` (JEP 505) |
| One of several redundant providers within a deadline | `anySuccessfulResultOrThrow()` + `withTimeout(...)` | First success cancels losers; timeout bounds the owner (JEP 505) |
| Partial results or every outcome | Custom `Joiner`, `awaitAll()`, or `allUntil(predicate)` | Decide explicitly whether failures cancel or become data (Java SE 25 `Joiner`) |
| Fire-and-forget work beyond the caller | Managed `ExecutorService`, queue, or job system | A scope cancels or waits for unfinished subtasks on close (JEP 505) |
| Non-blocking composition or streaming | `CompletableFuture` or reactive stack | Avoid blocking owner threads; scopes target blocking virtual-thread style (JEP 505) |
| Read-only context across layers | `ScopedValue` at the request boundary | Bounded, immutable, no cleanup (JEP 506) |
| Same but plain pool, or preview banned | Explicit parameters or `ThreadLocal` with strict `remove()` | Inheritance needs preview `StructuredTaskScope.fork` (Java SE 25 `ScopedValue`) |
| Preview banned in production | Final APIs only: executor, `CompletableFuture`, explicit parameters/`ThreadLocal`, and `ScopedValue` without inherited context | JEP 505 is preview; JEP 506 is final |

Before writing a scope, ask: can every subtask be interrupted? Is there a timeout and a
concurrency bound? Who owns the failure policy—fail-fast or collect? Are scoped values
immutable and few? Does any work run where inheritance will not happen?

## 7. Production checklist

- [ ] Build and runtime pass `--enable-preview` (`--release 25 --enable-preview` for
      `javac`; `--enable-preview` for `java`, test, and CI JVMs) for JEP 505 classes, and
      preview code stays behind an internal boundary (JEP 505; Java SE 25
      `StructuredTaskScope`).
- [ ] Scopes use try-with-resources; no scope escapes; every fork is joined by the owner
      (JEP 505).
- [ ] Every scope has a timeout, and concurrency is bounded with a semaphore or upstream
      limit — virtual threads remove thread cost, not downstream capacity (JEP 505; JEP
      444).
- [ ] A fresh, thread-safe `Joiner` is created per scope; policy stays separate from
      business logic (Java SE 25 `Joiner`).
- [ ] Subtasks respond to interruption, restore interrupt status, release resources in
      `finally` or try-with-resources, and do not hold locks across `join()` when
      subtasks need them (Modern Concurrency in Java, Ch. 4, pp. 166–167; chapter
      guidance).
- [ ] `FailedException` and `TimeoutException` are handled once at the boundary with the
      cause preserved, and timeout/cancellation is distinguished from business failure;
      scope name and thread factory give logs and thread dumps meaningful names (JEP 505;
      Java SE 25 `Configuration`).
- [ ] Scoped-value keys are `private static final` capabilities and values are immutable;
      bind with `where(...).run/call` before opening a scope that should inherit them,
      and use `isBound()`/`orElseThrow` and non-null `orElse` defaults for unbound reads
      (JEP 506; Java SE 25 `ScopedValue`).
- [ ] Tests cover success, failure + sibling cancellation, timeout and interruption,
      first success, custom joiner, inheritance into forked subtasks, non-inheritance on
      plain virtual threads, and nested rebinding (verified example: 11 tests).

## 8. Pitfalls

- **Forgetting the preview flag.** Without `--enable-preview`, compilation fails and
  runtime refuses preview class files. Preview is accepted only for the current release;
  on JDK 25, `javac --release 24 --enable-preview` is rejected (JEP 505; verified local
  `javac` check).
- **Copying old preview APIs.** Constructors, `ShutdownOnFailure`, `ShutdownOnSuccess`, a
  `Joiner.exception()` method, and `awaitAll()` returning a stream are not Java 25 APIs
  (JEP 505; Java SE 25 `Joiner`).
- **Catching the wrong timeout type.** Timeout is
  `StructuredTaskScope.TimeoutException`, a nested unchecked preview exception, not
  `java.util.concurrent.TimeoutException` (Java SE 25 `Configuration`).
- **Treating `FailedException` as the failure.** Inspect `getCause()`; logging only
  `e.toString()` loses the domain error (JEP 505).
- **Reusing a joiner or writing a non-thread-safe one.** One new joiner per scope;
  `onComplete` may run concurrently on several threads (JEP 505; Java SE 25 `Joiner`).
- **Assuming `close()` returns quickly.** Code that swallows `InterruptedException` or
  blocks uninterruptibly can make `join()`/`close()` wait indefinitely (Modern Concurrency
  in Java, Ch. 4, pp. 166–167; verified example).
- **Forking without bounds.** Scopes simplify cancellation but do not limit concurrency
  or protect downstream systems; apply timeouts and concurrency limits (JEP 505; JEP 444).
- **Using a scope for fire-and-forget.** Unfinished subtasks are cancelled and awaited on
  close; background work belongs in an executor or job system (JEP 505).
- **Assuming `awaitAll()` returns results or throws.** It returns `null` and does not
  cancel or throw on failure; inspect the `Subtask` handles (Java SE 25 `Joiner`).
- **Assuming scoped-value inheritance is universal.** Only `StructuredTaskScope.fork`
  children inherit bindings; plain virtual threads, pools, and `CompletableFuture`
  callbacks do not (Java SE 25 `ScopedValue`; verified test). Bound objects must still be
  immutable or synchronized; the binding is not a deep freeze.
- **Passing `null` to `orElse` or using `null` as "unbound".** `orElse(null)` throws
  `NullPointerException` in Java 25, while `where(key, null)` is a valid bound `null`
  value; use `isBound()` or a non-null sentinel (JEP 506; verified test).

## 9. Verified example

Path: `code/java-structured-concurrency/` (Gradle 9.9.4 wrapper, Java toolchain 25, JUnit
6.1.3, preview flags in `build.gradle.kts`).

- `src/main/java/bible/java25/scoped/RequestContext.java` — only final JEP 506 APIs:
  private keys, chained `where`, a `call` helper, and guarded accessors. Compiles with
  plain `javac --release 25` without `--enable-preview` to class-file minor version 0.
- `src/main/java/bible/java25/structured/StructuredFanOut.java` — JEP 505 preview APIs:
  default `open()` with `Subtask` handles, `allSuccessfulOrThrow`, first-success racing,
  custom `CollectingJoiner`, named scope/thread factory/timeout configuration, and
  `RequestContext` inheritance into forked subtasks.
- `src/test/java/bible/java25/scoped/RequestContextTest.java` — 3 tests: chained binding
  and nested rebinding restore; unbound/null `ScopedValue` contract including
  `orElse(null)`; plain virtual thread does not inherit the binding.
- `src/test/java/bible/java25/structured/StructuredFanOutTest.java` — 8 tests: default
  joiner on virtual threads; sibling cancellation with `FailedException` cause; first
  success cancels the loser; all-failed; collecting joiner; named thread factory;
  timeout + interrupt; scoped-value inheritance into forked subtasks.

Build (run on 2026-12-18 with Temurin 25.0.5.1 and Gradle 9.9.4):

```bash
cd code/java-structured-concurrency
./gradlew build     # BUILD SUCCESSFUL — 11 tests pass (3 + 8)
```

Observation: `./gradlew build` passes `--release 25 --enable-preview` to compilation and
`--enable-preview` to the test JVM. Preview classes (`StructuredFanOut`, its nested
`CollectingJoiner`, and `StructuredFanOutTest`) carry class-file minor version 65535;
`RequestContext` and `RequestContextTest` compile to minor version 0. The tests use
latches and `@Timeout(15)` to assert cancellation and inheritance deterministically.

## 10. Self-check

1. Why does a scope need try-with-resources, and what does `close()` do with unfinished
   subtasks?
2. Which thread may fork, join, and close a scope, and what happens to scoped-value
   bindings captured by it?
3. Compare `open()`, `allSuccessfulOrThrow()`, `anySuccessfulResultOrThrow()`,
   `awaitAll()`, and `allUntil(predicate)` in result and failure behavior.
4. How do you read results with default `open()` versus `allSuccessfulOrThrow()`?
5. Name the exceptions `join()` throws for failure and timeout. Is either
   `java.util.concurrent.TimeoutException`?
6. What rules apply to custom joiners, and why must `onComplete` be thread-safe?
7. How do `where`, `run`, `call`, chained bindings, and nested rebinding behave?
8. What does `orElse(null)` do in Java 25, and how do `isBound()` and `get()` behave for
   a bound `null` value?
9. Which children inherit scoped-value bindings in Java 25, and which do not?
10. How do you enable JEP 505 in Gradle/`javac`/`java`, and why does JEP 506 not need
    the same flag?
11. When would you choose `ExecutorService`, `CompletableFuture`, or reactive code
    instead of a `StructuredTaskScope`?
12. Name three pitfalls that can make `join()`/`close()` hang or leak cancellation.

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [JEP 505 Structured Concurrency (Fifth Preview)](https://openjdk.org/jeps/505) | official | Summary, History, Using StructuredTaskScope, Joining Policies, Custom Joiners, Exception handling, Configuration, Preview features | 2026-12-18 |
| 2 | [JEP 506 Scoped Values](https://openjdk.org/jeps/506) | official | Summary, History, Goals, Description | 2026-12-18 |
| 3 | [Java SE 25 API](https://docs.oracle.com/en/java/javase/25/docs/api/) | official | `StructuredTaskScope`, `Joiner`, `Subtask`, `Configuration`, `FailedException`, `TimeoutException`, `ExecutorService`, `ScopedValue`, `ScopedValue.Carrier` | 2026-12-18 |
| 4 | [JEP 444 Virtual Threads](https://openjdk.org/jeps/444) | official | Summary, Description (thread-local variables and resource limiting) | 2026-12-18 |
| 5 | Modern Concurrency in Java (Rahman, 2025) | book | Ch. 4 (pp. 125–215), Ch. 5 (pp. 217–247); compare with §4 drift note | 2026-12-18 |
| 6 | Core Java, Volume I, 14th Edition (Horstmann, published 2025, (c)2026) | book | §10.4.5 (pp. 807–809) | 2026-12-18 |
| 7 | Research packet `sources/excerpts/04-structured-concurrency-scoped-values.md` | internal | full excerpts and verified observations | 2026-12-18 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-18: research packet, verified Java 25 code example (11 tests), and draft
  authored; build passes.
- 2026-12-19: independent verification passed after fixing four blocking review findings
  (private scoped-value keys, class-file version list, book locators, missing packet
  excerpts); status set to `verified`.
