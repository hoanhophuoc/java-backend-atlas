---
id: packet.04-structured-concurrency-scoped-values
chapter: 01.structured-concurrency-scoped-values
created: 2026-12-18
versions: { java: "25" }
status: complete
---

# Research Packet: Structured Concurrency and Scoped Values

## Questions to answer

1. What problem does structured concurrency solve compared with `ExecutorService` and
   `CompletableFuture`, and what is the mental model?
2. What is the Java 27 shape of JEP 505: `open`, `fork`, `join`, `close`, `Subtask`,
   `Joiner`, `Configuration`, failure, timeout, cancellation, and preview flags?
3. How do the built-in joiners behave, and what rules apply to custom joiners?
4. How do scoped values (JEP 506, final in Java 27) bind, rebind, read, and inherit?
5. How do structured concurrency and scoped values combine, and what are the limits of
   inheritance?
6. What changed in Java 27 relative to earlier previews, and what do older books get
   wrong?
7. What are the alternatives, trade-offs, decision points, pitfalls, and production
   checklist items?

## Official sources (tier 1)

### openjdk-jep505: JEP 505 Structured Concurrency (Fifth Preview)
- URL: https://openjdk.org/jeps/505
- Status: Closed / Delivered, Release 25 (preview API); updated 2025/10/09
- Accessed: 2026-12-18
- Locator: Summary, History, Preview features
- Excerpt:
  > "Simplify concurrent programming by introducing an API for structured concurrency.
  > Structured concurrency treats groups of related tasks running in different threads as
  > single units of work, thereby streamlining error handling and cancellation, improving
  > reliability, and enhancing observability. This is a preview API."
  >
  > "Structured Concurrency incubated in JDK 19 via JEP 428 and JDK 20 via JEP 437. It
  > previewed in JDK 21 via JEP 453, with the fork method changed to return a Subtask
  > rather than a Future. It re-previewed in JDK 22 via JEP 462, JDK 23 via JEP 480, and
  > JDK 24 via JEP 499."
  >
  > "We propose to preview the API once more in JDK 25 with several API changes. In
  > particular, a StructuredTaskScope is now opened via static factory methods rather
  > than public constructors. The zero-parameter open factory method covers the common
  > case by creating a StructuredTaskScope that waits for all subtasks to succeed or any
  > subtask to fail."
  >
  > "StructuredTaskScope is a preview API, disabled by default"
  >
  > "To use the StructuredTaskScope API you must enable preview APIs, as follows: Compile
  > the program with javac --release 25 --enable-preview Main.java and run it with java
  > --enable-preview Main; or, When using the source code launcher, run the program with
  > java --enable-preview Main.java; or, When using jshell, start it with jshell
  > --enable-preview."

- Locator: Using StructuredTaskScope (workflow and API shape)
- Excerpt:
  > "public sealed interface StructuredTaskScope<T, R> extends AutoCloseable {
  > public static <T> StructuredTaskScope<T, Void> open();
  > public static <T, R> StructuredTaskScope<T, R> open(Joiner<? super T,
  > ? extends R> joiner);
  > public <U extends T> Subtask<U> fork(Callable<? extends U> task);
  > public Subtask<? extends T> fork(Runnable task);
  > public R join() throws InterruptedException;
  > public void close();
  > }"
  >
  > "Open a new scope by calling one of the static open methods. The thread that opens the
  > scope is the scope's owner."
  > "Use the fork methods to fork subtasks in the scope."
  > "Use the join method to join all of the scope's subtasks, as a unit. This may throw an
  > exception."
  > "Close the scope, usually implicitly via try-with-resources. This cancels the scope,
  > if it is not already cancelled, thereby cancelling all of its remaining subtasks and
  > waiting for them to terminate."

