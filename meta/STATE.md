# STATE

**Last updated:** 2026-12-28
**Branch:** `phase-0-foundation`
**Repository:** renamed to `hoanhophuoc/java-backend-atlas` (`origin` updated); book title is now **Java Backend Atlas**; local folder name unchanged.
**Book standard (2026-12-28):** every technical chapter needs ≥10 tier-1 official sources (reference docs + API/Javadoc + release notes/JEP/spec where they exist), book voice with a running example, Mermaid only when it clarifies, ≥10,000 words technical / ≥6,000 conceptual, no hard cap. Official docs are fetched with `scripts/official_docs.py` into gitignored `sources/official-cache/`. Curriculum proposal for hyperscale + full-stack is at `audits/gaps/CURRICULUM_PROPOSAL_2026-12.md` (Q12–Q15 approved 2026-12-28). Roadmap is at `audits/gaps/ROADMAP_REORGANIZATION_2026-12.md` (revision 4, owner-approved 2026-12-28: 24 volumes, 213 chapters, zero-to-master outline: Computer and Web Foundations, Developer Toolchain, Java Language Foundations, Java Concurrency and the JVM, Spring Foundations, Spring Web/Reactive/Production, API Design, SQL, PostgreSQL and Data Stores, JPA, Testing, Security, Architecture, Messaging, Distributed Systems, Observability, Modern Frontend, Delivery and Cloud, Platform/Ops, Hyperscale, Spring AI, HoldFast, Career; §5A is the per-volume completeness review of 00–23).
**Phase:** Phase 0 complete; foundation data closed; Phase 1 in progress (85 verified chapters; latest-only migration to Java 27 and Spring Boot 4.2.1 / Framework 7.1.1 completed on 2026-12-23; the Boot 3-to-4 migration outline is deleted; orientation chapters 01–04, Persistence volume 03 chapters 01–05, Data Stores volume 04 chapters 01–06, Messaging & EDA volume 05 chapters 01–05, API Design volume 06 chapters 01–06, Security volume 07 chapters 01–06, Testing volume 08 chapters 01–05, Architecture volume 09 chapters 01–05, Distributed Systems volume 10 chapters 01–05, Observability & JVM volume 11 chapters 01–05, Build & Delivery volume 12 chapters 01–06, Spring AI volume 13 chapters 01–05, Engineering Craft volume 14 chapters 01–05, and Career volume 15 chapters 01–04 authored and verified; 0 outlines and 26 labs exist).

## Verified snapshot (2026-12-26)

See `sources/registry/versions.yaml` for the full matrix and source URLs (most rows
verified 2026-12-17; Spring rows, Java, and the version-pinned verified chapters
re-verified 2026-12-22; Maven verified 2026-12-18; Kafka, Kafka Streams, Spring AMQP, RabbitMQ, and AWS SDK SQS rows verified 2026-12-23).

- Java 27 pinned target (non-LTS; current LTS Java 25; JDK 27.0.1.1 GA verified 2026-12-20)
- Spring Boot 4.2.1; Spring Framework 7.1.1; Spring Data JPA 4.2.1
- OpenAPI 3.2.1; springdoc-openapi 3.3.1; NetworkNT JSON Schema Validator 3.0.9; Hibernate Validator 9.1.6.Final
- Spring GraphQL 2.1.1; GraphQL Java 26.2; GraphQL Specification September 2026; Spring gRPC 1.1.2; gRPC Java 1.84.1; Protobuf 4.36.2
- Spring Security 7.2.1 (managed by Boot 4.2.1); OWASP Top 10:2025; OWASP ASVS 5.0.0; Spring Kafka 4.2.1; Spring AI 2.1.1
  (all re-verified from Maven Central metadata; the 2026-12-22 refresh updated the two
  version-pinned verified chapters and `code/spring-boot-4-2-overview` to Boot 4.2.1 /
  Framework 7.1.1; API Design rows verified 2026-12-23)
- Hibernate ORM 7.4.18.Final; JUnit Jupiter 6.1.3; AssertJ 3.27.7; Mockito 5.24.0; Testcontainers 2.0.5
- Spring Modulith 2.2.0; ArchUnit 1.5.1
- PostgreSQL 19.0; Redis 8.12.2; MongoDB 9.0.9; MongoDB Java Driver 5.17.0; Kafka clients 4.4.0
- Kafka 4.4.0, Kafka Streams 4.4.0, Spring AMQP 4.2.1, RabbitMQ 4.4.2, AWS SDK for Java v2 SQS 2.61.7
- Gradle 9.9.4; Kubernetes 1.38.0; SLSA 1.2; CycloneDX 1.7; GraalVM 25.6.5.1 (no GraalVM JDK 27 distribution listed at verification); AWS SDK for Java v2 SQS 2.61.7
- qmd 2.9.0; Zensical 0.1.6; Node.js 26.15.0; Python 3.14.10
- Local JDK: Temurin 27.0.1.1 default, Temurin 25.0.5.1 LTS fallback (2026-12-21);
  stable paths `~/.jdks/temurin-27` and `~/.jdks/temurin-25`

## What exists

- **Governance:** `AGENTS.md`, `meta/style-guide.md`, `meta/frontmatter-schema.md`,
  `meta/authoring-protocol.md`, `meta/update-runbook.md`, `meta/cloud-runbook.md`,
  `meta/decisions/0001-architecture.md`, templates in `meta/templates/`.
- **Book audit:** active `sources/registry/books.json` / `books.csv`: **177** PDF/EPUB
  (173 PDF, 7 EPUB, 2.04 GiB, 80,679 PDF pages; reconciled 2026-12-20). Active scopes:
  83 core-backend, 21 foundational-se, 42 adjacent, 31 personal. Verdicts: KEEP 121,
  KEEP_CLASSIC 20, KEEP_WITH_CAVEATS 5, PRESERVE 31.
  `sources/registry/books-archived.json`: **87** PDF/EPUB under `/home/phuochoan/BOOKS/_Archive`
  = 42 owner-approved moves (2026-12-17) + 45 owner off-stack moves (2026-12-20);
  0 deleted.
  **2026-12-20 reconciliation:** 2 books added (Structure and Interpretation of Computer
  Programs 2e, 1996 under `2_CS-Fundamentals/Intro-to-CS/`; Computer Architecture: A
  Quantitative Approach 7e, 2027 under `2_CS-Fundamentals/Computer-Systems/`), both
  foundational-se KEEP. `BOOK_COVERAGE.md` now lists 104 active in-scope books
  (83 core-backend + 21 foundational-se). Details in `audits/books/archive-applied.md`.
  **Verified 2026-12-17:** all 69 non-default verdicts re-checked against live
  publisher/author sources; see `audits/books/BOOK_VERIFICATION.md` and per-record
  `verify_status: verified` + `verify_evidence` in `books-verdicts.json` / historic
  ledger. **Extended verification:** 101 adjacent + 42 archived books checked; 140
  verified, 3 unverified (private The Forum handouts; exact titles have no public
  catalog record). Data `sources/registry/book-verification-extra.json`; report
  `audits/books/BOOK_VERIFICATION_EXTENDED.md`.
