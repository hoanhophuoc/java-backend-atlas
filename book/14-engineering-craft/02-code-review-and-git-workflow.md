---
id: 14.code-review-and-git-workflow
title: Code Review and Git Workflow
part: 14-engineering-craft
chapter: 2
level: junior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  gradle: "9.9.4"
  spring-boot: "4.2.1"
  conventional-commits: "1.0.0"
sources:
  - id: conventional-commits
    type: official
    locator: "Conventional Commits 1.0.0"
    url: "https://www.conventionalcommits.org/en/v1.0.0/"
  - id: google-eng-practices-review
    type: official
    locator: "Google Engineering Practices: Code Review"
    url: "https://google.github.io/eng-practices/review/"
  - id: google-eng-practices-standard
    type: official
    locator: "The Standard of Code Review"
    url: "https://google.github.io/eng-practices/review/reviewer/standard.html"
  - id: google-eng-practices-looking-for
    type: official
    locator: "What to Look For In a Code Review"
    url: "https://google.github.io/eng-practices/review/reviewer/looking-for.html"
  - id: google-eng-practices-developer
    type: official
    locator: "The CL Author Guide"
    url: "https://google.github.io/eng-practices/review/developer/"
  - id: github-merge-queue
    type: official
    locator: "GitHub Docs: Managing a merge queue"
    url: "https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/configuring-pull-request-merges/managing-a-merge-queue"
  - id: github-protected-branches
    type: official
    locator: "GitHub Docs: About protected branches"
    url: "https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches"
  - id: git-docs
    type: official
    locator: "Git reference documentation"
    url: "https://git-scm.com/docs"
  - id: pro-git
    type: official
    locator: "Pro Git book"
    url: "https://git-scm.com/book/en/v2"
  - id: packet-14-code-review
    type: internal
    locator: "sources/excerpts/14-code-review-and-git-workflow.md"
prerequisites: []
related:
  - 14.code-quality-and-sonarqube
  - 14.technical-writing-and-adrs
tags:
  - git
  - code-review
  - workflow
---

# Code Review and Git Workflow