- Locator: Joining Policies / Joiners
- Excerpt:
  > "In the handle() example, if any subtask fails then the join() method throws an
  > exception and the scope is cancelled. If all subtasks succeed then the join() method
  > completes normally and returns null. This is the default completion policy."
  >
  > "The factory method anySuccessfulResultOrThrow() returns a new joiner that yields the
  > result of any subtask that completes successfully... As soon as one subtask succeeds
  > then the scope is cancelled, cancelling the unfinished subtasks, and join() returns the
  > result of the successful subtask. If all subtasks fail then join() throws a
  > FailedException with the exception from one of the subtasks as the cause."
  >
  > "The factory method allSuccessfulOrThrow() returns a new joiner that, when all subtasks
  > complete successfully, yields a stream of the subtasks... If one or more subtasks fail
  > then join() throws a FailedException with the exception from one of the failed subtasks
  > as the cause."
  >
  > "The Joiner interface declares three additional factory methods: awaitAll(), which
  > returns a new joiner that simply waits for all subtasks to complete, whether
  > successfully or not; awaitAllSuccessfulOrThrow(), which returns a new joiner that waits
  > for all subtasks to complete successfully; and allUntil(Predicate<Subtask<? extends T>>
  > isDone), which returns a new joiner that, when all subtasks complete successfully or
  > else a predicate on a completed subtask returns true, cancels the enclosing scope and
  > yields a stream of all the subtasks."
  >
  > "When using any kind of Joiner, it is critical to create a new Joiner for each
  > StructuredTaskScope. Joiner objects should never be used in different task scopes or
  > re-used after a scope is closed."

- Locator: Custom Joiners
- Excerpt:
  > "public interface Joiner<T, R> {
  > public default boolean onFork(Subtask<? extends T> subtask);
  > public default boolean onComplete(Subtask<? extends T> subtask);
  > public R result() throws Throwable;
  > }"
  >
  > "The onFork method is invoked when forking a subtask, while the onComplete method is
  > invoked when a subtask completes. Both methods return a boolean to indicate whether the
  > scope should be cancelled. The result method is invoked to produce the result for the
  > join method, or else throw an exception, when all subtasks have completed or the scope
  > is cancelled. If the result method throws an exception then the join method will throw
  > a FailedException with that exception as the cause."
  >
  > "The onComplete method may be invoked by several threads concurrently, and so must be
  > thread-safe."

- Locator: Exception handling
- Excerpt:
  > "The join() method throws a FailedException when the scope is considered to have
  > failed."
  >
  > "try (var scope = StructuredTaskScope.open()) {
  > ...
  > } catch (StructuredTaskScope.FailedException e) {
  > Throwable cause = e.getCause();
  > switch (cause) {
  > case IOException ioe -> ..
  > default -> ..
  > }
  > }"
  >
  > "Exception-handling code can use the instanceof operator with pattern matching
  > (JEP 394) to handle specific causes."
  >
  > "A specific exception in a subtask may trigger the return of a default value. In such
  > cases it may be more appropriate to catch the exception in the subtask and have it
  > complete with the default value as the result rather than have the scope's owner
  > handle the exception."

- Locator: Configuration
- Excerpt:
  > "A third such method accepts a Joiner together with a function which can produce a
  > configuration object in order to set the scope's name for monitoring and management
  > purposes, to set the scope's timeout, and to set the thread factory to be used by the
  > scope's fork methods to create threads."
  >
  > "The timeout is specified as a java.time.Duration. If the timeout expires before or
  > while waiting in the join() method then the scope is cancelled, which cancels all
  > incomplete subtasks, and join() throws a TimeoutException."

### openjdk-jep506: JEP 506 Scoped Values
- URL: https://openjdk.org/jeps/506
- Status: Closed / Delivered, Release 25 (final API); updated 2025/06/06
- Accessed: 2026-12-18
- Locator: Summary, History, Goals
- Excerpt:
  > "Introduce scoped values, which enable a method to share immutable data both with its
  > callees within a thread, and with child threads. Scoped values are easier to reason
  > about than thread-local variables. They also have lower space and time costs,
  > especially when used together with virtual threads (JEP 444) and structured
  > concurrency (JEP 505)."
  >
  > "The scoped values API was proposed for incubation by JEP 429 (JDK 20), proposed for
  > preview by JEP 446 (JDK 21), and subsequently improved and refined by JEP 464 (JDK
  > 22), JEP 481 (JDK 23), and JEP 487 (JDK 24)."
  >
  > "Expensive inheritance — The overhead of thread-local variables may be worse when
  > using large numbers of threads, because thread-local variables of a parent thread can
  > be inherited by child threads... When a developer chooses to create a child thread
  > that inherits thread-local variables, the child thread has to allocate storage for
  > every thread-local variable previously written in the parent thread. This can add
  > significant memory footprint."
  >
  > "We here propose to finalize the scoped values API in JDK 25, with one small change:
  > The ScopedValue.orElse method no longer accepts null as its argument."
  >
  > Goals: "Ease of use — It should be easy to reason about dataflow."
  > "Comprehensibility — The lifetime of shared data should be apparent from the
  > syntactic structure of code."
  > "Robustness — Data shared by a caller should be retrievable only by legitimate
  > callees."
  > "Performance — Data should be efficiently sharable across a large number of threads."

