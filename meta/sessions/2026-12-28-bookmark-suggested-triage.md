# Session 2026-12-28 — `_Review/Suggested` Bookmark Triage

## Done

- Triaged the 47 `_Review/Suggested` links through the owner's pipeline in
  `/home/phuochoan/Projects/Bookmark/`; raw Chrome exports and stars were not
  modified.
- Approved 33 links that fit existing chapters/leaves and pinned them by exact URL
  in `classify_pins.py` (`SUGGESTED_PINS`), which `classify.py` applies only to rows
  whose old folder is `_Review / Suggested`: Bedrock, Anthropic prompt engineering,
  Kafka, Gemini, GitHub Actions, Gradle, Helm, Hibernate ORM, Hugging Face LLM
  course, Jakarta EE, JUnit, LangChain, LlamaIndex, Micrometer, MCP, OpenAI
  Cookbook, OpenAI Evals, OpenID Connect Core, OpenJDK JEP index, OpenTelemetry
  Java, Prompt Engineering Guide, Spring Authorization Server, Spring Boot/Data
  JPA/Framework/Security references, Spring Initializr, Testcontainers, EKS, AWS
  Well-Architected, Grafana, Prometheus, and MongoDB Manual.
- Left 14 links in `_Review/Suggested` because they do not fit an existing leaf or
  chapter: Airflow, ClickHouse, CNCF Curriculum, dbt, DuckDB, Made With ML, Azure
  Architecture Center, Cloudflare Developers, Google Cloud, Istio, Terraform,
  Elasticsearch, Neo4j, SQLite.
- `hibernate.org` moved from `ONE_HOST_LEAF` to a grouped URL pin (home page + ORM
  documentation, both `J_ORM`); `aistudio.google.com` joined `PIN_GROUPS`. Removed
  phrases that stopped being zero-hit or single-match from `taxonomy.py` and
  `unused_phrases.txt`.
- Updated `build.py` so approved suggestions are not counted as dropped, and
  `pre_import_check.py` so an exported `_Review / Suggested` link approved into a
  real leaf is an expected move; added regression tests for both moves and for
  `SUGGESTED_PINS` targets.
- Regenerated curated tree, `CAY_THU_MUC.md`, `TIM_O_DAU.md`, audit CSVs and docs;
  committed locally in `Projects/Bookmark`: `65beaf0 Triage 33 _Review/Suggested
  bookmarks into topic leaves` (not pushed).
- KB side: reran `scripts/audit_bookmarks.py`; regenerated
  `sources/registry/bookmarks.json`, `audits/bookmarks/BOOKMARKS_AUDIT.md`,
  `audits/bookmarks/archive-proposal.md`. KB registry: **2,119 anchors = 2,105 real
  bookmarks (2,104 categorized + 1 `_Review/Archive`) + 14 `_Review/Suggested`**;
  237 folders; personal 304; topics `architecture-cs` 476, `other-languages` 351,
  `personal` 304, `dev-tools` 229, `java-spring` 229, `devops-cloud` 219,
  `learning` 119, `career` 106, `database` 71, `review` 15. Updated
  `tests/test_audit_bookmarks.py`, `audits/README.md`,
  `audits/gaps/GAP_ANALYSIS.md`, `meta/STATE.md`, and `NEXT-SESSION.md`.

## Verification

- Bookmark repo on the 12/22 snapshot: `test_doc_counts.py` 61/61,
  `test_pin_scope.py`, `test_pre_import_check.py`, `test_one_host_leaf.py`,
  `test_source_pick.py`, and `verify.py` 53/53 passed; `git diff --check` clean.
- KB repo: `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`,
  `python3 -m unittest discover -s tests -v`, `.venv/bin/zensical build`, and
  `git diff --check`.
- Could not rerun the full pipeline `check.py` or `pre_import_check.py` against the
  12/22 export at the end of the session: while the session ran, the owner's raw
  Chrome export was replaced by a newer `bookmarks_12_28_26.html` (2,285 anchors:
  180 new URLs, 175 in `_Review`; 16 old URLs absent). That new export was left
  untouched and is not synced.

## Open / notes

- New raw export `bookmarks_12_28_26.html` needs an owner-approved sync/triage
  before the curated tree can import it; 175 new `_Review` links exceed the 40-link
  leaf cap on `Uncategorized` if synced without classification.
- 14 `_Review/Suggested` links remain in the curated tree as listed above.
- Local commits only; no push.
