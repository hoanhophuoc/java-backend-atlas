---
id: 14.code-review-and-git-workflow
title: Code Review and Git Workflow
part: 14-engineering-craft
chapter: 2
level: junior
status: outline
verified_at: null
versions: {}
sources: []
prerequisites: []
related: []
tags:
- git
- code-review
---

# Code Review and Git Workflow

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** review and version-control habits determine defect escape, knowledge sharing, and reversal safety; poor reviews slow teams or rubber-stamp bugs.
- **Mental model:** small change → clear intent/PR description → automated checks → focused review (correctness/security/design/tests/readability) → merge strategy/history → feedback loop.
- **Learning outcomes:** write focused PRs/commits; review effectively; choose Git workflows/merge strategies; resolve conflicts/rewrites safely; respond to review feedback.
- **Prerequisites / artifact:** Git basics, testing/CI; lab with PR review exercise, commit history cleanup, and workflow policy.

## 2. How it works (deep dive)

- PR design: small focused changes, problem/context/alternatives, screenshots/tests evidence, linked issues, risk/rollback notes, splitting large PRs (stacked/feature flags).
- Review craft: correctness, edge cases, security/authz, data/transactions, concurrency, error handling, performance, tests/assertions, readability, API/backward compatibility; asking questions vs demands; severity labels; avoiding nitpicks/bikeshedding.
- Reviewing tests: meaningful assertions, missing negative cases, test brittleness; mutation/coverage hints.
- Author response: clarify intent, resolve vs discuss, small follow-up commits, re-request review, thank/summarize; addressing all comments without defensiveness.
- Git fundamentals: commits, branches, remotes, merge vs rebase, fast-forward, squashing, cherry-pick, tags; reflog/recovery; avoiding rewriting shared history.
- Workflows: trunk-based with short-lived branches/feature flags, GitHub Flow, GitLab Flow, Git Flow trade-offs; release branches/hotfixes; branch protection/required checks.
- Commit hygiene: atomic commits, message format (Conventional Commits/imperative why), signing, co-authors; history that supports bisect/revert.
- Merge/conflict handling: rebase conflicts, merge commits, lockfiles/generated files, semantic conflicts, resolving without losing changes; rebase vs merge team policy.
- Automation: linters/formatters/tests/CI gates, code owners, PR templates, review SLAs, stacked PR tools; avoiding bottleneck reviewers.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Git, GitHub/GitLab flow/tooling, Gradle/Java 25 CI checks, conventional commits/release tooling if used; examples tied to Boot 4.2 repo.
- **Guided labs:** review a seeded buggy PR with checklist; clean up messy history interactively (local); resolve a conflict; configure PR template + required checks; compare merge/rebase/squash history outcomes.
- **Best practices:** small PRs; intent/why in description; review with checklist; automated style/tests first; trunk-based + feature flags; protect main; no force-push shared branches.
- **Artifact (planned):** PR template, review checklist, Git workflow policy, commit-message examples — not written.

## 4. What changed, deprecated, or removed

- Git hosting platform features (protected branches/rulesets, required checks, merge queue), GitHub Actions/CI defaults; verify provider docs.
- Conventional Commits/commit signing/release tooling versions; update examples.
- Git advice tied to old branching models/PR processes; mark platform-specific items clearly.

## 5. Alternatives and trade-offs

- **Trunk-based vs Git Flow:** trunk-based gives fast integration/simple history but needs feature flags/strong CI; Git Flow supports parallel releases but long branches/merge pain.
- **Merge commit vs squash vs rebase:** merge preserves history/branches; squash gives clean main; rebase gives linear history but rewrites; choose consistent team policy.
- **Small PRs vs big batch:** small PRs review faster/lower risk but more overhead; large PRs fewer reviews but poor review quality.
- **Synchronous review vs pair/mob:** async review scales but delays/context loss; pairing gives fast feedback at time cost.
- **Strict branch protection vs speed:** protection prevents breaks but adds latency; use merge queue/automation to balance.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Feature/bug fix | Small PR + clear why + tests | Huge mixed refactor+feature PR |
| Shared branch history | Merge/rebase only own branch; don't force-push main | Rewriting others' commits |
| Main history | Team-consistent squash/rebase/merge policy | Mixed noisy history |
| Long feature | Feature flag/trunk short-lived branches | Months-long merge branch |
| Review comments | Separate blockers vs suggestions + author replies | Silent dismissal/rubber stamp |

## 7. Production checklist

- [ ] PR template/checklist + required CI checks/code owners configured.
- [ ] Branch protection/rules and merge strategy documented.
- [ ] Commit/PR conventions followed; secrets/signing handled.
- [ ] Review SLAs and escalation/avoid single-reviewer bottleneck.
- [ ] Release/hotfix/rollback workflow defined.

## 8. Pitfalls

1. **Rubber-stamp or giant PR reviews** — bugs slip; small PRs + checklist + automation.
2. **Bikeshedding style** — automation handles format; reviewers focus on correctness/design.
3. **Force-push shared branches** — lost work/confusion; protect main/rebase only own branch.
4. **Secrets committed** — credentials leak; pre-commit/secret scanning + rotation.
5. **Review only code, not tests/security/rollback** — hidden risks; include in checklist.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** seeded bad PR + review checklist exercise, history cleanup example, conflict resolution/merge-strategy comparison, PR template/workflow policy.
- **Evidence required at verification:** git commands/output evidence, artifact review, and official Git/provider docs.

## 10. Self-check

1. What makes a PR easy to review well?
2. How do merge, squash, and rebase affect history and collaboration?
3. When is trunk-based development appropriate?
4. How should you separate blocking comments from suggestions?

## 11. Sources

- **Target official sources:** Git docs, GitHub/GitLab review/branch protection docs, Conventional Commits, Google engineering practices review guide.
- **Volume books:** Pro Git; Software Engineering at Google; The Pragmatic Programmer; Accelerate.
- **Packet plan:** create `sources/excerpts/14-code-review-and-git-workflow.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