- Locator: Description
- Excerpt:
  > "A scoped value is a container object that allows a data value to be safely and
  > efficiently shared by a method with its direct and indirect callees within the same
  > thread, and with child threads, without resorting to method parameters. It is a
  > variable of type ScopedValue. It is typically declared as a static final field, and
  > its accessibility is set to private so that it cannot be directly accessed by code in
  > other classes."
  >
  > "Like a thread-local variable, a scoped value has multiple values associated with it,
  > one per thread... Unlike a thread-local variable, a scoped value is written once, and
  > is available only for a bounded period during execution of the thread."
  >
  > "Some code calls ScopedValue.where, presenting a scoped value and the object to which
  > it is to be bound. A chained call of the run method binds the scoped value, providing
  > a copy that is specific to the current thread, and then runs the lambda expression
  > passed as an argument. During the lifetime of the run call, the lambda expression, or
  > any method called directly or indirectly from that expression, can read the scoped
  > value via the value’s get method. After the run method finishes, the binding is
  > destroyed."

### java25-api: Java SE 25 API documentation
- URL: https://docs.oracle.com/en/java/javase/25/docs/api/
- Accessed: 2026-12-18
- Locator: `java.util.concurrent.StructuredTaskScope` (`open`, `fork`, `join`, `close`)
- Excerpt:
  > "The new scope is owned by the current thread. Only code executing in this thread can
  > fork, join, or close the scope. Construction captures the current thread's scoped
  > value bindings for inheritance by threads started in the scope. The new scope is
  > unnamed for monitoring and management purposes, and has no timeout."
  >
  > "If a ThreadFactory is not set then forking subtasks will create an unnamed virtual
  > thread for each subtask."
  >
  > `fork` / `join` throws: `WrongThreadException - if the current thread is not the scope
  > owner`; `IllegalStateException - if the owner has already joined or the scope is
  > closed` (fork); `join()` "may only be invoked by the scope owner, and only once" and
  > throws `IllegalStateException - if already joined or this scope is closed`.
  >
  > "StructuredTaskScope is a preview API of the Java platform. Programs can only use
  > StructuredTaskScope when preview features are enabled. Preview features may be removed
  > in a future release, or upgraded to permanent features of the Java platform."

- Locator: `StructuredTaskScope.Joiner`, `Subtask`, `Configuration`, `FailedException`,
  `TimeoutException`
- Excerpt:
  > "Joiner defines static methods to create Joiner objects for common cases:
  > allSuccessfulOrThrow() creates a Joiner that yields a stream of the completed subtasks
  > for join to return when all subtasks complete successfully. It cancels the scope and
  > causes join to throw if any subtask fails.
  > anySuccessfulResultOrThrow() creates a Joiner that yields the result of the first
  > subtask to succeed for join to return. It causes join to throw if all subtasks fail.
  > awaitAllSuccessfulOrThrow() creates a Joiner that waits for all successful subtasks. It
  > cancels the scope and causes join to throw if any subtask fails.
  > awaitAll() creates a Joiner that waits for all subtasks. It does not cancel the scope
  > or cause join to throw."
  >
  > `javap` signatures (Temurin 25.0.5.1): `allSuccessfulOrThrow()` returns
  > `Joiner<T, Stream<Subtask<T>>>`, `anySuccessfulResultOrThrow()` returns `Joiner<T, T>`,
  > `awaitAllSuccessfulOrThrow()` and `awaitAll()` return `Joiner<T, Void>`, and
  > `allUntil(Predicate<? super Subtask<? extends T>>)` returns
  > `Joiner<T, Stream<Subtask<T>>>`.
  >
  > "Implementations of this interface must be thread safe. The onComplete(Subtask)
  > method defined by this interface may be invoked by several threads concurrently."
  >
  > "It is very important that a new Joiner object is created for each
  > StructuredTaskScope. Joiner objects should never be shared with different scopes or
  > re-used after a task is closed."
  >
  > "The configuration for a StructuredTaskScope consists of a ThreadFactory to create
  > threads, an optional name for the purposes of monitoring and management, and an
  > optional timeout." (`Configuration`: `withThreadFactory`, `withName`, `withTimeout`)
  >
  > `Joiner` API note: "In general, the Joiner implementation is not the place for
  > 'business logic'. A Joiner should be designed to be as general purpose as possible."
  >
  > `Joiner.allUntil`: "The joiner's result() method returns the stream of all subtasks,
  > in fork order. The stream may contain subtasks that have completed (in SUCCESS or
  > FAILED state) or subtasks in the UNAVAILABLE state if the scope was cancelled before
  > all subtasks were forked or completed."
  >
  > `Subtask<T>` is `public static sealed interface ... extends Supplier<T>`. `get()`
  > returns "the result of a successful subtask only after it has joined"; "Code executing
  > in the Joiner onComplete method should test that the subtask state is SUCCESS before
  > using this method to get the result."
  >
  > "Subtask.State" values: `UNAVAILABLE`, `SUCCESS`, `FAILED`. `Subtask.get()` throws
  > `IllegalStateException` if the subtask has not completed or did not complete
  > successfully; `exception()` throws it if the subtask has not completed or completed
  > with a result. Both may be called by the owner after joining.
  >
  > Nested classes (verified with `javap` on Temurin 25.0.5.1):
  > `StructuredTaskScope.FailedException extends RuntimeException`;
  > `StructuredTaskScope.TimeoutException extends RuntimeException` (preview).
  > `ShutdownOnFailure` and `ShutdownOnSuccess` are absent (`javap` returns
  > "class not found"). `join()` declares only `InterruptedException`; failures and
  > timeouts arrive as unchecked nested exceptions.

