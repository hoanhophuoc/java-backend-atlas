---
chapter: 14.code-review-and-git-workflow
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Code Review and Git Workflow

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Conventional Commits 1.0.0 header/body/footer structure; fix=PATCH, feat=MINOR, `!` or `BREAKING CHANGE:`=MAJOR; other types allowed; `BREAKING-CHANGE` synonymous; rebase/squash guidance | conventionalcommits.org/en/v1.0.0 | yes | All rules confirmed verbatim. |
| 2 | Google review purpose is overall code health; approve once change definitely improves code health even if not perfect; Nit prefix; ten review dimensions; tests added in same CL unless emergency | Google Engineering Practices standard and looking-for | yes | Attribution adjusted: tests-in-same-CL sentence is on looking-for (tests section), not the developer hub. |
| 3 | GitHub merge queue automates PR merges, validates against latest target + queued changes, needs `merge_group` CI trigger, uses `gh-readonly-queue/{base_branch}` temp branches; merge method/concurrency settings | GitHub Docs: Managing a merge queue | yes | Confirmed; source notes GitHub's own temp-branch example inconsistency, chapter uses documented prefix. |
| 4 | Protected branches block deletion/force pushes and require reviews/checks; rulesets are the more flexible alternative | GitHub Docs: About protected branches | yes | Canonical URL corrected in chapter to `managing-protected-branches/about-protected-branches`. |
| 5 | Git merge vs rebase vs cherry-pick/squash; reflog recovery; don't rewrite shared history | Git docs; Pro Git | yes | Confirmed; chapter avoids v1-only filter-branch/SHA-1 claims. |
| 6 | Lab: 51 tests; ReviewAndGitWorkflowTest 9 tests; PR limits 25 files/500 lines; required sections; feat/fix issue+test requirements; chore exemption; branch naming | Local run and source inspection | yes (local) | Verifier could not access repository; local build gate confirms 51 tests / 0 failures. |

## Version-specific checks

- [x] Java 27, Gradle 9.9.4, Spring Boot 4.2.1, Conventional Commits 1.0.0.
- [x] Current GitHub merge queue/ruleset capabilities only; no deprecated branch protection advice.
- [x] No shared-history rewrite promoted; force-push guidance limited to own unmerged branch.

## Code checks

- [x] `ConventionalCommit` parses header/scope/body, rejects malformed headers/trailing periods, detects breaking change and SemVer impact.
- [x] `PullRequestPolicy` enforces size, description sections, linked issue, and test evidence rules.
- [x] `ReviewAndGitWorkflowTest` 9 tests; `CraftArtifactsTest` checks PR template and policy artifacts.
- [x] `cd code/java-engineering-craft && ./gradlew --no-daemon clean test build` — 51 tests, 0 failures.

## Findings

1. [minor, applied] Corrected the `github-protected-branches` URL from `configuring-protected-branches` to `managing-protected-branches/about-protected-branches` in the chapter frontmatter and inline links.
2. [minor, applied] Added the `looking-for.html#tests` citation for adding tests in the same PR unless an emergency.
3. [minor, noted] Pro Git's history-rewrite examples use older `filter-branch`/SHA-1 framing; the chapter deliberately uses `git rebase -i`/`git revert`/`git reflog` and does not promote `filter-branch`.

## Verdict

pass — all externally checkable claims match official sources; URL/citation fixes applied; the lab passes 51 tests.
