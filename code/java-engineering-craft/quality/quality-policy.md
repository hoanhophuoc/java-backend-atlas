# Quality gate policy

The lab gates **new code**, not the whole brownfield baseline. The default policy mirrors
SonarQube Server's documented Sonar way gate for new code:

| Condition | Threshold | Rationale |
|---|---|---|
| New issues | 0 | Block new bugs, vulnerabilities, and code smells before they enter the baseline. |
| New security hotspots reviewed | 100% | Every security-sensitive change receives a human decision. |
| New-code coverage | >= 80% | Tests must exercise the changed lines. |
| New-code duplication | <= 3% | Keep new code from copying existing blocks. |

Changes below 20 new lines ignore the coverage and duplication conditions by default
(SonarQube's quality gate fudge factor). Issues and hotspots are still enforced.

> Current SonarQube Server 2026.6 documentation still lists the review of new Security
> Hotspots as a Sonar way condition, while also stating that Security Hotspots are being
> phased out: affected rules now raise vulnerabilities (Standard Experience) or security
> issues (MQR Mode). Pin your gate definition to your server version. On instances that no
> longer emit hotspots, enforce conditions on security issues and ratings instead.

## Triage rules

1. Fix the root cause. Suppress only for a documented false positive or an intentional
   framework pattern, with an owner and expiry (see `suppressions.md`).
2. Security hotspots are reviewed, not blindly marked safe; record the threat context.
3. Coverage is necessary, not sufficient: mutation testing targets core pricing and policy packages.
4. Formatting is automated; reviewers spend time on behavior, boundaries, and tests.
5. Brownfield debt is tracked separately and paid down in small, tested refactors.
