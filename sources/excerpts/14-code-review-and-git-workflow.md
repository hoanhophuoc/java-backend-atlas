---
id: packet.14.code-review-and-git-workflow
chapter: 14.code-review-and-git-workflow
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", gradle: "9.9.4", spring-boot: "4.2.1", conventional-commits: "1.0.0" }
status: complete
---

# Research Packet: Code Review and Git Workflow

## Official excerpts (accessed 2026-12-26)

- Conventional Commits 1.0.0 — https://www.conventionalcommits.org/en/v1.0.0/
  - Commit structure: `<type>[optional scope]: <description>`, optional body one blank line later, optional footers one blank line after the body.
  - "fix: a commit of the type fix patches a bug in your codebase (this correlates with PATCH in Semantic Versioning). feat: a commit of the type feat introduces a new feature to the codebase (this correlates with MINOR in Semantic Versioning). BREAKING CHANGE: a commit that has a footer BREAKING CHANGE:, or appends a ! after the type/scope, introduces a breaking API change (correlating with MAJOR in Semantic Versioning)."
  - "A breaking change MUST consist of the uppercase text BREAKING CHANGE, followed by a colon, space, and description"; `BREAKING-CHANGE` is synonymous as a footer token. Types other than `feat` and `fix` are allowed; the specification mentions `build`, `chore`, `ci`, `docs`, `style`, `refactor`, `perf`, and `test`.
  - FAQ: use `git rebase -i` to fix a wrong type before merging or releasing; squash-based workflows let maintainers clean up commit messages at merge time.
- Google Engineering Practices: Code Review — https://google.github.io/eng-practices/review/
- Google Engineering Practices: The Standard of Code Review — https://google.github.io/eng-practices/review/reviewer/standard.html
  - "The primary purpose of code review is to make sure that the overall code health of Google's code base is improving over time."
  - "Reviewers should favor approving a CL once it is in a state where it definitely improves the overall code health of the system being worked on, even if the CL isn't perfect."
  - Non-blocking polish comments are prefixed with "Nit:"; style guide rules override personal preference; resolve conflicts by consensus and escalate rather than letting a change stall.
- Google Engineering Practices: What to Look For In a Code Review — https://google.github.io/eng-practices/review/reviewer/looking-for.html
  - Review dimensions: design, functionality (including edge cases, concurrency, user impact), complexity and over-engineering, tests (added in the same CL; assertions that fail when code breaks), naming, comments (explain why), style, consistency, documentation, and reviewing every line.
  - "Don't accept CLs that degrade the code health of the system." Small changes can compound complexity; reviewers should consider the whole file/system context.
- Google Engineering Practices: The CL Author Guide — https://google.github.io/eng-practices/review/developer/
  - Authors write small, self-contained changes with a clear description; separate refactoring from behavior changes; respond to comments and re-request review promptly.
- GitHub Docs: Managing a merge queue — https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/configuring-pull-request-merges/managing-a-merge-queue
  - "A merge queue helps increase velocity by automating pull request merges into a busy branch and ensuring the branch is never broken by incompatible changes."
  - Once required branch protection checks pass, a user with write access adds the PR to the queue; the queue re-runs required checks on the latest target branch plus queued changes.
  - CI must trigger on `merge_group` events; GitHub creates temporary branches with the `gh-readonly-queue/{base_branch}` prefix for third-party CI. Merge method (merge, rebase, or squash) and build concurrency are queue settings.
- GitHub Docs: About protected branches — https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches
  - Protected branches can block deletions and force pushes and require status checks, reviews, or a linear history before merging; rulesets offer more flexible targeting than a single branch protection rule.
- Git reference documentation — https://git-scm.com/docs; *Pro Git* — https://git-scm.com/book/en/v2
  - Git docs define commits, branches, merge, rebase, cherry-pick, tags, and reflog. *Pro Git* ch. 2–3 covers branching/merging and remote workflows; ch. 7 covers reset, reflog, and history rewriting precautions.

## Books (in-scope locators)

- *Software Engineering at Google*, ch. 9 (Code Review): small CLs, reviewer and author responsibilities, automated checks before human review, knowledge sharing.
- *The Pragmatic Programmer* (2e), topic "DRY" and "Orthogonality": remove duplication and keep changes local; version control enables reversible work.
- *Accelerate*, ch. 2 and ch. 5: trunk-based development, short-lived branches, code review speed, and deployment frequency as delivery outcomes.
- *Pro Git*, ch. 2–3 and ch. 7: branching, merging, rebasing, reflog recovery, and the risk of rewriting shared history.

## Lab evidence (`code/java-engineering-craft/`, 2026-12-26)

- `review/pull_request_template.md`, `review/review-checklist.md`, `review/git-workflow-policy.md`, `review/commit-examples.md`.
- `ReviewAndGitWorkflowTest` (9 tests): Conventional Commit parsing and SemVer impact; malformed headers rejected; PR size/description/issue/test guards; chore exception; non-blocking readability item; branch naming.
- The lab tests the review policy and artifacts deterministically; it does not push to a remote or call GitHub APIs.
- `./gradlew --no-daemon clean test build`: 51 tests, 0 failures.

## Coverage gaps / open questions

- GitHub branch protection/rulesets and merge queues are configured in the repository host, not exercised here. The chapter explains the settings and why the lab policy mirrors them; it does not claim live GitHub configuration.
- Interactive history cleanup and conflict resolution are described with Git commands; the lab does not create a remote or rewrite repository history.
