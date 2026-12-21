# Gap Analysis (Books + Bookmarks vs. Java Backend Bible)

**Generated:** 2026-12-17
**Updated:** 2026-12-21 (book registry 177 active + 87 archived; bookmark canonical
source in `Projects/Bookmark`; KB registry refreshed to 2,109 anchors after the
2026-12-21 bookmark cleanup)
**Scope:** Java 25 LTS + Spring Boot 4.2 backend engineering, foundational CS for backend,
plus adjacent areas already present in the library.
**Evidence:** `sources/registry/books.json` (177 active) +
`sources/registry/books-archived.json` (87 archived),
`sources/registry/bookmarks.json` (2,109 anchors), `audits/books/BOOKS_AUDIT.md`,
`audits/bookmarks/BOOKMARKS_AUDIT.md`, and the prior blueprint
`BOOKS_MASTER_AUDIT_AND_BLUEPRINT.md` (2026-12-16).

> Convention: **Covered** = at least one in-scope book in `BOOKS/`.
> **Partial** = only dated/adjacent coverage. **Gap** = no book covers it; use official
> docs first. Ratings/edition claims were re-verified on 2026-12-17 where marked;
> purchase prices are not tracked.

## 1. Library snapshot (measured from files, 2026-12-20)

| Scope | Active | Archived under `_Archive` |
|---|---:|---:|
| core-backend (Java, Spring, DB, SE) | 83 | 16 |
| foundational-se (OS, networking, CS, DSA) | 21 | 12 |
| adjacent (other languages, AI, math, English, career) | 42 | 59 |
| personal / non-technical | 31 | 0 |
| **Total** | **177** | **87** |

- Active inventory (2026-12-20): 177 PDF/EPUB, 2.04 GiB, 80,679 PDF pages
  (`audits/books/BOOKS_AUDIT.md`). Archived inventory: 87 PDF/EPUB under
  `/home/phuochoan/BOOKS/_Archive` = 42 approved on 2026-12-17 + 45 moved by the
  owner to `_Archive/off-stack/`; see `audits/books/archive-applied.md` and
  `sources/registry/books-archived.json`.
- Additions since 2026-12-18: Compilers (Aho et al., 2nd ed., 2023), Structure and
  Interpretation of Computer Programs (2nd ed., 1996), Computer Architecture: A
  Quantitative Approach (7th ed., 2027).
- Core strengths (active): Java core/idioms (4 + 1 cert guide), concurrency (2),
  Spring (7), JVM performance/troubleshooting (3), persistence (2),
  architecture/DDD/trade-offs (13), distributed systems (2), testing (4),
  security (6), DevOps/SRE (15), databases (9), OS/Linux (5), networking (1),
  DSA (9).

## 2. Volume-by-volume coverage