- **Book text extraction:** all **104** active in-scope books are extracted locally
  (`sources/books/<id>/extracted/text.txt`, gitignored), including the two books added
  2026-12-20 and extracted 2026-12-21: `Structure and Interpretation of Computer
  Programs` (`bc99872a72dc`, 2e, 1996) and `Computer Architecture: A Quantitative
  Approach` (`650c0703aefa`, 7e, 2027). Total 117 local extract dirs = 104 active +
  13 off-stack archived extracts kept; the 42 historic archive moves were never
  extracted. `scripts/build_book_index.py` rebuilt the 104 active local docs
  (59,947 pages, 1,729 chapter markers); one scanned Vietnamese book
  (`df094931c3c3`, Tài liệu giáo khoa chuyên tin - Quyển 3) was OCR'd locally with
  Tesseract `vie+eng`: 172 pages -> 301,367 chars (`audits/books/BOOK_TEXT_EXTRACTION.md`).
- **Track B book ratings/gaps (2026-12-21):** `sources/registry/book-ratings.json` +
  `audits/books/BOOK_RATINGS.md` cover all 104 active in-scope books via Goodreads
  autocomplete (`verified_at` 2026-12-21): 102 rated, 1 entry with 0 ratings (Pro Spring
  Boot 4), 1 no match (Testing Spring Boot Applications Demystified, Leanpub updated
  2026-01-07), mean average rating 4.25. No new archive candidates; watch Spring Start
  Here 2e (Manning MEAP, last updated Oct 2026, for Framework 7/Boot 4) and OCP Java SE
  25 Study Guide (Wiley, Feb 2027). `audits/gaps/GAP_ANALYSIS.md` §3.2 re-checked
  2026-12-21: Packt Learn PostgreSQL 3e (Nov 2026, PG 19) verified; no
  established-publisher Java 27 or Boot 4.2.1-specific book found.
- **Bookmark audit:** raw canonical Chrome exports are read-only; the last export
  synced into the curated pipeline was
  `/home/phuochoan/Projects/Bookmark/bookmarks_12_22_26.html` (2026-12-22;
  post-import Chrome export, 2,121 anchors = 2,074 real + 47 `_Review/Suggested`);
  older `bookmarks.html` (2026-12-20) and dated copies are untouched. A newer raw
  export `/home/phuochoan/Projects/Bookmark/bookmarks_12_28_26.html` (2,285 anchors)
  appeared on 2026-12-28 and was not modified or synced. KB registry/report audit
  the curated pipeline output
  `/home/phuochoan/Projects/Bookmark/bookmarks_organized.html`
  (read-only; pipeline repo commit `65beaf0`).
  **Track C 2026-12-28:** triaged the 47 `_Review/Suggested` links in the curated
  pipeline: approved 33 official docs and pinned them by exact URL to existing topic
  leaves (Java/Spring references, Testing, Kafka, Observability, AWS, AI/LLM,
  Security, MongoDB); 14 remain in `_Review/Suggested` with no matching leaf
  (Airflow, ClickHouse, CNCF Curriculum, dbt, DuckDB, Made With ML, Azure
  Architecture Center, Cloudflare Developers, Google Cloud, Istio, Terraform,
  Elasticsearch, Neo4j, SQLite). `pre_import_check.py` now accepts approved
  suggestions moving to real leaves. Bookmark repo commit `65beaf0` (not pushed);
  raw exports were not modified. KB registry: **2,119 anchors = 2,104 categorized +
  1 `_Review/Archive` + 14 `_Review/Suggested`**; 237 folders; personal 304;
  `_Review/Dead links (Archive)` empty. Topics: `architecture-cs` 476,
  `other-languages` 351, `personal` 304, `dev-tools` 229, `java-spring` 229,
  `devops-cloud` 219, `learning` 119, `career` 106, `database` 71, `review` 15.
  **Track C 2026-12-22:** synced the 22/12 export (2,111 old IDs matched, 10 new
  links added, 4 prior items IDs 531, 600, 1164, 1637 absent from export); 2
  deletion-list IDs (1184, 83) remain in the raw export and are dropped at build.
  The 10 new `_Review` links were pinned in `classify_pins.py`: seven
  spec-driven development videos to `AI & LLM / Coding Agents & Harnesses`,
  `1password.com` to personal account security, `bestbuy.com` to personal
  shopping, and `claude.com/contact-sales/claude-for-oss` to `AI & LLM /
  Conversational Assistants`. 1Password, Claude and the seven videos returned HTTP
  200; Best Buy timed out from this machine but its country-selector page answered
  via the web reader. Removed via `deletions.csv` on
  2026-12-21: dead personal 404 ID 312, broken IDs 531, 600, 1164, 1637, and
  browser-confirmed stale IDs 1184 (Cloudflare 524 timeout) and 83 (IELTS PDF
  redirects to a generic page) (Bookmark repo commits `4db7ea4`, `7c12552`,
  `89cc506`). Superseded path
  `/home/phuochoan/Downloads/Bookmark/` no longer exists. 2026-12-19: Hindi
  YouTube course (KB id `b5fd75050733`) removed via the pipeline.
  Link-health cache refreshed 2026-12-22 for all 2,119 registry URLs — 1,990 ok,
  129 non-OK. Non-OK breakdown: 96 blocked (71 bot challenges, 23 WAF blocks,
  1 auth required, 1 rate limited), 30 error (19 local DNS blocks, 9 connection
  errors, 2 TLS), 3 client_error (400), 0 server_error, 0 dead.
  `audits/bookmarks/BOOKMARKS_AUDIT.md` and `archive-proposal.md` were regenerated
  from this cache; `audits/bookmarks/link-issues.md` and `.json` hold the 129
  diagnosed non-OK URLs. Raw Chrome export still contains deletion-list IDs 1184
  and 83 until the owner re-imports the curated file; the other previously
  deleted links have left the export.
  **YouTube captions:** 250 YouTube bookmarks processed; 101 single videos fetched
  (18,304,431 chars, local-only cache `sources/bookmarks/youtube-transcripts.jsonl`,
  gitignored); 51 channel/playlist links; 98 errors (93 IP-rate-limited HTTP 429,
  4 captions disabled, 1 unplayable). Retried 2026-12-18 over IPv4 (+46 transcripts);
  report: `audits/bookmarks/YOUTUBE_TRANSCRIPTS.md`.
