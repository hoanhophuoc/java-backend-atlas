# Phase 1 — Chapter 06 (JVM Memory Model and Garbage Collection) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Close the two stale count drifts, then research, draft, verify, and commit chapter `01-java-25-lts/06-jvm-memory-and-gc.md` with a runnable Java 25 example, following the same pipeline as chapters 01–05.

**Architecture:** Docs-as-code pipeline from `meta/authoring-protocol.md`: research packet with verbatim tier-1/tier-2 excerpts → chapter draft cited from the packet → Gradle module under `code/` → independent fresh-context verification → bookkeeping + gates → Conventional Commit. No chapter prose is written from memory.

**Tech Stack:** Markdown + YAML frontmatter, Python 3.14 scripts (`verify_kb.py`, `verify_sources.py`), `unittest`, Gradle wrapper 9.9.4, Java 25 (Temurin 25.0.5.1), JUnit Jupiter 6.1.3, Zensical 0.1.6, qmd 2.9.0.

**Spec:** `docs/superpowers/specs/2026-12-17-java-backend-bible-design.md`, `AGENTS.md`, `meta/authoring-protocol.md`.

## Global Constraints

- Repository content is English; chat with the owner is Vietnamese.
- `/home/phuochoan/BOOKS` and `/home/phuochoan/Downloads/Bookmark/bookmarks_organized.html` are read-only. Never upload books without explicit owner approval.
- Every version-sensitive or non-obvious claim needs an inline citation to a source id in `sources/registry/official-sources.yaml` (official first, then books, then bookmarks).
- Versions come from live official sources, not memory; record `verified_at` in `sources/registry/versions.yaml`.
- Code uses final Java 25 APIs only; any preview API must be explicitly flagged as preview and justified (prefer no preview flags).
- `status: verified` only after an independent fresh-context review; record it in `meta/verifications/06-jvm-memory-and-gc.md`.
- No timing- or load-dependent test assertions; tests must pass reliably on a slow or busy machine.
- Smallest complete change; no speculative abstraction (AGENTS.md rule 12).

## Review Focus

- Stale counts: live audit numbers are tracked in `meta/STATE.md` (2,111 anchors / 2,064 real + 47 suggested / 1,981 ok as of 2026-12-21); older counts are stale.
- GC and memory claims: collector availability, defaults, flags, and JEP status must match JDK 25 documentation, not JDK 21 material; book text from Java Performance 2e (Java 8/11 era) must be marked as such where it predates Java 25.
- Verified-example tests that depend on GC timing or heap size must be removed or made deterministic.
- `verify_kb.py` accepts a `verified` page only with non-null `verified_at`, citations, and valid source ids; check the exact rules before editing frontmatter.
- The qmd index embeds changed docs; after the chapter is added, run `npx qmd update` so search stays current (embeddings for the new doc can be added with `npx qmd embed`).

---

### Task 1: Sync stale bookmark counts and STATE headers

**Files:**
- Modify: `meta/STATE.md:1-12, 128-133`
- Modify: `audits/gaps/GAP_ANALYSIS.md:3-10, 96-120`
- Test: `python3 scripts/verify_sources.py`, `python3 scripts/verify_kb.py`

**Interfaces:**
- Consumes: `audits/bookmarks/BOOKMARKS_AUDIT.md` counts (2,111 anchors, 2,064 real + 47 suggested, architecture-cs 458, java-spring 217, link health 2,111 URLs / 1,981 ok).
- Produces: no API; consistent numbers across meta and audit docs.

- [ ] **Step 1: Confirm the live numbers** from `audits/bookmarks/BOOKMARKS_AUDIT.md` and `sources/bookmarks/link-status.jsonl` count (`wc -l`). Edit only numbers that differ.
- [ ] **Step 2: Edit `meta/STATE.md`**: change "94 videos remain IP-rate-limited" to "93"; update the snapshot header date to `2026-12-19` if all version rows' `verified_at` are <= 2026-12-19.
- [ ] **Step 3: Edit `audits/gaps/GAP_ANALYSIS.md`**: update the bookmark counts in the Evidence block, §3.3, and the verification queue row to 2,111 / 2,064 / 1,981 / 458, and note the Hindi deletion in the Updated line.
- [ ] **Step 4: Run gates**: `python3 scripts/verify_kb.py` → `errors: 0`; `python3 scripts/verify_sources.py` → `Registries valid`.
- [ ] **Step 5: Commit**: `git add meta/STATE.md audits/gaps/GAP_ANALYSIS.md && git commit -m "docs(audits): sync bookmark counts after Hindi removal"`.

### Task 2: Research packet for JVM memory and GC