- Locator: `java.util.concurrent.ExecutorService`
- Excerpt:
  > `public interface ExecutorService extends Executor, AutoCloseable`; `close()` default
  > implementation "invokes shutdown() and waits for tasks to complete execution with
  > awaitTermination" (try-with-resources waits for submitted tasks).

- Locator: `java.lang.ScopedValue` and `ScopedValue.Carrier`
- Excerpt:
  > "ScopedValue supports sharing across threads. This sharing is limited to structured
  > cases where child threads are started and terminate within the bounded period of
  > execution by a parent thread. When using a StructuredTaskScope PREVIEW, scoped value
  > bindings are captured when creating a StructuredTaskScope and inherited by all threads
  > started in that task scope with the fork PREVIEW method."
  >
  > "A ScopedValue that is shared across threads requires that the value be an immutable
  > object or for all access to the value to be appropriately synchronized."
  >
  > "A ScopedValue that is bound to a value may be bound to a new value for the bounded
  > execution of a new method. The unfolding execution of code executed by that method
  > defines the nested dynamic scope. When the method completes, the value of the
  > ScopedValue reverts to its previous value."
  >
  > "A ScopedValue object should be treated as a capability or a key to access its value
  > when the ScopedValue is bound. Secure usage depends on access control ... and taking
  > care to not share the ScopedValue object."
  >
  > `get()` "Returns the value of this scoped value if bound in the current thread";
  > throws `NoSuchElementException` if not bound. `isBound()` tests binding.
  > `orElse(T other)` returns the bound value or `other`; `orElseThrow(Supplier)` returns
  > the value or throws the supplier's exception.
  >
  > `Carrier.where(key, value)` chains bindings; `run(Runnable)` and `call(CallableOp)`
  > run under the carrier's bindings. `CallableOp<T, X extends Throwable>` has
  > `T call() throws X`.

### openjdk-jep444: JEP 444 Virtual Threads
- URL: https://openjdk.org/jeps/444
- Status: Closed / Delivered, Release 21 (final)
- Accessed: 2026-12-18
- Locator: Description (thread-local variables; pinning/resource limiting)
- Excerpt:
  > "because virtual threads can be very numerous, use thread locals only after careful
  > consideration"
  >
  > "We have removed many uses of thread locals from the JDK's java.base module ... to
  > reduce memory footprint when running with millions of threads."
  >
  > "do not be tempted to pool virtual threads in order to limit concurrency. Instead use
  > constructs specifically designed for that purpose, such as semaphores."

## Books (tier 2, local full text)

### core-java-vol1-14e
- Core Java, Volume I — Fundamentals, 14th Edition (Cay S. Horstmann, published 2025,
  (c)2026), §10.4.5 "Scoped Values" (printed pp. 807-809; local text lines 33644-33738).
