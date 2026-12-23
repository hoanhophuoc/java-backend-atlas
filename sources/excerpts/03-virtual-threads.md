---
id: packet.03-virtual-threads
chapter: 01.virtual-threads
created: 2026-12-17
versions: { java: "25" }
status: complete
---

# Research Packet: Virtual Threads in Java 27 LTS

## Questions to answer

1. What is a virtual thread, and how does it differ from a platform thread (JEP 444)?
2. How do you create and run virtual threads in Java 27, and how do you limit concurrency?
3. What changed in Java 24 for `synchronized` pinning (JEP 491), and what pinning remains
   in Java 27?
4. What is the status of structured concurrency (JEP 505) and scoped values (JEP 506) in
   Java 27, and how does scoped-value inheritance work?
5. How do virtual threads affect `ThreadLocal`, observability, and production design?
6. How should backend services choose between virtual threads, platform-thread pools, and
   reactive/non-blocking code?

## Official sources (tier 1)

### openjdk-jep444: JEP 444 Virtual Threads
- URL: https://openjdk.org/jeps/444
- Status: Closed / Delivered, Release 21
- Accessed: 2026-12-17
- Excerpt:
  > "A virtual thread is an instance of `java.lang.Thread` that runs Java code on an
  > underlying OS thread but does not capture the OS thread for the code's entire
  > lifetime."
  > "Virtual threads employ M:N scheduling, where a large number (M) of virtual threads is
  > scheduled to run on a smaller number (N) of OS threads."
  > "The JDK's virtual thread scheduler is a work-stealing ForkJoinPool that operates in
  > FIFO mode. ... By default it is equal to the number of available processors, but it
  > can be tuned with the system property `jdk.virtualThreadScheduler.parallelism`."
  > "Virtual threads are not faster threads — they do not run code any faster than
  > platform threads. They exist to provide scale (higher throughput), not speed (lower
  > latency)."
  > "Virtual threads are always daemon threads. The `Thread.setDaemon(boolean)` method
  > cannot change a virtual thread to be a non-daemon thread. Virtual threads have a fixed
  > priority of `Thread.NORM_PRIORITY`."
  > "`Thread.isVirtual()` tests whether a thread is a virtual thread.
  > `Thread.getAllStackTraces()` now returns a map of all platform threads rather than all
  > threads."
  > "do not be tempted to pool virtual threads in order to limit concurrency. Instead use
  > constructs specifically designed for that purpose, such as semaphores."
  > "because virtual threads can be very numerous, use thread locals only after careful
  > consideration. In particular, do not use thread locals to pool costly resources among
  > multiple tasks sharing the same thread."
  > `Executors.newVirtualThreadPerTaskExecutor()` sample:
  > `try (var executor = Executors.newVirtualThreadPerTaskExecutor()) { ... }`
  > "`executor.close()` is called implicitly, and waits".
  > Pinning (as shipped in Java 21): a virtual thread is "pinned to its carrier" when it
  > executes code inside a `synchronized` block or method, or a native method or foreign
  > function.
  > "The new thread dump format ... `$ jcmd <pid> Thread.dump_to_file -format=json <file>`".
  > JFR events: `jdk.VirtualThreadStart` and `jdk.VirtualThreadEnd` disabled by default;
  > `jdk.VirtualThreadPinned` enabled by default with a 20ms threshold;
  > `jdk.VirtualThreadSubmitFailed`.

