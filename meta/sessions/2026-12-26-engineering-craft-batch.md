# Session: Volume 14 Engineering Craft batch (2026-12-26)

## Scope

Promoted all five outlines in `book/14-engineering-craft/` to `verified` on Java 27 /
Spring Boot 4.2.1 / Gradle 9.9.4 with one shared lab, five research packets, fresh-context
verification, and local commit (no push).

## Deliverables

- Chapters: `01-code-quality-and-sonarqube.md` through `05-dependency-and-security-hygiene.md`.
- Packets: `sources/excerpts/14-code-quality-and-sonarqube.md`,
  `14-code-review-and-git-workflow.md`, `14-technical-writing-and-adrs.md`,
  `14-refactoring-brownfield-codebases.md`, `14-dependency-and-security-hygiene.md`.
- Verification records: `meta/verifications/14-01-*.md` through `14-05-*.md`; five fresh-context
  `researcher-web` verifiers returned PASS with minor precision fixes applied.
- Lab: `code/java-engineering-craft/` — Java 27, Gradle 9.9.4, Spring Boot 4.2.1; 51 tests,
  0 failures; artifacts under `quality/`, `review/`, `docs/`, `refactor/`, `dependencies/`.
  Test classes: `QualityGateTest` (8), `SuppressionAndSonarConfigTest` (5),
  `ReviewAndGitWorkflowTest` (9), `DocsAndAdrTest` (8), `RefactorCharacterizationTest` (8),
  `DependencyHygieneTest` (7), `CraftArtifactsTest` (5), `CraftApplicationTest` (1).
- Registry: added 3 version rows (`sonarqube` 2026.6, `conventional-commits` 1.0.0,
  `madr` 4.0.0; total 55) and 32 official sources (total 476).
- Bookkeeping: `book/index.md` 81 verified / 4 outline; `book/14-engineering-craft/README.md`
  and `index.md` updated; `meta/coverage-matrix.md` Volume 14 rows verified; `meta/STATE.md`,
  `README.md`, `meta/sessions/NEXT-SESSION.md` updated.

## Verification notes

- Verifier findings applied: split fudge-factor citation and hotspot phase-out nuance (ch. 1);
  corrected protected-branches URL and tests-in-same-CL citation (ch. 2); corrected tech-writing
  quote URL, MADR `docs/decisions/` layout, and markdownlint wording (ch. 3); attributed seam
  definition to Feathers, clarified BOM imports/`@SpringBootTest`, and documented exact pricing
  rounding/matrix sets (ch. 4); added Trivy CycloneDX XML caveat and SLSA Source track (ch. 5).
- Lab is offline: no live SonarQube, NVD/OSV, Trivy, Syft, or GitHub calls; triage inputs and
  verification metadata example are explicitly labeled illustrative.

## Observed gates

- `python3 scripts/verify_kb.py` — 85 chapters, 81 verified / 4 outline, 0 errors.
- `python3 scripts/verify_sources.py` — 55 version rows, 476 official sources valid.
- `python3 -m unittest discover -s tests -v` — 70 tests OK.
- `.venv/bin/zensical build` — OK.
- `(cd code/java-engineering-craft && ./gradlew --no-daemon clean test build)` — 51 tests, 0 failures.
- `git diff --check` — clean.