- **Registries:** `sources/registry/versions.yaml` (55 rows, all verified; Spring rows
  and Java re-verified 2026-12-20; Maven 3.10.3 verified 2026-12-18; Spring AI 2.1.1 re-verified 2026-12-26; SonarQube Server 2026.6, Conventional Commits 1.0.0, and MADR 4.0.0 added 2026-12-26),
  `sources/registry/official-sources.yaml` (171 tier-1 sources; added Boot 4.2.1 and
  Framework 7.1.1 release notes 2026-12-22, JFR/JMH/JDK 25 JFR tool sources for
  chapter 07 on 2026-12-22, 26 official Spring Framework/Boot source entries for
  chapter 02 on 2026-12-22, 10 official auto-configuration reference/Javadoc/
  migration sources for chapter 03 on 2026-12-22, and 15 official MVC/REST,
  ProblemDetail, API versioning, and Jackson 3 reference/Javadoc/migration sources
  for chapter 04 on 2026-12-22, plus a corrected error-responses URL; 8 official configuration, profile, metadata, test-utility, and Javadoc sources   for chapter 05 on 2026-12-22, plus 24 official testing, Testcontainers, JUnit 6, and
  4.2.1 BOM sources for chapter 06 on 2026-12-23, plus 2 revision sources:
  RestTestClient.BodySpec 7.1.1 Javadoc and Testcontainers 2.0.5 PostgreSQLContainer
  source; plus AssertJ 3.27.7, Mockito 5.24.0, JUnit 6.1.3 user-guide pages, AssertJ/Mockito/Pact/JMH/WireMock/JSON Schema sources, and 18 new Wave 08 testing entries on 2026-12-23, plus 26 architecture entries for Spring Modulith 2.2, ArchUnit 1.5.1, ADR/MADR, hexagonal/clean architecture, microservices patterns, Kubernetes probes, and event/JPA references on 2026-12-23, plus 36 distributed-systems entries for Resilience4j 2.4.0, Caffeine 3.3.1, AWS/Azure/SRE reliability guidance, RFC 9110/9111/6585, the IETF Idempotency-Key draft, Stripe, PostgreSQL 19, Spring Data JPA/Redis/Kafka, Redis eviction/cache-aside, and Raft/etcd/Jepsen references on 2026-12-23, plus 38 observability/JVM entries for OpenTelemetry, Micrometer, Micrometer Tracing, Spring Boot 4.2 observability, JDK 27 JFR/jcmd/jstack/GC tuning, JEPs 522/523/534/536, Google SRE SLO/alerting/postmortems, Prometheus alerting/Alertmanager, and async-profiler on 2026-12-23, plus 64 Volume 12 build/delivery entries for Gradle 9.9.4, Docker/OCI, Kubernetes 1.38, GitHub OIDC/attestations, SLSA 1.2, Sigstore, CycloneDX 1.7, DORA, Argo CD, AWS, and GraalVM Native Image/Spring AOT on 2026-12-26, plus 25 Volume 13 Spring AI/MCP/OWASP/pgvector/OTel entries on 2026-12-26, plus 32 Volume 14 quality/review/docs/refactoring/dependency entries on 2026-12-26, plus 17 Volume 15 career/architecture/reliability/portfolio/learning entries on 2026-12-26; 493 tier-1 sources).
- **GitHub stars audit (2026-12-20 snapshot, read-only):** 2,381 starred repos classified
  into 21 categories (`audits/stars/categories/`, `audits/stars/star-categories.json`);
  `audits/stars/STARS_AUDIT.md`, `meta/star-guidelines.md`, local star dump
  `sources/stars/starred.json` (gitignored). **Track D step 2 (2026-12-22):** manual
  review recorded in `audits/stars/subjective-review.json` (11 `other`-category repos,
  4 fork false positives, 30 stale/archived review candidates, 36 duplicate-name groups);
  `scripts/audit_stars.py` merges it into `unstar-proposal.json`/`.md`: **10 proposed
  unstar** (8 archived/superseded repos, stale copy `jixserver/free-for-dev`, abandoned
  `TestFX/TestFX`), **34 kept**, 0 unresolved. No stars removed; owner approval pending.
- **Agent memory (2026-12-20):** Basic Memory 0.18.5 project `central` at
  `~/.agents/memory`; MCP added to OpenCode, Codex, Freebuff; shared global AGENTS
  section added. Backups `*.bak-2026-12-20`.
