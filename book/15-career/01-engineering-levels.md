---
id: 15.engineering-levels
title: 'Junior to Staff: Expectations at Each Level'
part: 15-career
chapter: 1
level: junior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  gradle: "9.9.4"
  spring-boot: "4.2.1"
sources:
  - id: gitlab-career-framework
    type: official
    locator: "GitLab Engineering Career Framework"
    url: "https://handbook.gitlab.com/handbook/engineering/careers/matrix/"
  - id: gitlab-career-framework-staff
    type: official
    locator: "GitLab Engineering Career Framework: Staff"
    url: "https://handbook.gitlab.com/handbook/engineering/careers/matrix/staff/"
  - id: dropbox-career-framework
    type: official
    locator: "Dropbox Engineering Career Framework"
    url: "https://dropbox.github.io/dbx-career-framework/"
  - id: dropbox-ic4-software-engineer
    type: official
    locator: "Dropbox Engineering Career Framework: IC4 Software Engineer"
    url: "https://dropbox.github.io/dbx-career-framework/ic4_software_engineer.html"
  - id: openjdk-jdk27
    type: official
    locator: "OpenJDK JDK 27 project page"
    url: "https://openjdk.org/projects/jdk/27/"
  - id: spring-boot-4-2-1-release-notes
    type: official
    locator: "Spring Boot 4.2.1 Release Notes"
    url: "https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1"
  - id: packet-15-engineering-levels
    type: internal
    locator: "sources/excerpts/15-engineering-levels.md"
prerequisites: []
related:
  - 15.system-design-interviews
  - 15.portfolio-and-communication
  - 15.continuous-learning
tags:
  - career
  - levels
  - promotion
---

# Junior to Staff: Expectations at Each Level

