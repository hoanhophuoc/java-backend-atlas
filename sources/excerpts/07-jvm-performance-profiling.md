---
id: packet.07-jvm-performance-profiling
chapter: 01.jvm-performance-profiling
created: 2026-12-22
versions: { java: "25" }
status: complete
---

# Research Packet: JVM Performance and Profiling

## Questions to answer

1. How do JIT warmup, tiered compilation, profiling feedback, and deoptimization
   change what a Java benchmark or profile means?
2. What does JDK Flight Recorder (JFR) record, how does its event/buffer/file model
   work, and how do `default.jfc` and `profile.jfc` differ on JDK 25?
3. What JFR APIs exist on JDK 25 for producing custom events (`Event`, `Recording`) and
   consuming recordings (`RecordingFile`, `EventStream`, `RecordingStream`)?
4. How did JFR sampling change in JDK 25 (JEP 518 cooperative sampling, JEP 509 Linux
   CPU-time profiling), and what remains experimental or platform-specific?
5. What do JEP 520 method timing/tracing and JEP 515 ahead-of-time method profiling
   add, and what are their explicit limits?
6. Which `jfr`, `jcmd`, and `java` commands inspect or control recordings on JDK 25,
   and what does each show?
7. When should a team use sampling, instrumentation, a production JFR recording, or a
   JMH microbenchmark, and what are the trade-offs and common mistakes?
8. What deterministic executable example can verify the JFR producer and consumer APIs
   on Java 27 without timing-dependent assertions?

## Official sources (tier 1)

### openjdk-jep328: JEP 328 Flight Recorder
- URL: https://openjdk.org/jeps/328
- Version: JDK 11; Status Closed / Delivered; Release 11
- Accessed: 2026-12-22
- Locator: Summary; Goals; Non-Goals; Success Metrics; Description; Alternatives;
  Risks and Assumptions
- Verbatim excerpts:
  > "Provide a low-overhead data collection framework for troubleshooting Java
  > applications and the HotSpot JVM."
  > Goals: "Provide APIs for producing and consuming data as events"; "Provide a buffer
  > mechanism and a binary data format"; "Allow the configuration and filtering of
  > events"; "Provide events for the OS, the HotSpot JVM, and the JDK libraries."
  > Success Metrics: "At most 1% performance overhead out-of-the-box on SPECjbb2015";
  > "No measurable performance overhead when not enabled."
  > Modules: `jdk.jfr` (API and internals; requires only `java.base`) and
  > `jdk.management.jfr` (JMX capabilities; requires `jdk.jfr` and `jdk.management`).
  > "Threads write events, lock-free, to thread-local buffers. Once a thread-local
  > buffer fills up, it is promoted to a global in-memory circular buffer system which
  > maintains the most recent event data. Depending on configuration, the oldest data is
  > either discarded or written to disk allowing the history to be continuously saved.
  > Binary files on disk have the extension `.jfr` and are maintained and controlled
  > using a retention policy."
  > "The event model is implemented in a self-describing binary format ... The binary
  > data format is not to be used directly as it is subject to change. Instead, APIs
  > will be provided for interacting with recording files."
  > Event settings: `enabled`, `threshold`, `stackTrace`, `period`; "There are two
  > configuration sets that are tailored to configure Flight Recorder for the
  > low-overhead, out-of-the-box use case."
  > Start/control examples in the JEP: `java -XX:StartFlightRecording ...`; `jcmd <pid>
  > JFR.start`, `JFR.dump`, `JFR.stop`; JMX support for tools such as Mission Control.
  > Alternative: logging lacks an explicit typed event model; JFR maintains a typed
  > event model so consumers are decoupled from internals through an API.
  > History note: Flight Recorder was previously a commercial Oracle JDK feature; JEP
  > 328 moved the source to the open repository. Commercial flags are not required on
  > JDK 25: local `java -XX:+UnlockCommercialFeatures -version` fails with
  > "Unrecognized VM option 'UnlockCommercialFeatures'", and `-XX:+FlightRecorder`
  > warns that it was deprecated in 13.0 (local observation, not used as a chapter
  > claim).

### openjdk-jep349: JEP 349 JFR Event Streaming
- URL: https://openjdk.org/jeps/349
- Version: JDK 14; Status Closed / Delivered; Release 14
- Accessed: 2026-12-22
- Locator: Summary; Goals; Non-Goals; Motivation; Description; Alternatives; Risks
  and Assumptions