- **Book outline:** 16 volumes, 85 chapters; **85 verified**
  (`01.java-27-overview`, `01.language-features`, `01.virtual-threads`,
  `01.structured-concurrency-scoped-values`, `01.collections-streams-generics`,
  `01.jvm-memory-and-gc`, `01.jvm-performance-profiling`,
  `02.spring-7-1-boot-4-2-overview`, `02.ioc-container-and-beans`,
  `02.auto-configuration-and-starters`, `02.web-mvc-and-rest`,
  `02.configuration-and-profiles`, `02.spring-boot-testing-overview`,
  `00.how-to-use-this-atlas`, `00.learning-paths`, `00.backend-mental-models`,
  `00.source-tiers-and-verification`, `03.jpa-hibernate-7-basics`,
  `03.spring-data-jpa-repositories`, `03.transactions-and-locking`,
  `03.entity-mapping-and-performance`, `03.hibernate-7-query-and-schema-validation`,
  `04.postgresql-19-essentials`, `04.postgresql-indexing-and-explain`,
  `04.postgresql-mvcc-and-vacuum`, `04.redis-8-caching-patterns`,
  `04.mongodb-9-essentials`, `04.sql-vs-nosql-decision-guide`,
  `05.kafka-4-fundamentals`, `05.spring-kafka`, `05.kafka-streams`,
  `05.event-driven-patterns`, `05.messaging-alternatives`,
  `06.rest-api-design-principles`, `06.problem-detail-rfc9457`,
  `06.validation-at-the-boundary`, `06.versioning-pagination-filtering`,
  `06.openapi-contract-first`, `06.graphql-grpc-alternatives`,
  `07.spring-security-7-architecture`, `07.authentication-sessions-jwt-oidc`,
  `07.authorization-modeling`, `07.owasp-backend-checklist`,
  `07.cryptography-and-secrets`, `07.threat-modeling`, `08.testing-strategy`,
  `08.junit-6-and-assertj`, `08.testcontainers-integration`,
  `08.spring-boot-test-slices`, `08.contract-and-e2e-testing`,
  `09.modular-monolith-and-spring-modulith`, `09.ddd-strategic-and-tactical`,
  `09.hexagonal-and-clean-architecture`, `09.architecture-tradeoffs-and-adrs`,
  `09.microservices-boundaries`, `10.failure-modes-and-partial-failure`,
  `10.consistency-models-and-consensus`, `10.resilience-patterns`,
  `10.idempotency-and-delivery-guarantees`, `10.distributed-caching`,
  `11.observability-pillars`, `11.micrometer-and-opentelemetry`, `11.jvm-gc-tuning`,
  `11.profiling-and-troubleshooting`, `11.slo-alerting-and-runbooks`,
  `12.gradle-kotlin-dsl`, `12.docker-for-java`, `12.kubernetes-for-backend`,
  `12.ci-cd-and-supply-chain`, `12.cloud-strategy-aws`, `12.graalvm-native-images`,
  `13.spring-ai-2-basics`, `13.chat-clients-and-models`, `13.rag-and-vector-stores`,
  `13.tool-calling-and-mcp`, `13.ai-observability-and-evaluation`,
  `14.code-quality-and-sonarqube`, `14.code-review-and-git-workflow`,
  `14.technical-writing-and-adrs`, `14.refactoring-brownfield-codebases`,
  `14.dependency-and-security-hygiene`, `15.engineering-levels`, `15.system-design-interviews`,
  `15.portfolio-and-communication`, `15.continuous-learning`),
  0 outline.
  On 2026-12-22 all 75 files that were then outlines received chapter-specific detailed outlines,
  and `meta/style-guide.md` + `meta/authoring-protocol.md` were raised to a deeper
  chapter standard. On 2026-12-23 the 72 outlines outside the excluded migration topic
  were migrated to latest-only Java 27 / Boot 4.2.1 (section 4 rewritten, versions and
  nav updated; two off-standard outlines renamed). On 2026-12-23 the five Volume 03
  Persistence chapters were authored and verified with packets `sources/excerpts/03-*.md`,
  verification records `meta/verifications/03-*.md`, and the 24-test lab
  `code/java-jpa-hibernate/`. Observed gates after that batch: 22 verified / 63 outline,
  verify_kb 85 pages / 0 errors, 171 official sources valid, 70 unit tests OK, all 14
  labs pass on Java 27 (163 tests), zensical build OK, `git diff --check` OK. See
  `meta/sessions/2026-12-23-persistence-batch.md`. On 2026-12-23 the six Volume 04
  Data Stores chapters were authored and verified with packets `sources/excerpts/04-*.md`,
  verification records `meta/verifications/04-*.md`, an independent source verifier,
  and the 21-test lab `code/java-data-stores/`. Observed gates after that batch:
  28 verified / 57 outline, verify_kb 85 pages / 0 errors, 171 official sources valid,
  70 unit tests OK, all 15 labs pass on Java 27 (184 tests), zensical build OK,
  `git diff --check` OK. See `meta/sessions/2026-12-23-data-stores-batch.md`. On 2026-12-23
  the five Volume 05 Messaging & EDA chapters were authored and verified with packets
  `sources/excerpts/05-*.md`, verification records `meta/verifications/05-*.md`, an
  independent source verifier, and the 21-test lab `code/java-messaging-eda/`. Observed
  gates after that batch: 33 verified / 52 outline, verify_kb 85 pages / 0 errors,
  27 version rows / 171 official sources valid, 70 unit tests OK, all 16 labs pass on
  Java 27 (205 tests), zensical build OK, `git diff --check` OK. See
  `meta/sessions/2026-12-23-messaging-eda-batch.md`. On 2026-12-23 the six Volume 06
  API Design chapters were authored and verified with packets `sources/excerpts/06-*.md`,
  verification records `meta/verifications/06-*.md`, an independent source verifier,
  and the 28-test lab `code/java-api-design/`. Observed gates after that batch:
  39 verified / 46 outline, verify_kb 85 pages / 0 errors, 37 version rows /
  193 official sources valid, 70 unit tests OK, all 17 labs pass on Java 27
  (233 tests), zensical build OK, `git diff --check` OK. See
  `meta/sessions/2026-12-23-api-design-batch.md`. On 2026-12-25 the six Volume 07
  Security chapters were authored and verified with packets `sources/excerpts/07-*.md`,
  verification records `meta/verifications/07-*.md`, an independent fresh-context
  source verifier, and the 38-test lab `code/java-security/`. Observed gates after
  that batch: 45 verified / 40 outline, verify_kb 85 pages / 0 errors, 39 version
  rows / 236 official sources valid, 70 unit tests OK, all 18 labs pass on Java 27
  (271 tests), zensical build OK, `git diff --check` OK. See
  `meta/sessions/2026-12-25-security-batch.md`. On 2026-12-25 the five Volume 08
  Testing chapters were authored and verified with packets `sources/excerpts/08-*.md`,
  verification records `meta/verifications/08-*.md`, an independent fresh-context
  source verifier, and the 58-test lab `code/java-testing/`. Observed gates after
  that batch: 50 verified / 35 outline, verify_kb 85 pages / 0 errors, 41 version
  rows / 255 official sources valid, 70 unit tests OK, all 19 labs pass on Java 27
  (329 tests), zensical build OK, `git diff --check` OK. See
  `meta/sessions/2026-12-25-testing-batch.md`. On 2026-12-25 the five Volume 09 Architecture
  chapters were authored and verified with packets `sources/excerpts/09-*.md`,
  verification records `meta/verifications/09-*.md`, an independent fresh-context
  source verifier, and the 41-test lab `code/java-architecture/`. Observed gates
  after that batch: 55 verified / 30 outline, verify_kb 85 pages / 0 errors,
  43 version rows / 281 official sources valid, 70 unit tests OK, all 20 labs
  pass on Java 27 (370 tests), zensical build OK, `git diff --check` OK. See
  `meta/sessions/2026-12-25-architecture-batch.md`. On 2026-12-25 the five Volume 10
  Distributed Systems chapters were authored and verified with packets
  `sources/excerpts/10-*.md`, verification records `meta/verifications/10-*.md`, an
  independent fresh-context source verifier, and the 40-test lab
  `code/java-distributed-systems/`. Observed gates after that batch: 60 verified /
  25 outline, verify_kb 85 pages / 0 errors, 45 version rows / 317 official sources
  valid, 70 unit tests OK, all 21 labs pass on Java 27 (410 tests), zensical build
  OK, `git diff --check` OK. See `meta/sessions/2026-12-25-distributed-systems-batch.md`. On
  2026-12-25 the five Volume 11 Observability & JVM chapters were authored and
  verified with packets `sources/excerpts/11-*.md`, verification records
  `meta/verifications/11-*.md`, an independent fresh-context source verifier, and the
  41-test lab `code/java-observability/`. Observed gates after that batch: 65 verified /
  20 outline, verify_kb 85 pages / 0 errors, 48 version rows / 355 official sources
  valid, 70 unit tests OK, all 22 labs pass on Java 27 (451 tests), zensical build
  OK, `git diff --check` OK. See `meta/sessions/2026-12-25-observability-jvm-batch.md`. On
  2026-12-26 the six Volume 12 Build & Delivery chapters were authored and verified
  with packets `sources/excerpts/12-*.md`, verification records `meta/verifications/12-*.md`,
  six independent fresh-context source checks, and the 40-test lab
  `code/java-build-delivery/`. Observed gates after that batch: 76 verified / 9 outline,
  verify_kb 85 pages / 0 errors, 52 version rows / 419 official sources valid, 70 unit
  tests OK, all 24 labs pass on Java 27 (543 tests), zensical build OK,
  `git diff --check` OK. See `meta/sessions/2026-12-26-build-delivery-batch.md`. On 2026-12-26
  all four Volume 15 Career chapters were authored and verified with packets `sources/excerpts/15-*.md`,
  verification records `meta/verifications/15-*.md`, four independent fresh-context source checks,
  and the 47-test lab `code/java-career/`. Observed gates after that batch: 85 verified / 0 outline,
  verify_kb 85 pages / 0 errors, 55 version rows / 493 official sources valid, 70 unit tests OK,
  all 26 labs pass on Java 27 (641 tests), zensical build OK, `git diff --check` OK. See
  `meta/sessions/2026-12-26-career-batch.md`. On 2026-12-28 a review pass corrected the
  artifact count to 19, replaced free-text evidence scope with the `Scope` enum, removed a
  duplicate scorecard rule, and added artifact-level validation plus public-artifact hygiene
  checks; 47 tests and all gates pass. See `meta/sessions/2026-12-28-career-review-fixes.md`.
  Later on 2026-12-28, test-only Career lab helpers and unused Spring starters/actuator config
  were removed; the lab now runs 44 tests (638 total lab tests) and all gates pass. See
  `meta/sessions/2026-12-28-career-lab-cuts.md`.
  - **2026-12-25 Testing Volume 08:** `code/java-testing/` (Java 27, Spring Boot 4.2.1, JUnit 6.1.3, AssertJ 3.27.7, Mockito 5.24.0, Testcontainers 2.0.5, PostgreSQL 19, NetworkNT 3.0.9): 58 tests across `TestingStrategyTest` (5), `JUnit6AssertJTest` (22 including nested soft assertions), `TestcontainersIntegrationTest` (5), `BookControllerSliceTest` (6), `BookRepositorySliceTest` (4), `BookJsonSliceTest` (3), `CatalogClientSliceTest` (2), `ContractTest` (5), `E2eSmokeTest` (3), `PerformanceSmokeTest` (2); strategy artifact `testing/test-strategy.md`; contracts under `src/test/resources/contracts/`.
  - **2026-12-25 Architecture Volume 09:** `code/java-architecture/` (Java 27, Spring Boot 4.2.1, Spring Modulith 2.2.0, ArchUnit 1.5.1, H2): 41 tests across `ModularMonolithTest` (5), `ModulithViolationTest` (2), `ConsumerBoundaryTest` (4 rules), `ModuleEventsIntegrationTest` (2), `ModuleEventsRegistryTest` (1), `ModuleEventsCleanupTest` (1), `CatalogModuleIntegrationTest` (2), `LoanTest` (6), `LoanPersistenceTest` (2), `SendNotificationUseCaseTest` (3), `NotificationControllerTest` (2), `HexagonalArchitectureTest` (6 rules), `ArchitectureArtifactsTest` (5); ADR/trade-off/canvas artifacts under `architecture/`.
  - **2026-12-25 Distributed Systems Volume 10:** `code/java-distributed-systems/` (Java 27, Spring Boot 4.2.1, Resilience4j 2.4.0, Caffeine 3.3.1, PostgreSQL 19.0, Redis 8.12.2, Testcontainers 2.0.5): 40 tests across `FailureModesTest` (5), `HttpTimeoutTest` (2), `QuorumTest` (2), `SagaTest` (3), `ConsistencyIntegrationTest` (5), `ResiliencePatternsTest` (8), `IdempotencyIntegrationTest` (6), `CachingIntegrationTest` (5), and `CatalogCacheUnitTest` (4); verification records under `meta/verifications/10-*.md`.
  - **2026-12-25 Observability & JVM Volume 11:** `code/java-observability/` (Java 27, Spring Boot 4.2.1, Micrometer 1.18.1, Micrometer Tracing 1.8.1, OpenTelemetry 1.68.0, Prometheus registry, ECS structured logging): 41 tests across `CorrelationContextTest` (4), `TelemetryPillarsTest` (3), `BoundedTagsTest` (3), `CatalogMetricsTest` (3), `CatalogObservabilityIntegrationTest` (4), `StructuredLoggingTest` (1), `GcLogParserTest` (3), `GcDiagnosticsTest` (4), `JfrRecorderTest` (3), `DeadlockDetectorTest` (2), `SloTest` (3), `SloAlertEvaluatorTest` (4), and `SloArtifactsTest` (4); artifacts under `observability/`; verification records under `meta/verifications/11-*.md`.
  - **2026-12-26 Build & Delivery Volume 12:** `code/java-build-delivery/` (Java 27, Spring Boot 4.2.1, Spring Web MVC, Actuator, GraalVM runtime hints, SnakeYAML): 40 tests across `BuildPolicyTest` (6), `DockerfileAuditTest` (5), `KubernetesManifestTest` (6), `SpringBootProbesIntegrationTest` (3), `PipelineSecurityTest` (4), `DoraMetricsTest` (2), `SlsaAssessmentTest` (2), `AwsArtifactsTest` (4), `AwsLogicTest` (4), and `NativeImageHintsTest` (4); artifacts under `delivery/`; verification records under `meta/verifications/12-*.md`.
  - **2026-12-26 Spring AI Volume 13:** `code/java-spring-ai/` (Java 27, Spring Boot 4.2.1, Spring AI 2.1.1, Spring Web MVC, Actuator, Validation, MCP annotations): 52 tests across `AiBasicsTest` (8), `ChatClientsAndModelsTest` (9), `RagVectorStoreTest` (8), `ToolCallingAndMcpTest` (9), `AiObservabilityAndEvaluationTest` (9), `AiWebIntegrationTest` (6), and `AiArtifactsTest` (3); artifacts under `ai/`; verification records under `meta/verifications/13-*.md`.
  - **2026-12-26 Engineering Craft Volume 14:** `code/java-engineering-craft/` (Java 27, Spring Boot 4.2.1, Spring Web MVC, Actuator, Validation): 51 tests across `QualityGateTest` (8), `SuppressionAndSonarConfigTest` (5), `ReviewAndGitWorkflowTest` (9), `DocsAndAdrTest` (8), `RefactorCharacterizationTest` (8), `DependencyHygieneTest` (7), `CraftArtifactsTest` (5), and `CraftApplicationTest` (1); artifacts under `quality/`, `review/`, `docs/`, `refactor/`, and `dependencies/`; verification records under `meta/verifications/14-*.md`.
  - **2026-12-26 Career Volume 15:** `code/java-career/` (Java 27, Spring Boot 4.2.1): 44 tests across `CareerLevelsTest` (9), `SystemDesignInterviewTest` (9), `PortfolioAndCommunicationTest` (10), `ContinuousLearningTest` (10), `CareerArtifactsTest` (5), and `CareerApplicationTest` (1); artifacts under `levels/`, `interview/`, `portfolio/`, and `learning/`; verification records under `meta/verifications/15-*.md`.
