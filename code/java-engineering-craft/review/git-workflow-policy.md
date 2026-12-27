# Git workflow policy

- **Main branch:** `main` is protected. Direct pushes and force pushes are disabled.
- **Branching:** trunk-based development with short-lived branches named `<type>/<kebab-case>`,
  for example `feat/pricing-policy` or `fix/suppression-expiry`.
- **Commits:** Conventional Commits 1.0.0 headers; atomic commits that build and pass tests.
  Breaking changes use `!` or a `BREAKING CHANGE:` footer.
- **Review:** at least one approval, code-owner review for shared modules, and required CI checks
  before merge. Use a merge queue to keep `main` green.
- **Merge strategy:** squash merge to `main` so each PR becomes one reviewable, revertible commit.
  Use merge commits only to preserve branch topology when a team explicitly needs it.
- **History hygiene:** rebase only your own unmerged branch; never force-push `main`.
- **Secrets:** secret scanning runs on every push. A leaked credential is rotated, not just deleted.
- **Release:** tag releases from `main`; hotfixes branch from the release tag and merge back.
