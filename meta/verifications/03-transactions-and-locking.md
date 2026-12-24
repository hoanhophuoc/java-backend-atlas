---
chapter: 03.transactions-and-locking
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Transactions, Isolation Levels, and Locking

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Proxy-mode `@Transactional` intercepts only external calls; self-invocation bypasses it. | Spring Framework reference, Using @Transactional | yes |
| 2 | Checked exceptions do not roll back by default; `rollbackFor`/`noRollbackFor` configure rules. | Spring Framework reference, Rolling Back a Declarative Transaction | yes |
| 3 | `PROPAGATION_REQUIRED` participates in an existing transaction; participating scope uses outer isolation/timeout/read-only by default. | Spring Framework reference, Transaction Propagation | yes |
| 4 | Default propagation is `REQUIRED`, isolation `DEFAULT`, timeout `-1`. | Spring Framework transaction settings reference | yes |
| 5 | Optimistic locking checks conflicts at flush/commit; pessimistic write requests an explicit database write lock (for example `SELECT ... FOR UPDATE`). | Hibernate ORM 7.4 User Guide, Locking | yes (wording qualified after verifier finding) |
| 6 | Lab proves rollback rules, dirty-checking version increment, stale-version optimistic failure, and pessimistic update. | `TransactionAndLockingTest` local run | yes |

## Code and gates

- [x] `TransactionAndLockingTest`: 6 tests pass in a full `@SpringBootTest` on H2.
- [x] `./gradlew --no-daemon test build` — 24 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

- Verifier recommended qualifying `@Version` as applying to entities that map it, and qualifying pessimistic SQL as dialect-dependent. Chapter wording updated; no behavioral change to tests.
- Verifier noted Spring Framework 7.1 reference is a development line; the repository pins Framework 7.1.1 / Boot 4.2.1 and the lab resolves those versions.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