- **Verified chapters and code:**
  - `book/15-career/` chapters 01–04 (`15.engineering-levels`, `15.system-design-interviews`,
    `15.portfolio-and-communication`, `15.continuous-learning`) + packets
    `sources/excerpts/15-*.md` + verification records `meta/verifications/15-*.md`;
    code `code/java-career/` (44 tests; artifacts under `levels/`, `interview/`,
    `portfolio/`, `learning/`); verified 2026-12-26.
  - `book/00-orientation/` chapters 01–04 (`00.how-to-use-this-atlas`,
    `00.learning-paths`, `00.backend-mental-models`,
    `00.source-tiers-and-verification`) + packets `sources/excerpts/00-*.md` +
    verification records `meta/verifications/00-*.md`; authored and verified
    2026-12-23; reference the 13 labs and repository workflow gates.
  - `book/01-java-27/01-java-27-overview.md` + packet `sources/excerpts/01-java-27-overview.md`
    + verification `meta/verifications/01-java-27-overview.md`; code
    `code/java27-overview/` (Gradle 9.9.4, Java 27, JUnit 6.1.3; 10 tests including
    `Java27PlatformTest` for feature 27, HTTP/3 enum, and default G1; compact source
    example runs). Rewritten 2026-12-23 for Java 27 current capabilities (JDK 26/27 JEPs
    500, 516, 517, 522, 523, 527, 531, 532, 533, 534, 536); packet rewritten.
  - `book/01-java-27/02-language-features.md` + packet
    `sources/excerpts/02-language-features.md` + verification
    `meta/verifications/02-language-features.md`; code `code/java-language-features/`
    (records, sealed types, record patterns, guards, `case null`, unnamed patterns;
    5 tests; latest-only migration 2026-12-23 with JEP 532).
  - `book/01-java-27/03-virtual-threads.md` + packet
    `sources/excerpts/03-virtual-threads.md` + verification
    `meta/verifications/03-virtual-threads.md`; code `code/java-virtual-threads/`
    (virtual-thread fan-out, semaphore limiter, scoped values, named virtual thread;
    6 tests; latest-only migration 2026-12-23 with JEP 533/506/491).
  - `book/01-java-27/04-structured-concurrency-scoped-values.md` + packet
    `sources/excerpts/04-structured-concurrency-scoped-values.md` + verification
    `meta/verifications/04-structured-concurrency-scoped-values.md`; code
    `code/java-structured-concurrency/` (final-API scoped request context plus preview
    `StructuredTaskScope` fan-out, racing, custom joiner, timeout; 11 tests; updated
    2026-12-23 to JEP 533 current API).
  - `book/01-java-27/05-collections-streams-generics.md` + packet
    `sources/excerpts/05-collections-streams-generics.md` + verification
    `meta/verifications/05-collections-streams-generics.md`; code
    `code/java-collections-streams/` (sequenced collections, factories/copies/views,
    PECS generics, lazy streams, `mapMulti`, collectors, gatherers; final APIs only;
    34 tests; latest-only migration 2026-12-23).
  - `book/01-java-27/06-jvm-memory-and-gc.md` + packet
    `sources/excerpts/06-jvm-memory-and-gc.md` + verification
    `meta/verifications/06-jvm-memory-and-gc.md`; code
    `code/java-jvm-memory-and-gc/` (JVM memory and GC facts via
    `java.lang.management` MXBeans plus default-G1 test; deterministic tests only;
    5 tests; updated 2026-12-23 for JEP 523/534/522).
  - `book/01-java-27/07-jvm-performance-profiling.md` + packet
    `sources/excerpts/07-jvm-performance-profiling.md` + verification
    `meta/verifications/07-jvm-performance-profiling.md`; code
    `code/java-jvm-performance-profiling/` (custom JFR event, programmatic `Recording`,
    `RecordingFile.readAllEvents`, `EventStream.openFile`; deterministic tests only;
    3 tests). Covers JIT warmup/tiered compilation, sampling/safepoint bias, JFR
    architecture/APIs/streaming, JDK 27 JEP 536 in-process redaction plus JEP
    518/509/520/515 capabilities, JDK 27 tooling, and JMH trade-offs; 3 tests;
    updated 2026-12-23.
  - `book/02-spring-boot-4-2/01-spring-7-1-boot-4-2-overview.md` + packet
    `sources/excerpts/02-spring-7-1-boot-4-2-overview.md` + verification
    `meta/verifications/02-spring-7-1-boot-4-2-overview.md`; code
    `code/spring-boot-4-2-overview/` (Boot 4.2.1 BOM, `spring-boot-starter-webmvc`,
    MockMvc test; resolves Framework 7.1.1; 1 test; latest-only rewrite 2026-12-23).
  - `book/02-spring-boot-4-2/02-ioc-container-and-beans.md` + packet
    `sources/excerpts/02-ioc-container-and-beans.md` + verification
    `meta/verifications/02-ioc-container-and-beans.md`; code
    `code/java-ioc-container-and-beans/` (Boot 4.2.1 + `spring-boot-starter`; 12 tests
    covering constructor/qualifier DI, `@Primary`/`@Fallback`, bean naming/overriding,
    `BeanRegistrar`, scopes, and lifecycle callback order; verified 2026-12-22; latest-only
    migration 2026-12-23).
  - `book/02-spring-boot-4-2/03-auto-configuration-and-starters.md` + packet
    `sources/excerpts/03-auto-configuration-and-starters.md` + verification
    `meta/verifications/03-auto-configuration-and-starters.md`; code
    `code/java-auto-configuration-and-starters/` (Boot 4.2.1 + `spring-boot-starter`
    + `spring-boot-autoconfigure-processor`; 9 tests covering imports-file discovery,
    user-bean back-off, boolean property, missing class, exclusions, and generated
    metadata; verified 2026-12-22; latest-only migration 2026-12-23).
  - `book/02-spring-boot-4-2/04-web-mvc-and-rest.md` + packet
    `sources/excerpts/04-web-mvc-and-rest.md` + verification
    `meta/verifications/04-web-mvc-and-rest.md`; code `code/java-web-mvc-and-rest/`
    (Boot 4.2.1 + `spring-boot-starter-webmvc` + `spring-boot-starter-validation` +
    `spring-boot-starter-webmvc-test`; 13 tests covering MVC routing, JSON conversion,
    validation, ProblemDetail/advice, 201 Location, 204, 406/415, and API behavior;
    verified 2026-12-22; latest-only migration 2026-12-23).
  - `book/02-spring-boot-4-2/05-configuration-and-profiles.md` + packet
    `sources/excerpts/02-configuration-and-profiles.md` + verification
    `meta/verifications/05-configuration-and-profiles.md`; code
    `code/java-configuration-and-profiles/` (Boot 4.2.1 + `spring-boot-starter` +
    `spring-boot-starter-validation` + configuration processor; 9 tests covering
    record/nested/default/relaxed binding, env-var map keys and test override,
    validation failure root cause, `@Profile` selection/exclusion, config-data
    profile group and CLI precedence, and generated metadata; verified 2026-12-22;
    latest-only migration 2026-12-23).
  - `book/02-spring-boot-4-2/06-spring-boot-testing-overview.md` + packet
    `sources/excerpts/02-spring-boot-testing-overview.md` + verification
    `meta/verifications/06-spring-boot-testing-overview.md`; code
    `code/java-spring-boot-test-slices/` (Java 27 toolchain, Boot 4.2.1 +
    webmvc/validation/data-jpa/jackson/restclient + focused `-test` starters +
    Testcontainers 2.0.5; 21 tests covering `@WebMvcTest`, `@DataJpaTest`,
    `@JsonTest`, `@RestClientTest`, full-context H2 MockMvc/RestTestClient, and
    Spring-managed `@ServiceConnection` PostgreSQL; refreshed for Java 27 and
    latest-only APIs; verified 2026-12-23).
  - `book/03-persistence/01`–`05` + packets `sources/excerpts/03-*.md` +
    verification records `meta/verifications/03-*.md`; code
    `code/java-jpa-hibernate/` (Java 27 toolchain, Spring Boot 4.2.1, Spring Data JPA
    4.2.1, Hibernate ORM 7.4.18.Final, H2 runtime; 24 tests covering persistence
    context/validation, repository queries and projections, transaction/rollback and
    optimistic/pessimistic locking, Hibernate-statistics N+1/batch/entity-graph query
    counts, and `ddl-auto=validate` schema validation; authored and verified
    2026-12-23).
  - `book/04-data-stores/01`–`06` + packets `sources/excerpts/04-*.md` +
    verification records `meta/verifications/04-*.md`; code
    `code/java-data-stores/` (Java 27 toolchain, Spring Boot 4.2.1, PostgreSQL 19.0,
    Redis 8.12.2, MongoDB 9.0.9, MongoDB Java driver 5.17.0, Testcontainers 2.0.5;
    21 tests covering PostgreSQL essentials/indexing/MVCC, Redis cache-aside/TTL/
    invalidation/single-flight/fallback, MongoDB validation/indexes/aggregation/bulk
    writes/replica-set transactions; authored and verified 2026-12-23).
  - `book/05-messaging-eda/01`–`05` + packets `sources/excerpts/05-*.md` +
    verification records `meta/verifications/05-*.md`; code
    `code/java-messaging-eda/` (Java 27 toolchain, Spring Boot 4.2.1, Kafka 4.4.0,
    Kafka Streams 4.4.0, Spring Kafka 4.2.1, Spring AMQP 4.2.1, RabbitMQ 4.4.2,
    AWS SDK SQS 2.61.7, PostgreSQL 19.0, Testcontainers 2.0.5, ElasticMQ 1.6.11;
    21 tests covering Kafka fundamentals, Spring Kafka listeners/errors/DLT,
    Kafka Streams topology/windows/state store, outbox/inbox/saga/transactions,
    RabbitMQ routing/DLX, and SQS visibility/redrive; authored and verified
    2026-12-23).
  - `book/06-api-design/01`–`06` + packets `sources/excerpts/06-*.md` +
    verification records `meta/verifications/06-*.md`; code
    `code/java-api-design/` (Java 27 toolchain, Spring Boot 4.2.1, Spring
    Framework 7.1.1, springdoc-openapi 3.3.1, NetworkNT 3.0.9, Hibernate
    Validator 9.1.6.Final, Spring GraphQL 2.1.1 / GraphQL Java 26.2, Spring gRPC
    1.1.2 / gRPC Java 1.84.1 / Protobuf 4.36.2; 28 tests covering REST
    semantics/idempotency/ETags, ProblemDetail, validation boundaries, API
    versioning/cursor pagination, OpenAPI contract validation/breaking guard,
    GraphQL batch loading, and gRPC unary/streaming/deadline; authored and
    verified 2026-12-23).
  - `book/07-security/01`–`06` + packets `sources/excerpts/07-*.md` +
    verification records `meta/verifications/07-*.md`; code
    `code/java-security/` (Java 27 toolchain, Spring Boot 4.2.1, Spring Framework
    7.1.1, Spring Security 7.2.1, H2; 38 tests covering security filter chains,
    JWT/form-login authentication, tenant/owner/method authorization, OWASP
    headers/CORS/SSRF/SQLi/error controls, password/AES-GCM/key rotation/secret
    masking, and threat-model validation; authored and verified 2026-12-25).
  - `book/12-build-delivery/01`–`06` + packets `sources/excerpts/12-*.md` +
    verification records `meta/verifications/12-*.md`; code `code/java-build-delivery/`
    (Java 27 toolchain, Spring Boot 4.2.1, Web MVC, Actuator, runtime hints, SnakeYAML;
    40 tests covering Gradle policy, Dockerfile hardening, Kubernetes manifests,
    Spring Boot probes, pipeline supply-chain policy, DORA metrics, SLSA levels, AWS
    artifacts/logic, and native-image hints; authored and verified 2026-12-26).
