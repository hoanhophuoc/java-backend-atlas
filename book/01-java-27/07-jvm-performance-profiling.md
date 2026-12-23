---
id: 01.jvm-performance-profiling
title: JVM Performance and Profiling
part: 01-java-27
chapter: 7
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
sources:
  - id: openjdk-jep328
    type: official
    locator: "Summary, Goals, Success Metrics, Description"
    url: "https://openjdk.org/jeps/328"
  - id: openjdk-jep349
    type: official
    locator: "Summary, Goals, Non-Goals, Motivation, Description, Risks and Assumptions"
    url: "https://openjdk.org/jeps/349"
  - id: openjdk-jep536
    type: official
    locator: "JFR in-process data redaction; redact-argument, redact-key"
    url: "https://openjdk.org/jeps/536"
  - id: openjdk-jep509
    type: official
    locator: "Summary, Description, Event details, Profiling in production"
    url: "https://openjdk.org/jeps/509"
  - id: openjdk-jep515
    type: official
    locator: "Summary, Goals, Description, Risks and Assumptions"
    url: "https://openjdk.org/jeps/515"
  - id: openjdk-jep518
    type: official
    locator: "Summary, Motivation, Description"
    url: "https://openjdk.org/jeps/518"
  - id: openjdk-jep520
    type: official
    locator: "Summary, Goals, Non-Goals, Description, Filter grammar, Event details, Risks and Assumptions"
    url: "https://openjdk.org/jeps/520"
  - id: openjdk-jep483
    type: official
    locator: "Summary, Description, How to train your JVM"
    url: "https://openjdk.org/jeps/483"
  - id: jdk25-java-man
    type: official
    locator: "-XX:StartFlightRecording, -XX:FlightRecorderOptions, -Xlog, compiler flags"
    url: "https://docs.oracle.com/en/java/javase/27/docs/specs/man/java.html"
  - id: jdk25-jfr-man
    type: official
    locator: "Description, print, view, configure, summary"
    url: "https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html"
  - id: jdk25-jcmd-man
    type: official
    locator: "JFR.start, JFR.stop, JFR.view"
    url: "https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html"
  - id: jdk25-tools-index
    type: official
    locator: "Tools list"
    url: "https://docs.oracle.com/en/java/javase/27/docs/specs/man/index.html"
  - id: java27-api
    type: official
    locator: "jdk.jfr, jdk.jfr.consumer: Event, Recording, RecordingFile, EventStream, RecordingStream, RecordedEvent, EventType"
    url: "https://docs.oracle.com/en/java/javase/27/docs/api/"
  - id: openjdk-jmh
    type: official
    locator: "Project description"
    url: "https://openjdk.org/projects/code-tools/jmh/"
  - id: efd0c851797f
    type: book
    locator: "Ch. 2 pp. 16, 19, 32, 37–38; Ch. 3 pp. 65–66, 74–79; Ch. 4 pp. 89, 93–94, 97, 101–102"
  - id: cfe330715204
    type: book
    locator: "Ch. 6 pp. 131–134, 139–142"
  - id: 15dd5dc4a205
    type: book
    locator: "Ch. 12 p. 310, pp. 314–316, 319, 321, 323–324, 326; Appendix A pp. 433–438"
prerequisites:
  - 01.jvm-memory-and-gc
  - 01.virtual-threads
related:
  - 01.java-27-overview
tags:
  - jvm
  - performance
  - profiling
  - jfr
---

# JVM Performance and Profiling

