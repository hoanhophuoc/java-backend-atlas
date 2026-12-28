---
chapter: 15.portfolio-and-communication
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Portfolio, Writing, and Communication

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | GitHub README content: what project does, why useful, how to get started, where to get help, who maintains/contributes; recognized in `.github`, root, `docs` in that preference order; 500 KiB truncation; relative links work across branches and are easier in clones; longer docs best suited for wikis | GitHub About READMEs | yes | Confirmed. |
| 2 | Profile README appears only when repository name matches username, repository is public, root contains non-empty `README.md`; GitHub Flavored Markdown allowed | GitHub Managing your profile README | yes | Confirmed; pre-July-2020 exception is not needed for the chapter. |
| 3 | Profile resume tutorial: bio one or two sentences; profile README can include introduction, skills, professional experience, best projects, achievements/awards; pin 3-5 projects including owned/open-source where possible; reviewers may look for a couple minutes; helpful README has key features, setup/run, demo, test instructions; repo about description/demo/topics; readable code, tests, Dependabot dependency updates | GitHub profile resume tutorial | yes | Confirmed; "open-source where possible" is conditional in chapter too. |
| 4 | Google Technical Writing: courses aimed at software engineers, CS students, engineering-adjacent roles; Technical Writing One/Two; accessibility and helpful error messages; technical writing not general English/business writing | Google Technical Writing | yes | "Every engineer is also a writer" is on the root landing page `/tech-writing`; packet cites the root URL, chapter cites `/overview` for courses. |
| 5 | OpenJDK JDK 27 reached GA on 15 September 2026 | OpenJDK JDK 27 | yes | Confirmed. |
| 6 | Lab: 44 tests total; `PortfolioAndCommunicationTest` 10 tests; portfolio README passes `PortfolioValidator`; artifact validators, public-artifact hygiene, and links checked | Local build | yes (local) | Verifier could not access repository files; local build gate confirms 44 tests, 0 failures. |

## Version-specific checks

- [x] Pinned versions exist and are current: Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
- [x] GitHub README/profile behavior is stated from current GitHub Docs; no deprecated UI or old workflow is taught.
- [x] Public portfolio guidance includes secret/private-data hygiene and sanitized proprietary work.

## Code checks

- [x] `PortfolioValidator` checks six README sections, summary length, run/test commands, placeholders, and credential patterns; `CaseStudyValidator`, `ImpactStoryValidator`, `CommunicationValidator`, and `DemoValidator` enforce evidence and audience rules.
- [x] Artifacts `portfolio/README.md`, `case-study.md`, `impact-stories.md`, `demo-outline.md`, `communication-checklist.md` exist; `CareerArtifactsTest` runs the portfolio README through `PortfolioValidator` and checks all relative links.
- [x] `cd code/java-career && ./gradlew --no-daemon clean test build` — 44 tests, 0 failures.

## Findings

1. [minor, noted] Source wording says longer documentation is "best suited for" wikis, not that it must live there; chapter says keep README focused and move long exploration to docs or a wiki, which matches the intent.
2. [minor, noted] Pinning open-source contributions is conditional ("If possible"); chapter uses "where possible".
3. [minor, noted] "Every engineer is also a writer" is on the Google Tech Writing landing page; the packet cites the root URL and the chapter cites the official overview for the courses.
4. [minor, noted] GitHub profile README has a pre-July-2020 manual "Share to profile" exception; not relevant to a new profile README and not required in the chapter.

## Verdict

pass — all externally checkable claims match current GitHub Docs, Google Technical Writing, and OpenJDK sources; local gate confirms 44 tests with 0 failures.