- **Tooling:** `scripts/` — audit_books, audit_bookmarks, check_links, diagnose_links,
  apply_archive, verify_sources, verify_kb, kb_search, build_book_index, official_docs;
  79 unit tests in `tests/`.
- **Rename (2026-12-28):** book renamed to **Java Backend Atlas**; GitHub repo renamed
  to `java-backend-atlas`; all the old name text and Java legacy package paths packages renamed to
  `atlas.*`; details in `meta/sessions/2026-12-28-rename-pipeline-curriculum.md`.
- **Official-docs pipeline (2026-12-28):** `scripts/official_docs.py` (`fetch`,
  `sections`, `search`, `read`); cache in gitignored `sources/official-cache/`.
- **Curriculum proposal (2026-12-28):** `audits/gaps/CURRICULUM_PROPOSAL_2026-12.md`
  proposes volumes 16–19 (React 19.3.1 frontend, hyperscale systems, platform/ops,
  flagship project) and additions to existing volumes; Q12–Q15 approved.
- **Roadmap reorganization (2026-12-28, revision 4, approved):**
  `audits/gaps/ROADMAP_REORGANIZATION_2026-12.md` is now a zero-to-master outline
  of 24 volumes / 213 chapters: 00 Orientation, 01 Computer and Web Foundations,
  02 Developer Toolchain and Engineering Craft, 03 Java Language Foundations,
  04 Java Concurrency and the JVM, 05 Spring Framework and Spring Boot Foundations,
  06 Spring Web, Reactive, and Production, 07 API Design, 08 SQL and Relational Data
  Modeling, 09 PostgreSQL and Data Stores, 10 Persistence: JPA and Hibernate,
  11 Testing, 12 Security, 13 Architecture, 14 Messaging & EDA, 15 Distributed
  Systems, 16 Observability and JVM Operations, 17 Modern Frontend, 18 Delivery and
  Cloud, 19 Platform/Cloud/Operations, 20 Hyperscale, 21 Spring AI, 22 Flagship
  Project: HoldFast, 23 Career. Java and Spring Boot audits: Java had no beginner
  chapters (language basics, OOP, exceptions, generics, lambdas, I/O, threads/JMM,
  class loading/JIT) and Spring had no AOP, events, validation, logging, caching,
  scheduling, Batch, MVC internals, HTTP clients, SSE/WebSocket, Reactor/WebFlux,
  Actuator, or Spring Cloud; revision 3 splits Java into 03/04 and Spring into
  05/06 and adds foundation chapters to every domain. All 85 existing chapters have
  a mapped new home (§6). **Approved by the owner on 2026-12-28.** Revision 4 is
  the volume-by-volume completeness review of volumes 00–23 and all 85 existing
  chapters (§5A): it adds 9 net chapters (204 → 213) — 02.2 Maven, 03.10
  annotations/reflection/proxies, 08.7 database objects, 08.8 SQL transactions, 15.9
  distributed coordination/workflow, 17.4 frontend toolchain, 22.10 HoldFast delivery
  milestone, 23.6 offers/negotiation, and the 23.4 → 23.4/23.5 split — and records
  scope expansions inside existing chapters. Next: structural renumber commit, pilot
  rewrite of 05.2, then volume-by-volume rewrites. The reader-facing copy of the
  full curriculum is `book/curriculum.md` (24 volumes, 213 chapters, linked from
  the site home page). See
  `meta/sessions/2026-12-28-roadmap-reorganization.md`.