- Verbatim excerpts:
  > "Expose JDK Flight Recorder data for continuous monitoring."
  > "Provide an API for the continuous consumption of JFR data on disk, both for
  > in-process and out-of-process applications."
  > "Record the same set of events as in the non-streaming case, with overhead less
  > than 1% if possible."
  > "Event streaming must be able to co-exist with non-streaming recordings, both disk
  > and memory based."
  > Non-goals: "Provide synchronous callbacks for consumers"; "Allow consumption of
  > in-memory recordings."
  > Motivation: "The HotSpot VM emits more than 500 data points using JFR."
  > API example uses `RecordingStream`, `EventStream`, `openRepository`, `onEvent`,
  > `enable`, `withPeriod`, `withThreshold`.
  > "There are three factory methods to create a stream. `EventStream::openRepository(Path)`
  > constructs a stream from a disk repository ... `EventStream::openRepository()`
  > ... does not start a recording. Instead, the stream receives events only when
  > recordings are started by external means ... `EventStream::openFile(Path)` creates a
  > stream from a recording file."
  > "Events stored in thread-local buffers are flushed periodically to the disk
  > repository by the Java Virtual Machine (JVM) once every second. A separate thread
  > parses the most recent file, up to the point in which data has been written, and
  > pushes the events to subscribers. To keep overhead low, only actively subscribed
  > events are read from the file."
  > Risk: "Operations in API callbacks may provoke JFR events, which could lead to
  > infinite recursion. This can be mitigated by not recording events in such a
  > situation."

### openjdk-jep509: JEP 509 JFR CPU-Time Profiling (Experimental)
- URL: https://openjdk.org/jeps/509
- Version: JDK 25; Status Closed / Delivered; Release 25
- Accessed: 2026-12-22
- Locator: Summary; Motivation; Description; Event details; Profiling in production;
  Dependencies
- Verbatim excerpts:
  > "Enhance the JDK Flight Recorder (JFR) to capture more accurate CPU-time profiling
  > information on Linux. This is an experimental feature."
  > Existing `jdk.ExecutionSample` samples running Java threads at intervals, does not
  > sample native code called from Java, may miss samples, selects a subset of threads
  > at each interval, and can be less accurate over short periods.
  > "JFR will use Linux's CPU-timer mechanism to sample the stack of every thread
  > running Java code at fixed intervals of CPU time. Each such sample is recorded in a
  > new type of event, `jdk.CPUTimeSample`. This event is not enabled by default."
  > "This event is similar to the existing `jdk.ExecutionSample` event ... Enabling
  > CPU-time events does not affect execution-time events in any way, so the two can be
  > collected simultaneously."
  > Fields: "`startTime` — the CPU time just before walking the stack,
  > `eventThread` — the identity of the sampled thread, `stacktrace` — the stack trace,
  > or `null` if the sampler failed to walk the stack, `samplingPeriod` — the sampling
  > period at the time the sample was obtained, and `biased` — whether the sample might
  > be safepoint biased."
  > Throttle: "`throttle=10ms` causes a sample event to be produced for each platform
  > thread after it consumes 10ms of CPU time"; "`throttle=500/s` causes 500 sample
  > events to be produced every second, spread evenly over all platform threads. The
  > default throttle setting is `500/s`, while in the profiling configuration included
  > in the JDK, `profile.jfc`, it is `10ms`."
  > "`jdk.CPUTimeSamplesLost` ... is emitted when samples are lost due to
  > implementation constraints ... It is enabled by default, but emitted only when
  > `jdk.CPUTimeSample` is enabled."
  > "Because this feature is experimental, these JFR events are tagged as such with the
  > `@Experimental` annotation on their JFR event type. Unlike other kinds of
  > experimental features of the HotSpot JVM, these events do not need to be specially
  > enabled by command-line options such as `-XX:+UnlockExperimentalVMOptions`."
  > Native CPU is attributed to Java callers: "Note that the native functions are not
  > displayed directly, but their CPU consumption is correctly attributed to the Java
  > methods — such as `implFlush` — that calls them."
  > Production workflow: `jfr configure --input profile.jfc --output
  > /tmp/cpu_profile.jfc jdk.CPUTimeSample#enabled=true
  > jdk.CPUTimeSample#throttle=20ms`; then `jcmd <pid> JFR.start
  > settings=/tmp/cpu_profile.jfc duration=4m`. Launch example: `java
  > -XX:StartFlightRecording=jdk.CPUTimeSample#enabled=true,filename=profile.jfr ...`.
  > Hot-method view: `jfr view cpu-time-hot-methods profile.jfr`.
  > Events can be streamed with JFR Event Streaming.
  > Dependencies: uses the cooperative-sampling mechanism from JEP 518.