> **TL;DR** — Performance work starts with a question and a representative workload, not
> a flag. HotSpot interprets code, then compiles it through tiered C1/C2 based on runtime
> profiles and can deoptimize it when assumptions fail, so warmup and measurement method
> change the answer (Java Performance 2e, Ch. 4, pp. 93–94, 101–102).
> JDK Flight Recorder (JFR) is the built-in, low-overhead event recorder for the JVM,
> OS, and JDK libraries ([JEP 328](https://openjdk.org/jeps/328)); JDK 27 adds
> cooperative stack sampling ([JEP 518](https://openjdk.org/jeps/518)), experimental
> Linux CPU-time sampling ([JEP 509](https://openjdk.org/jeps/509)), targeted method
> timing/tracing ([JEP 520](https://openjdk.org/jeps/520)), and AOT method profiles
> ([JEP 515](https://openjdk.org/jeps/515)). For small kernels, JMH exists so you do not
> benchmark an interpreter or dead code by accident
> ([OpenJDK JMH](https://openjdk.org/projects/code-tools/jmh/)).

## 1. Why it matters / mental model

A slow backend service can be slow for very different reasons: CPU-bound Java code,
native calls hidden inside a JDK method, time spent blocked on I/O or a lock, allocation
pressure that turns into GC work, cold JIT code at startup, or code that was deoptimized.
No single tool answers all of them. You need a map of what evidence each technique gives
you (Java Performance 2e, Ch. 2, p. 19; Ch. 3, pp. 65–66; Optimizing Cloud Native Java
2e, Ch. 12, pp. 314–316).

Four questions drive the workflow:

- **Which code runs?** A profiler's sampled or recorded stack traces tell you where the
  JVM spends time (Java Performance 2e, Ch. 3, pp. 74–79; Troubleshooting Java 2e, Ch.
  6, pp. 131–134).
- **How often is a specific method invoked, and how long does it take?** Sampling
  estimates this; method timing instruments selected methods for complete invocation
  counts and approximations of min/average/max wall-clock time (JEP 520, Goals and Event
  details).
- **What happened in production across JVM, OS, and application events?** JFR records
  typed events into thread-local and global buffers, optionally saving them to a binary
  `.jfr` file or streaming them to a consumer (JEP 328, Description; JEP 349).
- **How fast is this isolated piece of code?** A microbenchmark answers that only if it
  warms up the JIT, consumes results, and avoids dead-code elimination
  (Java Performance 2e, Ch. 2, pp. 16, 32, 37–38).

**HotSpot is adaptive, so timing is stateful.** Code starts interpreted, C1 compiles it
earlier, and C2 uses collected profile knowledge to generate faster code; tiered
compilation begins with C1 and switches hot code to C2 (Java Performance 2e, Ch. 4,
pp. 93–94).
When a speculative assumption is invalidated, compiled code is deoptimized and the JIT
may recompile with new feedback (Java Performance 2e, Ch. 4, pp. 101–102). That is why a
single cold timing run measures the compiler's startup path, not steady-state
performance, and why "it got faster after ten thousand requests" is expected behavior,
not a benchmark result.

**Version gate on Java 27:**

| Item | Since | Status on JDK 27 | What it gives you |
|---|---|---|---|
| JFR (`jdk.jfr`) | JDK 11 (JEP 328) | OpenJDK feature | Low-overhead event recording for OS, HotSpot, JDK libraries, and your own events |
| JFR Event Streaming | JDK 14 (JEP 349) | Final API | Continuous consumption of `.jfr` data via `EventStream` / `RecordingStream` |
| JFR cooperative sampling | JDK 27 (JEP 518) | Implementation change, no new flag | Stack walks at safepoints without risky asynchronous heuristics |
| JFR CPU-time profiling | JDK 27 (JEP 509) | **Experimental**, Linux only, event disabled by default | `jdk.CPUTimeSample` per-thread CPU-time samples, attributed to calling Java methods |
| JFR method timing & tracing | JDK 27 (JEP 520) | Delivered, driven by a method filter | `jdk.MethodTiming` and `jdk.MethodTrace` via bytecode instrumentation |
| AOT method profiling | JDK 27 (JEP 515) | Uses the AOT cache (JEP 483) | Method profiles from training runs available at startup |
| JDK Mission Control (JMC) | Standalone since after JDK 11 | **Not in JDK 27 tools index** | Separate GUI; do not assume it ships with the JDK |

Sources: JEP 328, JEP 349, JEP 518, JEP 509, JEP 520, JEP 515, JEP 483, JDK 27 Tools
Index, and Optimizing Cloud Native Java 2e, Ch. 12, p. 310.

## 2. How it works (deep dive)

### 2.1 JIT warmup, tiered compilation, deoptimization

HotSpot executes bytecode in the interpreter at first. As a method gets hot, the JIT
compiles it to native code. In the two-compiler design, the client compiler (C1) starts
compiling sooner, while the server compiler (C2) waits for more profile knowledge and
can produce faster optimized code; tiered compilation starts with C1 and hands hot code
to C2 (Java Performance 2e, Ch. 4, pp. 93–94).
The typical tier path is interpreter (tier 0) → full C1 (tier 3) → C2 (tier 4), with
tiers 1 and 2 also possible. Disable tiered compilation with `-XX:-TieredCompilation`
(Java SE 27 `java` command).

Compilers optimize based on observed profiles: which paths were taken, which receiver
types appeared, how deep calls got. If a later execution violates an assumption, the JVM
deoptimizes the compiled code. Java Performance 2e (Ch. 4, pp. 101–102) describes
compiled code being marked "made not entrant" and later "made zombie"; deoptimization
can happen when a speculative assumption is invalidated (for example, a new
implementation type is used) or as a tiered-compilation implementation detail.

Inspect compiler activity with these JDK 27 `java` options (Java SE 27 `java` command):

| Option | Effect |
|---|---|
| `-XX:+PrintCompilation` | Print a line each time a method or loop is compiled, including tier and deoptimization information |
| `-XX:+LogCompilation` | Write compilation activity to a log file |
| `-XX:+PrintInlining` | Print inlining decisions; requires `-XX:+UnlockDiagnosticVMOptions` |
| `-XX:-TieredCompilation` | Disable tiered compilation (enabled by default) |
| `-Xlog` | Unified JVM logging; `-Xlog:help` prints tags, levels, decorators, and examples |

`-Xlog` defaults to `-Xlog:all=warning:stdout:uptime,level,tags`; use `-Xlog:disable` to
turn logging off (Java SE 27 `java` command). `-XX:+PrintCompilation` shows which methods
actually compiled and lets you correlate warmup with request latency; the book's example
of its per-compilation output includes timestamp, compilation ID, tier, method name,
size, and deoptimization info (Java Performance 2e, Ch. 4, p. 97). Do not leave verbose
compilation logging on permanently in production; it is diagnostic output.

**Why microbenchmarks mislead.** A benchmark has the same adaptive JIT, so warmup is
mandatory for most measurements; Java Performance 2e (Ch. 2, p. 16) shows a Fibonacci
loop whose result is never read, which lets the compiler skip the calculation
altogether. Even a warmed-up microbenchmark differs from production because profile
feedback depends on call frequency, stack depth, argument types, and allocation behavior
(Java Performance 2e, Ch. 2, p. 19). A single-threaded allocation benchmark can look
fast while concurrent server load promotes objects and causes expensive full GCs.

### 2.2 Sampling, safepoint bias, and JDK 27 sampling changes

Sampling profilers periodically capture stack traces of running threads and infer where
time goes. There is a direct trade-off: sampling often enough to be accurate adds
overhead, while sampling too rarely misses short but important work (Optimizing Cloud
Native Java 2e, Ch. 12, pp. 314–316). Sampling also observes running code; it does not
tell you why a thread is blocked or waiting (Optimizing Cloud Native Java 2e, Ch. 12,
pp. 314–316; Troubleshooting Java 2e, Ch. 6, pp. 131–134).

**Safepoint bias.** HotSpot stack metadata is valid only at well-defined locations
where a thread is suspended at a safepoint. If a profiler can walk Java stacks only at
safepoints, methods that reach safepoints more often are over-sampled; compiler
optimizations such as loop unrolling can make a loop body disappear from samples
entirely (Java Performance 2e, Ch. 3, pp. 65–66;
Optimizing Cloud Native Java 2e, Ch. 12, pp. 314–316; JEP 518, Motivation). Legacy
profilers sometimes avoided safepoints with asynchronous stack-parsing heuristics, but
JEP 518 notes those heuristics can produce incorrect stacks and crash the JVM.

**JEP 518 (JDK 27) — cooperative sampling.** JFR now parses Java thread stacks only at
safepoints. The sampler suspends a target thread, records its program counter and stack
pointer in a request queued on that thread, and resumes it; at the thread's next
safepoint, the thread itself reconstructs the stack trace and emits the sampling event
(JEP 518, Description). This removes reliance on risky stack-parsing heuristics while
keeping sampling usable. It is an implementation change, not a new flag.

Limits remain:

- Threads executing native code still use the existing approach (JEP 518, Description).
- Intrinsics can make stack reconstruction impossible; the recorded trace then reflects
  the last Java frame, which introduces some safepoint bias (JEP 518, Description).
- Sampling is still statistical. It estimates; it does not give exact invocation counts.

**JEP 509 (JDK 27) — experimental CPU-time profiling on Linux.** JFR's existing
`jdk.ExecutionSample` event performs execution-time sampling of running Java threads.
JEP 509 adds a separate event, `jdk.CPUTimeSample`, using Linux's CPU-timer mechanism to
sample the stack of every thread running Java code at fixed intervals of CPU time. The
event is **disabled by default**, and enabling CPU-time events does not affect
execution-time events; both can be collected simultaneously (JEP 509, Description).
Fields include `startTime`, `eventThread`, `stacktrace`, `samplingPeriod`, and `biased`
(whether the sample might be safepoint-biased). `jdk.CPUTimeSamplesLost` is enabled by
default and reports dropped samples when `jdk.CPUTimeSample` is active (JEP 509,
Description).

Throttling controls sample volume: `throttle=10ms` produces a sample for each platform
thread after 10 ms of CPU time, while `throttle=500/s` produces at most 500 sample events
per second spread across platform threads. The default throttle is `500/s`; the JDK's
`profile.jfc` sets it to `10ms` (JEP 509, Description). Because the events are
experimental, their event types carry `@Experimental`, yet they do **not** require
`-XX:+UnlockExperimentalVMOptions` (JEP 509, Description). Native functions are not
shown as separate frames here; their CPU use is attributed to the Java methods that
called them (JEP 509, Description). JEP 509 depends on JEP 518's cooperative-sampling
mechanism and is **Linux only** (JEP 509, Summary and Dependencies).

### 2.3 JFR architecture: events, buffers, files

JFR is a low-overhead data collection framework with an explicit event model: a typed
event has a timestamp, duration, and payload fields, plus metadata such as labels,
descriptions, categories, and settings (JEP 328, Goals; Java SE 27 `jdk.jfr` package
summary). The JDK exposes it through the `jdk.jfr` module (creating events and
controlling recordings) and `jdk.management.jfr` (JMX management capabilities) (JEP 328,
Description).

The data path is designed for continuous recording:

1. Running threads write events to **thread-local buffers** without locks.
2. When a thread-local buffer fills, it is promoted to a **global in-memory circular
   buffer**, which keeps the most recent event data.
3. Depending on configuration, the oldest data is discarded or written to disk. Saved
   binary recording files use the `.jfr` extension and are managed by a retention policy
   (JEP 328, Description).

The binary event format is self-describing and versioned internally, but it is not a
stable interchange format to parse directly: JEP 328 says the binary format is subject
to change and should be accessed through the provided APIs (JEP 328, Description). Use
`RecordingFile`, `EventStream`, `jfr`, or JMX instead of hand-parsing bytes.

Events are configured by settings such as `enabled`, `threshold`, `stackTrace`, and
`period` (JEP 328, Description). JDK 27 ships two predefined configurations: `default`
(used when no configuration is specified) is tuned for low overhead and continuous
recording, while `profile` collects more data with more overhead and is intended for
short periods (Java SE 27 `java` and `jcmd` references). JFR became part of OpenJDK in
JDK 11 via JEP 328; JEP 328 defines how JDK 27
works.

### 2.4 Producing and consuming JFR data from Java

**Custom events.** Extend `jdk.jfr.Event`, add fields with supported payload types, and
annotate the class or fields with metadata such as `@Name`, `@Label`, `@Description`, and
`@Category` (Java SE 27 `jdk.jfr` package summary). Supported field types are primitive
types, `String`, `Thread`, and `Class`; arrays, enums, and other reference types are
silently ignored and not included, and transient or static fields are not recorded
(Java SE 27 `Event`). Create an instance, assign fields, call `commit()`; use `begin()`
and `end()` for explicit timing (Java SE 27 `jdk.jfr` package summary).

Use `shouldCommit()` before doing expensive payload work: when it returns `false`, the
event would not actually be written because no recording is active or the event is
disabled, so the work can be skipped (Java SE 27 `Event`, `shouldCommit`). `isEnabled()`
tells you whether any running recording enables the event.

**Programmatic recordings.** `Recording` configures, starts, stops, and dumps recording
data to disk (Java SE 27 `Recording`). Enable an event class or name with `enable(...)`,
start it, stop it, and dump it to a `Path`; `close()` releases associated data. Configure
settings before `start()` for consistent state and better performance (Java SE 27
`Recording`). A recording stopped with `stop()` cannot be restarted.

**Reading a file.** `RecordingFile` reads `.jfr` files: construct it with a `Path`,
then use `hasMoreEvents()` / `readEvent()`, or call the convenience method
`RecordingFile.readAllEvents(Path)` to get a list (Java SE 27 `RecordingFile`). Only use
recording files from trusted sources (Java SE 27 `RecordingFile`). Each `RecordedEvent`
exposes its `EventType`, start time, duration, thread, fields, and typed getters such as
`getString` and `getInt`; `getEventType().getName()` returns the event name (Java SE 27
`RecordedEvent`, `EventType`).

**Streaming.** JEP 349 added JFR Event Streaming so applications and monitoring agents
can continuously consume events from disk instead of waiting for a recording to end. A
thread-local buffer is flushed to the disk repository once per second; a separate thread
parses the newest data and pushes events to subscribers. To keep overhead low, it reads
only actively subscribed event types (JEP 349, Description). `EventStream` has three
factories (Java SE 27 `EventStream`):

- `EventStream.openRepository()` — consumes events from the current JVM's disk
  repository; it does **not** start a recording, so events arrive only from recordings
  started by other means.
- `EventStream.openRepository(Path)` — consumes a recording repository at a path.
- `EventStream.openFile(Path)` — consumes an existing recording file.

Register handlers with `onEvent(String, Consumer<RecordedEvent>)` (or `onEvent` for all
events), then call `start()` to process in the current thread or `startAsync()` to use a
separate thread; `awaitTermination()` blocks, and `close()` releases resources (Java SE
25 `EventStream`). `RecordingStream` produces events from the current JVM and can be
used for in-process streaming; remote JMX consumers use `RemoteRecordingStream` (Java SE
25 `RecordingStream`; JEP 520, Description).

Streaming has sharp edges worth knowing:

- **Event object reuse.** By default, a `RecordedEvent` object passed to a callback can
  be reused for subsequent events; call `setReuse(false)` on the stream if you retain
  event objects (Java SE 27 `EventStream`).
- **Ordering and batching.** Events are delivered in batches sorted by end time within
  a batch; do not treat arrival across batches as a strict global order (Java SE 27
  `EventStream`).
- **Recursion.** Operations in callbacks may themselves generate JFR events, which can
  lead to infinite recursion; avoid triggering the same recording inside a handler (JEP
  349, Risks and Assumptions).
- **Errors.** Exceptions thrown by an action are routed to `onError`; by default the
  stack trace is printed to standard error (Java SE 27 `EventStream`).
- **Non-goals.** JEP 349 did not aim to provide synchronous callbacks for consumers or
  to allow consumption of in-memory recordings; streaming reads from disk (JEP 349,
  Non-Goals).

### 2.5 Method timing and tracing (JEP 520)

JEP 520 adds two JFR events that use bytecode instrumentation to measure *every*
invocation of selected methods rather than statistical samples:

- **`jdk.MethodTiming`** — reports a method name, emission `startTime`, invocation
  count, and approximates `minimum`, `average`, and `maximum` wall-clock execution time.
- **`jdk.MethodTrace`** — reports each traced invocation with method, entry time,
  duration, thread, and stack trace starting at the caller.

The duration recorded includes time spent executing methods called by the timed method,
and timestamp precision depends on the hardware and operating system (JEP 520, Event
details). Filters select targets using a semicolon-separated grammar: a class name (all
methods), `class::method`, `::method` without a class (for example `::<clinit>` for all
static initializers), or `@Annotation` (all methods bearing the annotation, or all
methods in annotated classes) (JEP 520, Filter grammar). A filter method name matches
all overloads, and `<init>` matches constructors while `<clinit>` matches static
initializers (JEP 520, Filter grammar). Configuration is available through
`-XX:StartFlightRecording`, `jcmd JFR.start`, `.jfc` files, and JMX (JEP 520,
Description; Java SE 27 `jdk.jfr` package summary).

The limits are part of the feature:

- Non-goals include recording method arguments or non-static field values, timing
  methods without bytecode (abstract, native, non-static non-default interface methods),
  and timing/tracing a large number of methods simultaneously; use sampling for broad
  coverage (JEP 520, Non-Goals). The omission of arguments is deliberate: JFR authors
  cite exfiltration of sensitive information as a reason not to capture them (JEP 520,
  Alternatives).
- JFR generally aims for less than 1% CPU overhead, but JEP 520 explicitly does **not**
  aim to stay within that constraint when timing and tracing methods (JEP 520,
  Non-Goals).
- A filter that includes JDK methods used by the injected instrumentation bytecode can
  cause infinite recursion; JFR attempts to avoid it, and the JEP recommends removing
  JDK methods from the filter if recursion appears (JEP 520, Risks and Assumptions).

### 2.6 JDK 27 tools and the `jfr` / `jcmd` command line

The JDK 27 Tool Specifications index lists `jfr` ("parse and print Flight Recorder
files") and `jcmd` ("send diagnostic command requests to a running JVM"), along with
tools such as `jmap`, `jstack`, and `jstat`. It does **not** list `jmc` (JDK 27 Tools
Index). Mission Control is a standalone GUI project, not a bundled JDK 27 tool
(Optimizing Cloud Native Java 2e, Ch. 12, p. 310).

The `jfr` tool works on `.jfr` files. Subcommands include `print`, `view`, `configure`,
`metadata`, `summary`, `scrub`, `assemble`, and `disassemble` (Java SE 27 `jfr`
reference). Useful forms:

```bash
# Summarize a recording file (event counts, size, metadata)
jfr summary app.jfr

# Print selected events with deeper stacks; XML and JSON output are also available
jfr print --events jdk.ExecutionSample --stack-depth 20 app.jfr
jfr print --json --events jdk.MethodTrace recording.jfr

# Aggregate a recording with a built-in view
jfr view cpu-time-hot-methods profile.jfr

# Create or modify a settings file: event#setting=value
jfr configure --input "$JAVA_HOME/lib/jfr/profile.jfc" --output /tmp/cpu_profile.jfc \
  jdk.CPUTimeSample#enabled=true jdk.CPUTimeSample#throttle=20ms
```

`jfr print` options include `--xml`, `--json`, `--exact`, `--categories`,
`--events`, and `--stack-depth` (default depth 5). `jfr view` aggregates and displays
data for a named view or event type; use `jfr view all-views <file>` to list all views
and `jfr view types <file>` to list event types. `jfr configure` accepts `--interactive`,
`--verbose`, `--input`, `--output`, then option and event-setting assignments (Java SE 27
`jfr` reference).

`jcmd` controls live recordings on a running JVM. `JFR.start` has low impact and accepts
options such as `name`, `settings`, `duration`, `filename`, `disk`, `dumponexit`,
`maxage`, `maxsize`, `path-to-gc-roots`, and `delay`; `JFR.check` lists recordings,
`JFR.dump` writes data, `JFR.stop` stops (and discards the data unless a `filename` is
given), `JFR.configure` adjusts repository settings, and `JFR.view` displays a view
(Java SE 27 `jcmd` reference). Short command form:

```bash
jcmd <pid> JFR.start name=diag settings=profile duration=2m filename=/tmp/diag.jfr
jcmd <pid> JFR.check
```

The `java` launcher can start a recording at launch with
`-XX:StartFlightRecording:<parameter>=<value>`, which is equivalent to `jcmd JFR.start`;
the default `settings` is `default.jfc` in `JAVA_HOME/lib/jfr`, and
`-XX:FlightRecorderOptions` tunes buffer and repository parameters such as
`globalbuffersize`, `memorysize`, `maxchunksize`, `settings`, and `report-on-exit` (Java
SE 25 `java` command). Event setting syntax is
`<event-name>#<setting-name>=<value>`, optionally prefixed with `+` to add a new event
setting (Java SE 27 `java` command / `jfr` reference). To surface only JFR startup
problems, use `-Xlog:jfr+startup=warning` (Java SE 27 `java` command).

## 3. Modern usage (Java 27)

### 3.1 Start every investigation with a question and baseline

Pick the gateway symptom first: request latency, CPU saturation, allocation rate, GC
pause, startup time, or a suspected warmup problem. Record a baseline before tuning.
For GC and heap questions, use the memory/GC tooling from chapter 6; for method-level
questions, choose sampling (broad, statistical) or method timing (narrow, exact). This
ordering comes from troubleshooting guidance: use sampling first to find which code
executes, then add focused detail where needed (Troubleshooting Java 2e, Ch. 6, pp.
131–134).

```bash
# Continuous, low-overhead production recording using the default configuration
java -XX:StartFlightRecording=filename=app.jfr,settings=default -jar app.jar

# Or start a richer, time-boxed recording on an already running service
jcmd <pid> JFR.start name=diag settings=profile duration=2m filename=/tmp/diag.jfr

# Inspect afterwards
jfr summary /tmp/diag.jfr
jfr view hot-methods /tmp/diag.jfr
jfr print --events jdk.ExecutionSample --stack-depth 20 /tmp/diag.jfr
```

`default` is the low-overhead preset suitable for continuous recording; `profile`
collects more data and has more overhead, so limit it to short diagnostic windows (Java
SE 25 `java` and `jcmd` references). Bound recording retention deliberately: `maxsize`
limits repository size but makes the available look-back time unpredictable, while
`maxage` preserves a time window whose volume depends on event activity and can still
overflow if unconstrained (Optimizing Cloud Native Java 2e, Ch. 12, p. 326).

### 3.2 Linux CPU-time profiling with `jdk.CPUTimeSample` (experimental)

Use JEP 509 when you need CPU time attributed per thread — including CPU spent in native
code called from Java — and you are running on Linux. Enable the event in a settings file
and start a recording, or enable it directly at launch (JEP 509, Description and
Profiling in production):

```bash
jfr configure --input "$JAVA_HOME/lib/jfr/profile.jfc" --output /tmp/cpu_profile.jfc \
  jdk.CPUTimeSample#enabled=true jdk.CPUTimeSample#throttle=20ms
jcmd <pid> JFR.start settings=/tmp/cpu_profile.jfc duration=4m

# Launch-time alternative
java -XX:StartFlightRecording=jdk.CPUTimeSample#enabled=true,filename=profile.jfr \
  -jar app.jar

jfr view cpu-time-hot-methods profile.jfr
```

Remember the qualifications: Linux only, experimental in JDK 27, disabled by default,
and no `-XX:+UnlockExperimentalVMOptions` needed. `jdk.ExecutionSample` remains enabled
as before and both event streams can run together; choose the throttle that fits your
overhead budget, since default is `500/s` and `profile.jfc` uses `10ms` (JEP 509).
Because `jdk.CPUTimeSample` is a normal JFR event, it can also be consumed with JFR Event
Streaming (JEP 509).

### 3.3 Targeted method timing and tracing (JEP 520)

Use method timing/tracing for a small, known set of methods, not as a fleet-wide
profiler (JEP 520, Non-Goals). Examples from the JEP:

```bash
# All static initializers (useful for slow startup investigations)
java '-XX:StartFlightRecording:method-timing=::<clinit>,filename=clinit.jfr' -jar app.jar
jfr view method-timing clinit.jfr

# Trace a specific method's callers
java -XX:StartFlightRecording:jdk.MethodTrace#filter=java.util.HashMap::resize,filename=recording.jfr \
  -jar app.jar
jfr print --events jdk.MethodTrace --stack-depth 20 recording.jfr

# Target methods by annotation; can also be passed to jcmd JFR.start
jcmd <pid> JFR.start method-timing=@jakarta.ws.rs.GET
```

Method timing reports complete invocation counts and approximate wall-clock statistics
for matching methods; method trace records each matching invocation with its caller
stack (JEP 520, Description and Event details). Multiple filter targets are separated by
semicolons in a custom filter; a class name targets all its methods, and a method name
matches every overload (JEP 520, Filter grammar). Stop the recording after the
diagnostic window and expect measurable overhead while instrumentation is active; the
under-1% JFR overhead target is explicitly not promised for timing/tracing (JEP 520,
Non-Goals).

### 3.4 Custom events, file reads, and event streams in Java 27

Define a custom event by extending `Event`. The verified example for this chapter lives
in `code/java-jvm-performance-profiling/`:

```java
package bible.java27.jfr;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;

@Name(JfrWorkload.EVENT_NAME)
@Label("Workload")
@Description("Application workload marker recorded by the verified example")
@Category({"Bible", "Performance"})
public final class WorkloadEvent extends Event {

    @Label("Task")
    public String task;

    @Label("Items")
    public int items;
}
```

Record it with a programmatic `Recording`, then read the file with `RecordingFile` or
stream it with `EventStream`:

```java
package bible.java27.jfr;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import jdk.jfr.Recording;
import jdk.jfr.consumer.EventStream;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;

public final class JfrWorkload {

    public static final String EVENT_NAME = "bible.Workload";

    public record WorkloadSample(String task, int items) {}

    private JfrWorkload() {}

    public static Path record(Path file, String task, int items) throws IOException {
        try (Recording recording = new Recording()) {
            recording.enable(WorkloadEvent.class);
            recording.start();
            WorkloadEvent event = new WorkloadEvent();
            event.task = task;
            event.items = items;
            event.commit();
            recording.stop();
            recording.dump(file);
        }
        return file;
    }

    public static List<WorkloadSample> readAll(Path file) throws IOException {
        return RecordingFile.readAllEvents(file).stream()
                .filter(JfrWorkload::isWorkload)
                .map(JfrWorkload::toSample)
                .toList();
    }

    public static List<WorkloadSample> stream(Path file) throws IOException, InterruptedException {
        List<WorkloadSample> samples = new CopyOnWriteArrayList<>();
        CountDownLatch done = new CountDownLatch(1);
        try (EventStream stream = EventStream.openFile(file)) {
            stream.onEvent(EVENT_NAME, event -> {
                samples.add(toSample(event));
                done.countDown();
                stream.close();
            });
            stream.startAsync();
            if (!done.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting for " + EVENT_NAME);
            }
        }
        return List.copyOf(samples);
    }

    private static boolean isWorkload(RecordedEvent event) {
        return EVENT_NAME.equals(event.getEventType().getName());
    }

    private static WorkloadSample toSample(RecordedEvent event) {
        return new WorkloadSample(event.getString("task"), event.getInt("items"));
    }
}
```

The event is explicitly enabled on the recording (`recording.enable(WorkloadEvent.class)`),
committed on the application thread, and dumped after stopping. `readAll` filters the
file to the custom event name before decoding fields; `stream` uses `openFile` and
`startAsync` and closes the stream inside the callback once the event arrives. For
general application events, put `shouldCommit()` around expensive payload calculation
and avoid retaining `RecordedEvent` instances unless reuse is disabled (Java SE 27
`Event`, `EventStream`).

### 3.5 Warmup and AOT method profiles (JEP 515)

JFR sampling shows which methods get hot *after* the JVM has run for a while. JEP 515
attacks the warmup half of that problem: it extends the AOT cache from JEP 483 to store
method profiles collected during a training run, so the JIT can compile hot methods
earlier in production instead of waiting to collect initial profiles from scratch (JEP
515, Summary and Description). No application, library, or framework code change is
required; the existing AOT cache creation commands are reused (JEP 515, Goals; JEP 483,
Description):

```bash
# 1. Training run: record AOT configuration (run a workload resembling production)
java -XX:AOTMode=record -XX:AOTConfiguration=app.aotconf -cp app.jar com.example.App

# 2. Create the AOT cache containing classes and method profiles
java -XX:AOTMode=create -XX:AOTConfiguration=app.aotconf -XX:AOTCache=app.aot \
  -cp app.jar

# 3. Run with the cache
java -XX:AOTCache=app.aot -cp app.jar com.example.App
```

JEP 515's `HelloStreamWarmup` example ran in 90 ms with an AOT cache containing no
profiles and 73 ms after profiles were collected into it (19% faster), with the profiles
adding about 250 KB (about 2.5% more than the profile-less cache) (JEP 515,
Description). The cache is a
head start, not a replacement for online JIT work: HotSpot continues profiling and
optimizing during production runs, combining cached profiles with live feedback (JEP
515, Description). The main assumption is that the training run predicts production
behavior; JEP 483 recommends a production-like training run that exercises typical code
paths and warns that an unusable cache produces a warning and continues (JEP 483,
Description and How to train your JVM; JEP 515, Risks and Assumptions).

### 3.6 Microbenchmarks with JMH

Use a microbenchmark only for a focused question about a small piece of code, and use
JMH rather than a hand-rolled timing loop. JMH is the OpenJDK harness "for building,
running, and analysing nano/micro/milli/macro benchmarks written in Java and other
languages targetting the JVM" (OpenJDK JMH project page). Java Performance 2e (Ch. 2,
pp. 37–38) describes it as a framework for writing benchmarks and shows `@Benchmark`
methods with `Blackhole.consume(...)` so the compiler cannot discard unused results;
Optimizing Cloud Native Java 2e (Appendix A, pp. 435–438) notes that JMH uses
`@State`, blackholes, and non-constant state to avoid microbenchmark traps such as
dead-code elimination and over-optimizing for predictable inputs.

Keep scope honest: Optimizing Cloud Native Java 2e (Appendix A, pp. 433–434) argues
microbenchmarking is rarely useful for ordinary application teams; its main audiences
are JDK/platform developers, general-purpose library authors, and extremely
latency-sensitive code. Most services learn more from profiling representative
application behavior. When you do write a JMH benchmark, include warmup iterations,
consume all results, and test realistic input variation (Java Performance 2e, Ch. 2, pp.
16, 19, 37–38; Optimizing Cloud Native Java 2e, Appendix A, pp. 435–438).

### 3.6 JFR data redaction in process (JEP 536)

JFR records process configuration events such as `jdk.JVMInformation`,
`jdk.InitialEnvironmentVariable`, and `jdk.InitialSystemProperty`. In Java 27, JFR
redacts sensitive command-line arguments and initial environment-variable and
system-property values **before data leaves the process** (JEP 536). Redaction is on by
default; no flag is required to protect common secret patterns.

Customize filters with `-XX:FlightRecorderOptions`:

```bash
java -XX:FlightRecorderOptions=redact-argument=*password*,*token* \
     -XX:StartFlightRecording:filename=dump.jfr -jar application.jar
```

- `redact-argument` takes glob filters (`*`, `?`) for command-line arguments; a
  matching argument is redacted.
- `redact-key` takes glob filters for environment-variable and system-property keys;
  matching values are redacted case-insensitively.
- Non-sensitive information such as heap size stays readable for diagnosis.

Combine in-process redaction with `jfr scrub` before sharing recordings outside the
service; redaction reduces accidental exposure but does not replace secret review
([JEP 536](https://openjdk.org/jeps/536)).

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / JEP | Notes |
|---|---|---|
| JFR platform | `jdk.jfr`, `jdk.management.jfr` (JEP 328) | Ships in the JDK; start with `-XX:StartFlightRecording` |
| JFR Event Streaming | `EventStream`, `RecordingStream` (JEP 349) | Continuous disk-based consumption alongside file recordings |
| JFR in-process redaction | `-XX:FlightRecorderOptions=redact-argument=...,redact-key=...` (JEP 536) | On by default; glob filters; redacts before recording leaves the process |
| Cooperative stack sampling | `jdk.ExecutionSample` (JEP 518) | Low-overhead safepoint walking for Java threads; native threads keep async walking |
| CPU-time profiling | `jdk.CPUTimeSample` (JEP 509) | Experimental, Linux only, disabled by default |
| Method timing and tracing | `jdk.MethodTiming`, `jdk.MethodTrace` (JEP 520) | Filter-based bytecode instrumentation for a few suspect methods |
| AOT method profiles | AOT cache (JEP 515, JEP 483) | Store warmup method profiles in the AOT cache; online JIT profiling continues |
| JFR overhead targets | JEP 328, JEP 349 | Design goals; method timing/tracing is excluded from the under-1% target |

Sources: [JEP 328](https://openjdk.org/jeps/328), [JEP 349](https://openjdk.org/jeps/349),
[JEP 536](https://openjdk.org/jeps/536), [JEP 518](https://openjdk.org/jeps/518),
[JEP 509](https://openjdk.org/jeps/509), [JEP 520](https://openjdk.org/jeps/520),
[JEP 515](https://openjdk.org/jeps/515), [JEP 483](https://openjdk.org/jeps/483).

## 5. Alternatives and trade-offs

| Approach | Best for | Strengths | Costs / limits |
|---|---|---|---|
| JFR sampling (`jdk.ExecutionSample`, `default.jfc`) | Always-available production diagnosis; broad "where is time going?" | Built into JDK; low-overhead preset; typed events; file and streaming APIs | Statistical; sees running code rather than blocked/waiting time; residual safepoint bias (JEP 518; Optimizing Cloud Native Java 2e, pp. 314–316; JEP 328) |
| JFR CPU-time sampling (`jdk.CPUTimeSample`) | Linux services where native CPU attributed to Java callers matters | CPU-time intervals; can run alongside execution-time sampling | Experimental, Linux-only, disabled by default, throttle tuning required (JEP 509) |
| JFR method timing/tracing (JEP 520) | A few suspect methods: exact invocation counts, min/avg/max, per-call stacks | Complete invocation counts without source changes; annotation/class/method filters | Instrumentation overhead; excluded from <1% target; not for many methods; misses methods without bytecode (JEP 520, Non-Goals) |
| Third-party sampling profilers (`async-profiler`, `perf`, Honest Profiler) | Investigating safepoint bias or rich flame graphs on HotSpot | Async Profiler uses `AsyncGetCallTrace` to reduce safepoint bias; OS/hardware support can give native context | Third-party dependency; HotSpot/OS-specific; deployment and version management are yours (Optimizing Cloud Native Java 2e, pp. 314–316, 319) |
| Instrumentation profilers (e.g., VisualVM instrumentation, Java agents) | Filtered packages and methods needing counts and elapsed time | Detailed per-method invocation data; VisualVM shows counts and time for filtered packages | More resource-consuming than sampling; do not instrument a whole codebase; filter first (Troubleshooting Java 2e, Ch. 6, pp. 139–142) |
| JMH microbenchmark | Library/JDK authors, hot primitives, algorithms, latency-sensitive kernels | Controlled warmup, `@State`, blackholes; designed to survive JIT effects | Does not represent full application behavior; easy to benchmark the wrong thing if inputs are unrepresentative (Java Performance 2e, pp. 19, 37–38; Optimizing Cloud Native Java 2e, Appendix A, pp. 433–438) |
| `RecordingFile` vs JFR Event Streaming | Batch analysis vs continuous monitoring | File API is simple post-mortem; Streaming supports live subscribers with low overhead goal | Streaming reads from disk, buffers flush roughly once per second, reuse semantics and recursion need care (JEP 349; Java SE 27 `EventStream`) |
| `jfr` CLI vs standalone JMC | Scripts/CI vs interactive GUI exploration | `jfr` is in the JDK and scriptable (`print`, `view`, `configure`, `summary`, `scrub`); JMC offers GUI analysis | JMC is not bundled in JDK 27; `jfr` output is tabular/XML/JSON, not a GUI (JDK 27 Tools Index; Java SE 27 `jfr`) |

More trade-offs:

- **`default.jfc` vs `profile.jfc`.** Use `default.jfc` for continuous recording and
  `profile.jfc` for short, detail-heavy captures: the `java`/`jcmd` references describe
  the former as low-overhead and the latter as collecting more data with more overhead.
  JEP 509 notes `profile.jfc` sets the `jdk.CPUTimeSample` throttle to 10 ms; the event is
  still not enabled by default.
- **Execution-time vs CPU-time profiling.** `jdk.ExecutionSample` observes running Java
  threads over execution time; `jdk.CPUTimeSample` samples per-thread CPU time on Linux
  and attributes native CPU to the calling Java methods (JEP 509). Neither replaces
  wall-clock analysis of blocking or lock waits; use JFR monitor/thread events or other
  tools for waits.
- **Method timing vs sampling.** Use JEP 520 when you can name the method or annotation
  and need exact invocation counts; use sampling when you do not yet know where time
  goes or need broad low-overhead continuous coverage (JEP 520, Non-Goals; JEP 328).
- **AOT profiles vs waiting for JIT.** AOT profiles shorten warmup for predictable
  workloads without code changes, but they assume a representative training run; they
  do not disable live profiling or JIT (JEP 515, Description and Risks).
- **Production recording vs reproduction.** Recording with `default.jfc` in production
  captures real workloads; reproducing locally is easier for method timing/tracing and
  JMH. Optimizing Cloud Native Java 2e (Ch. 12, pp. 314–316, 321–326) favors capturing
  representative production behavior over synthetic proof when investigating incidents.

## 6. Decision guide

- **Something is slow in production and you do not know where.** Start a low-overhead
  JFR recording with `default.jfc`; use `jfr summary`, `jfr view`, and `jfr print` on the
  dump. If you need more detail for a short window, switch to `profile.jfc` with a
  bounded duration and retention policy (Java SE 27 `java`/`jcmd`; Optimizing Cloud
  Native Java 2e, Ch. 12, p. 326).
- **You need CPU time attributed across Java and called native methods, on Linux.** Try
  `jdk.CPUTimeSample` with an explicit throttle in a temporary `.jfc`; treat it as
  experimental and compare with `jdk.ExecutionSample` (JEP 509).
- **You know one method, endpoint annotation, or static-initializer phase is
  suspicious.** Use JEP 520 `method-timing` or `jdk.MethodTrace#filter=...` for a short
  window; avoid wide filters and JDK methods used by instrumentation (JEP 520).
- **You see uncertain profile attribution or suspect safepoint bias.** Combine JFR
  sampling with an async-aware third-party profiler such as async-profiler on HotSpot;
  confirm OS/`perf` requirements and keep the dependency out of production images unless
  operationally approved (Optimizing Cloud Native Java 2e, Ch. 12, pp. 314–316, 319).
- **You need exact call counts and time for a package or class in a test environment.**
  Use an instrumentation profiler filtered to those packages (Troubleshooting Java 2e,
  Ch. 6, pp. 139–142).
- **A specific library method or kernel is slow in isolation.** Write a JMH benchmark
  reflecting realistic inputs, with warmup, `@State`, and blackholes; do not generalize
  its result to the full service without checking representative behavior (OpenJDK JMH;
  Java Performance 2e, pp. 19, 37–38; Optimizing Cloud Native Java 2e, Appendix A, pp.
  433–438).
- **The service is slow only during startup or early requests.** Check compilation logs
  with `-XX:+PrintCompilation` / `-XX:+LogCompilation`, and consider an AOT cache with
  training-run profiles via JEP 515/JEP 483; validate the training workload (JEP 515;
  JEP 483).
- **You need a live feed into monitoring or alerting.** Use JFR Event Streaming
  (`EventStream` / `RecordingStream` or `RemoteRecordingStream` over JMX), subscribe
  only to needed events, and ensure callbacks do not trigger the same recording (JEP
  349; JEP 520; Java SE 27 `EventStream`).
- **You need to record application-specific measurements.** Define a custom `Event`
  subclass, enable it on the recording, guard expensive payloads with `shouldCommit()`,
  and add it to `readAll`/stream filtering by event name (Java SE 27 `jdk.jfr`).
- **You need GUI analysis.** Use standalone JMC or another external profiler; do not
  assume `jmc` exists in the JDK 27 installation (JDK 27 Tools Index).

## 7. Production checklist

- [ ] The investigation has a named symptom, metric, and baseline; tuning flags are
      proposed only after evidence (Java Performance 2e, Ch. 2, p. 19).
- [ ] Production JFR uses `default.jfc` (or equally low-overhead settings), with a
      deliberate retention policy (`maxage`/`maxsize`) suitable for the container's disk
      and memory limits (Java SE 27 `java`; Optimizing Cloud Native Java 2e, Ch. 12, p.
      326).
- [ ] Short diagnostic captures use `profile.jfc` or custom `.jfc` files with an explicit
      duration and are removed or stopped after the investigation (Java SE 27 `jcmd`).
- [ ] `jcmd JFR.start`, `JFR.dump`, `JFR.stop`, and `JFR.check` are understood by the
      on-call team; access to `jcmd` is restricted to operators who need it.
- [ ] `-Xlog:jfr+startup=warning` (or equivalent logging review) is used to notice JFR
      configuration/startup failures at launch (Java SE 27 `java` command).
- [ ] `jdk.CPUTimeSample` is used only on Linux, with an explicit throttle; the team
      accepts its experimental status on JDK 27 and does not need
      `-XX:+UnlockExperimentalVMOptions` (JEP 509).
- [ ] Method timing/tracing filters name a narrow class/method/annotation set, avoid
      JDK methods used by instrumentation, and are enabled only for a known diagnostic
      window (JEP 520, Non-Goals and Risks).
- [ ] Custom JFR events use supported field types only, guard expensive payload work
      with `shouldCommit()`, and never store secrets, credentials, tokens, or personal
      data in fields (Java SE 27 `Event`; JEP 520 notes the sensitivity of arguments in
      Alternatives).
- [ ] Event streaming callbacks do not trigger the same recording (recursion), handle
      `onError`, account for `RecordedEvent` reuse (`setReuse(false)` if retaining), and
      close streams deterministically (JEP 349; Java SE 27 `EventStream`).
- [ ] `.jfr` files are treated as potentially sensitive data; only trusted files are
      opened with `RecordingFile`/`EventStream`, and recordings are scrubbed with
      `jfr scrub` before sharing externally (Java SE 27 `RecordingFile`, `EventStream`;
      Java SE 27 `jfr` reference).
- [ ] OpenJDK/JDK 27 tools used in runbooks are `java`, `jcmd`, and `jfr`; JMC or
      async-profiler are installed separately and version-managed by the team, not
      assumed to be present (JDK 27 Tools Index; Optimizing Cloud Native Java 2e, p.
      310, p. 319).
- [ ] Any AOT cache with JEP 515 profiles is built from a training run that resembles
      production startup and traffic; cache creation/use commands and JDK version match
      across training and production (JEP 483; JEP 515).
- [ ] Microbenchmarks use JMH-style warmup, result consumption, and realistic inputs;
      they are not used as the sole basis for service-wide tuning decisions (Java
      Performance 2e, pp. 16, 19, 37–38; Optimizing Cloud Native Java 2e, Appendix A).

## 8. Pitfalls

- **Benchmarking cold code or dead code.** Without warmup the JIT has not optimized the
  method; without consuming results the compiler may eliminate the computation entirely
  (Java Performance 2e, Ch. 2, p. 16, p. 32). A warmed-up microbenchmark can still
  diverge from production call frequencies, stack depths, argument types, and GC
  behavior (Java Performance 2e, Ch. 2, p. 19).
- **Treating a sample as an exact measurement.** Sampling has statistical error, and
  safepoint bias can over-attribute time to code that reaches safepoints often (Java
  Performance 2e, Ch. 3, pp. 65–66; Optimizing Cloud Native Java 2e, Ch. 12, pp.
  314–316). JEP 518 reduces the risk from asynchronous stack parsing, but native-code
  threads and intrinsics can still introduce bias (JEP 518, Description).
- **Confusing execution sampling with CPU-time profiling.** `jdk.ExecutionSample` and
  `jdk.CPUTimeSample` are separate events with different mechanisms; CPU-time events are
  Linux-only, experimental, and disabled by default, and they do not disable execution
  sampling (JEP 509, Description).
- **Assuming `-XX:+UnlockExperimentalVMOptions` is required for JEP 509 events.** JEP
  509 explicitly states these experimental events do not need special command-line
  unlocking flags (JEP 509, Description).
- **Expecting JFR's <1% overhead target to cover method timing/tracing.** JEP 328's
  target was at most 1% on SPECjbb2015 out of the box; JEP 349 says less than 1% "if
  possible"; JEP 520 explicitly excludes timing and tracing from that goal (JEP 328,
  Success Metrics; JEP 349, Goals; JEP 520, Non-Goals).
- **Instrumenting too much.** Timing/tracing many methods is a non-goal because it
  degrades performance; instrumental profilers consume more resources than sampling and
  should be filtered to relevant packages (JEP 520, Non-Goals; Troubleshooting Java 2e,
  Ch. 6, pp. 139–142).
- **Parsing `.jfr` bytes yourself.** The binary format is self-describing but subject to
  change; use JFR APIs/tools instead of relying on its layout (JEP 328, Description).
- **Misusing streaming APIs.** `EventStream.openRepository()` does not start a
  recording; consumers receive only events from recordings started elsewhere (JEP 349,
  Description). Operations inside callbacks can emit JFR events and recurse (JEP 349,
  Risks). Retaining a `RecordedEvent` without disabling reuse can capture changing data
  (Java SE 27 `EventStream`).
- **Leaving JFR retention unbounded.** `maxsize` bounds disk use but makes the available
  history time unpredictable; `maxage` keeps a time window but event volume can still
  grow with JVM activity (Optimizing Cloud Native Java 2e, Ch. 12, p. 326).
- **Assuming JMC ships with JDK 27.** The JDK 27 Tool Specifications index lists `jfr`
  and `jcmd`, not `jmc` (JDK 27 Tools Index); JMC is standalone (Optimizing Cloud Native
  Java 2e, Ch. 12, p. 310).
- **Treating AOT method profiles as replacing JIT or guaranteeing speedup.** They are
  cached profiles that let the JIT start faster; production still profiles and optimizes
  online, and the benefit assumes the training run predicts production behavior (JEP
  515, Description and Risks).
- **Using custom event field types that JFR silently ignores.** Arrays, enums, and other
  reference types are not included; only supported primitive types, `String`, `Thread`,
  and `Class` fields are recorded (Java SE 27 `Event`).
- **Opening untrusted recordings.** `RecordingFile` and `EventStream` documentation warns
  that only recordings from trusted sources should be used (Java SE 27 `RecordingFile`,
  `EventStream`).
- **Quoting 2020-era behavior as JDK 27 fact.** Java Performance 2e predates JEP 518,
  509, 515, and 520; use its sampling and tuning explanations as background, and verify
  current behavior against JDK 27 JEPs/API/docs (Java Performance 2e, Ch. 3, pp. 74–79;
  JEP 518; JEP 509; JEP 515; JEP 520).

## 9. Verified example

Path: `code/java-jvm-performance-profiling/` — Gradle wrapper 9.9.4, Java 27 toolchain,
JUnit 6.1.3, no preview flags, compiler args `-Xlint:unchecked -Werror`.

```bash
(cd code/java-jvm-performance-profiling && ./gradlew build)
```

Observation: BUILD SUCCESSFUL on Temurin 27.0.1.1 — 3 tests pass, 0 failures/errors
(`JfrWorkloadTest` 3). The tests assert:

1. `WorkloadEvent` registers with JFR metadata under the name `bible.Workload` and label
   `Workload`.
2. `JfrWorkload.record` writes a `.jfr` file and `JfrWorkload.readAll` (backed by
   `RecordingFile.readAllEvents`) returns exactly the recorded task and item count.
3. `JfrWorkload.stream` (backed by `EventStream.openFile`, `onEvent`, and `startAsync`)
   delivers the same custom event and fields from the file.

The test class uses `@TempDir` for recording files and asserts only event contents and
presence — no timing assertions, no forced GC, and no sampling-count assertions. The
10-second wait in `stream` is only a safety timeout against hangs, not a performance
assertion. The custom event, programmatic `Recording`, `RecordingFile`, and `EventStream`
APIs are all final JDK 27 APIs; the JEP 509 experimental CPU-time event is deliberately
not used in this deterministic module.

## 10. Self-check

1. Why is warmup required in a benchmark, and how can dead-code elimination make an
   un-warmed benchmark report a time that does not correspond to any real work?
2. What are the typical tiered-compilation tiers for a hot method, and when does
   deoptimization happen?
3. What does `-XX:+PrintCompilation` print, and which diagnostic flags log compilation
   and inlining decisions?
4. What is safepoint bias, and what did JEP 518 change about how JFR walks Java stacks?
   What bias can remain?
5. How does `jdk.CPUTimeSample` differ from `jdk.ExecutionSample`, and which platform,
   status, and defaults qualify it on JDK 27?
6. How do `default.jfc` and `profile.jfc` differ, and which one is intended for
   continuous recording?
7. Trace an event from a running thread to a `.jfr` file with JFR. Which modules and
   classes expose the producer and consumer APIs?
8. How do you define a custom JFR event and record it programmatically? Why should you
   use `shouldCommit()`?
9. What are the three `EventStream` factory methods, and what does
   `openRepository()` not do? Name two callback hazards.
10. What do `jdk.MethodTiming` and `jdk.MethodTrace` report, and what are three explicit
    non-goals or limits from JEP 520?
11. What does JEP 515 cache in the AOT cache, and does it replace online JIT profiling?
12. When would you choose sampling, JEP 520 method timing/tracing, an instrumentation
    profiler, or a JMH microbenchmark? Which tools are part of JDK 27, and is JMC one of
    them?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [JEP 328 Flight Recorder](https://openjdk.org/jeps/328) | official | Summary, Goals, Success Metrics, Description | 2026-12-23 |
| 2 | [JEP 349 JFR Event Streaming](https://openjdk.org/jeps/349) | official | Summary, Goals, Non-Goals, Description, Risks | 2026-12-23 |
| 3 | [JEP 509 JFR CPU-Time Profiling (Experimental)](https://openjdk.org/jeps/509) | official | Summary, Description, Event details, Profiling in production | 2026-12-23 |
| 4 | [JEP 515 Ahead-of-Time Method Profiling](https://openjdk.org/jeps/515) | official | Summary, Goals, Description, Risks | 2026-12-23 |
| 5 | [JEP 518 JFR Cooperative Sampling](https://openjdk.org/jeps/518) | official | Summary, Motivation, Description | 2026-12-23 |
| 6 | [JEP 520 JFR Method Timing & Tracing](https://openjdk.org/jeps/520) | official | Summary, Goals, Non-Goals, Description, Filter grammar, Event details, Risks | 2026-12-23 |
| 7 | [JEP 483 Ahead-of-Time Class Loading & Linking](https://openjdk.org/jeps/483) | official | Summary, Description, How to train your JVM | 2026-12-23 |
| 8 | [Java SE 27 `java` Command](https://docs.oracle.com/en/java/javase/27/docs/specs/man/java.html) | official | -XX:StartFlightRecording, -XX:FlightRecorderOptions, -Xlog, compiler flags | 2026-12-23 |
| 9 | [Java SE 27 `jfr` Command](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jfr.html) | official | Description, print, view, configure, summary | 2026-12-23 |
| 10 | [Java SE 27 `jcmd` Command](https://docs.oracle.com/en/java/javase/27/docs/specs/man/jcmd.html) | official | JFR.start, JFR.stop, JFR.view | 2026-12-23 |
| 11 | [Java SE 27 JDK Tools and Utilities Index](https://docs.oracle.com/en/java/javase/27/docs/specs/man/index.html) | official | Tools list | 2026-12-23 |
| 12 | [Java SE 27 API](https://docs.oracle.com/en/java/javase/27/docs/api/) | official | `jdk.jfr`, `jdk.jfr.consumer`: `Event`, `Recording`, `RecordingFile`, `EventStream`, `RecordingStream`, `RecordedEvent`, `EventType` | 2026-12-23 |
| 13 | [OpenJDK JMH Project](https://openjdk.org/projects/code-tools/jmh/) | official | Project description | 2026-12-23 |
| 14 | Java Performance, 2nd Edition (Oaks, 2020) | book | Ch. 2 pp. 16, 19, 32, 37–38; Ch. 3 pp. 65–66, 74–79; Ch. 4 pp. 89, 93–94, 97, 101–102 | 2026-12-23 |
| 15 | Troubleshooting Java, 2nd Edition (Spilcă, 2026) | book | Ch. 6 pp. 131–134, 139–142 | 2026-12-23 |
| 16 | Optimizing Cloud Native Java, 2nd Edition (Evans & Gough, 2024) | book | Ch. 12 p. 310, pp. 314–316, 319, 321, 323–324, 326; Appendix A pp. 433–438 | 2026-12-23 |
| 17 | Research packet `sources/excerpts/07-jvm-performance-profiling.md` | internal | full excerpts and verified observations | 2026-12-23 |
| 18 | [JEP 536 JFR In-Process Data Redaction](https://openjdk.org/jeps/536) | official | Summary, Description | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: research packet and verified example (`code/java-jvm-performance-profiling/`,
  3 tests passing) authored; draft written for independent verification.
- 2026-12-22: independent fresh-context verification against live JDK 27 JEP/API/man
  sources and extracted book texts passed with no blocking findings; cache-size wording
  aligned with JEP 515; status set to `verified`.
- 2026-12-23: updated to Java 27 latest-only coverage; added JFR in-process data redaction (JEP 536), rewrote section 4 current capability map, and refreshed sources.
