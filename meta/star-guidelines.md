# GitHub Star Guidelines

Snapshot policy for the owner's 2,381 starred repositories (audited 2026-12-20).
Starring is a curation decision, not a bookmark dump: every star should stay useful,
current, and distinct.

## When to star a new repository
1. **Purpose** — it solves a real problem the owner works with (Java, Spring Boot,
   backend, data stores, messaging, security, testing, delivery, architecture, CS
   fundamentals) or is a high-value general engineering reference.
2. **Official or proven maintainer** — prefer official org/foundation repos
   (spring-projects, apache, openjdk, kubernetes, postgres, redis, etc.) or authors with
   a clear track record.
3. **Popularity floor** — at least ~500 stars, or at least ~100 stars when the repo is
   new (under 12 months) and from an official/known maintainer. Low-star repos stay only
   if the owner actively uses them or they are official reference material.
4. **Alive** — pushed within the last 12 months, or clearly a finished classic that
   still matters (for example a specification or a lasting book companion).
5. **Not a duplicate** — star the canonical/upstream project, not a fork or a copy.
   Prefer the current tool over a superseded one (for example a maintained successor).
6. **Licensing and safety** — free to use, readable source, no sketchy binaries.
7. **Read first** — star after opening the README or docs and confirming the value, not
   from a headline or list screenshot.

## When to review or unstar
- **Archived** — remove unless it is a lasting classic/reference still used.
- **Fork** — unstar the fork; star the upstream if it is valuable.
- **Stale > 2 years** — review; drop abandoned tools, keep timeless references.
- **Low popularity** — fewer than 50 stars and older than 2025: drop unless official or
  actively used.
- **Superseded/duplicate** — keep the better-maintained option; drop the replaced one.
- **No longer relevant** — interests change; remove noise so search and recommendations
  stay useful.

## Process
1. Refresh metadata: `gh api 'user/starred?per_page=100' --paginate -H 'Accept: application/vnd.github.star+json' > sources/stars/starred.json`.
2. Run `python3 scripts/audit_stars.py` to refresh `audits/stars/` reports, category
   lists and `unstar-proposal.json` / `.md` (objective flags merged with manual verdicts
   from `audits/stars/subjective-review.json`).
3. Owner reviews `audits/stars/unstar-proposal.md` and approves a manifest.
4. Back up the star list (`sources/stars/starred.json` + unstar manifest) before any
   unstar action.
5. Unstar only the approved list. Never bulk-unstar without approval.

## Category folders (snapshot 2026-12-20)
Categories: `java-jvm-backend`, `go`, `rust`, `c-cpp`, `python`, `dotnet`, `php`,
`js-ts-frontend-web`, `databases-data`, `messaging-streaming`, `cloud-devops-infra`,
`observability-sre`, `security`, `testing-qa`, `ai-ml`, `architecture-se`,
`cs-fundamentals`, `dev-tools-cli`, `mobile-desktop`, `learning-resources`, `other`.
Lists live in `audits/stars/categories/<category>.md`; machine-readable mapping is
`audits/stars/star-categories.json`. Classification is keyword/heuristic; manual review
of `other` and duplicate-name groups is the next step.
