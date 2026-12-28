# Session: Volume 15 Career lab cuts (2026-12-28)

## Scope

Apply the remaining review cuts: remove test-only helpers and unused Spring starters/actuator
config, update tests and docs, run gates, and commit locally without pushing.

## Changes

- Removed test-only helpers: `CareerLevel.next`, `BragDoc.weakestCompetencies`, and
  `CapacityEstimator.formatGiB`.
- Removed the matching tests: `levelProgressionReachesStaffAndCapsAtStaff`,
  `bragDocListsWeakCompetencies`, and `formatsStorageUnits`.
- Removed unused Spring dependencies (`spring-boot-starter-webmvc`, `spring-boot-starter-actuator`,
  `spring-boot-starter-validation`, `spring-boot-starter-webmvc-test`) from the catalog and build.
  The lab now uses the base `spring-boot-starter` plus `spring-boot-starter-test`.
- Removed the unused actuator `management` block from `application.yml`.
- Updated counts and test descriptions in chapters, packets, verification records, artifacts,
  `README.md`, `meta/STATE.md`, `meta/coverage-matrix.md`, and `NEXT-SESSION.md`.
- The Career lab now runs 44 tests (638 tests across all 26 labs).

## Observed gates

- `python3 scripts/verify_kb.py` — 85 chapters, 85 verified / 0 outline, 0 errors.
- `python3 scripts/verify_sources.py` — 55 version rows, 493 official sources.
- `python3 -m unittest discover -s tests -v` — 70 tests OK.
- `.venv/bin/zensical build` — OK.
- `(cd code/java-career && ./gradlew --no-daemon clean test build)` — 44 tests, 0 failures.
- `git diff --check` — clean.