**Files:**
- Create: `sources/excerpts/06-jvm-memory-and-gc.md`
- Modify (only if an official JEP/doc is missing): `sources/registry/official-sources.yaml`
- Test: `python3 scripts/verify_sources.py`

**Interfaces:**
- Consumes: `sources/registry/versions.yaml` (Java 25 row), `sources/registry/official-sources.yaml`, `sources/booktexts/<id>.md` for `Java Performance 2e`, `Troubleshooting Java 2e`, `Core Java Vol II 14e`, `Effective Java 3e` (locate by title with `npx qmd search "<book title> <topic>" -c booktexts`).
- Produces: `sources/excerpts/06-jvm-memory-and-gc.md` with `status: complete` and sections: Questions, Official sources (tier 1, verbatim excerpts + URL + accessed date + locator), Books (tier 2, printed page/chapter locators), Open questions.

- [ ] **Step 1: Re-check the Java 25 row** in `sources/registry/versions.yaml` against openjdk.org / Oracle release pages live; update `verified_at` only if re-verified today.
- [ ] **Step 2: Collect tier-1 excerpts** from JDK 25 sources: JVM memory areas and object layout (JEP for compact object headers in Java 25 if delivered — verify number/status live), GC collectors in JDK 25 (G1, ZGC default per JEP 474, Generational ZGC per JEP 439, Generational Shenandoah if delivered — verify each JEP live), the HotSpot GC Tuning Guide (`docs.oracle.com/en/java/javase/25/gctuning/`), `java.lang.ref` weak/soft/phantom reference contracts, `java.lang.management` memory/GC MXBeans, `-Xlog:gc*` flags, and `JEP` status (closed/delivered, release). Add any missing source ids to `official-sources.yaml`.
- [ ] **Step 3: Collect tier-2 book excerpts** with exact locators for heap/stack/metaspace layout, generational collectors, G1/ZGC, reference types, and GC tuning. Note edition publication year next to each book.
- [ ] **Step 4: Fill "Open questions / contradictions"** and set packet `status: complete`.
- [ ] **Step 5: Run gate**: `python3 scripts/verify_sources.py` → `Registries valid` (no new errors).

### Task 3: Draft chapter 06

**Files:**
- Modify: `book/01-java-25-lts/06-jvm-memory-and-gc.md` (replace outline body with full chapter; frontmatter `status: draft`, `verified_at: null`)

**Interfaces:**
- Consumes: every claim from `sources/excerpts/06-jvm-memory-and-gc.md`.
- Produces: chapter sections 1–12 per `meta/templates/chapter.md`, with a version-gate table, sources table, and changelog line `2026-12-19: research, verified example, draft`.

- [ ] **Step 1: Write the frontmatter** with source list (ids, tier, locator, URL) mirroring the packet, `prerequisites: [01.virtual-threads]` (or the closest earlier chapter), `tags: [jvm, gc, memory]`.
- [ ] **Step 2: Write sections 1–12** in the style of `book/01-java-25-lts/05-collections-streams-generics.md`; cite every version-sensitive claim with `(source id, locator)`; state clearly where book material describes pre-Java-25 behavior and where JDK 25 differs.
- [ ] **Step 3: Point section 9 to the verified module** from Task 4 once it exists; do not claim test counts before the build run.
- [ ] **Step 4: Run gate**: `python3 scripts/verify_kb.py` → `errors: 0` (draft is allowed).

### Task 4: Runnable example `code/java-jvm-memory-and-gc/`

**Files:**
- Create: `code/java-jvm-memory-and-gc/` (Gradle wrapper 9.9.4 copied from `code/java-collections-streams/`, `build.gradle.kts`, `settings.gradle.kts`)
- Create: `code/java-jvm-memory-and-gc/src/main/java/bible/java25/jvm/MemoryFacts.java`
- Create: `code/java-jvm-memory-and-gc/src/test/java/bible/java25/jvm/MemoryFactsTest.java`
- Modify: `meta/STATE.md` Gates block to add the new module once it passes

**Interfaces:**
- `MemoryFacts.garbageCollectorNames()` → `List<String>` of `GarbageCollectorMXBean` names on the running JVM (non-empty; each name non-blank)
- `MemoryFacts.heapSnapshot()` → `HeapSnapshot` record with `long usedHeap`, `long committedHeap`, `long maxHeap`; asserts `0 <= usedHeap <= maxHeap` or `maxHeap < 0` when undefined, `committedHeap > 0`
- `MemoryFacts.memoryPoolNames()` → `List<String>` of `MemoryPoolMXBean` names (contains at least one heap pool, e.g. an `"Eden"`/`"Old"`/`"G1"` substring — assert non-empty and that heap pools are a subset of all pools)
- Tests: `garbageCollectorNamesAreNonEmpty`, `heapSnapshotIsConsistent`, `memoryPoolsIncludeHeapAndNonHeap`, `objectLayoutProbeReportsUncompressedHeadersOrCompressedOop` (only a documented `Runtime.Version`/`ManagementFactory` fact — no timing, no forced GC)