- **Search/site:** qmd 2.9.0 local install, collections in `.qmd/index.yml` (book,
  excerpts, official, registry, booktexts); Zensical 0.1.6 in `.venv`, `.site/` builds.
  **Book full-text index (updated 2026-12-21):** `scripts/build_book_index.py` rebuilt
  the 104 active in-scope docs in `sources/booktexts/` (59,947 pages, 1,729 chapter
  markers; gitignored); 13 stale local docs from off-stack archived extracts remain.
  **qmd paths and refresh (2026-12-22):** `.qmd/index.yml` now points at the project
  folder (local-only config); `qmd update` indexed 235 documents across book,
  excerpts, official, registry, and booktexts 104 active books, and dropped the 13
  stale off-stack booktexts docs from the qmd collection (local extracted files
  remain).
  **Vector embeddings (updated 2026-12-22):** the background `qmd embed` run finished
  with exit 0: 4,719 chunks from 67 documents embedded; 37 chunks failed after retries
  because the LLM session expired (`bc99872a72dc.md#657-664` and 29 more), leaving 4
  documents pending. `qmd status` at end: 235 files indexed, 73,227 embedded vectors,
  610.5 MB (`.qmd/index.sqlite`), 4 pending. Re-run `npx qmd embed` to finish pending
  chunks; no cloud jobs active. The original Kaggle T4 run embedded 68,214 chunks from
  110 documents in 59m 07s; Kaggle snapshot dataset and temporary kernels were deleted.
