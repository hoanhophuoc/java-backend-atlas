# Session: Rename to Java Backend Atlas, official-docs pipeline, curriculum proposal (2026-12-28)

## Scope

1. Apply owner decisions Q8–Q11: rename the book to **Java Backend Atlas**, remove
   every "old-name" reference, rename the GitHub repo and remote, skip Graphify/RTK/Context
   Mode, and keep the custom docs pipeline + qmd.
2. Build a reusable official-docs fetch/extract/query pipeline with tests.
3. Update the style guide and authoring protocol for the new book standard
   (≥10 official sources, book voice, ≥10k/≥6k words, diagrams only when useful,
   upgrade rollout).
4. Inventory all 85 chapters and research what hyperscale production and a full-stack
   React 19.3.1 + Java 27 project need; write a curriculum proposal.

## Changes

- **Rename:** global text replacement across tracked files (`the old book title` →
  `Java Backend Atlas`, `the old slug` → `java-backend-atlas`, the old name → `atlas`),
  `learning-java-spring-boot-backend` → `java-backend-atlas`.
  Renamed `book/00-orientation/01-how-to-use-this-old-name.md` →
  `01-how-to-use-this-atlas.md`, `sources/excerpts/00-how-to-use-this-old-name.md`,
  `meta/verifications/00-how-to-use-this-old-name.md` (check), `.vale` vocab dir,
  Java package legacy package paths → `atlas.*` in all 26 labs (512 file renames via `git mv`).
  Three Java files under `java-build-delivery/.../builddelivery/build/` were ignored by
  the global gitignore `build/` rule; moved them to the Atlas path and force-added them.
  Fixed `spring-boot-4-2-overview` main class file name to `AtlasApplication.java`.
  `gh repo rename java-backend-atlas`; `origin` set to
  `git@github.com:hoanhophuoc/java-backend-atlas.git`. Local folder name unchanged.
- **Site:** `zensical.toml` site name and description updated to Java 27 + Spring Boot
  4.2.1. Zensical already enables the `mermaid` superfence by default (no extra config).
- **Pipeline:** new `scripts/official_docs.py` with subcommands `fetch`, `sections`,
  `search`, `read`; caches pages under `sources/official-cache/` (gitignored), converts
  HTML to heading-aware text, prints bounded output with line numbers. New
  `tests/test_official_docs.py` (9 tests, no network). Live smoke test:
  `fetch openjdk-jdk27` returned 227 lines with sections.
- **Rules:** `meta/style-guide.md` adds Book voice, Source depth (≥10 official sources per
  technical chapter; reference docs + API/Javadoc + release notes/JEP/spec), Mermaid
  guidance (only when it clarifies), new length targets (≥10,000 technical, ≥6,000
  conceptual, no hard cap, split at ~20,000). `meta/authoring-protocol.md` adds pipeline
  usage, ≥10 official source rule, verifier checks, and the "upgrading an existing
  verified chapter" workflow (pilot `02.ioc-container-and-beans`, volume order 00→15).
- **Curriculum review:** `audits/gaps/CURRICULUM_PROPOSAL_2026-12.md` — verdict on 85
  chapters, proposed new volumes 16 (Modern Frontend: React 19.3.1, TypeScript 7,
  Next.js 16.5), 17 (Hyperscale Systems Engineering), 18 (Platform, Cloud, and
  Operations), 19 (Flagship Project: HoldFast), additions for existing volumes, revised
  map (85 → 146 chapters), version-pin candidates, work order, and open decisions.

## Observed gates

- `python3 scripts/verify_kb.py` — 85 chapters, 85 verified, 0 errors.
- `python3 scripts/verify_sources.py` — 55 version rows, 493 official sources.
- `python3 -m unittest discover -s tests` — 79 tests OK.
- `.venv/bin/zensical build` — OK.
- All 26 labs `./gradlew build` — PASS after rename (25 in batch, then
  `spring-boot-4-2-overview` after the file-name fix).
- `npx qmd update` — collections updated; notes 211 hashes need embeddings later.
- `git diff --check` — clean.

## Not done yet

- Pilot chapter rewrite (`02.ioc-container-and-beans`) to the new standard.
- Approval of the new VOLUMES 16–19 and work order.
- qmd embeddings refresh.