### openjdk-jep515: JEP 515 Ahead-of-Time Method Profiling
- URL: https://openjdk.org/jeps/515
- Version: JDK 25; Status Closed / Delivered; Release 25
- Accessed: 2026-12-22
- Locator: Summary; Goals; Motivation; Description; Alternatives; Risks and Assumptions
- Verbatim excerpts:
  > "Improve warmup time by making method-execution profiles from a previous run of an
  > application instantly available, when the HotSpot Java Virtual Machine starts.
  > This will enable the JIT compiler to generate native code immediately upon
  > application startup, rather than having to wait for profiles to be collected."
  > Goals: "Do not require any change to the code of applications, libraries, or
  > frameworks"; "Do not introduce any new constraints on application execution";
  > "Do not introduce new AOT workflows, but, rather, use the existing AOT cache
  > creation commands."
  > "We extend the AOT cache, introduced by JEP 483, to collect method profiles during
  > training runs."
  > "Profiles cached during training runs do not prevent additional profiling during
  > production runs. ... the HotSpot JVM continues to profile and optimize the
  > application as it runs, fusing the benefits of AOT profiles, on-line profiling, and
  > JIT compilation."
  > `HelloStreamWarmup` example: "90 milliseconds with an AOT cache that contains no
  > profiles ... 73 milliseconds — an improvement of 19%"; the cache with profiles
  > occupies an additional 250 kilobytes, about 2.5% more.
  > Alternatives: cached profiles are preferable to AOT code when behavior is not
  > predictable; "We intend to implement AOT compilation in future work."
  > Risk: "A training run is assumed to be a good source of observations that, when
  > passed through an AOT cache to a production run, will benefit the performance of
  > that production run."

### openjdk-jep518: JEP 518 JFR Cooperative Sampling
- URL: https://openjdk.org/jeps/518
- Version: JDK 25; Status Closed / Delivered; Release 25
- Accessed: 2026-12-22
- Locator: Summary; Motivation; Description; Future Work; Testing; Dependencies
- Verbatim excerpts:
  > "Improve the stability of the JDK Flight Recorder (JFR) when it asynchronously
  > samples Java thread stacks. Achieve this by walking call stacks only at safepoints,
  > while minimizing safepoint bias."
  > Safepoint context: "The HotSpot JVM maintains metadata to guide the parsing of
  > stack frames, but that metadata is valid only when a thread is suspended at
  > well-defined code locations known as safepoints." Sampling only at safepoints would
  > cause safepoint bias, so JFR previously used asynchronous parsing heuristics;
  > incorrect heuristic results "can crash the JVM."
  > "We redesign JFR's sampling mechanism to avoid relying on risky stack-parsing
  > heuristics. Instead, we parse thread stacks only at safepoints."
  > Cooperative mechanism: the sampler suspends the target thread, records its program
  > counter and stack pointer in a sample request queued on the target, arranges for the
  > target to stop at its next safepoint, and resumes it. At the safepoint the target
  > inspects the queue, reconstructs the stack trace, adjusts for safepoint bias, and
  > emits the JFR execution-time sampling event.
  > "This approach works well when the target thread is running Java code, whether
  > interpreted or compiled, but not when the target thread is running native code. In
  > that case, we continue to use the existing approach."
  > "Our new approach does not entirely avoid safepoint bias. In some situations, such
  > as when sampling inside a method for which the HotSpot JVM has an intrinsic
  > implementation, it may be impossible to parse the stack. In these cases, the
  > recorded stack trace will reflect the last Java stack frame, thereby introducing
  > some bias."
  > "This is strictly an implementation change." JEP 509 builds on this mechanism.

### openjdk-jep520: JEP 520 JFR Method Timing & Tracing
- URL: https://openjdk.org/jeps/520
- Version: JDK 25; Status Closed / Delivered; Release 25
- Accessed: 2026-12-22
- Locator: Summary; Goals; Non-Goals; Motivation; Description; Filter grammar;
  Event details; Risks and Assumptions
- Verbatim excerpts:
  > "Extend the JDK Flight Recorder (JFR) with facilities for method timing and tracing
  > via bytecode instrumentation."
  > Goals: "For method invocations, record complete and exact statistics rather than
  > incomplete and inexact sample-based statistics"; "Allow execution times and stack
  > traces to be recorded for specific methods without requiring source code
  > modifications"; select methods via command-line arguments, configuration files,
  > `jcmd`, and JMX.
  > Non-goals: "It is not a goal to record method arguments or the values of non-static
  > fields"; "It is not a goal to time or trace methods that do not have a bytecode
  > representation, such as abstract, native, or non-static non-default interface
  > methods"; "It is not a goal to time or trace a large number of methods
  > simultaneously, since that would significantly degrade performance. Use method
  > sampling in such cases."
  > Overhead: "JFR generally aims to impose a CPU overhead of less than one percent. It
  > is not a goal to remain within this constraint when timing and tracing methods."
  > New events: `jdk.MethodTiming` and `jdk.MethodTrace`; both accept a filter.
  > Example: `java -XX:StartFlightRecording:jdk.MethodTrace#filter=java.util.HashMap::resize,filename=recording.jfr ...`;
  > inspect with `jfr print --events jdk.MethodTrace --stack-depth 20 recording.jfr`.
  > Timing static initializers: `java '-XX:StartFlightRecording:method-timing=::<clinit>,filename=clinit.jfr' ...`;
  > view with `jfr view method-timing clinit.jfr`.
  > Filter grammar: `filter ::= target (";" target)*`; targets are class,
  > `class::method`, `::method`, or `@annotation`; a method name matches all overloads;
  > `<init>` matches constructors and `<clinit>` matches static initializers.
  > Annotation example: `jcmd <pid> JFR.start method-timing=@jakarta.ws.rs.GET`.
  > `jdk.MethodTiming` fields: `method`, `startTime`, `invocations`, `minimum`,
  > `average`, `maximum` (wall-clock approximations). `jdk.MethodTrace` fields:
  > `method`, `startTime`, `duration`, `eventThread`, `stackTrace`.
  > Duration includes time spent executing invoked methods; precision depends on the
  > timestamp cost on the hardware and OS.
  > Risk: "Specifying a filter that includes JDK methods used by the injected
  > instrumentation bytecode can lead to infinite recursion."

