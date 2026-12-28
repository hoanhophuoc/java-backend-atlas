---
id: 15.portfolio-and-communication
title: Portfolio, Writing, and Communication
part: 15-career
chapter: 3
level: middle
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  gradle: "9.9.4"
  spring-boot: "4.2.1"
sources:
  - id: github-about-readmes
    type: official
    locator: "GitHub Docs: About the repository README file"
    url: "https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes"
  - id: github-profile-readme
    type: official
    locator: "GitHub Docs: Managing your profile README"
    url: "https://docs.github.com/en/account-and-profile/how-tos/profile-customization/managing-your-profile-readme"
  - id: github-profile-resume
    type: official
    locator: "GitHub Docs: Using your GitHub profile to enhance your resume"
    url: "https://docs.github.com/en/account-and-profile/tutorials/using-your-github-profile-to-enhance-your-resume"
  - id: google-tech-writing
    type: official
    locator: "Google Technical Writing Courses"
    url: "https://developers.google.com/tech-writing/overview"
  - id: openjdk-jdk27
    type: official
    locator: "OpenJDK JDK 27 project page"
    url: "https://openjdk.org/projects/jdk/27/"
  - id: packet-15-portfolio-and-communication
    type: internal
    locator: "sources/excerpts/15-portfolio-and-communication.md"
prerequisites:
  - 14.technical-writing-and-adrs
related:
  - 15.engineering-levels
  - 15.system-design-interviews
tags:
  - career
  - portfolio
  - communication
---

# Portfolio, Writing, and Communication

