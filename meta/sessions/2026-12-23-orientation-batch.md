# 2026-12-23 — Delete migration outline, purge old content, author orientation batch

Owner follow-up: delete the Boot 3-to-4 migration outline completely, remove remaining
old-related wording, and convert outlines into verified chapters.

## Done this batch

- Deleted `book/02-spring-boot-4-2/07-migration-spring-boot-3-to-4.md`; removed links
  from volume README/index, coverage matrix, STATE, and NEXT-SESSION. Book now has 85
  chapters (17 verified / 68 outline after orientation batch).
- Purged remaining old-version wording in live chapters/outlines/navigation (Spring
  Framework 6.1 reference, old auto-configuration wording, raw-types/legacy phrasing,
  "no longer" historical phrasing, "previously" wording).
- Authored and verified the 4 orientation chapters:
  - `00.how-to-use-this-bible` — page anatomy, status lifecycle, gates, lab walkthrough.
  - `00.learning-paths` — layered junior-to-staff paths, project ladder, study loop.
  - `00.backend-mental-models` — request lifecycle, layers, state ownership,
    concurrency, failure/observability, security boundaries.
  - `00.source-tiers-and-verification` — source tiers, packet entries, freshness,
    code evidence, independent verification, gates, worked G1 claim.
- Added packets `sources/excerpts/00-*.md` and verification records
  `meta/verifications/00-*.md`; updated orientation README and coverage matrix.

## Remaining

68 outline chapters remain to author to the deeper standard (each needs a packet,
current official/book sources, runnable lab if technical, independent verification, and
bookkeeping). The Boot 3-to-4 migration topic is deleted and must not return.