| Volume | Coverage | Existing books (examples) | Gap / action |
|---|---|---|---|
| 00 Orientation | n/a | — | Bible-authored learning paths |
| 01 Java 25 LTS | **Strong** | Core Java 14e (2026), Effective Java 3e, Modern Concurrency (2025), Java Concurrency in Practice, Java Performance 2e, Troubleshooting Java 2e | Java 25-specific features (JEP 444 virtual threads, structured concurrency, scoped values, compact source files, pattern matching) must come from **official JEPs/API docs**; Effective Java covers only to Java 9 |
| 02 Spring Boot 4.2 | **Strong** | Pro Spring Boot 4 (2026), Learning Spring Boot 4 (2026), Spring Start Here, Cloud Native Spring in Action, Spring Security in Action 2e, Spring AI in Action (2026) | Spring Framework 7.1 / Boot 4.2 release notes + migration guides (official docs) are the primary source; books may lag 4.2.0 |
| 03 Persistence (JPA/Hibernate 7) | **Good** | High-Performance Java Persistence, Java Persistence with Spring Data and Hibernate | Hibernate 7 / Spring Data 4 changes: use official docs + migration guide |
| 04 Data stores (PG 19, Redis 8.12, Mongo 9) | **Partial** | PostgreSQL 14 Internals, Just Use Postgres (2026), SQL Performance Explained, High Performance MySQL, Relevant Search, Elasticsearch in Action 2e, SQL Antipatterns | No Redis 8 book; no MongoDB 9; no PostgreSQL 19-specific material → **official docs first** (see §3) |
| 05 Messaging/EDA (Kafka 4) | **Good** | Kafka: The Definitive Guide 2e, Mastering Kafka Streams & ksqlDB, Enterprise Integration Patterns | Kafka 4 (KRaft-only, ZooKeeper removed) changes → official Kafka 4 docs; no dedicated RabbitMQ deep book |
| 06 API design | **Partial** | API Design Patterns, Designing Web APIs | RFC 9457 `ProblemDetail` (Spring 6+/7), OpenAPI 3.1, Zalando guidelines → official docs/spec |
| 07 Security | **Good** | Spring Security in Action 2e, API Security in Action, OAuth 2 in Action, Alice and Bob, Designing Secure Software | OWASP ASVS/Cheat Sheets as current reference |
| 08 Testing | **Good** | Unit Testing (Khorikov), Effective Software Testing, GOOS, TDD by Example, Testing Spring Boot Applications Demystified | JUnit (latest), Testcontainers, Spring Boot 4 test slices, ArchUnit → official docs |
| 09 Architecture | **Strong** | Fundamentals of Software Architecture 2e, Hard Parts, DDIA 2e, Microservices Patterns, Implementing DDD, Monolith to Microservices, Balancing Coupling | Spring Modulith → official docs |
| 10 Distributed systems | **Strong** | DDIA 2e (2026), Understanding Distributed Systems 2e, Microservices Patterns | Resilience4j / idempotency patterns → official docs |
| 11 Observability & JVM | **Good** | Observability Engineering 2e, SRE 2e, Release It! 2e, Java Performance 2e, Troubleshooting Java 2e | OpenTelemetry/Micrometer current APIs → official docs |
| 12 Build/Delivery/Cloud | **Good** | Docker Deep Dive, Kubernetes in Action 2e, IaC 3e, Terraform Up & Running 3e, Accelerate, DevOps Handbook 2e, Stratospheric | Gradle current docs; AWS service docs (fast-moving) |
| 13 Spring AI | **Partial** | Spring AI in Action (2026), AI Engineering (2025) | Spring AI 2.1 reference docs; MCP spec |
| 14 Engineering craft | **Strong** | Pragmatic Programmer, A Philosophy of Software Design 2e, Refactoring 2e, Clean Code 2e, Google SWE book | SonarQube rules, docs-as-code (Docs for Developers 2e) |
| 15 Career | **Good** | Software Engineer's Guidebook, Staff Engineer, Staff Engineer's Path, Missing README, Beyond CTCI, System Design Interview 1–2 | — |

## 3. Gaps and recommended actions

### 3.1 Fill with official documentation (no purchase needed)

These are flagged in the prior blueprint as better served by official docs than books
(verify URLs at use time):

| Gap | Primary official source (verify URL at use time) |
|---|---|
| Redis 8.12 / caching design | Redis official docs + Redis University (free); pair with DDIA 2e |
| OpenTelemetry / observability instrumentation | OpenTelemetry docs + Micrometer docs + CNCF training; pair with Observability Engineering 2e |
| Spring Boot 4 testing & Testcontainers | Spring Boot reference docs (Testing) + Testcontainers Java docs |
| Spring Modulith | Spring Modulith reference docs |
| Gradle / Maven build tooling | Gradle User Manual + Maven docs; no `Gradle in Action` (2014) |
| RabbitMQ | RabbitMQ official docs + Enterprise Integration Patterns |
| AWS certification / cloud services | AWS official docs/skill builder; books go stale fast |
| Java 25 changes | OpenJDK JEPs + `java.base` API docs + Spring Boot 4.2 release notes |

### 3.2 Candidate purchases (verified 2026-12-17; re-check price before buying)

From the prior blueprint's gap matrix. Listed candidates were checked against publisher
and Goodreads records on 2026-12-17; ratings/editions below reflect that check, while
prices and availability were not tracked:

