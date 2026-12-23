---
id: 01.structured-concurrency-scoped-values
title: Structured Concurrency and Scoped Values
part: 01-java-27
chapter: 4
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
sources:
  - id: openjdk-jep533
    type: official
    locator: "Summary, History, Using StructuredTaskScope, Joining Policies, Custom Joiners, Exception handling, Configuration, Preview features"
    url: "https://openjdk.org/jeps/533"
  - id: openjdk-jep506
    type: official
    locator: "Summary, History, Goals, Description"
    url: "https://openjdk.org/jeps/506"
  - id: java27-api
    type: official
    locator: "StructuredTaskScope, Joiner, Subtask, Configuration, CancelledByTimeoutException, ExecutorService, ScopedValue, ScopedValue.Carrier"
    url: "https://docs.oracle.com/en/java/javase/27/docs/api/"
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
  - 01.java-27-overview
tags:
  - concurrency
  - structured-concurrency
  - scoped-values
  - java27
---

# Structured Concurrency and Scoped Values

> **TL;DR** — Structured concurrency groups related tasks into a lexical scope owned by
> one thread: fork subtasks, join under a `Joiner` policy, and close so unfinished tasks
> are cancelled and awaited ([JEP 533](https://openjdk.org/jeps/533)). In Java 27 it is
> the **seventh preview**, with static `open(...)` factories, `Subtask`, `Joiner`,
> `Configuration`, and nested unchecked failure/timeout exceptions; compiling and running
> requires `--enable-preview`. Scoped values are **final** in Java 27
> ([JEP 506](https://openjdk.org/jeps/506)): immutable, bounded-lifetime context read by
> callees and inherited only by threads forked in a `StructuredTaskScope`, not by plain
> threads or executors. Use scopes for fail-fast fan-out, racing, timeouts, and
> cancellation; use scoped values for read-only request context.

## 1. Why it matters / mental model

With an `ExecutorService` or `CompletableFuture`, submitting work is easy but owning
its lifetime is not: if the parent fails, times out, or returns early, children keep
running unless every `Future` is tracked, cancelled, and awaited. JEP 533 puts the goal
plainly: structured concurrency "treats groups of related tasks running in different
threads as single units of work, thereby streamlining error handling and cancellation,
improving reliability, and enhancing observability" ([JEP 533](https://openjdk.org/jeps/533)).

- **A scope is the concurrency analogue of a `try` block.** The owner forks subtasks,
  calls `join()` under a completion policy, and `close()` cancels unfinished subtasks and
  waits for them to terminate before the owner continues (JEP 533; Java SE 27
  `StructuredTaskScope`).
- **A scoped value is a read-only parameter over a bounded dynamic extent.** A caller
  binds an immutable value with `where(key, value).run/call(...)`, callees read it with
  `key.get()`, and the binding is destroyed when the call completes; there is no `set`
  or per-thread map to clean up (JEP 506; Java SE 27 `ScopedValue`).

A scope captures the owner's bindings at construction for its forked subtasks, and
`close()` ensures those threads terminate so context cannot leak beyond the scope (Java
SE 25 `StructuredTaskScope`, `ScopedValue`). The hard part is choosing the policy and
lifetime, and deciding whether a preview API is acceptable in production.

**Version gate.** The APIs have different status in Java 27:

| API | JEP | Java 27 status | Preview flag? |
|---|---|---|---|
| `StructuredTaskScope`, `Joiner`, `Subtask`, `Configuration`, nested exceptions | 505 (seventh preview) | Preview | Yes, compile and runtime |
| `ScopedValue`, `ScopedValue.Carrier` | 506 (final) | Final | No |

JEP 533 requires `--enable-preview` on both compile and runtime; preview class files are
tied to that Java release (JEP 533; Java SE 27 `StructuredTaskScope`). Scoped values
need no flag on Java 27 (JEP 506; Core Java Vol I 14e, §10.4.5, p. 807).

## 2. How it works (deep dive)

### 2.1 Scope lifecycle and ownership

`StructuredTaskScope<T, R, R_X extends Throwable>` is a sealed `AutoCloseable` interface:
`T` is the subtask result type, `R` is the result of `join()`, and `R_X` is the
exception type `join()` declares (JEP 533; Java SE 27 `StructuredTaskScope`). Java 27
opens scopes through static factories, not public constructors:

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

`fork` returns a `Subtask` handle, not a `Future`. Only the owner thread may fork,
join, or close the scope; other threads get `WrongThreadException`, and joining twice
or using a closed scope throws `IllegalStateException` (Java SE 27
`StructuredTaskScope`). By default `fork` starts an unnamed virtual thread per subtask
unless a `ThreadFactory` is configured; `close()` cancels unfinished subtasks and waits
for them to terminate (JEP 533).

### 2.2 Subtasks and joining policies

A `Subtask<T>` extends `Supplier<T>` with `state()` (`UNAVAILABLE`, `SUCCESS`, `FAILED`),
`get()` for a successful result, and `exception()` for a failure; getters throw
`IllegalStateException` in the wrong state (Java SE 27 `Subtask`). The owner reads
results after `join()`; a custom joiner's `onComplete` should test `state()` before
reading them.

`Joiner<T, R, R_X extends Throwable>` drives `join()`: `onFork(Subtask<T>)` and
`onComplete(Subtask<T>)` return `true` to cancel the scope, `result()` produces the
result of a successful join, and `timeout()` produces the result or throws when a
configured timeout expires (JEP 533; Java SE 27 `Joiner`). Built-in factories cover most
policies:

| Joiner factory | Completion policy | `join()` result | On subtask failure |
|---|---|---|---|
| `open()` (default) | All subtasks must succeed | `Void` (`null`) | Cancels scope; `ExecutionException` with cause |
| `allSuccessfulOrThrow()` | All subtasks must succeed | `List<T>` | Cancels scope; `ExecutionException` with cause |
| `anySuccessfulOrThrow()` | First success wins and cancels the rest | `T` | `ExecutionException` if all fail |
| `awaitAllSuccessfulOrThrow()` | Wait for all, all must succeed | `Void` (`null`) | Cancels scope; `ExecutionException` with cause |
| `allUntil(Predicate<Subtask<T>>)` | Collect subtasks until predicate cancels | `List<Subtask<T>>` | Policy is yours; inspect each subtask |

The `allSuccessfulOrThrow()`, `anySuccessfulOrThrow()`, and
`awaitAllSuccessfulOrThrow()` factories accept a `Function<Throwable, R_X>` overload to
throw a different exception type. Create a fresh `Joiner` per scope and never share or
reuse it (JEP 533; Java SE 27 `Joiner`).

### 2.3 Failures, timeouts, and cancellation

By default, `join()` throws `ExecutionException` when a subtask fails; the failing
subtask's exception is the cause (JEP 533; Java SE 27 `StructuredTaskScope`). When
`withTimeout(...)` expires before or while waiting, the scope is cancelled and `join()`
throws `ExecutionException` whose cause is the nested
`StructuredTaskScope.CancelledByTimeoutException` — not
`java.util.concurrent.TimeoutException` (JEP 533; Java SE 27 `Configuration`).

`join()` also declares `InterruptedException`; restore the interrupt flag when catching
it (Modern Concurrency in Java, Ch. 4, pp. 166–167). Cancellation is cooperative: code
that ignores interruption keeps running and the owner waits. Use interruptible
operations, check interruption in CPU loops, release resources in try-with-resources,
and do not hold a lock across `join()` if subtasks need it (JEP 533; Modern Concurrency
in Java, pp. 166–167).

### 2.4 Configuration

`open(Joiner, UnaryOperator<Configuration>)` configures a scope before use (JEP 533;
Java SE 27 `Configuration`): `withName(String)` for monitoring, `withTimeout(Duration)`
to bound waiting, and `withThreadFactory(ThreadFactory)` for subtask threads. Without a
factory, subtasks use unnamed virtual threads (Java SE 27 `StructuredTaskScope`); a
named factory such as `Thread.ofVirtual().name("fanout-", 0).factory()` makes logs and
dumps readable (verified example).

### 2.5 Custom joiners

Implement `Joiner<T, R, R_X>` when built-in policies do not fit. `onComplete` may run
concurrently on several subtask threads, so joiners must be thread-safe; create a new
joiner per scope and never share or reuse it (JEP 533; Java SE 27 `Joiner`). The API
note recommends general-purpose joiners and business logic at the call site. This
policy from the verified example keeps successes and ignores failures:

```java
private static final class CollectingJoiner<T>
        implements Joiner<T, List<T>, ExecutionException> {
    private final Queue<T> results = new ConcurrentLinkedQueue<>();

    @Override
    public boolean onComplete(Subtask<T> subtask) {
        if (subtask.state() == Subtask.State.SUCCESS) {
            results.add(subtask.get());
        }
        return false;
    }

    @Override
    public List<T> result() {
        return List.copyOf(results);
    }

    @Override
    public List<T> timeout() {
        throw new CompletionException(new StructuredTaskScope.CancelledByTimeoutException());
    }
}
```

Because `onComplete` returns `false` even for failed subtasks, `join()` waits for all
tasks and returns successes instead of throwing. Record `subtask.exception()` when
`state() == FAILED` to keep failures as data too.

### 2.6 Scoped values

Scoped values were finalized in Java 27 by JEP 506 after incubation (JEP 429) and
previews (JEP 446, 464, 481, 487):

```java
private static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

public static <T, X extends Throwable> T withRequestId(
        String requestId, ScopedValue.CallableOp<T, X> op) throws X {
    return ScopedValue.where(REQUEST_ID, requestId).call(op);
}
```

- **Key as capability.** A `ScopedValue` is typically `private static final`;
  whoever can name the key can bind or read it (JEP 506; Java SE 27 `ScopedValue`).
- **Binding and rebinding.** `where` returns a `ScopedValue.Carrier`; `run` and `call`
  execute under its bindings, and chained `where` binds several values. Bindings end with
  the call, nested rebinding restores the previous value, and there is no `set` (JEP 506;
  Java SE 27 `ScopedValue.Carrier`; Core Java Vol I 14e, §10.4.5, pp. 807–808).
- **Reading.** `get()` returns the value or throws `NoSuchElementException`; `isBound()`
  tests binding; `orElse` and `orElseThrow` supply fallbacks (Java SE 27 `ScopedValue`).
  Java 27's only final change is that `orElse(null)` throws `NullPointerException` (JEP
  506; verified test). Because `where(key, null)` is a valid binding (`isBound()` true,
  `get()` null), use `isBound()`/`orElseThrow`, not `null`, as the unbound sentinel.
- **Inheritance is structured.** A scope captures bindings at creation; only threads
  forked in it inherit them, not plain threads, pools, executors, or `CompletableFuture`
  callbacks (Java SE 27 `ScopedValue`; Core Java Vol I 14e, p. 808). Shared values must be
  immutable or synchronized. Versus `ThreadLocal`, there is no `set`/`remove()` and
  lifetime is bounded, which matters with many virtual threads (JEP 506; JEP 444).

Bind context before opening and forking; `fetchAllWithRequestContext` does so, forked
subtasks read the request id, and the binding is gone after the call (verified example;
Java SE 27 `ScopedValue`).

## 3. Modern usage (Java 27)

The verified module [`code/java-structured-concurrency/`](../../code/java-structured-concurrency/)
shows these patterns.

- **Fan-out and racing.** `fetchAll` uses `allSuccessfulOrThrow` and returns
  `scope.join()` directly as `List<String>`; failure interrupts siblings and throws
  `ExecutionException` with the cause. `fetchAllWithDefaultJoin` uses zero-argument
  `open()` and keeps the `Subtask` handles (see §2.1). `firstSuccess` uses
  `anySuccessfulOrThrow`: first success cancels losers; if all fail, `join()` throws
  `ExecutionException` (JEP 533). Use bounded concurrency and a timeout when racing expensive
  calls (chapter guidance).
- **Partial results and configuration.** `collectSuccesses` uses `CollectingJoiner`;
  `allSuccessfulWithTimeout` configures name `"fanout"`, a named virtual-thread factory,
  and a timeout. Expiry cancels the scope and throws `ExecutionException` whose cause is
  `StructuredTaskScope.CancelledByTimeoutException`; the subtask observes interruption
  (Java SE 27 `Configuration`). Name scopes and threads for logs and dumps.
- **Scoped request context.** `RequestContext` uses only final JEP 506 APIs: private keys,
  chained `where`, a `call` helper, and `isBound()`-guarded accessors. Bind at the request
  boundary and read in lower layers; keep values immutable (JEP 506; Core Java Vol I 14e,
  pp. 807–808). `fetchAllWithRequestContext` binds before opening the scope, so forked
  subtasks inherit it; a plain `Thread.ofVirtual().start` child does not (verified test;
  Java SE 27 `ScopedValue`).
- **Preview configuration.** JEP 533 needs `--enable-preview` at compile and runtime. In
  Gradle 9.9.4 with a Java 27 toolchain:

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
  `javac --release 27` to minor version 0 (verified example; JEP 533). Keep preview code
  behind an internal boundary.
- **Boundary handling.** Catch `ExecutionException` and inspect its cause at the service
  boundary, preserve the cause, and separate timeout/cancellation from business failure
  (JEP 533; Modern Concurrency in Java, Ch. 4, pp. 166–167). Catch inside a subtask only
  to return a meaningful default (JEP 533).

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / JEP | Notes |
|---|---|---|
| Structured concurrency | `StructuredTaskScope.open(...)`, `fork(Callable)`, `join()`, `close()`, `Subtask` (JEP 533) | Seventh preview in Java 27; compile and run with `--enable-preview` |
| Join policies | `Joiner.allSuccessfulOrThrow()`, `Joiner.anySuccessfulOrThrow()` | Preview in Java 27; fail-fast or first-success policies |
| Scoped values | `ScopedValue.newInstance()`, `where(...).bind(...)`, `call`, `run`, `get`, `orElse`, `isBound` (JEP 506) | Final in Java 27; immutable, inherited, lifetime bounded by the binding |
| Virtual threads | `Thread.ofVirtual()`, `Executors.newVirtualThreadPerTaskExecutor()` (JEP 444) | Final; default execution substrate for structured scopes |
| Monitor unmounting | `synchronized`, `Object.wait()` (JEP 491) | Final; blocking monitors unmount virtual threads |
| Pin diagnostics | `jdk.VirtualThreadPinned` JFR event | Final; identifies native/FFM pinning |
| Thread context alternatives | `ThreadLocal`, `InheritableThreadLocal` | Standard APIs; prefer `ScopedValue` for immutable request context |

Preview APIs need the same Java release for compile and run and must not ship in
shared production libraries ([JEP 533](https://openjdk.org/jeps/533),
[JEP 506](https://openjdk.org/jeps/506)).

## 5. Alternatives and trade-offs

| Need | Option | Strengths | Costs and limits |
|---|---|---|---|
| Independent blocking calls, stable API | `ExecutorService` + `Future` | Final; simple; try-with-resources waits for submitted tasks (Java SE 27 `ExecutorService`) | Manual cancellation and aggregation; first failure does not cancel siblings; `ExecutionException` wrapping |
| Non-blocking composition | `CompletableFuture`, reactive libraries | Non-blocking chaining, fan-in/fan-out operators | Callback/operator complexity; manual cancellation; context does not follow callbacks |
| Fail-fast, racing, timeout, cancellation | `StructuredTaskScope` (JEP 533 preview) | Readable blocking code; policies in a `Joiner`; sibling cancellation; scoped-value inheritance | Preview and `--enable-preview`; tied to Java 27; subtasks must cooperate with interruption |
| Read-only request context across layers | `ScopedValue` (JEP 506 final) | Immutable, bounded lifetime, no `remove`, inherited by scope subtasks | No `set`; plain threads and pools do not inherit; needs immutable values; child inheritance uses preview `StructuredTaskScope` |
| Mutable per-thread state or stateful fit | `ThreadLocal` / `InheritableThreadLocal` | Familiar, mutable, final API, pervasive | `remove()` bookkeeping, unbounded lifetime, costly inheritance with many threads (JEP 506; JEP 444) |
| A few values between nearby methods | Explicit parameters | Transparent and testable | Verbose across deep layers |

Use scopes when work is a group whose parts live or die together; executors for
fire-and-forget or work outliving the caller; `CompletableFuture`/reactive stacks when the
chain must stay non-blocking. Use scoped values for a few immutable per-request
capabilities (request id, tenant, caller identity, deadline), not mutable business state
or a bridge across arbitrary thread pools. If preview features are banned, final
`ScopedValue` still works, but structured cancellation and inheritance into child tasks
must wait for JEP 533 (JEP 533; JEP 506).

## 6. Decision guide

| Situation | Choose | Reason |
|---|---|---|
| Several required blocking calls | `StructuredTaskScope` with `allSuccessfulOrThrow()` or default `open()` | Fail-fast cancellation and one `FailedException`; keep `Subtask` handles with `open()` (JEP 533) |
| One of several redundant providers within a deadline | `anySuccessfulOrThrow()` + `withTimeout(...)` | First success cancels losers; timeout bounds the owner (JEP 533) |
| Partial results or every outcome | Custom `Joiner` or `allUntil(predicate)` | Decide explicitly whether failures cancel or become data (Java SE 27 `Joiner`) |
| Fire-and-forget work beyond the caller | Managed `ExecutorService`, queue, or job system | A scope cancels or waits for unfinished subtasks on close (JEP 533) |
| Non-blocking composition or streaming | `CompletableFuture` or reactive stack | Avoid blocking owner threads; scopes target blocking virtual-thread style (JEP 533) |
| Read-only context across layers | `ScopedValue` at the request boundary | Bounded, immutable, no cleanup (JEP 506) |
| Same but plain pool, or preview banned | Explicit parameters or `ThreadLocal` with strict `remove()` | Inheritance needs preview `StructuredTaskScope.fork` (Java SE 27 `ScopedValue`) |
| Preview banned in production | Final APIs only: executor, `CompletableFuture`, explicit parameters/`ThreadLocal`, and `ScopedValue` without inherited context | JEP 533 is preview; JEP 506 is final |

Before writing a scope, ask: can every subtask be interrupted? Is there a timeout and a
concurrency bound? Who owns the failure policy—fail-fast or collect? Are scoped values
immutable and few? Does any work run where inheritance will not happen?

## 7. Production checklist

- [ ] Build and runtime pass `--enable-preview` (`--release 27 --enable-preview` for
      `javac`; `--enable-preview` for `java`, test, and CI JVMs) for JEP 533 classes, and
      preview code stays behind an internal boundary (JEP 533; Java SE 27
      `StructuredTaskScope`).
- [ ] Scopes use try-with-resources; no scope escapes; every fork is joined by the owner
      (JEP 533).
- [ ] Every scope has a timeout, and concurrency is bounded with a semaphore or upstream
      limit — virtual threads remove thread cost, not downstream capacity (JEP 533; JEP
      444).
- [ ] A fresh, thread-safe `Joiner` is created per scope; policy stays separate from
      business logic (Java SE 27 `Joiner`).
- [ ] Subtasks respond to interruption, restore interrupt status, release resources in
      `finally` or try-with-resources, and do not hold locks across `join()` when
      subtasks need them (Modern Concurrency in Java, Ch. 4, pp. 166–167; chapter
      guidance).
- [ ] `ExecutionException` causes (subtask failure and `CancelledByTimeoutException`) are handled once at the boundary with the
      cause preserved, and timeout/cancellation is distinguished from business failure;
      scope name and thread factory give logs and thread dumps meaningful names (JEP 533;
      Java SE 27 `Configuration`).
- [ ] Scoped-value keys are `private static final` capabilities and values are immutable;
      bind with `where(...).run/call` before opening a scope that should inherit them,
      and use `isBound()`/`orElseThrow` and non-null `orElse` defaults for unbound reads
      (JEP 506; Java SE 27 `ScopedValue`).
- [ ] Tests cover success, failure + sibling cancellation, timeout and interruption,
      first success, custom joiner, inheritance into forked subtasks, non-inheritance on
      plain virtual threads, and nested rebinding (verified example: 11 tests).

## 8. Pitfalls

- **Forgetting the preview flag.** Without `--enable-preview`, compilation fails and
  runtime refuses preview class files. Preview is accepted only for the current release;
  preview class files compile for one release and require the same release at runtime (JEP 533; verified local
  `javac` check).
- **Using non-current API shapes.** Use the Java 27 factories and joiners in §2.2; a
  custom joiner must implement `result()` and `timeout()`, while `onFork` and
  `onComplete` have default implementations you may override (JEP 533; Java SE 27
  `Joiner`).
- **Catching the wrong timeout type.** Timeout is
  `StructuredTaskScope.CancelledByTimeoutException`, a nested runtime exception that is the cause
  of `ExecutionException`, not `java.util.concurrent.TimeoutException` (Java SE 27 `Configuration`).
- **Treating `ExecutionException` as the failure.** Inspect `getCause()`; logging only
  `e.toString()` loses the domain error (JEP 533).
- **Reusing a joiner or writing a non-thread-safe one.** One new joiner per scope;
  `onComplete` may run concurrently on several threads (JEP 533; Java SE 27 `Joiner`).
- **Assuming `close()` returns quickly.** Code that swallows `InterruptedException` or
  blocks uninterruptibly can make `join()`/`close()` wait indefinitely (Modern Concurrency
  in Java, Ch. 4, pp. 166–167; verified example).
- **Forking without bounds.** Scopes simplify cancellation but do not limit concurrency
  or protect downstream systems; apply timeouts and concurrency limits (JEP 533; JEP 444).
- **Using a scope for fire-and-forget.** Unfinished subtasks are cancelled and awaited on
  close; background work belongs in an executor or job system (JEP 533).
- **Assuming every joiner throws on failure.** Choose the policy explicitly: built-in
  `*OrThrow` joiners throw `ExecutionException`; a custom joiner can collect successes
  or inspect each `Subtask` handle (Java SE 27 `Joiner`).
- **Assuming scoped-value inheritance is universal.** Only `StructuredTaskScope.fork`
  children inherit bindings; plain virtual threads, pools, and `CompletableFuture`
  callbacks do not (Java SE 27 `ScopedValue`; verified test). Bound objects must still be
  immutable or synchronized; the binding is not a deep freeze.
- **Passing `null` to `orElse` or using `null` as "unbound".** `orElse(null)` throws
  `NullPointerException` in Java 27, while `where(key, null)` is a valid bound `null`
  value; use `isBound()` or a non-null sentinel (JEP 506; verified test).

## 9. Verified example

Path: `code/java-structured-concurrency/` (Gradle 9.9.4 wrapper, Java toolchain 27, JUnit
6.1.3, preview flags in `build.gradle.kts`).

- `src/main/java/bible/java27/scoped/RequestContext.java` — only final JEP 506 APIs:
  private keys, chained `where`, a `call` helper, and guarded accessors. Compiles with
  plain `javac --release 27` without `--enable-preview` to class-file minor version 0.
- `src/main/java/bible/java27/structured/StructuredFanOut.java` — JEP 533 preview APIs:
  default `open()` with `Subtask` handles, `allSuccessfulOrThrow`, first-success racing,
  custom `CollectingJoiner`, named scope/thread factory/timeout configuration, and
  `RequestContext` inheritance into forked subtasks.
- `src/test/java/bible/java27/scoped/RequestContextTest.java` — 3 tests: chained binding
  and nested rebinding restore; unbound/null `ScopedValue` contract including
  `orElse(null)`; plain virtual thread does not inherit the binding.
- `src/test/java/bible/java27/structured/StructuredFanOutTest.java` — 8 tests: default
  joiner on virtual threads; sibling cancellation with `ExecutionException` cause; first
  success cancels the loser; all-failed; collecting joiner; named thread factory;
  timeout + interrupt; scoped-value inheritance into forked subtasks.

Build (run on 2026-12-23 with Temurin 27.0.1.1 and Gradle 9.9.4):

```bash
cd code/java-structured-concurrency
./gradlew build     # BUILD SUCCESSFUL — 11 tests pass (3 + 8)
```

Observation: `./gradlew build` passes `--release 27 --enable-preview` to compilation and
`--enable-preview` to the test JVM. Preview classes (`StructuredFanOut`, its nested
`CollectingJoiner`, and `StructuredFanOutTest`) carry class-file minor version 65535;
`RequestContext` and `RequestContextTest` compile to minor version 0. The tests use
latches and `@Timeout(15)` to assert cancellation and inheritance deterministically.

## 10. Self-check

1. Why does a scope need try-with-resources, and what does `close()` do with unfinished
   subtasks?
2. Which thread may fork, join, and close a scope, and what happens to scoped-value
   bindings captured by it?
3. Compare `open()`, `allSuccessfulOrThrow()`, `anySuccessfulOrThrow()`,
   `awaitAllSuccessfulOrThrow()`, and `allUntil(predicate)` in result and failure
   behavior.
4. How do you read results with default `open()` versus `allSuccessfulOrThrow()`?
5. What does `join()` throw for a failed subtask and for a timeout, and what is the
   timeout cause?
6. What rules apply to custom joiners, and why must `onComplete` be thread-safe?
7. How do `where`, `run`, `call`, chained bindings, and nested rebinding behave?
8. What does `orElse(null)` do in Java 27, and how do `isBound()` and `get()` behave for
   a bound `null` value?
9. Which children inherit scoped-value bindings in Java 27, and which do not?
10. How do you enable JEP 533 in Gradle/`javac`/`java`, and why does JEP 506 not need
    the same flag?
11. When would you choose `ExecutorService`, `CompletableFuture`, or reactive code
    instead of a `StructuredTaskScope`?
12. Name three pitfalls that can make `join()`/`close()` hang or leak cancellation.

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [JEP 533 Structured Concurrency (Seventh Preview)](https://openjdk.org/jeps/533) | official | Summary, History, Using StructuredTaskScope, Joining Policies, Custom Joiners, Exception handling, Configuration, Preview features | 2026-12-23 |
| 2 | [JEP 506 Scoped Values](https://openjdk.org/jeps/506) | official | Summary, History, Goals, Description | 2026-12-23 |
| 3 | [Java SE 27 API](https://docs.oracle.com/en/java/javase/27/docs/api/) | official | `StructuredTaskScope`, `Joiner`, `Subtask`, `Configuration`, `FailedException`, `TimeoutException`, `ExecutorService`, `ScopedValue`, `ScopedValue.Carrier` | 2026-12-23 |
| 4 | [JEP 444 Virtual Threads](https://openjdk.org/jeps/444) | official | Summary, Description (thread-local variables and resource limiting) | 2026-12-23 |
| 5 | Modern Concurrency in Java (Rahman, 2025) | book | Ch. 4 (pp. 125–215), Ch. 5 (pp. 217–247); compare with §4 drift note | 2026-12-23 |
| 6 | Core Java, Volume I, 14th Edition (Horstmann, published 2025, (c)2026) | book | §10.4.5 (pp. 807–809) | 2026-12-23 |
| 7 | Research packet `sources/excerpts/04-structured-concurrency-scoped-values.md` | internal | full excerpts and verified observations | 2026-12-23 |
## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-18: research packet, verified Java 27 code example (11 tests), and draft
  authored; build passes.
- 2026-12-19: independent verification passed after fixing four blocking review findings
  (private scoped-value keys, class-file version list, book locators, missing packet
  excerpts); status set to `verified`.
- 2026-12-23: updated to Java 27 latest-only coverage; updated structured concurrency to JEP 533 seventh preview, final scoped values JEP 506, and rewrote section 4.
