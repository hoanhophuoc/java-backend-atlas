# 2026-12-23 — Data Stores Volume 04 Batch

## Scope

Converted all six Volume 04 Data Stores outlines to verified, latest-only chapters for Java 27 / Spring Boot 4.2.1 / PostgreSQL 19.0 / Redis 8.12.2 / MongoDB 9.0.9.

## Changes

- Packets: `sources/excerpts/04-postgresql-19-essentials.md`, `04-postgresql-indexing-and-explain.md`, `04-postgresql-mvcc-and-vacuum.md`, `04-redis-8-caching-patterns.md`, `04-mongodb-9-essentials.md`, `04-sql-vs-nosql-decision-guide.md`.
- Chapters: `book/04-data-stores/01`–`06`, all `status: verified` with `verified_at: 2026-12-23`.
- Lab: `code/java-data-stores/` — Spring Boot 4.2.1, Java 27 toolchain, `spring-boot-starter-jdbc`, `spring-boot-starter-data-redis`, `mongodb-driver-sync:5.17.0`, Testcontainers 2.0.5, JUnit 6.1.3; 21 tests on `postgres:19.0-alpine`, `redis:8.12.2-alpine`, and `mongo:9.0.9` replica set.
- Independent verifier: fresh `researcher-web` source check; fixes applied for `BEGIN`/`ROLLBACK` scope, freeze-age settings, Redis eviction policy list/1.25x wording, MongoDB validation/TTL/read-concern/bulk semantics.
- Verification records: `meta/verifications/04-*.md` (6 pass).
- Bookkeeping: volume README/index, coverage matrix, book index, STATE, NEXT-SESSION.

## Gates

- `python3 scripts/verify_kb.py` — 85 pages, 28 verified / 57 outline, 0 errors.
- `python3 scripts/verify_sources.py` — 171 official sources valid.
- `python3 -m unittest discover -s tests -v` — 70 tests OK.
- `.venv/bin/zensical build` — OK.
- `cd code/java-data-stores && ./gradlew --no-daemon test build` — 21 tests, 0 failures.
- All 15 labs: 184 tests total.
- `git diff --check` — OK.

## Next

Continue with remaining 57 outlines, starting with Volume 05 Messaging & EDA or Volume 06 API Design.
