# Gap Analysis (Books + Bookmarks vs. Java Backend Atlas)

**Generated:** 2026-12-17
**Updated:** 2026-12-28 (book registry 177 active + 87 archived; bookmark canonical
source in `Projects/Bookmark`; KB registry refreshed to 2,119 anchors after the
2026-12-28 `_Review/Suggested` triage)
**Scope:** Java 25 LTS + Spring Boot 4.2 backend engineering, foundational CS for backend,
plus adjacent areas already present in the library.
**Evidence:** `sources/registry/books.json` (177 active) +
`sources/registry/books-archived.json` (87 archived),
`sources/registry/bookmarks.json` (2,119 anchors), `audits/books/BOOKS_AUDIT.md`,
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
| 00 Orientation | n/a | — | Atlas-authored learning paths |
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

### 3.2 Candidate purchases (verified 2026-12-17; gap re-checked 2026-12-21; re-check price before buying)

From the prior blueprint's gap matrix. Listed candidates were checked against publisher
and Goodreads records on 2026-12-17; gap candidates and watch items re-checked on
2026-12-21. Ratings/editions below reflect those checks; prices and availability were
not tracked (except list price where noted):

| Priority | Gap | Candidate | Checked evidence (2026-12-17 / 2026-12-21) |
|---|---|---|---|
| P1 | PostgreSQL query optimization | *PostgreSQL Query Optimization, 2nd Ed.* (Dombrovskaya et al., Apress 2024) | **Verified 2026-12-17:** Apress book exists; Goodreads 4.14/5 (37 ratings) |
| P1 | Continuous delivery practice | *Continuous Delivery* (Humble & Farley, 2010) — already present | — |
| P1 | Cloud architecture | *Cloud Strategy* (Gregor Hohpe, 2020) | **Verified 2026-12-17:** 2020 paperback; Goodreads 4.46/5 (184 ratings) |
| P2 | Elasticsearch 8 practice | *Elasticsearch in Action, 2nd Ed.* — already present | — |
| P2 | Cloud-native Spring + AWS | *Stratospheric* (Hombergs et al.) — already present | — |
| P2 | Terraform practice | *Terraform: Up & Running, 3rd Ed.* — already present | — |
| P2 | PostgreSQL 19 coverage | *Learn PostgreSQL, 3rd Ed.* (Ferrari & Pirozzi, Packt, Nov 2026, 784 pp, ISBN 9781806699377) | **Verified 2026-12-21:** 3rd ed, Nov 2026, 784 pp, updated for PostgreSQL 19 — https://www.oreilly.com/library/view/learn-postgresql/9781806699377/ and Packt repo https://github.com/PacktPublishing/Learn-PostgreSQL-Third-Edition |
| Watch | OCP Java SE 25 certification | *OCP Oracle Certified Professional Java SE 25 Developer Study Guide* (Selikoff & Boyarsky, Wiley, Feb 2027, 992 pp, ISBN 9781394434275) | **Verified 2026-12-21:** publisher lists Feb 2027, 992 pp, pre-order $65 — https://www.wiley.com/en-us/ocp-oracle-certified-professional-java-se-25-developer-study-guide-exam-1z0-830-p-9781394434275; not shipped yet, keep SE 21 guide until then |
| Watch | Spring 7 / Boot 4 Spring introduction | *Spring Start Here, Second Edition* (Spilca, Manning, MEAP began Jun 2026, last updated Oct 2026, in development, ISBN 9781633433861, 424 pp est.) | **Verified 2026-12-21:** publisher page says in development, fully updated for Spring Framework 7 and Spring Boot 4 — https://www.manning.com/books/spring-start-here-second-edition; replaces 2021 1st ed when GA |

Also verified 2026-12-21:

- **Java 27 / Spring Boot 4.2.1:** no established-publisher book specific to Java 27 or
  Boot 4.2.1 was found; current Java 27 listings are independently published with no
  publisher/author track record. Use official JEPs/API docs and Spring Boot 4.2 release
  notes; the 2026 Boot 4 books already held (*Pro Spring Boot 4*, *Learning Spring Boot 4*)
  cover Spring Boot 4 at book level.
- **Reputation snapshot:** all 104 active in-scope books were checked on Goodreads
  (2026-12-21): 102 rated, 1 entry with 0 ratings, 1 with no Goodreads match. No new
  archive candidates; see `audits/books/BOOK_RATINGS.md`.

No new purchase is required for Phase 1. All Phase 1 sources exist as official docs +
in-scope books; candidate purchases above are optional Phase 2+ items.

### 3.3 Bookmarks coverage

