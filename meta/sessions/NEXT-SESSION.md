# Next Session — Resume Prompt

Current state: **85 verified / 0 outline chapters, 26 labs, 638 lab tests,
55 version rows, 493 official sources, 79 script tests**. The repo and book are
renamed to **Java Backend Atlas** (`java-backend-atlas`); local folder path is
unchanged. Record of the rename, pipeline, and style updates:
`meta/sessions/2026-12-28-rename-pipeline-curriculum.md`.

You are working in `/home/phuochoan/Projects/Learning-Java-Spring Boot-Backend`
on branch `phase-0-foundation`, after a clean local commit. Raw Chrome exports and
`/home/phuochoan/BOOKS` are read-only. Chat in Vietnamese; repo files in English.
Do not push unless the owner asks.

Agreed standard (`meta/style-guide.md`, `meta/authoring-protocol.md`): technical
chapters ≥10,000 words with ≥10 tier-1 official sources (reference docs, API/Javadoc,
release notes/JEP/spec); conceptual/craft/career chapters ≥6,000 words; book voice with
a running example; Mermaid only where it clarifies; official docs fetched with
`python3 scripts/official_docs.py fetch|sections|search|read <source-id>` (cache in
gitignored `sources/official-cache/`). No Graphify/RTK/Context Mode.

Q12–Q15 approved (`ok`). The owner requires a full roadmap reorder before any
rewrite. Proposal: `audits/gaps/ROADMAP_REORGANIZATION_2026-12.md` (revision 2: 21 volumes,
153 chapters, see `meta/sessions/2026-12-28-roadmap-reorganization.md`). It adds a
new volume 05 SQL and Relational Data Modeling and moves PostgreSQL before JPA.

Tasks this session, in order:
1. Check the owner's approval of the new 21-volume/153-chapter order, the new SQL
   volume 05, the data reorder, and the two structural moves (Gradle chapter →
   volume 02; `02.06` testing slices merges into `08 Testing`), roadmap §9.
2. After approval: structural renumber commit (pure move, no content rewrite; keep
   all 85 chapters `verified`, keep labs in `code/`, update ids, links, excerpts,
   verifications, READMEs, coverage matrix, index, learning paths; gates green).
3. Pilot rewrite of the IoC chapter (now volume 03, `03-ioc-container-and-beans`) to
   the new standard: refresh packet with the official-docs pipeline (≥10 official
   sources incl. reference, Javadoc, release notes), rewrite in book voice with a
   running example and Mermaid only where it helps, keep
   `code/java-ioc-container-and-beans/` green, mark `draft`, run an independent
   verifier, then set `verified`.
4. Then rewrite existing chapters in the new volume order (00 → 20), one scoped
   batch per session, placing new chapters inside their new volumes and applying the
   §3 additions of the curriculum proposal as each volume is rewritten. Keep labs
   passing; update `meta/coverage-matrix.md`, `meta/STATE.md`, session log,
   NEXT-SESSION.
5. Optional: `npx qmd embed` to refresh embeddings; the raw Chrome export
   `bookmarks_12_28_26.html` is still unsynced and needs owner direction first.

Gates: `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`,
`python3 -m unittest discover -s tests -v`, `.venv/bin/zensical build`, affected
`./gradlew --no-daemon test build`, `git diff --check`.

Never modify `/home/phuochoan/BOOKS` or the raw Chrome bookmark exports.
Never unstar without owner approval of a manifest.
