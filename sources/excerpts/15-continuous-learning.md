---
id: packet.15.continuous-learning
chapter: 15.continuous-learning
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", gradle: "9.9.4", spring-boot: "4.2.1", postgresql: "19.0", kafka: "4.4.0" }
status: complete
---

# Research Packet: Continuous Learning and Staying Current

## Official excerpts (accessed 2026-12-26)

- OpenJDK JDK 27 — https://openjdk.org/projects/jdk/27/
  - "JDK 27 reached General Availability on 15 September 2026." Production-ready binaries under the GPL are available from Oracle; other vendor binaries follow.
  - JDK 27 is the Reference Implementation of Java SE 27, specified by JSR 402 through the JCP; features and schedule tracked by the JEP Process.
  - Schedule: Rampdown Phase One 2026-06-04; Rampdown Phase Two 2026-07-16; Release Candidate 2026-08-06; General Availability 2026-09-15.
- Spring Boot 4.2.1 Release Notes — https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1
  - Published 2026-12-18.
  - Attention required: Spring Boot no longer enables gRPC reflection by default; applications using it must set `spring.grpc.server.reflection.enabled` to `true`.
  - `spring.grpc.server.inbound.message.max-size` and `spring.grpc.server.inbound.metadata.max-size` now support `-1` for unlimited.
  - Release includes bug fixes, documentation updates, and dependency upgrades (e.g. Elasticsearch Client, GraphQL Java, Groovy).
- Spring Boot 4.2 Release Notes — https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes
  - The wiki page is titled "Spring Boot 4.2.0 Release Notes" and covers the 4.2.x release-train features and upgrade notes.
- Apache Kafka 4.4.0 Release Announcement — https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement
  - Released 2026-10-22; 25 KIPs and 963 commits since 4.3.0.
  - Share groups support dead-letter queues (KIP-1191); Kafka Streams adds transactional state stores (KIP-892) and IQv2 headers-aware queries (KIP-1356); client bootstrap DNS resolution option (KIP-909).
- PostgreSQL 19 Release Notes — https://www.postgresql.org/docs/19/release-19.html
  - Release date 2026-11-19.
  - New `REPACK` command and `REPACK (CONCURRENTLY)`; `pg_plan_advice` and `pg_stash_advice`; logical replication of sequence values; standby read-your-writes consistency via `WAIT`.
- GitHub Advisory Database — https://docs.github.com/en/code-security/security-advisories/working-with-global-security-advisories-from-the-github-advisory-database/about-the-github-advisory-database
  - Security advisories are published as JSON files in the Open Source Vulnerability (OSV) format.
  - Sources include GitHub-reported advisories, the National Vulnerability Database, ecosystem advisory databases, and community contributions.
  - GitHub-reviewed advisories are mapped to packages in supported ecosystems; unreviewed advisories are imported from the NVD feed; malware advisories come from npm security and OpenSSF Malicious Packages.
  - Advisories may include description, severity, affected package/ecosystem/versions, patched versions, impact, references, workarounds, and credits.
  - Severity levels follow CVSS: Low, Medium/Moderate, High, Critical; advisories may include EPSS scores from FIRST.
- GitLab Handbook: Talent Development — https://handbook.gitlab.com/handbook/people-group/learning-and-development/
  - Purpose: enhance team member performance, expand capabilities, and foster a culture of continuous growth.
  - Principles: meaningful and relevant content; values aligned; diverse approaches to learning; community.
  - Adult learning theory applied: transformative learning, self-directed learning, experiential learning ("Adults learn through experiences and by doing").
  - Training content principles include knowing the audience, defining two to three broad overall statements of learner outcomes, breaking down complex information, engaging the learner, and blended learning.
- Google Technical Writing Courses — https://developers.google.com/tech-writing
  - "Every engineer is also a writer." Technical writing courses and resources for engineers.

## Books (in-scope locators)

- *Make It Stick* (Brown, Roediger, McDaniel), ch. 1 ("Learning Is Misunderstood"), ch. 2 ("To Learn, Retrieve"), ch. 3 ("Mix Up Your Practice"), ch. 4 ("Embrace Difficulties"), ch. 5 ("Avoid Illusions of Knowing"): retrieval practice, spacing, interleaving, desirable difficulties, and illusions of competence.
- *Ultralearning* (Scott Young), Principle 3 ("Directness"), Principle 5 ("Retrieval"), Principle 6 ("Feedback"), Principle 9 ("Experimentation"): learn by doing the target skill, test recall, get feedback, and run small experiments.
- *Deep Work* (Cal Newport), Rule #1 ("Work Deeply") and Rule #4 ("Drain the Shallows"): protect focused blocks and reduce low-value input.
- *Apprenticeship Patterns* (Hoover & Oshineye): "Empty Your Cup", "Practice, Practice, Practice", "Confront Your Ignorance", "Find Mentors" (paraphrase; use pattern names as locators).

## Lab evidence (`code/java-career/`, 2026-12-26)

- `src/main/java/atlas/career/learning/`: `SkillLevel`, `Skill`, `LearningGoal`, `LearningPlan`, `LearningPlanValidator`, `SourceKind`, `SourceEvaluation`, `SourceDecision`, `SourceQualityPolicy`, `ReviewRhythm`, `WeeklyRetro`, `RetroValidator`, `WatchCadence`, `ReleaseWatchItem`, `ReleaseWatch`.
- `learning/90-day-plan.md`, `learning/skills-map.md`, `learning/source-checklist.md`, `learning/weekly-retro.md`, `learning/release-watch.md`.
- `ContinuousLearningTest` (10 tests): skill gaps/reject regression, balanced 3-goal plan, overload/more than 3 goals/late review, duplicate skills and invalid goal hours, accept current primary versioned source, verify secondary/unpinned sources, reject stale secondary/future source, review rhythm validation, weekly retro actionable checks, release watch cap/duplicate/due date.
- `./gradlew --no-daemon clean test build`: 44 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1.

## Coverage gaps / open questions

- The lab does not call live release feeds, the GitHub Advisory API, or an LMS; it validates a local plan, source policy, and release-watch schedule.
- Dates in the 90-day plan are illustrative and should be shifted to the reader's real quarter.
- Learning science claims come from the books; the official sources support the current release versions and advisory workflow.