- Quotes:
  > "Scoped values are a feature of Java 27 that provide more performant thread-based
  > data sharing than inheritable thread-local variables. Just like thread-local
  > variables, scoped values have per-thread instances, and they allow transfer of data
  > inside nested method calls. But they are immutable and have a bounded lifetime."
  >
  > "You can also bind multiple values, with repeated calls to where. The run method
  > executes the task in the current thread, with the specified binding of the scoped
  > values. It blocks until the task returns or throws an exception. Then the scoped value
  > bindings are removed."
  >
  > "You can also execute a task that returns a value, using the
  > ScopedValue.CallableOp functional interface. It is essentially equivalent to the
  > java.util.concurrent.Callable interface. However, rather than allowing any exception,
  > the exception type is a generic type parameter. The call method throws only that
  > exception."
  >
  > "Unlike thread-local variables, scoped values cannot be mutated. However, you can
  > rebind them in a nested run or call. When the nested task completes, rebound scoped
  > values revert to their previous bindings."
  >
  > "Thread local variables are inherited in child threads when they are instances of
  > InheritableThreadLocal. In contrast, scoped values are inherited in virtual threads
  > created by a StructuredTaskScope (which is a preview feature of Java 27)."
- API summary (pp. 808-809): `newInstance()`, `get()`, `orElse(T)`, `isBound()`,
  `Carrier.where`, `Carrier.run`, `Carrier.call`; note the text has a typo showing
  `T isBound()` instead of `boolean isBound()`; verified API returns `boolean`.

### modern-concurrency-java
- Modern Concurrency in Java (A. N. M. Bazlur Rahman, 2025), local extraction
  `422cfa2412bb`; printed page = PDF page - 18.
- Chapter 4 "Structured Concurrency" covers printed pp. 125-215 (PDF 143-233); Chapter 5
  "Scoped Values" covers printed pp. 217-247 (PDF 235-265); Chapter 6 starts printed
  p. 248.
- Locators and paraphrase:
  - p. 133 (PDF 151): `StructuredTaskScope` is a sealed interface parameterized by `T`
    and `R`; `fork` starts a subtask (typically a virtual thread) and returns `Subtask`;
    `open()` is the static factory; use try-with-resources.
  - p. 139 (PDF 157): default `open()` waits for all subtasks to succeed or one to fail;
    failure cancels other subtasks and `join()` throws `FailedException` wrapping the
    cause; `close()` waits for subtask threads to terminate.
  - pp. 139-140 (PDF 157-158): describes `Joiner` hooks and built-in policies. Caution:
    the printed `Joiner` sketch includes an `exception()` method and the text says
    `awaitAll()` returns `Stream<Subtask>`. Java SE 25 has no `Joiner.exception()` (only
    `result()`), and `Joiner.awaitAll()` returns `Joiner<T, Void>`; the Javadoc says it
    waits for all and does not cancel or cause `join()` to throw. Follow JEP 505 and the
    Java SE 25 API.
  - pp. 166-167 (PDF 184-185): `FailedException` handling with `getCause()` and switch
    pattern matching; restore the interrupt flag when catching `InterruptedException`.
  - pp. 185-186 (PDF 203-204): custom `Joiner` example collecting successes and failures
    with `ConcurrentLinkedQueue`.
  - p. 226 (PDF 244): describes `ScopedValue` as available since JDK 25, but includes a
    stale preview-flag instructions box for JDK 24. JEP 506 finalizes it in Java 27, so
    no preview flag is required on Java 27.
  - p. 235 (PDF 253): inside a `StructuredTaskScope`, scoped-value bindings are inherited
    by child threads created in the scope; exiting the scope interrupts/terminates child
    threads, bounding the lifetime.
  - p. 237 (PDF 255): migration guidance; `isBound()` checks bindings deep in the call
    stack; `ScopedValue.get()` on an unbound value throws `NoSuchElementException`.
  - pp. 244-245 (PDF 262-263): the book first says the API is "still in preview" and then
    says "As of JDK 25, ScopedValue has graduated from preview status and is now a stable
    API"; the latter matches JEP 506. Treat this portion as inconsistent and rely on the
    official JEP/API.

## Verified example observations (Temurin 25.0.5.1, Gradle 9.9.4)

- Module `code/java-structured-concurrency/`: `./gradlew build` -> BUILD SUCCESSFUL,
  **11 tests pass** (3 `RequestContextTest` + 8 `StructuredFanOutTest`; rerun
  2026-12-18 after making `RequestContext` keys private).
- Compile output notes preview usage for `StructuredFanOut.java` and its test; the build
  passes `--release 25 --enable-preview` to `JavaCompile` and `--enable-preview` to the
  test JVM.