### openjdk-jep483: JEP 483 Ahead-of-Time Class Loading & Linking
- URL: https://openjdk.org/jeps/483
- Version: JDK 24; Status Closed / Delivered; Release 24
- Accessed: 2026-12-22
- Locator: Summary; Description
- Excerpt:
  > Introduces the ahead-of-time (AOT) cache that JEP 515 extends with method
  > profiles. Training run records AOT configuration; cache creation step builds the
  > cache; subsequent application runs use `-XX:AOTCache=<file>`. Example workflow from
  > the JEP: `java -XX:AOTMode=record -XX:AOTConfiguration=app.aotconf -cp app.jar
  > com.example.App`; `java -XX:AOTMode=create -XX:AOTConfiguration=app.aotconf
  > -XX:AOTCache=app.aot -cp app.jar`; then `java -XX:AOTCache=app.aot -cp app.jar
  > com.example.App`. JEP 515 explicitly reuses these existing commands.

### jdk25-java-man: Java SE 25 `java` Command Reference
- URL: https://docs.oracle.com/en/java/javase/25/docs/specs/man/java.html
- Version: Java SE 25
- Accessed: 2026-12-22
- Locator: `-XX:StartFlightRecording`; `-XX:FlightRecorderOptions`;
  `-XX:+PrintCompilation`; `-XX:+LogCompilation`; `-XX:+PrintInlining`;
  `-XX:-TieredCompilation`; `-Xlog`
- Verbatim excerpts:
  > `-XX:StartFlightRecording:<parameter>=<value>` "Starts a JFR recording for the Java
  > application. This option is equivalent to the `JFR.start` diagnostic command that
  > starts a recording during runtime."
  > Parameters include `delay`, `disk` (true by default), `dumponexit` (false by
  > default), `duration` (0 by default; not limited), `filename`, `name`, `maxage`
  > (0s by default; not limited), `maxsize` (0 by default; largest data not limited),
  > `path-to-gc-roots` (false by default), and `settings` (path to `.jfc`; default
  > `default.jfc` in `JAVA_HOME/lib/jfr`).
  > `settings`: `default.jfc` "collects a predefined set of information with low
  > overhead, so it has minimal impact on performance and can be used with recordings
  > that run continuously"; `profile.jfc` "provides more data ... but can have more
  > overhead and impact performance. Use this configuration for short periods of time
  > when more information is needed."
  > Event setting syntax: `<event-name>#<setting-name>=<value>`; add a new event setting
  > with `+` prefix; whitespace delimiter may be omitted for timespans (20ms).
  > `-XX:FlightRecorderOptions=parameter=value` controls `globalbuffersize`,
  > `maxchunksize`, `memorysize`, `numglobalbuffers`, `old-object-queue-size`,
  > `preserve-repository`, `settings`, `report-on-exit`. To only see JFR startup
  > warnings/errors: `-Xlog:jfr+startup=warning`.
  > `-XX:+PrintCompilation`: "printing a message to the console every time a method is
  > compiled. This lets you to see which methods actually get compiled. By default, this
  > option is disabled and diagnostic output isn't printed. You can also log
  > compilation activity to a file by using the `-XX:+LogCompilation` option."
  > `-XX:+PrintInlining`: prints inlining decisions; must be used with
  > `-XX:+UnlockDiagnosticVMOptions`; disabled by default.
  > `-XX:-TieredCompilation`: disables tiered compilation; tiered compilation is enabled
  > by default.
  > `-Xlog` is the unified JVM logging framework; `-Xlog:help` prints syntax, tags,
  > levels, decorators, and examples; `-Xlog:disable` turns off all logging; default
  > configuration is `-Xlog:all=warning:stdout:uptime,level,tags`.

### jdk25-jfr-man: Java SE 25 `jfr` Command Reference
- URL: https://docs.oracle.com/en/java/javase/25/docs/specs/man/jfr.html
- Version: Java SE 25
- Accessed: 2026-12-22
- Locator: Name; Synopsis; Description; Subcommands (`print`, `view`, `configure`,
  `metadata`, `summary`, `scrub`, `assemble`, `disassemble`)
