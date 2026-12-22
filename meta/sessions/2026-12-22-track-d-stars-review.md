# Session 2026-12-22 — Track D Step 2 Stars Review

## Done

- Completed the read-only manual review of the 2026-12-20 GitHub star snapshot
  (`sources/stars/starred.json`, 2,381 repos; gitignored) and wrote the hand-authored
  overlay `audits/stars/subjective-review.json` (`reviewed_at: 2026-12-22`):
  - **4 fork flags → kept** (verified via `gh api`): `google/dagger` (parent
    `square/dagger` archived, 7,260 stars, last push 2021-08-26), `pizlonator/fil-c`
    (author's canonical project, fork of `llvm/llvm-project`), `spf13/pflag` (parent
    `ogier/pflag` dormant, 553 stars, last push 2020-10-25), `jgrapht/jgrapht`
    (parent `lingeringsocket/jgrapht`, 10 stars).
  - **30 stale/archived review candidates:** 10 `unstar`, 20 kept.
  - **11 `other`-category repos:** all kept; 10 newly recorded (css-modules already in
    the review list); no category reclassification needed.
  - **36 duplicate-name groups:** all documented; 35 are distinct projects, only
    `free-for-dev` is a real copy (`jixserver/free-for-dev`, commits 2016-2017, stale
    since 2024-08-15, vs canonical `ripienaar/free-for-dev`, 146k stars, active).
- 10 proposed unstar (owner approval required; nothing unstarred):
  - Archived/superseded tools (8): `localstack/localstack` (archived; consolidated into
    unified image), `pocketbase/pocketbase` (archived 2026-10-26; moved to
    ganigeorgiev.com/pocketbase, no GitHub mirror), `FlowiseAI/Flowise` (archived;
    project wound down, flowiseai.com/sunset), `p-e-w/heretic` (archived 2026-11-28
    after maintainer farewell #601), `esengine/DeepSeek-Reasonix` (archived 2026-11-12;
    maintenance ended, final v2.61.0), `hashicorp/boundary` (archived 2026-10-09;
    Community Edition deprecated, no security patches), `linkedin/rest.li` (archived
    2026-07-22; deprecated, moved to gRPC), `docker/mcp-gateway` (archived 2026-12-17;
    frozen v0.44.3, no successor).
  - Stale copy (1): `jixserver/free-for-dev`.
  - Abandoned tool (1): `TestFX/TestFX` (stale since 2024-02-12, no release since
    v4.0.17 2023-08, 160 open issues).
- Kept references on purpose: `DopplerHQ/awesome-interview-questions` (archived 2024
  but classic interview-list index) and 19 stale timelines references (cheatsheets,
  awesome lists, DDD sample, 1brc, groupcache, LearnOpenGL, go-patterns, etc.).
- Extended `scripts/audit_stars.py` with `load_subjective()` / `apply_review()` and
  `--subjective`; it merges the overlay into `audits/stars/unstar-proposal.json` / `.md`
  and reports manual review counts in `STARS_AUDIT.md`, so re-running the audit
  preserves subjective verdicts. Proposal JSON now has `proposed_unstar` (10), `keep`
  (34), `unresolved` (0), `duplicate_groups` (36) with `approved: false` unchanged.
- Added 3 tests in `tests/test_audit_stars.py` (merge behavior, overlay validation,
  committed review/proposal consistency); updated `meta/star-guidelines.md`,
  `meta/STATE.md`, `meta/sessions/NEXT-SESSION.md`.

## Verification

- `python3 scripts/audit_stars.py` — 2,381 repos, 21 categories, proposed unstar 10,
  kept 34, unresolved 0; only `audits/stars/` outputs changed (+ script/tests).
- `python3 -m unittest discover -s tests -v` — 69 tests, OK.
- `python3 scripts/verify_kb.py` — passed.
- `python3 scripts/verify_sources.py` — passed.
- `.venv/bin/zensical build` — passed.
- Archive/ownership checks via read-only `gh api` and web search on 2026-12-21/22;
  no GitHub star state changed.

## Open / notes

- Owner must review `audits/stars/unstar-proposal.md` and approve a manifest before any
  unstar action; `approved` stays `false`.
- Next tasks in order: refresh the 7 verified chapters to Boot 4.2.1 / Framework 7.1.1,
  then write chapter 07 (`01.jvm-performance-profiling`), then bookmark `_Review/Suggested`
  backlog.
- Branch `phase-0-foundation`; local commit only, no push.