- `RequestContext.java` (final JEP 506 API, private keys) compiles unchanged with plain
  `javac --release 25` (no `--enable-preview`); its class file has minor version 0. The
  preview-compiled classes `StructuredFanOut.class`, `StructuredFanOut$CollectingJoiner.class`,
  and `StructuredFanOutTest.class` have minor version 65535; `RequestContextTest.class`
  compiles to minor version 0 (no preview APIs used in that test).
- `javac --release 24 --enable-preview` rejects preview compilation on JDK 25:
  `error: invalid source release 24 with --enable-preview (preview language features are
  only supported for release 25)`.
- `StructuredTaskScope.<String>open()` (default joiner) forks unnamed virtual threads
  (`Thread.currentThread().isVirtual() == true`); after `join()` returns `null`,
  `Subtask.get()` yields each result.
- `Joiner.allSuccessfulOrThrow()` joins results; a failing subtask cancels a sleeping
  sibling, which observes `InterruptedException`; `join()` throws
  `StructuredTaskScope.FailedException` with cause `IllegalStateException("boom")`.
- `Joiner.anySuccessfulResultOrThrow()` returns the first successful result, cancels the
  loser, and throws `FailedException` with an `IOException` cause when all subtasks fail.
- Custom `CollectingJoiner` collects successes into a `ConcurrentLinkedQueue` and ignores
  failures; `join()` returns the collected list.
- `open(Joiner, cfg -> cfg.withName("fanout").withThreadFactory(...).withTimeout(...))`
  names forked virtual threads `fanout-0`, `fanout-1`; an expired timeout throws
  `StructuredTaskScope.TimeoutException` and interrupts the running subtask.
- `RequestContext.withContext` / `withRequestId` bind private keys; inside the call the
  accessors see the bound values, and nested rebinding (`withRequestId("req-2")` inside
  `withContext("req-1", "tenant-a")`) restores the outer request id and keeps the outer
  tenant id. Outside the call both accessors return `"none"`.
- `ScopedValue.where(key, requestId)` bindings set through `RequestContext` are inherited
  by subtasks forked in a `StructuredTaskScope` created inside the binding; a plain
  `Thread.ofVirtual().start` child does **not** see the binding (`currentRequestId()`
  returns `"none"`).
- On a local `ScopedValue<String> key = ScopedValue.newInstance()`: unbound `get()`
  throws `NoSuchElementException`; `key.orElse(null)` throws `NullPointerException`;
  binding `null` with `ScopedValue.where(key, null)` is allowed (`isBound() == true`,
  `get() == null`, `orElse("fallback")` returns `null`).

## Gaps / open questions / contradictions

- The Modern Concurrency book (2025) has Java 27-era updates in places but retains
  errors/stale preview claims: `Joiner.exception()` (not in Java 27), `awaitAll()`
  returning `Stream<Subtask>` (not in Java 27 API), and contradictory preview/stable
  statements for `ScopedValue`. Chapter claims must follow JEP 505/506 and Java SE 25 API.
- JEP 505 notes it "Relates to JEP 525: Structured Concurrency (Sixth Preview)" on the
  OpenJDK page; JEP 525 release/API details were not researched for this Java 27 chapter
  and are not stated beyond the preview-status warning.
- The Javadoc for `ScopedValue.orElse` does not document a `Throws` clause, but runtime
  verification on JDK 25 shows `orElse(null)` throws `NullPointerException`, matching
  JEP 506 History ("no longer accepts null").
- JEP 505 text says timeout causes `join()` to throw "a TimeoutException"; the Java SE 25
  API resolves this to the nested preview class `StructuredTaskScope.TimeoutException`,
  not `java.util.concurrent.TimeoutException`.
- No benchmarks were run; performance claims are quoted from JEP 506 and books as
  qualitative guidance, not measured results.

## 2026-12-23 latest-only revision

- Chapter updated to Java 27 pinned stack and current APIs only; checked against
  JEP 533 seventh preview structured concurrency API (ExecutionException on failure/timeout, CancelledByTimeoutException cause, anySuccessfulOrThrow, awaitAllSuccessfulOrThrow, Joiner result/timeout) and JEP 506 final scoped values (official OpenJDK JEP pages, accessed 2026-12-23).
- Current capability table, checklist, sources, and code/toolchain updated for
  re-verification; lab builds and passes on Temurin 27.0.1.1.
