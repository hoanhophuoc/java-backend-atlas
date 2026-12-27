# Session: Volume 15 Career batch (2026-12-26)

## Scope

Promoted all four outlines in `book/15-career/` to `verified` on Java 27 /
Spring Boot 4.2.1 / Gradle 9.9.4 with one shared lab, four research packets,
fresh-context verification, and local commit (no push).

## Deliverables

- Chapters: `01-engineering-levels.md` through `04-continuous-learning.md`.
- Packets: `sources/excerpts/15-engineering-levels.md`,
  `15-system-design-interviews.md`, `15-portfolio-and-communication.md`,
  `15-continuous-learning.md`.
- Verification records: `meta/verifications/15-01-*.md` through `15-04-*.md`; four
  fresh-context `researcher-web` verifiers returned PASS with minor precision fixes applied.
- Lab: `code/java-career/` — Java 27, Gradle 9.9.4, Spring Boot 4.2.1; 47 tests,
  0 failures; artifacts under `levels/`, `interview/`, `portfolio/`, `learning/`.
  Test classes: `CareerLevelsTest` (11), `SystemDesignInterviewTest` (10),
  `PortfolioAndCommunicationTest` (10), `ContinuousLearningTest` (10),
  `CareerArtifactsTest` (5), `CareerApplicationTest` (1).
- Registry: added 17 official sources (total 493 tier-1 sources); no new version rows
  needed (55 rows; Java 27, Gradle 9.9.4, Spring Boot 4.2.1, PostgreSQL 19.0,
  Kafka 4.4.0 reused).
- Bookkeeping: `book/index.md` 85 verified / 0 outline; `book/15-career/README.md`
  and `index.md` updated; `meta/coverage-matrix.md` Volume 15 rows verified;
  `meta/STATE.md`, `README.md`, `meta/sessions/NEXT-SESSION.md` updated.

## Verification notes

- Verifier findings applied: clarified QPS split/headroom baseline and fixed 5,099.0 GiB
  rounding (ch. 2, cheat sheet, packet); removed KRaft-only from Kafka 4.4 table/packet
  wording because the 4.4 announcement does not state it; corrected Spring Boot 4.2 wiki
  page title and GitLab learner-outcome wording in packet; noted GitLab matrix also lists
  Senior Staff/department pages and handbook prose is a summary.
- Lab is offline: no live HR system, ATS, LMS, GitHub API, Kafka/PostgreSQL cluster, or
  release feed call; artifacts and policy models are deterministic teaching checks.

## Observed gates

- `python3 scripts/verify_kb.py` — 85 chapters, 85 verified / 0 outline, 0 errors.
- `python3 scripts/verify_sources.py` — 55 version rows, 493 official sources valid.
- `python3 -m unittest discover -s tests -v` — 70 tests OK.
- `.venv/bin/zensical build` — OK.
- `(cd code/java-career && ./gradlew --no-daemon clean test build)` — 47 tests, 0 failures.
- `git diff --check` — clean.