### openjdk-jep491: JEP 491 Synchronize Virtual Threads without Pinning
- URL: https://openjdk.org/jeps/491
- Status: Closed / Delivered, Release 24
- Accessed: 2026-12-17
- Excerpt:
  > "Improve the scalability of Java code that uses `synchronized` methods and statements
  > by arranging for virtual threads that block in such constructs to release their
  > underlying platform threads for use by other virtual threads."
  > "Blocking to acquire a monitor will unmount a virtual thread and release its carrier
  > to the JDK's scheduler."
  > "`Object.wait()` method, and its timed-wait variants, will similarly unmount a virtual
  > thread when waiting and blocking to re-acquire a monitor."
  > "if a virtual thread calls native code, either through a native method or the Foreign
  > Function & Memory API, and that native code calls back to Java code that performs a
  > blocking operation or blocks on a monitor, then the virtual thread will be pinned."
  > "`jdk.VirtualThreadPinned` event ... will be retained for other pinning situations"
  > and enhanced to convey the reason and the identity of the carrier thread.
  > "We will therefore remove this system property [`jdk.tracePinnedThreads`]; setting it
  > on the command line will have no effect."

### openjdk-jep505: JEP 505 Structured Concurrency (Fifth Preview)
- URL: https://openjdk.org/jeps/505
- Status: Closed / Delivered, Release 25 (preview API)
- Accessed: 2026-12-17
- Excerpt:
  > "This is a preview API."
  > "a `StructuredTaskScope` is now opened via static factory methods rather than public
  > constructors."
  > ```java
  > public sealed interface StructuredTaskScope<T, R> extends AutoCloseable {
  >     public static <T> StructuredTaskScope<T, Void> open();
  >     public static <T, R> StructuredTaskScope<T, R> open(Joiner<? super T, ? extends R> joiner);
  >     public <U extends T> Subtask<U> fork(Callable<? extends U> task);
  >     public Subtask<? extends T> fork(Runnable task);
  >     public R join() throws InterruptedException;
  >     public void close();
  > }
  > ```
  > "Subtasks forked in a scope inherit `ScopedValue` bindings (JEP 487). If a scope's
  > owner reads a value from a bound `ScopedValue` then each subtask will read the same
  > value."
  > "StructuredTaskScope confines the lifetimes of the subtasks to a clear lexical scope".
  > Preview use requires `--enable-preview` on compile and run (`javac --release 25
  > --enable-preview ...`, `java --enable-preview ...`).

### openjdk-jep506: JEP 506 Scoped Values
- URL: https://openjdk.org/jeps/506
- Status: Closed / Delivered, Release 25 (final)
- Accessed: 2026-12-17
- Excerpt:
  > "Introduce scoped values, which enable a method to share immutable data both with its
  > callees within a thread, and with child threads."
  > "We here propose to finalize the scoped values API in JDK 25, with one small change:
  > The `ScopedValue.orElse` method no longer accepts null as its argument."
  > `static final ScopedValue<...> NAME = ScopedValue.newInstance();`
  > `ScopedValue.where(NAME, <value>).run(() -> { ... NAME.get() ... });`
  > "After the `run` method finishes, the binding is destroyed."
  > "the API also provides a `call` method which returns a value and may also throw an
  > exception"; multiple bindings chain as `where(X, v).where(Y, w).run(...)`.
  > "Scoped values in the parent thread are automatically inherited by child threads
  > created with `StructuredTaskScope`."
  > "Legacy thread management classes such as `ForkJoinPool` do not support inheritance
  > of scoped values".
  > Problems with thread-local variables: "Unconstrained mutability", "Unbounded
  > lifetimes", "Expensive inheritance".

### java25-api: Java SE 25 API documentation
- URL: https://docs.oracle.com/en/java/javase/25/docs/api/
- Accessed: 2026-12-17
- API elements used by the verified example (checked by compiling and running on
  Temurin 25.0.5.1): `Thread.ofVirtual()`, `Thread.Builder.name`, `Thread.isVirtual()`,
  `Thread.isDaemon()`, `Executors.newVirtualThreadPerTaskExecutor()`,
  `ScopedValue.newInstance()`, `ScopedValue.where(...).call(...)`, `ScopedValue.get()`,
  `ScopedValue.orElse(T)` (rejects null), `ScopedValue.isBound()`,
  `ScopedValue.CallableOp`. `ScopedValue.CallableOp` is not
  `java.util.concurrent.Callable`; a `Callable` was adapted with `task::call` in the
  example. `ScopedValue.get()` throws `NoSuchElementException` when unbound (verified by
  test).