- 2,104 categorized bookmarks + 1 `_Review/Archive` + 14 `_Review/Suggested`
  (2,119 parsed anchors; curated pipeline output after the 2026-12-28 triage);
  topics: `architecture-cs` 476, `other-languages` 351, `personal` 304, `dev-tools` 229,
  `java-spring` 229, `devops-cloud` 219, `learning` 119, `career` 106,
  `database` 71, `review` 15.
- `java-spring` (229) + `database` (71) are directly usable as tier-3 sources; the
  `_Review` folder (14 suggested + 1 off-stack archive + 0 dead archive) is the owner's
  triage queue; no untriaged `_Review` link remains except the 1 archived C++ video.
- The 2026-12-28 triage approved 33 of the 47 `_Review/Suggested` links and pinned them
  to existing topic leaves (Java/Spring references, Testing, Kafka, Observability,
  AWS, AI/LLM, Security, MongoDB). The 14 links with no matching leaf stay in
  `_Review/Suggested`: Airflow, ClickHouse, CNCF Curriculum, dbt, DuckDB, Made With ML,
  Azure Architecture Center, Cloudflare Developers, Google Cloud, Istio, Terraform,
  Elasticsearch, Neo4j, SQLite. A newer raw Chrome export
  (`bookmarks_12_28_26.html`, 2,285 anchors) appeared on 2026-12-28 and was left
  untouched; it is not synced into the curated pipeline yet.
- Personal folder (304) stays out of the Atlas index.
- The 2026-12-22 export (`bookmarks_12_22_26.html`: 2,121 anchors = 2,074 real + 47
  suggested) synced 2,111 old IDs and added 10 new `_Review` links: seven
  spec-driven development videos pinned to `AI & LLM / Coding Agents & Harnesses`,
  1Password to personal account security, Best Buy to personal shopping, and Claude
  for Open Source to `AI & LLM / Conversational Assistants`. Four prior items (IDs
  531, 600, 1164, 1637) left the export; deletion-list IDs 1184 and 83 remain in the
  raw export and are dropped at build (pipeline commit `e657c56`).
- Link health (2026-12-22 cache refresh + `diagnose_links.py --update-status`;
  `sources/bookmarks/link-status.jsonl` local cache): 2,119 URLs checked — 1,990 ok,
  129 non-OK: 96 blocked (71 bot challenges, 23 WAF blocks, 1 auth required, 1 rate
  limited), 30 error (19 local DNS blocks, 9 connection errors, 2 TLS), 3
  client_error (400), 0 server_error, 0 dead. Per-link detail:
  `audits/bookmarks/link-issues.md` (129 diagnosed entries, all non-OK). Dead 404
  ID 312, broken IDs 531, 600, 1164, 1637, and browser-confirmed stale IDs 1184
  (Cloudflare 524) and 83 (IELTS PDF redirect) were removed via `deletions.csv` on
  2026-12-21. The owner's pipeline in `/home/phuochoan/Projects/Bookmark/` owns
  canonical link status; the raw Chrome export keeps IDs 1184 and 83 until the next
  re-import.

## 4. Verification queue

| Item | Owner | Status |
|---|---|---|
| Re-verify 42 archive candidate reasons (editions/replacements) | Phase 0/1 | **done 2026-12-17** — `audits/books/BOOK_VERIFICATION.md`; archived via `archive-applied.md` |
| Verify candidate purchase ratings/editions (P1/P2) | before buying | **done 2026-12-17** for listed candidates (§3.2); re-check prices at purchase |
| Refresh `sources/registry/versions.yaml` at every release | monthly | automated check (`scripts/verify_sources.py`); Java and Maven rows re-verified 2026-12-18 |
| Check dead bookmark links | `scripts/check_links.py` + `scripts/diagnose_links.py` | **done 2026-12-17; diagnosis refreshed 2026-12-22** — 2,119 checked, 129 non-OK, 0 dead (404); IDs 312, 531, 600, 1164, 1637, 1184, 83 removed via `deletions.csv` on 2026-12-21; raw export still holds 1184/83 until re-import |
| Book verdict re-verification (69 non-default verdicts) | Phase 0/1 | **done 2026-12-17** — `audits/books/BOOK_VERIFICATION.md` |
| Book coverage sheets for in-scope books mapped to chapters | Phase 1+ | **done 2026-12-17** — `audits/books/BOOK_COVERAGE.md`; mappings corrected 2026-12-19 |
| Book ratings/reputation audit (active in-scope) | Track B | **done 2026-12-21** — `audits/books/BOOK_RATINGS.md`; ledger `sources/registry/book-ratings.json`; 102 rated / 1 zero-rating / 1 no match; no archive candidates |
| Gap re-check (Java 27 / Boot 4.2.1 / backend; new releases) | Track B | **done 2026-12-21** — §3.2 updated with Packt PostgreSQL 19 3e, Wiley SE 25 guide (Feb 2027), Manning Spring Start Here 2e (MEAP); no established-publisher Java 27 book |
