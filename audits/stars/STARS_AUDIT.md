# GitHub Stars Audit

- Audited starred repos: **2381** (snapshot 2026-12-20)
- Categories used: **21**
- Objective unstar candidates (`recommend_unstar`): **4**
- Objective review candidates (`review`): **30**
- Duplicate-name groups to inspect: **36**
- Manual review (2026-12-22): **10** proposed unstar, **34** kept, **0** unresolved

> No GitHub state was changed. `unstar-proposal.json` / `.md` are proposals that
> require owner approval; a backup of the full star list is exported before any
> unstar command runs.

## Categories

| Category | Repos | Share |
|---|---:|---:|
| `java-jvm-backend` | 317 | 13.3% |
| `go` | 394 | 16.5% |
| `rust` | 101 | 4.2% |
| `c-cpp` | 78 | 3.3% |
| `python` | 53 | 2.2% |
| `dotnet` | 73 | 3.1% |
| `php` | 16 | 0.7% |
| `js-ts-frontend-web` | 193 | 8.1% |
| `databases-data` | 126 | 5.3% |
| `messaging-streaming` | 30 | 1.3% |
| `cloud-devops-infra` | 276 | 11.6% |
| `observability-sre` | 43 | 1.8% |
| `security` | 61 | 2.6% |
| `testing-qa` | 22 | 0.9% |
| `ai-ml` | 258 | 10.8% |
| `architecture-se` | 39 | 1.6% |
| `cs-fundamentals` | 54 | 2.3% |
| `dev-tools-cli` | 96 | 4.0% |
| `mobile-desktop` | 63 | 2.6% |
| `learning-resources` | 77 | 3.2% |
| `other` | 11 | 0.5% |

Category folders: `audits/stars/categories/<category>.md` (one list per category).

## Languages

| Language | Repos |
|---|---:|
| Go | 769 |
| Java | 425 |
| TypeScript | 195 |
| Rust | 174 |
| Python | 165 |
| C++ | 98 |
| JavaScript | 97 |
| C# | 80 |
| unknown | 77 |
| C | 76 |
| Shell | 35 |
| Kotlin | 21 |
| PHP | 14 |
| Jupyter Notebook | 14 |
| HTML | 13 |
| Ruby | 12 |
| CSS | 9 |
| Markdown | 8 |
| Scala | 8 |
| Lua | 8 |

## Objective unstar rules

- **R1 archived** — archived repo; confirm it is not a lasting classic/reference.
- **R2 fork** — starred repo is a fork; star the upstream instead.
- **R3 stale** — no push for more than 2 years; many high-star classic lists are fine to keep.
- **R4 low popularity** — fewer than 50 stars and created before 2025; verify value or drop.
- **R5 duplicate names** — same repo basename from different owners; inspect for replaced/superseded tools.

Subjective duplicate/quality review (better alternative exists, obsolete tool, low value)
lives in `subjective-review.json` and is merged into `unstar-proposal.json` / `.md`;
nothing is unstarred before owner approval.

## Status

- Step 1 (this report): metadata audit and category folders, read-only — done 2026-12-20.
- Step 2: manual review recorded in `subjective-review.json` (2026-12-22) — done;
  owner approval pending.
- Step 3: backup star list, then unstar only the owner-approved manifest — pending owner approval.