- **Cloud:** Kaggle GPU embedding run completed 2026-12-18; no active cloud jobs.
  Templates, runbooks, and the working setup in
  `cloud/qmd-booktexts-embedding-gpu.md` remain for future approved jobs.

## Pending / next

0. **Tracks B–F (roadmap):** Track A refresh done 2026-12-20 (Java 27 GA / Boot 4.2.1 /
   bookmark source moved to `Projects/Bookmark`; book registry reconciled to 177 active
   + 87 archived; all gates pass). Track D first pass done (2,381 stars audited
   read-only; proposals need owner approval; manual duplicate/`other` review done
   2026-12-22: 10 proposed unstar, 34 kept, 0 unresolved, still pending owner approval).
   Track F memory done (Basic Memory project `central` at `~/.agents/memory`, MCP
   configured for OpenCode/Codex/Freebuff, global AGENTS updated). Tools are installed
   and smoke-tested: Vale 3.32.0, lychee 0.24.2 (mise), markdownlint-cli2 0.25.0
   (devDependency), graphifyy CLI (code graph trial passed; docs graph needs a model
   backend). Track B book ratings/gap audit done 2026-12-21 (104 books rated/reviewed;
  no new archive candidates; 2 new books extracted/indexed). Track C bookmark triage
  done 2026-12-21, refreshed 2026-12-22, and the 47 `_Review/Suggested` links
  triaged 2026-12-28 (33 moved, 14 left; 23 `_Review` links triaged from the
  20/12–21/12 exports; 10 new `_Review` links from the 22/12 export pinned, 2,119
  anchors, 53/53 pipeline verify; Bookmark repo commit `65beaf0`). See
  `meta/sessions/2026-12-20-audit-refresh-stars-memory.md`,
  `meta/sessions/2026-12-21-bookmark-triage.md`,
  `meta/sessions/2026-12-22-bookmark-triage.md`,
  `meta/sessions/2026-12-28-bookmark-suggested-triage.md`,
  `meta/sessions/2026-12-21-track-b-book-ratings.md`, and
  `meta/sessions/2026-12-22-track-d-stars-review.md`.
1. **Latest-only and outline authoring (owner direction 2026-12-23):** old-version
   content and the Boot 3-to-4 migration outline are deleted; 81 chapters are verified.
   Remaining work: author the 4 current outlines into verified chapters in batches
   (packet, draft, lab, independent verification). Volumes 03 Persistence, 04 Data
   Stores, 05 Messaging & EDA, 06 API Design, 07 Security, 08 Testing, 09 Architecture,
   10 Distributed Systems, 11 Observability & JVM, 12 Build & Delivery, 13 Spring AI,
   and 14 Engineering Craft are complete; see their session logs.
2. **4 detailed-outline chapters** remain to be researched, drafted, independently
   verified, and given runnable Gradle examples. Their detailed outlines are ready
   (see `meta/sessions/2026-12-22-outline-deepening.md`); draft to the deeper
   standard in `meta/style-guide.md` and `meta/authoring-protocol.md`.
3. **YouTube retry (optional):** 93 videos remain IP-rate-limited (HTTP 429) after the
   2026-12-18 IPv4 retry; fetch later or via a caption API. These are tier-3 sources only.
4. **Bookmark link follow-up (optional):** 17 non-(bot/WAF/local DNS) links were
   browser-checked on 2026-12-21: 14 load in Chromium; `polymarket.com` is a local
   DNS intercept (public DNS works; keep); NodeFlair salary URL (ID 1184) and IELTS
   speaking band descriptors PDF (ID 83) were approved for removal and added to
   `deletions.csv` on 2026-12-21 alongside dead 404 ID 312 and broken IDs 531, 600,
   1164, 1637. 2026-12-22 diagnosis covers all 2,119 curated URLs (129 non-OK, 0
   dead); 94 bot/WAF-blocked links remain unverified. The raw Chrome export still
   holds deletion-list IDs 1184 and 83 until the owner re-imports
   `bookmarks_organized.html`.
5. **Cloud uploads:** only with explicit approval per job; default local extraction.

## Gates

```bash
python3 scripts/verify_kb.py
python3 scripts/verify_sources.py
python3 -m unittest discover -s tests -v
.venv/bin/zensical build
(cd code/java27-overview && ./gradlew build)
(cd code/spring-boot-4-2-overview && ./gradlew build)
(cd code/java-language-features && ./gradlew build)
(cd code/java-virtual-threads && ./gradlew build)
(cd code/java-structured-concurrency && ./gradlew build)
(cd code/java-collections-streams && ./gradlew build)
(cd code/java-jvm-memory-and-gc && ./gradlew build)
(cd code/java-jvm-performance-profiling && ./gradlew build)
(cd code/java-ioc-container-and-beans && ./gradlew build)
(cd code/java-auto-configuration-and-starters && ./gradlew build)
(cd code/java-web-mvc-and-rest && ./gradlew build)
(cd code/java-configuration-and-profiles && ./gradlew build)
(cd code/java-spring-boot-test-slices && ./gradlew build)
(cd code/java-jpa-hibernate && ./gradlew build)
(cd code/java-data-stores && ./gradlew build)
(cd code/java-messaging-eda && ./gradlew build)
(cd code/java-api-design && ./gradlew build)
(cd code/java-security && ./gradlew build)
(cd code/java-testing && ./gradlew build)
(cd code/java-build-delivery && ./gradlew build)
(cd code/java-spring-ai && ./gradlew build)
(cd code/java-engineering-craft && ./gradlew build)
(cd code/java-architecture && ./gradlew build)
vale book/01-java-27/01-java-27-overview.md          # smoke
./node_modules/.bin/markdownlint-cli2 'book/01-java-27/*.md'  # smoke
lychee --config lychee.toml book/00-orientation/README.md # smoke
npx qmd update && npx qmd search "Java 27" --json -n 3
npx qmd search "virtual threads" -c booktexts -n 3
```

## Active roadmap (2026-12-20)

Owner decisions: order A -> D -> F first, then B -> C. Baseline commit `161637d` on
`phase-0-foundation` (no push). Unstar only via approved manifest. Bookmarks: move only
off-stack technical links to `Archive`; leave personal/IELTS/non-programming as-is.
Memory: global AGENTS.md + Basic Memory MCP. Tools approved: Vale, markdownlint, lychee,
and a small Graphify trial.
