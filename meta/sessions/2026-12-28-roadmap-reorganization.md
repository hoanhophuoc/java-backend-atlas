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

**Revision 3 (same day, owner asked for zero-to-master coverage of every volume):**
audited Java 27 (7 chapters, 2,362–8,076 words) and Spring Boot (6 chapters,
2,453–12,089 words). Missing in Java: language basics, classes/objects, inheritance/
interfaces, exceptions, generics from zero, lambdas/Optional, I/O/JSON/date-time,
threads/JMM/`java.util.concurrent`, class loading/bytecode/JIT, FFM API. Missing in
Spring: AOP/proxies, events, type conversion/Bean Validation, logging/startup/
devtools, cache abstraction, `@Scheduled`/`@Async`, Spring Batch, MVC internals,
HTTP clients, SSE/WebSocket, Reactor/WebFlux, Actuator, Spring Cloud. Same pattern
in other domains: each assumed prior domain knowledge.

Roadmap rewritten as a zero-to-master outline of 24 volumes / 204 chapters:
new 01 Computer and Web Foundations (8); 02 Developer Toolchain (6); 03 Java
Language Foundations (11, 8 new); 04 Java Concurrency and the JVM (10, 5 new);
05 Spring Framework and Spring Boot Foundations (11, 6 new); 06 Spring Web,
Reactive, and Production (9, 8 new); 07 API Design (8); 08 SQL (7); 09 PostgreSQL
and Data Stores (9); 10 Persistence JPA (8); 11 Testing (7); 12 Security (8);
13 Architecture (7); 14 Messaging & EDA (7); 15 Distributed Systems (8);
16 Observability and JVM Operations (7); 17 Modern Frontend (14, adds HTML/CSS/JS);
18 Delivery and Cloud (6); 19 Platform/Cloud/Ops (12); 20 Hyperscale (15);
21 Spring AI (6); 22 HoldFast (11); 23 Career (5). Added §6 mapping table for all
85 existing chapters (01.05 splits into three, 06.06 splits into GraphQL + gRPC,
02.06 merges into 11.4).

**Approval (2026-12-28):** the owner approved the 24-volume order, volume 01, the
Java/Spring splits, the data reorder, and the structural moves, and asked for a
volume-by-volume review of 00–23 to prove each runs from basics to advanced with
nothing missing.

**Revision 4 (same day) — per-volume completeness review.** Reviewed all 24 volume
outlines and all 85 existing chapters at outline level (title, section template,
H2/H3 headings, word count). Findings: all 85 are mapped in §6; 79 of 85 are under
5,000 words (15 under 2,000), so every existing chapter still needs the rewrite to
the new depth standard. Added §5A (per-volume review, 00–23) and 9 net chapters
(204 → 213): 02.2 Maven essentials and build-tool selection; 03.10 annotations,
reflection, and dynamic proxies; 08.7 views/functions/triggers/procedures; 08.8 SQL
transactions; 15.9 distributed coordination and workflow; 17.4 frontend toolchain
and project setup; 22.10 HoldFast M8 delivery and production infrastructure (old M8
becomes M9); 23.4/23.5 split (coding interviews; concurrency, machine-coding, SQL,
behavioral rounds) and 23.6 offers/negotiation/onboarding. Scope expansions inside
existing chapters were written into §5 and listed per volume in §5A. Updated §4
table and counts, §6 mapping (01.01 → 03.12, 15.04 → 23.7), §7 interview track, §8
dependency numbers, §9 approved, §10 resolved, STATE, NEXT-SESSION.

**Reader-facing curriculum (same day):** the owner asked where the new curriculum
is shown; added `book/curriculum.md` — all 24 volumes / 213 chapters with
*existing* / *new* / *new (rev 4)* labels, the volume summary, and the learning
tracks — linked from `book/index.md` and `book/README.md` and rendered by
Zensical at `/curriculum/`. Roadmap §5 notes that the page mirrors §5.

**Next:** structural renumber commit (mechanical, no content rewrite), pilot
rewrite of `05-ioc-container-and-beans` (05.2, was `02-...`), then rewrites in the
new volume order, then new chapters in their new volumes.