> **TL;DR.** Review exists to keep code health improving. Small changes with clear intent, tests, and rollback notes get better reviews than giant batches [Google review standard](https://google.github.io/eng-practices/review/reviewer/standard.html). Use Conventional Commits 1.0.0 so history is machine-readable and revert-friendly [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/), protect `main`, let automation handle formatting/tests, and use a merge queue when PR volume is high [GitHub merge queue](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/configuring-pull-request-merges/managing-a-merge-queue). The lab `code/java-engineering-craft/` encodes and tests commit, PR, checklist, and branch rules with 51 tests.

## 1. Why it matters / mental model

A code review is a quality and knowledge-sharing system, not a gatekeeping ritual. Google's review guide states its purpose plainly: make sure the overall code health of the codebase improves over time, and favor approving a change once it definitely improves code health even if it is not perfect [Google review standard](https://google.github.io/eng-practices/review/reviewer/standard.html). Git history is the other half: it records why a change happened and makes reverting, bisecting, and releasing safe.

Mental model:

1. **Small change:** one problem, one behavior change, one PR.
2. **Intent:** title follows Conventional Commits; description states problem, change, tests, risk, and rollback.
3. **Automation first:** formatting, static analysis, tests, and build run before a human spends attention.
4. **Focused review:** design, functionality, complexity, tests, security, readability, rollback.
5. **Merge strategy:** squash/rebase/merge policy produces a history that can be bisected and reverted.
6. **Feedback loop:** author replies, fixes, and re-requests; reviewer learns context and approves.

Learning outcomes:

- write focused PRs and commits with a clear problem statement and verification evidence;
- review for design, correctness, edge cases, security, tests, readability, and rollback rather than style nits;
- choose and configure a Git workflow (trunk-based, GitHub Flow, release branches);
- compare merge commit, squash, and rebase; resolve conflicts safely without rewriting shared history;
- automate PR checks, branch protection, code owners, and merge queues.

Prerequisites: basic Git and testing. Artifacts live in `code/java-engineering-craft/review/`.

## 2. How it works (deep dive)

### PR design

A reviewable PR is small, single-purpose, and explains itself. Large PRs hide bugs in noise and make rollback risky. The lab enforces a practical ceiling: 25 changed files and 500 changed lines block a PR, with a suggestion at 15 files (`PullRequestPolicy`).

The description must include:

- **Problem** — user or system problem, linked issue;
- **Change** — what changed and which alternatives were rejected;
- **Tests** — commands and evidence, including failure paths;
- **Risk / Rollback** — what can break and how to revert or disable it.

For `feat` and `fix` PRs the lab requires a linked issue and either tests added or explicit test evidence; a `chore` PR with no behavior change is not forced into fake tests. The PR template in `review/pull_request_template.md` mirrors these sections.

Split large work by behavior boundary or stacked PRs, and separate refactoring from feature changes. Google's guide warns that mixing a major reformat with functional changes makes review and rollback harder [Google looking-for](https://google.github.io/eng-practices/review/reviewer/looking-for.html).

### Review craft

Google's reviewer guide lists the dimensions to inspect: design, functionality, complexity, tests, naming, comments, style, consistency, documentation, and every line [Google looking-for](https://google.github.io/eng-practices/review/reviewer/looking-for.html). Turn that into a practical checklist:

- **Correctness:** does the code do what the description claims? Edge cases, null/empty, integer overflow, rounding, time zones, retries.
- **Security:** input validation at the boundary, authorization checks, secret handling, injection sinks.
- **Concurrency/data:** shared mutable state, transaction boundaries, idempotency, race conditions.
- **Tests:** do assertions prove behavior? Is there a negative case? Would the test fail if the code were wrong? Tests belong in the same PR unless the change is an emergency [Google looking-for](https://google.github.io/eng-practices/review/reviewer/looking-for.html#tests).
- **Readability/design:** clear names, small functions, no speculative abstraction, comments explain why not what.
- **Compatibility/rollback:** public API changes, migrations, feature flags, revert path.
- **Documentation:** README/ADR/runbook updated when build, test, or operations change.

Label comments by intent: `blocker:` for correctness/security/data loss, `suggestion:` for optional improvements, `question:` for missing context, `Nit:` for cosmetic polish [Google review standard](https://google.github.io/eng-practices/review/reviewer/standard.html). Do not block on personal style preferences when automated formatting and the style guide already decide.

### Author response

Authors should make the reviewer's job easy: explain intent, point to verification, and answer questions with evidence. When a blocker is valid, fix it in a small follow-up commit; when you disagree, explain the trade-off with data or tests and ask for a decision. Re-request review after changes, summarize what changed, and thank reviewers for useful catches. Do not silently dismiss comments.

### Git fundamentals

Git tracks snapshots in commits, with branches as movable references. According to the Git documentation and *Pro Git*, merge preserves branch topology with a merge commit, rebase replays commits onto a new base for linear history, cherry-pick copies a commit, squash combines changes into one commit, and reflog records local reference updates for recovery [Git docs](https://git-scm.com/docs), [Pro Git](https://git-scm.com/book/en/v2).

Rules that keep history safe:

- **Never force-push shared branches** such as `main`; rewrite only your own unmerged branch.
- **Commit atomically:** each commit builds and passes tests; do not mix refactor, feature, and formatting.
- **Conventional Commits 1.0.0:** header `<type>[scope][!]: <description>`, optional body one blank line later, optional footers. `fix` maps to PATCH, `feat` to MINOR, and `!` or `BREAKING CHANGE:` maps to MAJOR; other types such as `docs`, `refactor`, `test`, `build`, `ci`, `chore`, and `perf` are allowed [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).
- **Recovery:** `git reflog` finds lost commits after a bad reset or rebase; `git revert` creates a new commit that undoes a previous one without rewriting history.

The lab's `ConventionalCommit.parse` validates the header, rejects unknown types and trailing periods, detects breaking changes from `!` or a `BREAKING CHANGE:` footer, and maps types to SemVer impact.

### Workflows

- **Trunk-based development:** everyone merges small changes to `main` frequently; incomplete work sits behind feature flags. This reduces integration pain and supports continuous delivery, but requires strong automated tests and fast CI.
- **GitHub Flow:** short-lived feature branches, pull request, review, checks, merge to `main`, deploy. Simple and fits most web services.
- **Git Flow / release branches:** long-lived `develop` and `release` branches support parallel versioned releases but create merge pain and delay integration. Use it only when multiple supported versions genuinely require it.
- **Hotfixes:** branch from the release tag or `main`, fix with a test, merge back, and tag a patch release.

### Branch protection and merge queues

Protected branches can block deletion and force pushes and require status checks, approvals, or linear history [GitHub protected branches](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches). On a busy branch, a **merge queue** automates merging PRs: after required checks pass, the PR enters the queue, and GitHub validates the queued changes against the latest target branch before merging [GitHub merge queue](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/configuring-pull-request-merges/managing-a-merge-queue). CI must also trigger on `merge_group` events. The queue avoids the “always rebase and wait” treadmill while keeping `main` green.

### Conflict handling

A merge conflict is Git asking which behavior wins. Resolve semantically, not mechanically:

1. Understand both intents (read the commits/PRs).
2. Resolve the file, keeping tests for both behaviors where needed.
3. Run the build and tests; inspect the merged diff, not just the conflicted lines.
4. For rebases, continue with `git rebase --continue`; if it goes wrong, abort or use reflog.
5. Do not regenerate lockfiles blindly; inspect dependency changes.

### Automation

Automate anything objective: formatting, static analysis, tests, build, commit-message lint, secret scanning, dependency checks. Use `CODEOWNERS` for expert routing, PR templates for intent, and required checks for correctness. Review SLAs keep PRs moving; avoid a single reviewer bottleneck by sharing ownership.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

The lab is `code/java-engineering-craft/`. Relevant files:

- `src/main/java/atlas/craft/review/ConventionalCommit.java` — Conventional Commits parser and SemVer impact;
- `src/main/java/atlas/craft/review/PullRequestPolicy.java` — size, description, issue, and test guards;
- `src/main/java/atlas/craft/review/ReviewChecklist.java` — blocking review categories and branch naming;
- `review/pull_request_template.md`, `review/review-checklist.md`, `review/git-workflow-policy.md`, `review/commit-examples.md`.

Run:

```bash
cd code/java-engineering-craft
./gradlew --no-daemon clean test build
```

The verified run passes 51 tests on Java 27, Gradle 9.9.4, Spring Boot 4.2.1. `ReviewAndGitWorkflowTest` (9 tests) covers commit parsing/SemVer impact, malformed headers, PR size/description/issue/test guards, the chore exception, non-blocking readability, and branch naming. `CraftArtifactsTest` checks that the PR template has Problem/Change/Tests/Risk/Rollback sections and that the workflow policy covers trunk-based development, Conventional Commits, and force-push protection.

Example commit messages:

```text
feat(pricing): add VIP tier discount policy

Extract tier discount into an explicit policy so behavior is testable before
the legacy calculator is retired.

Refs: #142
```

```text
fix(quality): reject suppressions without an expiry date

The gate now fails when a suppression has no owner or has expired, matching
the review checklist and quality policy.

Refs: #157
```

Git hygiene commands (run locally; the lab does not push or rewrite repository history):

```bash
git switch -c feat/pricing-policy
git add src/main/java/atlas/craft/refactor/OrderPricingService.java
git commit -m "feat(pricing): add VIP tier discount policy"
git log --oneline --graph --decorate -10
git reflog
```

When a PR contains mixed cleanup, split it before review:

```bash
git rebase -i main          # reorder/squash only your own unmerged branch
git push --force-with-lease # only if the branch is yours and PR policy allows it
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current setup | What it gives the team |
|---|---|---|
| Commit convention | Conventional Commits 1.0.0 | Machine-readable types, scope, breaking changes, SemVer mapping [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/) |
| Review standard | Google Engineering Practices | Code-health standard, reviewer/author guides, Nit severity [Google standard](https://google.github.io/eng-practices/review/reviewer/standard.html) |
| Branch protection | GitHub protected branches/rulesets | Block force pushes/deletions; require checks and reviews [GitHub protected branches](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches) |
| Merge queue | GitHub merge queue + `merge_group` workflow trigger | Tests queued PRs against latest target branch [GitHub merge queue](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/configuring-pull-request-merges/managing-a-merge-queue) |
| Git safety | Revert, reflog, rebase only own branch | Recoverable history and safe collaboration [Git docs](https://git-scm.com/docs) |
| Pinned build | Java 27, Gradle 9.9.4, Spring Boot 4.2.1 | Reproducible CI checks before human review |

## 5. Alternatives and trade-offs

**Trunk-based vs Git Flow.** Trunk-based gives fast feedback and simple history but demands feature flags and reliable CI. Git Flow supports parallel releases but long branches cause merge pain and delay integration.

**Merge commit vs squash vs rebase.** Merge preserves branch topology and author commits; squash produces one clean commit per PR and makes revert simple; rebase gives linear history but rewrites commits and requires force-push care. Pick one policy per repository and automate it.

**Small PRs vs large batch.** Small PRs review faster with fewer defects, at the cost of more review cycles. Large PRs reduce ceremonies but get rubber-stamped and are hard to revert.

**Async review vs pair/mob.** Async review scales across time zones and creates a written record; pairing gives immediate context at the cost of two engineers' time. Use pairing for ambiguous design or onboarding, async for routine changes.

**Strict branch protection vs speed.** Protection prevents broken `main` but adds latency; a merge queue and fast required checks balance safety and throughput.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Feature/fix | Small PR + linked issue + tests + rollback | Huge mixed refactor+feature PR |
| Shared branch history | Rebase/merge only your own branch; protect `main` | Force-pushing shared branches |
| Main history | Team-consistent squash/rebase/merge policy | Mixed noisy history |
| Long feature | Feature flag + short-lived branches | Months-long merge branch |
| High PR volume | Merge queue + required checks | Manual “rebase and wait” treadmill |
| Review comment | Separate `blocker:` from `suggestion:`/`Nit:` | Silent dismissal or style bikeshedding |
| Conflict | Understand both intents + run tests | Picking “ours”/“theirs” blindly |

## 7. Production checklist

- [ ] PR template includes Problem, Change, Tests, Risk/Rollback, and linked issue when relevant.
- [ ] Required CI checks (build, tests, analysis, secret scan) run before human review.
- [ ] `main` is protected: no force push, no deletion, required review and checks.
- [ ] Merge strategy is documented and enforced (squash/rebase/merge).
- [ ] Conventional Commits enforced by lint or squash-merge cleanup.
- [ ] CODEOWNERS and review SLAs prevent single-reviewer bottlenecks.
- [ ] Release/hotfix/rollback workflow is documented and tested.
- [ ] No secrets are committed; secret scanning and rotation procedure exist.

## 8. Pitfalls

1. **Rubber-stamp or giant PR reviews.** Reviewers cannot reason about 40 files; bugs slip through. Keep PRs small and use a checklist.
2. **Bikeshedding style.** Manual formatting comments waste attention. Automate formatting and focus on behavior and design.
3. **Force-pushing shared branches.** Teammates lose work and PR state becomes confusing. Protect `main` and rewrite only your own branch.
4. **Committed secrets.** Deleting a secret in a later commit does not remove it from history. Scan, rotate, and never commit credentials.
5. **Reviewing only the diff, not tests/security/rollback.** Hidden risks live in missing negative tests, missing authorization, and absent rollback.
6. **Rebase/merge without running tests.** A clean conflict resolution can still be semantically wrong. Run the full check after resolution.
7. **Non-Conventional commits.** History loses machine-readable intent and SemVer tooling misses breaking changes. Lint messages or enforce squash-merge titles.

## 9. Verified example

Path: `code/java-engineering-craft/`.

Verified commands and results (2026-12-26):

- `cd code/java-engineering-craft && ./gradlew --no-daemon clean test build` — 51 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
- `ReviewAndGitWorkflowTest` (9 tests) proves Conventional Commit parsing, SemVer mapping, malformed header rejection, PR approval criteria, size blocking, description-section blocking, feat/fix issue+test requirements, chore exception, review checklist blocking flags, and branch naming.
- `review/pull_request_template.md`, `review/review-checklist.md`, `review/git-workflow-policy.md`, and `review/commit-examples.md` are checked by `CraftArtifactsTest`.
- The lab does not call GitHub APIs or rewrite repository history; it validates the policy artifacts and parser deterministically.

## 10. Self-check

1. What makes a PR easy to review well, and why does the lab block PRs over 25 files or 500 lines?
2. How do Google's review standard and “Nit:” comments change the way you phrase feedback?
3. How do merge, squash, and rebase change history, revertability, and collaboration?
4. What must a Conventional Commit header contain, and how is a breaking change marked?
5. What does a merge queue guarantee that branch protection alone does not, and how must CI react?

## 11. Sources

- Conventional Commits 1.0.0 — https://www.conventionalcommits.org/en/v1.0.0/
- Google Engineering Practices: Code Review — https://google.github.io/eng-practices/review/
- Google Engineering Practices: The Standard of Code Review — https://google.github.io/eng-practices/review/reviewer/standard.html
- Google Engineering Practices: What to Look For In a Code Review — https://google.github.io/eng-practices/review/reviewer/looking-for.html
- Google Engineering Practices: The CL Author Guide — https://google.github.io/eng-practices/review/developer/
- GitHub Docs: Managing a merge queue — https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/configuring-pull-request-merges/managing-a-merge-queue
- GitHub Docs: About protected branches — https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches
- Git reference documentation — https://git-scm.com/docs
- Pro Git book — https://git-scm.com/book/en/v2
- Internal packet: `sources/excerpts/14-code-review-and-git-workflow.md`
- Books: *Pro Git*; *Software Engineering at Google*; *The Pragmatic Programmer*; *Accelerate*.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (51 tests), independently verified in `meta/verifications/14-02-code-review-and-git-workflow.md`.
