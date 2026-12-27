---
chapter: 15.system-design-interviews
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: System Design Interviews

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | AWS Well-Architected has six pillars; defines best practice and availability; trade-offs depend on business context; risk levels high/medium/low | AWS definitions | yes | Minor nuance: low risk is progression/non-mandatory rather than an issue item; chapter does not enumerate risk levels. |
| 2 | AWS general design principles include stop guessing capacity, test at production scale, automate with architectural experimentation, drive architectures using data | AWS general design principles | yes | Four of six cited principles confirmed; "include" is accurate. |
| 3 | Azure design principles core/operational/strategic lists; self-healing with retries/health checks/circuit breakers/bulkheads; async/eventual consistency; partition keys avoid hotspots | Azure design principles | yes | Page carries an AI-assistance note; chapter uses the principles as architecture prompts, not a sole standard. |
| 4 | Google SRE: SLI is a quantitative measure (latency, error rate, throughput); SLO is target value/range for SLI; 100% SLO unrealistic/undesirable; error budget; choose just enough SLOs; refine targets; SLA contract with consequences | Google SRE SLO | yes | Confirmed. |
| 5 | Google SRE overload: overload inevitable; criticality values CRITICAL_PLUS/CRITICAL/SHEDDABLE_PLUS/SHEDDABLE; lower criticalities rejected sooner; retry budget up to 3 attempts; per-client retry ratio 10%; provisioned task keeps rate/latency under excess load | Google SRE handling overload | yes | Confirmed. |
| 6 | Google re:Work structured interviewing: four aspects; poor/borderline/solid/outstanding anchors; behavioral vs hypothetical; predetermined follow-ups; role-related knowledge, problem solving, leadership | Google re:Work guide | yes | Confirmed. |
| 7 | PostgreSQL 19 released 2026-11-19; REPACK and REPACK (CONCURRENTLY); WAIT standby read-your-writes; logical sequence replication; pg_plan_advice/pg_stash_advice | PostgreSQL 19 release notes | yes | Confirmed. |
| 8 | Kafka 4.4.0 released 2026-10-22 with 25 KIPs and 963 commits since 4.3.0; KIP-1191 share-group DLQ after max delivery count/rejection once share.version is 2 | Kafka 4.4 announcement | yes | Confirmed. KRaft-only came from the upgrade guide, not the announcement; removed from chapter/packet table wording to attribute exactly. |
| 9 | Capacity arithmetic: URL shortener example yields 231.5 average QPS, 694.4 peak QPS, 1,388.9 headroom QPS, 625.0 read QPS, 69.4 write QPS, 5.475e12 bytes = 5,099.0 GiB = 4.98 TiB | Local formula and verifier recomputation | yes (fixed) | Read/write split applies to peak before headroom; GiB corrected from 5,098.9 to 5,099.0. |
| 10 | Lab: 47 tests total; `SystemDesignInterviewTest` 10 tests; artifacts framework/cheatsheet/scorecard/worked designs | Local build | yes (local) | Verifier could not access repository files; local build gate confirms 47 tests, 0 failures. |

## Version-specific checks

- [x] Pinned versions exist and are current: Java 27, Spring Boot 4.2.1, Gradle 9.9.4, PostgreSQL 19.0, Kafka 4.4.0.
- [x] Current PostgreSQL 19 and Kafka 4.4 capabilities are stated from their release notes/announcement; no legacy/deprecated/removed guidance is taught.
- [x] No claim of distributed exactly-once without idempotency; chapter states at-least-once plus idempotency.

## Code checks

- [x] `CapacityEstimator` models average/peak/read/write/headroom and replicated retention storage; `DesignAnswerValidator` requires all 11 design sections and two trade-offs; `ScorecardValidator` enforces all 7 dimensions, notes, and recommendation consistency.
- [x] Worked designs cover URL shortener, notification fan-out, and order/payment idempotency with assumptions, failures, security, trade-offs, and evolution.
- [x] `cd code/java-career && ./gradlew --no-daemon clean test build` — 47 tests, 0 failures.

## Findings

1. [minor, applied] Corrected binary storage rounding from 5,098.9 GiB to 5,099.0 GiB in chapter, estimation cheat sheet, and packet.
2. [minor, applied] Clarified that read/write QPS split is applied to peak QPS before the 2x headroom factor; headroom is additional capacity above peak.
3. [minor, applied] Removed the KRaft-only attribute from Kafka 4.4 table/packet wording because the 4.4 release announcement does not state it; the chapter now cites only announcement-supported capabilities in that table.

## Verdict

pass — all externally checkable claims match official AWS, Azure, Google SRE/re:Work, PostgreSQL 19, and Kafka 4.4 sources; precision fixes applied; local gate confirms 47 tests with 0 failures.