- Verbatim excerpts:
  > `jfr` is "a tool for interacting with flight recorder files (`.jfr`). The main
  > function is to filter, summarize and output flight recording files into human
  > readable format. There is also support for scrubbing, merging and splitting
  > recording files." Recording files are binary.
  > `jfr print [options] file` prints events; options include `--xml`, `--json`,
  > `--exact`, `--categories <filters>`, `--events <filters>`, `--stack-depth <depth>`
  > (default 5).
  > `jfr view [options] <view> <file>` aggregates and displays event data; `<view>` can
  > be a view name or event type name; `jfr view all-views <file>` and `all-events`
  > exist.
  > `jfr configure [--interactive] [--verbose] [--input <files>] [--output <file>]
  > [option=value]* [event-setting=value]*` configures a `.jfc` settings file.
  > Event setting syntax is `<event-name>#<setting-name>=<value>`; add with
  > `+<event-name>` prefix.
  > `jfr summary <file>` prints statistics including number of recorded events and disk
  > space used. `jfr metadata` displays event names, categories, and field layout.
  > `jfr scrub` removes sensitive contents or reduces size; flags filter/scrub events,
  > categories, and threads.

### jdk25-jcmd-man: Java SE 25 `jcmd` Command Reference
- URL: https://docs.oracle.com/en/java/javase/25/docs/specs/man/jcmd.html
- Version: Java SE 25
- Accessed: 2026-12-22
- Locator: `JFR.start`; `JFR.check`; `JFR.configure`; `JFR.dump`; `JFR.stop`;
  `JFR.view`
- Excerpt:
  > Native diagnostic commands include `JFR.start` ("Start a flight recording",
  > Impact: Low), `JFR.check`, `JFR.configure`, `JFR.dump`, `JFR.stop`, and `JFR.view`
  > ("Display event data in predefined views", Impact: Medium). `JFR.start` options
  > include `delay`, `disk`, `dumponexit`, `duration`, `filename`, `maxage`, `maxsize`,
  > `name`, `path-to-gc-roots`, and `settings`; `default.jfc` has low overhead for
  > continuous recording and `profile.jfc` provides more data with more overhead for
  > short periods. Event settings use `<event-name>#<setting-name>=<value>`.
  > `JFR.stop` can write a file with `filename=...`; without a path, data from the
  > recording is discarded. `JFR.view` options include `cell-height`, `maxage`, and
  > `maxsize`.

