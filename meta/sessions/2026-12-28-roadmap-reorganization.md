# Session 2026-12-28 — Roadmap Reorganization Proposal

**What happened:** owner approved Q12–Q15 (`ok`) and asked that the whole roadmap
be reordered before any rewrite, instead of appending volumes 16–19 at the end.

**Deliverable:** `audits/gaps/ROADMAP_REORGANIZATION_2026-12.md`.

- Verdict: append-only order is wrong (messaging/architecture before API design and
  security, toolchain at volume 14, observability after distributed systems,
  frontend after delivery, hyperscale/platform after the capstone would need them).
- Proposed 20-volume, 144-chapter order:
  00 Orientation → 01 Java 27 → 02 Engineering Craft and Toolchain (14 + Gradle from
  12) → 03 Spring Boot 4.2.1 → 04 API Design → 05 Persistence → 06 Data Stores →
  07 Testing → 08 Security → 09 Architecture → 10 Messaging & EDA → 11 Distributed
  Systems → 12 Observability & JVM → 13 Modern Frontend (React 19.3.1) → 14 Delivery
  and Cloud (12 minus Gradle) → 15 Platform, Cloud, and Operations → 16 Hyperscale
  Systems Engineering → 17 Spring AI → 18 Flagship Project: HoldFast → 19 Career.
- Fixed the proposal count: 146 → 144 (duplicate counting; `02.06` testing slices
  merges into `07 Testing`).
- Chapter-level order inside every volume, five learning tracks, hard dependency
  checks, migration mechanics (renumber commit keeps all 85 chapters `verified`,
  labs stay in `code/`), and two open decisions (§8 of the roadmap).
- Updated `audits/gaps/CURRICULUM_PROPOSAL_2026-12.md` status and §6.

**Revision 2 (same day, owner asked about database and SQL):** audit found the book
has no SQL-language or data-modeling chapter (no JOIN/GROUP BY/window functions/CTEs/
normalization/ER) and JPA came before SQL and PostgreSQL. Roadmap updated to 21
volumes / 153 chapters: new volume 05 SQL and Relational Data Modeling (7 new
chapters: SQL foundations, joins/aggregates/subqueries, advanced SQL, SQL/JSON and
JSONB, data modeling/normalization, schema design patterns, query design for
performance); PostgreSQL and Data Stores becomes volume 06 (9 chapters: adds
internals, partitioning/replication/HA, search/vector); Persistence JPA becomes
volume 07; volumes 08–20 shift by one. Existing SQL chapters are 1,288–1,680 words
(outline depth), pending the 10k-word upgrade.

**Next:** owner approves the 21-volume/153-chapter order, the SQL volume, the data
reorder, and the two structural moves (Gradle → vol 02; `02.06` + `08.04` merge).
Then: structural renumber commit (mechanical, no content rewrite), pilot rewrite of
`03-ioc-container-and-beans` (was `02-...`), then rewrites in the new volume order,
then new chapters in their new volumes.
