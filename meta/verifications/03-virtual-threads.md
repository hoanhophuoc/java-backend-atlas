---
chapter: 01.virtual-threads
verifier: researcher-web (fresh-context subagent)
date: 2026-12-17
result: pass
---

# Verification: Virtual Threads in Java 27 LTS

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Virtual threads are JDK-managed `Thread` instances scheduled M:N on carrier threads by a work-stealing FIFO `ForkJoinPool`; parallelism defaults to available processors and is tunable with `jdk.virtualThreadScheduler.parallelism` | JEP 444 | yes | Qualified: scheduler does not time-share; avoid implying scheduling-order guarantees |
| 2 | Virtual threads are always daemon threads, have fixed `NORM_PRIORITY`, `setDaemon`/`setPriority` have no effect, and `isVirtual()` distinguishes them | JEP 444 | yes | |
| 3 | `newVirtualThreadPerTaskExecutor()` creates a new virtual thread per task (unbounded); `close()` initiates orderly shutdown, rejects new tasks, and waits for submitted tasks | JEP 444, Java SE 25 `Executors`/`ExecutorService` | yes | Chapter updated to state orderly shutdown/rejection + wait |
| 4 | Do not pool virtual threads; use a semaphore (or similar) to limit access to a scarce resource | JEP 444 | yes | Semaphores are advice for resource limiting, not mandatory for every app |
| 5 | `ThreadLocal` is supported but use with care on virtual threads; do not use it to pool costly resources across tasks | JEP 444, Java SE 25 `ScopedValue` API note | yes | Advice is caution, not a prohibition; scoped values help in some cases |
| 6 | JFR events (`jdk.VirtualThreadStart`/`End` disabled by default, `jdk.VirtualThreadPinned` enabled at 20 ms threshold, `jdk.VirtualThreadSubmitFailed`) and `jcmd Thread.dump_to_file -format=json` | JEP 444 | yes | New virtual-thread-aware dump, not the traditional thread dump |
| 7 | JEP 491 (Java 24) lets virtual threads unmount and release their carrier while acquiring/holding a monitor inside `synchronized` and in `Object.wait()` | JEP 491 | yes | Claiming `synchronized` still pins on Java 24/25 is wrong |
| 8 | Remaining pinning includes native/FFM callbacks into blocking Java, plus a few rare cases (e.g. class loading/initialization); `jdk.VirtualThreadPinned` retained and enhanced; `jdk.tracePinnedThreads` removed and setting it has no effect | JEP 491 | **qualified -> fixed** | Chapter said "one important case"; corrected to include rare cases and avoid "all native calls pin" |
| 9 | Scoped values (JEP 506) are final in Java 27; not preview; `where(...).run/call`, multiple bindings, bounded lifetime, nested rebinding restores outer value | JEP 506 | yes | |
| 10 | `orElse(T)` no longer accepts `null` in Java 27; `get()` throws `NoSuchElementException` when unbound; `isBound()` exists | JEP 506, Java SE 25 `ScopedValue` | **qualified -> fixed** | A binding itself may still be `null` via `where`; chapter clarified |
| 11 | Scoped-value inheritance in Java 27 is documented via `StructuredTaskScope.fork`; `ForkJoinPool` and legacy thread management do not support inheritance | JEP 505, JEP 506, Java SE 25 `ScopedValue` | **qualified -> fixed** | Softened absolute "only" to "documented supported cross-thread inheritance"; example test shows a directly started virtual thread sees unbound |
| 12 | JEP 505 is the fifth preview in Java 27; `StructuredTaskScope` is opened via static `open()`/`open(Joiner)` factories, `fork` returns `Subtask`, `join` waits per joiner policy, `close` cancels unfinished subtasks and waits; `--enable-preview` required on compile and run | JEP 505, Java SE 25 `StructuredTaskScope` | yes | Preview requirement does not apply to finalized scoped values |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml` (`java=25`)
- [x] Java 27 status: JEP 444 final (21), JEP 491 final (24), JEP 506 final (25), JEP 505 preview (25)
- [x] Removed/changed items: `jdk.tracePinnedThreads` removed in Java 24; `ScopedValue.orElse(null)` rejected in Java 27

## Code checks

- [x] Snippets correspond to files in `code/java-virtual-threads/`
- [x] Build/test output captured: `(cd code/java-virtual-threads && ./gradlew test)` -> BUILD SUCCESSFUL, 6 tests pass on Temurin 25.0.5.1 / Gradle 9.9.4
- [x] Behavior checks: 1,000 sleeping tasks all virtual; named virtual thread is daemon; scoped value unbound outside call and after nested rebinding; direct virtual child sees binding unbound; semaphore limits 6 tasks to 3 concurrent and runs all 3 permits

## Findings

1. [minor] Scheduler claim should not imply time-sharing or scheduling-order guarantees — noted in verification table; no chapter overstatement existed, optional refinement.
2. [minor] `close()` description expanded to orderly shutdown, rejecting new tasks, and waiting — fixed in §2.2.
3. [minor] Pinning "one important case" overstated — fixed in §2.4 and pitfalls to include rare cases.
4. [minor] `orElse(null)` scope: clarify that bindings may still be `null` — fixed in §2.5.
5. [minor] Scoped-value inheritance "only" was absolute — fixed in §2.6 and pitfalls to "documented supported cross-thread inheritance".
6. [process] Verifier subagent could not read local files through its interface; it checked the listed material claims against official OpenJDK JEPs and Java SE 25 API docs, and the author mapped those findings to the chapter and fixed them. Local file consistency checked by `verify_kb.py` and code tests.

## Verdict

pass — all checked claims match official sources after the listed wording fixes. No blocking finding.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only Java 27 coverage, pinned stack Java 27 / Spring Boot 4.2.1.
- **Sources checked (2026-12-23):** JEP 444 virtual threads, JEP 491 monitor unmounting, JEP 506 final scoped values, JEP 533 structured concurrency seventh preview. Independent web verifier
  confirmed the Java 27/JEP facts and the Spring Boot 4.2.1 baseline; verifier wording
  fixes were applied (JEP 533 `onComplete` is a default hook; custom joiners must
  implement `result()` and `timeout()`).
- **Code:** module build and tests pass on Temurin 27.0.1.1 with Gradle 9.9.4.
- **Result:** pass; chapter updated in place for re-verification.