### jdk25-tools-index: JDK 25 Tool Specifications index
- URL: https://docs.oracle.com/en/java/javase/25/docs/specs/man/index.html
- Version: Java SE 25
- Accessed: 2026-12-22
- Locator: Tools list
- Excerpt:
  > Lists JDK tools including `java`, `jcmd` ("send diagnostic command requests to a
  > running Java Virtual Machine (JVM)"), `jfr` ("parse and print Flight Recorder
  > files"), `jmap`, `jstack`, `jstat`, and others. `jmc` is not listed among the JDK 25
  > tools.

### java25-api: Java SE 25 API documentation (`jdk.jfr`, `jdk.jfr.consumer`)
- URL: https://docs.oracle.com/en/java/javase/25/docs/api/
- Version: Java SE 25
- Accessed: 2026-12-22
- Locator and excerpts:
  - `jdk.jfr` module summary: module has packages `jdk.jfr` ("classes to create events
    and control Flight Recorder") and `jdk.jfr.consumer` ("classes for consuming
    Flight Recorder data"); the module is since 9.
  - `jdk.jfr` package summary: "This package provides classes to create events and
    control Flight Recorder." To define an event, extend `Event` and add fields
    matching supported payload types. "Data is stored in the event by assigning data to
    fields. Event timing can be explicitly controlled by using the `begin` and `end`
    methods." `Event.shouldCommit()` can avoid expensive work when it returns false.
    Settings are named `<event-name>#<setting-name>` (or ID#name); predefined settings
    include `enabled`, `threshold`, `period`, `stackTrace`, `throttle`, and `filter`.
    Filter grammar supports class, `class::method`, `::<clinit>`/`::<init>`, and
    `@annotation` targets, separated by semicolons. Control is available via `jcmd`
    locally or `FlightRecorderMXBean` remotely.
  - `Event`: base class for events; example subclasses `Event`, sets fields, calls
    `commit()`. Supported field types are primitive types, `String`, `Thread`, `Class`;
    "Arrays, enums, and other reference types are silently ignored and not included."
    `transient` fields and static fields are not included. `isEnabled()` returns true
    if at least one recording is running and the event is enabled; `commit()` writes
    field values, timestamp, and duration; `shouldCommit()` checks enabled/threshold.
  - `Recording`: "Provides means to configure, start, stop and dump recording data to
    disk." Example creates `new Recording(Configuration.getConfiguration("default"))`,
    starts, sleeps (example only), stops, dumps to a temp file. `dump(Path)` writes the
    recording to a file; `stop()` cannot be restarted; `close()` releases data.
    `enable(Class<? extends Event>)` / `enable(String)` enable events; settings should
    be configured before `start()` for consistent state and improved performance.
  - `RecordingFile`: "A recording file." Constructor `RecordingFile(Path)` throws
    `IOException` if not a valid recording file or I/O error; `readEvent()`,
    `hasMoreEvents()`, `readAllEvents(Path)`, `readEventTypes()`, and `write(...)`.
    "Only recording files from trusted sources should be used."
  - `EventStream`: since 14; factory methods `openRepository()`,
    `openRepository(Path)`, `openFile(Path)`. `start()` dispatches actions in the
    current thread; `startAsync()` uses a separate thread; `awaitTermination` waits;
    `onEvent(String, Consumer)` registers actions by event name. By default a
    `RecordedEvent` object can be reused for multiple events; `setReuse(false)` makes a
    new object per event. Events are delivered in batches, sorted by end time within a
    batch. `onError` handles exceptions; default prints stack trace to stderr.
    `openFile` docs: "Only recording files from trusted sources should be opened."
  - `RecordingStream`: since 14; "A recording stream produces events from the current
    JVM"; constructors accept optional `Configuration`; `enable`/`disable` events;
    `setSettings(Map)` replaces all settings; `start()` / `startAsync()` / `stop()`
    exist; `setMaxAge`, `setMaxSize`, `setOrdered`, `setReuse`.
  - `RecordedEvent`: exposes `getEventType()`, `getStartTime()`, `getDuration()`,
    `getFields()`, `getThread()`, and typed getters (`getInt`, `getLong`, `getString`,
    `getClass`, ...); `getEventType().getName()` gives the event type name (via
    `EventType.getName()`).

### openjdk-jmh: OpenJDK JMH project page
- URL: https://openjdk.org/projects/code-tools/jmh/
- Version: OpenJDK Code Tools project page (current page accessed 2026-12-22)
- Accessed: 2026-12-22
- Locator: Project description
- Verbatim excerpt:
  > "JMH is a Java harness for building, running, and analysing
  > nano/micro/milli/macro benchmarks written in Java and other languages targetting
  > the JVM."

### External version check (not a chapter claim unless stated)
- Maven Central `org.openjdk.jmh:jmh-core` metadata latest/release = `1.37` on
  2026-12-22 (metadata fetch). Not used as a version claim in the chapter.
- Local JDK 25: Temurin 25.0.5.1+2. `jfr`, `jcmd`, `java` command outputs and
  generated `.jfc` files inspected locally on 2026-12-22.

## Books (tier 2)

### efd0c851797f: *Java Performance*, 2nd Edition (Scott Oaks, 2020)
- Locators use printed page numbers. PDF page = printed page + 16.
- Ch. 2, p. 16 (PDF 32):
  > Benchmarks typically include a warm-up period because "Java code is interpreted
  > the first few times it is executed" and gets faster. In the Fibonacci example, the
  > loop result `l` is never read, so "the compiler is free to skip its calculation
  > altogether"; warmup does not guarantee the measured work happens.
- Ch. 2, p. 19 (PDF 35):
  > "Microbenchmark code may behave differently in production." Profile feedback
  > depends on call frequency, stack depth, argument types, etc., so the compiler may
  > optimize a microbenchmark differently. A microbenchmark that allocates many
  > short-lived objects can look fast in a single-threaded test yet promote objects to
  > the old generation under concurrent server load, causing expensive full GCs.
- Ch. 2, pp. 37–38 (PDF 53–54):
  > JMH "is a set of classes that supply a framework for writing benchmarks"; it
  > advertises nano/micro/milli/macro benchmarks. JMH example uses `@Benchmark` and a
  > `Blackhole` (`bh.consume(t)`) so the compiler cannot eliminate unused work.
- Ch. 3, pp. 65–66 (PDF 81–82):
  > Sampling error: if the timer fires only while a thread is in method B, the profile
  > charges time to B although A ran too. Larger sampling periods and shorter sampling
  > intervals trade accuracy against overhead. Safepoint bias: in many Java profilers
  > stacks can be sampled only at safepoints, so profiles can overcharge code that
  > reaches safepoints. `AsyncGetCallTrace` (public in Java 8) lets async profilers
  > collect stacks without waiting for a safepoint, though sampling error remains.
- Ch. 3, pp. 74–75, 78–79 (PDF 90–91, 94–95):
  > JFR is a lightweight JVM feature for recording events; enabled events are stored in
  > a circular buffer and can be viewed live or from a saved file; JFR became open
  > source in JDK 11. With the low-overhead default configuration, JFR profiling has a
  > low sampling frequency and profiles are less accurate than more intrusive sampling
  > (the book's 2020 observation; JDK 25 adds JEP 518/509 changes).
- Ch. 4, pp. 93–94 (PDF 109–110):
  > C1 (client compiler) begins compiling sooner; C2 (server compiler) waits for more
  > knowledge and can produce faster code. Tiered compilation starts with C1 and
  > switches to C2 when code gets hot; `-XX:-TieredCompilation` disables it.
- Ch. 4, p. 97 (PDF 113):
  > With `-XX:+PrintCompilation`, the JVM prints a line each time a method (or loop)
  > is compiled, including time stamp, compilation ID, attributes, tiered level, method
  > name, size, and deoptimization info.
- Ch. 4, pp. 101–102 (PDF 117–118):
  > Typical compiled path is tier 0 (interpreter) → tier 3 (full C1) → tier 4 (C2);
  > code can also pass through tiers 1/2. Deoptimization occurs when speculative
  > assumptions are invalidated (for example, a new implementation type is used) or as
  > a tiered-compilation implementation detail; code is marked "made not entrant" and
  > later "made zombie".

### cfe330715204: *Troubleshooting Java*, 2nd Edition (Laurențiu Spilcă, 2026)
- Locators use printed page numbers. PDF page = printed page + 24.
- Ch. 6, pp. 131–134 (PDF 155–158):
  > Profiling approach has two steps: (1) sampling to determine what code executes and
  > where to look in detail, (2) profiling (instrumentation) to get more detail about
  > specific pieces of code. Sometimes sampling alone is enough. "When investigating a
  > slowness problem in an unknown codebase, using a profiler should be your first
  > choice." Sampling shows active threads, stack traces, and approximate execution
  > time; CPU sampling can identify which methods share execution time.
- Ch. 6, pp. 139–142 (PDF 163–166):
  > Profiling (instrumentation) is more resource-consuming than sampling. Do not
  > profile an entire codebase; start with sampling and then filter instrumentation to
  > the packages/classes likely involved. VisualVM instrumentation reports invocation
  > count and time; the book's example restricts interception to `com.example.**` and
  > `feign.**`, showing a method called once taking about 5 seconds (count not the
  > issue).

### 15dd5dc4a205: *Optimizing Cloud Native Java*, 2nd Edition (Benjamin J. Evans & James Gough, 2024)
- Locators use printed page numbers. PDF page = printed page + 24.
- Ch. 12, p. 310 (PDF 334):
  > JFR and JMC came from BEA/JRockit and moved into OpenJDK: JFR is a low-level,
  > event-based performance data collection capability embedded in HotSpot with events
  > for OS, JVM, and JDK libraries; JMC is the graphical component / standalone
  > project. Teams can implement custom JFR events.
- Ch. 12, pp. 314–316 (PDF 338–340):
  > Execution profilers sample stack traces periodically. Sampling interval is a
  > trade-off: too frequent adds unacceptable overhead; too infrequent misses
  > important behavior. Sampling sees running code, not blocked/waiting time.
  > Safepoint bias can distort samples (e.g., loop-unrolled code with no safepoint for
  > the whole loop); `perf`, Async Profiler, and Honest Profiler are alternatives.
- Ch. 12, p. 319 (PDF 343):
  > Async Profiler uses the private `AsyncGetCallTrace` API inside HotSpot to reduce
  > safepoint bias and overhead; it works on OpenJDK-based HotSpot JVMs and depends on
  > `perf`/OS support where applicable. This is third-party tooling, not a JDK API.
- Ch. 12, p. 321 (PDF 345):
  > JFR ships as part of OpenJDK, intended for in-flight profiling in production. It
  > ships two profiles: Continuous/Default (`default.jfc`) designed for always-on but
  > less detail, and Profiling (`profile.jfc`) with more detail and higher runtime
  > overhead. Custom profiles are XML `.jfc` files.
- Ch. 12, pp. 323–324 (PDF 347–348):
  > `jfr print --events CPULoad,JavaMonitorEnter recording.jfr` prints selected events;
  > `jfr` can emit XML and JSON. `RecordingFile` can loop over a file:
  > `new RecordingFile(Path)`, `hasMoreEvents()`, `readEvent()`, then decode fields on
  > `RecordedEvent`.
- Ch. 12, p. 326 (PDF 350):
  > JFR ring-buffer `maxage` vs `maxsize`: `maxsize` caps disk/memory use but makes
  > look-back time unpredictable; `maxage` preserves a time window but event volume
  > depends on JVM activity and can overflow container memory or disk if unconstrained.
- Appendix A, pp. 433–434 (PDF 457–458):
  > Microbenchmarking is rarely useful: typical candidates are JDK/platform developers,
  > general-purpose library authors with broad use cases, and extremely
  > latency-sensitive code. Most applications get more from measuring representative
  > application behavior; "only the most extreme applications should use
  > microbenchmarks."
- Appendix A, pp. 435–438 (PDF 459–462):
  > JMH is the OpenJDK benchmarking harness built by JVM engineers to avoid
  > microbenchmark traps. Example shows `@Benchmark`; `@State` defines benchmark state;
  > blackholes (`Blackhole.consume`) prevent dead-code elimination and constant
  > folding, and volatile fields / pseudo-random state avoid over-optimization for
  > predictable patterns.

## Open questions / contradictions

- **Book era vs JDK 25.** *Java Performance* 2e (2020) describes JFR/async profiling
  before JEP 518 (JDK 25), JEP 509 (JDK 25), JEP 520 (JDK 25), and JEP 515 (JDK 25).
  Treat its JFR/async details as historical context; official JDK 25 JEPs and
  Javadocs govern current behavior. *Optimizing Cloud Native Java* 2e (2024) predates
  JDK 25's new JFR features as well.
- **Overhead numbers are targets, not guarantees.** JEP 328 aims for at most 1%
  overhead on SPECjbb2015 out of the box; JEP 349 says "less than 1% if possible"; JEP
  520 explicitly excludes timing/tracing from that goal. Do not present these as a
  guarantee for an arbitrary service.
- **Experimental event vs experimental JVM feature.** JEP 509 tags
  `jdk.CPUTimeSample` and `jdk.CPUTimeSamplesLost` with `@Experimental` but states they
  do **not** require `-XX:+UnlockExperimentalVMOptions`. The chapter must state both
  facts separately.
- **Sampling vs CPU time.** `jdk.ExecutionSample` is an execution/wall-clock sampling
  event; JEP 509 says CPU-time profiling is separate, Linux-only in JDK 25, and can be
  enabled simultaneously without affecting execution-time events.
- **Safepoint bias is reduced, not eliminated.** JEP 518 says cooperative sampling
  avoids risky stack-parsing heuristics and minimizes bias, but native-code threads
  use the existing approach and intrinsics can force the stack trace to show only the
  last Java frame.
- **JFR default vs profile configuration.** The Java 27 `java`/`jcmd` references name
  `default.jfc` (low overhead, continuous) and `profile.jfc` (more data, more overhead,
  short periods). JEP 509 states `profile.jfc` sets `jdk.CPUTimeSample` throttle to
  10ms while the event is not enabled by default. Local JDK 25 files confirm
  `jdk.CPUTimeSample` has `enabled=false` in both stock files (default.jfc throttle
  500/s; profile.jfc throttle 10ms). `jdk.MethodTiming` and `jdk.MethodTrace` are
  enabled in the stock files with empty filter controls, so no methods are instrumented
  until a filter (`method-timing`/`method-trace` or event `filter` setting) selects
  targets.
- **AOT cache workflow.** The chapter describes JEP 515's profile caching in the AOT
  cache introduced by JEP 483; it should not imply JEP 515 is AOT code compilation.
  The JEP says cached profiles still allow production profiling and JIT optimization.
- **JMC packaging.** JDK 25 Tool Specifications index lists `jfr` and `jcmd`, not
  `jmc`; the 2024 book says JMC was moved to a standalone project. The chapter should
  not claim JMC ships inside JDK 25.
- **Deterministic example scope.** The example verifies custom event production,
  `Recording.dump`/`RecordingFile.readAllEvents`, and `EventStream.openFile` while
  asserting no timing, sampling counts, or live-thread scheduling. Sampling events
  are documented in prose, not asserted in tests.

## Verified example observation (2026-12-22)

- Module: `code/java-jvm-performance-profiling/` (Gradle wrapper 9.9.4, Java 27
  toolchain, JUnit 6.1.3, `-Xlint:unchecked -Werror`, no preview flags).
- Files: `WorkloadEvent` (custom `jdk.jfr.Event` subclass named `atlas.Workload`) and
  `JfrWorkload` (`Recording`, `RecordingFile.readAllEvents`, `EventStream.openFile`
  with `onEvent`/`startAsync`/`close`); tests in `JfrWorkloadTest` (3 tests).
- Command: `(cd code/java-jvm-performance-profiling && ./gradlew build)` on Temurin
  25.0.5.1 -> BUILD SUCCESSFUL, 3 tests, 0 failures, 0 errors, 0 skipped.
- TDD sequence: test source written first and failed compilation because production
  classes did not exist; implementation added; build passed.
- Tests assert event registration/metadata, one recorded event's fields read via
  `RecordingFile`, and the same event delivered through `EventStream`; only a safety
  timeout guards the streaming test.

## 2026-12-23 latest-only revision

- Chapter updated to Java 27 pinned stack and current APIs only; checked against
  JEP 536 JFR in-process redaction, JEP 518 cooperative sampling, JEP 509 CPU-time profiling, JEP 520 method timing/tracing, JEP 515 AOT method profiles, JEP 349 streaming (official OpenJDK JEP pages, accessed 2026-12-23).
- Current capability table, checklist, sources, and code/toolchain updated for
  re-verification; lab builds and passes on Temurin 27.0.1.1.
