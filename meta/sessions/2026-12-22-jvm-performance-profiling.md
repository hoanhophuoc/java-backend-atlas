# Session 2026-12-22 — Chapter 07 JVM Performance and Profiling

## Done

- Authored and independently verified `book/01-java-25-lts/07-jvm-performance-profiling.md`
  (`01.jvm-performance-profiling`, senior, `java=25`):
  - Research packet `sources/excerpts/07-jvm-performance-profiling.md` built from
    live official JDK 25 JEPs/API/man pages and three in-scope books (Java
    Performance 2e, Troubleshooting Java 2e, Optimizing Cloud Native Java 2e).
  - Coverage: JIT warmup/tiered compilation/deoptimization, sampling and
    safepoint bias, JFR architecture and APIs (`jdk.jfr` / `jdk.jfr.consumer`),
    JDK 25 changes (JEP 518 cooperative sampling, JEP 509 Linux CPU-time
    profiling, JEP 520 method timing/tracing, JEP 515 AOT method profiles, JEP
    483 AOT cache), JDK 25 `jfr`/`jcmd`/`java` tooling, alternatives/trade-offs,
    decision guide, production checklist, pitfalls, self-check, sources, changelog.
  - Added 7 official sources to `sources/registry/official-sources.yaml`:
    `openjdk-jep328`, `openjdk-jep349`, `openjdk-jep483`, `jdk25-jfr-man`,
    `jdk25-jcmd-man`, `jdk25-tools-index`, `openjdk-jmh` (79 -> 86 tier-1
    sources).
- Built verified example `code/java-jvm-performance-profiling/` via TDD:
  - `WorkloadEvent` custom `jdk.jfr.Event` (`@Name("atlas.Workload")`) and
    `JfrWorkload` (`Recording`, `RecordingFile.readAllEvents`,
    `EventStream.openFile`/`onEvent`/`startAsync`/`close`).
  - `JfrWorkloadTest` 3 tests; tests written first and confirmed failing to
    compile, then implementation passed. Deterministic assertions only (custom
    event metadata, round-trip file read, stream delivery); 10-second wait is
    only a hang guard.
  - `(cd code/java-jvm-performance-profiling && ./gradlew build)` -> BUILD
    SUCCESSFUL, 3 tests, 0 failures/errors, Temurin 25.0.5.1+2-LTS.
- Independent fresh-context reviewer subagent read live official pages, checked
  extracted book pages with printed-page offsets, inspected code and ran
  `./gradlew build --rerun-tasks`: PASS, no blocking/important findings.
  Recorded in `meta/verifications/07-jvm-performance-profiling.md`; chapter set
  to `status: verified`, `verified_at: "2026-12-22"`.
- Bookkeeping: updated `meta/coverage-matrix.md` row 7, volume 01 `README.md`,
  `meta/STATE.md` (8 verified / 78 outline, registries 86 official sources, code
  list and gates), `meta/sessions/NEXT-SESSION.md`.

## Verification

- `python3 scripts/verify_kb.py` — 86 chapters | statuses: 8 verified, 78 outline | errors: 0.
- `python3 scripts/verify_sources.py` — 22 version rows, 86 official sources.
- `python3 -m unittest discover -s tests -v` — 69 tests, OK.
- `.venv/bin/zensical build` — pass, no issues.
- `(cd code/java-jvm-performance-profiling && ./gradlew build --console=plain)` — BUILD
  SUCCESSFUL, 3 tests pass.
- `git diff --check` — clean.
- Chapter URLs HTTP-checked 200.

## Open / notes

- Next chapter: `book/02-spring-boot-4-2/02-ioc-container-and-beans.md`
  (`02.ioc-container-and-beans`), then the rest of volume 02 and remaining volumes.
- Bookmark backlog: 47 `_Review/Suggested` remain; a raw
  `Projects/Bookmark/bookmarks_12_22_26.html` export appeared 2026-12-22 08:46
  and has not been processed. Curated `bookmarks_organized.html` was unchanged
  from 2026-12-21 during this chapter session.
- Branch `phase-0-foundation`; local commit only, no push.