| Priority | Gap | Candidate | Checked evidence (2026-12-17) |
|---|---|---|---|
| P1 | PostgreSQL query optimization | *PostgreSQL Query Optimization, 2nd Ed.* (Dombrovskaya et al., Apress 2024) | **Verified 2026-12-17:** Apress book exists; Goodreads 4.14/5 (37 ratings) |
| P1 | Continuous delivery practice | *Continuous Delivery* (Humble & Farley, 2010) — already present | — |
| P1 | Cloud architecture | *Cloud Strategy* (Gregor Hohpe, 2020) | **Verified 2026-12-17:** 2020 paperback; Goodreads 4.46/5 (184 ratings) |
| P2 | Elasticsearch 8 practice | *Elasticsearch in Action, 2nd Ed.* — already present | — |
| P2 | Cloud-native Spring + AWS | *Stratospheric* (Hombergs et al.) — already present | — |
| P2 | Terraform practice | *Terraform: Up & Running, 3rd Ed.* — already present | — |
| P2 | PostgreSQL official 2nd ed? | *PostgreSQL 14 Internals* is current English edition; watch for newer PG 17/18/19 internals | — |

No new purchase is required for Phase 1. All Phase 1 sources exist as official docs +
in-scope books.

### 3.3 Bookmarks coverage

- 2,061 categorized bookmarks + 1 `_Review/Archive` + 47 `_Review/Suggested`
  (2,109 parsed anchors; curated pipeline output after the 2026-12-21 cleanup);
  topics: `architecture-cs` 458, `other-languages` 351, `personal` 302, `dev-tools` 229,
  `java-spring` 217, `devops-cloud` 210, `learning` 119, `career` 106,
  `database` 69, `review` 48.
- `java-spring` (217) + `database` (69) are directly usable as tier-3 sources; the
  `_Review` folder (47 suggested + 1 off-stack archive + 0 dead archive) is the owner's
  triage queue; no `_Review` triage items remain.
- Personal folder (302) stays out of the Bible index.
- Link health (2026-12-21 cache refresh + `diagnose_links.py --update-status`;
  `sources/bookmarks/link-status.jsonl` local cache): 2,109 URLs checked — 1,981 ok,
  128 non-OK: 96 blocked (71 bot challenges, 23 WAF blocks, 1 auth required, 1 rate
  limited), 29 error (19 local DNS blocks, 8 connection errors, 2 TLS), 3
  client_error (400), 0 server_error, 0 dead. 28 links passed on recheck; dead 404
  ID 312, broken IDs 531, 600, 1164, 1637, and browser-confirmed stale IDs 1184
  (Cloudflare 524) and 83 (IELTS PDF redirect) were removed via `deletions.csv` on
  2026-12-21. The 23rd new link left the export before the refresh. Per-link detail:
  `audits/bookmarks/link-issues.md` (156 diagnosed entries: 128 non-OK + 28 resolved
  on recheck). The owner's pipeline in `/home/phuochoan/Projects/Bookmark/` owns
  canonical link status; Chrome keeps the 6 deleted links until the next import.

## 4. Verification queue

| Item | Owner | Status |
|---|---|---|
| Re-verify 42 archive candidate reasons (editions/replacements) | Phase 0/1 | **done 2026-12-17** — `audits/books/BOOK_VERIFICATION.md`; archived via `archive-applied.md` |
| Verify candidate purchase ratings/editions (P1/P2) | before buying | **done 2026-12-17** for listed candidates (§3.2); re-check prices at purchase |
| Refresh `sources/registry/versions.yaml` at every release | monthly | automated check (`scripts/verify_sources.py`); Java and Maven rows re-verified 2026-12-18 |
| Check dead bookmark links | `scripts/check_links.py` + `scripts/diagnose_links.py` | **done 2026-12-17; diagnosis refreshed 2026-12-21** — 2,109 checked, 128 non-OK, 0 dead (404); IDs 312, 531, 600, 1164, 1637, 1184, 83 removed via `deletions.csv` on 2026-12-21 |
| Book verdict re-verification (69 non-default verdicts) | Phase 0/1 | **done 2026-12-17** — `audits/books/BOOK_VERIFICATION.md` |
| Book coverage sheets for in-scope books mapped to chapters | Phase 1+ | **done 2026-12-17** — `audits/books/BOOK_COVERAGE.md`; mappings corrected 2026-12-19 |
