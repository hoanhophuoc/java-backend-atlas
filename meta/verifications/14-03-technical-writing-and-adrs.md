---
chapter: 14.technical-writing-and-adrs
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Technical Writing, API Docs, and ADRs

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Google technical writing courses: Technical Writing One (critical basics), Two (intermediate), self-study helpful error messages; "Every engineer is also a writer" | Google Technical Writing | yes | Quote is on the landing page `developers.google.com/tech-writing`; chapter citation corrected to that URL. |
| 2 | MADR definition of AD/ADR, streamlined template, 4.0.0 released 2024-09-17, filename `NNNN-title-with-dashes.md` in `docs/decisions/`, optional frontmatter metadata, template sections, statuses, markdownlint config | MADR site / adr.github.io | yes | Chapter updated to `docs/decisions/`; markdownlint wording changed to "ships a template/.markdownlint configuration". |
| 3 | Google Cloud ADR overview captures key options/requirements/decisions; stored in Markdown near code; helps troubleshooting/future decisions | Google Cloud Architecture Center | yes | Confirmed; 2024-08-16 page does not reference MADR, and chapter does not attribute MADR specifics to it. |
| 4 | Write the Docs docs-as-code: docs use code tools (issue trackers, version control, plain-text markup, code review, automated tests) | Write the Docs | yes | URL resolves; description accurate. |
| 5 | Lab: 51 tests; DocsAndAdrTest 8 tests; ADR/runbook/README validators and relative link checker; worked artifacts | Local run and source inspection | yes (local) | Verifier could not access repository; local build gate confirms 51 tests / 0 failures and source review confirms test counts. |

## Version-specific checks

- [x] Java 27, Spring Boot 4.2.1, MADR 4.0.0.
- [x] MADR 4.0.0 sections/statuses accurate; no MADR 3.0.0 legacy details.
- [x] Commands and relative links in the lab validated by tests.

## Code checks

- [x] `AdrValidator` checks status, ISO date, required sections, >=2 options, Good/Bad consequences, placeholders.
- [x] `RunbookValidator` checks Alert/Diagnosis/Mitigation/Escalation, owner, last-reviewed freshness (180 days), Diagnosis command block.
- [x] `ReadmeValidator` checks Run/Test/Architecture/Decisions + `./gradlew`; `MarkdownLinkChecker` checks relative links.
- [x] `cd code/java-engineering-craft && ./gradlew --no-daemon clean test build` — 51 tests, 0 failures.

## Findings

1. [minor, applied] Corrected the "Every engineer is also a writer" citation to `https://developers.google.com/tech-writing`; kept `/overview` for course details.
2. [minor, applied] Changed MADR recommended folder from `decisions/` to `docs/decisions/` and softened markdownlint wording to the shipped template configuration.
3. [minor, noted] The MADR site still mentions "no tooling supporting MADR 3.0.0"; the chapter does not repeat that stale note. The lab claims (51 tests, 8 in DocsAndAdrTest) are repository-local and were confirmed by the build.

## Verdict

pass — externally checkable claims match official sources; citation precision fixes applied; lab passes 51 tests.