- [ ] **Step 1: Copy wrapper** from `code/java-collections-streams/` (`gradlew`, `gradlew.bat`, `gradle/wrapper/`), set `rootProject.name = "java-jvm-memory-gc"`, Java 25 toolchain, JUnit 6.1.3, `options.release.set(25)`, no `--enable-preview`.
- [ ] **Step 2: Write failing test** `MemoryFactsTest` with the four tests above.
- [ ] **Step 3: Run**: `(cd code/java-jvm-memory-and-gc && ./gradlew test)` → FAIL (class missing).
- [ ] **Step 4: Implement `MemoryFacts`** using `java.lang.management.ManagementFactory` and `java.lang.Runtime` only (no new dependencies).
- [ ] **Step 5: Run**: `./gradlew build` → BUILD SUCCESSFUL, all tests pass.
- [ ] **Step 6: Update chapter §9** with the exact path, command, and test counts from the real output.

### Task 5: Independent verification and sign-off

**Files:**
- Create: `meta/verifications/06-jvm-memory-and-gc.md` (from `meta/templates/verification.md`)
- Modify: `book/01-java-25-lts/06-jvm-memory-and-gc.md` (fix findings; then `status: verified`, `verified_at: "2026-12-19"`)

**Interfaces:**
- Consumes: packet + chapter + code module + `sources/registry/versions.yaml`.
- Produces: verification record with claims table, version-specific checks, code checks, findings list, and verdict.

- [ ] **Step 1: Dispatch a fresh-context reviewer** (separate context, no drafting history) with the packet, chapter, code, and live official doc URLs. It must check every claim against tier-1 text, verify JEP numbers/status, check collector defaults, and run `./gradlew build` itself.
- [ ] **Step 2: Fix every blocking finding** in chapter/packet/code; record each finding in the verification record.
- [ ] **Step 3: Only after a `pass` verdict**, set `status: verified` and `verified_at: "2026-12-19"`.

### Task 6: Bookkeeping, gates, commit

**Files:**
- Modify: `meta/coverage-matrix.md`, `book/01-java-25-lts/README.md`, `meta/STATE.md`, `meta/sessions/2026-12-19-phase-1-java25.md`
- Modify: `meta/sessions/NEXT-SESSION.md` (resume prompt for chapter 07 `01-java-25-lts/07-jvm-performance-profiling.md`)

**Interfaces:**
- Consumes: verification record, build output, gate output.
- Produces: all status docs consistent at 7 verified / 79 outline.

- [ ] **Step 1: Update bookkeeping** (chapter status row, sources column, STATE counts 7 verified / 79 outline, changelog).
- [ ] **Step 2: Run all gates**:
  `python3 scripts/verify_kb.py` → `7 verified, 79 outline, errors: 0`;
  `python3 scripts/verify_sources.py` → valid;
  `python3 -m unittest discover -s tests` → OK;
  `(cd code/java-jvm-memory-and-gc && ./gradlew build)` → SUCCESS;
  `.venv/bin/zensical build` → `No issues found`.
- [ ] **Step 3: Update qmd**: `npx qmd update && npx qmd search "garbage collection" -n 3`.
- [ ] **Step 4: Commit**: `git add book/01-java-25-lts/06-jvm-memory-and-gc.md sources/excerpts/06-jvm-memory-and-gc.md meta/verifications/06-jvm-memory-and-gc.md code/java-jvm-memory-and-gc meta/coverage-matrix.md meta/STATE.md meta/sessions/ book/01-java-25-lts/README.md sources/registry/official-sources.yaml && git commit -m "feat(java-25): verify JVM memory and garbage collection chapter"`.

## Subsequent roadmap (not in this plan)

1. Chapter `01-java-25-lts/07-jvm-performance-profiling.md`, then volume 02 chapter 2 (`02.ioc-container-and-beans`) and the rest of volume 02 (6 outline chapters).
2. Continue volume-by-volume through the 16 volumes (79 outline chapters after this plan).
3. Optional backlog, only with owner approval: retry 93 IP-rate-limited YouTube captions (accept only `en`, `en-US`, `vi`; skip Hindi); refresh bookmark link health for the 2,111 anchors (done 2026-12-21: 1,981 ok, 130 non-OK); dead 404 ID 312 and broken IDs 531, 600, 1164, 1637 were removed via `deletions.csv`.
