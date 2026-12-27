---
id: packet.15.engineering-levels
chapter: 15.engineering-levels
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", gradle: "9.9.4", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Junior to Staff: Expectations at Each Level

## Official excerpts (accessed 2026-12-26)

- GitLab Engineering Career Framework — https://handbook.gitlab.com/handbook/engineering/careers/matrix/
  - Lists engineering job levels from Intern and Associate through Intermediate, Senior, Staff, Principal, with department-specific frameworks.
  - "These are the expected competencies of Engineering team members at GitLab by Job Title."
- GitLab Engineering Career Framework: Staff — https://handbook.gitlab.com/handbook/engineering/careers/matrix/staff/
  - "Staff at GitLab are expected to exhibit the following competencies: Staff Leadership Competencies; Staff Technical Competencies; Staff Values Alignment; All competencies exhibited by a Senior."
  - "A staff engineer generally operates at a team level scope, serving as the technical leader for one or more of their team's domains of responsibility."
  - "Has a broad skill-set with in-depth expertise in their team's technical domain."
  - "Blends technical, product and design strategy, helping the team to be more productive."
  - "Able to take on complex requirements and decompose them into a proposal of small deliverables."
  - Staff values alignment covers Collaboration, Results, Efficiency, Diversity, Inclusion & Belonging, Iteration, and Transparency competencies.
- Dropbox Engineering Career Framework — https://dropbox.github.io/dbx-career-framework/
  - "This framework is not a promotion checklist for your role; rather, it's designed to help you figure out what your impact could look like at the next level."
  - "This framework is not an exhaustive list of examples and behaviors; each responsibility includes three to four key behaviors that serve as guide for how to think about your work. Consequently, you'll need to meet with your manager to define your impact goals and align on the expectations for your role."
  - Level Expectations define scope, collaborative reach, and levers for impact at every level; Core and Craft Responsibilities define key behaviors for the role and team.
- Dropbox IC4 Software Engineer — https://dropbox.github.io/dbx-career-framework/ic4_software_engineer.html
  - "I autonomously deliver ongoing business impact across a team, product capability, or technical system."
  - Scope: owns and delivers semi-annual/annual goals; solves ambiguous open-ended problems; defines technical solutions or operational processes that level up the team.
  - Collaborative Reach: "I am a strong leader for my team with my impact beginning to extend outside my team"; drives cross-team or cross-discipline initiatives.
  - Impact Levers: Technical Strategy, Project Leadership, Product Expertise, Mentorship.
  - Results/Ownership: takes responsibility for decisions and mistakes, unblocks the team by assessing and eliminating root causes, seeks and eliminates sources of toil, creates or updates playbooks.
  - Talent/Personal Growth: proactively asks for feedback from manager, team, and cross-functional stakeholders; identifies strengths and development areas.
- Manager calibration caveat: both frameworks are organization-specific examples; the chapter presents a common IC ladder and requires mapping to the reader's current company rubric and manager calibration.

## Books (in-scope locators)

- *The Staff Engineer's Path* (Tanya Reilly), ch. 1 ("What Is a Staff Engineer?") and ch. 2 ("Three Maps"): staff scope, influence without authority, mapping the organization and technical landscape.
- *Staff Engineer: Leadership beyond the management track* (Will Larson), ch. 2 ("Staff Engineer Archetypes"): Tech Lead, Architect, Solver, and Right Hand roles; staff impact is not one job shape.
- *The Pragmatic Programmer* (2e), ch. 1 ("A Pragmatic Philosophy") and ch. 2 ("A Pragmatic Approach"): ownership, responsibility, communication, and not living with broken windows.
- *Software Engineer's Guidebook* (Gergely Orosz): career ladders, promotion packets, and the difference between tenure and demonstrated scope (paraphrase; use company rubric for calibration).

## Lab evidence (`code/java-career/`, 2026-12-26)

- `src/main/java/bible/career/levels/`: `CareerLevel`, `Competency`, `LevelExpectation`, `LevelMatrix`, `EvidenceItem`, `StarEvidenceValidator`, `PromotionPacket`, `BragDoc`.
- `levels/level-matrix.md`, `levels/brag-doc.md`, `levels/growth-plan.md`, `levels/promotion-1on1.md`.
- `CareerLevelsTest` (11 tests): matrix completeness (10 competencies per level), next-level progression, gap lists, STAR field validation, numeric-metric/action/result checks, promotion packet minimums (3 items, 4 competencies, team+ scope for senior+), brag-doc duplicate rejection and weak-competency counts, expectation validation.
- `CareerArtifactsTest`: validates level artifact headings, metrics, links, and required sections.
- `./gradlew --no-daemon clean test build`: 47 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1.

## Coverage gaps / open questions

- No live HR system, promotion committee, or manager calibration is used; the lab is an offline policy model.
- Company ladders differ; the chapter explicitly tells readers to replace the reference matrix with their own rubric.