> **TL;DR.** Job levels are not years of service or title prestige. They describe increasing
> **scope**, **autonomy**, **leverage**, and **business impact**, and the strongest evidence is a
> short STAR story with a measured result and a link to proof. GitLab's public framework lists
> competencies by job title, including Staff expectations that include all Senior competencies
> [GitLab career framework](https://handbook.gitlab.com/handbook/engineering/careers/matrix/staff/),
> while Dropbox separates level expectations (scope, collaborative reach, impact levers) from role
> behaviors [Dropbox framework](https://dropbox.github.io/dbx-career-framework/). Both are
> examples: your company's calibrated rubric is the authority. The lab `code/java-career/` turns
> the matrix, STAR validator, promotion packet, brag doc, and 1:1 template into deterministic
> checks on Java 27, Gradle 9.9.4, and Spring Boot 4.2.1 (47 tests).

## 1. Why it matters / mental model

Promotion decisions feel opaque when the criteria live in a manager's head or an annual document
nobody reads. They become actionable when the ladder is explicit and your work maps to concrete
evidence. Two engineers can have the same title and very different scope; the useful question is
not "how long have I been here?" but "what can I own, decide, and multiply at this level?"

The mental model is a progression in four dimensions:

| Dimension | Junior | Mid | Senior | Staff |
|---|---|---|---|---|
| Scope | Task | Feature | System or domain | Multi-team domain |
| Ambiguity | Clear acceptance criteria | Feature ambiguity | Open-ended technical problems | Organization-level ambiguity |
| Autonomy | Guided with review | Owns feature end to end | Sets technical direction | Sets strategy and align partners |
| Leverage | Learns and executes | Reviews and mentors juniors | Raises team quality and design bar | Multiplies teams and develops seniors |
| Evidence | Completed task, tests | Feature outcome and metrics | System design, SLO, cross-team result | Multi-team program, strategy, org-level result |

This is a teaching ladder, not a universal standard. GitLab's framework publishes separate
expectations for Intern, Associate, Intermediate, Senior, Staff, Principal, and other tracks
[GitLab career framework](https://handbook.gitlab.com/handbook/engineering/careers/matrix/). Dropbox
explicitly says its framework "is not a promotion checklist" and that engineers must meet with
their manager to define impact goals and align expectations
[Dropbox framework](https://dropbox.github.io/dbx-career-framework/). Use the public frameworks to
spot the dimensions your company might name differently, then replace the reference rows with your
own calibrated rubric.

**Key idea:** levels are claims about the conditions under which you can be trusted. Evidence
shows those conditions: what you owned, what you decided, what changed, and who else became more
effective.

Learning outcomes:

- explain a common IC ladder in scope, autonomy, leverage, and impact terms;
- map technical work (Java 27 / Spring Boot 4.2.1 services, tests, SLOs, reviews) to competencies;
- write STAR evidence with metrics and links, keep a brag doc current, and build a promotion packet;
- prepare a specific manager/1:1 conversation and a 90-day growth plan;
- avoid level myths such as tenure-based entitlement, invisible work, and title chasing.

Prerequisites: comfort reading Java/Spring code and tests; no prior promotion experience is
required. The lab artifacts live in `code/java-career/levels/` and the executable policy is
`LevelMatrix` / `PromotionPacket`.

## 2. How it works (deep dive)

### Scope, autonomy, and leverage

A useful level descriptor has three parts:

1. **Scope:** the size of the problem you own. A junior task has a clear local outcome; a mid
   feature spans an API, data, tests, and rollout; a senior system spans services, SLOs, and
   dependencies; staff scope spans several teams or a domain.
2. **Autonomy and ambiguity:** how much definition you need. Junior work is usually decomposed by
   someone else. Mid engineers turn a feature request into tasks. Senior engineers turn an
   ambiguous system problem into options, decisions, and a roadmap. Staff engineers choose which
   problems matter and align teams on a direction.
3. **Leverage:** how much your work multiplies other people. A junior learns from reviews; a mid
   mentor helps juniors and improves tests; a senior raises the team's quality bar and builds shared
   designs; staff engineers develop senior engineers, create standards, and shape strategy across
   teams.

Dropbox IC4, a level above entry-level IC, describes a staff-like scope: autonomous delivery across
a team, product capability, or technical system; leading the team while influence starts to extend
outside it; and impact levers including technical strategy, project leadership, product expertise,
and mentorship [Dropbox IC4](https://dropbox.github.io/dbx-career-framework/ic4_software_engineer.html).
GitLab's Staff page similarly describes a Staff engineer as someone who "generally operates at a
team level scope, serving as the technical leader for one or more of their team's domains of
responsibility," with deep domain expertise, the ability to decompose complex requirements into
small deliverables, and values-alignment competencies such as collaboration, results, efficiency,
iteration, and transparency [GitLab Staff](https://handbook.gitlab.com/handbook/engineering/careers/matrix/staff/).
Titles differ; the pattern is the same: wider scope plus higher leverage.

### Competency dimensions

A ladder usually mixes expectations across several dimensions. The lab uses ten:

- **Technical depth:** current language, framework, data, and operations knowledge.
- **Delivery:** turning goals into shipped, working software with predictable execution.
- **Design:** choices about boundaries, APIs, data, consistency, and evolution.
- **Quality:** tests, review, static analysis, and preventing repeat defects.
- **Operations:** SLOs, observability, incident response, and reliability.
- **Security:** threat modeling, authn/authz, secrets, dependency hygiene, and secure defaults.
- **Collaboration:** working across roles, resolving conflict, and aligning dependencies.
- **Communication:** written updates, RFCs, decision records, and audience tailoring.
- **Mentoring:** improving other engineers through review, pairing, and sponsorship.
- **Ownership:** seeing problems through, surfacing risk, and taking responsibility for outcomes.

A promotion packet that only shows coding depth is incomplete for senior levels. Conversely, a
packet full of "helped with everything" without concrete outcomes is also weak. The right balance
depends on the target level and the company rubric.

### IC track vs management track

IC and manager ladders are both growth tracks, not a hierarchy where management is "higher."
Managers grow scope through hiring, coaching, team design, delivery systems, and organizational
alignment. ICs grow scope through technical direction, architecture, domain expertise, and
multiplying engineers without direct reports. Some ICs lead projects and mentor heavily; some
managers stay hands-on. Try the work before choosing: lead a project, mentor two engineers, run a
design review, and ask people who do the role what their calendar actually looks like.

### Evidence: STAR plus a metric

The lab's `EvidenceItem` record captures:

- **Situation:** the context and stakes;
- **Task:** the problem you were responsible for;
- **Action:** what you personally did (decisions, trade-offs, collaboration);
- **Result:** what changed for the team, customer, or business;
- **Metric:** a number with a measurement window;
- **Scope and competency:** where the impact landed; `Scope` is an enum from `TASK` to `ORG`;
- **Evidence link:** a test, dashboard, decision record, ticket, or review note.

`StarEvidenceValidator` rejects a non-numeric metric, a short action that does not describe your
contribution, a result under 20 characters, and a missing link. These are not arbitrary rules; they
prevent the most common failure in promotion packets: activity disguised as impact. "Worked on the
checkout upgrade" is activity. "Added contract tests and `ProblemDetail` error handling for checkout
validation, reducing support tickets by 38% over four weeks" is evidence.

Use a **brag doc** to collect entries while details are fresh. `BragDoc` rejects duplicate titles,
counts entries by competency, and lists weak competencies below a threshold. Review it monthly and
before every 1:1. The lab template `levels/brag-doc.md` shows three entries with metrics and links.

### Promotion packet and calibration

A promotion packet is a reviewable argument, not a self-assessment essay. The lab's
`PromotionPacket` requires at least three complete STAR items covering at least four competencies.
For Senior and Staff targets, at least one item must have team, cross-team, or org scope (`Scope.TEAM` or broader). The
findings are shown as a checklist, so a manager and engineer can see what is missing before the
calibration meeting.

Real promotion processes add human judgment:

- **Calibration:** managers compare evidence across teams so level definitions stay consistent.
- **Sponsorship:** a manager or senior engineer advocates for the packet in the room.
- **Peer input:** written feedback validates collaboration and mentoring claims.
- **Timing and cycle:** packets may need to be prepared a quarter before the review cycle.
- **Company rubric:** the dimensions, level names, and bar are local; the packet must use them.

A strong packet answers three questions in five minutes: what scope did you own, what changed
because of you, and what proof exists? If the reviewer cannot answer those, the packet is not ready.

### Growth plan and 1:1s

Gap analysis compares the target level expectations with your demonstrated evidence. Pick at most
two or three gaps and one stretch assignment per gap. The lab's `levels/growth-plan.md` turns this
into a 90-day plan with a sponsor, checkpoints, and feedback cadence.

For the 1:1 conversation, ask specific questions:

- "Which target-level expectations does my evidence not yet meet?"
- "What scope would you trust me with next quarter?"
- "What behavior should I stop, start, and continue?"
- "Who needs to see this work before calibration?"
- "What evidence would make this packet easy to support?"

Do not debate the rubric in the meeting. Write down the manager's examples and words, agree on
follow-up actions and dates, and send a recap within 24 hours. `levels/promotion-1on1.md` is a
30-minute agenda.

### IC technical leadership without authority

Technical leadership is not a title. It shows up as:

- **Choosing high-leverage problems:** work that unblocks many teams or reduces systemic risk.
- **Writing decisions down:** an ADR or design record makes trade-offs reviewable and reusable.
- **Making space for others:** reviews that teach, designs that simplify, and credit that is shared.
- **Building alignment:** talking to partner teams early, naming constraints, and agreeing on
  interfaces before code exists.
- **Improving the system:** runbooks, golden paths, test infrastructure, and observability that
  make the next engineer faster.

GitLab Staff expectations include communicating domain knowledge across the organization,
evaluating trade-offs, unblocking team members, and decomposing complex requirements into small
deliverables [GitLab Staff](https://handbook.gitlab.com/handbook/engineering/careers/matrix/staff/).
You can practice every one of those as a senior engineer on a small problem.

### Common traps

- **Tenure entitlement:** expecting a level because of time served. Levels reflect demonstrated
  scope and impact; check the rubric and evidence.
- **Invisible work:** doing important glue work without recording it. If it matters, write a STAR
  entry with a link.
- **Only coding:** senior+ expectations include leverage and collaboration; pair, review, design,
  and document.
- **Title chasing:** management and IC tracks reward different strengths. Test the work before
  switching.
- **Ignoring feedback until review season:** feedback late in the cycle cannot change the outcome.
  Ask early and often.
- **Comparing across companies:** a "senior" title at one company may match a different level at
  another. Compare scope, not labels.

## 3. Modern usage (java 27 / gradle 9.9.4 / spring-boot 4.2.1)

The working lab is `code/java-career/`. The career rules are deliberately small Java 27 domain
components, and the chapter artifacts are Markdown templates checked by tests.

Relevant files:

- `src/main/java/bible/career/levels/LevelMatrix.java` — reference expectations for four levels
  across ten competencies;
- `EvidenceItem.java` and `StarEvidenceValidator.java` — STAR validation and evidence link rules;
- `PromotionPacket.java` and `BragDoc.java` — packet coverage/readiness and running log;
- `levels/level-matrix.md`, `levels/brag-doc.md`, `levels/growth-plan.md`, `levels/promotion-1on1.md`.

Run the lab:

```bash
cd code/java-career
./gradlew --no-daemon clean test build
```

The verified run executes 47 tests with 0 failures on Java 27, Gradle 9.9.4, and Spring Boot
4.2.1. The level-specific tests are in `CareerLevelsTest` (11 tests): matrix completeness, level
progression, gap lists, STAR field validation, weak metric/action/result findings, promotion packet
minimums, brag-doc duplicate rejection, weak-competency counting, and expectation validation.
`CareerArtifactsTest` checks headings, metrics, links, and required sections in the Markdown
artifacts.

A short code example from the verified lab:

```java
LevelMatrix matrix = LevelMatrix.referenceMatrix();
var gaps = matrix.gaps(CareerLevel.SENIOR, Set.of(Competency.DESIGN, Competency.OWNERSHIP));
// 8 competencies still need evidence
var packet = new PromotionPacket(CareerLevel.SENIOR, evidenceItems);
boolean ready = packet.readyForReview();
```

Use the lab as a conversation aid, not as performance management. Replace `LevelMatrix.referenceMatrix()`
with your organization's current expectations and calibration notes. Put private evidence in a
private brag doc, and put only sanitized, truthful artifacts in public repositories.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current setup | What it gives the career workflow |
|---|---|---|
| Java 27 | GA 2026-09-15; records, sealed types, pattern matching, virtual threads, current JDK 27 APIs | Concise immutable evidence/expectation models and readable policy code [OpenJDK JDK 27](https://openjdk.org/projects/jdk/27/) |
| Gradle 9.9.4 | Kotlin DSL, version catalog, Java toolchain | Reproducible Java 27 lab build and test runs |
| Spring Boot 4.2.1 | Released 2026-12-18; current Boot 4.2 maintenance release | Runnable Spring context and current platform baseline [Spring Boot 4.2.1](https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1) |
| Deterministic STAR/packet checks | `StarEvidenceValidator`, `PromotionPacket`, `BragDoc` | Fast, offline feedback before a manager or committee review |
| Reviewable artifacts | Level matrix, brag doc, growth plan, 1:1 agenda | Concrete templates a reader can adapt to a company rubric |

The lab does not call a company HR platform, ATS, or live manager data. It checks the consistency
and evidence quality of the artifacts locally on the current pinned toolchain.

## 5. Alternatives and trade-offs

**IC vs management track.** IC grows depth, architecture, and technical leverage; management grows
people, team design, and org scope. Both are legitimate. Try mentoring and project leadership before
deciding; switching tracks is easier when you have tested the daily work.

**Specialist vs generalist.** Specialization gives depth and leverage in a domain; breadth helps
system-level and staff roles connect teams. Most senior+ engineers blend a deep domain with enough
breadth to reason about adjacent systems. Choose based on the problems you enjoy and the company's
needs.

**Startup vs large company growth.** Startups offer broad scope and ambiguity early; large companies
offer structure, scale, mentorship, and formal calibration. A startup may accelerate scope but lack
a promotion ladder; a large company may have clearer levels but slower ownership. Evaluate the
learning and scope, not only the title.

**Internal promotion vs job change.** Internal growth builds trust, domain context, and a track
record, but level and compensation may lag market. Switching can reset or accelerate level, but
also resets context and relationships. Compare total scope, pay, learning, and manager support.

**Public sharing vs quiet delivery.** Sharing outcomes enables sponsorship and opportunities;
undocumented work is easy to miss. Share evidence without bragging: credit collaborators, link
proof, and keep private details out. Quiet delivery is fine for private work, but still write a
private brag doc.

**Company-calibrated rubric vs generic public ladder.** Public ladders (GitLab, Dropbox) expand your
vocabulary and show possible dimensions. They are not your promotion criteria. Treat them as
examples and anchor every plan to your manager and company rubric.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Preparing for promotion | Company rubric + STAR evidence + sponsor/feedback | Assuming tenure equals level |
| Unsure about next level | Gap analysis + one stretch project per gap | Guessing criteria or copying another company's ladder |
| Want more scope | Own a cross-team or system problem and write the decision down | Waiting for a title or permission |
| Considering management | Test mentoring and project leadership first | Treating management as the only "up" move |
| Feedback/1:1 | Specific stories, manager's examples, written follow-up | Vague "how am I doing?" |
| Promotion packet | 3+ STAR items, 4+ competencies, target-level scope, links | Activity list without measured results |
| Manager says "not ready" | Ask for the exact gap, scope, and next checkpoint | Arguing with the rubric in the meeting |

## 7. Production checklist

- [ ] Current company rubric and target level expectations are written down and agreed with the
  manager.
- [ ] Brag doc has at least three recent STAR entries with numeric metrics and evidence links.
- [ ] Promotion packet covers at least four competencies and includes target-level scope.
- [ ] Every claim is truthful, sanitized for public use, and credits collaborators.
- [ ] Two or three growth gaps have stretch assignments, sponsors, and review dates.
- [ ] 1:1 agenda includes evidence, specific feedback questions, and written follow-up.
- [ ] Peer feedback validates collaboration, mentoring, and leverage claims.
- [ ] Review dates and promotion cycle deadlines are on the calendar.

## 8. Pitfalls

1. **Tenure-based entitlement.** Levels reflect demonstrated scope and impact. Check the rubric,
   gather evidence, and ask what scope is missing.
2. **Invisible work.** Undocumented glue work, mentoring, and reliability improvements disappear at
   calibration. Maintain the brag doc and add evidence links.
3. **Only coding.** Senior+ roles require leverage. Review, mentor, write decisions, and improve
   shared systems; then measure the effect.
4. **No quantified result.** "Improved performance" is not evidence. Add a number, a window, and a
   baseline (for example, 38% fewer tickets over four weeks).
5. **Ignoring feedback until review season.** Late feedback is advice for next cycle. Ask early,
   write the answer down, and act on one or two concrete changes.
6. **Title chasing across companies.** Levels are not comparable across organizations. Compare
   scope, ownership, and learning, not only the label.
7. **Unclear ownership of the packet.** The engineer owns the evidence and draft; the manager owns
   sponsorship and calibration. Confirm who does what before the cycle starts.

## 9. Verified example

Path: `code/java-career/`.

Verified commands and results (2026-12-26):

- `cd code/java-career && ./gradlew --no-daemon clean test build` — 47 tests, 0 failures on
  Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
- `CareerLevelsTest` proves the reference matrix, progression, gap analysis, STAR validation,
  promotion packet rules, and brag-doc behavior.
- `levels/level-matrix.md` maps four levels across ten competencies with GitLab and Dropbox source
  anchors and a company-calibration warning.
- `levels/brag-doc.md` contains three STAR examples with metrics and evidence links plus
  maintenance rules.
- `levels/growth-plan.md` turns senior gaps into a 90-day plan with design, operations, and
  communication actions.
- `levels/promotion-1on1.md` gives a 30-minute agenda for calibration and feedback.
- `CareerArtifactsTest` verifies artifact headings, evidence, relative links, and required sections.

## 10. Self-check

1. What changes as an engineer moves from mid to senior to staff in scope, autonomy, and leverage?
2. Which fields make a STAR story credible, and why is a numeric metric not enough by itself?
3. What minimum coverage does the lab require for a senior promotion packet, and what does the lab
   deliberately leave to human calibration?
4. How do you turn a gap into a stretch assignment with a sponsor and a review date?
5. When should you consider switching companies instead of waiting for an internal promotion?

## 11. Sources

- GitLab Engineering Career Framework — https://handbook.gitlab.com/handbook/engineering/careers/matrix/
- GitLab Engineering Career Framework: Staff — https://handbook.gitlab.com/handbook/engineering/careers/matrix/staff/
- Dropbox Engineering Career Framework — https://dropbox.github.io/dbx-career-framework/
- Dropbox Engineering Career Framework: IC4 Software Engineer — https://dropbox.github.io/dbx-career-framework/ic4_software_engineer.html
- OpenJDK JDK 27 project page — https://openjdk.org/projects/jdk/27/
- Spring Boot 4.2.1 Release Notes — https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1
- Internal packet: `sources/excerpts/15-engineering-levels.md`
- Books: *The Staff Engineer's Path* (Tanya Reilly), ch. 1–2; *Staff Engineer* (Will Larson),
  ch. 2; *The Pragmatic Programmer* (2e), ch. 1–2; *Software Engineer's Guidebook* (Gergely Orosz),
  career ladders and promotion chapters.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (47 tests), independently verified in
  `meta/verifications/15-01-engineering-levels.md`.