> **TL;DR.** Strong engineering work stays invisible when nobody can understand it. Build a small,
> curated portfolio that proves skill with runnable artifacts, readable READMEs, sanitized case
> studies, and measured impact stories; then adapt every update to its audience. GitHub's own
> guidance says a helpful project README includes key features, setup and run steps, a demo, and
> testing instructions, and that hiring managers may look at a project for only a couple of minutes
> [GitHub profile resume](https://docs.github.com/en/account-and-profile/tutorials/using-your-github-profile-to-enhance-your-resume).
> The lab `code/java-career/` validates portfolio README hygiene, secret patterns, case studies,
> impact stories, status updates, and demo outlines on Java 27 / Spring Boot 4.2.1 (44 tests).

## 1. Why it matters / mental model

A reviewer, hiring manager, or partner team forms an impression before they read your code. They
see a profile, a repository page, a README, or a status update. If the artifact does not answer
"what problem does this solve, how do I run it, and what evidence exists?", your skill is hidden
behind guesswork. Communication is part of engineering leverage: a clear design record prevents
misunderstanding, a concise incident update reduces panic, and a truthful case study earns trust.

The mental model is **proof over claims, tailored to audience**:

```text
Artifact (repo, design doc, talk, runbook)
        |
        v
Narrative: problem -> constraints -> action/decision -> result + evidence
        |
        v
Audience adaptation: engineer / manager / product / customer
        |
        v
Feedback loop: review, revise, verify links and metrics
```

Three rules keep the portfolio credible:

1. **Truthful evidence:** every claim links to a test, benchmark, decision record, dashboard, or
   sanitized artifact. Numbers include a measurement window.
2. **Brevity with depth:** the README makes the first two minutes clear; linked case studies and
   design docs hold the depth.
3. **Audience fit:** engineers want API/failure details; managers want outcome, risk, and ask;
   customers want impact, timeline, and workaround. The same facts get different framing.

Learning outcomes:

- curate 1-2 polished backend projects and a profile that makes your work easy to find;
- write a repository README with problem, run/test commands, trade-offs, and evidence;
- write a sanitized case study and two STAR impact stories with metrics;
- write status/incident updates tailored to engineers, managers, product, and customers;
- design a 10-minute demo with a fallback plan and Q&A preparation;
- avoid secrets, private data, tutorial clones, and unverifiable claims.

Prerequisites: at least one completed lab or project and basic Markdown/Git familiarity. The lab
artifacts live in `code/java-career/portfolio/`.

## 2. How it works (deep dive)

### Portfolio strategy: curated proof, not a repo dump

Hiring managers usually consider many applicants and may look at each project for only a couple of
minutes [GitHub profile resume](https://docs.github.com/en/account-and-profile/tutorials/using-your-github-profile-to-enhance-your-resume).
That changes the goal: do not list twenty half-finished repositories. Curate one or two deep
projects and make them easy to understand and explore.

GitHub's guidance for a job-search profile recommends:

- a short professional bio of one or two sentences;
- a profile README with an introduction, skills, professional experience, best projects, and
  achievements or awards;
- pinning **3-5 projects**, including projects you own and open-source contributions where
  possible;
- repository details: a brief description, a website/demo link, and topic tags;
- readable code: consistent style, descriptive names, helpful comments for complex parts, simple
  functions, tests, and updated dependencies
  [GitHub profile resume](https://docs.github.com/en/account-and-profile/tutorials/using-your-github-profile-to-enhance-your-resume).

The profile README appears automatically only when a public repository is named after your GitHub
username and contains a non-empty root `README.md` [GitHub profile README](https://docs.github.com/en/account-and-profile/how-tos/profile-customization/managing-your-profile-readme).
Use it as a short front door that points to your best projects and case studies, not as a second
resume. GitHub Flavored Markdown supports headings, links, tables, and images; keep it readable in
both light and dark themes and avoid external trackers.

### Repository README: first two minutes

GitHub recommends a README cover what the project does, why it is useful, how users get started,
where to get help, and who maintains it [GitHub about READMEs](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes).
For a backend portfolio project, the lab's `PortfolioValidator` requires six sections:

1. **What it does:** a short description of the problem and main capabilities.
2. **Why it matters:** user or business impact and why the design is interesting.
3. **How to run:** reproducible command, pinned toolchain, and configuration prerequisites.
4. **How to test:** exact test command and what the suite covers.
5. **Trade-offs:** what you chose, what you did not choose, and the consequences.
6. **Evidence:** links to tests, design docs, benchmarks, or a sanitized case study.

The validator also checks that the summary is 20-280 characters, that run/test commands are
reproducible (`./gradlew` or `docker`, and a test command), that placeholders like `TODO` or
`CHANGEME` are gone, and that common secret patterns do not appear. It is a prompt, not a complete
security scanner.

GitHub notes that relative links are easier for people who clone the repository than absolute
links, and that rendered content beyond 500 KiB is truncated [GitHub about READMEs](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes).
Keep the README focused on getting started and contributing; move long design exploration to docs
or a wiki. Relative links should resolve on every branch, so test them in CI or with a link checker.

### Case study: decisions, not a feature tour

A case study explains how you think. Use this structure (the lab's `CaseStudy` and
`CaseStudyValidator` enforce it):

- **Context:** what problem existed, for whom, and why it was hard.
- **Constraints:** time, budget, legacy system, team, compliance, operational limits (at least two).
- **Options:** at least two realistic alternatives and the main trade-offs.
- **Decision:** what you chose and why, including what evidence would change your mind.
- **Architecture:** a simple diagram or component description that traces the critical flow.
- **Evidence:** tests, benchmarks, design docs, review notes, or incident data.
- **Results:** a measured outcome with a number and window.
- **Lessons:** what changed in your practice and what you would do differently.
- **Next steps:** what you would improve next.

For proprietary work, write a sanitized case study: describe the problem class, constraints,
options, architecture, and measured outcome in proportions or ranges, remove customer names, private
URLs, exact internal identifiers, and unreleased roadmap details. Have a manager or security partner
review it before publishing.

### Proof of work beyond code

Code is one kind of evidence. Other artifacts strengthen a senior or staff portfolio:

- **Design docs and ADRs:** show options, trade-offs, and decisions.
- **Technical writing:** READMEs, runbooks, postmortems, and explainers.
- **Tests and benchmarks:** show how you prove quality and performance.
- **Talks and demos:** show explanation and presence.
- **Mentoring and reviews:** summarized with permission and without confidential details.
- **Open-source contributions:** issues, pull requests, reviews, and design discussions.
- **Incident work:** runbooks, blameless postmortems, and follow-up improvements.

Always credit collaborators and link the evidence. Verify claims that depend on versions or numbers,
and keep sources and dates current.

### Audience-tailored communication

Google Technical Writing teaches clear technical documents and helpful error messages, aimed at
engineers and engineering-adjacent roles [Google Tech Writing](https://developers.google.com/tech-writing/overview).
The core skill is understanding what the reader needs to decide or do.

| Audience | Lead with | Include | Avoid |
|---|---|---|---|
| Engineer | Technical change and evidence | API/data model, failure modes, test results, rollback | Marketing language, hidden assumptions |
| Manager | Outcome, risk, and ask | Impact, timeline, decision needed, trade-offs | Raw logs, unexplained jargon |
| Product | User impact and options | Scope, constraints, metrics, recommendation | Deep implementation detail |
| Customer | What changed and what to do | Service impact, timeline, workaround | Internal systems, blame, speculation |

The lab's `StatusUpdate` captures audience, subject, summary, facts, impact, ask, and next steps.
`CommunicationValidator` enforces:

- summary at most 280 characters;
- at least one verifiable fact and one next step;
- engineers get at least two concrete facts;
- manager/product updates include an impact statement and a clear ask or decision;
- customer updates do not contain internal-only details.

A status update is not a raw log dump. Lead with the decision or change, give the evidence, and end
with the ask and next steps. For an incident, state what is known, what is unknown, and when the
next update will arrive; assign an incident commander and keep one authoritative channel.

### Presentations, demos, and interviews

A 10-minute demo needs a story arc, not a feature tour. The lab's `DemoOutline` and `DemoValidator`
enforce a 5-10 minute timebox, a concrete problem, at least three live steps, two proof points, a
specific fallback plan, and two Q&A topics.

Prepare:

1. **Problem and stakes:** one or two sentences on why the work matters.
2. **Idea:** the core design decision or artifact.
3. **Walkthrough:** three to five steps, each showing evidence.
4. **Proof:** tests, benchmark, or a validator catching a bad input.
5. **Trade-offs and next steps:** what you chose, what you gave up, what comes next.
6. **Fallback:** a pre-recorded clip, generated test report, or committed artifact if the live
   environment fails. Never debug live during a timed demo.
7. **Q&A preparation:** anticipate "why not X?", "what breaks at 10x?", and "how do you know?".

### Professional networking and personal brand

Networking is relationship building, not mass outreach. A simple system:

- Keep GitHub, LinkedIn, and a personal site consistent: same name, bio, and best projects.
- Share work you are proud of and explain the problem and trade-off.
- Ask for feedback or a referral with a specific reason and a short summary of relevant work.
- Contribute to communities and conferences by answering questions, writing, or speaking.
- Respect privacy and employer policies; never publish customer data, confidential designs, or
  unreleased information.
- Credit collaborators and sources; avoid exaggeration and unsupported claims.

### Impact narratives: STAR with evidence

The lab's `ImpactStory` covers situation, task, action, result, metric, evidence link, and audience.
`ImpactStoryValidator` requires a numeric metric, a situation of at least 30 characters, an action
of at least 50 characters describing personal contribution, a result of at least 25 characters, and
an https or Markdown evidence link.

Use two versions of each story: a 30-second interview version and a one-page written version. Lead
with the result and scope for managers; include more technical detail for engineers. Keep it
truthful; if you cannot measure the outcome, use a verified proxy or describe the qualitative
result without inventing a number.

### Feedback loop and maintenance

A portfolio is a product, not a one-time task:

- Ask one peer to review your README or case study for clarity in 60 seconds.
- Run a link checker and test the run/test commands before sharing.
- Review dates, versions, and metrics quarterly.
- Remove stale projects, broken links, and dead demos.
- Update the profile README when your focus changes.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / gradle 9.9.4)

The working lab is `code/java-career/`. The portfolio package provides:

- `PortfolioProject` / `PortfolioValidator` — README sections, summary length, commands, placeholders,
  and secret-pattern checks;
- `CaseStudy` / `CaseStudyValidator` — constraints, options, evidence, results metric, lessons, and
  next steps;
- `ImpactStory` / `ImpactStoryValidator` — STAR fields, numeric metric, length, and evidence link;
- `StatusUpdate` / `CommunicationValidator` — audience-specific update rules;
- `DemoOutline` / `DemoValidator` — timebox, steps, proof points, fallback, and Q&A topics;
- `portfolio/README.md`, `portfolio/case-study.md`, `portfolio/impact-stories.md`,
  `portfolio/demo-outline.md`, `portfolio/communication-checklist.md`.

Run the lab:

```bash
cd code/java-career
./gradlew --no-daemon clean test build
```

The verified run executes 44 tests with 0 failures on Java 27, Gradle 9.9.4, and Spring Boot
4.2.1. `PortfolioAndCommunicationTest` (10 tests) proves a valid project is publish-ready, missing
README sections are caught, secret patterns and placeholders are flagged, repo URLs must use HTTPS,
case studies/impact stories enforce evidence, updates adapt to manager vs engineer audiences,
demos enforce the 5-10 minute structure, and customer updates reject internal details.
`CareerArtifactsTest` feeds `portfolio/README.md` through the validator, runs policy validators on
the other portfolio artifacts, scans all 19 public Markdown artifacts for secrets and placeholders,
and checks relative links.

A small verification example:

```java
PortfolioValidator validator = new PortfolioValidator();
var project = new PortfolioProject(
        "java-career",
        "https://github.com/example/java-career",
        "Deterministic career evidence lab on Java 27 and Spring Boot 4.2.1.",
        readme,
        "./gradlew --no-daemon clean test build",
        "./gradlew --no-daemon test");
if (!validator.publishReady(project)) {
    throw new IllegalStateException(validator.findings(project).toString());
}
```

The lab checks local artifacts only. It does not publish to GitHub, call the GitHub API, or scan
Git history for secrets. Before publishing, replace example URLs with your own, review the content
for confidential data, and enable repository secret scanning.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current setup | What it gives the portfolio |
|---|---|---|
| Java 27 | Records and concise data models | Immutable story, update, project, and demo models [OpenJDK JDK 27](https://openjdk.org/projects/jdk/27/) |
| Spring Boot 4.2.1 / Gradle 9.9.4 | Current Boot 4.2 maintenance baseline and reproducible build | Runnable README commands a reviewer can execute |
| GitHub repository README | Recognized `.github`, root, or `docs`; 500 KiB truncation; relative links; profile README rule for username-named public repo | Clear first-two-minute project page [GitHub READMEs](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes), [Profile README](https://docs.github.com/en/account-and-profile/how-tos/profile-customization/managing-your-profile-readme) |
| GitHub profile for job search | Bio, profile README sections, 3-5 pinned projects, repo description/demo/topics, tests and updated dependencies | Curated proof for hiring managers [GitHub profile resume](https://docs.github.com/en/account-and-profile/tutorials/using-your-github-profile-to-enhance-your-resume) |
| Google Technical Writing | Technical Writing One/Two, accessibility, helpful error messages | Clearer docs and updates [Google Tech Writing](https://developers.google.com/tech-writing) |
| Deterministic artifact checks | `PortfolioValidator`, `CommunicationValidator`, `DemoValidator`, `MarkdownLinkChecker` | Fast feedback on README hygiene, audience fit, and links |

## 5. Alternatives and trade-offs

**Deep case study vs broad portfolio.** One or two deep case studies show judgment, trade-offs, and
evidence; a broad portfolio shows range. Combine one or two deep projects with a few concise
supporting artifacts.

**Public repo vs private/proprietary work.** Public code lets reviewers run tests and inspect
quality. Proprietary work can be shown through a sanitized case study, diagrams, and measured
outcomes. Never leak customer data, internal URLs, or credentials.

**Blogging/talks vs direct code contributions.** Writing and talks scale your ideas and build
visibility; code contributions provide verifiable proof. Choose based on your strengths and goals,
and link each format to the other.

**Personal site vs GitHub/LinkedIn profile.** A GitHub profile and README are low-maintenance and
where engineers already look. A personal site gives control and branding but adds hosting and
maintenance. Start with a strong GitHub profile and add a site only if it helps your goals.

**Self-promotion vs collaboration credit.** Sharing outcomes is necessary for opportunities; quiet
work risks invisibility. Crediting collaborators and linking evidence makes sharing credible rather
than boastful.

**Live demo vs recorded fallback.** Live demos are engaging but fragile. Prepare a recorded clip or
generated report as fallback; do not debug during the timed session.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Job-search portfolio | 1-2 polished repos + case study + strong README | Dumping many unfinished or tutorial repos |
| Proprietary work | Sanitized case study/diagram + measured impact | Leaking code, secrets, customer data, or internal URLs |
| Technical leadership proof | Design docs/ADRs, mentoring stories, reviews | A list of technologies with no outcomes |
| Interview/demo | Short story arc + runnable proof + fallback | Live debugging with no backup |
| Status/incident update | Audience-specific TL;DR + facts + ask + next steps | Raw log dump or speculation |
| Profile README | Short intro + skills + best projects + links | Long biography with no evidence |
| Portfolio maintenance | Quarterly link/version/metric review | Stale links and outdated claims |

## 7. Production checklist

- [ ] Portfolio README has problem, run/test commands, trade-offs, evidence, and no secrets.
- [ ] Run and test commands work from a clean checkout with the pinned toolchain.
- [ ] Case study states context, constraints, options, decision, architecture, evidence, results,
  lessons, and next steps.
- [ ] Impact stories use STAR, numeric metrics, and links; claims are truthful and sanitized.
- [ ] Profile has a short bio, profile README (if used), 3-5 pinned projects, and consistent links.
- [ ] Status updates are tailored to the audience with a clear ask and next step.
- [ ] Demo fits 5-10 minutes, has a fallback, and prepares Q&A topics.
- [ ] Peer review completed; links, dates, and versions checked.

## 8. Pitfalls

1. **Tech-list portfolio without evidence.** Listing Java, Spring, Kafka, and PostgreSQL proves
   nothing. Show tests, benchmarks, trade-offs, and outcomes.
2. **Leaked secrets or private code.** A public portfolio with credentials or customer data is a
   security and legal risk. Sanitize, use example data, and enable secret scanning.
3. **Tutorial clones.** Copying a tutorial produces a generic repo. Extend it with an original
   problem, design decisions, failure analysis, and measured results.
4. **Unclear or overlong writing.** Readers miss the impact. Lead with the result, use headings,
   keep the README short, and link the depth.
5. **No maintenance.** Broken links, dead demos, and outdated versions erode trust. Check the
   portfolio quarterly.
6. **Overclaiming.** Inflated metrics or missing collaboration credit backfire in interviews.
   Use evidence and credit teammates.
7. **One update for every audience.** Sending raw engineer logs to customers or marketing copy to
   engineers loses trust. Adapt the framing.

## 9. Verified example

Path: `code/java-career/`.

Verified commands and results (2026-12-26):

- `cd code/java-career && ./gradlew --no-daemon clean test build` — 44 tests, 0 failures on
  Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
- `PortfolioAndCommunicationTest` (10 tests) checks the README validator, secret/placeholder
  detection, case study, impact story, audience-tailored updates, demo structure, and customer
  internal-detail rejection.
- `portfolio/README.md` passes `PortfolioValidator` and includes what it does, why it matters,
  run/test commands, trade-offs, and evidence.
- `portfolio/case-study.md` records context, constraints, three options, decision, architecture,
  evidence, results (44 tests, 0 failures), lessons, and next steps.
- `portfolio/impact-stories.md` contains two STAR stories with metrics and evidence links.
- `portfolio/demo-outline.md` defines a 10-minute demo with five live steps, proof points,
  fallback, and Q&A topics.
- `portfolio/communication-checklist.md` includes the audience matrix, status/incident guidance,
  design review checklist, and demo checklist.
- `CareerArtifactsTest` verifies these sections and all relative Markdown links.

## 10. Self-check

1. What makes a portfolio project stand out beyond code, and what should a README cover in the
   first two minutes?
2. Which sections belong in a backend engineering case study, and what should you remove before
   publishing proprietary work?
3. How does a status update differ for an engineer, a manager, a product manager, and a customer?
4. What rules does the lab's demo validator enforce, and why is a fallback plan required?
5. How do you turn a completed project into a truthful STAR impact story?

## 11. Sources

- GitHub Docs: About the repository README file — https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes
- GitHub Docs: Managing your profile README — https://docs.github.com/en/account-and-profile/how-tos/profile-customization/managing-your-profile-readme
- GitHub Docs: Using your GitHub profile to enhance your resume — https://docs.github.com/en/account-and-profile/tutorials/using-your-github-profile-to-enhance-your-resume
- Google Technical Writing Courses — https://developers.google.com/tech-writing/overview
- OpenJDK JDK 27 project page — https://openjdk.org/projects/jdk/27/
- Internal packet: `sources/excerpts/15-portfolio-and-communication.md`
- Books: *Show Your Work!* (Austin Kleon), ch. 1-2; *The Pragmatic Programmer* (2e), ch. 1-2;
  *The Staff Engineer's Path* (Tanya Reilly), ch. 2 and writing/influence chapters.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (44 tests), independently verified in
  `meta/verifications/15-03-portfolio-and-communication.md`.
