# Session: Volume 15 Career review fixes (2026-12-28)

## Scope

Apply the review findings to commit `5c7d30d`: correct the artifact count, replace
free-text evidence scope with an enum, remove the duplicate scorecard rule, and add
artifact-level validation and public-artifact hygiene checks.

## Changes

- Corrected `code/java-career/portfolio/demo-outline.md` from 22 to 19 Markdown artifacts;
  `CareerArtifactsTest` now checks the exact 19-file artifact set and count in prose.
- Added `Scope` enum (`TASK`, `FEATURE`, `SYSTEM`, `TEAM`, `CROSS_TEAM`, `ORG`);
  `EvidenceItem` uses it, `PromotionPacket` uses scope rank, and the chapter, brag doc,
  1:1 template, and tests use the enum model.
- Removed the redundant `HIRE && POOR` rule from `ScorecardValidator`; the existing
  `POOR` rule already covers it. The test now expects one finding.
- Added `EvidenceLinks` for shared HTTPS/repository artifact link validation.
- Extended `PortfolioValidator` with public `hygieneFindings` and secret patterns for
  GitHub tokens and colon/JSON-style assignments; `CareerArtifactsTest` scans all 19
  public Markdown artifacts for secrets and placeholders.
- Added artifact-level validator runs in `CareerArtifactsTest` for the brag doc, worked
  scorecard, case study, impact stories, demo outline, 90-day plan, weekly retro, and
  release watch. The new checks caught and fixed a multi-line results check in
  `CaseStudyValidator`.
- Test count remains 47.

## Observed gates

- `python3 scripts/verify_kb.py` — 85 chapters, 85 verified / 0 outline, 0 errors.
- `python3 scripts/verify_sources.py` — 55 version rows, 493 official sources.
- `python3 -m unittest discover -s tests -v` — 70 tests OK.
- `.venv/bin/zensical build` — OK.
- `(cd code/java-career && ./gradlew --no-daemon clean test build)` — 47 tests, 0 failures.
- `git diff --check` — clean.
