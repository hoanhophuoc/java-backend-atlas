---
id: packet.15.portfolio-and-communication
chapter: 15.portfolio-and-communication
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", gradle: "9.9.4", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Portfolio, Writing, and Communication

## Official excerpts (accessed 2026-12-26)

- GitHub Docs: About the repository README file — https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes
  - "A README is often the first item a visitor will see when visiting your repository."
  - Typical README content: what the project does; why it is useful; how users can get started; where users can get help; who maintains and contributes.
  - GitHub recognizes a README in the hidden `.github` directory, repository root, or `docs` directory, in that preference order.
  - If a repository contains more than one README, the shown file is chosen from `.github`, then root, then `docs`.
  - Content beyond 500 KiB is truncated when viewed on GitHub.
  - Relative links are transformed by GitHub to work on the current branch and are easier for users who clone the repository; absolute links may not work in clones.
  - "A README should only contain information necessary for developers to get started using and contributing to your project. Longer documentation is best suited for wikis."
  - A root README in a public repository named after the username appears automatically on the profile page.
- GitHub Docs: Managing your profile README — https://docs.github.com/en/account-and-profile/how-tos/profile-customization/managing-your-profile-readme
  - Prerequisites for the profile README: repository name matches GitHub username, repository is public, root contains `README.md`, and the file has content.
  - The profile README can use GitHub Flavored Markdown to create a personalized section on the profile.
- GitHub Docs: Using your GitHub profile to enhance your resume — https://docs.github.com/en/account-and-profile/tutorials/using-your-github-profile-to-enhance-your-resume
  - Bio is one or two sentences under the profile picture; keep it short and concise.
  - Profile README can include introduction, skills, professional experience, best projects, and achievements/awards.
  - "Pick 3-5 projects to highlight by pinning them"; include owned projects and open-source contributions where possible.
  - "Expect that they will only look at your projects for a couple minutes." Helpful READMEs include key features, setup and run details, an example or demo, and testing instructions.
  - Repository details: brief description, website/demo link, topic tags.
  - Code readability: consistent style, descriptive names, helpful comments for complex snippets, simplify complex functions, provide tests; keep dependencies updated (Dependabot can help).
- Google Technical Writing Courses — https://developers.google.com/tech-writing
  - "Every engineer is also a writer."
  - Courses aimed at professional software engineers, computer science students, and engineering-adjacent roles.
  - Technical Writing One and Two focus on technical writing, with pre-class lessons and in-class lessons; also accessibility and helpful error messages courses.
  - Technical writing differs from general English writing or business writing; resources include style guides.

## Books (in-scope locators)

- *Show Your Work!* (Austin Kleon), ch. 1–2: share small pieces of process, be findable, and document work in public without oversharing.
- *The Pragmatic Programmer* (2e), ch. 1 ("A Pragmatic Philosophy") and ch. 2 ("A Pragmatic Approach"): communicate clearly, keep knowledge in plain text, and treat documentation as part of the craft.
- *The Staff Engineer's Path* (Tanya Reilly), ch. 2 ("Three Maps") and chapters on writing and influence: tailor technical narratives to different audiences and make decisions legible (paraphrase; use the book's section headings for exact locators).

## Lab evidence (`code/java-career/`, 2026-12-26)

- `src/main/java/bible/career/portfolio/`: `PortfolioProject`, `PortfolioValidator`, `CaseStudy`, `CaseStudyValidator`, `ImpactStory`, `ImpactStoryValidator`, `Audience`, `StatusUpdate`, `CommunicationValidator`, `DemoOutline`, `DemoValidator`; `support/MarkdownLinkChecker`.
- `portfolio/README.md`, `portfolio/case-study.md`, `portfolio/impact-stories.md`, `portfolio/demo-outline.md`, `portfolio/communication-checklist.md`.
- `PortfolioAndCommunicationTest` (10 tests): valid project publish-ready, missing README sections, secret patterns (cloud keys, GitHub tokens, private keys, assignments), placeholders and weak summary, HTTPS repo URL, case-study constraints/options/evidence/metric, impact story metric/action/link, manager vs engineer status updates, demo duration/steps/proof/fallback, customer internal-detail rejection.
- `CareerArtifactsTest`: validates portfolio README through `PortfolioValidator`, runs artifact-level policy validators, checks the exact 19-file artifact set, required sections, public-artifact hygiene, and links.
- `./gradlew --no-daemon clean test build`: 44 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1.

## Coverage gaps / open questions

- No GitHub API, publishing, or secret-history scanning service is called; the lab checks local text patterns and links only.
- Secret detection is illustrative, not a replacement for repository secret scanning and review.
- Public artifacts in the lab use example URLs; readers must replace them with real, truthful evidence and sanitize proprietary work.
