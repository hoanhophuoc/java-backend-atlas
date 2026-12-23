---
chapter: 01.structured-concurrency-scoped-values
verifier: reviewer (fresh-context subagent)
date: 2026-12-19
result: pass
---

# Verification: Structured Concurrency and Scoped Values

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Structured concurrency treats related tasks as a single unit of work; a scope is owned by one thread that forks, joins under a policy, and `close()` cancels and waits for unfinished subtasks | JEP 505, Java SE 25 `StructuredTaskScope` | yes | |
| 2 | JEP 505 is the fifth preview in Java 27 with static `open(...)` factories and requires `--enable-preview` at compile and runtime | JEP 505 | yes | Preview accepted only for the current release |
| 3 | `fork` returns `Subtask`, not `Future`; only the owner may fork/join/close (`WrongThreadException`); joining twice or using a closed scope throws `IllegalStateException`; default subtasks are unnamed virtual threads | JEP 505, Java SE 25 `StructuredTaskScope` | yes | Confirmed with Javadoc and `javap` |
| 4 | `Subtask<T> extends Supplier<T>`; states are `UNAVAILABLE`/`SUCCESS`/`FAILED`; `get()`/`exception()` throw `IllegalStateException` in the wrong state; `onComplete` should test state before reading | Java SE 25 `Subtask`, `Joiner` | yes | |
| 5 | Joiners must be thread-safe, created fresh per scope, and general-purpose; factory result types: `allSuccessfulOrThrow`/`allUntil` -> `Stream<Subtask<T>>`, `anySuccessfulResultOrThrow` -> `T`, `awaitAllSuccessfulOrThrow`/`awaitAll` -> `Void`; `allUntil` preserves fork order and may include `UNAVAILABLE` | JEP 505, Java SE 25 `Joiner` | yes | Result types re-checked with `javap` |
| 6 | `join()` throws nested unchecked `FailedException` (cause preserved) or `StructuredTaskScope.TimeoutException`, not `java.util.concurrent.TimeoutException`; it declares `InterruptedException` | JEP 505, Java SE 25 `StructuredTaskScope`/`Configuration` | yes | |
| 7 | `Configuration` provides `withName`, `withTimeout`, `withThreadFactory` | JEP 505, Java SE 25 `Configuration` | yes | |
| 8 | Scoped values are final in Java 27 (JEP 506); `where(...).run/call` binds, chained bindings combine, nested rebinding restores the outer value, there is no `set`; `get()` throws `NoSuchElementException`; `orElse(null)` throws `NullPointerException` while `where(key, null)` is a valid binding | JEP 506, Java SE 25 `ScopedValue`/`ScopedValue.Carrier` | yes | `orElse(null)` change also covered by a test |
| 9 | Bindings are captured when a `StructuredTaskScope` is created and inherited by forked subtasks; plain threads, pools, executors, and `CompletableFuture` callbacks do not inherit them | Java SE 25 `ScopedValue` | yes | Inheritance and non-inheritance both covered by tests |
| 10 | `ShutdownOnFailure` and `ShutdownOnSuccess` are absent in Java 27 | Java SE 25 API (`javap` on Temurin 25.0.5.1) | yes | `javap` reports "class not found" |
| 11 | `ExecutorService extends Executor, AutoCloseable`; default `close()` invokes `shutdown()` and waits with `awaitTermination` | Java SE 25 `ExecutorService` | yes | Supports the try-with-resources comparison |
| 12 | Modern Concurrency in Java covers Ch. 4 at printed pp. 125-215 and Ch. 5 at pp. 217-247; drift at pp. 139-140, 226, 244-245; Core Java Vol I 14e §10.4.5 at pp. 807-809 | Packet book excerpts with locators | yes | Page locators verified against the local full text |
| 13 | Gradle preview setup (`--release 25 --enable-preview`, test JVM `--enable-preview`); preview classes have class-file minor 65535, final-API classes minor 0; `RequestContext.java` compiles with plain `javac --release 25` | Verified build and `javap` output | yes | `javac --release 24 --enable-preview` is rejected on JDK 25 |

## Version-specific checks

- [x] Pinned version `java=25` matches `sources/registry/versions.yaml` (row verified 2026-12-18)
- [x] JEP 505 fifth preview and JEP 506 final confirmed on openjdk.org on 2026-12-19
- [x] Removed/changed APIs confirmed: `ShutdownOnFailure`/`ShutdownOnSuccess` absent, `orElse(null)` rejected, preview release must match the running JDK

## Code checks

- [x] Snippets correspond to files in `code/java-structured-concurrency/`
- [x] Build/test output captured: `(cd code/java-structured-concurrency && ./gradlew build)` -> BUILD SUCCESSFUL, 11 tests pass (3 `RequestContextTest` + 8 `StructuredFanOutTest`, 0 failures/errors) on Temurin 25.0.5.1 / Gradle 9.9.4
- [x] Class-file check: `StructuredFanOut`, `StructuredFanOut$CollectingJoiner`, `StructuredFanOutTest` minor 65535; `RequestContext`, `RequestContextTest` minor 0
- [x] `RequestContext.java` compiles with plain `javac --release 25` without `--enable-preview`

## Findings

1. [blocking, fixed] `RequestContext` exposed its `ScopedValue` keys as `public static final`. Changed to `private static final`; tests now use the public accessors plus a local key for the unbound/null contract.
2. [blocking, fixed] §9 claimed only one compiled preview class. Corrected to the three preview classes (minor 65535) and two final-API classes (minor 0), in both chapter and packet.
3. [blocking, fixed] Modern Concurrency locators were wrong (Ch. 4 ended at p. 204, Ch. 5 at p. 263; §4 cited p. 158). Corrected to pp. 125-215 and pp. 217-247; drift citation now pp. 139-140 and pp. 226, 244-245.
4. [blocking, fixed] Packet lacked tier-1 excerpts for several claims. Added owner-thread exceptions, `Subtask extends Supplier`, joiner rules and API note, `allUntil` fork order, `javap` absence of `ShutdownOn*`, JEP 444/506 thread-local text, the `--release 24` rejection, `ExecutorService.close()`, and the JEP 505 catch-inside-subtask guidance.
5. [minor, fixed] Removed unsupported citations for "do not hold a lock across `join()`" (kept as chapter guidance), softened the joiner `onComplete` wording, listed `awaitAllSuccessfulOrThrow()` directly, reworded self-check Q5, and trimmed the chapter from 5,739 to 3,867 words.
6. [minor, fixed] Added `javap` Joiner result-type signatures (including `Void` for `awaitAll*`) to the packet.

## Verdict

pass — the fresh-context reviewer approved the chapter with no blocking findings. All checked claims match JEP 505/506, Java SE 25 API/Javadoc, and the verified code. Chapter marked `verified` with `verified_at: 2026-12-19`.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only Java 27 coverage, pinned stack Java 27 / Spring Boot 4.2.1.
- **Sources checked (2026-12-23):** JEP 533 seventh preview structured concurrency API (ExecutionException on failure/timeout, CancelledByTimeoutException cause, anySuccessfulOrThrow, awaitAllSuccessfulOrThrow, Joiner result/timeout) and JEP 506 final scoped values. Independent web verifier
  confirmed the Java 27/JEP facts and the Spring Boot 4.2.1 baseline; verifier wording
  fixes were applied (JEP 533 `onComplete` is a default hook; custom joiners must
  implement `result()` and `timeout()`).
- **Code:** module build and tests pass on Temurin 27.0.1.1 with Gradle 9.9.4.
- **Result:** pass; chapter updated in place for re-verification.