## Books (tier 2, local full text)

### core-java-vol1-14e
- Core Java, Volume I — Fundamentals, 14th Edition (Cay S. Horstmann, published 2025,
  (c)2026), Chapter 10 "Concurrency".
- §10.3 (pp. 779–780): virtual threads are a solution for blocking tasks; "Use virtual
  threads for tasks that call blocking operations, such as database or web requests. Do
  not use them for computationally intensive operations." One carrier thread per
  processor by default, tunable with `jdk.virtualThreadScheduler.parallelism`. Simple
  creation via `Thread.startVirtualThread(myRunnable)`, `Thread.isVirtual()` since 21.
- §10.3 (p. 788): virtual threads have priority `NORM_PRIORITY`; `setPriority` has no
  effect.
- §10.3/§10.4 (p. 794): a virtual-thread executor starts a new virtual thread for each
  task, while platform-thread executors use pools to avoid costly thread creation.
- §10.4.5 (pp. 807–808): scoped values are a Java 27 feature, immutable with a bounded
  lifetime, support nested rebinding, `ScopedValue.where(...).run/call(...)`, and
  `ScopedValue.CallableOp`. "scoped values are inherited in virtual threads created by a
  `StructuredTaskScope` (which is a preview feature of Java 27)."

### modern-concurrency-java
- Modern Concurrency in Java (A. N. M. Bazlur Rahman, 2025), local extraction
  `422cfa2412bb`.
- Chapter 2 "Understanding Virtual Threads" starts p. 31; virtual thread creation
  examples pp. 47, 54 (`Executors.newVirtualThreadPerTaskExecutor`,
  `Thread.ofVirtual`/`Thread.startVirtualThread`).
- Chapter 4 "Structured Concurrency" starts p. 125 (`StructuredTaskScope`, `Joiner`).
- Chapter 5 "Scoped Values" starts p. 217.

## Verified example observations (Temurin 25.0.5.1)

- 1,000 tasks each sleeping 1ms run on virtual threads via
  `Executors.newVirtualThreadPerTaskExecutor()`; all report `isVirtual() == true`.
- A virtual thread started with `Thread.ofVirtual().name(...).start(...)` is named,
  virtual, and daemon.
- `ScopedValue` binding is visible only inside `call`, restores the outer binding after
  nested rebinding, and is unbound afterwards.
- A plain virtual thread started inside a scoped-value binding with
  `Thread.ofVirtual().start(...)` does **not** see the binding (`isBound() == false`);
  inheritance in Java 27 is tied to `StructuredTaskScope` (JEP 505 preview, JEP 506).
- A semaphore with 3 permits caps 6 concurrent tasks at 3 active tasks and still lets
  all 3 permits run at once.
- `ScopedValue.get()` on an unbound value throws `NoSuchElementException`;
  `orElse("fallback")` returns the fallback.

## Gaps / open questions

- JEP 505 remains preview in Java 27; exact preview API is documented but not used in
  the compiled example (no `--enable-preview` in production code).
- JEP 491 removes `synchronized` monitor pinning; native/FFM callback pinning remains and
  is diagnosed with the JFR `jdk.VirtualThreadPinned` event.
- No local benchmark was run; performance claims are quoted from JEP 444 and books.

## 2026-12-23 latest-only revision

- Chapter updated to Java 27 pinned stack and current APIs only; checked against
  JEP 444 virtual threads, JEP 491 monitor unmounting, JEP 506 final scoped values, JEP 533 structured concurrency seventh preview (official OpenJDK JEP pages, accessed 2026-12-23).
- Current capability table, checklist, sources, and code/toolchain updated for
  re-verification; lab builds and passes on Temurin 27.0.1.1.
